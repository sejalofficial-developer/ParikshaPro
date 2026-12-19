package com.exam.service;

import com.exam.model.ExamResult;
import com.exam.model.Student;
import com.exam.repository.ResultRepository;
import com.exam.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service encapsulating student-specific operations.
 */
public class StudentService {
    private final UserRepository userRepository;
    private final ResultRepository resultRepository;

    public StudentService(UserRepository userRepository, ResultRepository resultRepository) {
        this.userRepository = userRepository;
        this.resultRepository = resultRepository;
    }

    public void updateProfile(Student student, String newFullName, String newEmail, String newMajor) {
        if (newFullName != null && !newFullName.isBlank()) {
            student.setFullName(newFullName);
        }
        if (newEmail != null && !newEmail.isBlank()) {
            student.setEmail(newEmail);
        }
        if (newMajor != null && !newMajor.isBlank()) {
            student.setMajor(newMajor);
        }
        userRepository.saveUser(student);
    }

    public Optional<Student> getStudent(String username) {
        return userRepository.findByUsername(username)
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u);
    }

    public List<ExamResult> getStudentExamHistory(String username) {
        return resultRepository.findByStudentUsername(username);
    }
}
