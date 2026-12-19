package com.exam.exception;

/**
 * Base checked exception for domain-specific errors in the Examination System.
 */
public class ExamException extends Exception {
    public ExamException(String message) {
        super(message);
    }

    public ExamException(String message, Throwable cause) {
        super(message, cause);
    }
}
