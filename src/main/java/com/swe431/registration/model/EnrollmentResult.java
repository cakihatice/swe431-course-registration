package com.swe431.registration.model;

/**
 * Outcome of an enrollment attempt.
 * Every branch of RegistrationService.enroll() returns exactly one of these.
 */
public enum EnrollmentResult {

    /** Student was placed in the course and the seat count decreased. */
    ENROLLED,

    /** Student is already enrolled in this course (duplicate enrollment). */
    ALREADY_ENROLLED,

    /** Student does not meet the GPA requirement or a prerequisite is missing. */
    NOT_ELIGIBLE,

    /** Adding this course would push the student over the credit limit. */
    CREDIT_LIMIT_EXCEEDED,

    /** Course was full, so the student was appended to the waitlist. */
    WAITLISTED,

    /** Course was full and the student was already on the waitlist. */
    ALREADY_WAITLISTED
}
