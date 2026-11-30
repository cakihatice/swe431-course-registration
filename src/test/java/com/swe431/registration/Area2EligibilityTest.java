package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * AREA 2 - Enrollment eligibility and prerequisites.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Method under test: {@link RegistrationService#isEligible(Student, Course)}.
 * Three conditions must all hold: the student is active, the GPA reaches the
 * course minimum, and every prerequisite has been completed.</p>
 */
@DisplayName("Area 2 - Eligibility and prerequisites")
class Area2EligibilityTest {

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

    /** Builds a student and registers them with the service. */
    private Student student(String id, double gpa, boolean active, String... completed) {
        Student s = new Student(id, "Test Student", gpa);
        s.setActive(active);
        for (String code : completed) {
            s.addCompletedCourse(code);
        }
        service.registerStudent(s);
        return s;
    }

    // ------------------------------------------------------------------
    // ENROLLMENT DECISION TABLE (required by the assignment)
    // ------------------------------------------------------------------

    /**
     * The decision table of {@code isEligible} in executable form.
     *
     * <p>Three independent yes/no conditions give 2^3 = 8 rules, and all eight
     * are listed so that no combination is left untested. The action column is
     * "eligible", and only R1 - where every condition holds - is true, because
     * the three conditions are joined by AND.</p>
     *
     * <p>The same table is written out in {@code docs/decision-table.md}.</p>
     */
    @ParameterizedTest(name = "R{0}: active={1}, gpaOk={2}, prereqOk={3} -> eligible={4}")
    @CsvSource({
            "1, true,  true,  true,  true",
            "2, true,  true,  false, false",
            "3, true,  false, true,  false",
            "4, true,  false, false, false",
            "5, false, true,  true,  false",
            "6, false, true,  false, false",
            "7, false, false, true,  false",
            "8, false, false, false, false"
    })
    @DisplayName("enrollment decision table: all 8 condition combinations")
    void enrollmentDecisionTable(int rule, boolean active, boolean gpaOk,
                                 boolean prereqOk, boolean expected) {
        double gpa = gpaOk ? 3.00 : 1.50;          // above or below the 2.00 minimum
        String[] completed = prereqOk ? new String[]{"SWE211"} : new String[]{};

        Student s = student("2021000" + rule, gpa, active, completed);

        assertEquals(expected, service.isEligible(s, swe431),
                "rule R" + rule + " of the decision table");
    }

    // ------------------------------------------------------------------
    // BOUNDARY INPUT
    // ------------------------------------------------------------------

    /**
     * BOUNDARY INPUT - the GPA comparison.
     * The rule is "GPA >= minimum", so the decisive values are just below the
     * minimum, exactly on it, and just above. A test that only used 3.00 and
     * 1.00 would not notice an implementation that wrote > instead of >=.
     */
    @ParameterizedTest(name = "gpa {0} -> eligible {1}")
    @CsvSource({
            "1.99, false",   // just below the minimum
            "2.00, true",    // exactly on the minimum, accepted by >=
            "2.01, true"     // just above the minimum
    })
    @DisplayName("GPA boundary: the minimum itself is accepted")
    void gpaBoundary(double gpa, boolean expected) {
        Student s = student("20219999", gpa, true, "SWE211");
        assertEquals(expected, service.isEligible(s, swe431));
    }

    /**
     * Shows that eligibility is really enforced by enroll(), not only by the
     * helper method, and that a rejected attempt leaves the course untouched.
     */
    @Test
    @DisplayName("an ineligible student is rejected and the course stays empty")
    void ineligibleStudentIsNotEnrolled() {
        student("20210001", 1.50, true, "SWE211");   // GPA below the minimum

        EnrollmentResult result = service.enroll("20210001", "SWE431");

        assertEquals(EnrollmentResult.NOT_ELIGIBLE, result);
        assertEquals(0, swe431.getEnrolledCount(),
                "a rejected enrollment must not change the course state");
        assertFalse(swe431.isEnrolled("20210001"));
    }

    // TODO (Area 2 owner) - add at least the following tests:
    //
    //  1. A course with TWO prerequisites where the student has completed only
    //     one of them. Expected: not eligible. Why it matters: the loop over
    //     the prerequisite set must fail on the first missing one.
    //  2. A course with NO prerequisites at all. Expected: eligible (given an
    //     active student with a sufficient GPA). Why it matters: the loop must
    //     not reject a student just because the set is empty.
    //  3. An inactive student who satisfies every other condition.
    //     Expected: not eligible, and the course state is unchanged.
    //  4. An eligible student enrolled through enroll(): assert the result is
    //     ENROLLED *and* that the student's currentCredits went up by the
    //     course credits - state change, not just the return value.
}
