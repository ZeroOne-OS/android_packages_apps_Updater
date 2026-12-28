/*
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import org.lineageos.updater.data.DeviceMetadata
import org.lineageos.updater.deviceinfo.DeviceInfoUtils
import org.lineageos.updater.deviceinfo.actions.openDeviceChangelogs
import org.lineageos.updater.deviceinfo.actions.openExternalUrl
import org.lineageos.updater.deviceinfo.actions.openSourceChangelogs
import org.zeroone.support.expressive.Section
import org.zeroone.support.expressive.ZeroOneExpressiveTheme
import org.zeroone.support.expressive.ZeroOneRow

/** Where to read more, get builds, talk and report. */
@Composable
fun DeviceLinksRow(
    metadata: DeviceMetadata,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val downloadsUrl = stringResource(R.string.menu_downloads_url, DeviceInfoUtils.device)
    val reportIssueUrl = stringResource(R.string.report_issue_url)
    val channelUrl = stringResource(R.string.channel_url)
    val liveChangelogUrl = stringResource(R.string.live_changelog_url)
    val telegramUrl = metadata.telegram?.takeIf(String::isNotBlank) ?: DeviceMetadata.DEFAULT_TELEGRAM

    Section(title = stringResource(R.string.updater_section_resources), modifier = modifier) {
        ZeroOneRow(
            title = stringResource(R.string.updater_link_source_changelogs),
            summary = stringResource(R.string.updater_link_source_changelogs_sub),
            icon = Icons.Rounded.History,
            onClick = { openSourceChangelogs(context) },
        )
        ZeroOneRow(
            title = stringResource(R.string.updater_link_device_changelogs),
            summary = stringResource(R.string.updater_link_device_changelogs_sub),
            icon = Icons.Rounded.PhoneAndroid,
            onClick = { openDeviceChangelogs(context) },
        )
        ZeroOneRow(
            title = stringResource(R.string.updater_link_downloads),
            summary = stringResource(R.string.updater_link_downloads_sub),
            icon = Icons.Rounded.CloudDownload,
            onClick = { openExternalUrl(context, downloadsUrl) },
        )
        ZeroOneRow(
            title = stringResource(R.string.updater_link_telegram),
            summary = stringResource(R.string.updater_link_telegram_sub),
            painter = painterResource(R.drawable.ic_telegram),
            onClick = { openExternalUrl(context, telegramUrl) },
        )
        ZeroOneRow(
            title = stringResource(R.string.updater_link_channel),
            summary = stringResource(R.string.updater_link_channel_sub),
            icon = Icons.Rounded.Campaign,
            onClick = { openExternalUrl(context, channelUrl) },
        )
        ZeroOneRow(
            title = stringResource(R.string.updater_link_live_changelog),
            summary = stringResource(R.string.updater_link_live_changelog_sub),
            icon = Icons.Rounded.Code,
            onClick = { openExternalUrl(context, liveChangelogUrl) },
        )
        ZeroOneRow(
            title = stringResource(R.string.report_issues),
            summary = stringResource(R.string.updater_link_issues_sub),
            icon = Icons.Rounded.BugReport,
            onClick = { openExternalUrl(context, reportIssueUrl) },
        )
    }
}

@UiModePreviews
@Composable
private fun DeviceLinksRowPreview() {
    ZeroOneExpressiveTheme {
        DeviceLinksRow(
            metadata = DeviceMetadata(
                maintainer = "fakhrads",
                telegram = DeviceMetadata.DEFAULT_TELEGRAM,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
