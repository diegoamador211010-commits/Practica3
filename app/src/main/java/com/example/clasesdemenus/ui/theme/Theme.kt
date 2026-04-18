package com.example.clasesdemenus.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkFantasyPurpleColorScheme = darkColorScheme(
    primary = PhantomPurple,
    secondary = VoidPurple,
    tertiary = NecroticPurple,
    background = AbyssBlack,
    surface = DarkStone,
    onPrimary = GhostlyWhite,
    onSecondary = AbyssBlack,
    onTertiary = GhostlyWhite,
    onBackground = GhostlyWhite,
    onSurface = GhostlyWhite,
    primaryContainer = PhantomPurple.copy(alpha = 0.3f),
    secondaryContainer = VoidPurple.copy(alpha = 0.3f)
)

@Composable
fun ClasesdemenusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> DarkFantasyPurpleColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}