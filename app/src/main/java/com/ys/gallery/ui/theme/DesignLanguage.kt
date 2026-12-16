package com.ys.gallery.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ys.gallery.PerformanceProfile

/**
 * The design language the app is built around. Prism Gallery only ships Samsung One UI; the enum is
 * kept as a single value so the shared components can keep asking the theme which language is active.
 * The graphics quality tier (Low-Ultra) separately controls how much of the blur and animation budget
 * is actually spent on a given device.
 */
enum class DesignLanguage(val displayName: String) {
    SAMSUNG_ONEUI("Samsung One UI")
}

/** Shape/size/motion character of the active design language, independent of color. */
data class AppShapeTokens(
    val cardCornerRadius: Dp,
    val dialogCornerRadius: Dp,
    val pillCornerRadius: Dp,
    val iconButtonSize: Dp,
    val useBlur: Boolean,
    /** Gap between grid tiles. */
    val gridSpacing: Dp,
    /** Corner rounding of a single grid tile. */
    val gridItemCornerRadius: Dp,
    /** Inset of the whole media grid from the screen edges. */
    val gridHorizontalPadding: Dp,
    /** Large-title size on the main headers. */
    val headerTitleSize: TextUnit,
    /**
     * Height the bottom bar occupies above the system navigation inset, including its floating
     * margin. Content scrolls underneath the bar and reserves this much bottom padding.
     */
    val bottomBarHeight: Dp
)

fun shapeTokensFor(language: DesignLanguage): AppShapeTokens = when (language) {
    DesignLanguage.SAMSUNG_ONEUI -> AppShapeTokens(
        cardCornerRadius = 26.dp,
        dialogCornerRadius = 28.dp,
        pillCornerRadius = 30.dp,
        iconButtonSize = 48.dp,
        useBlur = true,
        gridSpacing = 1.5.dp,
        gridItemCornerRadius = 0.dp,
        gridHorizontalPadding = 6.dp,
        headerTitleSize = 40.sp,
        bottomBarHeight = 76.dp
    )
}

/**
 * Scales a base animation duration by graphics quality (see [com.ys.gallery.ui.qualityTween]).
 */
fun <T> designTween(
    quality: PerformanceProfile,
    baseDurationMs: Int
): FiniteAnimationSpec<T> {
    val duration = when (quality) {
        PerformanceProfile.LOW -> 0
        PerformanceProfile.MEDIUM -> (baseDurationMs * 0.75f).toInt()
        PerformanceProfile.HIGH -> baseDurationMs
        PerformanceProfile.ULTRA -> (baseDurationMs * 1.25f).toInt()
    }
    return tween(durationMillis = duration.coerceAtLeast(0))
}

/**
 * App-level view of one complete Material 3 [ColorScheme], plus the seed/id used to recognise the
 * user's selection. The existing semantic property names stay as getters into the scheme so all
 * One UI surfaces pick up the full Material You tonal palette.
 */
data class AppColorPalette(
    val id: String,
    val seed: Color,
    val scheme: androidx.compose.material3.ColorScheme
) {
    val background: Color get() = scheme.background
    val onBackground: Color get() = scheme.onBackground
    val onSurface: Color get() = scheme.onSurface
    val textMuted: Color get() = scheme.onSurfaceVariant
    val surface: Color get() = scheme.surfaceContainerLow
    val surfaceVariant: Color get() = scheme.surfaceContainerHigh
    val accent: Color get() = scheme.primary
    val primary: Color get() = scheme.primary
    val onSurfaceVariant: Color get() = scheme.onSurfaceVariant
    val cardBorder: Color get() = scheme.outlineVariant
    val overlayScrim: Color get() = scheme.scrim
    val scrim: Color get() = scheme.scrim

    val primaryContainer: Color get() = scheme.primaryContainer
    val onPrimaryContainer: Color get() = scheme.onPrimaryContainer
    val secondary: Color get() = scheme.secondary
    val onSecondary: Color get() = scheme.onSecondary
    val secondaryContainer: Color get() = scheme.secondaryContainer
    val onSecondaryContainer: Color get() = scheme.onSecondaryContainer
    val tertiary: Color get() = scheme.tertiary
    val onTertiary: Color get() = scheme.onTertiary
    val tertiaryContainer: Color get() = scheme.tertiaryContainer
    val onTertiaryContainer: Color get() = scheme.onTertiaryContainer
    val surfaceContainerLowest: Color get() = scheme.surfaceContainerLowest
    val surfaceContainerLow: Color get() = scheme.surfaceContainerLow
    val surfaceContainer: Color get() = scheme.surfaceContainer
    val surfaceContainerHigh: Color get() = scheme.surfaceContainerHigh
    val surfaceContainerHighest: Color get() = scheme.surfaceContainerHighest
    val surfaceBright: Color get() = scheme.surfaceBright
    val surfaceDim: Color get() = scheme.surfaceDim
    val inverseSurface: Color get() = scheme.inverseSurface
    val inverseOnSurface: Color get() = scheme.inverseOnSurface
    val outline: Color get() = scheme.outline
    val outlineVariant: Color get() = scheme.outlineVariant
    val error: Color get() = scheme.error
    val onError: Color get() = scheme.onError
    val errorContainer: Color get() = scheme.errorContainer
    val onErrorContainer: Color get() = scheme.onErrorContainer
}

/** True for light palettes - drives status bar icons and glass tints. */
val AppColorPalette.isLight: Boolean get() = background.luminance() > 0.5f

/** Readable content color on top of a filled primary surface. */
val AppColorPalette.onAccent: Color get() = scheme.onPrimary

/** Frosted surface tint: [darkBase] on dark palettes, white on light ones. */
fun AppColorPalette.frost(darkBase: Color, alpha: Float): Color =
    if (isLight) Color.White.copy(alpha = alpha) else darkBase.copy(alpha = alpha)

/** Material You's error role for destructive labels and icons. */
val AppColorPalette.destructive: Color get() = scheme.error

const val CUSTOM_PALETTE_ID = "custom"

private data class PresetSpec(val id: String, val seed: Color)

private val DarkPresetSpecs = listOf(
    PresetSpec("oneui_blue", Color(0xFF3E91FF)),
    PresetSpec("oneui_lavender", Color(0xFFA99BFF)),
    PresetSpec("oneui_green", Color(0xFF3DD68C))
)

private val LightPresetSpecs = listOf(
    PresetSpec("oneui_light_blue", Color(0xFF0A7CFF)),
    PresetSpec("oneui_light_lavender", Color(0xFF6F5FD6)),
    PresetSpec("oneui_light_green", Color(0xFF1E9E5A))
)

private val DarkPresets by lazy {
    DarkPresetSpecs.map { generatedPalette(it.id, it.seed, light = false) }
}

private val LightPresets by lazy {
    LightPresetSpecs.map { generatedPalette(it.id, it.seed, light = true) }
}

/** All palettes: three accents in dark mode and three in light mode; the first is the default. */
fun presetsFor(language: DesignLanguage): List<AppColorPalette> = when (language) {
    DesignLanguage.SAMSUNG_ONEUI -> DarkPresets + LightPresets
}

/** The palettes of [language] in one brightness mode (light or dark). */
fun presetsFor(language: DesignLanguage, light: Boolean): List<AppColorPalette> =
    presetsFor(language).filter { it.isLight == light }
