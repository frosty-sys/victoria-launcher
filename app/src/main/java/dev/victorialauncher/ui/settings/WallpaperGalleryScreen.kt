// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.ui.settings

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.victorialauncher.R
import dev.victorialauncher.data.WallpaperCatalog
import dev.victorialauncher.data.WallpaperCategory
import dev.victorialauncher.data.WallpaperItem
import dev.victorialauncher.data.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WallpaperGalleryScreen(
    selectedWallpaperId: String?,
    onSelectLauncherWallpaper: (String?) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var previewItem by remember { mutableStateOf<WallpaperItem?>(null) }
    var applying by remember { mutableStateOf(false) }

    val filtered = remember(activeCategory) {
        if (activeCategory == WallpaperCategory.ALL) WallpaperCatalog.items
        else WallpaperCatalog.items.filter { it.category == activeCategory }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
        ) {
            NiagaraPillHeader(
                title = stringResource(R.string.niagara_wallpapers),
                onBack = onBack,
                trailing = {
                    if (selectedWallpaperId != null) {
                        IconButton(
                            onClick = {
                                onSelectLauncherWallpaper(null)
                                Toast.makeText(
                                    context,
                                    R.string.wallpaper_reset_system,
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                            modifier = Modifier.testTag("wallpaper_reset_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = stringResource(R.string.wallpaper_reset_system),
                            )
                        }
                    }
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WallpaperCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = activeCategory == cat,
                        onClick = { activeCategory = cat },
                        label = { Text(cat.label) },
                        modifier = Modifier.testTag("wallpaper_cat_${cat.name.lowercase()}"),
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("wallpaper_grid"),
            ) {
                items(filtered, key = { it.id }) { item ->
                    WallpaperTile(
                        item = item,
                        isSelected = item.id == selectedWallpaperId,
                        onClick = { previewItem = item },
                    )
                }
            }
        }
    }

    previewItem?.let { item ->
        WallpaperPreviewDialog(
            item = item,
            applying = applying,
            onDismiss = { if (!applying) previewItem = null },
            onApply = { target ->
                if (applying) return@WallpaperPreviewDialog
                if (target == WallpaperTarget.LAUNCHER_ONLY) {
                    onSelectLauncherWallpaper(item.id)
                    Toast.makeText(context, R.string.wallpaper_applied, Toast.LENGTH_SHORT).show()
                    previewItem = null
                } else {
                    applying = true
                    scope.launch {
                        val ok = withContext(Dispatchers.Default) {
                            WallpaperCatalog.applySystemWallpaper(context, item, target)
                        }
                        if (target == WallpaperTarget.HOME || target == WallpaperTarget.BOTH) {
                            // Also keep in-app wallpaper synced for instant visual feedback
                            onSelectLauncherWallpaper(item.id)
                        }
                        applying = false
                        Toast.makeText(
                            context,
                            if (ok) R.string.wallpaper_applied else R.string.settings_backup_failed,
                            Toast.LENGTH_SHORT,
                        ).show()
                        previewItem = null
                    }
                }
            },
        )
    }
}

@Composable
private fun WallpaperTile(
    item: WallpaperItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, item.id) {
        value = withContext(Dispatchers.Default) {
            WallpaperCatalog.renderBitmap(item, 320, 568)
        }
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "wallpaperTileScale",
    )

    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (isSelected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .background(Color(item.colors.firstOrNull() ?: 0xFF10141A.toInt()))
            .testTag("wallpaper_tile_${item.id}")
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Subtle bottom scrim for crisp title legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f))
                    )
                ),
        )

        // 4K badge
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.48f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
        ) {
            Text(
                text = stringResource(R.string.wallpaper_4k_badge),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
        }

        if (isSelected) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .size(26.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Text(
            text = item.name,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun WallpaperPreviewDialog(
    item: WallpaperItem,
    applying: Boolean,
    onDismiss: () -> Unit,
    onApply: (WallpaperTarget) -> Unit,
) {
    val fullBmp by produceState<Bitmap?>(initialValue = null, item.id) {
        value = withContext(Dispatchers.Default) {
            WallpaperCatalog.renderBitmap(item, 1080, 1920)
        }
    }
    val textColor = if (item.isDark) Color.White else Color(0xFF14181F)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            val bmp = fullBmp
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Close button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .testTag("wallpaper_preview_close"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_cancel),
                    tint = Color.White,
                )
            }

            // Live clock mock preview
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 28.dp, top = 88.dp),
            ) {
                Text(
                    text = "9:49",
                    color = textColor,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Light,
                )
                Text(
                    text = "Tue, 24 Nov",
                    color = textColor.copy(alpha = 0.88f),
                    fontSize = 18.sp,
                )
            }

            // Bottom apply sheet
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "4K UHD",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (applying) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(R.string.wallpaper_apply))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onApply(WallpaperTarget.BOTH) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallpaper_apply_both"),
                            ) {
                                Text(stringResource(R.string.wallpaper_apply_both))
                            }
                            OutlinedButton(
                                onClick = { onApply(WallpaperTarget.LAUNCHER_ONLY) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallpaper_apply_launcher"),
                            ) {
                                Text(stringResource(R.string.wallpaper_apply_launcher))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onApply(WallpaperTarget.HOME) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallpaper_apply_home"),
                            ) {
                                Text(stringResource(R.string.wallpaper_apply_home))
                            }
                            OutlinedButton(
                                onClick = { onApply(WallpaperTarget.LOCK) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallpaper_apply_lock"),
                            ) {
                                Text(stringResource(R.string.wallpaper_apply_lock))
                            }
                        }
                    }
                }
            }
        }
    }
}
