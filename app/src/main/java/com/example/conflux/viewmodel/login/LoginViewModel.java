package com.example.conflux.viewmodel.login;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.conflux.model.UserEntity;
import com.example.conflux.repository.AuthRepository;
import com.example.conflux.utils.SessionManager;

public class LoginViewModel extends AndroidViewModel {
    private AuthRepository repository;
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoggedIn = new MutableLiveData<>();

    public LoginViewModel(Application application) {
        super(application);
        repository = new AuthRepository(application);
    }

    public MutableLiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public MutableLiveData<Boolean> getIsLoggedIn() {
        return isLoggedIn;
    }

    public void login(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            errorMessage.postValue("Username dan password tidak boleh kosong");
            return;
        }

        repository.authenticateUser(username, password, user -> {
            if (user != null) {
                SessionManager session = new SessionManager(getApplication());
                session.createLoginSession(user.getId());

                isLoggedIn.postValue(true);        // ✅ postValue()
                errorMessage.postValue(null);
            } else {
                errorMessage.postValue("Username atau password salah");
            }
        });
    }
}