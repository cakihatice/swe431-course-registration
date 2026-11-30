package com.swe431.registration;

import com.swe431.registration.model.Course;
import com.swe431.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 2 - Enrollment eligibility and prerequisites.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Method under test:
 * {@link RegistrationService#isEligible(Student, Course)}. Read it before you
 * start. It checks three separate things and they are joined by AND.</p>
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

    // ------------------------------------------------------------------
    // YOUR WORK - at least 4 more tests
    // ------------------------------------------------------------------
    //
    //  1. THE DECISION TABLE. The assignment requires one, and this method is
    //     where it belongs. The method checks three independent yes/no
    //     conditions. Work out how many combinations that gives, list them all,
    //     and write the expected result for each. Then turn the table into a
    //     @ParameterizedTest with one row per rule, and write the table itself
    //     into docs/decision-table.md.
    //
    //  2. The GPA condition is a comparison. Comparisons are where off-by-one
    //     mistakes live. Which GPA values would reveal the difference between a
    //     correct and an almost-correct comparison?
    //
    //  3. Prerequisites are a loop over a set. What happens with an empty set?
    //     With two prerequisites where the student has only one of them?
    //
    //  4. isEligible only returns a boolean. Prove that enroll() actually acts
    //     on it: an ineligible student must not end up in the course. Check the
    //     course state, not just the return value.
    //
    // For every test, write a short comment saying WHY you chose that input.
}
