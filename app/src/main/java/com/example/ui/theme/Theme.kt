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
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = BrandDeepPrimary,
    secondary = BrandSecondary,
    tertiary = BrandGold,
    background = BrandDarkBackground,
    surface = BrandDarkSurface,
    onPrimary = Color(0xFF0C101B),
    onSecondary = Color(0xFFECEFF1),
    onBackground = Color(0xFFECEFF1),
    onSurface = Color(0xFFECEFF1),
    surfaceVariant = BrandDarkSurfaceVariant,
    onSurfaceVariant = BrandMutedGray,
    error = BrandLossRed
  )

private val LightColorScheme = DarkColorScheme // TradeFlow Pro is a dark professional theme app

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme for premium trading look
  dynamicColor: Boolean = false, // Use our brand colors for standard professional terminal layout
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
