package com.example.conflux.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.conflux.model.TaskEntity;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    void insert(TaskEntity task);

    @Update
    void update(TaskEntity task);

    @Delete
    void delete(TaskEntity task);

    // Semua tugas berdasarkan tipe
    @Query("SELECT * FROM tasks WHERE isAcademic = :isAcademic ORDER BY date ASC, time ASC")
    LiveData<List<TaskEntity>> getAllTasksByType(boolean isAcademic);

    // Deadline umum (untuk Home)
    @Query("SELECT * FROM tasks WHERE category = 'Deadline' AND date >= date('now') ORDER BY date ASC LIMIT 2")
    LiveData<List<TaskEntity>> getUpcomingDeadlines();

    // Agenda hari ini (untuk Home)
    @Query("SELECT * FROM tasks WHERE date = date('now') ORDER BY time ASC")
    LiveData<List<TaskEntity>> getTodayAgenda();

    // Prioritas hari ini (untuk Home)
    @Query("SELECT * FROM tasks WHERE isPriority = 1 AND date = date('now') ORDER BY time ASC")
    LiveData<List<TaskEntity>> getTodayPriorities();

    // ✅ PERBAIKAN: Deadline terdekat (maks 3 hari ke depan)
    @Query("SELECT * FROM tasks WHERE isAcademic = :isAcademic AND category = 'Deadline' AND date >= date('now') AND date <= date('now', '+3 days') ORDER BY date ASC")
    LiveData<List<TaskEntity>> getDeadlinesByType(boolean isAcademic);

    // ✅ PERBAIKAN: Prioritas hari ini (hanya jika hari ini)
    @Query("SELECT * FROM tasks WHERE isAcademic = :isAcademic AND isPriority = 1 AND date = date('now') ORDER BY time ASC")
    LiveData<List<TaskEntity>> getPrioritiesByType(boolean isAcademic);

    // ✅ Ganti menjadi: ambil SEMUA tugas yang bukan prioritas hari ini
    @Query("SELECT * FROM tasks WHERE isAcademic = :isAcademic AND NOT (isPriority = 1 AND date = date('now')) ORDER BY date ASC")
    LiveData<List<TaskEntity>> getOthersByType(boolean isAcademic);

    // Untuk Worker Notifikasi
    @Query("SELECT * FROM tasks")
    List<TaskEntity> getAllTasksSync();

    // Agenda lain hari ini (untuk Home)
    @Query("SELECT * FROM tasks WHERE date = date('now') AND category != 'Deadline' AND isPriority = 0 ORDER BY time ASC")
    LiveData<List<TaskEntity>> getOtherAgendaToday();

    // Akademik deadline (3 hari)
    @Query("SELECT * FROM tasks WHERE isAcademic = 1 AND category = 'Deadline' AND date >= date('now') AND date <= date('now', '+3 days') ORDER BY date ASC")
    LiveData<List<TaskEntity>> getUpcomingAcademicDeadlines();

    // Non-akademik mendatang
    @Query("SELECT * FROM tasks WHERE isAcademic = 0 AND date > date('now') ORDER BY date ASC LIMIT 5")
    LiveData<List<TaskEntity>> getUpcomingNonAcademicTasks();

    // Semua deadline
    @Query("SELECT * FROM tasks WHERE category = 'Deadline'")
    LiveData<List<TaskEntity>> getAllDeadlines();

    // Tugas mendatang (untuk Home)
    @Query("SELECT * FROM tasks WHERE date > date('now') ORDER BY date ASC LIMIT 5")
    LiveData<List<TaskEntity>> getUpcomingTasks();

    @Query("SELECT * FROM tasks WHERE isAcademic = 0 AND date >= date('now') ORDER BY date ASC")
    LiveData<List<TaskEntity>> getNonAcademicAgenda();

    @Query("SELECT * FROM tasks WHERE date < date('now')")
    List<TaskEntity> getExpiredTasks();

    @Query("SELECT * FROM tasks WHERE date = date('now', '+1 day') ORDER BY time ASC")
    LiveData<List<TaskEntity>> getTomorrowAgenda();
}