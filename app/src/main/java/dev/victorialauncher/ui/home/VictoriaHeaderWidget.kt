// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.core.content.ContextCompat
import dev.victorialauncher.R
import dev.victorialauncher.data.HomeAlignment
import dev.victorialauncher.data.ScreenTimeRepository
import dev.victorialauncher.data.ScreenTimeSnapshot
import dev.victorialauncher.data.WallpaperCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Niagara-inspired top header showing live Clock, Date, and Battery status directly on the home
 * screen without requiring system AppWidget binding, paired with a native Digital Wellbeing-style
 * Screen Time card powered by UsageStatsManager.
 */
@Composable
fun VictoriaHeaderWidget(
    showClock: Boolean,
    showScreenTime: Boolean,
    screenTime: ScreenTimeSnapshot,
    onRefreshScreenTime: () -> Unit,
    contentColor: Color,
    alignment: HomeAlignment,
    sidePaddingDp: Int,
    modifier: Modifier = Modifier,
) {
    if (!showClock && !showScreenTime) return

    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPct by remember { mutableIntStateOf(-1) }
    var isCharging by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_TIME_TICK,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    Intent.ACTION_DATE_CHANGED -> {
                        nowMillis = System.currentTimeMillis()
                    }
                    Intent.ACTION_BATTERY_CHANGED -> {
                        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                        if (level >= 0 && scale > 0) {
                            batteryPct = (level * 100) / scale
                        }
                        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                        isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                            status == BatteryManager.BATTERY_STATUS_FULL
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        val sticky = ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        if (sticky != null) {
            val level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            if (level >= 0 && scale > 0) batteryPct = (level * 100) / scale
            val status = sticky.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    val is24Hour = DateFormat.is24HourFormat(context)
    val timeText = remember(nowMillis, is24Hour) {
        val pattern = if (is24Hour) "H:mm" else "h:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(nowMillis))
    }

    val colAlignment = when (alignment) {
        HomeAlignment.LEFT -> Alignment.Start
        HomeAlignment.CENTER -> Alignment.CenterHorizontally
        HomeAlignment.RIGHT -> Alignment.End
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = sidePaddingDp.dp),
        horizontalAlignment = colAlignment,
    ) {
        if (showClock) {
            Text(
                text = timeText,
                color = contentColor,
                fontSize = 56.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1.5).sp,
                modifier = Modifier
                    .testTag("home_clock_time")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { context.startActivity(intent) }
                    }
                    .padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .testTag("home_clock_date_battery")
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        val builder = CalendarContract.CONTENT_URI.buildUpon()
                            .appendPath("time")
                            .appendPath(nowMillis.toString())
                        val intent = Intent(Intent.ACTION_VIEW, builder.build())
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { context.startActivity(intent) }
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(
                    text = dateText,
                    color = contentColor.copy(alpha = 0.9f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                )
                if (batteryPct >= 0) {
                    Spacer(Modifier.width(10.dp))
                    if (isCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = contentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "$batteryPct%",
                        color = contentColor.copy(alpha = 0.88f),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showScreenTime,
            enter = fadeIn(tween(240)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + shrinkVertically(),
        ) {
            Column {
                Spacer(Modifier.height(if (showClock) 16.dp else 4.dp))
                ScreenTimeCard(
                    snapshot = screenTime,
                    onRefresh = onRefreshScreenTime,
                    onCardClick = {
                        if (screenTime.hasPermission) {
                            ScreenTimeRepository.openDigitalWellbeing(context)
                        } else {
                            ScreenTimeRepository.openUsageAccessSettings(context)
                        }
                    },
                )
            }
        }
    }
}

/**
 * Digital Wellbeing-inspired dark rounded card displaying today's total screen time and top-used
 * app pills with a smooth spinning refresh control.
 */
@Composable
fun ScreenTimeCard(
    snapshot: ScreenTimeSnapshot,
    onRefresh: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val spinAngle = remember { Animatable(0f) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "screenTimeCardScale",
    )

    val chipPalette = listOf(
        Color(0xFF9AC5F4) to Color(0xFF0A2239),
        Color(0xFFBEE3DB) to Color(0xFF0B2A24),
        Color(0xFFC8E7C1) to Color(0xFF102A12),
        Color(0xFFE5D4ED) to Color(0xFF281633),
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF13161B).copy(alpha = 0.86f),
        tonalElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("home_screen_time_card")
            .clip(RoundedCornerShape(24.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onCardClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.screen_time_title),
                    color = Color(0xFFE2E6EC),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
                IconButton(
                    onClick = {
                        scope.launch {
                            spinAngle.snapTo(0f)
                            spinAngle.animateTo(360f, tween(520, easing = FastOutSlowInEasing))
                        }
                        onRefresh()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("screen_time_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.screen_time_title),
                        tint = Color(0xFFC8D0DC),
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = spinAngle.value },
                    )
                }
            }

            if (!snapshot.hasPermission) {
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassEmpty,
                        contentDescription = null,
                        tint = Color(0xFF8AB4F8),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.screen_time_enable),
                        color = Color(0xFF8AB4F8),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Text(
                    text = if (snapshot.totalMs > 0L) {
                        ScreenTimeRepository.formatDuration(snapshot.totalMs)
                    } else {
                        stringResource(R.string.screen_time_no_data)
                    },
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (snapshot.topApps.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        snapshot.topApps.take(3).forEachIndexed { idx, entry ->
                            val (bg, fg) = chipPalette[idx % chipPalette.size]
                            Surface(
                                shape = CircleShape,
                                color = bg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = ScreenTimeRepository.formatCompactDuration(entry.durationMs),
                                        color = fg,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = entry.label,
                                        color = fg.copy(alpha = 0.85f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders the user's selected in-app 4K procedural wallpaper behind the launcher when set,
 * supporting smooth parallax offset when [offsetWallpaper] is enabled.
 */
@Composable
fun InAppWallpaperLayer(
    wallpaperId: String?,
    offsetWallpaper: Boolean,
    appListOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    val item = remember(wallpaperId) { WallpaperCatalog.findById(wallpaperId) } ?: return

    val bitmap by produceState<Bitmap?>(initialValue = null, item.id) {
        value = withContext(Dispatchers.Default) {
            WallpaperCatalog.renderBitmap(item, 1080, 1920)
        }
    }

    val parallaxScale by animateFloatAsState(
        targetValue = if (appListOpen) 1.07f else if (offsetWallpaper) 1.04f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "wallpaperScale",
    )
    val parallaxX by animateFloatAsState(
        targetValue = if (offsetWallpaper) (if (appListOpen) -24f else 18f) else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "wallpaperOffsetX",
    )

    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = parallaxScale
                    scaleY = parallaxScale
                    translationX = parallaxX
                },
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(item.colors.firstOrNull() ?: 0xFF0A1018.toInt())),
        )
    }
}
