package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NeuroBriefDarkColorScheme =
  darkColorScheme(
    primary = ElectricBlueAccent,
    onPrimary = ElectricBlueOnPrimary,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlueOnContainer,
    secondary = IceBlueSecondary,
    onSecondary = Color(0xFF041421),
    tertiary = DeepCobaltTertiary,
    background = ObsidianBlackBg,
    onBackground = AlabasterInk,
    surface = ObsidianBlackSurface,
    onSurface = AlabasterInk,
    surfaceVariant = ObsidianBlackContainer,
    onSurfaceVariant = MutedSlateInk,
    surfaceContainerLowest = ObsidianBlackBg,
    surfaceContainerLow = ObsidianBlackSurface,
    surfaceContainer = ObsidianBlackContainer,
    surfaceContainerHigh = ObsidianBlackHigh,
    outline = ObsidianBlueOutline,
    outlineVariant = Color(0xFF162036),
  )

private val NeuroBriefLightColorScheme =
  lightColorScheme(
    primary = CobaltBlueLight,
    onPrimary = Color.White,
    primaryContainer = CobaltBlueContainerLight,
    onPrimaryContainer = CobaltBlueOnContainerLight,
    secondary = SkyBlueLight,
    onSecondary = Color.White,
    tertiary = IndigoLight,
    background = DaylightBackground,
    onBackground = LetterpressInk,
    surface = DaylightSurface,
    onSurface = LetterpressInk,
    surfaceVariant = DaylightSurfaceContainer,
    onSurfaceVariant = LetterpressMuted,
    surfaceContainerLowest = DaylightSurface,
    surfaceContainerLow = DaylightBackground,
    surfaceContainer = DaylightSurfaceContainer,
    surfaceContainerHigh = DaylightSurfaceHigh,
    outline = DaylightOutline,
    outlineVariant = Color(0xFFDCE6F4),
  )

private val NeuroBriefShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun NeuroBriefTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) NeuroBriefDarkColorScheme else NeuroBriefLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = NeuroBriefTypography,
    shapes = NeuroBriefShapes,
    content = content,
  )
}
