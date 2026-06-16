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

private val DarkColorScheme = darkColorScheme(
    primary = MediumGold,       // Warm Brass accents in dark mode
    onPrimary = Color.Black,
    secondary = Cream,           // Soft off-white
    onSecondary = Color.Black,
    tertiary = Burgundy,
    background = DeepNavy,       // Rich midnight navy
    onBackground = SoftVanilla,
    surface = Charcoal,          // Dark paper surface
    onSurface = SoftVanilla,
    surfaceVariant = DarkGrey,
    onSurfaceVariant = Color.LightGray
)

private val LightColorScheme = lightColorScheme(
    primary = OxfordBlue,        // Royal library dark navy
    onPrimary = Color.White,
    secondary = Burgundy,        // Refined intellectual red
    onSecondary = Color.White,
    tertiary = Brass,            // Polished brass accent
    onTertiary = Color.White,
    background = Cream,          // Genuine warm paper experience
    onBackground = ReadableText, // Soft ink black
    surface = SoftVanilla,       // Clean vanilla ivory card backgrounds
    onSurface = ReadableText,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedInk
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Allow turning off dynamic color to preserve premium branding, but default to true
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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
