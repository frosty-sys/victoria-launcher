// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.victorialauncher.R
import dev.victorialauncher.VictoriaApp
import dev.victorialauncher.data.AppCategory
import dev.victorialauncher.data.AppInfo
import dev.victorialauncher.data.EntryKind
import dev.victorialauncher.data.Folder
import dev.victorialauncher.data.ScreenTimeRepository

/**
 * Niagara-style rounded ModalBottomSheet for long-pressing an app on the Home screen or App List.
 * Mirrors the uploaded screenshots with Edit favourites, App info, Screen time, Add to category,
 * Uninstall, collapsible Advanced section (Shortcuts, Edit icon/name, Hide), and Victoria settings.
 */
@Composable
fun AppActionBottomSheet(
    app: AppInfo,
    displayName: String,
    effectiveCategory: AppCategory,
    isFavorite: Boolean,
    favoritesEditable: Boolean,
    isHidden: Boolean,
    todayUsageMs: Long?,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAppInfo: () -> Unit,
    onScreenTime: () -> Unit,
    onAddToCategory: () -> Unit,
    onUninstall: () -> Unit,
    onOpenShortcuts: () -> Unit,
    onEditIconAndName: () -> Unit,
    onToggleHidden: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val repo = (context.applicationContext as VictoriaApp).appRepository
    val canUninstall = remember(app.packageName) {
        app.kind == EntryKind.APP && !repo.isSystemApp(app.packageName)
    }
    var advancedExpanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (advancedExpanded) 180f else 0f,
        animationSpec = spring(),
        label = "advancedChevron",
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(top = 24.dp, bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppIcon(app = app, sizeDp = 36)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = effectiveCategory.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (favoritesEditable) {
                SheetActionRow(
                    icon = if (isFavorite) Icons.Outlined.Star else Icons.Outlined.StarOutline,
                    label = stringResource(
                        if (isFavorite) R.string.sheet_remove_favourite else R.string.sheet_add_favourite
                    ),
                    testTag = "sheet_toggle_favorite",
                    onClick = { onDismiss(); onToggleFavorite() },
                )
            }

            if (app.kind == EntryKind.APP) {
                SheetActionRow(
                    icon = Icons.Outlined.Info,
                    label = stringResource(R.string.action_app_info),
                    testTag = "sheet_app_info",
                    onClick = { onDismiss(); onAppInfo() },
                )

                val usageLabel = todayUsageMs?.takeIf { it > 0L }?.let {
                    ScreenTimeRepository.formatDuration(it)
                }
                SheetActionRow(
                    icon = Icons.Outlined.HourglassEmpty,
                    label = stringResource(R.string.sheet_screen_time),
                    trailingText = usageLabel,
                    testTag = "sheet_screen_time",
                    onClick = { onDismiss(); onScreenTime() },
                )
            }

            SheetActionRow(
                icon = Icons.Outlined.Category,
                label = stringResource(R.string.sheet_add_to_category),
                testTag = "sheet_add_to_category",
                onClick = { onDismiss(); onAddToCategory() },
            )

            if (canUninstall) {
                SheetActionRow(
                    icon = Icons.Outlined.Delete,
                    label = stringResource(R.string.sheet_uninstall),
                    testTag = "sheet_uninstall",
                    onClick = { onDismiss(); onUninstall() },
                )
            }

            // Expandable Advanced section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_advanced_toggle")
                    .clickable { advancedExpanded = !advancedExpanded }
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(chevronRotation),
                )
                Spacer(Modifier.width(20.dp))
                Text(
                    text = stringResource(R.string.sheet_advanced),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            AnimatedVisibility(
                visible = advancedExpanded,
                enter = expandVertically(spring()) + fadeIn(),
                exit = shrinkVertically(spring()) + fadeOut(),
            ) {
                Column {
                    if (app.kind == EntryKind.APP) {
                        SheetActionRow(
                            icon = Icons.Outlined.OpenInNew,
                            label = stringResource(R.string.sheet_app_popup),
                            testTag = "sheet_app_shortcuts",
                            onClick = { onDismiss(); onOpenShortcuts() },
                        )
                    }
                    SheetActionRow(
                        icon = Icons.Outlined.Edit,
                        label = stringResource(R.string.sheet_edit_icon_name),
                        testTag = "sheet_edit_icon_name",
                        onClick = { onDismiss(); onEditIconAndName() },
                    )
                    SheetActionRow(
                        icon = if (isHidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        label = stringResource(
                            if (isHidden) R.string.applist_unhide else R.string.sheet_hide_from_list
                        ),
                        testTag = "sheet_toggle_hidden",
                        onClick = { onDismiss(); onToggleHidden() },
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )

            SheetActionRow(
                icon = Icons.Outlined.Settings,
                label = stringResource(R.string.sheet_victoria_settings),
                testTag = "sheet_victoria_settings",
                onClick = { onDismiss(); onOpenSettings() },
            )
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    trailingText: String? = null,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(20.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/**
 * Dialog allowing users to assign an app to a logical AppCategory (Social, Media, Tools, etc.)
 * or move it into a custom Home folder.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPickerDialog(
    appLabel: String,
    currentCategory: AppCategory,
    hasOverride: Boolean,
    folders: List<Folder>,
    onSelectCategory: (AppCategory?) -> Unit,
    onMoveToFolder: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.category_picker_title, appLabel)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = !hasOverride,
                        onClick = { onSelectCategory(null) },
                        label = { Text(stringResource(R.string.category_auto_reset)) },
                    )
                    AppCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = hasOverride && currentCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(cat.displayName) },
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_move_to_folder_row")
                        .clickable { onDismiss(); onMoveToFolder() }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.action_move_to_folder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_done))
            }
        },
    )
}

/**
 * Mindful Usage Breaker dialog shown when an app exceeds the user's configured daily threshold.
 */
@Composable
fun UsageBreakerDialog(
    appName: String,
    todayUsageMs: Long,
    onTakeBreak: () -> Unit,
    onContinueAnyway: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onTakeBreak,
        icon = {
            Icon(
                imageVector = Icons.Outlined.HourglassEmpty,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text(stringResource(R.string.usage_breaker_dialog_title)) },
        text = {
            Text(
                text = "$appName • ${ScreenTimeRepository.formatDuration(todayUsageMs)}",
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onTakeBreak,
                modifier = Modifier.testTag("usage_breaker_take_break"),
            ) {
                Text(stringResource(R.string.usage_breaker_take_break))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onContinueAnyway,
                modifier = Modifier.testTag("usage_breaker_continue"),
            ) {
                Text(stringResource(R.string.usage_breaker_continue))
            }
        },
    )
}
