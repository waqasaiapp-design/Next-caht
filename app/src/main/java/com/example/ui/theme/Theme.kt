package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NexaDarkColorScheme = darkColorScheme(
  primary = NexaCyan,
  onPrimary = NexaNavyDark,
  primaryContainer = NexaCyanContainer,
  onPrimaryContainer = NexaCyanLight,

  secondary = NexaPurple,
  onSecondary = Color.White,
  secondaryContainer = NexaPurpleContainer,
  onSecondaryContainer = NexaPurpleLight,

  tertiary = NexaGreen,
  onTertiary = Color.White,

  background = NexaNavyDark,
  onBackground = NexaTextPrimary,

  surface = NexaNavySurface,
  onSurface = NexaTextPrimary,

  surfaceVariant = NexaNavySurfaceVariant,
  onSurfaceVariant = NexaTextSecondary,

  outline = NexaNavyBorder,
  error = NexaRose
)

val NexaLightColorScheme = lightColorScheme(
  primary = NexaCyanDark,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFCCF7FA),
  onPrimaryContainer = Color(0xFF00363D),

  secondary = NexaPurple,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFF3E8FF),
  onSecondaryContainer = NexaPurpleDark,

  tertiary = Color(0xFF059669),
  onTertiary = Color.White,

  background = NexaLightBg,
  onBackground = NexaLightText,

  surface = NexaLightSurface,
  onSurface = NexaLightText,

  surfaceVariant = NexaLightSurfaceVariant,
  onSurfaceVariant = NexaLightTextSecondary,

  outline = Color(0xFFCBD5E1),
  error = NexaRose
)

@Composable
fun NexaChatTheme(
  darkTheme: Boolean = true, // Default to sleek Navy Dark mode for NexaChat
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) NexaDarkColorScheme else NexaLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  NexaChatTheme(darkTheme = darkTheme, content = content)
}
