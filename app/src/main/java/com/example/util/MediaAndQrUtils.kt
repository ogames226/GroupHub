package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.camera.core.ImageProxy
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CompressedImagePayload(
  val uploadBytes: ByteArray,
  val inlineFallbackDataUri: String,
)

object MediaAndQrUtils {

  suspend fun compressImageFromUri(context: Context, uri: Uri): Result<CompressedImagePayload> =
    withContext(Dispatchers.IO) {
      runCatching {
        val decoded = decodeSampledBitmap(context, uri, maxTargetPx = 1024)
          ?: throw IllegalStateException("Cannot read selected image")

        val scaled = scaleDownKeepingRatio(decoded, maxSizePx = 512)
        val out = ByteArrayOutputStream()
        val format =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
          } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
          }
        val compressed = scaled.compress(format, 80, out)
        if (!compressed || out.size() == 0) {
          out.reset()
          scaled.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }
        val uploadBytes = out.toByteArray()

        // Compact inline data URI fallback (max 160x160 JPEG) if Storage bucket is unavailable
        val thumb = scaleDownKeepingRatio(scaled, maxSizePx = 160)
        val thumbOut = ByteArrayOutputStream()
        thumb.compress(Bitmap.CompressFormat.JPEG, 70, thumbOut)
        val thumbB64 = Base64.encodeToString(thumbOut.toByteArray(), Base64.NO_WRAP)
        val fallbackUri = "data:image/jpeg;base64,$thumbB64"

        if (thumb !== scaled && !thumb.isRecycled) thumb.recycle()
        if (scaled !== decoded && !scaled.isRecycled) scaled.recycle()
        if (!decoded.isRecycled) decoded.recycle()

        CompressedImagePayload(uploadBytes = uploadBytes, inlineFallbackDataUri = fallbackUri)
      }
    }

  private fun decodeSampledBitmap(context: Context, uri: Uri, maxTargetPx: Int): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, bounds)
    }

    if (bounds.outWidth > 0 && bounds.outHeight > 0) {
      val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
      var sampleSize = 1
      while (maxDim / sampleSize > maxTargetPx) {
        sampleSize *= 2
      }
      val decodeOpts =
        BitmapFactory.Options().apply {
          inSampleSize = sampleSize
          inPreferredConfig = Bitmap.Config.ARGB_8888
        }
      val streamBitmap =
        resolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
      if (streamBitmap != null) return streamBitmap
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      return runCatching {
        val source = ImageDecoder.createSource(resolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
          decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
          val w = info.size.width
          val h = info.size.height
          val maxDim = maxOf(w, h)
          if (maxDim > maxTargetPx && maxDim > 0) {
            val scale = maxTargetPx.toFloat() / maxDim.toFloat()
            decoder.setTargetSize(
              (w * scale).toInt().coerceAtLeast(1),
              (h * scale).toInt().coerceAtLeast(1),
            )
          }
        }
      }.getOrNull()
    }
    return null
  }

  private fun scaleDownKeepingRatio(bitmap: Bitmap, maxSizePx: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxSizePx && h <= maxSizePx) return bitmap
    val ratio = w.toFloat() / h.toFloat()
    val targetW: Int
    val targetH: Int
    if (w >= h) {
      targetW = maxSizePx
      targetH = (maxSizePx / ratio).toInt().coerceAtLeast(1)
    } else {
      targetH = maxSizePx
      targetW = (maxSizePx * ratio).toInt().coerceAtLeast(1)
    }
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }

  fun generateQrBitmap(content: String, sizePx: Int = 640): Bitmap? =
    runCatching {
      val hints = mapOf(EncodeHintType.MARGIN to 2)
      val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
      val w = matrix.width
      val h = matrix.height
      val pixels = IntArray(w * h)
      for (y in 0 until h) {
        val rowOffset = y * w
        for (x in 0 until w) {
          pixels[rowOffset + x] = if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
        }
      }
      Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }.getOrNull()

  suspend fun saveQrToGallery(context: Context, content: String, groupName: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val bitmap = generateQrBitmap(content) ?: throw IllegalStateException("QR generation failed")
        val safeName = groupName.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24).ifBlank { "GroupHub" }
        val fileName = "GroupHub_QR_${safeName}_${System.currentTimeMillis()}.png"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values =
            ContentValues().apply {
              put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
              put(MediaStore.Images.Media.MIME_TYPE, "image/png")
              put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/GroupHub")
              put(MediaStore.Images.Media.IS_PENDING, 1)
            }
          val resolver = context.contentResolver
          val itemUri =
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
              ?: throw IllegalStateException("MediaStore insert failed")
          resolver.openOutputStream(itemUri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          }
          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(itemUri, values, null, null)
        } else {
          val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "GroupHub")
          if (!dir.exists()) dir.mkdirs()
          val outFile = File(dir, fileName)
          FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          }
        }
        bitmap.recycle()
      }
    }

  suspend fun shareQrImage(context: Context, content: String, groupName: String, shareTitle: String) {
    val shareUri =
      withContext(Dispatchers.IO) {
        runCatching {
          val bitmap = generateQrBitmap(content) ?: return@runCatching null
          val qrDir = File(context.cacheDir, "qr_codes")
          if (!qrDir.exists()) qrDir.mkdirs()
          val file = File(qrDir, "grouphub_qr_share.png")
          FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          }
          bitmap.recycle()
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull()
      }

    runCatching {
      if (shareUri != null) {
        val intent =
          Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            putExtra(Intent.EXTRA_TEXT, "$groupName\n$content")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        context.startActivity(Intent.createChooser(intent, shareTitle))
      } else {
        val fallback =
          Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "$groupName\n$content")
          }
        context.startActivity(Intent.createChooser(fallback, shareTitle))
      }
    }
  }

  suspend fun decodeQrFromUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val bitmap = decodeSampledBitmap(context, uri, maxTargetPx = 1024) ?: return@runCatching null
        val scaled = scaleDownKeepingRatio(bitmap, 1024)
        val result = decodeQrFromBitmap(scaled)
        if (scaled !== bitmap && !scaled.isRecycled) scaled.recycle()
        if (!bitmap.isRecycled) bitmap.recycle()
        result
      }.getOrNull()
    }

  fun decodeQrFromBitmap(bitmap: Bitmap): String? =
    runCatching {
      val w = bitmap.width
      val h = bitmap.height
      val pixels = IntArray(w * h)
      bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
      val source = RGBLuminanceSource(w, h, pixels)
      val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
      val reader =
        MultiFormatReader().apply {
          setHints(mapOf(DecodeHintType.TRY_HARDER to true))
        }
      reader.decode(binaryBitmap).text
    }.getOrNull()

  fun decodeQrFromRgbaImageProxy(imageProxy: ImageProxy): String? =
    runCatching {
      val plane = imageProxy.planes.firstOrNull() ?: return@runCatching null
      val buffer = plane.buffer
      buffer.rewind()
      val w = imageProxy.width
      val h = imageProxy.height
      val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
      bitmap.copyPixelsFromBuffer(buffer)
      val result = decodeQrFromBitmap(bitmap)
      bitmap.recycle()
      result
    }.getOrNull()
}
