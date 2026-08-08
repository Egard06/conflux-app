package com.example.conflux.view.profile;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.conflux.R;
import com.example.conflux.model.UserEntity;
import com.example.conflux.utils.ImageUtils;
import com.example.conflux.utils.SessionManager;
import com.example.conflux.view.focus.FocusActivity;
import com.example.conflux.view.home.HomeActivity;
import com.example.conflux.view.login.LoginActivity;
import com.example.conflux.view.material.MaterialActivity;
import com.example.conflux.view.task.TaskActivity;
import com.example.conflux.viewmodel.profile.ProfileViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.io.IOException;

public class ProfileActivity extends AppCompatActivity {

    private ProfileViewModel viewModel;
    private ImageView imageViewProfile;
    private TextView nameView, majorView, semesterView, sesiView, jamView, materiView;
    private static final int PICK_IMAGE_REQUEST = 1;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();
        setupViewModel();
        setupBottomNavigation();
        setupClickListeners();
    }

    private void initViews() {
        imageViewProfile = findViewById(R.id.imageViewProfilePic);
        nameView = findViewById(R.id.textViewProfileName);
        majorView = findViewById(R.id.textViewProfileMajor);
        semesterView = findViewById(R.id.textViewProfileSemester);
        sesiView = findViewById(R.id.textViewSesi);
        jamView = findViewById(R.id.textViewJam);
        materiView = findViewById(R.id.textViewMateri);
    }

    private void setupViewModel() {
        SessionManager session = new SessionManager(this);
        currentUserId = session.getUserId();
        if (currentUserId == -1) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        viewModel.getCurrentUser(currentUserId).observe(this, user -> {
            if (user != null) {
                nameView.setText(user.getName());
                majorView.setText(user.getMajor());
                semesterView.setText("Semester " + user.getSemester());

                // Load foto profil
                if (user.getProfileImageUri() != null && !user.getProfileImageUri().isEmpty()) {
                    Glide.with(this)
                            .load(user.getProfileImageUri())
                            .into(imageViewProfile);
                }

                // Hitung statistik
                calculateStatistics();
            }
        });
    }

    private void calculateStatistics() {
        // Sementara hardcode
        sesiView.setText("20 SESI");
        jamView.setText("28 JAM");
        materiView.setText("21 SKS"); // ganti dengan jumlah folder + file
    }

    private void setupClickListeners() {
        // Ganti foto
        findViewById(R.id.buttonChangePhoto).setOnClickListener(v -> openImagePicker());

        // Akun → edit nama & foto
        findViewById(R.id.layoutAkun).setOnClickListener(v -> showEditAccountDialog());

        // Log Out
        findViewById(R.id.layoutLogout).setOnClickListener(v -> logout());

        // Sementara nonaktifkan Pengaturan & Bantuan
        findViewById(R.id.layoutPengaturan).setVisibility(View.GONE);
        findViewById(R.id.layoutBantuan).setVisibility(View.GONE);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                String fileName = ImageUtils.getFileNameFromUri(this, imageUri);
                String imagePath = ImageUtils.saveImageToInternalStorage(this, bitmap, fileName);

                if (imagePath != null) {
                    // Update user entity
                    viewModel.getCurrentUser(currentUserId).observe(this, user -> {
                        if (user != null) {
                            user.setProfileImageUri(imagePath);
                            viewModel.updateUserInfo(user);
                            Glide.with(this).load(imagePath).into(imageViewProfile);
                            Toast.makeText(this, "Foto profil diperbarui!", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showEditAccountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_edit_account, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.editTextName);
        EditText etMajor = view.findViewById(R.id.editTextMajor);
        EditText etSemester = view.findViewById(R.id.editTextSemester);

        viewModel.getCurrentUser(currentUserId).observe(this, user -> {
            if (user != null) {
                etName.setText(user.getName());
                etMajor.setText(user.getMajor());
                etSemester.setText(String.valueOf(user.getSemester()));
            }
        });

        builder.setTitle("Edit Akun")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String major = etMajor.getText().toString().trim();
                    String semesterStr = etSemester.getText().toString().trim();

                    if (name.isEmpty() || major.isEmpty() || semesterStr.isEmpty()) {
                        Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int semester = Integer.parseInt(semesterStr);
                    viewModel.getCurrentUser(currentUserId).observe(this, user -> {
                        if (user != null) {
                            user.setName(name);
                            user.setMajor(major);
                            user.setSemester(semester);
                            viewModel.updateUserInfo(user);
                            Toast.makeText(this, "Akun diperbarui!", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void logout() {
        SessionManager session = new SessionManager(this);
        session.logout();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);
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
                startActivity(new Intent(this, MaterialActivity.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }
}