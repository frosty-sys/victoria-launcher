// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.runtime.Immutable
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Immutable
data class AppUsageEntry(
    val packageName: String,
    val label: String,
    val durationMs: Long,
)

@Immutable
data class ScreenTimeSnapshot(
    val hasPermission: Boolean,
    val totalMs: Long,
    val topApps: List<AppUsageEntry>,
    val perPackageMs: Map<String, Long>,
) {
    companion object {
        val Empty = ScreenTimeSnapshot(
            hasPermission = false,
            totalMs = 0L,
            topApps = emptyList(),
            perPackageMs = emptyMap(),
        )
    }
}

/**
 * Reads today's real device screen time via UsageStatsManager and launches Digital Wellbeing /
 * Usage Access settings when needed.
 */
object ScreenTimeRepository {

    fun hasUsagePermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openDigitalWellbeing(context: Context, packageName: String? = null) {
        val candidates = listOf(
            Intent("com.google.android.apps.wellbeing.action.SHOW_APP_USAGE").apply {
                if (packageName != null) putExtra(Intent.EXTRA_PACKAGE_NAME, packageName)
            },
            Intent("android.settings.DIGITAL_WELLBEING_SETTINGS"),
            context.packageManager.getLaunchIntentForPackage("com.google.android.apps.wellbeing"),
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
        )
        for (intent in candidates) {
            if (intent == null) continue
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) return
        }
    }

    fun queryToday(
        context: Context,
        labelsByPackage: Map<String, String> = emptyMap(),
    ): ScreenTimeSnapshot {
        if (!hasUsagePermission(context)) {
            return ScreenTimeSnapshot.Empty
        }
        val usageStats = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return ScreenTimeSnapshot(hasPermission = true, totalMs = 0L, topApps = emptyList(), perPackageMs = emptyMap())

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        val now = System.currentTimeMillis()
        val stats = runCatching {
            usageStats.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, now)
        }.getOrNull().orEmpty()

        val pm = context.packageManager
        val totals = LinkedHashMap<String, Long>()
        for (stat in stats) {
            val pkg = stat.packageName ?: continue
            if (pkg == context.packageName) continue
            val ms = stat.totalTimeInForeground
            if (ms < TimeUnit.MINUTES.toMillis(1)) continue
            totals[pkg] = (totals[pkg] ?: 0L) + ms
        }

        val sorted = totals.entries
            .sortedByDescending { it.value }
            .map { (pkg, ms) ->
                val label = labelsByPackage[pkg] ?: runCatching {
                    val info = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(info)?.toString()
                }.getOrNull() ?: pkg.substringAfterLast('.')
                AppUsageEntry(packageName = pkg, label = label, durationMs = ms)
            }

        return ScreenTimeSnapshot(
            hasPermission = true,
            totalMs = totals.values.sum(),
            topApps = sorted.take(5),
            perPackageMs = totals,
        )
    }

    fun formatDuration(ms: Long): String {
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(ms).coerceAtLeast(0L)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            else -> "${minutes}m"
        }
    }

    fun formatCompactDuration(ms: Long): String {
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(ms).coerceAtLeast(0L)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes >= 30 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            else -> "${minutes}m"
        }
    }
}
