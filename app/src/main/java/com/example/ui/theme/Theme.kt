package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.unit.Dp
import com.example.model.ColorVisionProfile

val LocalAdaptiveColors = staticCompositionLocalOf {
    adaptiveSemanticColorsFor(ColorVisionProfile.NONE, darkTheme = false)
}

private val LocalViewportWidthFactorApplied = staticCompositionLocalOf { false }

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

internal fun responsiveFontScaleFactor(availableWidth: Dp): Float = when {
    availableWidth < 336.dp -> 0.88f
    availableWidth < 376.dp -> 0.94f
    availableWidth >= 600.dp -> 1.05f
    else -> 1.0f
}

@Composable
fun ColorMateTheme(
    visionProfile: ColorVisionProfile = ColorVisionProfile.DEUTAN,
    darkTheme: Boolean = isSystemInDarkTheme(),
    userFontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val adaptive = adaptiveSemanticColorsFor(profile = visionProfile, darkTheme = darkTheme)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = adaptive.primary,
            onPrimary = adaptive.onPrimary,
            primaryContainer = adaptive.primaryContainer,
            onPrimaryContainer = adaptive.onPrimaryContainer,
            secondary = adaptive.secondary,
            onSecondary = adaptive.onSecondary,
            secondaryContainer = adaptive.secondaryContainer,
            onSecondaryContainer = adaptive.onSecondaryContainer,
            tertiary = adaptive.tertiary,
            onTertiary = adaptive.onTertiary,
            tertiaryContainer = adaptive.tertiaryContainer,
            onTertiaryContainer = adaptive.onTertiaryContainer,
            background = DarkBackground,
            onBackground = DarkText,
            surface = DarkSurface,
            onSurface = DarkText,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkMutedText,
            outline = DarkOutline,
            outlineVariant = DarkOutlineStrong,
            error = adaptive.error,
            onError = adaptive.onPrimary,
            errorContainer = adaptive.errorContainer,
            onErrorContainer = adaptive.onErrorContainer,
        )
    } else {
        lightColorScheme(
            primary = adaptive.primary,
            onPrimary = adaptive.onPrimary,
            primaryContainer = adaptive.primaryContainer,
            onPrimaryContainer = adaptive.onPrimaryContainer,
            secondary = adaptive.secondary,
            onSecondary = adaptive.onSecondary,
            secondaryContainer = adaptive.secondaryContainer,
            onSecondaryContainer = adaptive.onSecondaryContainer,
            tertiary = adaptive.tertiary,
            onTertiary = adaptive.onTertiary,
            tertiaryContainer = adaptive.tertiaryContainer,
            onTertiaryContainer = adaptive.onTertiaryContainer,
            background = CreamBackground,
            onBackground = HighContrastInk,
            surface = PureWhiteSurface,
            onSurface = HighContrastInk,
            surfaceVariant = SoftNeutralSurface,
            onSurfaceVariant = MutedInk,
            outline = OutlineSubtle,
            outlineVariant = OutlineStrong,
            error = adaptive.error,
            onError = adaptive.onPrimary,
            errorContainer = adaptive.errorContainer,
            onErrorContainer = adaptive.onErrorContainer,
        )
    }

    val currentDensity = LocalDensity.current
    val alreadyScaledViewport = LocalViewportWidthFactorApplied.current

    if (alreadyScaledViewport) {
        val effectiveScale = (currentDensity.fontScale * userFontScale).coerceIn(0.8f, 1.75f)
        CompositionLocalProvider(
            LocalAdaptiveColors provides adaptive,
            LocalDensity provides Density(
                density = currentDensity.density,
                fontScale = effectiveScale
            )
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = AppTypography,
                shapes = AppShapes,
                content = content
            )
        }
    } else {
        BoxWithConstraints {
            val boundedWidth = if (constraints.hasBoundedWidth) maxWidth else 411.dp
            val boundedHeight = if (constraints.hasBoundedHeight) maxHeight else 915.dp
            val widthFactor = if (constraints.hasBoundedWidth) {
                responsiveFontScaleFactor(maxWidth)
            } else {
                1.0f
            }
            val adaptiveWindow = computeAdaptiveWindowLayout(
                maxWidth = boundedWidth,
                maxHeight = boundedHeight
            )
            val effectiveScale = (currentDensity.fontScale * userFontScale * widthFactor).coerceIn(0.78f, 1.75f)
            CompositionLocalProvider(
                LocalAdaptiveColors provides adaptive,
                LocalAdaptiveWindowLayout provides adaptiveWindow,
                LocalViewportWidthFactorApplied provides true,
                LocalDensity provides Density(
                    density = currentDensity.density,
                    fontScale = effectiveScale
                )
            ) {
                MaterialTheme(
                    colorScheme = colorScheme,
                    typography = AppTypography,
                    shapes = AppShapes,
                    content = content
                )
            }
        }
    }
}
