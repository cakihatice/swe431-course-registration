package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 5 - Waitlist and promotion.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Method under test: {@link RegistrationService#promoteFromWaitlist(String)}.
 * The waitlist is first-in first-out, and a candidate who is no longer
 * eligible is dropped from the queue and skipped.</p>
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

    /**
     * FIFO ORDER.
     * Two students join the waitlist in a known order, so when the seat opens
     * the first one must get it. Asserting the order is what distinguishes a
     * queue from an unordered set.
     */
    @Test
    @DisplayName("the seat goes to the first student on the waitlist")
    void promotionFollowsFifoOrder() {
        assertEquals(EnrollmentResult.WAITLISTED, service.enroll("20210002", "SWE431"));
        assertEquals(EnrollmentResult.WAITLISTED, service.enroll("20210003", "SWE431"));
        assertEquals(2, course.getWaitlist().size());

        service.withdraw("20210001", "SWE431");   // frees the seat

        assertTrue(course.isEnrolled("20210002"), "the first in line gets the seat");
        assertFalse(course.isEnrolled("20210003"), "the second one keeps waiting");
        assertEquals(1, course.getWaitlist().size());
    }

    /**
     * Promotion must charge the credits too, exactly as a normal enrollment
     * does. A promoted student who carries 0 credits would later be allowed to
     * go over the credit limit.
     */
    @Test
    @DisplayName("a promoted student is charged the course credits")
    void promotedStudentIsChargedCredits() {
        service.enroll("20210002", "SWE431");
        assertEquals(0, service.getStudent("20210002").getCurrentCredits(),
                "waiting for a seat costs nothing");

        service.withdraw("20210001", "SWE431");

        assertEquals(3, service.getStudent("20210002").getCurrentCredits(),
                "promotion must charge the credits like a normal enrollment");
    }

    /**
     * Nothing to promote: the method must report false and leave the course
     * alone rather than throwing or looping.
     */
    @Test
    @DisplayName("promotion on an empty waitlist does nothing")
    void promotionOnEmptyWaitlistDoesNothing() {
        assertFalse(service.promoteFromWaitlist("SWE431"));
        assertEquals(1, course.getEnrolledCount(), "the course is unchanged");
    }

    // ------------------------------------------------------------------
    // REGRESSION TEST (required by the assignment)
    // ------------------------------------------------------------------

    /**
     * REGRESSION TEST for the "promoted student stays on the waitlist" defect.
     *
     * <p>The defect: an earlier version of
     * {@link RegistrationService#promoteFromWaitlist(String)} enrolled the
     * candidate but never called {@code course.removeFromWaitlist(candidateId)},
     * so the student ended up enrolled <em>and</em> still queued. The next time
     * a seat opened the same student was promoted again, taking a seat away
     * from the person actually waiting.</p>
     *
     * <p>How to see it fail: comment out the {@code removeFromWaitlist} call in
     * {@code promoteFromWaitlist} and run this test. Restore the line and it
     * passes again. See {@code docs/regression-test.md} for the full record.</p>
     *
     * <p>This test stays in the suite so the defect cannot come back unnoticed.</p>
     */
    @Test
    @Tag("regression")
    @DisplayName("REGRESSION: a promoted student is removed from the waitlist")
    void promotedStudentLeavesTheWaitlist() {
        service.enroll("20210002", "SWE431");
        service.enroll("20210003", "SWE431");

        service.withdraw("20210001", "SWE431");   // student 2 is promoted

        assertTrue(course.isEnrolled("20210002"), "student 2 took the seat");
        assertFalse(course.isWaitlisted("20210002"),
                "a student who already has a seat must not stay on the waitlist");
        assertEquals(1, course.getWaitlist().size(),
                "only student 3 is still waiting");
        assertEquals("20210003", course.getWaitlist().get(0),
                "student 3 is now at the head of the queue");
    }

    // TODO (Area 5 owner) - add at least the following tests:
    //
    //  1. The student at the head of the waitlist becomes inactive before the
    //     seat opens. Expected: they are skipped and the next one is promoted.
    //  2. leaveWaitlist() for a student who is on the waitlist (true, queue
    //     shrinks) and for one who is not (false, nothing changes).
    //  3. A course that is full with an empty waitlist: promoteFromWaitlist()
    //     returns false and the enrolled set is unchanged.
    //  4. Three students waitlisted, two withdrawals in a row. Assert the
    //     promotion order is 2 then 3, and that student 4 is still waiting.
}
