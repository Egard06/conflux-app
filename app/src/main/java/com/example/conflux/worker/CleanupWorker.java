package com.example.conflux.worker;

import android.app.Application;
import android.content.Context;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.conflux.repository.TaskRepository;

public class CleanupWorker extends Worker {
    public CleanupWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    @Override
    public Result doWork() {
        // ✅ Cast Context ke Application
        TaskRepository repo = new TaskRepository((Application) getApplicationContext());
        repo.deleteExpiredTasks();
        return Result.success();
    }
}