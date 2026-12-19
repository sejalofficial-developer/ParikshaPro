package com.exam.service;

import com.exam.exception.InvalidCredentialsException;
import com.exam.exception.UserAlreadyExistsException;
import com.exam.model.Admin;
import com.exam.model.Student;
import com.exam.model.User;
import com.exam.repository.UserRepository;

import java.util.Optional;

/**
 * Service handling authentication, registration, and credential security.
 */
public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticates a user with username and password.
     */
    public User login(String username, String password) throws InvalidCredentialsException {
        if (username == null || password == null) {
            throw new InvalidCredentialsException("Username and password must not be empty.");
        }

        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            throw new InvalidCredentialsException("User '" + username + "' not found.");
        }

        User user = optionalUser.get();
        if (!user.getPassword().equals(password)) {
            throw new InvalidCredentialsException("Invalid password. Please check your credentials.");
        }

        return user;
    }

    /**
     * Registers a new student candidate.
     */
    public void registerStudent(Student student) throws UserAlreadyExistsException {
        if (userRepository.existsByUsername(student.getUsername())) {
            throw new UserAlreadyExistsException("Username '" + student.getUsername() + "' is already registered.");
        }
        if (userRepository.existsByStudentId(student.getStudentId())) {
            throw new UserAlreadyExistsException("Student ID / Roll No '" + student.getStudentId() + "' is already registered.");
        }
        userRepository.saveUser(student);
    }

    /**
     * Registers a new administrator (typically invoked by existing admin).
     */
    public void registerAdmin(Admin admin) throws UserAlreadyExistsException {
        if (userRepository.existsByUsername(admin.getUsername())) {
            throw new UserAlreadyExistsException("Admin username '" + admin.getUsername() + "' is already registered.");
        }
        userRepository.saveUser(admin);
    }

    /**
     * Updates user password after validating existing credentials.
     */
    public void updatePassword(String username, String oldPassword, String newPassword) throws InvalidCredentialsException {
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if (optionalUser.isEmpty()) {
            throw new InvalidCredentialsException("User not found.");
        }

        User user = optionalUser.get();
        if (!user.getPassword().equals(oldPassword)) {
            throw new InvalidCredentialsException("Current password does not match.");
        }

        user.setPassword(newPassword);
        userRepository.saveUser(user);
    }
}
