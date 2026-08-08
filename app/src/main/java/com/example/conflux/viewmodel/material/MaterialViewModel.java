package com.example.conflux.viewmodel.material;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.conflux.model.FileEntity;
import com.example.conflux.model.FolderEntity;
import com.example.conflux.model.FolderWithCount;
import com.example.conflux.repository.MaterialRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MaterialViewModel extends AndroidViewModel {
    private MaterialRepository repository;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private MediatorLiveData<List<FolderWithCount>> foldersWithCounts = new MediatorLiveData<>();

    public MaterialViewModel(@NonNull Application application) {
        super(application);
        repository = new MaterialRepository(application);
        observeFolders();
    }

    // === METHOD BARU YANG DIBUTUHKAN ===

    // Untuk FolderDetailActivity: Ambil file berdasarkan folder
    public LiveData<List<FileEntity>> getFilesByFolder(int folderId) {
        return repository.getFilesByFolder(folderId);
    }

    // Untuk FolderDetailActivity: Tambah file baru
    public void insertFile(FileEntity file) {
        repository.insertFile(file);
    }

    // Untuk FolderDetailActivity: Perbarui file yang ada
    public void updateFile(FileEntity file) {
        repository.updateFile(file);
    }

    // Untuk FolderDetailActivity: Hapus file
    public void deleteFile(FileEntity file) {
        repository.deleteFile(file);
    }

    // Untuk MaterialActivity: Tambah folder
    public void insertFolder(FolderEntity folder) {
        repository.insertFolder(folder);
    }

    // Untuk MaterialActivity: Perbarui folder
    public void updateFolder(FolderEntity folder) {
        repository.updateFolder(folder);
    }

    // Untuk MaterialActivity: Hapus folder
    public void deleteFolder(FolderEntity folder) {
        repository.deleteFolder(folder);
    }

    // === METODE UNTUK FOLDER + COUNT (SUDAH ADA) ===
    private void observeFolders() {
        LiveData<List<FolderEntity>> folders = repository.getAllFolders();
        foldersWithCounts.addSource(folders, folderList -> {
            if (folderList == null || folderList.isEmpty()) {
                foldersWithCounts.setValue(new ArrayList<>());
                return;
            }

            executor.execute(() -> {
                List<FolderWithCount> result = new ArrayList<>();
                for (FolderEntity folder : folderList) {
                    int count = repository.getFileCount(folder.getId());
                    result.add(new FolderWithCount(folder, count));
                }
                foldersWithCounts.postValue(result);
            });
        });
    }

    public LiveData<List<FolderWithCount>> getFoldersWithCounts() {
        return foldersWithCounts;
    }
}