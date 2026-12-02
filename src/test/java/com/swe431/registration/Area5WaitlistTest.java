package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 5 - Waitlist and promotion.
 *
 * <p>Owner: Ömer Faruk Soylu </p>
 *
 * <p>Method under test:
 * {@link RegistrationService#promoteFromWaitlist(String)}. Read it first. It
 * moves a student from one collection to another, and that is exactly the kind
 * of code where things go wrong quietly.</p>
 */
@DisplayName("Area 5 - Waitlist and promotion")
class Area5WaitlistTest {

    private RegistrationService service;
    private Course course;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        course = new Course("SWE431", "Software Testing", 3, 1);  // a single seat
        service.addCourse(course);

        for (int i = 1; i <= 4; i++) {
            service.registerStudent(new Student("2021000" + i, "Student " + i, 3.00));
        }

        service.enroll("20210001", "SWE431");   // takes the only seat
    }

    /** Worked example, so you can see the shape of a test. */
    @Test
    @DisplayName("a student meeting a full course is put on the waitlist")
    void studentIsWaitlistedWhenCourseIsFull() {
        EnrollmentResult result = service.enroll("20210002", "SWE431");

        assertEquals(EnrollmentResult.WAITLISTED, result);
        assertTrue(course.isWaitlisted("20210002"));
    }


    // WHY: 02 joined the waitlist before 03, so 02 must get the seat first.
    @Test
    @DisplayName("the student who joined the waitlist first gets the seat first")
    void waitlistIsFirstInFirstOut() {
        service.enroll("20210002", "SWE431");
        service.enroll("20210003", "SWE431");

        service.withdraw("20210001", "SWE431");   // a seat opens

        assertTrue(course.isEnrolled("20210002"));
        assertFalse(course.isEnrolled("20210003"));
    }

    // WHY: enroll() adds credits, so promotion must add them too (0 -> 3).
    @Test
    @DisplayName("a promoted student receives the course credits")
    void promotedStudentReceivesCredits() {
        service.enroll("20210002", "SWE431");

        service.withdraw("20210001", "SWE431");

        assertEquals(3, service.getStudent("20210002").getCurrentCredits());
    }

    // WHY: people are waiting but there is no free seat, so nobody may get in.
    @Test
    @DisplayName("a full course promotes nobody")
    void fullCoursePromotesNobody() {
        service.enroll("20210002", "SWE431");

        assertFalse(service.promoteFromWaitlist("SWE431"));
        assertEquals(1, course.getEnrolledCount());
    }

    // WHY: a seat is free but nobody is waiting, so the method must just
    // return false - no exception, no endless loop.
    @Test
    @DisplayName("an empty waitlist promotes nobody")
    void emptyWaitlistPromotesNobody() {
        service.withdraw("20210001", "SWE431");   // seat is free, nobody waits

        assertFalse(service.promoteFromWaitlist("SWE431"));
        assertEquals(0, course.getEnrolledCount());
    }

    // WHY: 02 is first in line but inactive, so the seat must go to 03.
    // The timeout stops the test if the loop gets stuck on 02.
    @Test
    @Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @DisplayName("an ineligible student at the head is skipped")
    void ineligibleCandidateIsSkipped() {
        service.enroll("20210002", "SWE431");
        service.enroll("20210003", "SWE431");
        service.getStudent("20210002").setActive(false);

        service.withdraw("20210001", "SWE431");

        assertTrue(course.isEnrolled("20210003"));
        assertFalse(course.isEnrolled("20210002"));
    }

    // WHY: a student who is on the waitlist can leave it, and leaving
    // must really remove them (true + no longer waiting).
    @Test
    @DisplayName("leaveWaitlist removes a student who is on the list")
    void leaveWaitlistRemovesWaitingStudent() {
        service.enroll("20210002", "SWE431");

        assertTrue(service.leaveWaitlist("20210002", "SWE431"));
        assertFalse(course.isWaitlisted("20210002"));
    }

    // WHY: 03 never joined the list, so the answer is false and the
    // student who is really waiting (02) must not be touched.
    @Test
    @DisplayName("leaveWaitlist returns false for a student who is not on the list")
    void leaveWaitlistIgnoresStudentNotOnList() {
        service.enroll("20210002", "SWE431");

        assertFalse(service.leaveWaitlist("20210003", "SWE431"));
        assertTrue(course.isWaitlisted("20210002"));
    }

    // REGRESSION TEST - see docs/regression-test.md
    // WHY: promotion must add the student to the course AND remove them from
    // the waitlist. Checking isEnrolled() alone would not catch a missing
    // removal, so the second assertion is the one that matters.
    @Test
    @Tag("regression")
    @DisplayName("REGRESSION: a promoted student is removed from the waitlist")
    void promotedStudentLeavesWaitlist() {
        service.enroll("20210002", "SWE431");

        service.withdraw("20210001", "SWE431");

        assertTrue(course.isEnrolled("20210002"));
        assertFalse(course.isWaitlisted("20210002"),
                "a promoted student must not stay on the waitlist");
    }
}
