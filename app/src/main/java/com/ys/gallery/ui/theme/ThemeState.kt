package com.ys.gallery.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

private const val THEME_PREFS_NAME = "amoled_gallery_theme"
private const val KEY_PALETTE_ID = "palette_id"
private const val KEY_CUSTOM_BG = "custom_background"
private const val KEY_CUSTOM_ACCENT = "custom_accent"
private const val KEY_BRIGHTNESS_MODE = "brightness_mode"
private const val KEY_PALETTE_CHOSEN = "palette_chosen"

/** The palettes the app shipped with before wallpaper accents became the default. */
private const val STOCK_DARK_PALETTE_ID = "oneui_blue"
private const val STOCK_LIGHT_PALETTE_ID = "oneui_light_blue"

/** How the app picks light or dark: Automatic follows the phone, Light and Dark pin it. */
enum class BrightnessMode { SYSTEM, LIGHT, DARK }

/** Full theme bundle handed out via [LocalAppTheme] for structural (non-color) styling decisions. */
data class AppTheme(
    val language: DesignLanguage,
    val palette: AppColorPalette,
    val shapes: AppShapeTokens
)

val LocalAppTheme = compositionLocalOf {
    AppTheme(DesignLanguage.SAMSUNG_ONEUI, presetsFor(DesignLanguage.SAMSUNG_ONEUI).first(), shapeTokensFor(DesignLanguage.SAMSUNG_ONEUI))
}

/**
 * Live-swappable app-wide color/shape state. Colours are exposed through [AppColorPalette], which
 * wraps a complete Material 3 [androidx.compose.material3.ColorScheme].
 */
object ThemeState {
    private val defaultPalette = presetsFor(DesignLanguage.SAMSUNG_ONEUI).first()

    val designLanguage: DesignLanguage = DesignLanguage.SAMSUNG_ONEUI
    var palette by mutableStateOf(defaultPalette)
        private set

    /** Bumped whenever the wallpaper is re-read, so wallpaper-based UI recomposes on live changes. */
    var wallpaperRevision by mutableStateOf(0)
        private set

    /** Automatic (follow the phone) unless the user pinned light or dark on the Appearance page. */
    var brightnessMode by mutableStateOf(BrightnessMode.SYSTEM)
        private set
    var shapes by mutableStateOf(shapeTokensFor(DesignLanguage.SAMSUNG_ONEUI))
        private set

    /** True while the full wallpaper-derived Material You palette is active. */
    val isMaterialYou: Boolean get() = palette.id == MATERIAL_YOU_ID

    fun currentTheme(): AppTheme = AppTheme(designLanguage, palette, shapes)

    /** Reads the persisted palette at app start. */
    fun load(context: Context) {
        val prefs = context.getSharedPreferences(THEME_PREFS_NAME, Context.MODE_PRIVATE)
        val savedPaletteId = prefs.getString(KEY_PALETTE_ID, null)
        val paletteChosen = prefs.getBoolean(KEY_PALETTE_CHOSEN, false)
        val language = DesignLanguage.SAMSUNG_ONEUI
        // Builds before automatic mode existed have no brightness key. Its absence is used once, to
        // keep the brightness an upgraded install was already showing instead of following the phone.
        val seenBrightnessChoice = prefs.contains(KEY_BRIGHTNESS_MODE)
        brightnessMode = runCatching {
            BrightnessMode.valueOf(
                prefs.getString(KEY_BRIGHTNESS_MODE, null) ?: BrightnessMode.SYSTEM.name
            )
        }.getOrDefault(BrightnessMode.SYSTEM)

        val savedIsLight = when {
            seenBrightnessChoice -> preferredLight(context)
            savedPaletteId == null -> preferredLight(context)
            savedPaletteId == MATERIAL_YOU_ID -> preferredLight(context)
            savedPaletteId == CUSTOM_PALETTE_ID ->
                Color(prefs.getInt(KEY_CUSTOM_BG, Color.Black.toArgb())).luminance() > 0.5f
            else -> presetsFor(language).find { it.id == savedPaletteId }?.isLight ?: false
        }

        // Fresh installs, the legacy stock accents, old default blues that were never explicitly
        // chosen and old "wallpaper accent" picks become the full Material You wallpaper scheme.
        val legacyStockAccent = !paletteChosen &&
            (savedPaletteId == STOCK_DARK_PALETTE_ID || savedPaletteId == STOCK_LIGHT_PALETTE_ID)
        val legacyWallpaperAccent = savedPaletteId == null ||
            (savedPaletteId == CUSTOM_PALETTE_ID && WallpaperAccentMemory.read(context) != null) ||
            legacyStockAccent
        if (savedPaletteId == MATERIAL_YOU_ID || legacyWallpaperAccent) {
            if (!seenBrightnessChoice) {
                brightnessMode = when {
                    savedPaletteId == null || savedPaletteId == MATERIAL_YOU_ID ->
                        BrightnessMode.SYSTEM
                    savedIsLight -> BrightnessMode.LIGHT
                    else -> BrightnessMode.DARK
                }
            }
            val resolved = materialYouPalette(context, preferredLight(context))
            apply(resolved, persist = false)
            if (savedPaletteId == CUSTOM_PALETTE_ID) WallpaperAccentMemory.forget(context)
            prefs.edit()
                .putString(KEY_PALETTE_ID, MATERIAL_YOU_ID)
                .putString(KEY_BRIGHTNESS_MODE, brightnessMode.name)
                .apply()
            return
        }

        val resolved = if (savedPaletteId == CUSTOM_PALETTE_ID) {
            val fallbackSeed = presetsFor(language, savedIsLight).first().seed
            val seed = Color(prefs.getInt(KEY_CUSTOM_ACCENT, fallbackSeed.toArgb()))
            customPalette(seed, savedIsLight)
        } else {
            presetsFor(language).find { it.id == savedPaletteId } ?: presetsFor(language, savedIsLight).first()
        }
        apply(resolved, persist = false)
        if (!seenBrightnessChoice) {
            brightnessMode = if (savedIsLight) BrightnessMode.LIGHT else BrightnessMode.DARK
            prefs.edit().putString(KEY_BRIGHTNESS_MODE, brightnessMode.name).apply()
        }
        // The saved palette is only the last snapshot; in automatic mode follow the phone now.
        syncWithSystem(context)
    }

    /** The user picked Automatic, Light or Dark on the Appearance page. */
    fun setBrightnessMode(context: Context, mode: BrightnessMode) {
        brightnessMode = mode
        applyBrightness(context, preferredLight(context))
        persistToPrefs(context, palette, chosen = false, brightness = mode)
    }

    /** The user picked the wallpaper-derived Material You palette. */
    fun selectMaterialYou(context: Context) {
        WallpaperAccentMemory.forget(context)
        val resolved = materialYouPalette(context, palette.isLight)
        apply(resolved, persist = true, context = context)
    }

    /** The user picked one of the fixed accent presets, so stop following the wallpaper. */
    fun selectPreset(context: Context, preset: AppColorPalette) {
        WallpaperAccentMemory.forget(context)
        apply(preset, persist = true, context = context)
    }

    /** The user picked a manual custom accent seed. */
    fun selectCustom(context: Context, accent: Color) {
        WallpaperAccentMemory.forget(context)
        apply(customPalette(accent, palette.isLight), persist = true, context = context)
    }

    /**
     * Re-reads the wallpaper-derived palette when Material You is active. Called when the wallpaper
     * changes and whenever the app starts or returns to the foreground. Manual presets and custom
     * accents are left untouched.
     */
    fun refreshWallpaperAccent(context: Context) {
        wallpaperRevision++
        if (palette.id != MATERIAL_YOU_ID) return
        val next = materialYouPalette(context, palette.isLight)
        if (!next.scheme.hasSameCoreRoles(palette.scheme)) {
            apply(next, persist = false)
        }
    }

    /** Re-applies the phone's brightness when Automatic is on; called on a configuration change. */
    fun syncWithSystem(context: Context) {
        if (brightnessMode != BrightnessMode.SYSTEM) return
        applyBrightness(context, preferredLight(context))
    }

    /** Whether the palette should be light right now, given [brightnessMode]. */
    fun preferredLight(context: Context): Boolean = when (brightnessMode) {
        BrightnessMode.LIGHT -> true
        BrightnessMode.DARK -> false
        BrightnessMode.SYSTEM ->
            (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) !=
                Configuration.UI_MODE_NIGHT_YES
    }

    /** Switches light/dark in place, keeping the Material You mode, custom seed or preset slot. */
    private fun applyBrightness(context: Context, light: Boolean) {
        val current = palette
        if (current.isLight == light) return
        val next = when (current.id) {
            MATERIAL_YOU_ID -> materialYouPalette(context, light)
            CUSTOM_PALETTE_ID -> customPalette(current.seed, light)
            else -> {
                val target = presetsFor(designLanguage, light)
                val slot = presetsFor(designLanguage, current.isLight).indexOfFirst { it.id == current.id }
                target.getOrElse(slot) { target.first() }
            }
        }
        apply(next, persist = false)
    }

    /** Switches the live theme immediately and (by default) persists the choice. */
    fun apply(newPalette: AppColorPalette, persist: Boolean = true, context: Context? = null) {
        palette = newPalette
        shapes = shapeTokensFor(designLanguage)

        if (persist && context != null) {
            persistToPrefs(context, newPalette)
        }
    }

    /**
     * Writes the active palette (and optionally a new brightness mode) in one atomic preference
     * edit. Palette choices also set [KEY_PALETTE_CHOSEN] so an upgrade never migrates them.
     */
    private fun persistToPrefs(
        context: Context,
        palette: AppColorPalette,
        chosen: Boolean = true,
        brightness: BrightnessMode? = null
    ) {
        context.getSharedPreferences(THEME_PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
            putString(KEY_PALETTE_ID, palette.id)
            if (palette.id == CUSTOM_PALETTE_ID) {
                putInt(KEY_CUSTOM_ACCENT, palette.seed.toArgb())
            }
            if (chosen) putBoolean(KEY_PALETTE_CHOSEN, true)
            if (brightness != null) putString(KEY_BRIGHTNESS_MODE, brightness.name)
        }.apply()
    }
}
