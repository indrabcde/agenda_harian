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
    primary = CobaltPrimaryLight,
    onPrimary = Color(0xFF0A1D56),
    primaryContainer = CobaltPrimary,
    onPrimaryContainer = CobaltContainer,
    secondary = CoralSecondaryLight,
    secondaryContainer = Color(0xFF4F2418),
    onSecondaryContainer = CoralContainer,
    background = AgendaCanvasDark,
    onBackground = AgendaOnSurfaceDark,
    surface = AgendaSurfaceDark,
    onSurface = AgendaOnSurfaceDark,
    surfaceVariant = AgendaCardMutedDark,
    onSurfaceVariant = AgendaOnSurfaceVariantDark,
    outline = AgendaOutlineDark,
    outlineVariant = AgendaOutlineVariantDark,
    error = AgendaErrorDark,
    errorContainer = AgendaErrorContainerDark,
    onErrorContainer = AgendaErrorDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = CoralSecondary,
    onSecondary = Color.White,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = CoralSecondary,
    background = AgendaCanvasLight,
    onBackground = AgendaOnSurfaceLight,
    surface = AgendaSurfaceLight,
    onSurface = AgendaOnSurfaceLight,
    surfaceVariant = AgendaCardMutedLight,
    onSurfaceVariant = AgendaOnSurfaceVariantLight,
    outline = AgendaOutlineLight,
    outlineVariant = AgendaOutlineVariantLight,
    error = AgendaErrorLight,
    errorContainer = AgendaErrorContainerLight,
    onErrorContainer = AgendaErrorLight,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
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
