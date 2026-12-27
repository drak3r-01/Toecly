package com.toecly.ui.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf { LightToeclyColors }
private val LocalTypography = staticCompositionLocalOf<ToeclyTypography> { error("ToeclyTheme is missing") }

object ToeclyTheme {
    val colors: ToeclyColors @Composable @ReadOnlyComposable get() = LocalColors.current
    val typography: ToeclyTypography @Composable @ReadOnlyComposable get() = LocalTypography.current
}

/** Wraps Material 3 so its own components (dialogs, switches, sliders) follow the art direction. */
@Composable
fun ToeclyTheme(fonts: ToeclyFonts, dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) DarkToeclyColors else LightToeclyColors
    val typography = remember(fonts) { ToeclyTypography(fonts) }
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val material = remember(colors) {
        base.copy(
            primary = colors.action, onPrimary = colors.onAction,
            primaryContainer = colors.select, onPrimaryContainer = colors.onSelect,
            secondary = colors.brandText, onSecondary = colors.card,
            secondaryContainer = colors.select, onSecondaryContainer = colors.onSelect,
            tertiaryContainer = colors.tip, onTertiaryContainer = colors.onTip,
            background = colors.page, onBackground = colors.ink,
            surface = colors.page, onSurface = colors.ink,
            surfaceVariant = colors.muted, onSurfaceVariant = colors.soft,
            surfaceContainerLowest = colors.card, surfaceContainerLow = colors.card,
            surfaceContainer = colors.card, surfaceContainerHigh = colors.card, surfaceContainerHighest = colors.muted,
            outline = colors.soft, outlineVariant = colors.line,
            error = colors.badStrong, onError = colors.card,
            errorContainer = colors.bad, onErrorContainer = colors.onBad,
        )
    }
    CompositionLocalProvider(LocalColors provides colors, LocalTypography provides typography) {
        MaterialTheme(
            colorScheme = material,
            shapes = Shapes(LeafShapes.small, LeafShapes.small, LeafShapes.medium, LeafShapes.large, LeafShapes.hero),
            typography = MaterialTheme.typography.copy(
                headlineSmall = typography.panelTitle, titleLarge = typography.cardTitle,
                bodyLarge = typography.body, bodyMedium = typography.body, bodySmall = typography.caption,
                labelLarge = typography.answer, labelMedium = typography.tab,
            ),
            content = content,
        )
    }
}
