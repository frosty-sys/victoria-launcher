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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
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
import dev.victorialauncher.service.HapticUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Niagara-inspired top header showing live Clock, Date, and Battery status directly on the home
 * screen alongside a Digital Wellbeing-style Screen Time card.
 *
 * Both the Time block and the Screen Time block support:
 *  - **Press and hold** to reveal quick Remove / Reset controls (and enter interactive edit state),
 *  - **Press and hold + drag down** (from the body or bottom handle) to move it down / adjust vertical position,
 *  - **Pull down from top** (top edge or top resize handle) to resize it live.
 */
@Composable
fun VictoriaHeaderWidget(
    showClock: Boolean,
    showScreenTime: Boolean,
    clockTopOffsetDp: Int = 0,
    clockScale: Float = 1.0f,
    screenTimeTopOffsetDp: Int = 0,
    screenTimeScale: Float = 1.0f,
    onRemoveClock: () -> Unit = {},
    onUpdateClockLayout: (topOffsetDp: Int, scale: Float) -> Unit = { _, _ -> },
    onRemoveScreenTime: () -> Unit = {},
    onUpdateScreenTimeLayout: (topOffsetDp: Int, scale: Float) -> Unit = { _, _ -> },
    screenTime: ScreenTimeSnapshot,
    onRefreshScreenTime: () -> Unit,
    contentColor: Color,
    alignment: HomeAlignment,
    sidePaddingDp: Int,
    hapticsEnabled: Boolean = true,
    homeIntentTick: Int = 0,
    modifier: Modifier = Modifier,
) {
    if (!showClock && !showScreenTime) return

    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPct by remember { mutableIntStateOf(-1) }
    var isCharging by remember { mutableStateOf(false) }

    var editingClock by remember { mutableStateOf(false) }
    var editingScreenTime by remember { mutableStateOf(false) }

    LaunchedEffect(homeIntentTick) {
        if (homeIntentTick > 0) {
            editingClock = false
            editingScreenTime = false
        }
    }

    var liveClockOffsetDp by remember(clockTopOffsetDp) { mutableFloatStateOf(clockTopOffsetDp.toFloat()) }
    var liveClockScale by remember(clockScale) { mutableFloatStateOf(clockScale) }

    var liveScreenTimeOffsetDp by remember(screenTimeTopOffsetDp) { mutableFloatStateOf(screenTimeTopOffsetDp.toFloat()) }
    var liveScreenTimeScale by remember(screenTimeScale) { mutableFloatStateOf(screenTimeScale) }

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
        AnimatedVisibility(
            visible = showClock,
            enter = fadeIn(tween(220)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + shrinkVertically(),
        ) {
            Column(
                horizontalAlignment = colAlignment,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (liveClockOffsetDp > 0.5f) {
                    Spacer(Modifier.height(liveClockOffsetDp.dp))
                }

                InteractiveWidgetContainer(
                    testTagPrefix = "clock",
                    editing = editingClock,
                    onEditingChange = {
                        editingClock = it
                        if (it) HapticUtil.tick(view, hapticsEnabled)
                    },
                    onRemove = {
                        editingClock = false
                        HapticUtil.tick(view, hapticsEnabled)
                        onRemoveClock()
                    },
                    onResetLayout = {
                        liveClockOffsetDp = 0f
                        liveClockScale = 1.0f
                        HapticUtil.tick(view, hapticsEnabled)
                        onUpdateClockLayout(0, 1.0f)
                    },
                    hasCustomLayout = liveClockOffsetDp > 1f || abs(liveClockScale - 1.0f) > 0.03f,
                    onPullFromTopResize = { deltaPx ->
                        val deltaDp = with(density) { deltaPx.toDp().value }
                        liveClockScale = (liveClockScale + deltaDp / 140f).coerceIn(0.65f, 1.85f)
                    },
                    onMoveVertical = { deltaPx ->
                        val deltaDp = with(density) { deltaPx.toDp().value }
                        liveClockOffsetDp = (liveClockOffsetDp + deltaDp).coerceIn(0f, 220f)
                    },
                    onGestureCommit = {
                        onUpdateClockLayout(liveClockOffsetDp.roundToInt(), liveClockScale)
                    },
                    onPrimaryTap = {
                        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { context.startActivity(intent) }
                    },
                    alignment = colAlignment,
                ) {
                    Column(
                        horizontalAlignment = colAlignment,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = timeText,
                            color = contentColor,
                            fontSize = (56f * liveClockScale).sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-1.5).sp,
                            modifier = Modifier.testTag("home_clock_time"),
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .testTag("home_clock_date_battery")
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (editingClock) {
                                        editingClock = false
                                    } else {
                                        val builder = CalendarContract.CONTENT_URI.buildUpon()
                                            .appendPath("time")
                                            .appendPath(nowMillis.toString())
                                        val intent = Intent(Intent.ACTION_VIEW, builder.build())
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        runCatching { context.startActivity(intent) }
                                    }
                                }
                                .padding(vertical = 2.dp),
                        ) {
                            Text(
                                text = dateText,
                                color = contentColor.copy(alpha = 0.9f),
                                fontSize = (18f * liveClockScale.coerceIn(0.8f, 1.45f)).sp,
                                fontWeight = FontWeight.Normal,
                            )
                            if (batteryPct >= 0) {
                                Spacer(Modifier.width(10.dp))
                                if (isCharging) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = contentColor.copy(alpha = 0.85f),
                                        modifier = Modifier.size((18f * liveClockScale.coerceIn(0.8f, 1.45f)).dp),
                                    )
                                }
                                Text(
                                    text = "$batteryPct%",
                                    color = contentColor.copy(alpha = 0.88f),
                                    fontSize = (17f * liveClockScale.coerceIn(0.8f, 1.45f)).sp,
                                    fontWeight = FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showScreenTime,
            enter = fadeIn(tween(240)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = colAlignment,
            ) {
                val baseGap = if (showClock) 16f else 4f
                Spacer(Modifier.height((baseGap + liveScreenTimeOffsetDp).dp))

                InteractiveWidgetContainer(
                    testTagPrefix = "screen_time",
                    editing = editingScreenTime,
                    onEditingChange = {
                        editingScreenTime = it
                        if (it) HapticUtil.tick(view, hapticsEnabled)
                    },
                    onRemove = {
                        editingScreenTime = false
                        HapticUtil.tick(view, hapticsEnabled)
                        onRemoveScreenTime()
                    },
                    onResetLayout = {
                        liveScreenTimeOffsetDp = 0f
                        liveScreenTimeScale = 1.0f
                        HapticUtil.tick(view, hapticsEnabled)
                        onUpdateScreenTimeLayout(0, 1.0f)
                    },
                    hasCustomLayout = liveScreenTimeOffsetDp > 1f || abs(liveScreenTimeScale - 1.0f) > 0.03f,
                    onPullFromTopResize = { deltaPx ->
                        val deltaDp = with(density) { deltaPx.toDp().value }
                        liveScreenTimeScale = (liveScreenTimeScale + deltaDp / 150f).coerceIn(0.75f, 1.65f)
                    },
                    onMoveVertical = { deltaPx ->
                        val deltaDp = with(density) { deltaPx.toDp().value }
                        liveScreenTimeOffsetDp = (liveScreenTimeOffsetDp + deltaDp).coerceIn(0f, 220f)
                    },
                    onGestureCommit = {
                        onUpdateScreenTimeLayout(liveScreenTimeOffsetDp.roundToInt(), liveScreenTimeScale)
                    },
                    onPrimaryTap = {
                        if (screenTime.hasPermission) {
                            ScreenTimeRepository.openDigitalWellbeing(context)
                        } else {
                            ScreenTimeRepository.openUsageAccessSettings(context)
                        }
                    },
                    alignment = colAlignment,
                    fullWidth = true,
                ) {
                    ScreenTimeCard(
                        snapshot = screenTime,
                        scaleFactor = liveScreenTimeScale,
                        onRefresh = onRefreshScreenTime,
                    )
                }
            }
        }
    }
}

/**
 * Wraps a header widget (Time or Screen Time) with:
 * 1. **Pull down from top edge** to resize live.
 * 2. **Press and hold** to reveal Remove / Reset pill controls and top-resize / bottom-move handles;
 *    continuing to drag down after holding moves the widget down smoothly.
 */
@Composable
private fun InteractiveWidgetContainer(
    testTagPrefix: String,
    editing: Boolean,
    onEditingChange: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onResetLayout: () -> Unit,
    hasCustomLayout: Boolean,
    onPullFromTopResize: (Float) -> Unit,
    onMoveVertical: (Float) -> Unit,
    onGestureCommit: () -> Unit,
    onPrimaryTap: () -> Unit,
    alignment: Alignment.Horizontal,
    fullWidth: Boolean = false,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    var boxHeightPx by remember { mutableIntStateOf(0) }

    val currentEditing by rememberUpdatedState(editing)
    val currentOnEditingChange by rememberUpdatedState(onEditingChange)
    val currentOnPullResize by rememberUpdatedState(onPullFromTopResize)
    val currentOnMoveVertical by rememberUpdatedState(onMoveVertical)
    val currentOnCommit by rememberUpdatedState(onGestureCommit)
    val currentOnPrimaryTap by rememberUpdatedState(onPrimaryTap)

    Column(
        horizontalAlignment = alignment,
        modifier = if (fullWidth) Modifier.fillMaxWidth() else Modifier,
    ) {
        // Top resize pill handle (always active as an invisible top-pull strip; visible when editing)
        AnimatedVisibility(
            visible = editing,
            enter = fadeIn(tween(160)) + expandVertically(),
            exit = fadeOut(tween(140)) + shrinkVertically(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                // Top resize drag pill
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1E242D).copy(alpha = 0.94f),
                    modifier = Modifier
                        .testTag("${testTagPrefix}_top_resize_handle")
                        .pointerInput(testTagPrefix) {
                            detectVerticalDragGestures(
                                onDragEnd = { currentOnCommit() },
                                onDragCancel = { currentOnCommit() },
                            ) { change, dragAmount ->
                                change.consume()
                                currentOnPullResize(dragAmount)
                            }
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = null,
                            tint = Color(0xFF8AB4F8),
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                // Remove button on press-and-hold
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF2B1619).copy(alpha = 0.94f),
                    modifier = Modifier
                        .testTag("${testTagPrefix}_remove_button")
                        .clip(CircleShape)
                        .clickable { onRemove() },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.widget_action_remove),
                            tint = Color(0xFFFF8A80),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.widget_action_remove),
                            color = Color(0xFFFFB4AB),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (hasCustomLayout) {
                    FilledTonalIconButton(
                        onClick = onResetLayout,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color(0xFF1E242D).copy(alpha = 0.94f),
                            contentColor = Color(0xFFD5DCE6),
                        ),
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("${testTagPrefix}_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = stringResource(R.string.widget_action_reset_layout),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = { onEditingChange(false) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color(0xFF1E242D).copy(alpha = 0.94f),
                        contentColor = Color(0xFFD5DCE6),
                    ),
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("${testTagPrefix}_done_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_done),
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }

        Box(
            modifier = (if (fullWidth) Modifier.fillMaxWidth() else Modifier)
                .onSizeChanged { boxHeightPx = it.height }
                .then(
                    if (editing) {
                        Modifier
                            .border(
                                width = 1.dp,
                                color = Color(0xFF8AB4F8).copy(alpha = 0.55f),
                                shape = RoundedCornerShape(24.dp),
                            )
                    } else {
                        Modifier
                    }
                )
                .pointerInput(testTagPrefix) {
                    val topZoneMaxPx = with(density) { 28.dp.toPx() }
                    val touchSlopPx = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startY = down.position.y
                        val inTopEdge = startY <= topZoneMaxPx.coerceAtMost(
                            if (boxHeightPx > 0) boxHeightPx * 0.35f else topZoneMaxPx
                        )

                        // Wait for long press or pointer movement/up
                        val longPress = awaitLongPressOrCancellation(down.id)
                        if (longPress != null) {
                            // Press and hold triggered!
                            currentOnEditingChange(true)
                            var prevY = longPress.position.y
                            var movedAfterHold = false
                            drag(longPress.id) { change ->
                                val dy = change.position.y - prevY
                                prevY = change.position.y
                                if (abs(dy) > 0.2f) {
                                    movedAfterHold = true
                                    change.consume()
                                    if (inTopEdge) {
                                        currentOnPullResize(dy)
                                    } else {
                                        currentOnMoveVertical(dy)
                                    }
                                }
                            }
                            if (movedAfterHold) {
                                currentOnCommit()
                            }
                        } else {
                            // Pointer moved or lifted before long-press timeout.
                            val currentEvent = currentEvent
                            val change = currentEvent.changes.firstOrNull { it.id == down.id }
                            if (change != null && change.pressed) {
                                // Finger is dragging immediately without waiting for long-press:
                                // if pulling down from the top edge (or while already in edit mode),
                                // resize or move directly.
                                val initialDy = change.position.y - startY
                                if ((inTopEdge && initialDy > touchSlopPx) || currentEditing) {
                                    var prevY = change.position.y
                                    if (inTopEdge) {
                                        currentOnPullResize(initialDy)
                                    } else {
                                        currentOnMoveVertical(initialDy)
                                    }
                                    change.consume()
                                    drag(down.id) { dragChange ->
                                        val dy = dragChange.position.y - prevY
                                        prevY = dragChange.position.y
                                        dragChange.consume()
                                        if (inTopEdge) {
                                            currentOnPullResize(dy)
                                        } else {
                                            currentOnMoveVertical(dy)
                                        }
                                    }
                                    currentOnCommit()
                                }
                            } else if (change != null && !change.pressed && !change.isConsumed) {
                                // Clean short tap
                                val totalMove = abs(change.position.y - startY)
                                if (totalMove <= touchSlopPx) {
                                    if (currentEditing) {
                                        currentOnEditingChange(false)
                                    } else {
                                        currentOnPrimaryTap()
                                    }
                                }
                            }
                        }
                    }
                },
        ) {
            content()
        }

        // Bottom move-down handle while editing
        AnimatedVisibility(
            visible = editing,
            enter = fadeIn(tween(160)) + expandVertically(),
            exit = fadeOut(tween(140)) + shrinkVertically(),
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF1E242D).copy(alpha = 0.92f),
                modifier = Modifier
                    .padding(top = 6.dp)
                    .testTag("${testTagPrefix}_bottom_move_handle")
                    .pointerInput(testTagPrefix) {
                        detectVerticalDragGestures(
                            onDragEnd = { currentOnCommit() },
                            onDragCancel = { currentOnCommit() },
                        ) { change, dragAmount ->
                            change.consume()
                            currentOnMoveVertical(dragAmount)
                        }
                    },
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragHandle,
                    contentDescription = null,
                    tint = Color(0xFFC8D0DC),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .size(18.dp),
                )
            }
        }
    }
}

/**
 * Digital Wellbeing-inspired dark rounded card displaying today's total screen time and top-used
 * app pills with a smooth spinning refresh control and live resize scale support.
 */
@Composable
fun ScreenTimeCard(
    snapshot: ScreenTimeSnapshot,
    scaleFactor: Float = 1.0f,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val spinAngle = remember { Animatable(0f) }

    val chipPalette = listOf(
        Color(0xFF9AC5F4) to Color(0xFF0A2239),
        Color(0xFFBEE3DB) to Color(0xFF0B2A24),
        Color(0xFFC8E7C1) to Color(0xFF102A12),
        Color(0xFFE5D4ED) to Color(0xFF281633),
    )

    val clampedScale = scaleFactor.coerceIn(0.75f, 1.65f)
    val verticalPad = (14f * clampedScale).dp
    val horizontalPad = (18f * clampedScale.coerceIn(0.85f, 1.25f)).dp

    Surface(
        shape = RoundedCornerShape((24f * clampedScale.coerceIn(0.85f, 1.25f)).dp),
        color = Color(0xFF13161B).copy(alpha = 0.86f),
        tonalElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_screen_time_card")
            .clip(RoundedCornerShape((24f * clampedScale.coerceIn(0.85f, 1.25f)).dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPad, vertical = verticalPad),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.screen_time_title),
                    color = Color(0xFFE2E6EC),
                    fontSize = (14f * clampedScale.coerceIn(0.85f, 1.35f)).sp,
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
                        .size((36f * clampedScale.coerceIn(0.85f, 1.25f)).dp)
                        .testTag("screen_time_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.screen_time_title),
                        tint = Color(0xFFC8D0DC),
                        modifier = Modifier
                            .size((18f * clampedScale.coerceIn(0.85f, 1.3f)).dp)
                            .graphicsLayer { rotationZ = spinAngle.value },
                    )
                }
            }

            if (!snapshot.hasPermission) {
                Spacer(Modifier.height((4f * clampedScale).dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassEmpty,
                        contentDescription = null,
                        tint = Color(0xFF8AB4F8),
                        modifier = Modifier.size((18f * clampedScale).dp),
                    )
                    Text(
                        text = stringResource(R.string.screen_time_enable),
                        color = Color(0xFF8AB4F8),
                        fontSize = (15f * clampedScale).sp,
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
                    fontSize = (26f * clampedScale).sp,
                    fontWeight = FontWeight.Medium,
                )
                if (snapshot.topApps.isNotEmpty() && clampedScale >= 0.82f) {
                    Spacer(Modifier.height((10f * clampedScale).dp))
                    val chipCount = if (clampedScale >= 1.25f) 4 else 3
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        snapshot.topApps.take(chipCount).forEachIndexed { idx, entry ->
                            val (bg, fg) = chipPalette[idx % chipPalette.size]
                            Surface(
                                shape = CircleShape,
                                color = bg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = (12f * clampedScale.coerceIn(0.85f, 1.25f)).dp,
                                        vertical = (6f * clampedScale.coerceIn(0.85f, 1.3f)).dp,
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = ScreenTimeRepository.formatCompactDuration(entry.durationMs),
                                        color = fg,
                                        fontSize = (12f * clampedScale.coerceIn(0.85f, 1.3f)).sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = entry.label,
                                        color = fg.copy(alpha = 0.85f),
                                        fontSize = (12f * clampedScale.coerceIn(0.85f, 1.3f)).sp,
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
