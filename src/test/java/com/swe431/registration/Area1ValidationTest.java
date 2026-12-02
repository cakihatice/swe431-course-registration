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
 * <p>Owner: Hatice Çakı </p>
 *
 */
@DisplayName("Area 1 - Student ID and course code validation")
class Area1ValidationTest {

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
    // All three start with a non-zero digit and contain only digits, so nothing
    // but the length is being measured.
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
    // short, one digit too many, plus a lowercase code that has the right counts
    // but the wrong case. Every row is derived from SWE431 by changing one thing
    // only, so a failure points at a single clause of the rule.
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
    
    // WHY: every other test in this class varies a COUNT - how many characters,
    // how many letters, how many digits. None of them varies the TYPE of
    // character, so that class of input was untested. All three values here are
    // exactly 8 characters and start with a non-zero digit, so length and
    // first-digit are held constant and the only thing under test is whether
    // the rule really accepts digits and nothing else. The three cover a letter,
    // a space and a separator - the mistakes a student actually makes.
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
    
}
