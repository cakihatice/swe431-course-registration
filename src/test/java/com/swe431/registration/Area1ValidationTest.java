package com.swe431.registration;

import com.swe431.registration.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

    // WHY: 0 is the only digit the rule rejects in this position and 1 is the
    // smallest one it accepts, so these two values sit exactly on the boundary.
    // A middle value like 5 would not reveal an implementation that rejected
    // both 0 and 1.
    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "12205133, true",
            "02205133, false"
    })
    @DisplayName("first-digit boundary: 0 is rejected, 1 is accepted")
    void firstDigitBoundary(String id, boolean expected) {
        assertEquals(expected, Validator.isValidStudentId(id));
    }
    
    // WHY: the rule fixes the length at exactly 8, and off-by-one mistakes
    // (== 8 written as >= 8) only show up one step past the boundary, so the
    // decisive values are 7, 8 and 9. All three start with 1 and contain only
    // digits, so nothing but the length is being measured.
    @ParameterizedTest(name = "length {1} -> {2}")
    @CsvSource({
    	"2205133, 7, false",
    	"22051337, 8, true",
    	"220513379, 9, false"
    })
    @DisplayName("length boundary: only 8 characters is accepted")
    void lengthBoundary(String id, int length, boolean expected) {
    	assertEquals(length, id.length(), "test data must have  the stated length");
    	assertEquals(expected,Validator.isValidStudentId(id));
    }
    
    // WHY: the code has two halves with a fixed length each, so the boundary
    // logic is applied twice: one letter short, one letter too many, one digit
    // short, one digit too many. Every row is derived from SWE431 by changing
    // one thing only, so a failure points at a single clause of the rule.
    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({
            "SWE431, true",
            "WE431, false",
            "SSWE431, false",
            "SWE4311, false",
            "SWE31, false",
            "swe431, false"
    })
    @DisplayName("course code format: exactly 3 letters followed by 3 digits")
    void courseCodeFormat(String code, boolean expected) {
        assertEquals(expected, Validator.isValidCourseCode(code));
    }
    // WHY: a malformed ID must never reach the enrollment logic, so the strict
    // variant reports failure by throwing. The second test is not optional: an
    // implementation that threw for every input would still pass the first one,
    // so the valid case is what proves the method actually discriminates.
    @Test
    @DisplayName("requireValidStudentId throws on a malformed ID")
    void requireValidStudentIdThrows() {
        ValidationException thrown = assertThrows(
                ValidationException.class,
                () -> Validator.requireValidStudentId("123"));

        assertTrue(thrown.getMessage().contains("123"),
                "the message should name the value that was rejected");
    }

    @Test
    @DisplayName("the strict variants stay silent for valid input")
    void strictVariantsAcceptValidInput() {
        assertDoesNotThrow(() -> Validator.requireValidStudentId("20210456"));
        assertDoesNotThrow(() -> Validator.requireValidCourseCode("SWE431"));
    }
    
    // WHY: 
    @ParameterizedTest(name = "rejects \"{0}\"")
    @ValueSource(strings = { "2021045A", "2021 456", "2021-456" })
    @DisplayName("rejects IDs of the right length that are not purely digits")
    void rejectsNonDigitIds(String id) {
        assertFalse(Validator.isValidStudentId(id));
    }
    
    // WHY: a missing ID is a normal "invalid" answer, not a crash. If the null
    // guard were removed this test would fail with a NullPointerException
    // instead of returning false, which is exactly the regression it protects.
    @ParameterizedTest
    @NullSource
    @DisplayName("treats null as invalid rather than throwing")
    void nullIsInvalidNotAnError(String value) {
        assertFalse(Validator.isValidStudentId(value));
        assertFalse(Validator.isValidCourseCode(value));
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
