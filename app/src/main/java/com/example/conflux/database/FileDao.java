package com.example.conflux.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.conflux.model.FileEntity;
import java.util.List;

@Dao
public interface FileDao {
    @Insert
    void insert(FileEntity file);

    @Update
    void update(FileEntity file);

    @Delete
    void delete(FileEntity file);

    @Query("SELECT * FROM files WHERE folderId = :folderId ORDER BY createdAt DESC")
    LiveData<List<FileEntity>> getFilesByFolder(int folderId);

    @Query("SELECT COUNT(*) FROM files WHERE folderId = :folderId")
    int getFileCount(int folderId);

    @Query("SELECT * FROM files WHERE id = :id LIMIT 1")
    FileEntity getFileById(int id);
}