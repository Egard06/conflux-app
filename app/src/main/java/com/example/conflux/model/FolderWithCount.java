package com.example.conflux.model;

public class FolderWithCount {
    private FolderEntity folder;
    private int fileCount;

    public FolderWithCount(FolderEntity folder, int fileCount) {
        this.folder = folder;
        this.fileCount = fileCount;
    }

    public FolderEntity getFolder() { return folder; }
    public int getFileCount() { return fileCount; }
}