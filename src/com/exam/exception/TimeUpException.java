package com.exam.exception;

/**
 * Thrown when the examination countdown timer expires during an active exam.
 */
public class TimeUpException extends ExamException {
    public TimeUpException(String message) {
        super(message);
    }
}
