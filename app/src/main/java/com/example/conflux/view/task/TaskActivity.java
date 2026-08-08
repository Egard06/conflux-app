package com.example.conflux.view.task;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.model.TaskEntity;
import com.example.conflux.view.focus.FocusActivity;
import com.example.conflux.view.home.HomeActivity;
import com.example.conflux.view.material.MaterialActivity;
import com.example.conflux.view.profile.ProfileActivity;
import com.example.conflux.viewmodel.task.TaskViewModel;
import com.example.conflux.worker.CleanupWorker;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class TaskActivity extends AppCompatActivity {

    private TaskViewModel viewModel;
    private TaskAdapter deadlineAdapter, priorityAdapter, othersAdapter;
    private MaterialButton buttonAcademic, buttonNonAcademic;
    private boolean isAcademic = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);

        setupViewModel();
        initViews();
        loadTasks();
        setupBottomNavigation();

        // Listener untuk tombol toggle
        buttonAcademic.setOnClickListener(v -> {
            isAcademic = true;
            updateButtonColors();
            loadTasks();
        });

        buttonNonAcademic.setOnClickListener(v -> {
            isAcademic = false;
            updateButtonColors();
            loadTasks();
        });

        FloatingActionButton fab = findViewById(R.id.fabAddTask);
        fab.setOnClickListener(v -> showAddTaskDialog());

        // Hapus tugas yang sudah lewat setiap hari
        PeriodicWorkRequest cleanupWork = new PeriodicWorkRequest.Builder(
                CleanupWorker.class, 24, TimeUnit.HOURS)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "CleanupExpiredTasks",
                ExistingPeriodicWorkPolicy.REPLACE,
                cleanupWork);
    }

    private void initViews() {
        RecyclerView rvDeadlines = findViewById(R.id.recyclerViewDeadlines);
        RecyclerView rvPriorities = findViewById(R.id.recyclerViewPriorities);
        RecyclerView rvOthers = findViewById(R.id.recyclerViewOthers);

        buttonAcademic = findViewById(R.id.buttonAcademic);
        buttonNonAcademic = findViewById(R.id.buttonNonAcademic);

        // ✅ Tambahkan listener ke adapter
        TaskAdapter.OnTaskActionListener listener = new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onEditTask(TaskEntity task) {
                showEditTaskDialog(task);
            }

            @Override
            public void onDeleteTask(TaskEntity task) {
                viewModel.deleteTask(task);
                Toast.makeText(TaskActivity.this, "Tugas dihapus", Toast.LENGTH_SHORT).show();
                loadTasks();
            }
        };

        deadlineAdapter = new TaskAdapter(isAcademic, listener);
        priorityAdapter = new TaskAdapter(isAcademic, listener);
        othersAdapter = new TaskAdapter(isAcademic, listener);

        rvDeadlines.setLayoutManager(new LinearLayoutManager(this));
        rvPriorities.setLayoutManager(new LinearLayoutManager(this));
        rvOthers.setLayoutManager(new LinearLayoutManager(this));

        rvDeadlines.setAdapter(deadlineAdapter);
        rvPriorities.setAdapter(priorityAdapter);
        rvOthers.setAdapter(othersAdapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);
    }

    private void loadTasks() {
        viewModel.getDeadlines(isAcademic).observe(this, tasks -> {
            Log.d("TASK_DEBUG", "Deadline (" + (isAcademic ? "Akademik" : "Non") + "): " + tasks.size());
            deadlineAdapter.setTasks(tasks);
        });

        viewModel.getPriorities(isAcademic).observe(this, tasks -> {
            Log.d("TASK_DEBUG", "Prioritas (" + (isAcademic ? "Akademik" : "Non") + "): " + tasks.size());
            priorityAdapter.setTasks(tasks);
        });

        viewModel.getOthers(isAcademic).observe(this, tasks -> {
            Log.d("TASK_DEBUG", "Lainnya (" + (isAcademic ? "Akademik" : "Non") + "): " + tasks.size());
            othersAdapter.setTasks(tasks);
        });
    }

    private void updateButtonColors() {
        if (isAcademic) {
            buttonAcademic.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#22333B")));
            buttonAcademic.setTextColor(Color.WHITE);
            buttonNonAcademic.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            buttonNonAcademic.setTextColor(Color.parseColor("#22333B"));
        } else {
            buttonAcademic.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            buttonAcademic.setTextColor(Color.parseColor("#22333B"));
            buttonNonAcademic.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#22333B")));
            buttonNonAcademic.setTextColor(Color.WHITE);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_task);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_task) {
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

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_task, null);
        builder.setView(view);

        EditText etTitle = view.findViewById(R.id.editTextTitle);
        EditText etDesc = view.findViewById(R.id.editTextDesc);
        TextInputEditText etDate = view.findViewById(R.id.editTextDate);
        TextInputEditText etTime = view.findViewById(R.id.editTextTime);

        Calendar now = Calendar.getInstance();
        String defaultDate = String.format("%04d-%02d-%02d",
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH) + 1,
                now.get(Calendar.DAY_OF_MONTH));
        String defaultTime = String.format("%02d:%02d",
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE));

        etDate.setText(defaultDate);
        etTime.setText(defaultTime);

        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(TaskActivity.this,
                    (view1, year, month, dayOfMonth) -> {
                        String dateStr = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        etDate.setText(dateStr);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        etTime.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new TimePickerDialog(TaskActivity.this,
                    (view12, hourOfDay, minute) -> {
                        String timeStr = String.format("%02d:%02d", hourOfDay, minute);
                        etTime.setText(timeStr);
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            ).show();
        });

        builder.setTitle("Tambah Tugas Baru")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    String time = etTime.getText().toString().trim();

                    if (title.isEmpty() || date.isEmpty() || time.isEmpty()) {
                        Toast.makeText(this, "Isi semua field wajib", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // ✅ OTOMATISASI KATEGORI
                    boolean isPriority = false;
                    String category = "Biasa";

                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        Date taskDate = sdf.parse(date);
                        Date today = new Date();

                        // Hitung selisih hari
                        long diff = taskDate.getTime() - today.getTime();
                        long diffDays = diff / (24 * 60 * 60 * 1000);

                        if (diffDays == 0) {
                            // Hari ini → prioritas
                            isPriority = true;
                        } else if (diffDays > 0 && diffDays <= 3) {
                            // Deadline dalam 3 hari
                            category = "Deadline";
                        }
                        // Jika > 3 hari → tetap "Biasa"
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    TaskEntity task = new TaskEntity(
                            title, desc, date, time, isAcademic, isPriority, category
                    );

                    viewModel.insertTask(task);
                    Toast.makeText(this, "Tugas disimpan!", Toast.LENGTH_SHORT).show();
                    loadTasks();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showEditTaskDialog(TaskEntity task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_task, null);
        builder.setView(view);

        EditText etTitle = view.findViewById(R.id.editTextTitle);
        EditText etDesc = view.findViewById(R.id.editTextDesc);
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
                    (view1, year, month, day) -> {
                        String dateStr = String.format("%04d-%02d-%02d", year, month + 1, day);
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
                    (view12, h, m) -> {
                        String timeStr = String.format("%02d:%02d", h, m);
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

                    // ✅ Update kategori otomatis berdasarkan tanggal baru
                    boolean isPriority = false;
                    String category = "Biasa";

                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        Date taskDate = sdf.parse(date);
                        Date today = new Date();
                        long diffDays = (taskDate.getTime() - today.getTime()) / (24 * 60 * 60 * 1000);

                        if (diffDays == 0) {
                            isPriority = true;
                        } else if (diffDays > 0 && diffDays <= 3) {
                            category = "Deadline";
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    task.setTitle(title);
                    task.setDescription(desc);
                    task.setDate(date);
                    task.setTime(time);
                    task.setPriority(isPriority);
                    task.setCategory(category);

                    viewModel.updateTask(task);
                    Toast.makeText(this, "Tugas diperbarui!", Toast.LENGTH_SHORT).show();
                    loadTasks();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}