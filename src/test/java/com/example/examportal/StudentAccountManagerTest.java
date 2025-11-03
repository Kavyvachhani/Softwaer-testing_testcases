package com.example.examportal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentAccountManagerTest {

    private StudentAccountManager accountManager;

    @BeforeEach
    void setUp() {
        accountManager = new StudentAccountManager();
    }

    @Test
    void testRegisterValidStudent() {
        assertTrue(accountManager.register("student1", "password123"));
    }

    @Test
    void testRegisterDuplicateStudent() {
        accountManager.register("student1", "password123");
        assertFalse(accountManager.register("student1", "newpassword"));
    }

    @Test
    void testRegisterInvalidStudentId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountManager.register("", "password123");
        });
        assertEquals("Invalid student ID or password", exception.getMessage());
    }

    @Test
    void testRegisterInvalidPassword() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountManager.register("student2", "");
        });
        assertEquals("Invalid student ID or password", exception.getMessage());
    }

    @Test
    void testAuthenticateValidCredentials() {
        accountManager.register("student1", "password123");
        assertTrue(accountManager.authenticate("student1", "password123"));
    }

    @Test
    void testAuthenticateInvalidCredentials() {
        accountManager.register("student1", "password123");
        assertFalse(accountManager.authenticate("student1", "wrongpassword"));
    }

    @Test
    void testSetStatusValid() {
        accountManager.register("student1", "password123");
        accountManager.setStatus("student1", false);
        assertFalse(accountManager.isActive("student1"));
    }

    @Test
    void testSetStatusInvalidStudent() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            accountManager.setStatus("nonexistent_student", false);
        });
        assertEquals("Student not found", exception.getMessage());
    }

    @Test
    void testIsActive() {
        accountManager.register("student1", "password123");
        assertTrue(accountManager.isActive("student1"));
    }
}


