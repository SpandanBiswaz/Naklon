package com.spandan.naklon.data.sync

import com.spandan.naklon.data.local.AppPreferences
import com.spandan.naklon.data.local.AttachmentStore
import com.spandan.naklon.data.local.Note
import com.spandan.naklon.data.local.NoteDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Syncs Markdown notes and compressed WebP images to a dedicated `Naklon/` folder in the user's
 * own Google Drive using REST API v3 and the non-sensitive `drive.file` scope.
 *
 * Conflict resolution: last-write-wins based on `updatedAt` epoch millis.
 */
class GoogleDriveSyncManager(
    private val noteDao: NoteDao,
    private val attachmentStore: AttachmentStore,
    private val preferences: AppPreferences,
    private val client: OkHttpClient = OkHttpClient()
) {
    data class SyncSummary(
        val uploadedNotes: Int,
        val downloadedNotes: Int,
        val uploadedAssets: Int,
        val folderId: String
    )

    suspend fun sync(accessToken: String): Result<SyncSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = preferences.prefs.first()
            val folderId = prefs.driveFolderId
                ?.takeIf { folderExists(accessToken, it) }
                ?: ensureNaklonFolder(accessToken)

            var uploadedNotes = 0
            var downloadedNotes = 0
            var uploadedAssets = 0

            val remoteFiles = listFolderFiles(accessToken, folderId)
            val remoteByNoteId = remoteFiles.associateBy { it.name.removeSuffix(".md") }

            val localNotes = noteDao.getAllIncludingDeleted()
            val localById = localNotes.associateBy { it.id }

            // 1. Push local notes that are newer than remote or missing on Drive
            for (note in localNotes) {
                if (note.isDeleted) continue
                val remote = remoteByNoteId[note.id]
                val shouldUpload = remote == null || note.updatedAt > remote.modifiedTimeMillis

                if (shouldUpload) {
                    val fileId = upsertMarkdownFile(
                        accessToken = accessToken,
                        folderId = folderId,
                        existingFileId = remote?.id ?: note.driveFileId,
                        fileName = "${note.id}.md",
                        markdown = serializeNote(note)
                    )
                    if (fileId != null && fileId != note.driveFileId) {
                        noteDao.setDriveFileId(note.id, fileId)
                    }
                    uploadedNotes++
                }
            }

            // 2. Pull remote Markdown notes that are newer than local or missing locally
            for (remote in remoteFiles.filter { it.name.endsWith(".md") }) {
                val noteId = remote.name.removeSuffix(".md")
                val local = localById[noteId]
                if (local == null || remote.modifiedTimeMillis > local.updatedAt) {
                    val content = downloadFileContent(accessToken, remote.id) ?: continue
                    val parsed = deserializeNote(noteId, content, remote.id, remote.modifiedTimeMillis)
                    noteDao.upsert(parsed)
                    downloadedNotes++
                }
            }

            // 3. Upload local compressed WebP assets not yet in Naklon/
            val existingAssetNames = remoteFiles.map { it.name }.toSet()
            for (asset in attachmentStore.listAttachments()) {
                if (asset.name !in existingAssetNames) {
                    uploadBinaryAsset(accessToken, folderId, asset)
                    uploadedAssets++
                }
            }

            preferences.setLastSync(System.currentTimeMillis(), folderId)
            SyncSummary(
                uploadedNotes = uploadedNotes,
                downloadedNotes = downloadedNotes,
                uploadedAssets = uploadedAssets,
                folderId = folderId
            )
        }
    }

    private fun folderExists(token: String, folderId: String): Boolean {
        val req = Request.Builder()
            .url("$DRIVE_FILES_URL/$folderId?fields=id,trashed")
            .header("Authorization", "Bearer $token")
            .build()
        return client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return false
            val json = JSONObject(res.body?.string().orEmpty())
            !json.optBoolean("trashed", false)
        }
    }

    private fun ensureNaklonFolder(token: String): String {
        val query = "name = 'Naklon' and mimeType = '$FOLDER_MIME' and trashed = false"
        val searchReq = Request.Builder()
            .url("$DRIVE_FILES_URL?q=${java.net.URLEncoder.encode(query, "UTF-8")}&fields=files(id,name)")
            .header("Authorization", "Bearer $token")
            .build()

        client.newCall(searchReq).execute().use { res ->
            if (res.isSuccessful) {
                val files = JSONObject(res.body?.string().orEmpty()).optJSONArray("files") ?: JSONArray()
                if (files.length() > 0) {
                    return files.getJSONObject(0).getString("id")
                }
            }
        }

        val metadata = JSONObject()
            .put("name", "Naklon")
            .put("mimeType", FOLDER_MIME)
            .toString()

        val createReq = Request.Builder()
            .url(DRIVE_FILES_URL)
            .header("Authorization", "Bearer $token")
            .post(metadata.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        return client.newCall(createReq).execute().use { res ->
            if (!res.isSuccessful) error("Failed to create Naklon/ folder in Google Drive (${res.code})")
            JSONObject(res.body?.string().orEmpty()).getString("id")
        }
    }

    private data class RemoteFile(val id: String, val name: String, val modifiedTimeMillis: Long)

    private fun listFolderFiles(token: String, folderId: String): List<RemoteFile> {
        val query = "'$folderId' in parents and trashed = false"
        val req = Request.Builder()
            .url(
                "$DRIVE_FILES_URL?q=${java.net.URLEncoder.encode(query, "UTF-8")}" +
                    "&fields=files(id,name,modifiedTime)&pageSize=1000"
            )
            .header("Authorization", "Bearer $token")
            .build()

        return client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) error("Failed to list Drive files (${res.code})")
            val arr = JSONObject(res.body?.string().orEmpty()).optJSONArray("files") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val modified = obj.optString("modifiedTime").let {
                        runCatching { java.time.Instant.parse(it).toEpochMilli() }.getOrDefault(0L)
                    }
                    add(RemoteFile(obj.getString("id"), obj.getString("name"), modified))
                }
            }
        }
    }

    private fun upsertMarkdownFile(
        accessToken: String,
        folderId: String,
        existingFileId: String?,
        fileName: String,
        markdown: String
    ): String? {
        val metadata = JSONObject().apply {
            put("name", fileName)
            put("mimeType", "text/markdown")
            if (existingFileId == null) {
                put("parents", JSONArray().put(folderId))
            }
        }.toString()

        val multipart = MultipartBody.Builder()
            .setType("multipart/related".toMediaType())
            .addPart(metadata.toRequestBody(JSON_MEDIA_TYPE))
            .addPart(markdown.toRequestBody("text/markdown; charset=utf-8".toMediaType()))
            .build()

        val url = if (existingFileId != null) {
            "$DRIVE_UPLOAD_URL/$existingFileId?uploadType=multipart&fields=id"
        } else {
            "$DRIVE_UPLOAD_URL?uploadType=multipart&fields=id"
        }

        val reqBuilder = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")

        val req = if (existingFileId != null) {
            reqBuilder.patch(multipart).build()
        } else {
            reqBuilder.post(multipart).build()
        }

        return client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return null
            JSONObject(res.body?.string().orEmpty()).optString("id").takeIf { it.isNotBlank() }
        }
    }

    private fun uploadBinaryAsset(accessToken: String, folderId: String, file: File) {
        val metadata = JSONObject()
            .put("name", file.name)
            .put("parents", JSONArray().put(folderId))
            .toString()

        val multipart = MultipartBody.Builder()
            .setType("multipart/related".toMediaType())
            .addPart(metadata.toRequestBody(JSON_MEDIA_TYPE))
            .addPart(file.asRequestBody("image/webp".toMediaType()))
            .build()

        val req = Request.Builder()
            .url("$DRIVE_UPLOAD_URL?uploadType=multipart")
            .header("Authorization", "Bearer $accessToken")
            .post(multipart)
            .build()

        client.newCall(req).execute().close()
    }

    private fun downloadFileContent(accessToken: String, fileId: String): String? {
        val req = Request.Builder()
            .url("$DRIVE_FILES_URL/$fileId?alt=media")
            .header("Authorization", "Bearer $accessToken")
            .build()
        return client.newCall(req).execute().use { res ->
            if (res.isSuccessful) res.body?.string() else null
        }
    }

    private fun serializeNote(note: Note): String = buildString {
        appendLine("---")
        appendLine("id: ${note.id}")
        appendLine("title: ${note.title.replace("\n", " ")}")
        appendLine("pinned: ${note.isPinned}")
        appendLine("notebookId: ${note.notebookId.orEmpty()}")
        appendLine("updatedAt: ${note.updatedAt}")
        appendLine("---")
        append(note.content)
    }

    private fun deserializeNote(
        noteId: String,
        raw: String,
        driveFileId: String,
        fallbackUpdatedAt: Long
    ): Note {
        if (!raw.startsWith("---\n")) {
            return Note(
                id = noteId,
                title = noteId,
                content = raw,
                driveFileId = driveFileId,
                updatedAt = fallbackUpdatedAt
            )
        }
        val endIdx = raw.indexOf("\n---\n", startIndex = 4)
        if (endIdx < 0) {
            return Note(id = noteId, content = raw, driveFileId = driveFileId, updatedAt = fallbackUpdatedAt)
        }
        val header = raw.substring(4, endIdx).lines().associate { line ->
            val idx = line.indexOf(':')
            if (idx > 0) line.substring(0, idx).trim() to line.substring(idx + 1).trim()
            else "" to ""
        }
        val body = raw.substring(endIdx + 5)
        return Note(
            id = header["id"].takeUnless { it.isNullOrBlank() } ?: noteId,
            title = header["title"].orEmpty(),
            content = body,
            notebookId = header["notebookId"]?.takeIf { it.isNotBlank() },
            isPinned = header["pinned"]?.toBooleanStrictOrNull() ?: false,
            driveFileId = driveFileId,
            updatedAt = header["updatedAt"]?.toLongOrNull() ?: fallbackUpdatedAt
        )
    }

    companion object {
        const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
        private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
        private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
        private const val FOLDER_MIME = "application/vnd.google-apps.folder"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
