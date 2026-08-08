package com.example.conflux.view.home;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.conflux.R;
import com.example.conflux.model.TaskEntity;
import com.example.conflux.utils.SessionManager;
import com.example.conflux.view.focus.FocusActivity;
import com.example.conflux.view.material.MaterialActivity;
import com.example.conflux.view.profile.ProfileActivity;
import com.example.conflux.view.task.TaskActivity;
import com.example.conflux.view.task.TaskAdapter;
import com.example.conflux.viewmodel.home.HomeViewModel;
import com.example.conflux.worker.DeadlineCheckWorker;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import com.google.android.material.textfield.TextInputEditText;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";
    private HomeViewModel viewModel;
    private TaskAdapter todayAdapter; // ✅ Ganti ke TaskAdapter
    private AgendaAdapter deadlineAdapter;
    private AgendaAdapter otherAgendaAdapter;
    private TextView textViewGreeting, textViewToday;
    private MiniCalendarAdapter calendarAdapter;
    private RecyclerView recyclerViewTodayAgenda;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Notifikasi permission (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            if (!notificationManager.areNotificationsEnabled()) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        setupViewModel();
        initViews();
        setupBottomNavigation();
        displayTodayDate();
        setGreeting();
        scheduleDeadlineCheck();
    }

    private void showEditTaskDialog(TaskEntity task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_task, null);
        builder.setView(view);

        TextInputEditText etTitle = view.findViewById(R.id.editTextTitle);
        TextInputEditText etDesc = view.findViewById(R.id.editTextDesc);
        TextInputEditText etDate = view.findViewById(R.id.editTextDate);
        TextInputEditText etTime = view.findViewById(R.id.editTextTime);

        etTitle.setText(task.getTitle());
        etDesc.setText(task.getDescription());
        etDate.setText(task.getDate());
        etTime.setText(task.getTime());

        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date d = sdf.parse(task.getDate());
                cal.setTime(d);
            } catch (Exception ignored) {}
            new DatePickerDialog(this,
                    (view1, year, month, dayOfMonth) -> {
                        String dateStr = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        etDate.setText(dateStr);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        etTime.setOnClickListener(v -> {
            int hour = 0, minute = 0;
            try {
                String[] parts = task.getTime().split(":");
                hour = Integer.parseInt(parts[0]);
                minute = Integer.parseInt(parts[1]);
            } catch (Exception ignored) {}
            new TimePickerDialog(this,
                    (view12, hourOfDay, minute1) -> {
                        String timeStr = String.format("%02d:%02d", hourOfDay, minute1);
                        etTime.setText(timeStr);
                    },
                    hour, minute, true
            ).show();
        });

        builder.setTitle("Edit Tugas")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    String time = etTime.getText().toString().trim();

                    if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                        Toast.makeText(this, "Isi semua field wajib", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    task.setTitle(title);
                    task.setDescription(desc);
                    task.setDate(date);
                    task.setTime(time);

                    viewModel.updateTask(task);
                    Toast.makeText(this, "Tugas diperbarui!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void initViews() {
        textViewGreeting = findViewById(R.id.textViewGreeting);
        textViewToday = findViewById(R.id.textViewToday);
        RecyclerView rvToday = findViewById(R.id.recyclerViewTodayAgenda); // ✅ Tambahkan ini
        RecyclerView rvDeadlines = findViewById(R.id.recyclerViewDeadlines);
        RecyclerView rvOtherAgenda = findViewById(R.id.recyclerViewOtherAgenda);
        RecyclerView rvCalendar = findViewById(R.id.recyclerViewCalendar);
        recyclerViewTodayAgenda = findViewById(R.id.recyclerViewTodayAgenda);
        recyclerViewTodayAgenda.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTodayAgenda.setAdapter(todayAdapter);

        // Setup LayoutManager
        rvToday.setLayoutManager(new LinearLayoutManager(this));
        rvDeadlines.setLayoutManager(new LinearLayoutManager(this));
        rvOtherAgenda.setLayoutManager(new LinearLayoutManager(this));
        rvCalendar.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // ✅ Inisialisasi TaskAdapter untuk "Agenda hari ini"
        todayAdapter = new TaskAdapter(true, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onEditTask(TaskEntity task) {
                showEditTaskDialog(task);
            }

            @Override
            public void onDeleteTask(TaskEntity task) {
                viewModel.deleteTask(task);
                Toast.makeText(HomeActivity.this, "Tugas dihapus", Toast.LENGTH_SHORT).show();
            }
        });

        deadlineAdapter = new AgendaAdapter();
        otherAgendaAdapter = new AgendaAdapter();
        calendarAdapter = new MiniCalendarAdapter();

        // ✅ Set adapter
        rvToday.setAdapter(todayAdapter);
        rvDeadlines.setAdapter(deadlineAdapter);
        rvOtherAgenda.setAdapter(otherAgendaAdapter);
        rvCalendar.setAdapter(calendarAdapter);

        // === KODE MINI CALENDAR ===
        List<String> dates = new ArrayList<>();
        List<String> dateKeys = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("d", Locale.getDefault());
        SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        for (int i = 0; i < 7; i++) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, i);
            dates.add(dayFormat.format(cal.getTime()));
            dateKeys.add(keyFormat.format(cal.getTime()));
        }

        List<Boolean> hasDeadline = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            hasDeadline.add(false);
        }

        calendarAdapter.setDates(dates);
        calendarAdapter.setHasDeadline(hasDeadline);

        // ✅ OBSERVER BARU — GUNAKAN TASKADAPTER
        viewModel.getTodayAgenda().observe(this, tasks -> {
            todayAdapter.setTasks(tasks);
        });

        viewModel.getUpcomingAcademicDeadlines().observe(this, tasks -> {
            deadlineAdapter.setTasks(tasks);
        });

        viewModel.getNonAcademicAgenda().observe(this, tasks -> {
            otherAgendaAdapter.setTasks(tasks);
        });

        viewModel.getAllDeadlines().observe(this, tasks -> {
            for (int i = 0; i < 7; i++) {
                hasDeadline.set(i, false);
            }
            for (TaskEntity task : tasks) {
                if (task.getDate() != null) {
                    int index = dateKeys.indexOf(task.getDate());
                    if (index >= 0 && index < 7) {
                        hasDeadline.set(index, true);
                    }
                }
            }
            calendarAdapter.setHasDeadline(hasDeadline);
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) return true;
            else if (item.getItemId() == R.id.nav_task) {
                startActivity(new Intent(this, TaskActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_focus) {
                startActivity(new Intent(this, FocusActivity.class));
                finish();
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

    private void displayTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", new Locale("id"));
        String today = sdf.format(new Date());
        textViewToday.setText(today);
    }

    private void setGreeting() {
        if (textViewGreeting == null) return;

        SessionManager session = new SessionManager(this);
        int userId = session.getUserId();
        if (userId == -1) {
            textViewGreeting.setText("Selamat pagi!");
            return;
        }

        viewModel.getCurrentUser(userId).observe(this, user -> {
            if (user != null) {
                String name = user.getName();
                int hour = new Date().getHours();
                String greeting = "Selamat pagi";
                if (hour >= 12) greeting = "Selamat siang";
                if (hour >= 15) greeting = "Selamat sore";
                if (hour >= 18) greeting = "Selamat malam";
                textViewGreeting.setText(greeting + ", " + name + "!");
            } else {
                textViewGreeting.setText("Selamat pagi!");
            }
        });
    }

    private void scheduleDeadlineCheck() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build();
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                DeadlineCheckWorker.class, 24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "DeadlineCheck", ExistingPeriodicWorkPolicy.KEEP, workRequest);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0) {
            if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifikasi dinonaktifkan. Aktifkan di Pengaturan.", Toast.LENGTH_LONG).show();
            }
        }
    }
}