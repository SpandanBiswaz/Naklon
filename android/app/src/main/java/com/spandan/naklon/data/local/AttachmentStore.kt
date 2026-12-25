package com.spandan.naklon.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Manages unlimited offline attachment storage under `filesDir/assets/`.
 * Images are resized to a maximum width of [MAX_WIDTH_PX] and compressed to WebP (~75% quality)
 * before being saved locally and queued for Google Drive sync.
 */
class AttachmentStore(private val context: Context) {

    val assetsDir: File
        get() = File(context.filesDir, "assets").apply { if (!exists()) mkdirs() }

    suspend fun importAndCompressImage(uri: Uri): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Unable to open selected image")

            val original = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                ?: error("Unable to decode image bitmap")

            val resized = if (original.width > MAX_WIDTH_PX) {
                val targetHeight = (original.height.toFloat() * MAX_WIDTH_PX / original.width).toInt()
                    .coerceAtLeast(1)
                Bitmap.createScaledBitmap(original, MAX_WIDTH_PX, targetHeight, true).also {
                    if (it !== original) original.recycle()
                }
            } else {
                original
            }

            val outFile = File(assetsDir, "img_${UUID.randomUUID()}.webp")
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }

            FileOutputStream(outFile).use { stream ->
                resized.compress(format, WEBP_QUALITY, stream)
            }
            resized.recycle()
            outFile
        }
    }

    fun getFile(filename: String): File = File(assetsDir, filename)

    fun listAttachments(): List<File> =
        assetsDir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() }.orEmpty()

    companion object {
        const val MAX_WIDTH_PX = 1280
        const val WEBP_QUALITY = 75
    }
}
