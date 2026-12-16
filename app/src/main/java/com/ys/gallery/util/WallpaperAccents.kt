package com.ys.gallery.util

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The colours Android has extracted from the home-screen wallpaper.
 *
 * This reads the system's own palette, not the picture, so it needs no storage permission. On
 * Android 12+ Material You uses the platform's full dynamic colour scheme directly; these colours
 * seed the fallback tonal scheme on Android 10-11, where dynamic colours are unavailable.
 */
object WallpaperAccents {

    /** Up to a handful of colours from the wallpaper, with unusable ones dropped. */
    fun read(context: Context, light: Boolean): List<Color> =
        (extracted(context) + dynamic(context, light))
            // A near-black or near-white colour makes a flat grey palette, so skip it when looking
            // for a useful seed.
            .filter { it.luminance() in 0.04f..0.92f }
            .distinct()
            .take(5)

    /** What the wallpaper itself reports. Live wallpapers and some ROMs answer with nothing. */
    private fun extracted(context: Context): List<Color> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return emptyList()
        val colors = runCatching {
            WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        }.getOrNull() ?: return emptyList()
        return listOfNotNull(colors.primaryColor, colors.secondaryColor, colors.tertiaryColor)
            .map { Color(it.toArgb()) }
    }

    /**
     * The system's Material You palette, which Android derives from the same wallpaper. This is the
     * one that actually answers on most modern phones, and it is already tuned to be usable as an
     * accent, so it fills in wherever the raw wallpaper colours come back empty.
     */
    private fun dynamic(context: Context, light: Boolean): List<Color> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return emptyList()
        val scheme = runCatching {
            if (light) dynamicLightColorScheme(context) else dynamicDarkColorScheme(context)
        }.getOrNull() ?: return emptyList()
        return listOf(scheme.primary, scheme.tertiary, scheme.secondary)
    }
}
