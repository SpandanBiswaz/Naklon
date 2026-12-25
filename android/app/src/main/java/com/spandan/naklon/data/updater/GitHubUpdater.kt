package com.spandan.naklon.data.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.spandan.naklon.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * Checks GitHub Releases for a newer version of Naklon, downloads the APK into cache,
 * and triggers installation via [FileProvider] with `REQUEST_INSTALL_PACKAGES` handling.
 */
class GitHubUpdater(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient()
) {
    data class ReleaseInfo(
        val tagName: String,
        val versionName: String,
        val releaseNotes: String,
        val htmlUrl: String,
        val apkDownloadUrl: String?
    )

    suspend fun checkForUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): Result<ReleaseInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Naklon-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(req).execute().use { res ->
                if (res.code == 404) return@use null // No published releases yet
                if (!res.isSuccessful) error("GitHub API returned HTTP ${res.code}")

                val json = JSONObject(res.body?.string().orEmpty())
                val tag = json.optString("tag_name")
                val remoteVersion = tag.removePrefix("v").trim()
                val localVersion = currentVersion.removePrefix("v").substringBefore("-").trim()

                if (!isNewerVersion(remoteVersion, localVersion)) return@use null

                val assets = json.optJSONArray("assets") ?: JSONArray()
                var apkUrl: String? = null
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }

                ReleaseInfo(
                    tagName = tag,
                    versionName = remoteVersion,
                    releaseNotes = json.optString("body").ifBlank { "Bug fixes and improvements." },
                    htmlUrl = json.optString("html_url", RELEASES_PAGE_URL),
                    apkDownloadUrl = apkUrl
                )
            }
        }
    }

    suspend fun downloadApk(
        downloadUrl: String,
        fileName: String = "naklon-update.apk",
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { if (!exists()) mkdirs() }
            val outFile = File(updatesDir, fileName)

            val req = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "Naklon-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("APK download failed (HTTP ${res.code})")
                val body = res.body ?: error("Empty APK response body")
                val total = body.contentLength()
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (total > 0) {
                                onProgress((downloaded.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
            }
            onProgress(1f)
            outFile
        }
    }

    fun canRequestPackageInstalls(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun installApk(apkFile: File) {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    internal fun isNewerVersion(remote: String, local: String): Boolean {
        if (remote.isBlank()) return false
        val rParts = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    companion object {
        const val LATEST_RELEASE_API = "https://api.github.com/repos/SpandanBiswaz/Naklon/releases/latest"
        const val RELEASES_PAGE_URL = "https://github.com/SpandanBiswaz/Naklon/releases/latest"
    }
}
