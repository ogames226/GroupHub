package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.util.Base64
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CurrencyBitcoin
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldLight
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.WhatsAppGreen
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun WhatsAppBadgeIcon(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 0f || h <= 0f) return@Canvas
    val cx = w / 2f
    val cy = h * 0.47f
    val r = w * 0.42f

    drawCircle(color = Color.White, radius = r * 1.08f, center = Offset(cx, cy))
    val tailPath =
      Path().apply {
        moveTo(cx - r * 0.72f, cy + r * 0.55f)
        lineTo(cx - r * 0.98f, h * 0.94f)
        lineTo(cx - r * 0.28f, cy + r * 0.88f)
        close()
      }
    drawPath(tailPath, color = Color.White)

    drawCircle(
      brush = Brush.linearGradient(listOf(Color(0xFF39E97B), WhatsAppGreen)),
      radius = r * 0.95f,
      center = Offset(cx, cy),
    )
    val innerTail =
      Path().apply {
        moveTo(cx - r * 0.64f, cy + r * 0.48f)
        lineTo(cx - r * 0.84f, h * 0.85f)
        lineTo(cx - r * 0.25f, cy + r * 0.78f)
        close()
      }
    drawPath(innerTail, color = WhatsAppGreen)

    val phonePath =
      Path().apply {
        moveTo(cx - r * 0.38f, cy - r * 0.36f)
        quadraticTo(cx - r * 0.46f, cy - r * 0.10f, cx - r * 0.16f, cy + r * 0.20f)
        quadraticTo(cx + r * 0.14f, cy + r * 0.46f, cx + r * 0.38f, cy + r * 0.38f)
        quadraticTo(cx + r * 0.48f, cy + r * 0.32f, cx + r * 0.42f, cy + r * 0.18f)
        lineTo(cx + r * 0.24f, cy + r * 0.10f)
        quadraticTo(cx + r * 0.16f, cy + r * 0.18f, cx + r * 0.04f, cy + r * 0.10f)
        quadraticTo(cx - r * 0.08f, cy - r * 0.02f, cx - r * 0.14f, cy - r * 0.12f)
        quadraticTo(cx - r * 0.10f, cy - r * 0.22f, cx - r * 0.20f, cy - r * 0.34f)
        close()
      }
    drawPath(phonePath, color = Color.White)
  }
}

@Composable
fun TelegramBadgeIcon(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 0f || h <= 0f) return@Canvas
    val cx = w / 2f
    val cy = h / 2f
    val r = w * 0.46f

    drawCircle(
      brush = Brush.linearGradient(listOf(Color(0xFF39B9F8), TelegramBlue)),
      radius = r,
      center = Offset(cx, cy),
    )

    val plane =
      Path().apply {
        moveTo(cx + r * 0.50f, cy - r * 0.36f)
        lineTo(cx - r * 0.54f, cy - r * 0.02f)
        lineTo(cx - r * 0.16f, cy + r * 0.14f)
        lineTo(cx + r * 0.30f, cy - r * 0.20f)
        lineTo(cx - r * 0.04f, cy + r * 0.22f)
        lineTo(cx + r * 0.26f, cy + r * 0.46f)
        close()
      }
    drawPath(plane, color = Color.White)

    val fold =
      Path().apply {
        moveTo(cx - r * 0.16f, cy + r * 0.14f)
        lineTo(cx - r * 0.06f, cy + r * 0.44f)
        lineTo(cx + r * 0.06f, cy + r * 0.26f)
        close()
      }
    drawPath(fold, color = Color(0xFFD5EEFC))
  }
}

@Composable
fun VerifiedBadgeIcon(
  modifier: Modifier = Modifier,
  size: Dp = 18.dp,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(CircleShape)
        .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), VerifiedBlue))),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.Check,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(size * 0.68f),
    )
  }
}

@Composable
fun CrownIcon3D(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 0f || h <= 0f) return@Canvas

    val crownPath =
      Path().apply {
        moveTo(w * 0.12f, h * 0.78f)
        lineTo(w * 0.08f, h * 0.30f)
        lineTo(w * 0.32f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.68f, h * 0.50f)
        lineTo(w * 0.92f, h * 0.30f)
        lineTo(w * 0.88f, h * 0.78f)
        close()
      }
    drawPath(
      path = crownPath,
      brush = Brush.verticalGradient(listOf(CrownGoldLight, CrownGold, Color(0xFFD97706))),
    )
    drawPath(
      path = crownPath,
      color = Color(0xFFFFF3B0),
      style = Stroke(width = w * 0.04f, join = StrokeJoin.Round),
    )
    drawRoundRect(
      color = Color(0xFFB45309),
      topLeft = Offset(w * 0.14f, h * 0.78f),
      size = Size(w * 0.72f, h * 0.12f),
      cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
    )
    val diamond =
      Path().apply {
        moveTo(w * 0.50f, h * 0.44f)
        lineTo(w * 0.57f, h * 0.56f)
        lineTo(w * 0.50f, h * 0.68f)
        lineTo(w * 0.43f, h * 0.56f)
        close()
      }
    drawPath(diamond, color = NeonBlueEnd)
  }
}

@Composable
fun RocketIllustration3D(
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 0f || h <= 0f) return@Canvas
    val glowR = (w * 0.55f).coerceAtLeast(1f)

    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x6638D4FF), Color(0x227B3FE4), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.5f),
          radius = glowR,
        ),
      radius = glowR,
      center = Offset(w * 0.5f, h * 0.5f),
    )

    rotate(degrees = -38f, pivot = Offset(w * 0.52f, h * 0.48f)) {
      val flameOuter =
        Path().apply {
          moveTo(w * 0.42f, h * 0.66f)
          quadraticTo(w * 0.52f, h * 1.02f, w * 0.62f, h * 0.66f)
          close()
        }
      drawPath(
        flameOuter,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD166), Color(0xFFFF6B35), Color(0xFFE63946))),
      )

      val leftFin =
        Path().apply {
          moveTo(w * 0.36f, h * 0.48f)
          lineTo(w * 0.22f, h * 0.70f)
          lineTo(w * 0.38f, h * 0.64f)
          close()
        }
      drawPath(leftFin, brush = Brush.linearGradient(listOf(NeonBlueEnd, PurpleAccentStart)))

      val rightFin =
        Path().apply {
          moveTo(w * 0.68f, h * 0.48f)
          lineTo(w * 0.82f, h * 0.70f)
          lineTo(w * 0.66f, h * 0.64f)
          close()
        }
      drawPath(rightFin, brush = Brush.linearGradient(listOf(NeonBlueEnd, PurpleAccentEnd)))

      val body =
        Path().apply {
          moveTo(w * 0.52f, h * 0.12f)
          quadraticTo(w * 0.72f, h * 0.30f, w * 0.66f, h * 0.66f)
          lineTo(w * 0.38f, h * 0.66f)
          quadraticTo(w * 0.32f, h * 0.30f, w * 0.52f, h * 0.12f)
          close()
        }
      drawPath(
        body,
        brush = Brush.linearGradient(listOf(Color(0xFFF8FAFF), Color(0xFFBFD8FF), Color(0xFF7CA7F8))),
      )

      val nose =
        Path().apply {
          moveTo(w * 0.52f, h * 0.12f)
          quadraticTo(w * 0.61f, h * 0.20f, w * 0.63f, h * 0.29f)
          lineTo(w * 0.41f, h * 0.29f)
          quadraticTo(w * 0.43f, h * 0.20f, w * 0.52f, h * 0.12f)
          close()
        }
      drawPath(nose, brush = Brush.linearGradient(listOf(Color(0xFFFF5E7E), PurpleAccentEnd)))

      val windowR = (w * 0.068f).coerceAtLeast(1f)
      drawCircle(color = Color(0xFF1E3A8A), radius = w * 0.095f, center = Offset(w * 0.52f, h * 0.43f))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF7DD3FC), NeonBlueStart),
            center = Offset(w * 0.52f, h * 0.43f),
            radius = windowR,
          ),
        radius = windowR,
        center = Offset(w * 0.52f, h * 0.43f),
      )
    }

    drawCircle(Color(0xFF7DD3FC), radius = w * 0.03f, center = Offset(w * 0.18f, h * 0.34f))
    drawCircle(Color(0xFFD8B4FE), radius = w * 0.025f, center = Offset(w * 0.82f, h * 0.24f))
    drawCircle(Color.White, radius = w * 0.02f, center = Offset(w * 0.25f, h * 0.72f))
  }
}

@Composable
fun StarIcon3D(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 0f || h <= 0f) return@Canvas
    val cx = w / 2f
    val cy = h / 2f
    val outer = w * 0.44f
    val inner = w * 0.20f
    val path = Path()
    for (i in 0 until 10) {
      val angle = Math.toRadians(-90.0 + i * 36.0)
      val r = if (i % 2 == 0) outer else inner
      val x = cx + (r * kotlin.math.cos(angle)).toFloat()
      val y = cy + (r * kotlin.math.sin(angle)).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
      path,
      brush = Brush.verticalGradient(listOf(Color(0xFF7DD3FC), NeonBlueStart, Color(0xFF1D4ED8))),
    )
    drawPath(path, color = Color(0xAAFFFFFF), style = Stroke(width = w * 0.035f))
  }
}

@Composable
fun PeoplePlusIcon3D(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    if (w <= 0f || h <= 0f) return@Canvas
    drawCircle(
      brush = Brush.verticalGradient(listOf(Color(0xFF93C5FD), NeonBlueStart)),
      radius = w * 0.13f,
      center = Offset(w * 0.62f, h * 0.34f),
    )
    drawRoundRect(
      brush = Brush.verticalGradient(listOf(Color(0xFF60A5FA), NeonBlueStart)),
      topLeft = Offset(w * 0.44f, h * 0.50f),
      size = Size(w * 0.34f, h * 0.28f),
      cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
    )
    drawCircle(
      brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), NeonBlueEnd)),
      radius = w * 0.16f,
      center = Offset(w * 0.38f, h * 0.32f),
    )
    drawRoundRect(
      brush = Brush.verticalGradient(listOf(Color(0xFFBAE6FD), NeonBlueStart)),
      topLeft = Offset(w * 0.16f, h * 0.52f),
      size = Size(w * 0.44f, h * 0.32f),
      cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
    )
    val px = w * 0.80f
    val py = h * 0.34f
    drawLine(
      color = NeonBlueEnd,
      start = Offset(px - w * 0.09f, py),
      end = Offset(px + w * 0.09f, py),
      strokeWidth = w * 0.065f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = NeonBlueEnd,
      start = Offset(px, py - w * 0.09f),
      end = Offset(px, py + w * 0.09f),
      strokeWidth = w * 0.065f,
      cap = StrokeCap.Round,
    )
  }
}

val ALL_CURATED_ICON_KEYS: List<String> =
  listOf(
    "tech", "programming", "games", "education", "jobs", "crypto", "ecommerce", "news",
    "sports", "anime_movies", "design", "books", "health", "cooking", "travel", "cars",
    "realestate", "religion", "stickers", "marketing", "languages", "startups", "science",
    "apps", "entertainment", "general", "vip", "crown", "rocket", "podcast", "music",
    "code_ai", "movies", "anime", "series", "business", "shopping",
  )

data class CategoryVisualTheme(
  val darkBg: List<Color>,
  val lightBg: List<Color>,
  val accent: Color,
)

fun categoryVisualTheme(iconKey: String): CategoryVisualTheme =
  when (iconKey.lowercase()) {
    "games" -> CategoryVisualTheme(listOf(Color(0xFF1F164D), Color(0xFF33186B)), listOf(Color(0xFFF3E8FF), Color(0xFFE9D5FF)), Color(0xFF9333EA))
    "apps" -> CategoryVisualTheme(listOf(Color(0xFF0B2F2B), Color(0xFF0F4D3F)), listOf(Color(0xFFDCFCE7), Color(0xFFBBF7D0)), Color(0xFF16A34A))
    "movies" -> CategoryVisualTheme(listOf(Color(0xFF3F1224), Color(0xFF6B182E)), listOf(Color(0xFFFEE2E2), Color(0xFFFECACA)), Color(0xFFEF4444))
    "series" -> CategoryVisualTheme(listOf(Color(0xFF3A163D), Color(0xFF6D28D9)), listOf(Color(0xFFF3E8FF), Color(0xFFDDD6FE)), Color(0xFFA855F7))
    "anime", "anime_movies" -> CategoryVisualTheme(listOf(Color(0xFF42210E), Color(0xFF6E3514)), listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA)), Color(0xFFF97316))
    "tech", "code_ai" -> CategoryVisualTheme(listOf(Color(0xFF0A2E44), Color(0xFF0F4D6B)), listOf(Color(0xFFCFFAFE), Color(0xFFA5F3FC)), Color(0xFF06B6D4))
    "programming" -> CategoryVisualTheme(listOf(Color(0xFF0F2547), Color(0xFF1D4ED8)), listOf(Color(0xFFDBEAFE), Color(0xFFBFDBFE)), Color(0xFF3B82F6))
    "education" -> CategoryVisualTheme(listOf(Color(0xFF1E293B), Color(0xFF0369A1)), listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD)), Color(0xFF0EA5E9))
    "jobs" -> CategoryVisualTheme(listOf(Color(0xFF2B2111), Color(0xFF854D0E)), listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A)), Color(0xFFEAB308))
    "crypto" -> CategoryVisualTheme(listOf(Color(0xFF3A270B), Color(0xFFB45309)), listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A)), Color(0xFFF59E0B))
    "ecommerce", "shopping" -> CategoryVisualTheme(listOf(Color(0xFF3B1239), Color(0xFF9D174D)), listOf(Color(0xFFFCE7F3), Color(0xFFFBCFE8)), Color(0xFFEC4899))
    "sports" -> CategoryVisualTheme(listOf(Color(0xFF0D2457), Color(0xFF153B8A)), listOf(Color(0xFFDBEAFE), Color(0xFFBFDBFE)), Color(0xFF3B82F6))
    "news" -> CategoryVisualTheme(listOf(Color(0xFF311B2E), Color(0xFF9F1239)), listOf(Color(0xFFFFE4E6), Color(0xFFFECDD3)), Color(0xFFF43F5E))
    "business", "startups" -> CategoryVisualTheme(listOf(Color(0xFF162447), Color(0xFF312E81)), listOf(Color(0xFFE0E7FF), Color(0xFFC7D2FE)), Color(0xFF6366F1))
    "cars" -> CategoryVisualTheme(listOf(Color(0xFF27272A), Color(0xFFDC2626)), listOf(Color(0xFFFEE2E2), Color(0xFFFCA5A5)), Color(0xFFEF4444))
    "travel" -> CategoryVisualTheme(listOf(Color(0xFF0C2D48), Color(0xFF0284C7)), listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD)), Color(0xFF38BDF8))
    "cooking" -> CategoryVisualTheme(listOf(Color(0xFF3E1C0A), Color(0xFFC2410C)), listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA)), Color(0xFFEA580C))
    "health" -> CategoryVisualTheme(listOf(Color(0xFF09362C), Color(0xFF059669)), listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0)), Color(0xFF10B981))
    "design" -> CategoryVisualTheme(listOf(Color(0xFF36124A), Color(0xFFA21CAF)), listOf(Color(0xFFFAE8FF), Color(0xFFF5D0FE)), Color(0xFFD946EF))
    "books" -> CategoryVisualTheme(listOf(Color(0xFF2F1D14), Color(0xFF92400E)), listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A)), Color(0xFFD97706))
    "realestate" -> CategoryVisualTheme(listOf(Color(0xFF142B3B), Color(0xFF0F766E)), listOf(Color(0xFFCCFBF1), Color(0xFF99F6E4)), Color(0xFF14B8A6))
    "religion" -> CategoryVisualTheme(listOf(Color(0xFF0B3529), Color(0xFF047857)), listOf(Color(0xFFECFDF5), Color(0xFFA7F3D0)), Color(0xFF10B981))
    "stickers" -> CategoryVisualTheme(listOf(Color(0xFF3D2508), Color(0xFFCA8A04)), listOf(Color(0xFFFEF9C3), Color(0xFFFEF08A)), Color(0xFFEAB308))
    "marketing" -> CategoryVisualTheme(listOf(Color(0xFF3E1133), Color(0xFFBE185D)), listOf(Color(0xFFFCE7F3), Color(0xFFFBCFE8)), Color(0xFFF43F5E))
    "languages" -> CategoryVisualTheme(listOf(Color(0xFF1A2250), Color(0xFF4F46E5)), listOf(Color(0xFFE0E7FF), Color(0xFFC7D2FE)), Color(0xFF818CF8))
    "science" -> CategoryVisualTheme(listOf(Color(0xFF0B253A), Color(0xFF0E7490)), listOf(Color(0xFFCFFAFE), Color(0xFFA5F3FC)), Color(0xFF22D3EE))
    "entertainment", "music" -> CategoryVisualTheme(listOf(Color(0xFF3D133C), Color(0xFF661A5D)), listOf(Color(0xFFFCE7F3), Color(0xFFFBCFE8)), Color(0xFFEC4899))
    "vip", "crown" -> CategoryVisualTheme(listOf(Color(0xFF3B2809), Color(0xFFA16207)), listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A)), CrownGold)
    "rocket" -> CategoryVisualTheme(listOf(Color(0xFF161D4C), Color(0xFF4338CA)), listOf(Color(0xFFE0E7FF), Color(0xFFC7D2FE)), NeonBlueEnd)
    "podcast" -> CategoryVisualTheme(listOf(Color(0xFF2E1047), Color(0xFF7E22CE)), listOf(Color(0xFFF3E8FF), Color(0xFFE9D5FF)), Color(0xFFA855F7))
    else -> CategoryVisualTheme(listOf(Color(0xFF0C312D), Color(0xFF104F45)), listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0)), Color(0xFF10B981))
  }

@Composable
fun CategoryIcon3D(
  iconKey: String,
  modifier: Modifier = Modifier,
  size: Dp = 54.dp,
) {
  val key = iconKey.lowercase()
  when (key) {
    "crown" -> CrownIcon3D(modifier = modifier, size = size)
    "rocket" -> RocketIllustration3D(modifier = modifier, size = size)
    "games", "apps", "movies", "anime", "tech", "general", "entertainment", "sports" -> {
      Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val glowR = (w * 0.52f).coerceAtLeast(1f)
        when (key) {
          "games" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x55A855F7), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.5f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            val pad =
              Path().apply {
                moveTo(w * 0.24f, h * 0.34f)
                lineTo(w * 0.76f, h * 0.34f)
                quadraticTo(w * 0.92f, h * 0.36f, w * 0.90f, h * 0.64f)
                quadraticTo(w * 0.86f, h * 0.80f, w * 0.72f, h * 0.74f)
                lineTo(w * 0.62f, h * 0.62f)
                lineTo(w * 0.38f, h * 0.62f)
                lineTo(w * 0.28f, h * 0.74f)
                quadraticTo(w * 0.14f, h * 0.80f, w * 0.10f, h * 0.64f)
                quadraticTo(w * 0.08f, h * 0.36f, w * 0.24f, h * 0.34f)
                close()
              }
            drawPath(pad, brush = Brush.verticalGradient(listOf(Color(0xFFC084FC), Color(0xFF7E22CE))))
            drawLine(Color(0xFF3B0764), Offset(w * 0.28f, h * 0.44f), Offset(w * 0.28f, h * 0.56f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
            drawLine(Color(0xFF3B0764), Offset(w * 0.22f, h * 0.50f), Offset(w * 0.34f, h * 0.50f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFDE047), radius = w * 0.036f, center = Offset(w * 0.70f, h * 0.43f))
            drawCircle(Color(0xFF4ADE80), radius = w * 0.036f, center = Offset(w * 0.70f, h * 0.56f))
            drawCircle(Color(0xFF60A5FA), radius = w * 0.036f, center = Offset(w * 0.63f, h * 0.50f))
            drawCircle(Color(0xFFF472B6), radius = w * 0.036f, center = Offset(w * 0.77f, h * 0.50f))
          }
          "apps" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x5522C55E), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.54f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.54f),
            )
            drawLine(Color(0xFF4ADE80), Offset(w * 0.34f, h * 0.22f), Offset(w * 0.40f, h * 0.34f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawLine(Color(0xFF4ADE80), Offset(w * 0.66f, h * 0.22f), Offset(w * 0.60f, h * 0.34f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawArc(
              brush = Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF16A34A))),
              startAngle = 180f,
              sweepAngle = 180f,
              useCenter = true,
              topLeft = Offset(w * 0.22f, h * 0.30f),
              size = Size(w * 0.56f, h * 0.54f),
            )
            drawRoundRect(
              brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))),
              topLeft = Offset(w * 0.22f, h * 0.59f),
              size = Size(w * 0.56f, h * 0.22f),
              cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            )
            drawCircle(Color(0xFF052E16), radius = w * 0.042f, center = Offset(w * 0.38f, h * 0.45f))
            drawCircle(Color(0xFF052E16), radius = w * 0.042f, center = Offset(w * 0.62f, h * 0.45f))
          }
          "movies" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x55EF4444), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.52f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.52f),
            )
            drawRoundRect(
              brush = Brush.verticalGradient(listOf(Color(0xFFF87171), Color(0xFFB91C1C))),
              topLeft = Offset(w * 0.16f, h * 0.36f),
              size = Size(w * 0.68f, h * 0.44f),
              cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            )
            rotate(-14f, pivot = Offset(w * 0.16f, h * 0.36f)) {
              drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFFCA5A5), Color(0xFFEF4444))),
                topLeft = Offset(w * 0.16f, h * 0.21f),
                size = Size(w * 0.68f, h * 0.13f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
              )
            }
            val play =
              Path().apply {
                moveTo(w * 0.43f, h * 0.48f)
                lineTo(w * 0.62f, h * 0.58f)
                lineTo(w * 0.43f, h * 0.68f)
                close()
              }
            drawPath(play, color = Color.White)
          }
          "anime" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x55F97316), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.5f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            drawCircle(brush = Brush.verticalGradient(listOf(Color(0xFFFDBA74), Color(0xFFEA580C))), radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.52f))
            drawCircle(color = Color(0xFFFFEDD5), radius = w * 0.21f, center = Offset(w * 0.5f, h * 0.56f))
            val hair =
              Path().apply {
                moveTo(w * 0.26f, h * 0.50f)
                lineTo(w * 0.24f, h * 0.30f)
                lineTo(w * 0.38f, h * 0.36f)
                lineTo(w * 0.50f, h * 0.20f)
                lineTo(w * 0.62f, h * 0.36f)
                lineTo(w * 0.76f, h * 0.30f)
                lineTo(w * 0.74f, h * 0.50f)
                lineTo(w * 0.62f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.50f)
                lineTo(w * 0.38f, h * 0.44f)
                close()
              }
            drawPath(hair, color = Color(0xFF1E293B))
            drawCircle(color = Color(0xFFEA580C), radius = w * 0.036f, center = Offset(w * 0.42f, h * 0.58f))
            drawCircle(color = Color(0xFFEA580C), radius = w * 0.036f, center = Offset(w * 0.58f, h * 0.58f))
          }
          "tech" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x5506B6D4), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.5f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            val pinColor = Color(0xFF67E8F9)
            for (i in 0..2) {
              val p = w * (0.35f + i * 0.15f)
              drawLine(pinColor, Offset(p, h * 0.16f), Offset(p, h * 0.28f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
              drawLine(pinColor, Offset(p, h * 0.72f), Offset(p, h * 0.84f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
              drawLine(pinColor, Offset(w * 0.16f, p), Offset(w * 0.28f, p), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
              drawLine(pinColor, Offset(w * 0.72f, p), Offset(w * 0.84f, p), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            }
            drawRoundRect(
              brush = Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF0284C7))),
              topLeft = Offset(w * 0.26f, h * 0.26f),
              size = Size(w * 0.48f, h * 0.48f),
              cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            )
            drawRoundRect(color = Color(0xFF082F49), topLeft = Offset(w * 0.36f, h * 0.36f), size = Size(w * 0.28f, h * 0.28f), cornerRadius = CornerRadius(w * 0.05f, w * 0.05f))
            drawCircle(Color(0xFF67E8F9), radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.5f))
          }
          "general" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x5510B981), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.5f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            drawRoundRect(brush = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669))), topLeft = Offset(w * 0.34f, h * 0.22f), size = Size(w * 0.50f, h * 0.38f), cornerRadius = CornerRadius(w * 0.14f, w * 0.14f))
            drawRoundRect(brush = Brush.linearGradient(listOf(Color(0xFF6EE7B7), Color(0xFF10B981))), topLeft = Offset(w * 0.16f, h * 0.42f), size = Size(w * 0.54f, h * 0.38f), cornerRadius = CornerRadius(w * 0.14f, w * 0.14f))
            drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.33f, h * 0.61f))
            drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.43f, h * 0.61f))
            drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.53f, h * 0.61f))
          }
          "entertainment" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x55EC4899), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.5f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            drawCircle(brush = Brush.verticalGradient(listOf(Color(0xFFF472B6), Color(0xFFDB2777))), radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f))
            drawCircle(Color(0xFF4A044E), radius = w * 0.042f, center = Offset(w * 0.39f, h * 0.44f))
            drawCircle(Color(0xFF4A044E), radius = w * 0.042f, center = Offset(w * 0.61f, h * 0.44f))
            drawArc(
              color = Color(0xFF4A044E),
              startAngle = 20f,
              sweepAngle = 140f,
              useCenter = false,
              topLeft = Offset(w * 0.34f, h * 0.46f),
              size = Size(w * 0.32f, h * 0.24f),
              style = Stroke(width = w * 0.055f, cap = StrokeCap.Round),
            )
          }
          "sports" -> {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0x553B82F6), Color.Transparent),
                  center = Offset(w * 0.5f, h * 0.5f),
                  radius = glowR,
                ),
              radius = glowR,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            val ballR = (w * 0.45f).coerceAtLeast(1f)
            drawCircle(
              brush = Brush.radialGradient(listOf(Color(0xFF93C5FD), Color(0xFF2563EB), Color(0xFF1E3A8A)), center = Offset(w * 0.42f, h * 0.40f), radius = ballR),
              radius = w * 0.34f,
              center = Offset(w * 0.5f, h * 0.5f),
            )
            val pent =
              Path().apply {
                moveTo(w * 0.50f, h * 0.38f)
                lineTo(w * 0.61f, h * 0.46f)
                lineTo(w * 0.57f, h * 0.59f)
                lineTo(w * 0.43f, h * 0.59f)
                lineTo(w * 0.39f, h * 0.46f)
                close()
              }
            drawPath(pent, color = Color(0xCCFFFFFF))
          }
        }
      }
    }
    else -> {
      val theme = categoryVisualTheme(key)
      val vector: ImageVector =
        when (key) {
          "series" -> Icons.Rounded.LiveTv
          "anime_movies" -> Icons.Rounded.Movie
          "programming" -> Icons.Rounded.Code
          "code_ai" -> Icons.Rounded.Psychology
          "education" -> Icons.Rounded.School
          "jobs" -> Icons.Rounded.Work
          "crypto" -> Icons.Rounded.CurrencyBitcoin
          "ecommerce" -> Icons.Rounded.Storefront
          "news" -> Icons.Rounded.Newspaper
          "business" -> Icons.Rounded.BusinessCenter
          "startups" -> Icons.Rounded.RocketLaunch
          "shopping" -> Icons.Rounded.ShoppingBag
          "cars" -> Icons.Rounded.DirectionsCar
          "travel" -> Icons.Rounded.FlightTakeoff
          "cooking" -> Icons.Rounded.Restaurant
          "health" -> Icons.Rounded.Favorite
          "design" -> Icons.Rounded.Palette
          "books" -> Icons.Rounded.MenuBook
          "realestate" -> Icons.Rounded.Apartment
          "stickers" -> Icons.Rounded.EmojiEmotions
          "marketing" -> Icons.Rounded.Campaign
          "languages" -> Icons.Rounded.Translate
          "science" -> Icons.Rounded.Science
          "religion" -> Icons.Rounded.AutoAwesome
          "vip" -> Icons.Rounded.WorkspacePremium
          "podcast" -> Icons.Rounded.Headphones
          "music" -> Icons.Rounded.MusicNote
          "verified" -> Icons.Rounded.Verified
          else -> Icons.Rounded.Bolt
        }
      Box(
        modifier =
          modifier
            .size(size)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                listOf(theme.accent.copy(alpha = 0.55f), theme.accent.copy(alpha = 0.14f), Color.Transparent)
              )
            ),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .size(size * 0.72f)
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.verticalGradient(listOf(theme.accent, theme.accent.copy(alpha = 0.72f))))
              .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = vector,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.44f),
          )
        }
      }
    }
  }
}

private val base64CoverCache = LruCache<String, ImageBitmap>(40)

@Composable
fun rememberBase64ImageBitmap(dataUri: String?): ImageBitmap? {
  val isDataUri = !dataUri.isNullOrBlank() && dataUri.startsWith("data:image/", ignoreCase = true)
  val key = if (isDataUri) dataUri!!.hashCode().toString() + "_" + dataUri.length else null
  val cached = remember(key) { key?.let { base64CoverCache.get(it) } }
  val decoded by
    produceState<ImageBitmap?>(initialValue = cached, key1 = dataUri) {
      if (!isDataUri || dataUri == null || key == null) {
        value = null
      } else {
        val hit = base64CoverCache.get(key)
        if (hit != null) {
          value = hit
        } else {
          val bmp =
            withContext(Dispatchers.Default) {
              runCatching {
                val base64Part = dataUri.substringAfter("base64,", "")
                if (base64Part.isNotEmpty()) {
                  val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                  BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } else {
                  null
                }
              }.getOrNull()
            }
          if (bmp != null) {
            base64CoverCache.put(key, bmp)
          }
          value = bmp
        }
      }
    }
  return decoded
}

@Composable
fun GroupAvatarArt(
  iconKey: String,
  imageUrl: String? = null,
  size: Dp = 56.dp,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val theme = categoryVisualTheme(iconKey)
  val borderBrush = Brush.linearGradient(listOf(NeonBlueEnd.copy(alpha = 0.75f), PurpleAccentEnd.copy(alpha = 0.75f)))
  val base64Bitmap = rememberBase64ImageBitmap(imageUrl)

  Box(
    modifier =
      modifier
        .size(size)
        .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), ambientColor = NeonBlueStart, spotColor = PurpleAccentStart)
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.linearGradient(theme.darkBg))
        .border(1.5.dp, borderBrush, RoundedCornerShape(16.dp)),
    contentAlignment = Alignment.Center,
  ) {
    when {
      base64Bitmap != null -> {
        Image(
          bitmap = base64Bitmap,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      !imageUrl.isNullOrBlank() && imageUrl.startsWith("https://", ignoreCase = true) -> {
        val request =
          remember(imageUrl) {
            ImageRequest.Builder(context)
              .data(imageUrl)
              .memoryCachePolicy(CachePolicy.ENABLED)
              .diskCachePolicy(CachePolicy.ENABLED)
              .crossfade(true)
              .build()
          }
        SubcomposeAsyncImage(
          model = request,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
          loading = { CategoryIcon3D(iconKey = iconKey, size = size * 0.78f) },
          error = { CategoryIcon3D(iconKey = iconKey, size = size * 0.78f) },
        )
      }
      else -> {
        CategoryIcon3D(iconKey = iconKey, size = size * 0.78f)
      }
    }
  }
}

@Composable
fun GroupCoverImage(
  coverSource: String?,
  iconKey: String,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
  fallbackIconSize: Dp = 44.dp,
) {
  val context = LocalContext.current
  val theme = categoryVisualTheme(iconKey)
  val base64Bitmap = rememberBase64ImageBitmap(coverSource)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .background(Brush.linearGradient(theme.darkBg)),
    contentAlignment = Alignment.Center,
  ) {
    when {
      base64Bitmap != null -> {
        Image(
          bitmap = base64Bitmap,
          contentDescription = contentDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      !coverSource.isNullOrBlank() && coverSource.startsWith("https://", ignoreCase = true) -> {
        val request =
          remember(coverSource) {
            ImageRequest.Builder(context)
              .data(coverSource)
              .memoryCachePolicy(CachePolicy.ENABLED)
              .diskCachePolicy(CachePolicy.ENABLED)
              .crossfade(true)
              .build()
          }
        SubcomposeAsyncImage(
          model = request,
          contentDescription = contentDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
          loading = {
            Box(
              modifier = Modifier.fillMaxSize().background(Brush.linearGradient(theme.darkBg)),
              contentAlignment = Alignment.Center,
            ) {
              CategoryIcon3D(iconKey = iconKey, size = fallbackIconSize)
            }
          },
          error = {
            Box(
              modifier = Modifier.fillMaxSize().background(Brush.linearGradient(theme.darkBg)),
              contentAlignment = Alignment.Center,
            ) {
              CategoryIcon3D(iconKey = iconKey, size = fallbackIconSize)
            }
          },
        )
      }
      else -> {
        CategoryIcon3D(iconKey = iconKey, size = fallbackIconSize)
      }
    }
  }
}

@Composable
fun QrCodeImage(
  content: String,
  size: Dp = 210.dp,
  modifier: Modifier = Modifier,
) {
  val bitmap: ImageBitmap? =
    remember(content) {
      runCatching {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512, hints)
        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
          val offset = y * w
          for (x in 0 until w) {
            pixels[offset + x] = if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
          }
        }
        Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
      }.getOrNull()
    }

  if (bitmap != null) {
    Box(
      modifier =
        modifier
          .size(size)
          .clip(RoundedCornerShape(16.dp))
          .background(Color.White)
          .border(2.dp, NeonBlueEnd, RoundedCornerShape(16.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        bitmap = bitmap,
        contentDescription = content,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Fit,
      )
    }
  }
}
