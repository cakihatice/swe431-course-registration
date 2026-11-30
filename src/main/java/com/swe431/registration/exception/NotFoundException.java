package com.swe431.registration.exception;

/**
 * Thrown when a well-formed student ID or course code refers to a record
 * that is not registered in the system.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
