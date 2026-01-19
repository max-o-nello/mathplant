package com.example.mathplant;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "username")
    public String username;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "password")
    public String password;

    @ColumnInfo(name = "registration_date")
    public long registrationDate;

    @ColumnInfo(name = "current_level")
    public String currentLevel;

    @ColumnInfo(name = "score")
    public int score;

    public User() {
        this.username = "";
        this.email = "";
        this.password = "";
        this.currentLevel = "beginner";
        this.score = 0;
        this.registrationDate = System.currentTimeMillis();
    }

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.currentLevel = "beginner";
        this.score = 0;
        this.registrationDate = System.currentTimeMillis();
    }
}