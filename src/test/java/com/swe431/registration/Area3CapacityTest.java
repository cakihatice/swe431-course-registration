package com.swe431.registration;

import com.swe431.registration.exception.ValidationException;
import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 3 - Course capacity and duplicate enrollment.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Branches under test in {@link RegistrationService#enroll(String, String)}:
 * D1 (duplicate), D4 (capacity) and D5 (already waitlisted).</p>
 */
@DisplayName("Area 3 - Capacity and duplicate enrollment")
class Area3CapacityTest {

    private RegistrationService service;
    private Course smallCourse;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        // Capacity 2 keeps the full/not-full boundary one step away.
        smallCourse = new Course("SWE431", "Software Testing", 3, 2);
        service.addCourse(smallCourse);

        for (int i = 1; i <= 4; i++) {
            service.registerStudent(new Student("2021000" + i, "Student " + i, 3.00));
        }
    }

    /**
     * BOUNDARY INPUT - the capacity edge.
     * With capacity 2 the seat count walks 2 -> 1 -> 0, and the third student
     * is the first one to meet a full course. Asserting the seat count after
     * every step is what catches an off-by-one in isFull().
     */
    @Test
    @DisplayName("seats run out exactly at the capacity, the next student is waitlisted")
    void capacityBoundary() {
        assertEquals(2, smallCourse.getAvailableSeats(), "course starts empty");

        assertEquals(EnrollmentResult.ENROLLED, service.enroll("20210001", "SWE431"));
        assertEquals(1, smallCourse.getAvailableSeats(), "one seat used");

        assertEquals(EnrollmentResult.ENROLLED, service.enroll("20210002", "SWE431"));
        assertEquals(0, smallCourse.getAvailableSeats(), "course is now exactly full");
        assertTrue(smallCourse.isFull());

        // The third student meets a full course, so the capacity branch runs.
        assertEquals(EnrollmentResult.WAITLISTED, service.enroll("20210003", "SWE431"));
        assertEquals(2, smallCourse.getEnrolledCount(),
                "a waitlisted student must not take a seat");
        assertTrue(smallCourse.isWaitlisted("20210003"));
    }

    /**
     * DUPLICATE ENROLLMENT.
     * The second attempt must be rejected *and* must leave the seat count
     * alone. Checking only the return value would miss an implementation that
     * returns ALREADY_ENROLLED but still charges the credits.
     */
    @Test
    @DisplayName("a second enrollment attempt changes nothing")
    void duplicateEnrollmentIsRejected() {
        service.enroll("20210001", "SWE431");
        int creditsAfterFirst = service.getStudent("20210001").getCurrentCredits();

        EnrollmentResult second = service.enroll("20210001", "SWE431");

        assertEquals(EnrollmentResult.ALREADY_ENROLLED, second);
        assertEquals(1, smallCourse.getEnrolledCount(), "seat count must not change");
        assertEquals(creditsAfterFirst, service.getStudent("20210001").getCurrentCredits(),
                "credits must not be charged twice");
    }

    /**
     * EXCEPTION ASSERTION.
     * enroll() must reject a malformed ID before it touches any state, so the
     * course is still empty afterwards.
     */
    @Test
    @DisplayName("a malformed student ID throws before anything is changed")
    void malformedIdThrowsAndChangesNothing() {
        assertThrows(ValidationException.class,
                () -> service.enroll("12", "SWE431"));

        assertEquals(0, smallCourse.getEnrolledCount(),
                "validation runs before any state change");
    }

    // TODO (Area 3 owner) - add at least the following tests:
    //
    //  1. A course with capacity 1: enroll one student, then check that
    //     isFull() is true and getAvailableSeats() is 0.
    //  2. A student who is already on the waitlist tries to enroll again.
    //     Expected: ALREADY_WAITLISTED, and the waitlist size stays 1.
    //  3. The credit-limit branch (D3): give a student 21 credits already,
    //     then try to add a 3-credit course. Expected: CREDIT_LIMIT_EXCEEDED.
    //     Boundary: 18 + 3 = 21 must still be ENROLLED, 19 + 3 = 22 must not.
    //  4. Enrolling in an unknown course code that is still well formed
    //     (for example "XYZ999"). Expected: NotFoundException.
}
