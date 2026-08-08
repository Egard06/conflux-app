package com.example.conflux.view.focus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.conflux.R;
import com.example.conflux.view.home.HomeActivity;
import com.example.conflux.view.material.MaterialActivity;
import com.example.conflux.view.profile.ProfileActivity;
import com.example.conflux.view.task.TaskActivity;
import com.example.conflux.viewmodel.focus.FocusViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class FocusActivity extends AppCompatActivity {

    private FocusViewModel viewModel;
    private Button buttonStartPause, buttonReset;
    private TextView textViewTimer, textViewStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus);

        initViews();
        setupViewModel();
        setupBottomNavigation();
    }

    private void initViews() {
        textViewTimer = findViewById(R.id.textViewTimer);
        textViewStatus = findViewById(R.id.textViewStatus);
        buttonStartPause = findViewById(R.id.buttonStartPause);
        buttonReset = findViewById(R.id.buttonReset);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(FocusViewModel.class);
        viewModel.setContext(this); // untuk notifikasi & getaran

        viewModel.getTimerDisplay().observe(this, time -> {
            textViewTimer.setText(time);
        });

        viewModel.getStatusText().observe(this, status -> {
            textViewStatus.setText(status);
        });

        viewModel.getIsRunning().observe(this, isRunning -> {
            if (isRunning != null) {
                if (isRunning) {
                    buttonStartPause.setText("⏸");
                } else {
                    buttonStartPause.setText("▶");
                }
            }
        });

        buttonStartPause.setOnClickListener(v -> viewModel.startTimer());
        buttonReset.setOnClickListener(v -> viewModel.resetTimer());
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_focus);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_task) {
                startActivity(new Intent(this, TaskActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_focus) {
                return true;
            } else if (item.getItemId() == R.id.nav_material) {
                startActivity(new Intent(this, MaterialActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}