package com.example.conflux.utils;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class FileUtils {
    private static final String TAG = "FileUtils";

    // Simpan file dari Uri ke internal storage aplikasi
    public static String saveFileFromUri(Context context, Uri uri, String fileName) {
        File directory = new File(context.getFilesDir(), "uploaded_files");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file = new File(directory, fileName);
        try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
             OutputStream outputStream = new FileOutputStream(file)) {

            if (inputStream == null) return null;

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            return file.getAbsolutePath();
        } catch (IOException e) {
            Log.e(TAG, "Gagal menyimpan file: " + e.getMessage());
            return null;
        }
    }
}