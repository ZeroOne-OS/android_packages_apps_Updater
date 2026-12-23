/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.util

import android.content.Context
import java.io.File
import org.lineageos.updater.R

/**
 * Turns an update_engine error code (system/update_engine/common/error_code.h) into a reason the
 * user can act on. The numbers are part of the update_engine ABI and do not change.
 */
object InstallErrors {

    private val DAMAGED = setOf(
        9,  // kDownloadTransferError
        10, // kPayloadHashMismatchError
        11, // kPayloadSizeMismatchError
        13, // kDownloadNewPartitionInfoError
        21, // kDownloadInvalidMetadataMagicString
        23, // kDownloadManifestParseError
        27, // kDownloadOperationHashVerificationError
        28, // kDownloadOperationExecutionError
        29, // kDownloadOperationHashMismatch
        32, // kDownloadInvalidMetadataSize
        38, // kDownloadOperationHashMissingError
    )

    private val SIGNATURE = setOf(
        12, // kDownloadPayloadVerificationError
        17, // kSignedDeltaPayloadExpectedError
        18, // kDownloadPayloadPubKeyVerificationError
        22, // kDownloadSignatureMissingInManifest
        24, // kDownloadMetadataSignatureError
        25, // kDownloadMetadataSignatureVerificationError
        26, // kDownloadMetadataSignatureMismatch
        33, // kDownloadInvalidMetadataSignature
        39, // kDownloadMetadataSignatureMissingError
    )

    private val WRITE = setOf(
        4,  // kFilesystemCopierError
        7,  // kInstallDeviceOpenError
        8,  // kKernelDeviceOpenError
        14, // kDownloadWriteError
        15, // kNewRootfsVerificationError
        16, // kNewKernelVerificationError
        20, // kDownloadStateInitializationError
        47, // kFilesystemVerifierError
        56, // kVerityCalculationError
    )

    private val POSTINSTALL = setOf(
        5,  // kPostinstallRunnerError
        63, // kPostInstallMountError
    )

    /**
     * An update keeps what does not fit into the super partition in a file on /data, which the
     * system can only use when /data is on device-mapper, as Android's metadata encryption has it.
     * It is not after encryption was turned off by a mod or another recovery: then no update can be
     * installed while Android runs (kInstallDeviceOpenError; gsid says why in the log).
     */
    private fun dataEncrypted(): Boolean = runCatching {
        File("/proc/self/mounts").useLines { lines ->
            lines.map { it.split(' ') }
                .filter { it.size > 1 && it[1] == "/data" }
                .all { it[0].startsWith("/dev/block/dm-") }
        }
    }.getOrDefault(true)

    fun describe(context: Context, errorCode: Int): String {
        val res = when (errorCode) {
            7 /* kInstallDeviceOpenError */ ->
                if (dataEncrypted()) R.string.install_error_write
                else R.string.install_error_not_encrypted
            in DAMAGED -> R.string.install_error_damaged
            in SIGNATURE -> R.string.install_error_signature
            in WRITE -> R.string.install_error_write
            in POSTINSTALL -> R.string.install_error_postinstall
            6 /* kPayloadMismatchedType */ -> R.string.install_error_wrong_type
            51 /* kPayloadTimestampError */ -> R.string.install_error_downgrade
            52 /* kUpdatedButNotActive */ -> R.string.install_error_not_active
            60 /* kNotEnoughSpace */ -> R.string.install_error_space
            61 /* kDeviceCorrupted */ -> R.string.install_error_device_corrupted
            64 /* kOverlayfsenabledError */ -> R.string.install_error_overlayfs
            65 /* kUpdateProcessing */ -> R.string.install_error_busy
            else -> 0
        }
        val reason = if (res != 0) context.getString(res)
            else context.getString(R.string.install_error_unknown)
        return context.getString(R.string.install_error_with_code, reason, errorCode)
    }
}
