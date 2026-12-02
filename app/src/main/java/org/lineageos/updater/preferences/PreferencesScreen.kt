/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.preferences

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.settingslib.spa.framework.compose.LocalNavController
import kotlinx.coroutines.launch
import org.lineageos.updater.R
import org.lineageos.updater.UpdaterApplication
import org.lineageos.updater.data.CheckInterval
import org.lineageos.updater.data.UserPreferencesRepository
import org.lineageos.updater.deviceinfo.DeviceInfoUtils
import org.lineageos.updater.util.BatteryMonitor
import org.zeroone.support.expressive.ConnectedGroup
import org.zeroone.support.expressive.ConnectedNavRow
import org.zeroone.support.expressive.ConnectedSwitchRow
import org.zeroone.support.expressive.ExpressiveTone
import org.zeroone.support.expressive.Haptic
import org.zeroone.support.expressive.rememberHaptic
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesScreen() {
    val context = LocalContext.current
    val navController = LocalNavController.current
    val application = remember(context) { context.applicationContext as UpdaterApplication }
    val repository = application.userPreferencesRepository
    val batteryMonitor = application.batteryMonitor
    val isABDevice = remember { DeviceInfoUtils.isABDevice }
    val showRecoveryUpdate = remember { installRecoveryScriptExists() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val haptic = rememberHaptic()
    val isDark = isSystemInDarkTheme()
    val colorScheme = MaterialTheme.colorScheme
    val canvasColor = colorScheme.surfaceContainer
    val buttonContainer = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = canvasColor,
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.menu_preferences),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = {
                            haptic(Haptic.CLICK)
                            navController.navigateBack()
                        },
                        modifier = Modifier.padding(start = 8.dp, end = 4.dp),
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = buttonContainer,
                            contentColor = colorScheme.onSurface,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = canvasColor,
                    scrolledContainerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainer,
                    titleContentColor = colorScheme.onSurface,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        PreferencesContent(
            repository = repository,
            batteryMonitor = batteryMonitor,
            isABDevice = isABDevice,
            showRecoveryUpdate = showRecoveryUpdate,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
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

    val downloadGroupCount = 2 + (if (isABDevice) 1 else 0) + (if (showRecoveryUpdate) 1 else 0)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ConnectedGroup(label = stringResource(R.string.pref_category_background_sync)) {
            ConnectedSwitchRow(
                title = stringResource(R.string.menu_auto_updates_check),
                summary = stringResource(R.string.menu_auto_updates_check_summary),
                icon = Icons.Rounded.CloudSync,
                tone = ExpressiveTone.PRIMARY,
                checked = periodicCheckEnabled,
                onCheckedChange = { value ->
                    coroutineScope.launch { repository.setPeriodicCheckEnabled(value) }
                },
                index = 0,
                count = 2,
            )
            ConnectedNavRow(
                title = stringResource(R.string.menu_auto_updates_check_interval),
                summary = intervalLabel,
                icon = Icons.Rounded.Schedule,
                tone = ExpressiveTone.TEAL,
                badge = intervalLabel,
                enabled = periodicCheckEnabled,
                index = 1,
                count = 2,
                onClick = { showIntervalDialog = true },
            )
        }

        ConnectedGroup(label = stringResource(R.string.pref_category_download_install)) {
            var idx = 0
            if (isABDevice) {
                ConnectedSwitchRow(
                    title = stringResource(R.string.menu_stream_updates),
                    summary = stringResource(R.string.menu_stream_updates_summary),
                    icon = Icons.Rounded.Stream,
                    tone = ExpressiveTone.TERTIARY,
                    checked = streamUpdates,
                    onCheckedChange = { value ->
                        coroutineScope.launch { repository.setStreamUpdates(value) }
                    },
                    index = idx++,
                    count = downloadGroupCount,
                )
            } else {
                ConnectedSwitchRow(
                    title = stringResource(R.string.menu_auto_delete_updates),
                    summary = stringResource(R.string.menu_auto_delete_updates_summary),
                    icon = Icons.Rounded.AutoDelete,
                    tone = ExpressiveTone.TERTIARY,
                    checked = autoDelete,
                    onCheckedChange = { value ->
                        coroutineScope.launch { repository.setAutoDelete(value) }
                    },
                    index = idx++,
                    count = downloadGroupCount,
                )
            }

            ConnectedSwitchRow(
                title = stringResource(R.string.menu_metered_network_warning),
                summary = stringResource(R.string.menu_metered_network_warning_summary),
                icon = Icons.Rounded.DataUsage,
                tone = ExpressiveTone.AMBER,
                checked = meteredNetworkWarning,
                onCheckedChange = { value ->
                    coroutineScope.launch { repository.setMeteredNetworkWarning(value) }
                },
                index = idx++,
                count = downloadGroupCount,
            )

            if (isABDevice) {
                ConnectedSwitchRow(
                    title = stringResource(R.string.menu_ab_perf_mode),
                    summary = if (batteryState.isAcCharging) {
                        stringResource(R.string.menu_ab_perf_mode_summary_charging)
                    } else {
                        stringResource(R.string.menu_ab_perf_mode_summary)
                    },
                    icon = Icons.Rounded.Bolt,
                    tone = ExpressiveTone.CORAL,
                    checked = batteryState.isAcCharging || abPerfMode,
                    enabled = !batteryState.isAcCharging,
                    onCheckedChange = { value ->
                        coroutineScope.launch { repository.setAbPerfMode(value) }
                    },
                    index = idx++,
                    count = downloadGroupCount,
                )
            }

            if (showRecoveryUpdate) {
                ConnectedSwitchRow(
                    title = stringResource(R.string.menu_update_recovery),
                    summary = stringResource(R.string.menu_update_recovery_summary),
                    icon = Icons.Rounded.SettingsBackupRestore,
                    tone = ExpressiveTone.MINT,
                    checked = recoveryUpdateEnabled,
                    onCheckedChange = { value ->
                        recoveryUpdateEnabled = value
                        repository.setRecoveryUpdateEnabled(value)
                    },
                    index = idx,
                    count = downloadGroupCount,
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
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { (interval, label) ->
                        val selected = interval == checkInterval
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) {
                                colorScheme.secondaryContainer
                            } else {
                                colorScheme.surfaceContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    haptic(Haptic.CLICK)
                                    coroutineScope.launch { repository.setCheckInterval(interval) }
                                    showIntervalDialog = false
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = null,
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = if (selected) {
                                        colorScheme.onSecondaryContainer
                                    } else {
                                        colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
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

private fun installRecoveryScriptExists() = File("/vendor/bin/install-recovery.sh").exists()
