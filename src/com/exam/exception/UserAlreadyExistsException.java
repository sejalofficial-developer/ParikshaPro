package com.exam.exception;

/**
 * Thrown when attempting to register a user with a duplicate username or student ID.
 */
public class UserAlreadyExistsException extends ExamException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
