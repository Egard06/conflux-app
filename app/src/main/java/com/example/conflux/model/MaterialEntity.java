package com.example.conflux.model;

public class MaterialEntity {
    private String title;
    private String description;
    private String category; // misal: "Matematika", "Bahasa Inggris"

    public MaterialEntity(String title, String description, String category) {
        this.title = title;
        this.description = description;
        this.category = category;
    }

    // Getters
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
}