package com.example.conflux.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.conflux.model.FolderEntity;
import java.util.List;

@Dao
public interface FolderDao {
    @Insert
    void insert(FolderEntity folder);

    @Update
    void update(FolderEntity folder);

    @Delete
    void delete(FolderEntity folder);

    @Query("SELECT * FROM folders ORDER BY name ASC")
    LiveData<List<FolderEntity>> getAllFolders();

    @Query("SELECT * FROM folders WHERE id = :id LIMIT 1")
    FolderEntity getFolderById(int id);
}