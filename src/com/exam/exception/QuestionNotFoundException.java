package com.exam.exception;

/**
 * Thrown when an MCQ requested by ID cannot be found.
 */
public class QuestionNotFoundException extends ExamException {
    public QuestionNotFoundException(String message) {
        super(message);
    }
}
