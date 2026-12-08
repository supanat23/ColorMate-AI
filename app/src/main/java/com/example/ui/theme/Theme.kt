package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ColorVisionProfile

val LocalAdaptiveColors = staticCompositionLocalOf {
    adaptiveSemanticColorsFor(ColorVisionProfile.DEUTAN, darkTheme = true)
}

val LocalMidnightUiPalette = staticCompositionLocalOf {
    midnightUiPaletteFor(ColorVisionProfile.DEUTAN)
}

private val LocalViewportWidthFactorApplied = staticCompositionLocalOf { false }

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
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
    darkTheme: Boolean = true,
    userFontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val adaptive = adaptiveSemanticColorsFor(profile = visionProfile, darkTheme = darkTheme)
    val midnightUi = midnightUiPaletteFor(profile = visionProfile)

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
            LocalMidnightUiPalette provides midnightUi,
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
                LocalMidnightUiPalette provides midnightUi,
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

@Composable
fun ColorMateAtmosphericBackdrop(modifier: Modifier = Modifier) {
    val adaptive = LocalAdaptiveColors.current
    val midnight = LocalMidnightUiPalette.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    midnight.cobaltTileEnd.copy(alpha = 0.24f),
                    adaptive.primaryContainer.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.16f),
                radius = w * 0.9f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    midnight.copperTileEnd.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.92f, h * 0.45f),
                radius = w * 0.65f
            )
        )
    }
}

