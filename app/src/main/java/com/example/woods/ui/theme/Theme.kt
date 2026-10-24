package com.example.woods.ui.theme

import android.os.Build
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Forest, onPrimary = Color.White,
    primaryContainer = ForestSoft, onPrimaryContainer = Forest,
    secondary = Wood, onSecondary = Color.White,
    secondaryContainer = WoodSoft, onSecondaryContainer = Ink,
    tertiary = MutedInk, background = Cream, onBackground = Ink,
    surface = Paper, onSurface = Ink, onSurfaceVariant = MutedInk,
    surfaceVariant = WoodSoft, outline = MutedInk, outlineVariant = Border,
    surfaceContainer = Cream, surfaceContainerLow = Paper,
    surfaceContainerHigh = WoodSoft
)
private val DarkColors = darkColorScheme(
    primary = Purple80, secondary = Pink80,
    background = Color(0xFF18251E), surface = Color(0xFF223128),
    onBackground = Cream, onSurface = Cream
)

@Composable
fun WoodsTheme(darkTheme: Boolean = false, dynamicColor: Boolean = false,
               content: @Composable () -> Unit) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, typography = Typography,
        shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(26.dp)), content = content)
}
