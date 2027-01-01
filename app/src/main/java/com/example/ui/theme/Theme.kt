package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = ForestEmerald,
  onPrimary = Color.White,
  primaryContainer = LeafMint,
  onPrimaryContainer = DeepCanopy,
  secondary = HarvestAmber,
  onSecondary = Color.White,
  secondaryContainer = SunbeamCream,
  onSecondaryContainer = DeepBark,
  tertiary = SoilTerracotta,
  onTertiary = Color.White,
  tertiaryContainer = TealMist,
  onTertiaryContainer = Color(0xFF042F2E),
  background = RicePaper,
  onBackground = InkForest,
  surface = RicePaper,
  onSurface = InkForest,
  surfaceVariant = SoftSageSurface,
  onSurfaceVariant = MutedSageInk,
  surfaceContainerLowest = WarmWhite,
  surfaceContainerLow = Color(0xFFF6F4EC),
  surfaceContainer = MistSurface,
  surfaceContainerHigh = SoftSageSurface,
  surfaceContainerHighest = Color(0xFFDEE6DC),
  outline = HairlineSage,
  outlineVariant = Color(0xFFE4E8E0),
  error = ErrorCrimson,
  onError = Color.White,
  errorContainer = ErrorContainerLight,
  onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
  primary = BrightLeaf,
  onPrimary = DeepCanopy,
  primaryContainer = Color(0xFF1A472C),
  onPrimaryContainer = LeafMint,
  secondary = SoftAmber,
  onSecondary = DeepBark,
  secondaryContainer = Color(0xFF5C3404),
  onSecondaryContainer = SunbeamCream,
  tertiary = SoftTeal,
  onTertiary = Color(0xFF042F2E),
  tertiaryContainer = Color(0xFF134E4A),
  onTertiaryContainer = TealMist,
  background = NightPaddy,
  onBackground = LightDewText,
  surface = NightPaddy,
  onSurface = LightDewText,
  surfaceVariant = RaisedMoss,
  onSurfaceVariant = MutedDewText,
  surfaceContainerLowest = Color(0xFF09110C),
  surfaceContainerLow = DeepMossCard,
  surfaceContainer = Color(0xFF17291F),
  surfaceContainerHigh = RaisedMoss,
  surfaceContainerHighest = Color(0xFF253C2F),
  outline = DarkOutline,
  outlineVariant = Color(0xFF23352A),
  error = ErrorLight,
  onError = Color(0xFF690005),
  errorContainer = ErrorContainerDark,
  onErrorContainer = ErrorContainerLight,
)

val SmartSaaoShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SmartSaaoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = SmartSaaoShapes,
    content = content,
  )
}
