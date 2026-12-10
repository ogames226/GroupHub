package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand & Neon Accent Palette (exact match to GroupHub reference)
val NeonBlueStart = Color(0xFF1E90FF)
val NeonBlueEnd = Color(0xFF2EC4FF)
val NeonCyanGlow = Color(0xFF38D4FF)

val PurpleAccentStart = Color(0xFF6B3FE8)
val PurpleAccentEnd = Color(0xFFB24BF3)
val MagentaAccent = Color(0xFFD946EF)

val WhatsAppGreen = Color(0xFF25D366)
val TelegramBlue = Color(0xFF229ED9)
val VerifiedBlue = Color(0xFF1DA1F2)
val CrownGold = Color(0xFFFFB800)
val CrownGoldLight = Color(0xFFFFE066)
val BadgeRed = Color(0xFFFF3B5C)

// Dark Mode Cosmic Palette
val DarkBgTop = Color(0xFF060A1E)
val DarkBgMid = Color(0xFF09102A)
val DarkBgBottom = Color(0xFF070C22)
val DarkSurfaceGlass = Color(0xCC111938)
val DarkSurfaceElevated = Color(0xE6162147)
val DarkCardBorder = Color(0x26FFFFFF)
val DarkGlowBlue = Color(0x401E90FF)
val DarkGlowPurple = Color(0x408B3FE4)
val DarkTextPrimary = Color(0xFFF8FAFF)
val DarkTextSecondary = Color(0xFF9BA8C7)
val DarkTextMuted = Color(0xFF6B7AA1)
val DarkNavDock = Color(0xF20D1430)

// Light Mode Frost Sky Palette
val LightBgTop = Color(0xFFF3F7FF)
val LightBgMid = Color(0xFFEDF2FE)
val LightBgBottom = Color(0xFFE6EEFC)
val LightSurfaceGlass = Color(0xF2FFFFFF)
val LightSurfaceElevated = Color(0xFFFFFFFF)
val LightCardBorder = Color(0xFFD4E0F7)
val LightGlowBlue = Color(0x241E90FF)
val LightGlowPurple = Color(0x207B3FE4)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)
val LightTextMuted = Color(0xFF64748B)
val LightNavDock = Color(0xFAFFFFFF)

@Immutable
data class GroupHubColors(
  val isDark: Boolean,
  val bgTop: Color,
  val bgMid: Color,
  val bgBottom: Color,
  val surfaceGlass: Color,
  val surfaceElevated: Color,
  val cardBorder: Color,
  val subtleDivider: Color,
  val glowBlue: Color,
  val glowPurple: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val navDock: Color,
  val chipInactiveBg: Color,
  val inputBg: Color,
  val primaryBlueStart: Color = NeonBlueStart,
  val primaryBlueEnd: Color = NeonBlueEnd,
  val purpleStart: Color = PurpleAccentStart,
  val purpleEnd: Color = PurpleAccentEnd,
)

val DarkGroupHubColors =
  GroupHubColors(
    isDark = true,
    bgTop = DarkBgTop,
    bgMid = DarkBgMid,
    bgBottom = DarkBgBottom,
    surfaceGlass = DarkSurfaceGlass,
    surfaceElevated = DarkSurfaceElevated,
    cardBorder = DarkCardBorder,
    subtleDivider = Color(0x18FFFFFF),
    glowBlue = DarkGlowBlue,
    glowPurple = DarkGlowPurple,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textMuted = DarkTextMuted,
    navDock = DarkNavDock,
    chipInactiveBg = Color(0xFF151E3F),
    inputBg = Color(0xB3121A38),
  )

val LightGroupHubColors =
  GroupHubColors(
    isDark = false,
    bgTop = LightBgTop,
    bgMid = LightBgMid,
    bgBottom = LightBgBottom,
    surfaceGlass = LightSurfaceGlass,
    surfaceElevated = LightSurfaceElevated,
    cardBorder = LightCardBorder,
    subtleDivider = Color(0xFFE2E8F0),
    glowBlue = LightGlowBlue,
    glowPurple = LightGlowPurple,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    navDock = LightNavDock,
    chipInactiveBg = Color(0xFFE2EAFC),
    inputBg = Color(0xFFFFFFFF),
  )

val LocalGroupHubColors = staticCompositionLocalOf { DarkGroupHubColors }
