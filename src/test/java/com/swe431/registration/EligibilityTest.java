package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * - Enrollment eligibility and prerequisites.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Covers {@link RegistrationService#isEligible(Student, Course)} and its
 * effect on {@link RegistrationService#enroll(String, String)}.</p>
 */
@DisplayName("Eligibility and prerequisites")
class EligibilityTest {

    private RegistrationService service;
    private Course swe431;

    @BeforeEach
    void setUp() {
        service = new RegistrationService();

        // SWE431 needs a 2.00 GPA and SWE211 as a prerequisite.
        swe431 = new Course("SWE431", "Software Testing", 3, 30, 2.00);
        swe431.addPrerequisite("SWE211");
        service.addCourse(swe431);
    }

    /** Helper: builds a student and registers them with the service. */
    private Student student(String id, double gpa, boolean active, String... completed) {
        Student s = new Student(id, "Test Student", gpa);
        s.setActive(active);
        for (String code : completed) {
            s.addCompletedCourse(code);
        }
        service.registerStudent(s);
        return s;
    }

    /** Worked example, so you can see the shape of a test. */
    @Test
    @DisplayName("a student who satisfies every condition is eligible")
    void eligibleStudent() {
        Student s = student("20210001", 3.00, true, "SWE211");

        assertTrue(service.isEligible(s, swe431));
    }

    @DisplayName("eligibility decision table")
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "R1, true,  true,  true,  true",
            "R2, true,  true,  false, false",
            "R3, true,  false, true,  false",
            "R4, true,  false, false, false",
            "R5, false, true,  true,  false",
            "R6, false, true,  false, false",
            "R7, false, false, true,  false",
            "R8, false, false, false, false"
    })
    void eligibilityDecisionTable(String rule, boolean active, boolean meetsMinGpa,
                                  boolean passedPrerequisites, boolean expectedEligible) {
        // Use GPAs clearly above or below 2.00 to test the rules separately from the GPA boundary.
        double gpa = meetsMinGpa ? 3.00 : 1.50;
        Student s = passedPrerequisites
                ? student("20210001", gpa, active, "SWE211")
                : student("20210001", gpa, active);

        assertEquals(expectedEligible, service.isEligible(s, swe431), rule);
    }

    @DisplayName("eligibility at the minimum GPA boundary")
    @ParameterizedTest(name = "GPA {0} -> eligible: {1}")
    @CsvSource({
            "1.99, false",
            "2.00, true",
            "2.01, true"
    })
    void minimumGpaBoundary(double gpa, boolean expectedEligible) {
        // Keep the other conditions true so the 2.00 case verifies that equality is accepted.
        Student s = student("20210001", gpa, true, "SWE211");

        assertEquals(expectedEligible, service.isEligible(s, swe431));
    }

    @Test
    @DisplayName("a course without prerequisites accepts an otherwise eligible student")
    void eligibleWithoutPrerequisites() {
        // Use an empty course history to show that a course with no prerequisites needs no history.
        Course course = new Course("SWE101", "Intro to Software Engineering", 3, 30, 2.00);
        Student s = student("20210001", 3.00, true);

        assertTrue(service.isEligible(s, course));
    }

    @DisplayName("one of two prerequisites is not enough")
    @ParameterizedTest(name = "Completed only {0}")
    @ValueSource(strings = {"SWE211", "SWE212"})
    void rejectsStudentWithOnlyOnePrerequisite(String completedCourse) {
        // Try each course alone to catch a check that accepts one match, regardless of order.
        swe431.addPrerequisite("SWE212");
        Student s = student("20210001", 3.00, true, completedCourse);

        assertFalse(service.isEligible(s, swe431));
    }

    @Test
    @DisplayName("enroll rejects a missing prerequisite without adding the student")
    void enrollRejectsStudentWithMissingPrerequisite() {
        // Use a valid ID and an open SWE431 seat so missing SWE211 is the only reason for rejection.
        Student s = student("20210001", 3.00, true);

        EnrollmentResult result = service.enroll(s.getId(), swe431.getCode());

        assertEquals(EnrollmentResult.NOT_ELIGIBLE, result);
        assertFalse(swe431.getEnrolledStudents().contains(s.getId()));
    }
}
