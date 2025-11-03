package com.example.examportal;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class StudentAccountManager {
    private final Map<String, String> credentials = new HashMap<>();
    private final Map<String, Boolean> activeStatus = new HashMap<>();

    /** Register a new student; returns false if the student ID already exists */
    public synchronized boolean register(String studentId, String password) {
        if (studentId == null || studentId.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid student ID or password");
        }

        if (credentials.containsKey(studentId)) {
            return false; // Student ID already exists
        }

        credentials.put(studentId, password);
        activeStatus.put(studentId, true); // Newly registered students are active by default
        return true;
    }

    /** Authenticate a student by ID and password */
    public boolean authenticate(String studentId, String password) {
        if (studentId == null || password == null) {
            return false;
        }
        return password.equals(credentials.get(studentId));
    }

    /** Set the active status of a student account */
    public void setStatus(String studentId, boolean isActive) {
        if (!credentials.containsKey(studentId)) {
            throw new IllegalArgumentException("Student not found");
        }
        activeStatus.put(studentId, isActive);
    }

    /** Check if a student account is active */
    public boolean isActive(String studentId) {
        return activeStatus.getOrDefault(studentId, false);
    }

    /** Get the password for a student (optional) */
    public Optional<String> getPassword(String studentId) {
        return Optional.ofNullable(credentials.get(studentId));
    }
}
