package com.exam.exception;

/**
 * Thrown when user authentication fails due to mismatched username or password.
 */
public class InvalidCredentialsException extends ExamException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
