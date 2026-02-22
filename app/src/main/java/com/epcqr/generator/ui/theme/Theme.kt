package com.epcqr.generator.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary            = md_theme_light_primary,
    onPrimary          = md_theme_light_onPrimary,
    primaryContainer   = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    background         = md_theme_light_background,
    surface            = md_theme_light_surface,
    onBackground       = md_theme_light_onBackground,
    onSurface          = md_theme_light_onSurface,
)

private val DarkColors = darkColorScheme(
    primary            = md_theme_dark_primary,
    onPrimary          = md_theme_dark_onPrimary,
    primaryContainer   = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    background         = md_theme_dark_background,
    surface            = md_theme_dark_surface,
    onBackground       = md_theme_dark_onBackground,
    onSurface          = md_theme_dark_onSurface,
)

@Composable
fun EPCQRTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}