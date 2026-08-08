package com.example.conflux.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String description;
    private String date; // format: yyyy-MM-dd
    private String time; // format: HH:mm
    private boolean isAcademic;
    private boolean isPriority;
    private String category; // optional: "Deadline", "Agenda", etc.

    public TaskEntity() {}

    public TaskEntity(String title, String description, String date, String time,
                      boolean isAcademic, boolean isPriority, String category) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.isAcademic = isAcademic;
        this.isPriority = isPriority;
        this.category = category;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public boolean isAcademic() { return isAcademic; }
    public void setAcademic(boolean academic) { isAcademic = academic; }

    public boolean isPriority() { return isPriority; }
    public void setPriority(boolean priority) { isPriority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}