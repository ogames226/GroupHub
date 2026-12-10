package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.i18n.AppLanguage

private val GroupHubDarkScheme =
  darkColorScheme(
    primary = NeonBlueStart,
    onPrimary = Color.White,
    secondary = PurpleAccentStart,
    onSecondary = Color.White,
    tertiary = NeonBlueEnd,
    background = DarkBgTop,
    onBackground = DarkTextPrimary,
    surface = DarkSurfaceGlass,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardBorder,
    error = BadgeRed,
  )

private val GroupHubLightScheme =
  lightColorScheme(
    primary = NeonBlueStart,
    onPrimary = Color.White,
    secondary = PurpleAccentStart,
    onSecondary = Color.White,
    tertiary = NeonBlueEnd,
    background = LightBgTop,
    onBackground = LightTextPrimary,
    surface = LightSurfaceGlass,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightCardBorder,
    error = BadgeRed,
  )

@Composable
fun GroupHubTheme(
  darkTheme: Boolean = true,
  language: AppLanguage = AppLanguage.ARABIC,
  content: @Composable () -> Unit,
) {
  val groupHubColors = if (darkTheme) DarkGroupHubColors else LightGroupHubColors
  val colorScheme = if (darkTheme) GroupHubDarkScheme else GroupHubLightScheme
  val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
  val typography = createGroupHubTypography(isArabic = language == AppLanguage.ARABIC)

  CompositionLocalProvider(
    LocalGroupHubColors provides groupHubColors,
    LocalLayoutDirection provides layoutDirection,
  ) {
    MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
  }
}
