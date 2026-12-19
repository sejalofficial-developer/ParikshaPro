package com.exam.service;

import com.exam.exception.QuestionNotFoundException;
import com.exam.exception.UserAlreadyExistsException;
import com.exam.model.ExamResult;
import com.exam.model.Question;
import com.exam.model.Student;
import com.exam.repository.QuestionRepository;
import com.exam.repository.ResultRepository;
import com.exam.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service encapsulating administrative operations.
 */
public class AdminService {
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final ResultRepository resultRepository;
    private final AuthService authService;

    public AdminService(QuestionRepository questionRepository, UserRepository userRepository,
                        ResultRepository resultRepository, AuthService authService) {
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.resultRepository = resultRepository;
        this.authService = authService;
    }

    // Question Management
    public void addQuestion(Question question) {
        questionRepository.saveQuestion(question);
    }

    public void updateQuestion(Question question) throws QuestionNotFoundException {
        Optional<Question> existing = questionRepository.findById(question.getId());
        if (existing.isEmpty()) {
            throw new QuestionNotFoundException("Question with ID " + question.getId() + " does not exist.");
        }
        questionRepository.saveQuestion(question);
    }

    public void deleteQuestion(int id) throws QuestionNotFoundException {
        boolean deleted = questionRepository.deleteQuestion(id);
        if (!deleted) {
            throw new QuestionNotFoundException("Question with ID " + id + " does not exist.");
        }
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsBySubject(String subject) {
        return questionRepository.findBySubject(subject);
    }

    public Optional<Question> getQuestionById(int id) {
        return questionRepository.findById(id);
    }

    public Set<String> getAllSubjects() {
        return questionRepository.getAllSubjects();
    }

    // Student Management
    public void registerNewStudent(Student student) throws UserAlreadyExistsException {
        authService.registerStudent(student);
    }

    public List<Student> getAllStudents() {
        return userRepository.findAllStudents();
    }

    // Results & Reports
    public List<ExamResult> getAllExamResults() {
        return resultRepository.findAll();
    }

    public Optional<ExamResult> getExamResultById(String resultId) {
        return resultRepository.findById(resultId);
    }
}
