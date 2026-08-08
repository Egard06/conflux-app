package com.example.conflux.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "files",
        foreignKeys = @ForeignKey(
                entity = FolderEntity.class,
                parentColumns = "id",
                childColumns = "folderId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("folderId")}
)
public class FileEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int folderId; // referensi ke folder
    private String title;
    private String content; // isi teks (untuk memo)
    private String filePath; // path file eksternal (PDF, JPG, dll)
    private String fileType; // "text" atau "file"
    private long createdAt;

    public FileEntity() {}

    public FileEntity(int folderId, String title, String content, String filePath, String fileType, long createdAt) {
        this.folderId = folderId;
        this.title = title;
        this.content = content;
        this.filePath = filePath;
        this.fileType = fileType;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFolderId() { return folderId; }
    public void setFolderId(int folderId) { this.folderId = folderId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}