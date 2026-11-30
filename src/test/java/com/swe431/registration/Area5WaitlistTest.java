package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 5 - Waitlist and promotion.
 *
 * <p>Owner: ______________________</p>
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

    // ------------------------------------------------------------------
    // YOUR WORK - at least 4 more tests
    // ------------------------------------------------------------------
    //
    //  1. The waitlist is a queue, not a bag. Design a test that would fail if
    //     someone replaced it with an unordered collection.
    //
    //  2. When a seat opens, promotion happens. Check what a promoted student
    //     gains besides the seat itself - look at what enroll() does on success
    //     and make sure promotion does the same.
    //
    //  3. An empty waitlist, and a full course with people waiting. Neither
    //     should throw or loop forever.
    //
    //  4. The method skips a candidate who is no longer eligible. Set that up
    //     and check that the next person gets the seat instead.
    //
    //  5. leaveWaitlist() for someone who is on the list and for someone who
    //     is not.
    //
    // ------------------------------------------------------------------
    // ALSO YOURS: the regression test
    // ------------------------------------------------------------------
    //
    // The assignment asks for one test that fails while a defect is present and
    // passes after the fix, and that stays in the final suite.
    //
    // How to do it honestly:
    //
    //   a) Break something in promoteFromWaitlist on purpose. Pick a change a
    //      real programmer could make by accident - a forgotten line, a wrong
    //      collection, a swapped order - not something absurd.
    //   b) Run the suite. If every test still passes, your suite has a hole:
    //      that is the interesting part. Write the test that catches it.
    //   c) Watch it fail. Take a screenshot - you will want it for the report.
    //   d) Undo the defect. Watch the test pass.
    //   e) Keep the test, tag it @Tag("regression"), and write the whole story
    //      up in docs/regression-test.md: what the defect was, why it was easy
    //      to miss, which assertion catches it.
    //
    // Hint on where to look: promotion touches two collections. Ask yourself
    // what happens to the OTHER one, and whether the enrolled set would even
    // reveal the mistake.
}
