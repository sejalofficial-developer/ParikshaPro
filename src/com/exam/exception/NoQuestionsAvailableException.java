package com.exam.exception;

/**
 * Thrown when an exam is initiated for a subject with no registered questions.
 */
public class NoQuestionsAvailableException extends ExamException {
    public NoQuestionsAvailableException(String message) {
        super(message);
    }
}
