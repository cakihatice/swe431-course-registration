package com.swe431.registration;
import com.swe431.registration.exception.ValidationException;
import com.swe431.registration.model.Course;
import com.swe431.registration.model.Student;
import com.swe431.registration.model.WithdrawalResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
/**
 * AREA 4 - Course withdrawal.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Method under test: {@link RegistrationService#withdraw(String, String)}.
 * Read it first, including the comment about why the checks are in that
 * order - you may be asked about it.</p>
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

    /** Worked example, so you can see the shape of a test. */
    @Test
    @DisplayName("an enrolled student can withdraw")
    void enrolledStudentCanWithdraw() {
        WithdrawalResult result = service.withdraw("20210001", "SWE431");

        assertEquals(WithdrawalResult.WITHDRAWN, result);
        assertFalse(course.isEnrolled("20210001"));
    assertEquals(0, course.getEnrolledCount());
assertEquals(0, service.getStudent("20210001").getCurrentCredits());
    }
@Test
    @DisplayName("withdrawal is accepted in the last allowed week")
    void withdrawalIsAcceptedInWeekTen() {
        // Week 10 is the deadline itself and must still be accepted.
        service.setCurrentWeek(10);

        WithdrawalResult result = service.withdraw("20210001", "SWE431");

        assertEquals(WithdrawalResult.WITHDRAWN, result);
        assertFalse(course.isEnrolled("20210001"));
    }
    @Test
    @DisplayName("withdrawal after the deadline preserves enrollment and credits")
    void withdrawalIsRejectedInWeekEleven() {
        // Week 11 is the first week after the withdrawal deadline.
        service.setCurrentWeek(11);

        WithdrawalResult result = service.withdraw("20210001", "SWE431");

        assertEquals(WithdrawalResult.DEADLINE_PASSED, result);
        assertEquals(1, course.getEnrolledCount());
        assertEquals(true, course.isEnrolled("20210001"));
        assertEquals(3, service.getStudent("20210001").getCurrentCredits());
    }
    @Test
    @DisplayName("a second withdrawal does not deduct credits again")
    void secondWithdrawalDoesNotDeductCreditsAgain() {
        // Repeat the same request after successfully removing the enrollment.
        assertEquals(WithdrawalResult.WITHDRAWN,
                service.withdraw("20210001", "SWE431"));
        assertEquals(0, service.getStudent("20210001").getCurrentCredits());

        WithdrawalResult result = service.withdraw("20210001", "SWE431");

        assertEquals(WithdrawalResult.NOT_ENROLLED, result);
        assertFalse(course.isEnrolled("20210001"));
        assertEquals(0, course.getEnrolledCount());
        assertEquals(0, service.getStudent("20210001").getCurrentCredits());
    }
    @Test
    @DisplayName("withdrawal by a student who never enrolled preserves course state")
    void studentWhoNeverEnrolledCannotWithdraw() {
        // A registered student with no enrollment should receive NOT_ENROLLED.
        Student student = new Student("20210002", "Student Two", 3.00);
        service.registerStudent(student);

        WithdrawalResult result = service.withdraw("20210002", "SWE431");

        assertEquals(WithdrawalResult.NOT_ENROLLED, result);
        assertFalse(course.isEnrolled("20210002"));
        assertEquals(true, course.isEnrolled("20210001"));
        assertEquals(1, course.getEnrolledCount());
        assertEquals(0, student.getCurrentCredits());
        assertEquals(3, service.getStudent("20210001").getCurrentCredits());
    }
    @Test
@DisplayName("withdrawal rejects a malformed course code")
void withdrawalRejectsMalformedCourseCode() {
    // Use a valid student ID and omit the numeric part of the course code.
    assertThrows(ValidationException.class,
            () -> service.withdraw("20210001", "SWE"));
}
    @Test
    @DisplayName("withdrawal preserves the position of a waitlisted student")
    void waitlistedStudentCannotWithdraw() {
        // Fill a one-seat course so the second student can only join the waitlist.
        Course oneSeatCourse = new Course("SWE432", "Test Course", 3, 1);
        service.addCourse(oneSeatCourse);

        Student waitingStudent = new Student("20210002", "Student Two", 3.00);
        service.registerStudent(waitingStudent);
        service.enroll("20210001", "SWE432");
        service.enroll("20210002", "SWE432");

        assertEquals("20210002", oneSeatCourse.peekWaitlist());
        assertFalse(oneSeatCourse.isEnrolled("20210002"));

        WithdrawalResult result = service.withdraw("20210002", "SWE432");

        assertEquals(WithdrawalResult.NOT_ENROLLED, result);
        assertEquals("20210002", oneSeatCourse.peekWaitlist());
        assertFalse(oneSeatCourse.isEnrolled("20210002"));
        assertEquals(1, oneSeatCourse.getEnrolledCount());
        assertEquals(0, waitingStudent.getCurrentCredits());
    }
    // ------------------------------------------------------------------
    // YOUR WORK - at least 4 more tests
    // ------------------------------------------------------------------
    //
    //  1. Withdrawing does more than remove the student from the course. Look
    //     at what else the method changes and assert it. The example above is
    //     incomplete on purpose.
    //
    //  2. The deadline. There is a cut-off week in RegistrationService, and
    //     setCurrentWeek() lets you move around it. Which weeks do you test,
    //     and why those?
    //
    //  3. A rejected withdrawal must change nothing at all. Prove it.
    //
    //  4. Withdrawing from a course the student was never in. And withdrawing
    //     twice in a row - what should the second call do?
    //
    //  5. A malformed course code. Use assertThrows.
    //
    //  6. A student who is on the WAITLIST rather than enrolled calls
    //     withdraw(). Decide with the group what the right answer is, then
    //     write the test and justify your choice in docs/test-design.md.
    //
    // For every test, write a short comment saying WHY you chose that input.
}
