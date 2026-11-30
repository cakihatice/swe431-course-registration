package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.Student;
import com.swe431.registration.model.WithdrawalResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 4 - Course withdrawal.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Method under test: {@link RegistrationService#withdraw(String, String)}.
 * A withdrawal is accepted up to and including week
 * {@value RegistrationService#WITHDRAWAL_DEADLINE_WEEK}.</p>
 */
@DisplayName("Area 4 - Course withdrawal")
class Area4WithdrawalTest {

    private RegistrationService service;
    private Course course;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();
        course = new Course("SWE431", "Software Testing", 3, 10);
        service.addCourse(course);
        service.registerStudent(new Student("20210001", "Student One", 3.00));
        service.enroll("20210001", "SWE431");
    }

    /**
     * The happy path, checked through the system state rather than the return
     * value alone: the seat must be released and the credits given back.
     */
    @Test
    @DisplayName("withdrawal frees the seat and releases the credits")
    void withdrawalReleasesSeatAndCredits() {
        assertEquals(3, service.getStudent("20210001").getCurrentCredits(),
                "the student is carrying the course credits before withdrawing");

        WithdrawalResult result = service.withdraw("20210001", "SWE431");

        assertEquals(WithdrawalResult.WITHDRAWN, result);
        assertFalse(course.isEnrolled("20210001"), "the student is out of the course");
        assertEquals(0, course.getEnrolledCount(), "the seat is free again");
        assertEquals(0, service.getStudent("20210001").getCurrentCredits(),
                "credits must be released, otherwise the student stays blocked");
    }

    /**
     * BOUNDARY INPUT - the withdrawal deadline.
     * The rule accepts week <= 10, so weeks 9, 10 and 11 surround the edge.
     * Week 10 is the value that separates a correct <= from a wrong <.
     */
    @ParameterizedTest(name = "week {0} -> {1}")
    @CsvSource({
            "9,  WITHDRAWN",        // comfortably inside the window
            "10, WITHDRAWN",        // last accepted week, on the boundary
            "11, DEADLINE_PASSED"   // first rejected week
    })
    @DisplayName("deadline boundary: week 10 is still accepted, week 11 is not")
    void deadlineBoundary(int week, WithdrawalResult expected) {
        service.setCurrentWeek(week);

        assertEquals(expected, service.withdraw("20210001", "SWE431"));
    }

    /**
     * A rejected withdrawal must be a no-op. If the deadline check ran after
     * the removal the student would lose the seat anyway, which this catches.
     */
    @Test
    @DisplayName("a late withdrawal leaves the enrollment untouched")
    void lateWithdrawalChangesNothing() {
        service.setCurrentWeek(12);

        assertEquals(WithdrawalResult.DEADLINE_PASSED,
                service.withdraw("20210001", "SWE431"));

        assertTrue(course.isEnrolled("20210001"), "the student is still enrolled");
        assertEquals(3, service.getStudent("20210001").getCurrentCredits(),
                "the credits are still charged");
    }

    // TODO (Area 4 owner) - add at least the following tests:
    //
    //  1. Withdrawing from a course the student was never enrolled in.
    //     Expected: NOT_ENROLLED, and nothing in the system changes.
    //  2. Withdrawing twice in a row. Expected: WITHDRAWN then NOT_ENROLLED,
    //     and the credits must not go below zero.
    //  3. A malformed course code passed to withdraw().
    //     Expected: ValidationException (use assertThrows).
    //  4. A student who is on the WAITLIST, not enrolled, calls withdraw().
    //     Expected: NOT_ENROLLED. Decide with your group whether that is the
    //     behaviour you want and write the justification down either way.
}
