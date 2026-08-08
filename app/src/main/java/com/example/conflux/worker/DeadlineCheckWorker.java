package com.example.conflux.worker;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.conflux.database.AppDatabase;
import com.example.conflux.model.TaskEntity;
import com.example.conflux.utils.NotificationHelper;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DeadlineCheckWorker extends Worker {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public DeadlineCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
        List<TaskEntity> tasks = db.taskDao().getAllTasksSync(); // Perlu tambah method sync

        String today = DATE_FORMAT.format(new Date());
        for (TaskEntity task : tasks) {
            try {
                Date taskDate = DATE_FORMAT.parse(task.getDate());
                Date now = new Date();
                long diff = taskDate.getTime() - now.getTime();
                long diffHours = diff / (60 * 60 * 1000);

                // Jika deadline < 24 jam lagi
                if (diff > 0 && diffHours < 24) {
                    NotificationHelper.showNotification(
                            getApplicationContext(),
                            "Deadline Mendekati!",
                            "Tugas \"" + task.getTitle() + "\" deadline hari ini!"
                    );
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return Result.success();
    }
}