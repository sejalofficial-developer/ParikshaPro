package com.exam.repository;

import com.exam.model.Admin;
import com.exam.model.Student;
import com.exam.model.User;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Data access repository for Users, backed by Java Serialization.
 */
public class UserRepository {
    private static final String FILE_NAME = "users.ser";
    private final StorageManager storageManager;
    private final Map<String, User> users = new ConcurrentHashMap<>();

    public UserRepository(StorageManager storageManager) {
        this.storageManager = storageManager;
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        Serializable loaded = storageManager.loadFromFile(FILE_NAME);
        if (loaded instanceof Map<?, ?> loadedMap) {
            loadedMap.forEach((k, v) -> {
                if (k instanceof String username && v instanceof User user) {
                    users.put(username.toLowerCase(), user);
                }
            });
        }

        // Seed default records if empty
        if (users.isEmpty()) {
            seedDefaultUsers();
        }
    }

    private void seedDefaultUsers() {
        // Default administrator
        Admin defaultAdmin = new Admin("admin", "admin123", "System Administrator", "admin@exam.com", "IT & Academic Affairs");
        users.put(defaultAdmin.getUsername(), defaultAdmin);

        // Default students
        Student student1 = new Student("student1", "student123", "John Doe", "john.doe@university.edu", "STU-2026-101", "Computer Science");
        Student student2 = new Student("student2", "student123", "Sarah Connor", "sarah.c@university.edu", "STU-2026-102", "Information Technology");
        users.put(student1.getUsername(), student1);
        users.put(student2.getUsername(), student2);

        persist();
    }

    public synchronized void persist() {
        storageManager.saveToFile(FILE_NAME, new HashMap<>(users));
    }

    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        return Optional.ofNullable(users.get(username.trim().toLowerCase()));
    }

    public boolean existsByUsername(String username) {
        if (username == null) return false;
        return users.containsKey(username.trim().toLowerCase());
    }

    public boolean existsByStudentId(String studentId) {
        if (studentId == null) return false;
        String normalizedId = studentId.trim().toUpperCase();
        return users.values().stream()
                .filter(u -> u instanceof Student)
                .map(u -> ((Student) u).getStudentId())
                .anyMatch(normalizedId::equalsIgnoreCase);
    }

    public synchronized void saveUser(User user) {
        users.put(user.getUsername().toLowerCase(), user);
        persist();
    }

    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    public List<Student> findAllStudents() {
        return users.values().stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .sorted(Comparator.comparing(Student::getStudentId))
                .collect(Collectors.toList());
    }

    public List<Admin> findAllAdmins() {
        return users.values().stream()
                .filter(u -> u instanceof Admin)
                .map(u -> (Admin) u)
                .collect(Collectors.toList());
    }
}
