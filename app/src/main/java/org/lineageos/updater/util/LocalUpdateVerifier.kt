/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.util

import android.content.Context
import android.os.Build
import android.ota.nano.OtaPackageMetadata.OtaMetadata
import android.util.Base64
import org.lineageos.updater.R
import org.lineageos.updater.misc.Constants
import java.io.File
import java.io.IOException
import java.io.InterruptedIOException
import java.security.MessageDigest
import java.util.zip.ZipException
import java.util.zip.ZipFile

/**
 * Checks an imported update package before the updater offers to install it, so a damaged,
 * foreign or older package fails at import with a clear reason instead of part way through
 * update_engine with a bare "Install error".
 *
 * The payload check is the one update_engine does at the end: SHA-256 and size of payload.bin
 * against FILE_HASH and FILE_SIZE of payload_properties.txt.
 */
object LocalUpdateVerifier {

    class VerificationException(message: String) : IOException(message)

    private const val METADATA_PROTO_NAME = "META-INF/com/android/metadata.pb"
    private const val BUFFER_SIZE = 1 shl 20

    @Throws(IOException::class)
    fun verify(context: Context, file: File) {
        val zip = try {
            ZipFile(file)
        } catch (e: ZipException) {
            // A truncated download has no central directory at its end.
            throw fail(context, R.string.local_update_error_not_zip)
        }
        zip.use {
            val metadata = readMetadata(context, it)
            checkPackage(context, metadata)
            checkPayload(context, it)
        }
    }

    private fun readMetadata(context: Context, zip: ZipFile): OtaMetadata {
        val entry = zip.getEntry(METADATA_PROTO_NAME)
            ?: throw fail(context, R.string.local_update_error_not_ota)
        return try {
            zip.getInputStream(entry).use { OtaMetadata.parseFrom(it.readBytes()) }
        } catch (e: IOException) {
            throw fail(context, R.string.local_update_error_damaged)
        }
    }

    private fun checkPackage(context: Context, metadata: OtaMetadata) {
        if (metadata.type != OtaMetadata.AB) {
            throw fail(context, R.string.local_update_error_not_ab)
        }
        val devices = metadata.precondition?.device.orEmpty().filter { it.isNotEmpty() }
        if (devices.isNotEmpty() && Build.DEVICE !in devices) {
            throw fail(
                context, R.string.local_update_error_wrong_device,
                devices.joinToString(), Build.DEVICE,
            )
        }
        // update_engine refuses a payload older than the running build unless it is a
        // downgrade package; equal timestamps (reinstalling the same build) are allowed.
        val packageTime = metadata.postcondition?.timestamp ?: 0L
        val installedTime = Build.TIME / 1000
        if (!metadata.downgrade && packageTime in 1 until installedTime) {
            throw fail(context, R.string.local_update_error_downgrade)
        }
    }

    private fun checkPayload(context: Context, zip: ZipFile) {
        val payload = zip.getEntry(Constants.AB_PAYLOAD_BIN_PATH)
            ?: throw fail(context, R.string.local_update_error_not_ab)
        val propsEntry = zip.getEntry(Constants.AB_PAYLOAD_PROPERTIES_PATH)
            ?: throw fail(context, R.string.local_update_error_not_ab)
        val props = zip.getInputStream(propsEntry).bufferedReader().useLines { lines ->
            lines.mapNotNull { line ->
                val i = line.indexOf('=')
                if (i > 0) line.substring(0, i) to line.substring(i + 1).trim() else null
            }.toMap()
        }
        val expectedHash = props["FILE_HASH"]
        val expectedSize = props["FILE_SIZE"]?.toLongOrNull()
        if (expectedHash.isNullOrEmpty() || expectedSize == null) {
            throw fail(context, R.string.local_update_error_damaged)
        }

        val digest = MessageDigest.getInstance("SHA-256")
        var size = 0L
        try {
            zip.getInputStream(payload).use { input ->
                val buffer = ByteArray(BUFFER_SIZE)
                while (true) {
                    if (Thread.currentThread().isInterrupted) {
                        throw InterruptedIOException("Import cancelled")
                    }
                    val read = input.read(buffer)
                    if (read < 0) break
                    digest.update(buffer, 0, read)
                    size += read
                }
            }
        } catch (e: InterruptedIOException) {
            throw e
        } catch (e: IOException) {
            throw fail(context, R.string.local_update_error_damaged)
        }
        val actualHash = Base64.encodeToString(digest.digest(), Base64.NO_WRAP)
        if (size != expectedSize || actualHash != expectedHash) {
            throw fail(context, R.string.local_update_error_damaged)
        }
    }

    private fun fail(context: Context, res: Int, vararg args: Any) =
        VerificationException(context.getString(res, *args))
}
