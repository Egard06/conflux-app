package com.example.conflux.viewmodel.profile;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.conflux.model.UserEntity;
import com.example.conflux.repository.AuthRepository;

public class ProfileViewModel extends AndroidViewModel {
    private AuthRepository repository;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository(application);
    }

    public LiveData<UserEntity> getCurrentUser(int userId) {
        return repository.getCurrentUser(userId);
    }

    public void updateUserInfo(UserEntity user) {
        repository.updateUser(user); // perlu tambahkan method updateUser di AuthRepository
    }
}