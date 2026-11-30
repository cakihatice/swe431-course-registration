package com.swe431.registration;

import com.swe431.registration.exception.ValidationException;

/**
 * Format rules for student IDs and course codes.
 *
 * <p>AREA 1 - Student ID and course code validation.</p>
 *
 * <h2>Student ID rule</h2>
 * <ul>
 *   <li>exactly 8 characters</li>
 *   <li>digits only</li>
 *   <li>first digit must not be '0'</li>
 * </ul>
 * Example of a valid ID: {@code 20210456}
 *
 * <h2>Course code rule</h2>
 * <ul>
 *   <li>exactly 3 uppercase letters (A-Z)</li>
 *   <li>followed by exactly 3 digits</li>
 *   <li>total length is therefore exactly 6</li>
 * </ul>
 * Example of a valid code: {@code SWE431}
 */
public final class Validator {

    public static final int STUDENT_ID_LENGTH = 8;
    public static final int COURSE_CODE_LENGTH = 6;

    private static final String STUDENT_ID_PATTERN = "[1-9][0-9]{7}";
    private static final String COURSE_CODE_PATTERN = "[A-Z]{3}[0-9]{3}";

    private Validator() {
        // utility class, not meant to be instantiated
    }

    /**
     * @return true when the student ID matches the rule above.
     *         A null or blank ID is invalid, not an error.
     */
    public static boolean isValidStudentId(String studentId) {
        if (studentId == null) {
            return false;
        }
        return studentId.matches(STUDENT_ID_PATTERN);
    }

    /**
     * @return true when the course code matches the rule above.
     *         A null code is invalid, not an error.
     */
    public static boolean isValidCourseCode(String courseCode) {
        if (courseCode == null) {
            return false;
        }
        return courseCode.matches(COURSE_CODE_PATTERN);
    }

    /**
     * Same rule as {@link #isValidStudentId(String)} but reports failure as an
     * exception. Used by RegistrationService so that a malformed ID can never
     * reach the enrollment logic.
     *
     * @throws ValidationException when the ID is malformed
     */
    public static void requireValidStudentId(String studentId) {
        if (!isValidStudentId(studentId)) {
            throw new ValidationException("Invalid student ID: " + studentId);
        }
    }

    /**
     * @throws ValidationException when the course code is malformed
     */
    public static void requireValidCourseCode(String courseCode) {
        if (!isValidCourseCode(courseCode)) {
            throw new ValidationException("Invalid course code: " + courseCode);
        }
    }
}
