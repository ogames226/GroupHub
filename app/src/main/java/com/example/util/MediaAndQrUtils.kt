package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Base64
import androidx.camera.core.ImageProxy
import androidx.core.content.FileProvider
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.GroupItem
import com.example.model.GroupPlatform
import com.example.model.LinkImportResult
import com.example.model.PostType
import com.example.model.formatPostCount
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
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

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

  /**
   * Renders a 1080x720 rich share card PNG containing the group/channel cover (or styled gradient),
   * type + platform badges, title, category, subscriber/member count, and invite link,
   * and opens the Android share chooser.
   */
  suspend fun sharePostWithCover(
    context: Context,
    group: GroupItem,
    categoryLabel: String,
    language: AppLanguage,
    strings: AppStrings,
  ) {
    val cardUri =
      withContext(Dispatchers.IO) {
        runCatching {
          val width = 1080
          val height = 720
          val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
          val canvas = Canvas(bitmap)

          // Background gradient
          val bgPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              shader =
                LinearGradient(
                  0f,
                  0f,
                  width.toFloat(),
                  height.toFloat(),
                  intArrayOf(AndroidColor.parseColor("#0B1026"), AndroidColor.parseColor("#1D1B4B")),
                  null,
                  Shader.TileMode.CLAMP,
                )
            }
          canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

          // Top 16:9 Cover banner (1080 x 360)
          val coverRect = RectF(40f, 36f, width - 40f, 386f)
          val coverClip = android.graphics.Path().apply {
            addRoundRect(coverRect, 28f, 28f, android.graphics.Path.Direction.CW)
          }
          canvas.save()
          canvas.clipPath(coverClip)

          val coverBitmap = loadCoverBitmapSync(group)
          if (coverBitmap != null) {
            val src = Rect(0, 0, coverBitmap.width, coverBitmap.height)
            canvas.drawBitmap(coverBitmap, src, coverRect, Paint(Paint.FILTER_BITMAP_FLAG))
            if (!coverBitmap.isRecycled) coverBitmap.recycle()
            val scrimPaint =
              Paint().apply {
                shader =
                  LinearGradient(
                    0f,
                    coverRect.top,
                    0f,
                    coverRect.bottom,
                    AndroidColor.argb(40, 0, 0, 0),
                    AndroidColor.argb(190, 10, 15, 36),
                    Shader.TileMode.CLAMP,
                  )
              }
            canvas.drawRect(coverRect, scrimPaint)
          } else {
            val cStart =
              if (group.platform == GroupPlatform.WHATSAPP) AndroidColor.parseColor("#0D5F3D")
              else AndroidColor.parseColor("#1A3D82")
            val cEnd =
              if (group.type == PostType.CHANNEL) AndroidColor.parseColor("#5B21B6")
              else AndroidColor.parseColor("#0EA5E9")
            val bannerPaint =
              Paint().apply {
                shader = LinearGradient(coverRect.left, coverRect.top, coverRect.right, coverRect.bottom, cStart, cEnd, Shader.TileMode.CLAMP)
              }
            canvas.drawRect(coverRect, bannerPaint)
          }
          canvas.restore()

          // Badge pill inside cover bottom-left
          val badgeLabel =
            "${group.type.localizedLabel(strings)} · ${if (group.platform == GroupPlatform.WHATSAPP) strings.filterWhatsApp else strings.filterTelegram}"
          val badgeTextPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = AndroidColor.WHITE
              textSize = 26f
              typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
          val badgeTextWidth = badgeTextPaint.measureText(badgeLabel)
          val badgeRect = RectF(64f, 312f, 64f + badgeTextWidth + 44f, 362f)
          val badgeBgPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color =
                if (group.type == PostType.CHANNEL) AndroidColor.parseColor("#7C3AED")
                else AndroidColor.parseColor("#0284C7")
            }
          canvas.drawRoundRect(badgeRect, 18f, 18f, badgeBgPaint)
          canvas.drawText(badgeLabel, badgeRect.left + 22f, badgeRect.centerY() + 9f, badgeTextPaint)

          // Title
          val titlePaint =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
              color = AndroidColor.WHITE
              textSize = 42f
              typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
          val titleLayout =
            StaticLayout.Builder
              .obtain(group.name, 0, group.name.length, titlePaint, width - 96)
              .setMaxLines(2)
              .setAlignment(Layout.Alignment.ALIGN_NORMAL)
              .build()
          canvas.save()
          canvas.translate(48f, 412f)
          titleLayout.draw(canvas)
          canvas.restore()

          // Short description
          val descText = group.shortDescription.ifBlank { group.fullDescription }.take(130)
          val descPaint =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
              color = AndroidColor.parseColor("#CBD5E1")
              textSize = 26f
            }
          val descLayout =
            StaticLayout.Builder
              .obtain(descText, 0, descText.length, descPaint, width - 96)
              .setMaxLines(2)
              .build()
          canvas.save()
          canvas.translate(48f, 520f)
          descLayout.draw(canvas)
          canvas.restore()

          // Footer meta + invite link
          val countText = formatPostCount(group.memberCount, group.type, language, strings)
          val metaPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = AndroidColor.parseColor("#60A5FA")
              textSize = 24f
              typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
          canvas.drawText("$categoryLabel  ·  $countText", 48f, 636f, metaPaint)

          val linkPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = AndroidColor.parseColor("#94A3B8")
              textSize = 22f
            }
          canvas.drawText(group.inviteUrl.take(64), 48f, 676f, linkPaint)

          val brandPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = AndroidColor.parseColor("#A78BFA")
              textSize = 26f
              typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
              textAlign = Paint.Align.RIGHT
            }
          canvas.drawText("GroupHub", width - 48f, 676f, brandPaint)

          val shareDir = File(context.cacheDir, "qr_codes")
          if (!shareDir.exists()) shareDir.mkdirs()
          val file = File(shareDir, "grouphub_card_${group.id.take(12)}.png")
          FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
          }
          bitmap.recycle()
          FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull()
      }

    val shareText = "${group.name}\n${group.shortDescription}\n${group.inviteUrl}"
    runCatching {
      val intent =
        if (cardUri != null) {
          Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, cardUri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        } else {
          Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
          }
        }
      context.startActivity(Intent.createChooser(intent, strings.shareCardTitle))
    }
  }

  private fun loadCoverBitmapSync(group: GroupItem): Bitmap? {
    val coverData = group.coverData?.takeIf { it.isNotBlank() }
    if (coverData != null) {
      runCatching {
        val b64 = coverData.substringAfter("base64,", coverData)
        val decoded = Base64.decode(b64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.let { return it }
      }
    }
    val remoteUrl = group.coverUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
      ?: group.imageUrl?.takeIf { it.startsWith("https://", ignoreCase = true) }
    if (remoteUrl != null) {
      return downloadBitmapBounded(remoteUrl, maxBytes = 2 * 1024 * 1024)
    }
    return null
  }

  fun extractInviteFromSharedText(rawText: String?, subjectHint: String? = null): com.example.model.SharedLinkPayload? {
    val combined = "${subjectHint.orEmpty()} ${rawText.orEmpty()}".trim()
    if (combined.isEmpty()) return null
    val pattern = Regex(
      """((https?://)?(chat\.whatsapp\.com|whatsapp\.com/channel|t\.me)/[A-Za-z0-9_+/?=&.%-]+)""",
      RegexOption.IGNORE_CASE,
    )
    val match = pattern.find(combined) ?: return null
    var rawUrl = match.value.trimEnd('.', ',', ';', ')', ']', '!', '?', '"', '\'')
    if (!rawUrl.startsWith("http://", ignoreCase = true) && !rawUrl.startsWith("https://", ignoreCase = true)) {
      rawUrl = "https://$rawUrl"
    } else if (rawUrl.startsWith("http://", ignoreCase = true)) {
      rawUrl = "https://" + rawUrl.removePrefix("http://")
    }
    val remaining =
      combined
        .replace(match.value, " ")
        .replace(Regex("\\s+"), " ")
        .trim(' ', '-', ':', '|', '"', '\'', '«', '»')
        .take(80)
    return com.example.model.SharedLinkPayload(
      inviteUrl = rawUrl,
      suggestedTitle = remaining,
    )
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

  suspend fun compressCoverImageToBase64(context: Context, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val decoded = decodeSampledBitmap(context, uri, maxTargetPx = 1280)
          ?: throw IllegalStateException("Cannot read image")
        val result = compressBitmapToCoverBase64(decoded)
        if (!decoded.isRecycled) decoded.recycle()
        result
      }
    }

  fun compressBitmapToCoverBase64(source: Bitmap): String {
    val cropped = centerCrop16x9(source)
    var working = scaleToMaxBounds(cropped, maxWidth = 640, maxHeight = 360)
    if (cropped !== source && cropped !== working && !cropped.isRecycled) cropped.recycle()

    val format =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Bitmap.CompressFormat.WEBP_LOSSY
      } else {
        @Suppress("DEPRECATION")
        Bitmap.CompressFormat.WEBP
      }

    val maxBytes = 60 * 1024
    var quality = 70
    var bytes: ByteArray
    do {
      val out = ByteArrayOutputStream()
      val ok = working.compress(format, quality, out)
      if (!ok || out.size() == 0) {
        out.reset()
        working.compress(Bitmap.CompressFormat.JPEG, quality, out)
      }
      bytes = out.toByteArray()
      if (bytes.size <= maxBytes) break
      if (quality > 20) {
        quality -= 12
      } else if (working.width > 480) {
        val smaller = scaleToMaxBounds(working, maxWidth = 480, maxHeight = 270)
        if (smaller !== working && !working.isRecycled) working.recycle()
        working = smaller
        quality = 60
      } else {
        break
      }
    } while (true)

    if (working !== source && !working.isRecycled) working.recycle()

    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
    val result = "data:image/webp;base64,$b64"
    if (result.length > 85_000) {
      throw IllegalStateException("Compressed cover exceeds 60 KB limit")
    }
    return result
  }

  /**
   * Fetches the public web page of a WhatsApp/Telegram invite link off the main thread,
   * extracts og:title, og:description, og:image (plus Twitter fallbacks), and downloads + compresses
   * the cover image into WebP Base64 <= 60 KB when available.
   */
  suspend fun importMetadataFromUrl(rawUrl: String): Result<LinkImportResult> =
    withContext(Dispatchers.IO) {
      runCatching {
        withTimeout(12_000L) {
          val normalized =
            when {
              rawUrl.trim().startsWith("https://", ignoreCase = true) -> rawUrl.trim()
              rawUrl.trim().startsWith("http://", ignoreCase = true) -> "https://" + rawUrl.trim().removePrefix("http://")
              else -> "https://${rawUrl.trim()}"
            }

          val lower = normalized.lowercase()
          val detectedPlatform =
            when {
              lower.contains("whatsapp.com") || lower.contains("wa.me") -> GroupPlatform.WHATSAPP
              lower.contains("t.me") || lower.contains("telegram.me") -> GroupPlatform.TELEGRAM
              else -> null
            }
          var detectedType: PostType? =
            when {
              lower.contains("whatsapp.com/channel/") -> PostType.CHANNEL
              lower.contains("chat.whatsapp.com/") -> PostType.GROUP
              lower.contains("t.me/joinchat") || lower.contains("t.me/+") -> PostType.GROUP
              else -> null
            }

          val conn = (URL(normalized).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            instanceFollowRedirects = true
            setRequestProperty(
              "User-Agent",
              "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36",
            )
            setRequestProperty("Accept", "text/html,application/xhtml+xml")
          }

          val html =
            try {
              val status = conn.responseCode
              if (status !in 200..399) {
                throw IllegalStateException("HTTP $status")
              }
              conn.inputStream.bufferedReader().use { reader ->
                val sb = StringBuilder()
                val buf = CharArray(4096)
                var total = 0
                while (total < 260_000) {
                  val read = reader.read(buf)
                  if (read <= 0) break
                  sb.append(buf, 0, read)
                  total += read
                }
                sb.toString()
              }
            } finally {
              conn.disconnect()
            }

          val ogTitle = extractMetaContent(html, "og:title")
            ?: extractMetaContent(html, "twitter:title")
            ?: extractHtmlTitle(html)
            ?: ""
          val ogDesc = extractMetaContent(html, "og:description")
            ?: extractMetaContent(html, "twitter:description")
            ?: extractMetaContent(html, "description")
            ?: ""
          val ogImageRaw = extractMetaContent(html, "og:image")
            ?: extractMetaContent(html, "twitter:image")

          val ogImageUrl =
            ogImageRaw
              ?.trim()
              ?.takeIf { it.startsWith("https://", ignoreCase = true) }

          val cleanTitle = cleanOgTitle(ogTitle)
          val cleanDesc = decodeHtmlEntities(ogDesc).trim().take(400)

          if (detectedType == null) {
            val combinedHint = "$html $cleanDesc $cleanTitle".lowercase()
            detectedType =
              when {
                combinedHint.contains("subscriber") ||
                  combinedHint.contains("tgme_page_extra") && combinedHint.contains("subscribers") -> PostType.CHANNEL
                combinedHint.contains("member") -> PostType.GROUP
                detectedPlatform == GroupPlatform.TELEGRAM -> PostType.GROUP
                else -> null
              }
          }

          val compressedCover =
            if (ogImageUrl != null && !isGenericPlatformPlaceholder(ogImageUrl)) {
              runCatching {
                val bmp = downloadBitmapBounded(ogImageUrl, maxBytes = 3 * 1024 * 1024) ?: return@runCatching null
                val b64 = compressBitmapToCoverBase64(bmp)
                if (!bmp.isRecycled) bmp.recycle()
                b64
              }.getOrNull()
            } else {
              null
            }

          if (cleanTitle.isBlank() && cleanDesc.isBlank() && compressedCover == null) {
            throw IllegalStateException("No public preview metadata found")
          }

          LinkImportResult(
            title = cleanTitle.take(100),
            description = cleanDesc,
            imageUrl = ogImageUrl,
            coverData = compressedCover,
            detectedType = detectedType,
            detectedPlatform = detectedPlatform,
          )
        }
      }
    }

  private fun downloadBitmapBounded(imageUrl: String, maxBytes: Int): Bitmap? {
    val conn = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
      connectTimeout = 6000
      readTimeout = 6000
      instanceFollowRedirects = true
      setRequestProperty("User-Agent", "Mozilla/5.0")
    }
    return try {
      if (conn.responseCode !in 200..399) return null
      val bytesOut = ByteArrayOutputStream()
      val buf = ByteArray(8192)
      var total = 0
      conn.inputStream.use { input ->
        while (true) {
          val n = input.read(buf)
          if (n <= 0) break
          total += n
          if (total > maxBytes) return null
          bytesOut.write(buf, 0, n)
        }
      }
      val data = bytesOut.toByteArray()
      BitmapFactory.decodeByteArray(data, 0, data.size)
    } catch (_: Throwable) {
      null
    } finally {
      conn.disconnect()
    }
  }

  private fun isGenericPlatformPlaceholder(url: String): Boolean {
    val lower = url.lowercase()
    return lower.contains("telegram.org/img/t_logo") || lower.contains("static.whatsapp.net/rsrc.php")
  }

  private fun extractMetaContent(html: String, key: String): String? {
    val escaped = Regex.escape(key)
    val pattern1 = Regex(
      """<meta\s+[^>]*?(?:property|name)\s*=\s*["']$escaped["'][^>]*?content\s*=\s*["']([^"']*)["'][^>]*>""",
      setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
    pattern1.find(html)?.groupValues?.getOrNull(1)?.let { if (it.isNotBlank()) return decodeHtmlEntities(it) }

    val pattern2 = Regex(
      """<meta\s+[^>]*?content\s*=\s*["']([^"']*)["'][^>]*?(?:property|name)\s*=\s*["']$escaped["'][^>]*>""",
      setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
    return pattern2.find(html)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }?.let { decodeHtmlEntities(it) }
  }

  private fun extractHtmlTitle(html: String): String? {
    val match = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(html)
    return match?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }?.let { decodeHtmlEntities(it) }
  }

  private fun cleanOgTitle(raw: String): String =
    decodeHtmlEntities(raw)
      .removePrefix("Telegram: Contact ")
      .removePrefix("Telegram: View ")
      .removeSuffix(" - WhatsApp")
      .removeSuffix(" | WhatsApp")
      .trim()

  private fun decodeHtmlEntities(input: String): String =
    input
      .replace("&amp;", "&")
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace("&#x27;", "'")
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&nbsp;", " ")

  private fun centerCrop16x9(bitmap: Bitmap): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return bitmap
    val targetRatio = 16f / 9f
    val currentRatio = w.toFloat() / h.toFloat()
    if (kotlin.math.abs(currentRatio - targetRatio) < 0.01f) return bitmap

    return if (currentRatio > targetRatio) {
      val targetW = (h * targetRatio).toInt().coerceIn(1, w)
      val x = ((w - targetW) / 2).coerceAtLeast(0)
      Bitmap.createBitmap(bitmap, x, 0, targetW, h)
    } else {
      val targetH = (w / targetRatio).toInt().coerceIn(1, h)
      val y = ((h - targetH) / 2).coerceAtLeast(0)
      Bitmap.createBitmap(bitmap, 0, y, w, targetH)
    }
  }

  private fun scaleToMaxBounds(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxWidth && h <= maxHeight) return bitmap
    val scale = minOf(maxWidth.toFloat() / w.toFloat(), maxHeight.toFloat() / h.toFloat())
    val targetW = (w * scale).toInt().coerceAtLeast(1)
    val targetH = (h * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }
}
