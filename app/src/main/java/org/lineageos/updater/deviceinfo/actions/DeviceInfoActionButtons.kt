/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: DerpFest AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo.actions

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsDimension
import com.android.settingslib.spa.framework.theme.SettingsShape.CornerExtraLarge1
import com.android.settingslib.spa.framework.theme.SettingsShape.CornerExtraSmall2
import com.android.settingslib.spa.framework.theme.SettingsSpace.small1
import com.android.settingslib.spa.framework.theme.SettingsTheme
import org.lineageos.updater.R

@Composable
fun DeviceInfoActionButtons(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                CornerExtraLarge1.copy(
                    topStart = CornerExtraSmall2.topStart,
                    topEnd = CornerExtraSmall2.topEnd,
                )
            )
            .background(MaterialTheme.colorScheme.surfaceBright)
            .padding(SettingsDimension.itemPaddingAround),
        horizontalArrangement = Arrangement.spacedBy(small1),
    ) {
        val buttonColors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(
            onClick = { openChangelog(context) },
            colors = buttonColors,
        ) {
            Text(text = stringResource(R.string.show_changelog))
        }
        TextButton(
            onClick = {
                val url = context.getString(R.string.report_issue_url)
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                context.startActivity(intent)
            },
            colors = buttonColors,
        ) {
            Text(text = stringResource(R.string.report_issues))
        }
    }
}

private const val TAG = "Updater"
private const val CHANGELOG_ACTIVITY = "org.derpfest.changelog.MainActivity"

/** Product package first. The suffix is the sideloaded debug build. */
private val CHANGELOG_PACKAGES = arrayOf(
    "org.derpfest.changelog",
    "org.derpfest.changelog.dev",
)

private fun openChangelog(context: Context) {
    // Do not look the activity up first. Updater cannot see other packages, so that
    // check always fails and the tap returns without starting anything.
    for (packageName in CHANGELOG_PACKAGES) {
        val intent = Intent().setComponent(ComponentName(packageName, CHANGELOG_ACTIVITY))
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            Log.w(TAG, "Changelog is not installed in $packageName")
        }
    }
}

@UiModePreviews
@Composable
private fun DeviceInfoActionButtonsPreview() {
    SettingsTheme {
        DeviceInfoActionButtons(
            modifier = Modifier.padding(SettingsDimension.itemPadding),
        )
    }
}
