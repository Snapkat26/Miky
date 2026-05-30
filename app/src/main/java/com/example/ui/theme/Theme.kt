package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = GeoBlue,
    onPrimary = Color.White,
    secondary = GeoIndigo,
    onSecondary = Color.White,
    tertiary = GeoEmerald,
    background = GeoBlack,
    onBackground = Color.White,
    surface = GeoDarkSlate,
    onSurface = Color.White,
    surfaceVariant = GeoMediumGrey,
    onSurfaceVariant = GeoTextMuted
  )

private val LightColorScheme =
  lightColorScheme(
    primary = GeoBlue,
    onPrimary = Color.White,
    secondary = GeoIndigo,
    onSecondary = Color.White,
    tertiary = GeoEmerald,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF9FAFB),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFF4B5563)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
