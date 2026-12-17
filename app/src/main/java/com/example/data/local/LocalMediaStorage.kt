package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.model.LocalAttachment
import com.example.model.MediaValidationPolicy
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Stores attachments, avatars, covers, and received Nearby media inside the
 * app's private files directory (`filesDir/grouphub_media/`) with zero broad
 * storage permissions and automatic image compression.
 */
class LocalMediaStorage(private val context: Context) {
  private val mediaDir: File by lazy {
    File(context.filesDir, "grouphub_media").apply { mkdirs() }
  }

  suspend fun saveImageUri(
    uri: Uri,
    spaceId: String,
    ownerRecordId: String,
    maxDimensionPx: Int = 1080,
  ): Result<LocalAttachment> =
    withContext(Dispatchers.IO) {
      runCatching {
        val (fileName, mimeType, rawSize) = inspectUri(uri)
        val effectiveMime = if (mimeType.isBlank()) "image/webp" else mimeType
        val validation =
          MediaValidationPolicy.validateAttachment(
            fileName = fileName.ifBlank { "image.webp" },
            mimeType = effectiveMime,
            sizeBytes = rawSize.coerceAtLeast(1L),
            maxLimitOverride = MediaValidationPolicy.MAX_IMAGE_BYTES,
          )
        if (validation is MediaValidationPolicy.ValidationResult.Invalid) {
          throw IllegalArgumentException(validation.reasonCode)
        }

        val compressedBytes = compressImageFromUri(uri, maxDimensionPx)
        val id = UUID.randomUUID().toString()
        val safeName = MediaValidationPolicy.sanitizeFileName("${id.take(8)}_${fileName.substringBeforeLast('.')}.webp")
        val targetFile = File(mediaDir, safeName)
        FileOutputStream(targetFile).use { out -> out.write(compressedBytes) }

        LocalAttachment(
          id = id,
          spaceId = spaceId,
          ownerRecordId = ownerRecordId,
          fileName = safeName,
          mimeType = "image/webp",
          sizeBytes = compressedBytes.size.toLong(),
          localPath = targetFile.absolutePath,
          isDownloaded = true,
        )
      }
    }

  suspend fun saveGenericUri(
    uri: Uri,
    spaceId: String,
    ownerRecordId: String,
  ): Result<LocalAttachment> =
    withContext(Dispatchers.IO) {
      runCatching {
        val (rawName, rawMime, rawSize) = inspectUri(uri)
        val fileName = rawName.ifBlank { "file_${System.currentTimeMillis()}" }
        val mimeType = rawMime.ifBlank { "application/octet-stream" }

        if (mimeType.startsWith("image/", ignoreCase = true)) {
          return@runCatching saveImageUri(uri, spaceId, ownerRecordId).getOrThrow()
        }

        val validation =
          MediaValidationPolicy.validateAttachment(
            fileName = fileName,
            mimeType = mimeType,
            sizeBytes = rawSize.coerceAtLeast(1L),
          )
        if (validation is MediaValidationPolicy.ValidationResult.Invalid) {
          throw IllegalArgumentException(validation.reasonCode)
        }

        val id = UUID.randomUUID().toString()
        val safeName = MediaValidationPolicy.sanitizeFileName("${id.take(8)}_$fileName")
        val targetFile = File(mediaDir, safeName)
        var copiedBytes = 0L
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(targetFile).use { output ->
            val buf = ByteArray(16 * 1024)
            while (true) {
              val read = input.read(buf)
              if (read <= 0) break
              copiedBytes += read
              val limit =
                if (mimeType.startsWith("video/")) MediaValidationPolicy.MAX_VIDEO_BYTES
                else MediaValidationPolicy.MAX_FILE_BYTES
              if (copiedBytes > limit) {
                targetFile.delete()
                throw IllegalArgumentException("FILE_TOO_LARGE")
              }
              output.write(buf, 0, read)
            }
          }
        } ?: throw IllegalStateException("Cannot open selected file")

        LocalAttachment(
          id = id,
          spaceId = spaceId,
          ownerRecordId = ownerRecordId,
          fileName = fileName,
          mimeType = mimeType,
          sizeBytes = copiedBytes,
          localPath = targetFile.absolutePath,
          isDownloaded = true,
        )
      }
    }

  suspend fun saveRawBytes(
    bytes: ByteArray,
    fileName: String,
    mimeType: String,
    spaceId: String,
    ownerRecordId: String,
  ): Result<LocalAttachment> =
    withContext(Dispatchers.IO) {
      runCatching {
        val validation =
          MediaValidationPolicy.validateAttachment(
            fileName = fileName,
            mimeType = mimeType,
            sizeBytes = bytes.size.toLong(),
          )
        if (validation is MediaValidationPolicy.ValidationResult.Invalid) {
          throw IllegalArgumentException(validation.reasonCode)
        }
        val id = UUID.randomUUID().toString()
        val safeName = MediaValidationPolicy.sanitizeFileName("${id.take(8)}_$fileName")
        val targetFile = File(mediaDir, safeName)
        FileOutputStream(targetFile).use { it.write(bytes) }
        LocalAttachment(
          id = id,
          spaceId = spaceId,
          ownerRecordId = ownerRecordId,
          fileName = fileName,
          mimeType = mimeType,
          sizeBytes = bytes.size.toLong(),
          localPath = targetFile.absolutePath,
          isDownloaded = true,
        )
      }
    }

  suspend fun readFileBytesBounded(localPath: String, maxBytes: Long): ByteArray? =
    withContext(Dispatchers.IO) {
      runCatching {
        val f = File(localPath)
        if (!f.exists() || !f.isFile || f.length() > maxBytes) return@runCatching null
        f.readBytes()
      }.getOrNull()
    }

  fun deleteLocalFile(localPath: String?) {
    if (localPath.isNullOrBlank()) return
    runCatching {
      val f = File(localPath)
      if (f.exists() && f.parentFile?.absolutePath == mediaDir.absolutePath) {
        f.delete()
      }
    }
  }

  private fun inspectUri(uri: Uri): Triple<String, String, Long> {
    var name = ""
    var size = -1L
    val mime = context.contentResolver.getType(uri).orEmpty()
    runCatching {
      context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
          val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (nameIdx >= 0) name = cursor.getString(nameIdx).orEmpty()
          val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
          if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
        }
      }
    }
    if (size <= 0L) {
      size =
        runCatching {
          context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 1024L
        }.getOrDefault(1024L)
    }
    return Triple(name, mime, size)
  }

  private fun compressImageFromUri(uri: Uri, maxDim: Int): ByteArray {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
      sample *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    val decoded =
      context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOpts)
      } ?: throw IllegalStateException("Cannot decode image")

    val scale =
      minOf(
        maxDim.toFloat() / decoded.width.coerceAtLeast(1),
        maxDim.toFloat() / decoded.height.coerceAtLeast(1),
        1f,
      )
    val resized =
      if (scale < 0.99f) {
        Bitmap.createScaledBitmap(
          decoded,
          (decoded.width * scale).toInt().coerceAtLeast(1),
          (decoded.height * scale).toInt().coerceAtLeast(1),
          true,
        )
      } else {
        decoded
      }

    val format =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Bitmap.CompressFormat.WEBP_LOSSY
      } else {
        @Suppress("DEPRECATION")
        Bitmap.CompressFormat.WEBP
      }

    val baos = ByteArrayOutputStream()
    var quality = 80
    do {
      baos.reset()
      resized.compress(format, quality, baos)
      quality -= 10
    } while (baos.size() > 420 * 1024 && quality >= 35)

    if (resized !== decoded) decoded.recycle()
    resized.recycle()
    return baos.toByteArray()
  }
}
