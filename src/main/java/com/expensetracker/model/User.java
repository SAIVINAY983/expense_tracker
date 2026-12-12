package com.expensetracker.model;

import java.sql.Timestamp;

/**
 * Domain model representing a registered user in the Personal Expense Tracker.
 */
public class User {

    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private Timestamp createdAt;

    public User() {
    }

    public User(int id, String fullName, String email, String passwordHash, Timestamp createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        // Never include passwordHash in toString()
        return "User{id=" + id + ", fullName='" + fullName + "', email='" + email + "'}";
    }
}
