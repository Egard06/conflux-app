package com.example.conflux.viewmodel.login;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.conflux.model.UserEntity;
import com.example.conflux.repository.AuthRepository;
import com.example.conflux.utils.SessionManager;

public class SignUpViewModel extends AndroidViewModel {
    private AuthRepository repository;
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<UserEntity> signUpSuccess = new MutableLiveData<>();

    public SignUpViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository(application);
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public MutableLiveData<UserEntity> getSignUpSuccess() {
        return signUpSuccess;
    }

    public void registerUser(String name, String username, String password, String major, int semester) {
        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || major.isEmpty()) {
            errorMessage.setValue("Semua field wajib diisi");
            return;
        }
        if (password.length() < 6) {
            errorMessage.setValue("Password minimal 6 karakter");
            return;
        }

        // ✅ Pindahkan SEMUA logika ke dalam callback
        repository.registerUser(username, password, name, major, semester, user -> {
            if (user != null) {
                SessionManager session = new SessionManager(getApplication());
                session.createLoginSession(user.getId());

                signUpSuccess.postValue(user);
            } else {
                errorMessage.postValue("Username sudah digunakan");
            }
        });
    }
}