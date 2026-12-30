package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    DARK("Dark Mode"),
    LIGHT("Light Mode")
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CalculatorProMaxTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentTheme: AppThemePreset = ThemeCatalog.defaultTheme,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentTheme.primaryDark,
            onPrimary = accentTheme.opKeyText,
            primaryContainer = accentTheme.containerDark,
            onPrimaryContainer = Color.White,
            secondary = accentTheme.secondaryDark,
            onSecondary = NavyDeep,
            secondaryContainer = NavyElevated,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = ProfitEmerald,
            onTertiary = NavyDeep,
            background = NavyDeep,
            onBackground = DarkTextPrimary,
            surface = NavySurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = NavyElevated,
            onSurfaceVariant = DarkTextSecondary,
            surfaceContainerLowest = NavyDeep,
            surfaceContainerLow = NavySurface,
            surfaceContainer = Color(0xFF0E1B33),
            surfaceContainerHigh = NavyElevated,
            surfaceContainerHighest = NavyCardHigh,
            outline = NavyOutline,
            outlineVariant = NavyOutlineSubtle,
            error = LossRose,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentTheme.primaryLight,
            onPrimary = accentTheme.opKeyText,
            primaryContainer = accentTheme.containerLight,
            onPrimaryContainer = accentTheme.primaryLight,
            secondary = accentTheme.secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = LightSurfaceVariant,
            onSecondaryContainer = LightTextPrimary,
            tertiary = AccentEmerald,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF8FAFE),
            surfaceContainer = LightSurface,
            surfaceContainerHigh = LightSurfaceVariant,
            surfaceContainerHighest = LightCardHigh,
            outline = LightOutline,
            outlineVariant = Color(0xFFD5DFEE),
            error = KeyDanger,
            onError = Color.White
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
