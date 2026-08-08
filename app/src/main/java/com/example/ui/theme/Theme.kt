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

private val DarkColorScheme = darkColorScheme(
    primary = FarmDarkPrimary,
    secondary = FarmGreenLight,
    tertiary = AmberAccent,
    background = FarmDarkBackground,
    surface = FarmDarkSurface,
    onPrimary = FarmDarkBackground,
    onSecondary = FarmDarkBackground,
    onBackground = SoftCreamBackground,
    onSurface = SoftCreamBackground
)

private val LightColorScheme = lightColorScheme(
    primary = FarmGreenPrimary,
    secondary = FarmGreenLight,
    tertiary = AmberAccent,
    background = SoftCreamBackground,
    surface = SoftCreamBackground,
    surfaceVariant = SoftCreamSurface,
    onPrimary = SoftCreamBackground,
    onSecondary = FarmGreenDark,
    onBackground = FarmGreenDark,
    onSurface = FarmGreenDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep it false to preserve our custom premium organic farm colors!
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
