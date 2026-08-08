package com.example.conflux.view.material;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.conflux.model.FolderEntity;
import com.example.conflux.model.FolderWithCount;
import com.example.conflux.view.focus.FocusActivity;
import com.example.conflux.view.home.HomeActivity;
import com.example.conflux.view.task.TaskActivity;
import com.example.conflux.viewmodel.material.MaterialViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.conflux.view.profile.ProfileActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MaterialActivity extends AppCompatActivity {

    private MaterialViewModel viewModel;
    private FolderAdapter adapter;
    private EditText editTextSearch;
    private FloatingActionButton fabAddFolder;
    private List<FolderEntity> allFolders = new ArrayList<>();
    private Map<Integer, Integer> allFileCounts = new HashMap<>();
    private List<FolderWithCount> allFoldersWithCounts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_material);

        initViews();
        setupViewModel();
        setupSearch();
        setupBottomNavigation();
        setupFab();
    }

    private void initViews() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewFolders);
        editTextSearch = findViewById(R.id.editTextSearchMaterial);
        fabAddFolder = findViewById(R.id.fabAddFolder);

        adapter = new FolderAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        adapter.setOnFolderClickListener(new FolderAdapter.OnFolderClickListener() {
            @Override
            public void onFolderClick(FolderEntity folder) {
                Intent intent = new Intent(MaterialActivity.this, FolderDetailActivity.class);
                intent.putExtra("folder_id", folder.getId());
                startActivity(intent);
            }

            @Override
            public void onEditClick(FolderEntity folder) {
                showEditFolderDialog(folder);
            }

            @Override
            public void onDeleteClick(FolderEntity folder) {
                showDeleteFolderDialog(folder);
            }
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MaterialViewModel.class);

        viewModel.getFoldersWithCounts().observe(this, foldersWithCounts -> {
            // Simpan untuk keperluan filter
            allFoldersWithCounts = new ArrayList<>(foldersWithCounts);
            applyFilter(""); // Tampilkan semua data
        });
    }

    private void setupSearch() {
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase().trim();
                applyFilter(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFilter(String query) {
        if (query.isEmpty()) {
            adapter.setFolderWithCounts(allFoldersWithCounts);
        } else {
            List<FolderWithCount> filtered = allFoldersWithCounts.stream()
                    .filter(item -> item.getFolder().getName().toLowerCase().contains(query))
                    .collect(Collectors.toList());
            adapter.setFolderWithCounts(filtered);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_material);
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
                startActivity(new Intent(this, FocusActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_material) {
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void setupFab() {
        fabAddFolder.setOnClickListener(v -> showAddFolderDialog());
    }

    private void showAddFolderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_folder, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.editTextFolderName);
        EditText etDesc = view.findViewById(R.id.editTextFolderDesc);

        builder.setTitle("Tambah Folder Baru")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Nama folder wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FolderEntity folder = new FolderEntity(name, desc);
                    viewModel.insertFolder(folder);
                    Toast.makeText(this, "Folder ditambahkan!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showEditFolderDialog(FolderEntity folder) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_folder, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.editTextFolderName);
        EditText etDesc = view.findViewById(R.id.editTextFolderDesc);

        etName.setText(folder.getName());
        etDesc.setText(folder.getDescription());

        builder.setTitle("Edit Folder")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Nama folder wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    folder.setName(name);
                    folder.setDescription(desc);
                    viewModel.updateFolder(folder); // Gunakan update, bukan insert
                    Toast.makeText(this, "Folder diperbarui!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showDeleteFolderDialog(FolderEntity folder) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Folder?")
                .setMessage("Semua file di dalam folder ini juga akan dihapus.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    viewModel.deleteFolder(folder);
                    Toast.makeText(this, "Folder dihapus!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}