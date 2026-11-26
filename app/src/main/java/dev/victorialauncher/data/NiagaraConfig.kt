// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.data

import androidx.compose.runtime.Immutable

/** Theme override for settings, bottom sheets, and launcher chrome. */
enum class DarkThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * Grouped Niagara-inspired feature & look preferences, kept separate from HomeSettings so
 * HomeSettings remains within Kotlin's constructor arity limits.
 */
@Immutable
data class NiagaraConfig(
    val darkThemeMode: DarkThemeMode = DarkThemeMode.SYSTEM,
    val showHomeClock: Boolean = true,
    val showScreenTimeWidget: Boolean = true,
    val autoCategorizeApps: Boolean = false,
    val categoryOverrides: Map<String, AppCategory> = emptyMap(),
    val suggestOftenUsed: Boolean = false,
    val musicApps: Set<String> = emptySet(),
    val usageBreakerEnabled: Boolean = false,
    val usageBreakerMinutes: Int = 60,
    val victoriaButtonEnabled: Boolean = true,
    val offsetWallpaper: Boolean = false,
    val selectedWallpaperId: String? = null,
)
