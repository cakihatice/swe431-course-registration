package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * AREA 3 - Course capacity and duplicate enrollment.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Method under test: {@link RegistrationService#enroll(String, String)}.
 * Read it first. It makes five decisions in a row and each one returns a
 * different result.</p>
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

    /** Worked example, so you can see the shape of a test. */
    @Test
    @DisplayName("a student with a free seat is enrolled")
    void studentIsEnrolledWhenSeatsAreFree() {
        EnrollmentResult result = service.enroll("20210001", "SWE431");

        assertEquals(EnrollmentResult.ENROLLED, result);
        assertEquals(1, smallCourse.getEnrolledCount(), "the seat count went up");
    }

    // ------------------------------------------------------------------
    // YOUR WORK - at least 4 more tests
    // ------------------------------------------------------------------
    //
    //  1. The capacity edge. A course with capacity 2 can be walked up to full
    //     and one step past it. Decide what you assert at each step. Returning
    //     the right enum is not enough - check the seat count too.
    //
    //  2. Duplicate enrollment. A second attempt must be rejected. But think
    //     about what a careless implementation might still do to the student's
    //     credits while rejecting it, and assert that too.
    //
    //  3. The credit limit. There is a maximum per semester in
    //     RegistrationService. Which credit loads sit either side of it?
    //
    //  4. A malformed identifier. enroll() validates before it touches state,
    //     so use assertThrows AND check that nothing changed.
    //
    //  5. A well-formed course code that no course has. What should happen?
    //
    // ------------------------------------------------------------------
    // ALSO YOURS: the control-flow graph and basis paths
    // ------------------------------------------------------------------
    //
    // The assignment asks for a control-flow graph of one method with multiple
    // decisions, its independent basis paths, and a mapping from the feasible
    // paths to tests. enroll() is that method - it is in your area.
    //
    // Steps: number the statements, draw the graph, count nodes and edges,
    // compute the cyclomatic complexity two ways (E - N + 2, and predicates+1)
    // and check they agree, then list that many independent paths and say which
    // test covers each. Write it up in docs/basis-paths.md.
}
