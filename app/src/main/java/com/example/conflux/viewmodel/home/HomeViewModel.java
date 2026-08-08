package com.example.conflux.viewmodel.home;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.conflux.model.TaskEntity;
import com.example.conflux.model.UserEntity;
import com.example.conflux.repository.TaskRepository;
import com.example.conflux.repository.AuthRepository;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {
    private TaskRepository taskRepo;
    private AuthRepository authRepo;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        taskRepo = new TaskRepository(application);
        authRepo = new AuthRepository(application);
    }

    // Task
    public LiveData<List<TaskEntity>> getTodayAgenda() {
        return taskRepo.getTodayAgenda();
    }

    public LiveData<List<TaskEntity>> getUpcomingAcademicDeadlines() {
        return taskRepo.getUpcomingAcademicDeadlines();
    }

    public LiveData<List<TaskEntity>> getUpcomingNonAcademicTasks() {
        return taskRepo.getUpcomingNonAcademicTasks();
    }

    public LiveData<List<TaskEntity>> getOtherAgenda() {
        return taskRepo.getOtherAgendaToday();
    }

    public void updateTask(TaskEntity task) {
        taskRepo.updateTask(task);
    }

    public void deleteTask(TaskEntity task) {
        taskRepo.deleteTask(task);
    }

    // User
    public LiveData<UserEntity> getCurrentUser(int userId) {
        return authRepo.getCurrentUser(userId);
    }

    // Di HomeViewModel.java
    public LiveData<List<TaskEntity>> getAllDeadlines() {
        return taskRepo.getAllDeadlines(); // Akan kita buat di TaskRepository
    }

    public LiveData<List<TaskEntity>> getNonAcademicAgenda() {
        return taskRepo.getNonAcademicAgenda();
    }

    public LiveData<List<TaskEntity>> getTomorrowAgenda() {
        return taskRepo.getTomorrowAgenda();
    }
}