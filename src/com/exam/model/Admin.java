package com.exam.model;

import java.io.Serial;

/**
 * Admin model class representing system administrators.
 * Inherits from User and overrides polymorphic methods.
 */
public class Admin extends User {
    @Serial
    private static final long serialVersionUID = 1L;

    private String department;

    public Admin(String username, String password, String fullName, String email, String department) {
        super(username, password, fullName, email, Role.ADMIN);
        this.department = (department != null && !department.isBlank()) ? department.trim() : "Administration";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getRoleDisplayName() {
        return "System Administrator";
    }

    @Override
    public void displayProfile() {
        System.out.println("┌─────────────────────────────────────────────────────────┐");
        System.out.println("│                   ADMINISTRATOR PROFILE                 │");
        System.out.println("├─────────────────────────────────────────────────────────┤");
        System.out.printf("│ Username       : %-38s │%n", username);
        System.out.printf("│ Full Name      : %-38s │%n", fullName);
        System.out.printf("│ Email          : %-38s │%n", email);
        System.out.printf("│ Department     : %-38s │%n", department);
        System.out.printf("│ Role           : %-38s │%n", getRoleDisplayName());
        System.out.printf("│ Registered On  : %-38s │%n", getFormattedRegistrationDate());
        System.out.println("└─────────────────────────────────────────────────────────┘");
    }
}
