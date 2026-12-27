/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.settingslib.spa.framework.compose.LocalNavController
import java.io.File
import kotlinx.coroutines.launch
import org.lineageos.updater.R
import org.lineageos.updater.UpdaterApplication
import org.lineageos.updater.data.CheckInterval
import org.lineageos.updater.data.UserPreferencesRepository
import org.lineageos.updater.deviceinfo.DeviceInfoUtils
import org.lineageos.updater.util.BatteryMonitor
import org.zeroone.support.expressive.Section
import org.zeroone.support.expressive.ZeroOneChoice
import org.zeroone.support.expressive.ZeroOneChoiceList
import org.zeroone.support.expressive.ZeroOneFrame
import org.zeroone.support.expressive.ZeroOnePage
import org.zeroone.support.expressive.ZeroOneRow
import org.zeroone.support.expressive.ZeroOneSwitchRow
import org.zeroone.support.expressive.rememberHaptic
import org.zeroone.support.expressive.rememberUndoable

@Composable
fun PreferencesScreen() {
    val context = LocalContext.current
    val navController = LocalNavController.current
    val application = remember(context) { context.applicationContext as UpdaterApplication }
    val repository = application.userPreferencesRepository
    val batteryMonitor = application.batteryMonitor
    val isABDevice = remember { DeviceInfoUtils.isABDevice }
    val showRecoveryUpdate = remember { installRecoveryScriptExists() }
    ZeroOneFrame(key = null) {
        ZeroOnePage(
            title = stringResource(R.string.menu_preferences),
            onBack = { navController.navigateBack() },
            subtitle = stringResource(R.string.preferences_summary),
        ) {
            item(key = "preferences") {
                PreferencesContent(
                    repository = repository,
                    batteryMonitor = batteryMonitor,
                    isABDevice = isABDevice,
                    showRecoveryUpdate = showRecoveryUpdate,
                )
            }
        }
    }
}

@Composable
private fun PreferencesContent(
    repository: UserPreferencesRepository,
    batteryMonitor: BatteryMonitor,
    isABDevice: Boolean,
    showRecoveryUpdate: Boolean,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val haptic = rememberHaptic()
    val abPerfMode by repository.abPerfModeFlow.collectAsStateWithLifecycle(false)
    val batteryState by batteryMonitor.batteryState.collectAsStateWithLifecycle(
        batteryMonitor.currentBatteryState,
    )
    val autoDelete by repository.autoDeleteFlow.collectAsStateWithLifecycle(true)
    val streamUpdates by repository.streamUpdatesFlow.collectAsStateWithLifecycle(true)
    val checkInterval by repository.checkIntervalFlow.collectAsStateWithLifecycle(CheckInterval.default)
    val meteredNetworkWarning by repository.meteredNetworkWarningFlow.collectAsStateWithLifecycle(true)
    val periodicCheckEnabled by repository.periodicCheckEnabledFlow.collectAsStateWithLifecycle(true)
    var recoveryUpdateEnabled by remember { mutableStateOf(repository.getRecoveryUpdateEnabled()) }
    var showIntervalDialog by remember { mutableStateOf(false) }

    val intervalLabel = when (checkInterval) {
        CheckInterval.DAILY -> stringResource(R.string.time_unit_day)
        CheckInterval.WEEKLY -> stringResource(R.string.time_unit_week)
        CheckInterval.MONTHLY -> stringResource(R.string.time_unit_month)
    }


    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Section(title = stringResource(R.string.pref_category_background_sync)) {
            SwitchRow(
                title = stringResource(R.string.menu_auto_updates_check),
                summary = stringResource(R.string.menu_auto_updates_check_summary),
                icon = Icons.Rounded.CloudSync,
                checked = periodicCheckEnabled,
                onCheckedChange = { value ->
                    coroutineScope.launch { repository.setPeriodicCheckEnabled(value) }
                },
            )
            ZeroOneRow(
                title = stringResource(R.string.menu_auto_updates_check_interval),
                icon = Icons.Rounded.Schedule,
                value = intervalLabel,
                enabled = periodicCheckEnabled,
                onClick = { showIntervalDialog = true },
            )
        }

        Section(title = stringResource(R.string.pref_category_download_install)) {
            if (isABDevice) {
                SwitchRow(
                    title = stringResource(R.string.menu_stream_updates),
                    summary = stringResource(R.string.menu_stream_updates_summary),
                    icon = Icons.Rounded.Stream,
                    checked = streamUpdates,
                    onCheckedChange = { value ->
                        coroutineScope.launch { repository.setStreamUpdates(value) }
                    },
                )
            } else {
                SwitchRow(
                    title = stringResource(R.string.menu_auto_delete_updates),
                    summary = stringResource(R.string.menu_auto_delete_updates_summary),
                    icon = Icons.Rounded.AutoDelete,
                    checked = autoDelete,
                    onCheckedChange = { value ->
                        coroutineScope.launch { repository.setAutoDelete(value) }
                    },
                )
            }

            SwitchRow(
                title = stringResource(R.string.menu_metered_network_warning),
                summary = stringResource(R.string.menu_metered_network_warning_summary),
                icon = Icons.Rounded.DataUsage,
                checked = meteredNetworkWarning,
                onCheckedChange = { value ->
                    coroutineScope.launch { repository.setMeteredNetworkWarning(value) }
                },
            )

            if (isABDevice) {
                SwitchRow(
                    title = stringResource(R.string.menu_ab_perf_mode),
                    summary = if (batteryState.isAcCharging) {
                        stringResource(R.string.menu_ab_perf_mode_summary_charging)
                    } else {
                        stringResource(R.string.menu_ab_perf_mode_summary)
                    },
                    icon = Icons.Rounded.Bolt,
                    checked = batteryState.isAcCharging || abPerfMode,
                    enabled = !batteryState.isAcCharging,
                    onCheckedChange = { value ->
                        coroutineScope.launch { repository.setAbPerfMode(value) }
                    },
                )
            }

            if (showRecoveryUpdate) {
                SwitchRow(
                    title = stringResource(R.string.menu_update_recovery),
                    summary = stringResource(R.string.menu_update_recovery_summary),
                    icon = Icons.Rounded.SettingsBackupRestore,
                    checked = recoveryUpdateEnabled,
                    onCheckedChange = { value ->
                        recoveryUpdateEnabled = value
                        repository.setRecoveryUpdateEnabled(value)
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showIntervalDialog) {
        val options = listOf(
            CheckInterval.DAILY to stringResource(R.string.time_unit_day),
            CheckInterval.WEEKLY to stringResource(R.string.time_unit_week),
            CheckInterval.MONTHLY to stringResource(R.string.time_unit_month),
        )
        val colorScheme = MaterialTheme.colorScheme
        AlertDialog(
            onDismissRequest = { showIntervalDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = stringResource(R.string.menu_auto_updates_check_interval),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                ZeroOneChoiceList(
                    choices = options.map { (interval, label) -> ZeroOneChoice(interval, label) },
                    selected = checkInterval,
                ) { interval ->
                    coroutineScope.launch { repository.setCheckInterval(interval) }
                    showIntervalDialog = false
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalDialog = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }
}

/** A switch whose change can be taken back from the toast. */
@Composable
private fun SwitchRow(
    title: String,
    summary: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) = ZeroOneSwitchRow(
    title = title,
    summary = summary,
    icon = icon,
    checked = checked,
    enabled = enabled,
    onCheckedChange = rememberUndoable(checked, { title }, onCheckedChange),
)

private fun installRecoveryScriptExists() = File("/vendor/bin/install-recovery.sh").exists()
