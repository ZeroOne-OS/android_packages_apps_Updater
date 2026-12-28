/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo.actions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import org.lineageos.updater.deviceinfo.DeviceInfoUtils

private const val TAG = "Updater"
/** ZeroOne Hub is built into Settings. */
private const val HUB_PACKAGE = "com.android.settings"
private const val HUB_ACTION = "org.zeroone.hub.OPEN"
private const val HUB_EXTRA_PAGE = "org.zeroone.hub.extra.PAGE"
private const val HUB_PAGE_SOURCE_CHANGELOGS = "changelog"
private const val HUB_PAGE_DEVICE_CHANGELOGS = "changelog/device"
private const val CHANGELOG_URL = "https://github.com/ZeroOne-OS/OTA/blob/zero-17/changelog/%s.md"

/** What changed in ZeroOne OS on every phone. */
fun openSourceChangelogs(context: Context) = openChangelogs(context, HUB_PAGE_SOURCE_CHANGELOGS, "source")

/** What only concerns this phone. */
fun openDeviceChangelogs(context: Context) =
    openChangelogs(context, HUB_PAGE_DEVICE_CHANGELOGS, DeviceInfoUtils.device)

/** The changelogs are pages of ZeroOne Hub. Without the Hub, the same file opens in the browser. */
private fun openChangelogs(context: Context, page: String, file: String) {
    val intent = Intent(HUB_ACTION)
        .setPackage(HUB_PACKAGE)
        .putExtra(HUB_EXTRA_PAGE, page)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Log.w(TAG, "ZeroOne Hub is not installed", e)
        openExternalUrl(context, CHANGELOG_URL.format(file))
    }
}

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, url.toUri())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }.onFailure { e ->
        Log.w(TAG, "Could not open URL: $url", e)
    }
}
