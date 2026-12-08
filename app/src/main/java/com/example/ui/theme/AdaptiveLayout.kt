package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Window size class breakpoints aligned with official Android Adaptive guidelines:
 * - Compact width: < 600dp (phones in portrait)
 * - Medium width: 600dp..839dp (large foldables, small tablets, portrait 7-8" tablets)
 * - Expanded width: >= 840dp (tablets in landscape/portrait, ChromeOS, desktop windows)
 */
enum class AppWidthSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/**
 * Height breakpoints to avoid forcing vertical split panes on short landscape phone screens (< 480dp).
 */
enum class AppHeightSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class AdaptiveWindowLayout(
    val widthClass: AppWidthSizeClass,
    val heightClass: AppHeightSizeClass,
    val maxWidth: Dp,
    val maxHeight: Dp
) {
    val isCompactWidth: Boolean
        get() = widthClass == AppWidthSizeClass.COMPACT

    val isMediumOrExpanded: Boolean
        get() = widthClass != AppWidthSizeClass.COMPACT

    val isCompactHeight: Boolean
        get() = heightClass == AppHeightSizeClass.COMPACT

    val shouldUseNavigationRail: Boolean
        get() = widthClass != AppWidthSizeClass.COMPACT

    val isExpandedTwoPane: Boolean
        get() = widthClass == AppWidthSizeClass.EXPANDED && heightClass != AppHeightSizeClass.COMPACT

    /**
     * Suitable for balanced 2-column / 2-pane layouts on tablets, unfolded foldables,
     * and sufficiently tall landscape windows without cramping vertical space.
     */
    val isTwoColumnLandscapeOrTablet: Boolean
        get() = maxWidth >= 740.dp && maxHeight >= 460.dp

    val contentMaxWidth: Dp
        get() = when (widthClass) {
            AppWidthSizeClass.COMPACT -> 640.dp
            AppWidthSizeClass.MEDIUM -> 860.dp
            AppWidthSizeClass.EXPANDED -> 1180.dp
        }
}

fun computeAdaptiveWindowLayout(maxWidth: Dp, maxHeight: Dp): AdaptiveWindowLayout {
    val widthClass = when {
        maxWidth < 600.dp -> AppWidthSizeClass.COMPACT
        maxWidth < 840.dp -> AppWidthSizeClass.MEDIUM
        else -> AppWidthSizeClass.EXPANDED
    }
    val heightClass = when {
        maxHeight < 480.dp -> AppHeightSizeClass.COMPACT
        maxHeight < 900.dp -> AppHeightSizeClass.MEDIUM
        else -> AppHeightSizeClass.EXPANDED
    }
    return AdaptiveWindowLayout(
        widthClass = widthClass,
        heightClass = heightClass,
        maxWidth = maxWidth,
        maxHeight = maxHeight
    )
}

val LocalAdaptiveWindowLayout = staticCompositionLocalOf {
    computeAdaptiveWindowLayout(411.dp, 915.dp)
}
