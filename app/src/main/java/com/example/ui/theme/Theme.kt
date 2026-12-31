package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CampusFitLightColorScheme = lightColorScheme(
  primary = CampusForest,
  onPrimary = CampusWhite,
  primaryContainer = CampusLime,
  onPrimaryContainer = CampusForestInk,
  secondary = CampusWater,
  onSecondary = CampusWhite,
  secondaryContainer = CampusWaterSoft,
  onSecondaryContainer = CampusForestInk,
  tertiary = CampusLimePressed,
  onTertiary = CampusForestInk,
  tertiaryContainer = CampusLimeSoft,
  onTertiaryContainer = CampusForestInk,
  background = CampusOffWhite,
  onBackground = CampusForestInk,
  surface = CampusOffWhite,
  onSurface = CampusForestInk,
  surfaceVariant = CampusSageSurface,
  onSurfaceVariant = CampusMutedGreen,
  surfaceContainerLowest = CampusWhite,
  surfaceContainerLow = CampusOffWhite,
  surfaceContainer = CampusSageSurface,
  surfaceContainerHigh = CampusTrack,
  surfaceContainerHighest = CampusBorder,
  outline = CampusBorder,
  outlineVariant = CampusTrack,
  error = CampusError,
  onError = CampusWhite,
  errorContainer = CampusErrorSoft,
  onErrorContainer = CampusError,
)

private val CampusFitDarkColorScheme = darkColorScheme(
  primary = CampusLime,
  onPrimary = CampusForestInk,
  primaryContainer = CampusDarkSurfaceHigh,
  onPrimaryContainer = CampusLime,
  secondary = CampusLimeSoft,
  onSecondary = CampusForestInk,
  secondaryContainer = CampusDarkSurfaceHigh,
  onSecondaryContainer = CampusDarkOnBg,
  tertiary = CampusLime,
  onTertiary = CampusForestInk,
  tertiaryContainer = CampusDarkSurfaceHigh,
  onTertiaryContainer = CampusLimeSoft,
  background = CampusDarkBg,
  onBackground = CampusDarkOnBg,
  surface = CampusDarkBg,
  onSurface = CampusDarkOnBg,
  surfaceVariant = CampusDarkSurface,
  onSurfaceVariant = CampusDarkMuted,
  surfaceContainerLowest = CampusDarkSurface,
  surfaceContainerLow = CampusDarkBg,
  surfaceContainer = CampusDarkSurface,
  surfaceContainerHigh = CampusDarkSurfaceHigh,
  surfaceContainerHighest = CampusDarkOutline,
  outline = CampusDarkOutline,
  outlineVariant = CampusDarkSurfaceHigh,
  error = CampusDarkError,
  onError = CampusDarkErrorSoft,
  errorContainer = CampusDarkErrorSoft,
  onErrorContainer = CampusDarkError,
)

@Immutable
data class CampusFitExtraColors(
  val lime: Color,
  val limeSoft: Color,
  val onLime: Color,
  val water: Color,
  val waterSoft: Color,
  val border: Color,
  val ringTrack: Color,
  val cardSurface: Color,
)

private val LightExtraColors = CampusFitExtraColors(
  lime = CampusLime,
  limeSoft = CampusLimeSoft,
  onLime = CampusForestInk,
  water = CampusWater,
  waterSoft = CampusWaterSoft,
  border = CampusBorder,
  ringTrack = CampusTrack,
  cardSurface = CampusWhite,
)

private val DarkExtraColors = CampusFitExtraColors(
  lime = CampusLime,
  limeSoft = CampusDarkSurfaceHigh,
  onLime = CampusForestInk,
  water = CampusLimeSoft,
  waterSoft = CampusDarkSurfaceHigh,
  border = CampusDarkOutline,
  ringTrack = CampusDarkSurfaceHigh,
  cardSurface = CampusDarkSurface,
)

val LocalCampusFitColors = staticCompositionLocalOf { LightExtraColors }

object CampusFitColors {
  val current: CampusFitExtraColors
    @Composable get() = LocalCampusFitColors.current
}

val CampusFitShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampusFitTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) CampusFitDarkColorScheme else CampusFitLightColorScheme
  val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

  CompositionLocalProvider(LocalCampusFitColors provides extraColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CampusFitTypography,
      shapes = CampusFitShapes,
      content = content,
    )
  }
}
