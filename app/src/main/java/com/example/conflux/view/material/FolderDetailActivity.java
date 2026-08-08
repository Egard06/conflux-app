package com.example.conflux.view.material;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.conflux.R;
import com.example.conflux.database.AppDatabase;
import com.example.conflux.model.FileEntity;
import com.example.conflux.model.FolderEntity;
import com.example.conflux.viewmodel.material.MaterialViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.net.Uri;
import com.example.conflux.utils.FileUtils;

import java.io.File;

public class FolderDetailActivity extends AppCompatActivity {

    private MaterialViewModel viewModel;
    private int folderId;
    private FolderEntity currentFolder;
    private FileAdapter adapter;
    private static final int PICK_FILE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_detail);

        folderId = getIntent().getIntExtra("folder_id", -1);
        if (folderId == -1) {
            finish();
            return;
        }

        initViews();
        setupViewModel();
        setupFab();
    }

    private void initViews() {
        RecyclerView recyclerView = findViewById(R.id.recyclerViewFiles);
        TextView textViewFolderName = findViewById(R.id.textViewFolderName);
        ImageView imageViewBack = findViewById(R.id.imageViewBack); // Ganti Button → ImageView

        adapter = new FileAdapter();
        adapter.setOnFileClickListener(new FileAdapter.OnFileClickListener() {
            @Override
            public void onFileClick(FileEntity file) {
                if (file.getFileType().equals("text")) {
                    // Buka file teks untuk lihat/edit
                    showViewTextFileDialog(file);
                } else {
                    // Buka file eksternal (PDF, JPG, dll)
                    openExternalFile(file.getFilePath());
                }
            }

            @Override
            public void onEditClick(FileEntity file) {
                showEditTextFileDialog(file);
            }

            @Override
            public void onDeleteClick(FileEntity file) {
                showDeleteFileDialog(file);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        imageViewBack.setOnClickListener(v -> finish()); // Tetap bisa diklik

        // Ambil folder dari database
        AppDatabase db = AppDatabase.getDatabase(this);
        new Thread(() -> {
            FolderEntity folder = db.folderDao().getFolderById(folderId);
            runOnUiThread(() -> {
                if (folder != null) {
                    currentFolder = folder;
                    textViewFolderName.setText(folder.getName());
                }
            });
        }).start();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MaterialViewModel.class);

        viewModel.getFilesByFolder(folderId).observe(this, files -> {
            adapter.setFiles(files);
        });
    }

    private void setupFab() {
        FloatingActionButton fabAddFile = findViewById(R.id.fabAddFile);
        fabAddFile.setOnClickListener(v -> showAddFileDialog());
    }

    private void showAddFileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        CharSequence[] options = {"File Teks", "Upload File"};
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                showAddTextFileDialog();
            } else if (which == 1) {
                openFilePicker();
            }
        });
        builder.show();
    }

    private void showAddTextFileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_file, null);
        builder.setView(view);

        EditText etTitle = view.findViewById(R.id.editTextFileTitle);
        EditText etContent = view.findViewById(R.id.editTextFileContent);

        builder.setTitle("Tambah File Teks")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Judul file wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FileEntity file = new FileEntity(
                            folderId,
                            title,
                            content,
                            "",
                            "text",
                            System.currentTimeMillis()
                    );
                    viewModel.insertFile(file);
                    Toast.makeText(this, "File teks ditambahkan!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*"); // semua jenis file
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Pilih file"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String fileName = getFileName(uri);
            String filePath = FileUtils.saveFileFromUri(this, uri, fileName);

            if (filePath != null) {
                FileEntity file = new FileEntity(
                        folderId,
                        fileName,
                        "",
                        filePath,
                        "file",
                        System.currentTimeMillis()
                );
                viewModel.insertFile(file);
                Toast.makeText(this, "File diunggah!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal mengunggah file", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getFileName(Uri uri) {
        String result = uri.getPath();
        if (result != null) {
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result != null ? result : "file_unggahan";
    }

    private void showViewTextFileDialog(FileEntity file) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(file.getTitle())
                .setMessage(file.getContent())
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void showEditTextFileDialog(FileEntity file) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_file, null);
        builder.setView(view);

        EditText etTitle = view.findViewById(R.id.editTextFileTitle);
        EditText etContent = view.findViewById(R.id.editTextFileContent);

        etTitle.setText(file.getTitle());
        etContent.setText(file.getContent());

        builder.setTitle("Edit File Teks")
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Judul file wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    file.setTitle(title);
                    file.setContent(content);
                    viewModel.updateFile(file); // update
                    Toast.makeText(this, "File diperbarui!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showDeleteFileDialog(FileEntity file) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus File?")
                .setMessage("File ini akan dihapus permanen.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    viewModel.deleteFile(file);
                    Toast.makeText(this, "File dihapus!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void openExternalFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            Toast.makeText(this, "File tidak ditemukan", Toast.LENGTH_SHORT).show();
            return;
        }

        String mimeType = getMimeType(file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.fromFile(file), mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show();
        }
    }

    private String getMimeType(File file) {
        String extension = "";
        int i = file.getName().lastIndexOf('.');
        if (i > 0) {
            extension = file.getName().substring(i+1).toLowerCase();
        }

        switch (extension) {
            case "pdf": return "application/pdf";
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "doc": case "docx": return "application/msword";
            case "txt": return "text/plain";
            default: return "*/*";
        }
    }
}