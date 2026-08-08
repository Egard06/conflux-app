package com.example.conflux.viewmodel.focus;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.conflux.R;
import com.example.conflux.utils.TimeUtils;
import android.content.pm.PackageManager;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;

public class FocusViewModel extends ViewModel {
    private static final long DEFAULT_FOCUS_TIME = 25 * 60 * 1000; // 25 menit

    private MutableLiveData<String> timerDisplay = new MutableLiveData<>();
    private MutableLiveData<String> statusText = new MutableLiveData<>();
    private MutableLiveData<Boolean> isRunning = new MutableLiveData<>();

    private long remainingTime = DEFAULT_FOCUS_TIME;
    private boolean isTimerRunning = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (remainingTime > 0) {
                remainingTime -= 1000;
                timerDisplay.setValue(TimeUtils.formatTime(remainingTime));
                handler.postDelayed(this, 1000);
            } else {
                pauseTimer();
                timerDisplay.setValue("00:00");
                statusText.setValue("Waktu fokus selesai!");
                // Trigger notifikasi dan getaran
                showNotification();
                vibrate();
            }
        }
    };

    private Context context;

    public void setContext(Context context) {
        this.context = context;
    }

    private void showNotification() {
        if (context == null) return;

        try {
            // Untuk Android 13+ (API 33+), perlu izin POST_NOTIFICATIONS
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    // Jika izin belum diberikan, skip notifikasi (tidak kritis)
                    return;
                }
            }

            // Buat channel (untuk Android O+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        "focus_channel",
                        "Focus Timer",
                        NotificationManager.IMPORTANCE_DEFAULT);
                channel.setDescription("Notifikasi saat sesi fokus selesai");
                NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                manager.createNotificationChannel(channel);
            }

            // Buat notifikasi
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "focus_channel")
                    .setSmallIcon(R.drawable.ic_timer)
                    .setContentTitle("Waktu fokus selesai!")
                    .setContentText("Anda telah menyelesaikan sesi fokus.")
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true);

            NotificationManagerCompat.from(context).notify(1, builder.build());

        } catch (SecurityException e) {
            // Jika terjadi exception, abaikan (notifikasi tidak kritis)
            e.printStackTrace();
        }
    }

    private void vibrate() {
        if (context == null) return;

        // Pengecekan permission (walaupun VIBRATE adalah normal permission, ini untuk hindari warning)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (context.checkSelfPermission(android.Manifest.permission.VIBRATE) != PackageManager.PERMISSION_GRANTED) {
                // Jika tidak diizinkan, skip getaran (tidak kritis)
                return;
            }
        }

        try {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                long[] pattern = {0, 500, 200, 500};
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    VibrationEffect effect = VibrationEffect.createWaveform(pattern, -1);
                    vibrator.vibrate(effect);
                } else {
                    vibrator.vibrate(pattern, -1);
                }
            }
        } catch (SecurityException e) {
            // Jika terjadi exception, abaikan (getaran tidak kritis)
            e.printStackTrace();
        }
    }

    public FocusViewModel() {
        timerDisplay.setValue(TimeUtils.formatTime(remainingTime));
        statusText.setValue("Siap fokus?");
        isRunning.setValue(false);
    }

    public LiveData<String> getTimerDisplay() {
        return timerDisplay;
    }

    public LiveData<String> getStatusText() {
        return statusText;
    }

    public LiveData<Boolean> getIsRunning() {
        return isRunning;
    }

    public void startTimer() {
        if (!isTimerRunning) {
            isTimerRunning = true;
            isRunning.setValue(true);
            statusText.setValue("Fokus...");
            handler.post(timerRunnable);
        } else {
            pauseTimer();
        }
    }

    public void pauseTimer() {
        isTimerRunning = false;
        isRunning.setValue(false);
        statusText.setValue("Dijeda");
        handler.removeCallbacks(timerRunnable);
    }

    public void resetTimer() {
        pauseTimer();
        remainingTime = DEFAULT_FOCUS_TIME;
        timerDisplay.setValue(TimeUtils.formatTime(remainingTime));
        statusText.setValue("Siap fokus?");
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        handler.removeCallbacks(timerRunnable);
    }
}