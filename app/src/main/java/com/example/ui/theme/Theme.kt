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
    primary = BrandHold,
    secondary = BrandPay,
    tertiary = BrandWarn,
    background = SlateDarkBg,
    surface = SlateDarkCard,
    error = BrandDanger,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = TextDarkMain,
    onSurface = TextDarkMain,
    onTertiary = Color.Black
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BrandHold,
    secondary = BrandPay,
    tertiary = BrandWarn,
    background = SlateLightBg,
    surface = SlateLightCard,
    error = BrandDanger,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextLightMain,
    onSurface = TextLightMain,
    onTertiary = Color.Black
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color by default so our custom premium branding displays correctly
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
