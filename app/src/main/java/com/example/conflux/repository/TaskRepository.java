package com.example.conflux.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.conflux.database.AppDatabase;
import com.example.conflux.model.TaskEntity;
import java.util.List;

public class TaskRepository {
    private AppDatabase database;

    public TaskRepository(Application application) {
        database = AppDatabase.getDatabase(application);
    }

    public LiveData<List<TaskEntity>> getAllAcademicTasks() {
        return database.taskDao().getAllTasksByType(true);
    }

    public LiveData<List<TaskEntity>> getAllNonAcademicTasks() {
        return database.taskDao().getAllTasksByType(false);
    }

    public LiveData<List<TaskEntity>> getUpcomingDeadlines() {
        return database.taskDao().getUpcomingDeadlines();
    }

    public LiveData<List<TaskEntity>> getTodayAgenda() {
        return database.taskDao().getTodayAgenda();
    }

    public LiveData<List<TaskEntity>> getTodayPriorities() {
        return database.taskDao().getTodayPriorities();
    }

    public LiveData<List<TaskEntity>> getDeadlinesByType(boolean isAcademic) {
        return database.taskDao().getDeadlinesByType(isAcademic);
    }

    public LiveData<List<TaskEntity>> getPrioritiesByType(boolean isAcademic) {
        return database.taskDao().getPrioritiesByType(isAcademic);
    }

    public LiveData<List<TaskEntity>> getOthersByType(boolean isAcademic) {
        return database.taskDao().getOthersByType(isAcademic);
    }

    public LiveData<List<TaskEntity>> getUpcomingAcademicDeadlines() {
        return database.taskDao().getUpcomingAcademicDeadlines();
    }

    public LiveData<List<TaskEntity>> getUpcomingNonAcademicTasks() {
        return database.taskDao().getUpcomingNonAcademicTasks();
    }

    // ✅ METHOD YANG DITAMBAHKAN
    public LiveData<List<TaskEntity>> getUpcomingTasks() {
        return database.taskDao().getUpcomingTasks();
    }

    // ✅ Operasi CRUD
    public void insertTask(TaskEntity task) {
        new Thread(() -> database.taskDao().insert(task)).start();
    }

    public void updateTask(TaskEntity task) {
        new Thread(() -> database.taskDao().update(task)).start();
    }

    public void deleteTask(TaskEntity task) {
        new Thread(() -> database.taskDao().delete(task)).start();
    }

    public LiveData<List<TaskEntity>> getOtherAgendaToday() {
        return database.taskDao().getOtherAgendaToday();
    }

    public LiveData<List<TaskEntity>> getAllDeadlines() {
        return database.taskDao().getAllDeadlines();
    }

    public LiveData<List<TaskEntity>> getNonAcademicAgenda() {
        return database.taskDao().getNonAcademicAgenda();
    }

    public void deleteExpiredTasks() {
        new Thread(() -> {
            List<TaskEntity> expired = database.taskDao().getExpiredTasks();
            for (TaskEntity task : expired) {
                database.taskDao().delete(task);
            }
        }).start();
    }

    public LiveData<List<TaskEntity>> getTomorrowAgenda() {
        return database.taskDao().getTomorrowAgenda();
    }
}