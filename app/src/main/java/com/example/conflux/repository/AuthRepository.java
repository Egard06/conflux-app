package com.example.conflux.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.conflux.database.AppDatabase;
import com.example.conflux.model.UserEntity;

public class AuthRepository {
    private AppDatabase database;

    public AuthRepository(Application application) {
        database = AppDatabase.getDatabase(application);
    }

    public void authenticateUser(String username, String password, AuthCallback callback) {
        new Thread(() -> {
            UserEntity user = database.userDao().authenticateUser(username, password);
            callback.onResult(user);
        }).start();
    }

    public void insertUser(UserEntity user) {
        new Thread(() -> database.userDao().insert(user)).start();
    }

    public UserEntity getUserById(int userId) {
        return database.userDao().getUserById(userId);
    }

    public LiveData<UserEntity> getCurrentUser(int userId) {
        return database.userDao().getUserByIdLiveData(userId);
    }

    public interface AuthCallback {
        void onResult(UserEntity user);
    }

    public void registerUser(String username, String password, String name, String major, int semester, AuthCallback callback) {
        new Thread(() -> {
            UserEntity existing = database.userDao().getUserByUsername(username);
            if (existing != null) {
                callback.onResult(null);
                return;
            }

            UserEntity newUser = new UserEntity(username, password, name, major, semester, "");
            database.userDao().insert(newUser);
            UserEntity saved = database.userDao().getUserByUsername(username);
            callback.onResult(saved);
        }).start();
    }
    
    public void updateUser(UserEntity user) {
        new Thread(() -> database.userDao().update(user)).start();
    }
}