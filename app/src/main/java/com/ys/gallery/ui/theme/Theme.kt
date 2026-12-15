package com.ys.gallery.ui.theme

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

private const val REFERENCE_SMALLEST_WIDTH_DP = 420f

@Composable
fun GalleryTheme(
    content: @Composable () -> Unit
) {
    val targetTheme = ThemeState.currentTheme()
    val targetPalette = targetTheme.palette

    // Automatic brightness follows the phone. The activity is recreated when the system theme
    // changes (uiMode is not in configChanges), so re-checking here is enough to keep up.
    val context = LocalContext.current
    val nightMode = LocalConfiguration.current.uiMode and Configuration.UI_MODE_NIGHT_MASK
    LaunchedEffect(nightMode) { ThemeState.syncWithSystem(context) }

    // Palette changes (Material You roles, accent, light/dark) cross-fade instead of cutting over.
    val scheme = animateColorScheme(targetPalette.scheme)
    val palette = targetPalette.copy(scheme = scheme)
    val theme = targetTheme.copy(palette = palette)
    val light = targetPalette.isLight

    // UI size follows the physical screen: layouts are tuned for a ~420dp wide phone, so narrower or
    // denser screens (e.g. the Galaxy A15 at 384dp) scale everything down proportionally instead of
    // showing bars and text larger than the system's own apps. Tablets keep the normal size.
    val baseDensity = LocalDensity.current
    val smallestWidthDp = LocalConfiguration.current.smallestScreenWidthDp
    val scaledDensity = remember(baseDensity, smallestWidthDp) {
        val uiScale = (smallestWidthDp / REFERENCE_SMALLEST_WIDTH_DP).coerceIn(0.8f, 1f)
        Density(baseDensity.density * uiScale, baseDensity.fontScale)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                // Content is drawn edge-to-edge underneath both system bars (the glass bars blur it),
                // so the bars themselves stay transparent and only their icon color follows the theme.
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                // No system scrim behind 3-button navigation; the app's own bottom fade blends it instead.
                window.isNavigationBarContrastEnforced = false
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = light
                insetsController.isAppearanceLightNavigationBars = light
            }
        }
    }

    CompositionLocalProvider(LocalAppTheme provides theme, LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography
        ) {
            // Every clickable without an explicit indication gets the One UI press feedback.
            CompositionLocalProvider(
                LocalIndication provides com.ys.gallery.ui.design.rememberThemedIndication(),
                content = content
            )
        }
    }
}

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    val spec = tween<Color>(durationMillis = 450)
    val primary by animateColorAsState(target.primary, spec, label = "palette_primary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "palette_on_primary")
    val primaryContainer by animateColorAsState(target.primaryContainer, spec, label = "palette_primary_container")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, spec, label = "palette_on_primary_container")
    val inversePrimary by animateColorAsState(target.inversePrimary, spec, label = "palette_inverse_primary")
    val secondary by animateColorAsState(target.secondary, spec, label = "palette_secondary")
    val onSecondary by animateColorAsState(target.onSecondary, spec, label = "palette_on_secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, spec, label = "palette_secondary_container")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, spec, label = "palette_on_secondary_container")
    val tertiary by animateColorAsState(target.tertiary, spec, label = "palette_tertiary")
    val onTertiary by animateColorAsState(target.onTertiary, spec, label = "palette_on_tertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, spec, label = "palette_tertiary_container")
    val onTertiaryContainer by animateColorAsState(target.onTertiaryContainer, spec, label = "palette_on_tertiary_container")
    val background by animateColorAsState(target.background, spec, label = "palette_background")
    val onBackground by animateColorAsState(target.onBackground, spec, label = "palette_on_background")
    val surface by animateColorAsState(target.surface, spec, label = "palette_surface")
    val onSurface by animateColorAsState(target.onSurface, spec, label = "palette_on_surface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, spec, label = "palette_surface_variant")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, spec, label = "palette_on_surface_variant")
    val surfaceTint by animateColorAsState(target.surfaceTint, spec, label = "palette_surface_tint")
    val inverseSurface by animateColorAsState(target.inverseSurface, spec, label = "palette_inverse_surface")
    val inverseOnSurface by animateColorAsState(target.inverseOnSurface, spec, label = "palette_inverse_on_surface")
    val error by animateColorAsState(target.error, spec, label = "palette_error")
    val onError by animateColorAsState(target.onError, spec, label = "palette_on_error")
    val errorContainer by animateColorAsState(target.errorContainer, spec, label = "palette_error_container")
    val onErrorContainer by animateColorAsState(target.onErrorContainer, spec, label = "palette_on_error_container")
    val outline by animateColorAsState(target.outline, spec, label = "palette_outline")
    val outlineVariant by animateColorAsState(target.outlineVariant, spec, label = "palette_outline_variant")
    val scrim by animateColorAsState(target.scrim, spec, label = "palette_scrim")
    val surfaceBright by animateColorAsState(target.surfaceBright, spec, label = "palette_surface_bright")
    val surfaceDim by animateColorAsState(target.surfaceDim, spec, label = "palette_surface_dim")
    val surfaceContainerLowest by animateColorAsState(target.surfaceContainerLowest, spec, label = "palette_surface_container_lowest")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, spec, label = "palette_surface_container_low")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, spec, label = "palette_surface_container")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, spec, label = "palette_surface_container_high")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, spec, label = "palette_surface_container_highest")

    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest
    )
}
