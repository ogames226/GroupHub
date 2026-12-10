package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GroupCategory
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldLight
import com.example.ui.theme.NeonBlueEnd
import com.example.ui.theme.NeonBlueStart
import com.example.ui.theme.PurpleAccentEnd
import com.example.ui.theme.PurpleAccentStart
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.VerifiedBlue
import com.example.ui.theme.WhatsAppGreen

@Composable
fun WhatsAppBadgeIcon(
  modifier: Modifier = Modifier,
  size: Dp = 28.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h * 0.47f
    val r = w * 0.42f

    // Outer white ring & green circle
    drawCircle(
      color = Color.White,
      radius = r * 1.08f,
      center = Offset(cx, cy),
    )
    // Speech tail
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

    // Handset silhouette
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
    // Band at base
    drawRoundRect(
      color = Color(0xFFB45309),
      topLeft = Offset(w * 0.14f, h * 0.78f),
      size = Size(w * 0.72f, h * 0.12f),
      cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
    )
    // Center diamond gem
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

    // Soft glow behind rocket
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(0x6638D4FF), Color(0x227B3FE4), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.5f),
          radius = w * 0.55f,
        ),
      radius = w * 0.55f,
      center = Offset(w * 0.5f, h * 0.5f),
    )

    rotate(degrees = -38f, pivot = Offset(w * 0.52f, h * 0.48f)) {
      // Exhaust flame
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

      // Left & right fins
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

      // Rocket body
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

      // Nose cone tip
      val nose =
        Path().apply {
          moveTo(w * 0.52f, h * 0.12f)
          quadraticTo(w * 0.61f, h * 0.20f, w * 0.63f, h * 0.29f)
          lineTo(w * 0.41f, h * 0.29f)
          quadraticTo(w * 0.43f, h * 0.20f, w * 0.52f, h * 0.12f)
          close()
        }
      drawPath(nose, brush = Brush.linearGradient(listOf(Color(0xFFFF5E7E), PurpleAccentEnd)))

      // Porthole window
      drawCircle(color = Color(0xFF1E3A8A), radius = w * 0.095f, center = Offset(w * 0.52f, h * 0.43f))
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF7DD3FC), NeonBlueStart)),
        radius = w * 0.068f,
        center = Offset(w * 0.52f, h * 0.43f),
      )
    }

    // Sparkles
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
    // Back person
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
    // Main front person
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
    // Plus badge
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

@Composable
fun CategoryIcon3D(
  category: GroupCategory,
  modifier: Modifier = Modifier,
  size: Dp = 54.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height

    when (category) {
      GroupCategory.GAMES -> {
        // Purple 3D Gamepad
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x55A855F7), Color.Transparent)),
          radius = w * 0.52f,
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
        // D-pad
        drawLine(Color(0xFF3B0764), Offset(w * 0.28f, h * 0.44f), Offset(w * 0.28f, h * 0.56f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawLine(Color(0xFF3B0764), Offset(w * 0.22f, h * 0.50f), Offset(w * 0.34f, h * 0.50f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        // Action buttons
        drawCircle(Color(0xFFFDE047), radius = w * 0.036f, center = Offset(w * 0.70f, h * 0.43f))
        drawCircle(Color(0xFF4ADE80), radius = w * 0.036f, center = Offset(w * 0.70f, h * 0.56f))
        drawCircle(Color(0xFF60A5FA), radius = w * 0.036f, center = Offset(w * 0.63f, h * 0.50f))
        drawCircle(Color(0xFFF472B6), radius = w * 0.036f, center = Offset(w * 0.77f, h * 0.50f))
      }

      GroupCategory.APPS -> {
        // Green 3D Android Robot Head
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x5522C55E), Color.Transparent)),
          radius = w * 0.52f,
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
        // Robot body hint
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))),
          topLeft = Offset(w * 0.22f, h * 0.59f),
          size = Size(w * 0.56f, h * 0.22f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        // Glowing eyes
        drawCircle(Color(0xFF052E16), radius = w * 0.042f, center = Offset(w * 0.38f, h * 0.45f))
        drawCircle(Color(0xFF052E16), radius = w * 0.042f, center = Offset(w * 0.62f, h * 0.45f))
      }

      GroupCategory.MOVIES -> {
        // Red 3D Clapperboard
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x55EF4444), Color.Transparent)),
          radius = w * 0.52f,
          center = Offset(w * 0.5f, h * 0.52f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFFF87171), Color(0xFFB91C1C))),
          topLeft = Offset(w * 0.16f, h * 0.36f),
          size = Size(w * 0.68f, h * 0.44f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        // Top clapper tilted
        rotate(-14f, pivot = Offset(w * 0.16f, h * 0.36f)) {
          drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFFCA5A5), Color(0xFFEF4444))),
            topLeft = Offset(w * 0.16f, h * 0.21f),
            size = Size(w * 0.68f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
          )
        }
        // Play triangle inside
        val play =
          Path().apply {
            moveTo(w * 0.43f, h * 0.48f)
            lineTo(w * 0.62f, h * 0.58f)
            lineTo(w * 0.43f, h * 0.68f)
            close()
          }
        drawPath(play, color = Color.White)
      }

      GroupCategory.ANIME -> {
        // Warm Orange/Amber 3D Anime Character Emblem
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x55F97316), Color.Transparent)),
          radius = w * 0.52f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
        // Glowing badge circle
        drawCircle(
          brush = Brush.verticalGradient(listOf(Color(0xFFFDBA74), Color(0xFFEA580C))),
          radius = w * 0.34f,
          center = Offset(w * 0.5f, h * 0.52f),
        )
        // Face
        drawCircle(color = Color(0xFFFFEDD5), radius = w * 0.21f, center = Offset(w * 0.5f, h * 0.56f))
        // Spiky anime hair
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
        // Expressive eyes
        drawCircle(color = Color(0xFFEA580C), radius = w * 0.036f, center = Offset(w * 0.42f, h * 0.58f))
        drawCircle(color = Color(0xFFEA580C), radius = w * 0.036f, center = Offset(w * 0.58f, h * 0.58f))
      }

      GroupCategory.TECH -> {
        // Cyan/Teal 3D Microchip CPU
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x5506B6D4), Color.Transparent)),
          radius = w * 0.52f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
        // Pins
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
        drawRoundRect(
          color = Color(0xFF082F49),
          topLeft = Offset(w * 0.36f, h * 0.36f),
          size = Size(w * 0.28f, h * 0.28f),
          cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        drawCircle(Color(0xFF67E8F9), radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.5f))
      }

      GroupCategory.GENERAL -> {
        // Green-Teal 3D Chat Bubbles
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x5510B981), Color.Transparent)),
          radius = w * 0.52f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
        drawRoundRect(
          brush = Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669))),
          topLeft = Offset(w * 0.34f, h * 0.22f),
          size = Size(w * 0.50f, h * 0.38f),
          cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        )
        drawRoundRect(
          brush = Brush.linearGradient(listOf(Color(0xFF6EE7B7), Color(0xFF10B981))),
          topLeft = Offset(w * 0.16f, h * 0.42f),
          size = Size(w * 0.54f, h * 0.38f),
          cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        )
        // 3 dots inside front bubble
        drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.33f, h * 0.61f))
        drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.43f, h * 0.61f))
        drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.53f, h * 0.61f))
      }

      GroupCategory.ENTERTAINMENT -> {
        // Magenta/Pink 3D Smiley Face
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x55EC4899), Color.Transparent)),
          radius = w * 0.52f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
        drawCircle(
          brush = Brush.verticalGradient(listOf(Color(0xFFF472B6), Color(0xFFDB2777))),
          radius = w * 0.34f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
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

      GroupCategory.SPORTS -> {
        // Royal Blue 3D Sports Ball
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0x553B82F6), Color.Transparent)),
          radius = w * 0.52f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color(0xFF93C5FD), Color(0xFF2563EB), Color(0xFF1E3A8A)),
            center = Offset(w * 0.42f, h * 0.40f),
            radius = w * 0.45f,
          ),
          radius = w * 0.34f,
          center = Offset(w * 0.5f, h * 0.5f),
        )
        // Pentagon center & seams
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
        drawLine(Color(0x99FFFFFF), Offset(w * 0.50f, h * 0.38f), Offset(w * 0.50f, h * 0.18f), strokeWidth = w * 0.03f)
        drawLine(Color(0x99FFFFFF), Offset(w * 0.61f, h * 0.46f), Offset(w * 0.80f, h * 0.40f), strokeWidth = w * 0.03f)
        drawLine(Color(0x99FFFFFF), Offset(w * 0.39f, h * 0.46f), Offset(w * 0.20f, h * 0.40f), strokeWidth = w * 0.03f)
      }
    }
  }
}

@Composable
fun GroupAvatarArt(
  avatarKey: String,
  category: GroupCategory,
  customImageUri: String? = null,
  size: Dp = 56.dp,
  modifier: Modifier = Modifier,
) {
  val borderBrush =
    when (avatarKey) {
      "infinity_crown" -> Brush.linearGradient(listOf(CrownGoldLight, NeonBlueEnd, PurpleAccentEnd))
      else -> Brush.linearGradient(listOf(NeonBlueEnd.copy(alpha = 0.7f), PurpleAccentEnd.copy(alpha = 0.7f)))
    }
  val bgColors =
    when (category) {
      GroupCategory.GAMES -> listOf(Color(0xFF1F1646), Color(0xFF2E1065))
      GroupCategory.APPS -> listOf(Color(0xFF0A2E26), Color(0xFF064E3B))
      GroupCategory.MOVIES -> listOf(Color(0xFF3A1220), Color(0xFF7F1D1D))
      GroupCategory.ANIME -> listOf(Color(0xFF3B1F0E), Color(0xFF7C2D12))
      GroupCategory.TECH -> listOf(Color(0xFF0B2C3D), Color(0xFF0E7490))
      GroupCategory.GENERAL -> listOf(Color(0xFF0C2B2B), Color(0xFF065F46))
      GroupCategory.ENTERTAINMENT -> listOf(Color(0xFF39123B), Color(0xFF831843))
      GroupCategory.SPORTS -> listOf(Color(0xFF0F234A), Color(0xFF1E3A8A))
    }

  Box(
    modifier =
      modifier
        .size(size)
        .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), ambientColor = NeonBlueStart, spotColor = PurpleAccentStart)
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.linearGradient(bgColors))
        .border(1.5.dp, borderBrush, RoundedCornerShape(16.dp)),
    contentAlignment = Alignment.Center,
  ) {
    if (!customImageUri.isNullOrBlank()) {
      AsyncImage(
        model = customImageUri,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (avatarKey == "infinity_crown") {
      Box(
        modifier = Modifier.fillMaxSize().padding(6.dp),
        contentAlignment = Alignment.Center,
      ) {
        CrownIcon3D(size = size * 0.68f)
      }
    } else if (avatarKey == "grouphub_logo") {
      Image(
        painter = painterResource(id = R.drawable.img_grouphub_logo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      CategoryIcon3D(category = category, size = size * 0.78f)
    }
  }
}
