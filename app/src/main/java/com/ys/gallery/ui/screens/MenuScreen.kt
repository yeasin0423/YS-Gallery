package com.ys.gallery.ui.screens
import com.ys.gallery.ui.i18n.strings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ys.gallery.PerformanceProfile
import com.ys.gallery.ui.components.HsvColorPicker
import com.ys.gallery.ui.design.DialogButton
import com.ys.gallery.ui.design.DialogButtonStyle
import com.ys.gallery.ui.design.HazeSource
import com.ys.gallery.ui.design.ThemedDialog
import com.ys.gallery.ui.design.ThemedTopBar
import com.ys.gallery.ui.design.bottomBarContentPadding
import com.ys.gallery.ui.design.selectionPop
import com.ys.gallery.ui.design.pushSpec
import com.ys.gallery.ui.design.pushTransition
import com.ys.gallery.ui.design.screenBackground
import com.ys.gallery.ui.design.blockTouchesBelow
import com.ys.gallery.ui.theme.AppColorPalette
import com.ys.gallery.ui.theme.CUSTOM_PALETTE_ID
import com.ys.gallery.ui.theme.DesignLanguage
import com.ys.gallery.ui.theme.LocalAppTheme
import com.ys.gallery.ui.theme.MATERIAL_YOU_ID
import com.ys.gallery.ui.theme.materialYouPalette
import com.ys.gallery.ui.theme.ThemeState
import com.ys.gallery.ui.theme.isLight
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.flow.first

/** The app's full name, shown on the info pages; the launcher label (launcher_name) is "Gallery". */
internal const val APP_FULL_NAME = "YS-Gallery"

/** Sections of the settings sheet; every menu entry opens the sheet scrolled to its own section. */
enum class SettingsSection { DESIGN, SETTINGS, STORAGE, HELP, INFO }

/**
 * The One UI settings hub, pushed from the ⋮ menu: a compact top bar titled "Settings", then grouped
 * cards with coloured circle icons.
 *
 * Appearance, General, Storage and Info each open as their own pushed page.
 */
@Composable
fun MenuScreen(
    favoriteCount: Int,
    trashedCount: Int,
    internalFreeBytes: Long,
    internalTotalBytes: Long,
    sdCardFreeBytes: Long?,
    sdCardTotalBytes: Long?,
    appVersionName: String = "",
    graphicsQuality: PerformanceProfile = PerformanceProfile.MEDIUM,
    onSetGraphicsQuality: (PerformanceProfile) -> Unit = {},
    videoSeekSeconds: Int = 10,
    onSetVideoSeekSeconds: (Int) -> Unit = {},
    deleteDirectly: Boolean = false,
    onSetDeleteDirectly: (Boolean) -> Unit = {},
    canManageAllFiles: Boolean = false,
    hasAllFilesAccess: Boolean = false,
    onRequestAllFilesAccess: () -> Unit = {},
    onOpenFavorites: () -> Unit,
    onOpenTrash: () -> Unit,
    modifier: Modifier = Modifier,
    // Settings pages
    loadStorageStats: suspend () -> com.ys.gallery.data.MediaRepository.MediaStorageStats? = { null },
    onEmptyTrash: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    /** The settings hub is a pushed page without the tab bar, so it needs its own way back. */
    onBack: () -> Unit = {}
) {
    val theme = LocalAppTheme.current
    val palette = theme.palette

    // Each entry is pushed as its own page, like Samsung Settings.
    var page by remember { mutableStateOf<SettingsSection?>(null) }
    val openSection: (SettingsSection) -> Unit = { page = it }
    val openDesign = { openSection(SettingsSection.DESIGN) }
    val openSettings = { openSection(SettingsSection.SETTINGS) }
    val openStorage = { openSection(SettingsSection.STORAGE) }
    val openHelp = { openSection(SettingsSection.HELP) }
    val openInfo = { openSection(SettingsSection.INFO) }
    // The last page stays shown while it slides back out.
    val lastPage = remember { arrayOf(SettingsSection.DESIGN) }
    page?.let { lastPage[0] = it }
    val pageProgress = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (page != null) 1f else 0f,
        animationSpec = pushSpec(),
        label = "settings_page_push"
    )
    val pageShown by remember { androidx.compose.runtime.derivedStateOf { pageProgress.value > 0.001f } }
    // Composed only while a page is open: a handler added later takes priority over the tab's own back handler,
    // which merely enabling an always-present one would not.
    if (page != null) {
        androidx.activity.compose.BackHandler { page = null }
    }

    val menuScroll = rememberScrollState()
    // Backdrop for the pinned title bar, which blurs the list scrolling underneath it.
    val menuHaze = remember { HazeState() }

    Box(modifier = modifier.fillMaxSize()) {
        HazeSource(menuHaze, Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(menuScroll)
            ) {
                // Pinned compact bar: the title sits at the very top, like Samsung Settings.
                Spacer(modifier = Modifier.statusBarsPadding().height(64.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = bottomBarContentPadding(24.dp)),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Samsung Settings' grouped cards with coloured circle icons.
                    OneUiMenuContent(
                        onOpenFavorites = onOpenFavorites,
                        onOpenTrash = onOpenTrash,
                        onOpenDesign = openDesign,
                        onOpenSettings = openSettings,
                        onOpenStorage = openStorage,
                        onOpenHelp = openHelp,
                        onOpenInfo = openInfo
                    )
                }
            }
        }

        ThemedTopBar(
            title = strings.settings,
            onBack = onBack,
            hazeState = menuHaze,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    if (page != null || pageShown) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pushTransition({ pageProgress.value }, isTop = true)
                .screenBackground()
                .blockTouchesBelow()
        ) {
            OneUiSettingsPage(
                section = lastPage[0],
                onBack = { page = null },
                internalFreeBytes = internalFreeBytes,
                internalTotalBytes = internalTotalBytes,
                sdCardFreeBytes = sdCardFreeBytes,
                sdCardTotalBytes = sdCardTotalBytes,
                appVersionName = appVersionName,
                trashedCount = trashedCount,
                graphicsQuality = graphicsQuality,
                onSetGraphicsQuality = onSetGraphicsQuality,
                videoSeekSeconds = videoSeekSeconds,
                onSetVideoSeekSeconds = onSetVideoSeekSeconds,
                deleteDirectly = deleteDirectly,
                onSetDeleteDirectly = onSetDeleteDirectly,
                loadStorageStats = loadStorageStats,
                onEmptyTrash = onEmptyTrash,
                onOpenLibrary = onOpenLibrary,
                onOpenTrash = onOpenTrash,
                canManageAllFiles = canManageAllFiles,
                hasAllFilesAccess = hasAllFilesAccess,
                onRequestAllFilesAccess = onRequestAllFilesAccess
            )
        }
    }
}

/** Material You wallpaper palette, fixed accent presets, and a trailing custom seed swatch. */
@Composable
internal fun PaletteRow(
    presets: List<AppColorPalette>,
    currentPaletteId: String,
    onSelectMaterialYou: () -> Unit,
    onSelectPreset: (AppColorPalette) -> Unit,
    onOpenCustomEditor: () -> Unit
) {
    val palette = LocalAppTheme.current.palette
    val swatchShape = CircleShape
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        MaterialYouSwatch(
            selected = currentPaletteId == MATERIAL_YOU_ID,
            onClick = onSelectMaterialYou
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            presets.forEach { preset ->
                val isSelected = preset.id == currentPaletteId
                val label = strings.paletteLabel(preset)
                // Each swatch previews the preset's own tonal background, primary and tertiary roles.
                Box(
                    modifier = Modifier
                        .selectionPop(isSelected, fromScale = 0.72f, dampingRatio = 0.4f, stiffness = 600f)
                        .size(44.dp)
                        .clip(swatchShape)
                        .background(preset.background)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) palette.accent else palette.outlineVariant,
                            shape = swatchShape
                        )
                        .semantics { contentDescription = label }
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelectPreset(preset) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(preset.accent)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(preset.tertiary)
                            .border(1.5.dp, preset.background, CircleShape)
                    )
                }
            }
            val isCustomSelected = currentPaletteId == CUSTOM_PALETTE_ID
            Box(
                modifier = Modifier
                    .selectionPop(isCustomSelected, fromScale = 0.72f, dampingRatio = 0.4f, stiffness = 600f)
                    .size(44.dp)
                    .clip(swatchShape)
                    .background(if (isCustomSelected) palette.primaryContainer else palette.surfaceContainerHigh)
                    .border(
                        width = if (isCustomSelected) 2.5.dp else 1.dp,
                        color = if (isCustomSelected) palette.accent else palette.outline,
                        shape = swatchShape
                    )
                    .semantics { contentDescription = strings.customColor }
                    .selectable(
                        selected = isCustomSelected,
                        role = Role.RadioButton,
                        onClick = onOpenCustomEditor
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCustomSelected) {
                    Icon(
                        Icons.Rounded.Check,
                        null,
                        tint = palette.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(Icons.Rounded.Add, null, tint = palette.textMuted, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

/**
 * Full Material You wallpaper palette entry: a preview of the wallpaper's tonal colours with the
 * selected state drawn in the primary container role.
 */
@Composable
private fun MaterialYouSwatch(selected: Boolean, onClick: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalAppTheme.current.palette
    val lightMode = palette.isLight
    // Reuse the active animated scheme while Material You is selected; only query the platform
    // for the preview when the user is currently on a preset or custom accent.
    val previewScheme = if (palette.id == MATERIAL_YOU_ID) {
        palette.scheme
    } else {
        remember(lightMode, ThemeState.wallpaperRevision) {
            materialYouPalette(context, lightMode).scheme
        }
    }
    val previewColors = listOf(
        previewScheme.primary,
        previewScheme.secondary,
        previewScheme.tertiary,
        previewScheme.surfaceVariant
    )
    val shape = RoundedCornerShape(20.dp)
    val container = if (selected) palette.primaryContainer else palette.surfaceContainerHigh
    val content = if (selected) palette.onPrimaryContainer else palette.onSurface
    val supporting = if (selected) palette.onPrimaryContainer.copy(alpha = 0.76f) else palette.textMuted
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container)
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) palette.scheme.primary else Color.Transparent,
                shape = shape
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(previewScheme.surfaceContainerLowest),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                previewColors.take(4).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strings.materialYou,
                color = content,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = strings.materialYouDescription,
                color = supporting,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
        if (selected) {
            Icon(
                Icons.Rounded.Check,
                null,
                tint = content,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun CustomAccentDialog(
    lightMode: Boolean,
    initialAccent: Color,
    onConfirm: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    var pickedColor by remember { mutableStateOf(initialAccent) }
    ThemedDialog(
        onDismissRequest = onDismiss,
        title = strings.customAccentTitle,
        message = strings.customAccentMessage(lightMode, DesignLanguage.SAMSUNG_ONEUI.displayName),
        buttons = listOf(
            DialogButton(strings.cancel, DialogButtonStyle.Cancel, onClick = onDismiss),
            DialogButton(strings.apply, DialogButtonStyle.Primary) { onConfirm(pickedColor) }
        )
    ) {
        HsvColorPicker(
            initialColor = initialAccent,
            onColorChanged = { pickedColor = it }
        )
    }
}

/** Applies a manual custom accent seed, expanded into a full Material 3 tonal scheme. */
internal fun applyCustomAccent(context: android.content.Context, lightMode: Boolean, accent: Color) {
    ThemeState.selectCustom(context, accent)
}

internal fun graphicsQualityLabel(tier: PerformanceProfile): String = when (tier) {
    PerformanceProfile.LOW -> "Low"
    PerformanceProfile.MEDIUM -> "Medium"
    PerformanceProfile.HIGH -> "High"
    PerformanceProfile.ULTRA -> "Ultra"
}

