/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.data

import android.content.Context
import android.provider.Settings
import android.util.Log

/**
 * Tells Settings what the last check found, so that its home page can say whether the system is up
 * to date. Only this app knows that. The reader is org.zeroone.settings.ZeroOneHomeStatus.
 */
object UpdateSignal {
    private const val TAG = "UpdateSignal"

    /** When the server was asked last, in milliseconds. */
    private const val KEY_CHECKED = "zeroone_update_checked"

    /** Build date in seconds and version of the newest update, "1798344911|17", or nothing. */
    private const val KEY_LATEST = "zeroone_update_latest"

    fun write(context: Context, newest: Update?) {
        try {
            val resolver = context.contentResolver
            Settings.Global.putString(
                resolver,
                KEY_LATEST,
                newest?.let { "${it.timestamp}|${it.version}" }.orEmpty(),
            )
            Settings.Global.putLong(resolver, KEY_CHECKED, System.currentTimeMillis())
        } catch (e: RuntimeException) {
            // Settings then says nothing about updates; the check itself went well
            Log.w(TAG, "Could not tell Settings about the check", e)
        }
    }
}
