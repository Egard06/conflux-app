package com.example.conflux.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.conflux.database.AppDatabase;
import com.example.conflux.model.FolderEntity;
import com.example.conflux.model.FileEntity;
import java.util.List;

public class MaterialRepository {
    private AppDatabase database;

    public MaterialRepository(Application application) {
        database = AppDatabase.getDatabase(application);
    }

    public LiveData<List<FolderEntity>> getAllFolders() {
        return database.folderDao().getAllFolders();
    }

    public void insertFolder(FolderEntity folder) {
        new Thread(() -> database.folderDao().insert(folder)).start();
    }

    public void deleteFolder(FolderEntity folder) {
        new Thread(() -> database.folderDao().delete(folder)).start();
    }

    public LiveData<List<FileEntity>> getFilesByFolder(int folderId) {
        return database.fileDao().getFilesByFolder(folderId);
    }

    public void insertFile(FileEntity file) {
        new Thread(() -> database.fileDao().insert(file)).start();
    }

    public void deleteFile(FileEntity file) {
        new Thread(() -> database.fileDao().delete(file)).start();
    }

    public int getFileCount(int folderId) {
        return database.fileDao().getFileCount(folderId);
    }

    public FolderEntity getFolderById(int id) {
        return database.folderDao().getFolderById(id);
    }

    public void updateFile(FileEntity file) {
        new Thread(() -> database.fileDao().update(file)).start();
    }

    public void updateFolder(FolderEntity folder) {
        new Thread(() -> database.folderDao().update(folder)).start();
    }
}