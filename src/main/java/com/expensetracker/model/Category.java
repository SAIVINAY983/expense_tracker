package com.expensetracker.model;

import java.sql.Timestamp;

/**
 * Domain model representing an income or expense category.
 * userId is null for system-wide predefined categories.
 */
public class Category {

    private int id;
    private Integer userId;
    private String categoryName;
    private String transactionType; // "INCOME" or "EXPENSE"
    private Timestamp createdAt;

    public Category() {
    }

    public Category(int id, Integer userId, String categoryName, String transactionType) {
        this.id = id;
        this.userId = userId;
        this.categoryName = categoryName;
        this.transactionType = transactionType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
