package com.swe431.registration.exception;

/**
 * Thrown when a student ID or course code does not satisfy the format rules.
 * Area 1 (Student ID and course code validation).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
