/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo.actions

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri

private const val TAG = "Updater"
private const val CHANGELOG_ACTIVITY = "org.zeroone.changelog.MainActivity"

/** Product package first. The suffix is the sideloaded debug build. */
private val CHANGELOG_PACKAGES = arrayOf(
    "org.zeroone.changelog",
    "org.zeroone.changelog.dev",
)

fun openChangelog(context: Context) {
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
