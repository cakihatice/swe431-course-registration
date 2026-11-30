package com.swe431.registration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 1 - Student ID and course code validation.
 *
 * <p>Owner: ______________________</p>
 *
 * <p>Class under test: {@link Validator}.</p>
 *
 * <p>The rules are written in the Javadoc of {@code Validator}. Read them there
 * before you write anything - the whole point of this area is to decide which
 * inputs actually prove that the rules are implemented correctly.</p>
 *
 * <p>See {@code docs/junit-cheatsheet.md} for the JUnit 5 syntax you will need.</p>
 */
@DisplayName("Area 1 - Student ID and course code validation")
class Area1ValidationTest {

    /**
     * Worked example, so you can see the shape of a test. Everything else in
     * this class is yours to write.
     */
    @Test
    @DisplayName("accepts a well-formed student ID")
    void acceptsWellFormedId() {
        assertTrue(Validator.isValidStudentId("20210456"),
                "8 digits with a non-zero first digit satisfies the rule");
    }

    // ------------------------------------------------------------------
    // YOUR WORK - at least 4 more tests
    // ------------------------------------------------------------------
    //
    //  1. The length rule. The rule fixes an exact length. Decide which lengths
    //     are worth trying and why those and not others.
    //
    //  2. The first-digit rule. There is exactly one digit the rule rejects in
    //     that position. Which inputs prove that it is handled correctly?
    //
    //  3. Inputs that are the right length but still wrong. Think about what a
    //     student might actually type by mistake.
    //
    //  4. The course code format. Two halves, each with a fixed length. What
    //     breaks if someone writes the regular expression carelessly?
    //
    //  5. requireValidStudentId and requireValidCourseCode report failure by
    //     throwing instead of returning false. Test both the failing case and
    //     the passing case - one without the other is not enough.
    //
    // At least one test in the project must be a @ParameterizedTest and at
    // least one must use assertThrows. This area is the easiest place for both.
    //
    // For every test, write a short comment saying WHY you chose that input.
    // You will be asked this in the presentation.
}
