// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.victorialauncher.BuildConfig
import dev.victorialauncher.R
import dev.victorialauncher.data.AppFont
import dev.victorialauncher.data.AppInfo
import dev.victorialauncher.data.AzStripVisibility
import dev.victorialauncher.data.DarkThemeMode
import dev.victorialauncher.data.IconPackRepository.IconPackInfo
import dev.victorialauncher.data.IconShape
import dev.victorialauncher.data.NiagaraConfig
import dev.victorialauncher.data.TextColorMode
import dev.victorialauncher.data.WallpaperCatalog
import dev.victorialauncher.ui.common.AppIcon
import dev.victorialauncher.ui.common.iconShapePath

/**
 * Rounded pill header matching Niagara Launcher's clean settings sub-screens ("Features",
 * "Look", "Wallpapers", "Advanced").
 */
@Composable
fun NiagaraPillHeader(
    title: String,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 6.dp)
                        .testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.Center),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp),
                ) {
                    trailing()
                }
            }
        }
    }
}

/**
 * Minimal twin-wave emblem drawn cleanly for the Victoria Settings Hub header.
 */
@Composable
private fun VictoriaSettingsEmblem(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Canvas(modifier = modifier.size(72.dp)) {
        val w = size.width
        val h = size.height
        val leftWave = Path().apply {
            moveTo(w * 0.22f, h * 0.16f)
            cubicTo(w * 0.50f, h * 0.30f, w * 0.48f, h * 0.72f, w * 0.18f, h * 0.84f)
            cubicTo(w * 0.38f, h * 0.94f, w * 0.56f, h * 0.74f, w * 0.54f, h * 0.48f)
            cubicTo(w * 0.52f, h * 0.26f, w * 0.36f, h * 0.14f, w * 0.22f, h * 0.16f)
            close()
        }
        val rightWave = Path().apply {
            moveTo(w * 0.62f, h * 0.10f)
            cubicTo(w * 0.46f, h * 0.36f, w * 0.48f, h * 0.68f, w * 0.78f, h * 0.84f)
            cubicTo(w * 0.66f, h * 0.66f, w * 0.68f, h * 0.36f, w * 0.86f, h * 0.20f)
            cubicTo(w * 0.78f, h * 0.12f, w * 0.68f, h * 0.08f, w * 0.62f, h * 0.10f)
            close()
        }
        drawPath(
            path = leftWave,
            brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.75f), primary)),
        )
        drawPath(
            path = rightWave,
            brush = Brush.verticalGradient(listOf(tertiary, primary)),
        )
    }
}

/**
 * Main Niagara-inspired Victoria Settings Hub.
 */
@Composable
fun NiagaraSettingsHubScreen(
    onOpenFeatures: () -> Unit,
    onOpenLook: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenLayoutAndGestures: () -> Unit,
    onOpenAdvanced: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_hub_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                VictoriaSettingsEmblem()
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HubCategoryRow(
                icon = Icons.Outlined.StarOutline,
                title = stringResource(R.string.niagara_features),
                testTag = "settings_hub_features",
                onClick = onOpenFeatures,
            )
            HubCategoryRow(
                icon = Icons.Outlined.Brush,
                title = stringResource(R.string.niagara_look),
                testTag = "settings_hub_look",
                onClick = onOpenLook,
            )
            HubCategoryRow(
                icon = Icons.Outlined.Wallpaper,
                title = stringResource(R.string.niagara_wallpapers),
                badge = "${WallpaperCatalog.items.size} · 4K",
                testTag = "settings_hub_wallpapers",
                onClick = onOpenWallpapers,
            )
            HubCategoryRow(
                icon = Icons.Outlined.Tune,
                title = stringResource(R.string.niagara_layout_gestures),
                testTag = "settings_hub_layout_gestures",
                onClick = onOpenLayoutAndGestures,
            )
            HubCategoryRow(
                icon = Icons.Outlined.MoreHoriz,
                title = stringResource(R.string.niagara_advanced),
                testTag = "settings_hub_advanced",
                onClick = onOpenAdvanced,
            )
        }
    }
}

@Composable
private fun HubCategoryRow(
    icon: ImageVector,
    title: String,
    badge: String? = null,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.width(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (badge != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

/**
 * Features sub-screen matching the Niagara Features screenshot.
 */
@Composable
fun FeaturesSettingsScreen(
    niagaraConfig: NiagaraConfig,
    hiddenCount: Int,
    nowPlayingEnabled: Boolean,
    notificationBadges: Boolean,
    notificationPreviews: Boolean,
    doubleTapToLock: Boolean,
    sortByUsage: Boolean,
    allowRotation: Boolean,
    hapticsEnabled: Boolean,
    onSetShowHomeClock: (Boolean) -> Unit,
    onSetShowScreenTimeWidget: (Boolean) -> Unit,
    onSetNowPlayingEnabled: (Boolean) -> Unit,
    onAddSystemWidget: () -> Unit,
    onSetNotificationBadges: (Boolean) -> Unit,
    onSetNotificationPreviews: (Boolean) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenHiddenApps: () -> Unit,
    onSetAutoCategorize: (Boolean) -> Unit,
    onOpenMusicApps: () -> Unit,
    onSetUsageBreakerEnabled: (Boolean) -> Unit,
    onSetUsageBreakerMinutes: (Int) -> Unit,
    onSetVictoriaButtonEnabled: (Boolean) -> Unit,
    onSetDoubleTapToLock: (Boolean) -> Unit,
    onSetSuggestOftenUsed: (Boolean) -> Unit,
    onSetSortByUsage: (Boolean) -> Unit,
    onSetAllowRotation: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    var widgetExpanded by remember { mutableStateOf(false) }
    var notificationsExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            NiagaraPillHeader(
                title = stringResource(R.string.niagara_features),
                onBack = onBack,
            )

            // Victoria widget expandable
            CleanNavRow(
                icon = Icons.Outlined.Widgets,
                title = stringResource(R.string.niagara_widget),
                testTag = "features_widget_row",
                onClick = { widgetExpanded = !widgetExpanded },
            )
            AnimatedVisibility(
                visible = widgetExpanded,
                enter = expandVertically(spring()) + fadeIn(),
                exit = shrinkVertically(spring()) + fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        CompactSwitchRow(
                            title = stringResource(R.string.niagara_home_clock),
                            checked = niagaraConfig.showHomeClock,
                            onCheckedChange = onSetShowHomeClock,
                            testTag = "toggle_home_clock",
                        )
                        CompactSwitchRow(
                            title = stringResource(R.string.niagara_screen_time_widget),
                            checked = niagaraConfig.showScreenTimeWidget,
                            onCheckedChange = onSetShowScreenTimeWidget,
                            testTag = "toggle_screen_time",
                        )
                        CompactSwitchRow(
                            title = stringResource(R.string.settings_now_playing_show),
                            checked = nowPlayingEnabled,
                            onCheckedChange = onSetNowPlayingEnabled,
                            testTag = "toggle_now_playing",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onAddSystemWidget)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.widget_add),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Notifications expandable
            CleanNavRow(
                icon = Icons.Outlined.Notifications,
                title = stringResource(R.string.settings_section_notifications),
                testTag = "features_notifications_row",
                onClick = { notificationsExpanded = !notificationsExpanded },
            )
            AnimatedVisibility(
                visible = notificationsExpanded,
                enter = expandVertically(spring()) + fadeIn(),
                exit = shrinkVertically(spring()) + fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        CompactSwitchRow(
                            title = stringResource(R.string.settings_notification_badges),
                            checked = notificationBadges,
                            onCheckedChange = onSetNotificationBadges,
                            testTag = "toggle_notif_badges",
                        )
                        CompactSwitchRow(
                            title = stringResource(R.string.settings_notification_previews),
                            checked = notificationPreviews,
                            onCheckedChange = onSetNotificationPreviews,
                            testTag = "toggle_notif_previews",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenNotificationAccess)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_open_settings),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            CleanNavRow(
                icon = Icons.Outlined.VisibilityOff,
                title = stringResource(R.string.settings_hidden_apps),
                value = if (hiddenCount > 0) "$hiddenCount" else null,
                testTag = "features_hidden_apps",
                onClick = onOpenHiddenApps,
            )

            CleanSwitchRow(
                icon = Icons.Outlined.Category,
                title = stringResource(R.string.niagara_auto_categorize),
                checked = niagaraConfig.autoCategorizeApps,
                onCheckedChange = onSetAutoCategorize,
                testTag = "features_auto_categorize",
            )

            CleanNavRow(
                icon = Icons.Outlined.MusicNote,
                title = stringResource(R.string.niagara_music_apps),
                value = if (niagaraConfig.musicApps.isNotEmpty()) "${niagaraConfig.musicApps.size}" else null,
                testTag = "features_music_apps",
                onClick = onOpenMusicApps,
            )

            CleanSwitchRow(
                icon = Icons.Outlined.Timer,
                title = stringResource(R.string.niagara_usage_breaker),
                checked = niagaraConfig.usageBreakerEnabled,
                onCheckedChange = onSetUsageBreakerEnabled,
                testTag = "features_usage_breaker",
            )
            AnimatedVisibility(visible = niagaraConfig.usageBreakerEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 72.dp, end = 20.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(30, 45, 60, 90, 120).forEach { mins ->
                        FilterChip(
                            selected = niagaraConfig.usageBreakerMinutes == mins,
                            onClick = { onSetUsageBreakerMinutes(mins) },
                            label = { Text("${mins}m") },
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.niagara_for_power_users),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
            )

            CleanSwitchRow(
                icon = Icons.Outlined.AutoAwesome,
                title = stringResource(R.string.niagara_enable_button),
                checked = niagaraConfig.victoriaButtonEnabled,
                onCheckedChange = onSetVictoriaButtonEnabled,
                testTag = "features_victoria_button",
            )
            CleanSwitchRow(
                icon = Icons.Outlined.Lock,
                title = stringResource(R.string.niagara_quick_lock),
                checked = doubleTapToLock,
                onCheckedChange = onSetDoubleTapToLock,
                testTag = "features_quick_lock",
            )
            CleanSwitchRow(
                icon = Icons.Outlined.Apps,
                title = stringResource(R.string.niagara_suggest_often_used),
                checked = niagaraConfig.suggestOftenUsed,
                onCheckedChange = onSetSuggestOftenUsed,
                testTag = "features_suggest_often_used",
            )
            CleanSwitchRow(
                icon = Icons.Outlined.SortByAlpha,
                title = stringResource(R.string.niagara_sort_by_usage),
                checked = sortByUsage,
                onCheckedChange = onSetSortByUsage,
                testTag = "features_sort_by_usage",
            )
            CleanSwitchRow(
                icon = Icons.Outlined.ScreenRotation,
                title = stringResource(R.string.niagara_allow_rotation),
                checked = allowRotation,
                onCheckedChange = onSetAllowRotation,
                testTag = "features_allow_rotation",
            )
            CleanSwitchRow(
                icon = Icons.Outlined.Vibration,
                title = stringResource(R.string.niagara_haptic_feedback),
                checked = hapticsEnabled,
                onCheckedChange = onSetHapticsEnabled,
                testTag = "features_haptics",
            )
        }
    }
}

/**
 * Look sub-screen matching the Niagara Look screenshot with full Adaptive Icon Shapes & Themes,
 * Wallpapers gallery link, Dark theme, Text colour, and Font controls.
 */
@Composable
fun LookSettingsScreen(
    niagaraConfig: NiagaraConfig,
    iconShape: IconShape,
    themedIcons: Boolean,
    iconPacks: List<IconPackInfo>,
    iconPackPackage: String?,
    dimWallpaperAlpha: Float,
    hideStatusBar: Boolean,
    azStripVisibility: AzStripVisibility,
    showFavoriteLabels: Boolean,
    textColorMode: TextColorMode,
    font: AppFont,
    onOpenWallpapers: () -> Unit,
    onSetIconShape: (IconShape) -> Unit,
    onSetThemedIcons: (Boolean) -> Unit,
    onSetIconPack: (String?) -> Unit,
    onSetOffsetWallpaper: (Boolean) -> Unit,
    onSetDimWallpaper: (Boolean) -> Unit,
    onSetHideStatusBar: (Boolean) -> Unit,
    onSetHideAlphabet: (Boolean) -> Unit,
    onSetHideFavouriteNames: (Boolean) -> Unit,
    onSetDarkThemeMode: (DarkThemeMode) -> Unit,
    onSetTextColorMode: (TextColorMode) -> Unit,
    onSetFont: (AppFont) -> Unit,
    onBack: () -> Unit,
) {
    var showDarkThemeDialog by remember { mutableStateOf(false) }
    var showTextColorDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var showIconPackDialog by remember { mutableStateOf(false) }

    val selectedPackLabel = remember(iconPacks, iconPackPackage) {
        iconPacks.firstOrNull { it.packageName == iconPackPackage }?.label
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            NiagaraPillHeader(
                title = stringResource(R.string.niagara_look),
                onBack = onBack,
            )

            // Wallpapers gallery shortcut
            CleanNavRow(
                icon = Icons.Outlined.Wallpaper,
                title = stringResource(R.string.niagara_wallpapers),
                value = WallpaperCatalog.findById(niagaraConfig.selectedWallpaperId)?.name
                    ?: "${WallpaperCatalog.items.size} · 4K",
                testTag = "look_wallpapers_row",
                onClick = onOpenWallpapers,
            )

            // Adaptive Icon Shape visual picker
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.icon_shape),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconShape.entries.forEach { shape ->
                        AdaptiveShapePreviewChip(
                            shape = shape,
                            selected = shape == iconShape,
                            onClick = { onSetIconShape(shape) },
                        )
                    }
                }
            }

            CleanSwitchRow(
                icon = null,
                title = stringResource(R.string.settings_icon_pack_themed),
                checked = themedIcons,
                onCheckedChange = onSetThemedIcons,
                testTag = "look_themed_icons",
            )

            CleanValueRow(
                title = stringResource(R.string.settings_icon_pack),
                value = selectedPackLabel ?: stringResource(R.string.settings_icon_pack_default),
                testTag = "look_icon_pack",
                onClick = { showIconPackDialog = true },
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            )

            CleanSwitchRow(
                icon = null,
                title = stringResource(R.string.niagara_offset_wallpaper),
                checked = niagaraConfig.offsetWallpaper,
                onCheckedChange = onSetOffsetWallpaper,
                testTag = "look_offset_wallpaper",
            )
            CleanSwitchRow(
                icon = null,
                title = stringResource(R.string.niagara_dim_wallpaper),
                checked = dimWallpaperAlpha > 0.05f,
                onCheckedChange = onSetDimWallpaper,
                testTag = "look_dim_wallpaper",
            )
            CleanSwitchRow(
                icon = null,
                title = stringResource(R.string.niagara_hide_status_bar),
                checked = hideStatusBar,
                onCheckedChange = onSetHideStatusBar,
                testTag = "look_hide_status_bar",
            )
            CleanSwitchRow(
                icon = null,
                title = stringResource(R.string.niagara_hide_alphabet),
                checked = azStripVisibility == AzStripVisibility.NEVER,
                onCheckedChange = onSetHideAlphabet,
                testTag = "look_hide_alphabet",
            )
            CleanSwitchRow(
                icon = null,
                title = stringResource(R.string.niagara_hide_favourite_names),
                checked = !showFavoriteLabels,
                onCheckedChange = onSetHideFavouriteNames,
                testTag = "look_hide_favourite_names",
            )

            CleanValueRow(
                title = stringResource(R.string.dark_theme_title),
                value = stringResource(niagaraConfig.darkThemeMode.labelRes()),
                testTag = "look_dark_theme",
                onClick = { showDarkThemeDialog = true },
            )
            CleanValueRow(
                title = stringResource(R.string.niagara_text_colour),
                value = stringResource(textColorMode.labelRes()),
                testTag = "look_text_color",
                onClick = { showTextColorDialog = true },
            )
            CleanValueRow(
                title = stringResource(R.string.settings_font),
                value = stringResource(font.labelRes()),
                testTag = "look_font",
                onClick = { showFontDialog = true },
            )
        }
    }

    if (showDarkThemeDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.dark_theme_title),
            options = DarkThemeMode.entries.map { it to stringResource(it.labelRes()) },
            selected = niagaraConfig.darkThemeMode,
            onSelect = { onSetDarkThemeMode(it); showDarkThemeDialog = false },
            onDismiss = { showDarkThemeDialog = false },
        )
    }

    if (showTextColorDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.niagara_text_colour),
            options = TextColorMode.entries.map { it to stringResource(it.labelRes()) },
            selected = textColorMode,
            onSelect = { onSetTextColorMode(it); showTextColorDialog = false },
            onDismiss = { showTextColorDialog = false },
        )
    }

    if (showFontDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.settings_font),
            options = AppFont.entries.filter { it != AppFont.CUSTOM }.map { it to stringResource(it.labelRes()) },
            selected = font,
            onSelect = { onSetFont(it); showFontDialog = false },
            onDismiss = { showFontDialog = false },
        )
    }

    if (showIconPackDialog) {
        val options = buildList<Pair<String?, String>> {
            add(null to stringResource(R.string.settings_icon_pack_default))
            iconPacks.forEach { add(it.packageName to it.label) }
        }
        SingleChoiceDialog(
            title = stringResource(R.string.settings_icon_pack),
            options = options,
            selected = iconPackPackage,
            onSelect = { onSetIconPack(it); showIconPackDialog = false },
            onDismiss = { showIconPackDialog = false },
        )
    }
}

@Composable
private fun AdaptiveShapePreviewChip(
    shape: IconShape,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceContainerHigh
    val shapeColor = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier
            .testTag("icon_shape_${shape.name.lowercase()}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Canvas(modifier = Modifier.size(30.dp)) {
                val px = size.width.toInt().coerceAtLeast(8)
                val androidPath = iconShapePath(shape, px)
                drawPath(path = androidPath.asComposePath(), color = shapeColor)
            }
            Text(
                text = stringResource(shape.labelRes()),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * Advanced sub-screen matching the Niagara Advanced screenshot.
 */
@Composable
fun AdvancedSettingsScreen(
    onOpenAppInfo: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onRestartLauncher: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showBackupDialog by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            NiagaraPillHeader(
                title = stringResource(R.string.niagara_advanced),
                onBack = onBack,
            )

            CleanNavRow(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.settings_app_info),
                value = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                testTag = "advanced_app_info",
                onClick = onOpenAppInfo,
            )
            CleanNavRow(
                icon = Icons.Outlined.Save,
                title = stringResource(R.string.niagara_backup_restore),
                testTag = "advanced_backup_restore",
                onClick = { showBackupDialog = true },
            )
            CleanNavRow(
                icon = Icons.Outlined.Description,
                title = stringResource(R.string.niagara_changelog),
                testTag = "advanced_changelog",
                onClick = { showChangelogDialog = true },
            )
            CleanNavRow(
                icon = Icons.Outlined.Home,
                title = stringResource(R.string.niagara_change_default),
                testTag = "advanced_default_launcher",
                onClick = onOpenHomeSettings,
            )
            CleanNavRow(
                icon = Icons.Outlined.Delete,
                title = stringResource(R.string.niagara_uninstall_launcher),
                testTag = "advanced_uninstall",
                onClick = {
                    val intent = Intent(Intent.ACTION_DELETE).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                },
            )
            CleanNavRow(
                icon = Icons.Outlined.Refresh,
                title = stringResource(R.string.niagara_restart_launcher),
                testTag = "advanced_restart",
                onClick = onRestartLauncher,
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            )

            CleanValueRow(
                title = stringResource(R.string.niagara_open_source_licences),
                value = null,
                testTag = "advanced_licences",
                onClick = { showLicensesDialog = true },
            )
        }
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text(stringResource(R.string.niagara_backup_restore)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showBackupDialog = false; onExportSettings() }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                    ) {
                        Text(stringResource(R.string.settings_export), style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showBackupDialog = false; onImportSettings() }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                    ) {
                        Text(stringResource(R.string.settings_import), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            title = { Text(stringResource(R.string.niagara_changelog)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Live Clock, Date, Battery & Screen Time card")
                    Text("• Optional Auto-categorization & manual categories")
                    Text("• Adaptive Icon shapes (Squircle, Teardrop, Pebble) & themes")
                    Text("• 36 built-in 4K procedural wallpapers")
                    Text("• Music apps auto-surface & Usage Breaker")
                    Text("• Fluid wave animations & instant search")
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) {
                    Text(stringResource(R.string.action_done))
                }
            },
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = { Text(stringResource(R.string.niagara_open_source_licences)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Victoria Launcher — GPL-3.0-or-later")
                    Text("AndroidX & Jetpack Compose — Apache 2.0")
                    Text("Kotlin & Coroutines — Apache 2.0")
                }
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text(stringResource(R.string.action_done))
                }
            },
        )
    }
}

/**
 * Multi-select picker for Music apps shown when headphones or Bluetooth speakers connect.
 */
@Composable
fun MusicAppsPickerScreen(
    allApps: List<AppInfo>,
    selectedKeys: Set<String>,
    nameOverrides: Map<String, String>,
    onToggleApp: (String, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val sorted = remember(allApps, selectedKeys) {
        allApps.sortedWith(
            compareByDescending<AppInfo> { it.key in selectedKeys }
                .thenBy { (nameOverrides[it.key] ?: it.label).lowercase() }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            NiagaraPillHeader(
                title = stringResource(R.string.niagara_music_apps),
                onBack = onBack,
            )
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(sorted, key = { it.key }) { app ->
                    val checked = app.key in selectedKeys
                    val label = nameOverrides[app.key] ?: app.label
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleApp(app.key, !checked) }
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AppIcon(app = app, sizeDp = 40)
                        Spacer(Modifier.width(16.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleApp(app.key, it) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanNavRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CleanValueRow(
    title: String,
    value: String?,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CleanSwitchRow(
    icon: ImageVector?,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(22.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CompactSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun <T> SingleChoiceDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(value) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = value == selected, onClick = { onSelect(value) })
                        Spacer(Modifier.width(12.dp))
                        Text(text = label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
