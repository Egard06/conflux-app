package com.example.conflux.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.conflux.model.FileEntity;
import com.example.conflux.model.FolderEntity;
import com.example.conflux.model.TaskEntity;
import com.example.conflux.model.UserEntity;

@Database(entities = {TaskEntity.class, UserEntity.class, FolderEntity.class, FileEntity.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract TaskDao taskDao();
    public abstract UserDao userDao();
    public abstract FolderDao folderDao();
    public abstract FileDao fileDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "conflux_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}