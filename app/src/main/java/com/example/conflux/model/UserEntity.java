package com.example.conflux.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String username;
    private String password;
    private String name;
    private String major;
    private int semester;
    private String profileImageUri; // path atau URL gambar

    public UserEntity() {}

    public UserEntity(String username, String password, String name, String major, int semester, String profileImageUri) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.major = major;
        this.semester = semester;
        this.profileImageUri = profileImageUri;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public String getProfileImageUri() { return profileImageUri; }
    public void setProfileImageUri(String profileImageUri) { this.profileImageUri = profileImageUri; }
}