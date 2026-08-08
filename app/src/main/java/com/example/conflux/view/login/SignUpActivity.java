package com.example.conflux.view.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.conflux.R;
import com.example.conflux.model.UserEntity;
import com.example.conflux.view.home.HomeActivity;
import com.example.conflux.viewmodel.login.SignUpViewModel;

public class SignUpActivity extends AppCompatActivity {

    private SignUpViewModel viewModel;
    private EditText etName, etUsername, etPassword, etMajor, etSemester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        initViews();
        setupViewModel();
        setupClickListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.editTextFullName);
        etUsername = findViewById(R.id.editTextUsername);
        etPassword = findViewById(R.id.editTextPassword);
        etMajor = findViewById(R.id.editTextMajor);
        etSemester = findViewById(R.id.editTextSemester);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(SignUpViewModel.class);

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSignUpSuccess().observe(this, user -> {
            if (user != null) {
                Toast.makeText(this, "Pendaftaran berhasil!", Toast.LENGTH_SHORT).show();
                // Auto-login → langsung ke Home
                Intent intent = new Intent(SignUpActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void setupClickListeners() {
        Button buttonSignUp = findViewById(R.id.buttonSignUp);
        buttonSignUp.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String major = etMajor.getText().toString().trim();
            String semesterStr = etSemester.getText().toString().trim();

            if (semesterStr.isEmpty()) {
                Toast.makeText(this, "Semester wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            int semester = Integer.parseInt(semesterStr);
            if (semester < 1 || semester > 8) {
                Toast.makeText(this, "Semester harus antara 1-8", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.registerUser(name, username, password, major, semester);
        });

        TextView backToLogin = findViewById(R.id.textViewBackToLogin);
        backToLogin.setOnClickListener(v -> {
            finish(); // Kembali ke LoginActivity
        });
    }
}