package com.example.conflux.viewmodel.task;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.conflux.model.TaskEntity;
import com.example.conflux.repository.TaskRepository;
import java.util.List;

public class TaskViewModel extends AndroidViewModel {
    private TaskRepository repository;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
    }

    public LiveData<List<TaskEntity>> getDeadlines(boolean isAcademic) {
        return repository.getDeadlinesByType(isAcademic);
    }

    public LiveData<List<TaskEntity>> getPriorities(boolean isAcademic) {
        return repository.getPrioritiesByType(isAcademic);
    }

    public LiveData<List<TaskEntity>> getOthers(boolean isAcademic) {
        return repository.getOthersByType(isAcademic);
    }

    public void insertTask(TaskEntity task) {
        repository.insertTask(task);
    }

    public void updateTask(TaskEntity task) {
        repository.updateTask(task); // ✅ Tambahkan ini
    }

    public void deleteTask(TaskEntity task) {
        repository.deleteTask(task); // ✅ Public
    }

    public LiveData<List<TaskEntity>> getTodayPriorities() {
        return repository.getTodayPriorities();
    }

    public LiveData<List<TaskEntity>> getUpcomingTasks() {
        return repository.getUpcomingTasks();
    }
}