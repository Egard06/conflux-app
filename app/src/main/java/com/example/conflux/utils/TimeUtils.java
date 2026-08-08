package com.example.conflux.utils;

import android.annotation.SuppressLint;

public class TimeUtils {
    @SuppressLint("DefaultLocale")
    public static String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}