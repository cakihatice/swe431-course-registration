package com.swe431.registration;

import com.swe431.registration.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AREA 1 - Student ID and course code validation.
 *
 * <p>This class is the worked example for the whole project. Every other area
 * should follow the same shape: valid input, invalid input, boundary input,
 * and a justification for each expected result.</p>
 *
 * <p>Rule under test (see {@link Validator}):</p>
 * <ul>
 *   <li>student ID: exactly 8 digits, first digit not '0'</li>
 *   <li>course code: exactly 3 uppercase letters + exactly 3 digits</li>
 * </ul>
 */
@DisplayName("Area 1 - Student ID and course code validation")
class Area1ValidationTest {

    @Nested
    @DisplayName("Student ID format")
    class StudentIdFormat {

        /**
         * VALID INPUT.
         * A typical ID: 8 digits, leading digit is 2. Every clause of the rule
         * is satisfied, so the only correct answer is true.
         */
        @Test
        @DisplayName("accepts a well-formed 8-digit ID")
        void acceptsWellFormedId() {
            assertTrue(Validator.isValidStudentId("20210456"),
                    "8 digits with a non-zero first digit satisfies the rule");
        }

        /**
         * BOUNDARY INPUT - length.
         * The rule fixes the length at exactly 8, so the interesting values are
         * 7 (one below), 8 (on the boundary) and 9 (one above). Testing only
         * 8 would miss an off-by-one in a length check such as >= 8.
         */
        @ParameterizedTest(name = "length {1} -> expected {2}")
        @CsvSource({
                "1234567,  7, false",   // one character short
                "12345678, 8, true",    // exactly on the boundary
                "123456789,9, false"    // one character too long
        })
        @DisplayName("length boundary: only 8 characters is accepted")
        void lengthBoundary(String id, int length, boolean expected) {
            assertEquals(length, id.length(), "test data itself must have the stated length");
            assertEquals(expected, Validator.isValidStudentId(id),
                    "the rule fixes the length at exactly " + Validator.STUDENT_ID_LENGTH);
        }

        /**
         * BOUNDARY INPUT - first digit.
         * '0' is the single value rejected by the first-digit clause and '1' is
         * the smallest accepted one, so this pair sits exactly on that boundary.
         */
        @ParameterizedTest(name = "\"{0}\" -> {1}")
        @CsvSource({
                "00210456, false",  // leading zero is rejected
                "10210456, true"    // smallest accepted leading digit
        })
        @DisplayName("first-digit boundary: 0 rejected, 1 accepted")
        void firstDigitBoundary(String id, boolean expected) {
            assertEquals(expected, Validator.isValidStudentId(id));
        }

        /**
         * INVALID INPUT.
         * Each value breaks exactly one clause of the rule, so a failure here
         * points straight at the clause that is wrong.
         */
        @ParameterizedTest(name = "rejects \"{0}\"")
        @ValueSource(strings = {
                "2021045A",   // contains a letter
                "2021 456",   // contains a space
                "2021-456",   // contains a punctuation character
                ""            // empty string
        })
        @DisplayName("rejects IDs that are not purely digits")
        void rejectsNonDigitIds(String id) {
            assertFalse(Validator.isValidStudentId(id));
        }

        /**
         * NULL INPUT.
         * A missing ID is a normal "invalid" answer, not a crash. If the
         * implementation ever dropped the null guard this test would fail with
         * a NullPointerException instead of a false, which is the point.
         */
        @ParameterizedTest
        @NullSource
        @DisplayName("treats null as invalid rather than throwing")
        void nullIsInvalidNotAnError(String id) {
            assertFalse(assertDoesNotThrow(() -> Validator.isValidStudentId(id)));
        }
    }

    @Nested
    @DisplayName("Course code format")
    class CourseCodeFormat {

        /**
         * VALID INPUT plus BOUNDARY INPUT in one table.
         * "SWE431" is the reference value. The remaining rows move one
         * character in or out of each half of the code, which is where a wrong
         * regular expression (for example {A-Z}+ instead of {A-Z}{3}) breaks.
         */
        @ParameterizedTest(name = "\"{0}\" -> {1}")
        @CsvSource({
                "SWE431,  true",    // 3 letters + 3 digits, the reference value
                "SW431,   false",   // 2 letters: one short
                "SWEE431, false",   // 4 letters: one too many
                "SWE43,   false",   // 2 digits: one short
                "SWE4311, false",   // 4 digits: one too many
                "swe431,  false",   // lowercase letters are not accepted
                "431SWE,  false",   // right characters, wrong order
                "SWE-431, false"    // separator is not part of the format
        })
        @DisplayName("accepts 3 letters + 3 digits and nothing else")
        void courseCodeFormatTable(String code, boolean expected) {
            assertEquals(expected, Validator.isValidCourseCode(code),
                    "expected " + expected + " for \"" + code + "\"");
        }

        @ParameterizedTest
        @NullSource
        @DisplayName("treats null as invalid rather than throwing")
        void nullIsInvalidNotAnError(String code) {
            assertFalse(assertDoesNotThrow(() -> Validator.isValidCourseCode(code)));
        }
    }

    @Nested
    @DisplayName("Strict variants that report failure as an exception")
    class StrictVariants {

        /**
         * EXCEPTION ASSERTION (required by the assignment).
         * requireValidStudentId must fail loudly so a malformed ID can never
         * reach the enrollment logic. The message is checked as well, because a
         * caller that logs it needs the offending value to be in it.
         */
        @Test
        @DisplayName("requireValidStudentId throws ValidationException on a bad ID")
        void requireValidStudentIdThrows() {
            ValidationException thrown = assertThrows(
                    ValidationException.class,
                    () -> Validator.requireValidStudentId("123"),
                    "a 3-character ID breaks the length clause and must be rejected");

            assertTrue(thrown.getMessage().contains("123"),
                    "the message should name the value that was rejected");
        }

        @Test
        @DisplayName("requireValidCourseCode throws ValidationException on a bad code")
        void requireValidCourseCodeThrows() {
            assertThrows(ValidationException.class,
                    () -> Validator.requireValidCourseCode("swe431"),
                    "lowercase letters break the format rule");
        }

        /**
         * The positive half of the exception behaviour. Without this test a
         * broken implementation that throws for every input would still pass
         * the two assertThrows tests above.
         */
        @Test
        @DisplayName("strict variants stay silent for valid input")
        void strictVariantsAcceptValidInput() {
            assertDoesNotThrow(() -> Validator.requireValidStudentId("20210456"));
            assertDoesNotThrow(() -> Validator.requireValidCourseCode("SWE431"));
        }
    }
}
