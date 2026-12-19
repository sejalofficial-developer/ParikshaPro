package com.exam.model;

import java.io.Serial;

/**
 * Student model class representing exam candidates.
 * Inherits from User and overrides polymorphic methods.
 */
public class Student extends User {
    @Serial
    private static final long serialVersionUID = 1L;

    private String studentId;
    private String major;

    public Student(String username, String password, String fullName, String email, String studentId, String major) {
        super(username, password, fullName, email, Role.STUDENT);
        setStudentId(studentId);
        setMajor(major);
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        this.studentId = studentId.trim().toUpperCase();
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = (major != null && !major.isBlank()) ? major.trim() : "General Studies";
    }

    @Override
    public String getRoleDisplayName() {
        return "Student Candidate";
    }

    @Override
    public void displayProfile() {
        System.out.println("┌─────────────────────────────────────────────────────────┐");
        System.out.println("│                     STUDENT PROFILE                     │");
        System.out.println("├─────────────────────────────────────────────────────────┤");
        System.out.printf("│ Student ID / Roll: %-36s │%n", studentId);
        System.out.printf("│ Username         : %-36s │%n", username);
        System.out.printf("│ Full Name        : %-36s │%n", fullName);
        System.out.printf("│ Email            : %-36s │%n", email);
        System.out.printf("│ Major / Stream   : %-36s │%n", major);
        System.out.printf("│ Role             : %-36s │%n", getRoleDisplayName());
        System.out.printf("│ Registered On    : %-36s │%n", getFormattedRegistrationDate());
        System.out.println("└─────────────────────────────────────────────────────────┘");
    }
}
