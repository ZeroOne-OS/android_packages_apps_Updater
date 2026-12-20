/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: 2020-2022 SHIFT GmbH
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.updater;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.text.format.Formatter;
import android.util.Log;

import org.lineageos.updater.controller.UpdaterController;
import org.lineageos.updater.data.Update;
import org.lineageos.updater.data.UpdateStatus;
import org.lineageos.updater.misc.Utils;
import org.lineageos.updater.util.LocalUpdateVerifier;
import org.lineageos.updater.util.OtaMetadataParser;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;

public class UpdateImporter {
    private static final int REQUEST_PICK = 9061;
    private static final String TAG = "UpdateImporter";
    private static final String MIME_ZIP = "application/zip";
    private static final String FILE_NAME = "localUpdate.zip";

    private final Activity activity;
    private final Callbacks callbacks;

    private Thread workingThread;

    public UpdateImporter(Activity activity, Callbacks callbacks) {
        this.activity = activity;
        this.callbacks = callbacks;
    }

    public void stopImport() {
        if (workingThread != null && workingThread.isAlive()) {
            workingThread.interrupt();
            workingThread = null;
        }
    }

    public void openImportPicker() {
        final Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(MIME_ZIP);
        activity.startActivityForResult(intent, REQUEST_PICK);
    }

    public boolean onResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || requestCode != REQUEST_PICK) {
            return false;
        }

        return onPicked(data.getData());
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private boolean onPicked(Uri uri) {
        callbacks.onImportStarted();

        workingThread = new Thread(() -> {
            File importedFile = null;
            try {
                importedFile = importFile(uri);
                // Check the copy, which is what update_engine will read.
                LocalUpdateVerifier.INSTANCE.verify(activity, importedFile);

                final Update update = buildLocalUpdate(importedFile);
                addUpdate(update);
                activity.runOnUiThread(() -> callbacks.onImportCompleted(update));
            } catch (Exception e) {
                Log.e(TAG, "Failed to import update package", e);
                // Do not store invalid update
                if (importedFile != null) {
                    importedFile.delete();
                }
                if (e instanceof InterruptedIOException) {
                    return;
                }

                final String reason = e instanceof LocalUpdateVerifier.VerificationException
                        ? e.getMessage()
                        : activity.getString(R.string.local_update_error_copy);
                activity.runOnUiThread(() -> callbacks.onImportFailed(reason));
            }
        });
        workingThread.start();
        return true;
    }

    @SuppressLint("SetWorldReadable")
    @SuppressWarnings("ResultOfMethodCallIgnored")
    private File importFile(Uri uri) throws IOException {
        final ParcelFileDescriptor parcelDescriptor = activity.getContentResolver()
                .openFileDescriptor(uri, "r");
        if (parcelDescriptor == null) {
            throw new IOException("Failed to obtain fileDescriptor");
        }

        final FileInputStream iStream = new FileInputStream(parcelDescriptor
                .getFileDescriptor());
        final File downloadDir = Utils.getDownloadPath(activity);
        final File outFile = new File(downloadDir, FILE_NAME);
        if (outFile.exists()) {
            outFile.delete();
        }

        // The copy needs the package size again on /data; keep 512 MiB for the system.
        final long sourceSize = parcelDescriptor.getStatSize();
        final long needed = sourceSize + (512L << 20);
        if (sourceSize > 0 && downloadDir.getUsableSpace() < needed) {
            iStream.close();
            parcelDescriptor.close();
            throw new LocalUpdateVerifier.VerificationException(activity.getString(
                    R.string.local_update_error_space,
                    Formatter.formatShortFileSize(activity, needed)));
        }

        final FileOutputStream oStream = new FileOutputStream(outFile);
        long copied = 0;
        try {
            int read;
            final byte[] buffer = new byte[1 << 20];
            while ((read = iStream.read(buffer)) > 0) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedIOException("Import cancelled");
                }
                oStream.write(buffer, 0, read);
                copied += read;
            }
            oStream.flush();
            // Make sure the copy is on disk before update_engine reads it.
            oStream.getFD().sync();
        } finally {
            oStream.close();
            iStream.close();
            parcelDescriptor.close();
        }
        if (sourceSize > 0 && copied != sourceSize) {
            // The provider handed over less than the file size (e.g. a download that is
            // still being written).
            throw new LocalUpdateVerifier.VerificationException(
                    activity.getString(R.string.local_update_error_incomplete));
        }

        outFile.setReadable(true, false);

        return outFile;
    }

    private Update buildLocalUpdate(File file) throws IOException {
        final OtaMetadataParser metadata = new OtaMetadataParser(file);
        final String name = activity.getString(R.string.local_update_name);
        return new Update.Builder()
            .setName(name)
            .setFile(file)
            .setFileSize(file.length())
            .setTimestamp(metadata.getTimestamp())
            .setOsPatchLevel(metadata.getSecurityPatchLevel())
            .setOsSdkLevel(metadata.getSdkLevel())
            .setStatus(UpdateStatus.VERIFIED)
            .setVersion(name)
            .build();
    }

    private void addUpdate(Update update) {
        UpdaterController controller = UpdaterController.getInstance(activity);
        controller.addLocalUpdate(update);
    }

    public interface Callbacks {
        void onImportStarted();

        void onImportCompleted(Update update);

        void onImportFailed(String reason);
    }
}
