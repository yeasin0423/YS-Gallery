package com.ys.gallery.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color

private const val PREFS_NAME = "prism_wallpaper_accent"
private const val KEY_ACCENT = "wallpaper_accent"

/**
 * Legacy marker from the old wallpaper-accent picker. Kept only so an upgraded install whose custom
 * accent came from its wallpaper is migrated to full Material You, and cleared once a palette is
 * chosen.
 */
object WallpaperAccentMemory {

    /** The wallpaper colour behind the old accent, or null if it was picked by hand or already gone. */
    fun read(context: Context): Color? = prefs(context)
        .takeIf { it.contains(KEY_ACCENT) }
        ?.let { Color(it.getInt(KEY_ACCENT, 0)) }

    fun forget(context: Context) {
        prefs(context).edit().remove(KEY_ACCENT).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
