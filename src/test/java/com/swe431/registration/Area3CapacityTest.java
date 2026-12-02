package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 3 - Course capacity and duplicate enrollment.
 *
 * <p>Owner: Sude Nur YILDIRIM</p></p>
 */
@DisplayName("Area 3 - Capacity and duplicate enrollment")
class Area3CapacityTest {

    private RegistrationService service;
    private Course smallCourse;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        smallCourse = new Course("SWE431", "Software Testing", 3, 2);  // capacity 2
        service.addCourse(smallCourse);

        for (int i = 1; i <= 4; i++) {
            service.registerStudent(new Student("2021000" + i, "Student " + i, 3.00));
        }
    }

    /** Worked example. Covers path P4 (happy path). */
    @Test
    @DisplayName("a student with a free seat is enrolled")
    void studentIsEnrolledWhenSeatsAreFree() {
        EnrollmentResult result = service.enroll("20210001", "SWE431");

        assertEquals(EnrollmentResult.ENROLLED, result);
        assertEquals(1, smallCourse.getEnrolledCount(), "the seat count went up");
    }

    // ------------------------ CAPACITY ------------------------

    /**
     * WHY: boundary "exactly full". With capacity 2 the 2nd student takes the
     * LAST seat and must still be accepted. A wrong comparison (">" vs ">=")
     * would reject them or let a 3rd in. Covers P4.
     */
    @Test
    @DisplayName("the last free seat is given and the course becomes full")
    void lastSeatIsGiven() {
        service.enroll("20210001", "SWE431");

        EnrollmentResult result = service.enroll("20210002", "SWE431");

        assertEquals(EnrollmentResult.ENROLLED, result);
        assertEquals(2, smallCourse.getEnrolledCount());
        assertEquals(0, smallCourse.getAvailableSeats(), "no seats left");
        assertTrue(smallCourse.isFull());
    }

    /**
     * WHY: boundary "one step past capacity". The 3rd student must NOT get a
     * seat: seat count stays 2, student is not enrolled and is not charged
     * credits. Checking state, not only the return value. Covers P6.
     */
    @Test
    @DisplayName("a student beyond capacity does not get a seat")
    void studentBeyondCapacityGetsNoSeat() {
        service.enroll("20210001", "SWE431");
        service.enroll("20210002", "SWE431");

        EnrollmentResult result = service.enroll("20210003", "SWE431");

        assertEquals(EnrollmentResult.WAITLISTED, result);
        assertEquals(2, smallCourse.getEnrolledCount(), "seat count must not exceed capacity");
        assertFalse(smallCourse.isEnrolled("20210003"));
        assertEquals(0, service.getStudent("20210003").getCurrentCredits(),
                "no seat means no credits charged");
    }

    // ------------------------ DUPLICATE ------------------------

    /**
     * WHY: the basic duplicate case. Second attempt by the same student must be
     * rejected and must not use a second seat. Covers P1.
     */
    @Test
    @DisplayName("a second enrollment attempt is rejected")
    void duplicateEnrollmentIsRejected() {
        service.enroll("20210001", "SWE431");

        EnrollmentResult second = service.enroll("20210001", "SWE431");

        assertEquals(EnrollmentResult.ALREADY_ENROLLED, second);
        assertEquals(1, smallCourse.getEnrolledCount(), "the student uses one seat only");
    }

    /**
     * WHY: a careless implementation could reject the duplicate but still add
     * the credits (3 -> 6). We assert the credits stay 3. Covers P1.
     */
    @Test
    @DisplayName("a rejected duplicate does not charge credits again")
    void duplicateDoesNotChargeCreditsTwice() {
        service.enroll("20210001", "SWE431");

        service.enroll("20210001", "SWE431");

        assertEquals(3, service.getStudent("20210001").getCurrentCredits(),
                "credits charged once (3), not twice (6)");
    }

    /**
     * WHY: the duplicate check (D1) runs BEFORE the capacity check (D4). An
     * already enrolled student retrying on a FULL course must get
     * ALREADY_ENROLLED, not be waitlisted. Covers P1.
     */
    @Test
    @DisplayName("duplicate on a full course is still ALREADY_ENROLLED")
    void duplicateOnFullCourseIsStillAlreadyEnrolled() {
        service.enroll("20210001", "SWE431");
        service.enroll("20210002", "SWE431");   // course is now full

        EnrollmentResult result = service.enroll("20210001", "SWE431");

        assertEquals(EnrollmentResult.ALREADY_ENROLLED, result);
        assertTrue(smallCourse.getWaitlist().isEmpty(), "must not land on the waitlist");
    }

    /**
     * WHY: a rejected duplicate must not eat a seat. After the duplicate
     * attempt there is still one free seat, so a different student gets it.
     * Covers P1 then P4.
     */
    @Test
    @DisplayName("a rejected duplicate does not use up a seat")
    void duplicateDoesNotUseUpASeat() {
        service.enroll("20210001", "SWE431");
        service.enroll("20210001", "SWE431");   // duplicate, rejected

        EnrollmentResult other = service.enroll("20210002", "SWE431");

        assertEquals(EnrollmentResult.ENROLLED, other, "the free seat is still available");
        assertEquals(2, smallCourse.getEnrolledCount());
    }
}
