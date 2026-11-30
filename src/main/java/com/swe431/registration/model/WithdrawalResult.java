package com.swe431.registration.model;

/**
 * Outcome of a withdrawal attempt.
 */
public enum WithdrawalResult {

    /** Student was removed from the course and the credits were released. */
    WITHDRAWN,

    /** Student was not enrolled in the course, so nothing changed. */
    NOT_ENROLLED,

    /** The withdrawal deadline has passed, so the request was rejected. */
    DEADLINE_PASSED
}
