/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater

import android.content.Intent
import android.content.res.Configuration
import android.icu.text.DateFormat
import android.icu.util.TimeZone
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.framework.compose.LocalNavController
import com.android.settingslib.spa.framework.compose.NavControllerWrapper
import java.util.Date
import org.lineageos.updater.controller.UpdaterController
import org.lineageos.updater.data.DeviceMetadata
import org.lineageos.updater.data.Update
import org.lineageos.updater.data.UpdateStatus
import org.lineageos.updater.deviceinfo.DeviceInfoUtils
import org.lineageos.updater.deviceinfo.actions.DeviceInfoTvAction
import org.lineageos.updater.preferences.PreferencesActivity
import org.lineageos.updater.updates.UpdateList
import org.lineageos.updater.updates.action.AlertDialogState
import org.lineageos.updater.updates.action.UpdateActionDialog
import org.lineageos.updater.updates.action.UpdateActionHandler
import org.lineageos.updater.updates.state.ProgressState
import org.lineageos.updater.updates.state.UpdateItemState
import org.lineageos.updater.updates.state.UpdateItemStateMapper
import org.lineageos.updater.updatescheck.UpdatesCheckState
import org.lineageos.updater.updatescheck.formatLastCheckedText
import org.lineageos.updater.updatescheck.rememberUpdatesCheckUiState
import org.lineageos.updater.util.StringUtil
import org.zeroone.support.expressive.FieldStatement
import org.zeroone.support.expressive.FieldTone
import org.zeroone.support.expressive.Haptic
import org.zeroone.support.expressive.LocalField
import org.zeroone.support.expressive.Section
import org.zeroone.support.expressive.ZeroMark
import org.zeroone.support.expressive.ZeroOneBarButton
import org.zeroone.support.expressive.ZeroOneExpressiveTheme
import org.zeroone.support.expressive.ZeroOnePage
import org.zeroone.support.expressive.ZeroOneRow
import org.zeroone.support.expressive.rememberHaptic

abstract class UpdatesScaffoldActivity : ComponentActivity() {
    private val viewModel by viewModels<UpdatesViewModel>()
    private var activeUpdaterController: UpdaterController? by mutableStateOf(null)
    private var controllerStateVersion: Int by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }

    protected fun setupCompose() {
        setContent {
            val navController = remember {
                object : NavControllerWrapper {
                    override fun navigate(route: String, popUpCurrent: Boolean) {}
                    override fun navigateBack() = finish()
                }
            }

            CompositionLocalProvider(LocalNavController provides navController) {
                ZeroOneExpressiveTheme {
                    val uiState by viewModel.uiState.collectAsState()
                    UpdatesScaffoldContent(
                        uiState = uiState,
                        updaterController = activeUpdaterController,
                        controllerStateVersion = controllerStateVersion,
                        onBackClick = { finish() },
                        onRefreshClick = { onRefreshClick() },
                        onLocalUpdateClick = { onLocalUpdateClick() },
                        onPreferencesClick = {
                            startActivity(
                                Intent(
                                    this@UpdatesScaffoldActivity,
                                    PreferencesActivity::class.java,
                                ),
                            )
                        },
                        onControllerStateChanged = { notifyControllerStateChanged() },
                    )
                }
            }
        }
    }

    protected fun setUpdaterController(controller: UpdaterController?) {
        activeUpdaterController = controller
        notifyControllerStateChanged()
    }

    protected fun notifyControllerStateChanged() {
        controllerStateVersion++
    }

    open fun onRefreshClick() {}
    open fun onLocalUpdateClick() {}
    open fun exportUpdate(update: Update) {}
}

/** What the page says about the phone first. */
private enum class Status(@StringRes val label: Int, val tone: FieldTone) {
    REBOOT(R.string.updater_status_reboot, FieldTone.PRIMARY),
    INSTALL_ERROR(R.string.installing_update_error, FieldTone.HOT),
    INSTALLING(R.string.updater_status_installing, FieldTone.PRIMARY),
    CHECKING(R.string.updater_status_checking, FieldTone.PRIMARY),
    OFFLINE(R.string.updater_status_offline, FieldTone.WARM),
    CHECK_ERROR(R.string.updater_status_error, FieldTone.HOT),
    AVAILABLE(R.string.updater_status_available, FieldTone.PRIMARY),
    UP_TO_DATE(R.string.updater_status_up_to_date, FieldTone.PRIMARY),
    ;

    companion object {
        fun of(updates: List<Update>, check: UpdatesCheckState): Status = when {
            updates.any { it.status == UpdateStatus.UPDATED_NEED_REBOOT } -> REBOOT
            updates.any { it.status == UpdateStatus.INSTALLATION_FAILED } -> INSTALL_ERROR
            updates.any {
                it.status == UpdateStatus.INSTALLING || it.status == UpdateStatus.INSTALLATION_SUSPENDED
            } -> INSTALLING
            check is UpdatesCheckState.Checking -> CHECKING
            check is UpdatesCheckState.NoInternet -> OFFLINE
            check is UpdatesCheckState.Error -> CHECK_ERROR
            updates.isNotEmpty() -> AVAILABLE
            else -> UP_TO_DATE
        }
    }
}

@Composable
private fun UpdatesScaffoldContent(
    uiState: UpdatesViewModel.UiState,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    onControllerStateChanged: () -> Unit,
) {
    val check = rememberUpdatesCheckUiState(uiState.updatesCheckModel.state).displayedState
    val status = Status.of(uiState.updates, check)
    val canCheck = uiState.updatesCheckModel.canCheckForUpdates && check !is UpdatesCheckState.Checking
    val items = rememberUpdateItems(uiState.updates, updaterController, controllerStateVersion)
    val dialog = remember { mutableStateOf<AlertDialogState?>(null) }
    dialog.value?.let { UpdateActionDialog(dialog = it, onDismiss = { dialog.value = null }) }

    val activity = LocalContext.current as UpdatesScaffoldActivity
    val actionHandler = remember(updaterController) {
        updaterController?.let { controller ->
            UpdateActionHandler(
                activity = activity,
                updaterController = controller,
                exportUpdate = { update -> activity.exportUpdate(update) },
                showDialog = { dialog.value = it },
            )
        }
    }

    ZeroOnePage(
        title = stringResource(R.string.display_name),
        onBack = onBackClick,
        tone = status.tone,
        hero = {
            UpdateStatement(status, items, uiState.updatesCheckModel.lastCheckedTimestamp)
            if (items.isEmpty()) {
                CheckButton(checking = check is UpdatesCheckState.Checking, enabled = canCheck, onClick = onRefreshClick)
            }
        },
        actions = {
            // With an update on the page its own button is the main one
            if (items.isNotEmpty()) {
                ZeroOneBarButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.check_for_updates),
                    enabled = canCheck,
                    onClick = onRefreshClick,
                )
            }
            ZeroOneBarButton(
                icon = Icons.Rounded.Tune,
                contentDescription = stringResource(R.string.menu_preferences),
                onClick = onPreferencesClick,
            )
        },
    ) {
        if (items.isNotEmpty()) {
            item(key = "updates") {
                UpdateList(
                    items = items,
                    onAction = { action, downloadId ->
                        val controller = updaterController ?: return@UpdateList
                        val update = controller.getUpdate(downloadId) ?: return@UpdateList
                        actionHandler?.perform(action, update)
                        onControllerStateChanged()
                    },
                )
            }
        }
        item(key = "this_build") { ThisBuild(uiState.deviceMetadata) }
        item(key = "links") { DeviceLinksRow(metadata = uiState.deviceMetadata) }
        item(key = "tools") {
            Section(title = stringResource(R.string.updater_section_tools)) {
                ZeroOneRow(
                    title = stringResource(R.string.local_update_import),
                    summary = stringResource(R.string.local_update_import_summary),
                    icon = Icons.Rounded.FolderZip,
                    onClick = onLocalUpdateClick,
                )
                ZeroOneRow(
                    title = stringResource(R.string.menu_preferences),
                    summary = stringResource(R.string.preferences_summary),
                    icon = Icons.Rounded.Tune,
                    onClick = onPreferencesClick,
                )
            }
        }
        item(key = "tv") {
            val type = LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK
            if (type == Configuration.UI_MODE_TYPE_TELEVISION) DeviceInfoTvAction()
        }
    }
}

@Composable
private fun rememberUpdateItems(
    updates: List<Update>,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
): List<UpdateItemState> {
    val context = LocalContext.current
    val application = remember { context.applicationContext as UpdaterApplication }
    val networkState by application.networkMonitor.networkState.collectAsState(
        initial = application.networkMonitor.currentNetworkState,
    )
    val streamUpdates by application.userPreferencesRepository.streamUpdatesFlow.collectAsState(initial = true)
    return remember(updates, updaterController, networkState, streamUpdates, controllerStateVersion) {
        val controller = updaterController ?: return@remember emptyList()
        val mapper = UpdateItemStateMapper(context, controller, streamUpdates)
        updates.mapNotNull { update ->
            controller.getUpdate(update.downloadId)?.let { mapper.map(it, networkState) }
        }
    }
}

/** How things stand, with the zero filling up while an update comes in. */
@Composable
private fun UpdateStatement(status: Status, items: List<UpdateItemState>, lastChecked: Long) {
    val context = LocalContext.current
    val active = items.firstOrNull { it.progress != null }
    val progress = active?.progress as? ProgressState.Determinate
    val percent = progress?.percent ?: 0f
    val text = when {
        progress != null -> listOf(progress.downloadedSize, progress.eta).filter { it.isNotEmpty() }.joinToString(" · ")
        status == Status.OFFLINE -> stringResource(R.string.check_your_internet_connection)
        status == Status.CHECK_ERROR -> stringResource(R.string.updates_check_failed)
        items.isNotEmpty() -> items.first().let { "${it.buildVersion} · ${it.buildDate} · ${it.fileSize}" }
        else -> formatLastCheckedText(context, lastChecked)
    }
    FieldStatement(
        title = when {
            progress != null -> "${percent.toInt()}% · " + active?.status.orEmpty().ifEmpty { stringResource(status.label) }
            active != null -> active.status.ifEmpty { stringResource(status.label) }
            else -> stringResource(status.label)
        },
        text = text,
    ) {
        LocalField.current?.let {
            ZeroMark(
                progress = when {
                    progress != null -> percent / 100f
                    status == Status.UP_TO_DATE || status == Status.REBOOT -> 1f
                    else -> 0f
                },
                colors = it,
                modifier = Modifier.width(96.dp),
            )
        }
    }
}

@Composable
private fun CheckButton(checking: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val field = LocalField.current
    val haptic = rememberHaptic()
    Button(
        onClick = {
            haptic(Haptic.CLICK)
            onClick()
        },
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = field?.content ?: MaterialTheme.colorScheme.primary,
            contentColor = field?.container ?: MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.padding(top = 16.dp),
    ) {
        if (checking) {
            CircularProgressIndicator(Modifier.padding(end = 10.dp).size(18.dp), strokeWidth = 2.dp)
        }
        Text(stringResource(if (checking) R.string.checking_for_updates else R.string.check_for_updates))
    }
}

/** What is installed now. */
@Composable
private fun ThisBuild(metadata: DeviceMetadata) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = remember(context, configuration.locales) { StringUtil.getCurrentLocale(context) }
    val built = remember(locale) {
        DateFormat.getInstanceForSkeleton("yMMMd", locale)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(DeviceInfoUtils.buildDateTimestamp * 1000L))
    }
    val patch = remember(locale) { StringUtil.formatSecurityPatch(context, DeviceInfoUtils.buildSecurityPatch) }
    val maker = metadata.maintainer?.takeIf { it.isNotBlank() }
        ?.let { stringResource(R.string.updater_maintainer_by, it) }
    val official = stringResource(
        if (DeviceInfoUtils.isOfficial) R.string.updater_build_official else R.string.updater_build_unofficial,
    )
    Section(title = stringResource(R.string.header_build_version, DeviceInfoUtils.buildVersion)) {
        ZeroOneRow(
            title = stringResource(R.string.updater_device_label),
            value = metadata.device?.takeIf { it.isNotBlank() } ?: DeviceInfoUtils.productName,
        )
        ZeroOneRow(title = official, value = maker)
        ZeroOneRow(title = stringResource(R.string.build_date), value = built)
        ZeroOneRow(title = stringResource(R.string.security_update), value = patch)
    }
}
