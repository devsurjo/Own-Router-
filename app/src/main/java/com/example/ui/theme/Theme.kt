package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CyberPrimary,
    secondary = CyberSecondary,
    tertiary = CyberTertiary,
    background = CyberBlack,
    surface = CyberDarkBg,
    onPrimary = TextWhite,
    onSecondary = CyberBlack,
    onTertiary = CyberBlack,
    onBackground = TextWhite,
    onSurface = TextWhite
  )

private val LightColorScheme =
  darkColorScheme( // We prefer a consistent gaming dark theme for NetPilot, so we can use a stylish dark UI as default
    primary = CyberPrimary,
    secondary = CyberSecondary,
    tertiary = CyberTertiary,
    background = CyberBlack,
    surface = CyberDarkBg,
    onPrimary = TextWhite,
    onSecondary = CyberBlack,
    onTertiary = CyberBlack,
    onBackground = TextWhite,
    onSurface = TextWhite
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Cyber dark mode for glorious gaming dashboard experience
  dynamicColor: Boolean = false, // Disable dynamic colors to maintain high fidelity branding
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
