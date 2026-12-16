package com.ys.gallery.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.ys.gallery.util.WallpaperAccents
import kotlin.math.max

/** Palette id of the full Material You scheme derived from the phone's wallpaper. */
const val MATERIAL_YOU_ID = "material_you"

private val FallbackSeed = Color(0xFF0A7CFF)

/**
 * Builds a complete Material 3 tonal scheme from one seed colour. Used for fixed presets, custom
 * accents and Android 10-11 (where the platform has no Material You dynamic colours yet). On
 * Android 12+ the wallpaper scheme itself comes straight from [dynamicLightColorScheme] /
 * [dynamicDarkColorScheme].
 */
fun buildColorScheme(seed: Color, dark: Boolean): ColorScheme {
    val (hue, saturation, _) = seed.toHsl()
    val primaryHue = hue
    val primaryChroma = saturation.coerceIn(0.46f, 0.86f)
    val secondaryHue = hue + 10f
    val secondaryChroma = max(0.18f, primaryChroma * 0.44f)
    val tertiaryHue = hue + 60f
    val tertiaryChroma = max(0.26f, primaryChroma * 0.64f)
    val neutralHue = hue
    val neutralChroma = 0.08f
    val neutralVariantChroma = 0.16f

    fun primary(tone: Float) = tonal(primaryHue, primaryChroma, tone)
    fun secondary(tone: Float) = tonal(secondaryHue, secondaryChroma, tone)
    fun tertiary(tone: Float) = tonal(tertiaryHue, tertiaryChroma, tone)
    fun neutral(tone: Float) = tonal(neutralHue, neutralChroma, tone)
    fun neutralVariant(tone: Float) = tonal(neutralHue, neutralVariantChroma, tone)

    val errorLight = Color(0xFFB3261E)
    val onErrorLight = Color(0xFFFFFFFF)
    val errorContainerLight = Color(0xFFF9DEDC)
    val onErrorContainerLight = Color(0xFF410E0B)
    val errorDark = Color(0xFFF2B8B5)
    val onErrorDark = Color(0xFF601410)
    val errorContainerDark = Color(0xFF8C1D18)
    val onErrorContainerDark = Color(0xFFF9DEDC)

    return if (!dark) {
        lightColorScheme(
            primary = primary(40f),
            onPrimary = primary(100f),
            primaryContainer = primary(90f),
            onPrimaryContainer = primary(10f),
            inversePrimary = primary(80f),
            secondary = secondary(40f),
            onSecondary = secondary(100f),
            secondaryContainer = secondary(90f),
            onSecondaryContainer = secondary(10f),
            tertiary = tertiary(40f),
            onTertiary = tertiary(100f),
            tertiaryContainer = tertiary(90f),
            onTertiaryContainer = tertiary(10f),
            background = neutral(98f),
            onBackground = neutral(10f),
            surface = neutral(98f),
            onSurface = neutral(10f),
            surfaceVariant = neutralVariant(90f),
            onSurfaceVariant = neutralVariant(30f),
            surfaceTint = primary(40f),
            inverseSurface = neutral(20f),
            inverseOnSurface = neutral(95f),
            error = errorLight,
            onError = onErrorLight,
            errorContainer = errorContainerLight,
            onErrorContainer = onErrorContainerLight,
            outline = neutralVariant(50f),
            outlineVariant = neutralVariant(80f),
            scrim = Color.Black,
            surfaceBright = neutral(98f),
            surfaceDim = neutral(87f),
            surfaceContainerLowest = neutral(100f),
            surfaceContainerLow = neutral(96f),
            surfaceContainer = neutral(94f),
            surfaceContainerHigh = neutral(92f),
            surfaceContainerHighest = neutral(90f)
        )
    } else {
        darkColorScheme(
            primary = primary(80f),
            onPrimary = primary(20f),
            primaryContainer = primary(30f),
            onPrimaryContainer = primary(90f),
            inversePrimary = primary(40f),
            secondary = secondary(80f),
            onSecondary = secondary(20f),
            secondaryContainer = secondary(30f),
            onSecondaryContainer = secondary(90f),
            tertiary = tertiary(80f),
            onTertiary = tertiary(20f),
            tertiaryContainer = tertiary(30f),
            onTertiaryContainer = tertiary(90f),
            background = neutral(6f),
            onBackground = neutral(90f),
            surface = neutral(6f),
            onSurface = neutral(90f),
            surfaceVariant = neutralVariant(30f),
            onSurfaceVariant = neutralVariant(80f),
            surfaceTint = primary(80f),
            inverseSurface = neutral(90f),
            inverseOnSurface = neutral(20f),
            error = errorDark,
            onError = onErrorDark,
            errorContainer = errorContainerDark,
            onErrorContainer = onErrorContainerDark,
            outline = neutralVariant(60f),
            outlineVariant = neutralVariant(30f),
            scrim = Color.Black,
            surfaceBright = neutral(24f),
            surfaceDim = neutral(6f),
            surfaceContainerLowest = neutral(4f),
            surfaceContainerLow = neutral(10f),
            surfaceContainer = neutral(12f),
            surfaceContainerHigh = neutral(17f),
            surfaceContainerHighest = neutral(22f)
        )
    }
}

private fun tonal(hue: Float, chroma: Float, tone: Float): Color {
    val wrappedHue = ((hue % 360f) + 360f) % 360f
    return Color.hsl(
        hue = wrappedHue,
        saturation = chroma.coerceIn(0f, 1f),
        lightness = (tone / 100f).coerceIn(0f, 1f)
    )
}

private fun Color.toHsl(): Triple<Float, Float, Float> {
    val r = red
    val g = green
    val b = blue
    val maximum = maxOf(r, g, b)
    val minimum = minOf(r, g, b)
    val lightness = (maximum + minimum) / 2f
    if (maximum == minimum) return Triple(0f, 0f, lightness)
    val delta = maximum - minimum
    val saturation = if (lightness > 0.5f) {
        delta / (2f - maximum - minimum)
    } else {
        delta / (maximum + minimum)
    }
    val hue = when (maximum) {
        r -> ((g - b) / delta + if (g < b) 6f else 0f)
        g -> ((b - r) / delta + 2f)
        else -> ((r - g) / delta + 4f)
    } * 60f
    return Triple(hue, saturation, lightness)
}

private fun paletteWithScheme(id: String, seed: Color, scheme: ColorScheme): AppColorPalette =
    AppColorPalette(id = id, seed = seed, scheme = scheme)

/** A fixed preset or manual custom accent, expanded to the full Material 3 role set. */
fun generatedPalette(id: String, seed: Color, light: Boolean): AppColorPalette =
    paletteWithScheme(id, seed, buildColorScheme(seed, dark = !light))

/** A manual custom accent seed on the active brightness mode. */
fun customPalette(seed: Color, light: Boolean): AppColorPalette =
    generatedPalette(CUSTOM_PALETTE_ID, seed, light)

/**
 * The Material You palette for the phone's current wallpaper. Android 12+ uses the platform's
 * dynamic colour roles; older versions fall back to a full tonal scheme seeded from the wallpaper
 * colours the system reports.
 */
fun materialYouPalette(context: Context, light: Boolean): AppColorPalette {
    val dynamic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            if (light) dynamicLightColorScheme(context) else dynamicDarkColorScheme(context)
        }.getOrNull()
    } else {
        null
    }
    if (dynamic != null) {
        return paletteWithScheme(
            id = MATERIAL_YOU_ID,
            seed = dynamic.primary,
            scheme = dynamic
        )
    }
    val wallpaperSeed = WallpaperAccents.read(context, light).firstOrNull() ?: FallbackSeed
    return paletteWithScheme(
        id = MATERIAL_YOU_ID,
        seed = wallpaperSeed,
        scheme = buildColorScheme(wallpaperSeed, dark = !light)
    )
}

/**
 * True when two schemes carry the same core Material You roles. Compared field by field so a
 * wallpaper refresh only replaces the live scheme when the phone actually reports new colours.
 */
fun ColorScheme.hasSameCoreRoles(other: ColorScheme): Boolean =
    primary == other.primary &&
        onPrimary == other.onPrimary &&
        primaryContainer == other.primaryContainer &&
        onPrimaryContainer == other.onPrimaryContainer &&
        inversePrimary == other.inversePrimary &&
        secondary == other.secondary &&
        onSecondary == other.onSecondary &&
        secondaryContainer == other.secondaryContainer &&
        onSecondaryContainer == other.onSecondaryContainer &&
        tertiary == other.tertiary &&
        onTertiary == other.onTertiary &&
        tertiaryContainer == other.tertiaryContainer &&
        onTertiaryContainer == other.onTertiaryContainer &&
        background == other.background &&
        onBackground == other.onBackground &&
        surface == other.surface &&
        onSurface == other.onSurface &&
        surfaceVariant == other.surfaceVariant &&
        onSurfaceVariant == other.onSurfaceVariant &&
        surfaceTint == other.surfaceTint &&
        inverseSurface == other.inverseSurface &&
        inverseOnSurface == other.inverseOnSurface &&
        error == other.error &&
        onError == other.onError &&
        errorContainer == other.errorContainer &&
        onErrorContainer == other.onErrorContainer &&
        outline == other.outline &&
        outlineVariant == other.outlineVariant &&
        scrim == other.scrim &&
        surfaceBright == other.surfaceBright &&
        surfaceDim == other.surfaceDim &&
        surfaceContainerLowest == other.surfaceContainerLowest &&
        surfaceContainerLow == other.surfaceContainerLow &&
        surfaceContainer == other.surfaceContainer &&
        surfaceContainerHigh == other.surfaceContainerHigh &&
        surfaceContainerHighest == other.surfaceContainerHighest
