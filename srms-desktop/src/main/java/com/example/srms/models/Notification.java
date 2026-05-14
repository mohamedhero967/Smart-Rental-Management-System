package com.example.srms.models;

public class Notification {
    private int id;
    private String message;
    private String createdAt;

    // Constructor
    public Notification(int id, String message, String createdAt) {
        this.id = id;
        this.message = message;
        this.createdAt = createdAt;
    }

    // Getters - مهمة جداً عشان الجدول يقدر يقرأ البيانات
    public int getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // Setters (اختياري)
    public void setId(int id) { this.id = id; }
    public void setMessage(String message) { this.message = message; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}