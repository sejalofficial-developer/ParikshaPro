package com.exam.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Abstract base class representing a user in the Online Examination System.
 * Demonstrates OOP Encapsulation and Inheritance.
 */
public abstract class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    protected String username;
    protected String password;
    protected String fullName;
    protected String email;
    protected Role role;
    protected LocalDateTime registeredAt;

    public User(String username, String password, String fullName, String email, Role role) {
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
        setEmail(email);
        this.role = Objects.requireNonNull(role, "Role cannot be null");
        this.registeredAt = LocalDateTime.now();
    }

    // Abstract methods demonstrating Polymorphism
    public abstract String getRoleDisplayName();
    public abstract void displayProfile();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        this.username = username.trim().toLowerCase();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters long");
        }
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        this.email = email.trim();
    }

    public Role getRole() {
        return role;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public String getFormattedRegistrationDate() {
        if (registeredAt == null) return "N/A";
        return registeredAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }
}
