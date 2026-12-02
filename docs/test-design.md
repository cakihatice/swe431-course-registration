# Test Design

> **Owner: whole group.** This file is a template. Each member fills in their
> own section. Delete this note when you are done.

## Strategy

Describe, in your own words, the kinds of input the group decided to use and
why. At minimum you should be able to explain what you mean by valid, invalid
and boundary input, and why checking the system state after a call matters as
much as checking the return value.

## Test inventory

One table per area. Fill in your own.

Legend: **V** valid, **I** invalid, **B** boundary, **E** exception,
**S** state change, **P** parameterized.

### Area 1 - Student ID and course code validation

Rules under test (see `Validator`):

- **Student ID:** exactly 8 characters, digits only, first digit not `0`
- **Course code:** exactly 3 uppercase letters followed by exactly 3 digits

Approach: for each rule, pick one representative from every equivalence class,
then add the boundary values. Every input changes **one thing only** against a
reference value, so a failing row can have exactly one cause.

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `acceptsWellFormedId` | V | 1 | `20210456` is the reference value every other case is compared against |
| `firstDigitBoundary` | B, P | 2 | `0` is the only digit the rule rejects in that position and `1` the smallest it accepts, so the two sit on the boundary. They differ only in the first digit |
| `lengthBoundary` | B, P | 3 | 7 / 8 / 9 characters. Off-by-one mistakes (`== 8` written as `>= 8`) only show up one step past the boundary |
| `courseCodeFormat` | V, I, B, P | 6 | one letter short, one too many, one digit short, one too many, and a lowercase code. Each row is `SWE431` with one thing changed |
| `rejectsNonDigitIds` | I, P | 3 | letter, space and hyphen inside an otherwise valid 8-digit ID |
| `requireValidStudentIdThrows` | E | 1 | a malformed ID must never reach the enrollment logic, so the strict variant throws |
| `strictVariantsAcceptValidInput` | V | 1 | an implementation that threw for every input would still pass the test above |

**Subtotal: 17 invocations across 7 test methods.**

#### Notes on the choices

**Why boundary values and not arbitrary wrong ones.** `3` and `20` are also
invalid lengths, and they belong to the same equivalence classes as `7` and `9`.
If one representative is going to be picked from a class anyway, the one nearest
the boundary is the better pick: it costs the same to write and it catches the
off-by-one mistakes that far-away values cannot.

**Why each input changes one thing only.** Holding everything else constant
means a red test has a single possible cause. `swe431` is a poor input for the
student-ID test precisely because it is wrong for two reasons at once - wrong
length *and* wrong character type - so it would not tell us which rule failed.
It belongs in the course-code test, where its length is correct and the only
thing wrong with it is the letter case.

**Why counts and types are tested separately.** Five of the tests vary a
*count* - how many characters, letters or digits. `rejectsNonDigitIds` varies
the *type* of character while holding the count at exactly 8. Without it, an
implementation that only checked length would pass every other test in this
class.

**Why the exception tests come in pairs.** `assertThrows` alone proves only that
the method can throw. A method that threw unconditionally would satisfy it. The
`assertDoesNotThrow` test is what proves the method actually discriminates
between valid and invalid input.

### Area 2 - Eligibility and prerequisites

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Area 3 - Capacity and duplicate enrollment

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Area 4 - Course withdrawal

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `enrolledStudentCanWithdraw` | Valid, state change | 1 | Withdrawing the only enrolled student frees the seat and reduces the student's credit load from 3 to 0. |
| `withdrawalIsAcceptedInWeekTen` | Boundary, valid | 1 | Week 10 is the last allowed week. The withdrawal succeeds and removes the enrollment. |
| `withdrawalIsRejectedInWeekEleven` | Boundary, rejected | 1 | Week 11 is the first rejected week. The enrollment, enrolled count, and credit load are preserved. |
| `secondWithdrawalDoesNotDeductCreditsAgain` | Repeated operation | 1 | The first request returns `WITHDRAWN`. The second returns `NOT_ENROLLED` and leaves the credit load at zero. |
| `studentWhoNeverEnrolledCannotWithdraw` | Rejected, state preservation | 1 | A registered student with no enrollment receives `NOT_ENROLLED`. The other student's enrollment and credits are preserved. |
| `withdrawalRejectsMalformedCourseCode` | Invalid input, exception | 1 | The student ID is valid, but `SWE` has no numeric part. The test expects `ValidationException`. |
| `waitlistedStudentCannotWithdraw` | Waitlist, state preservation | 1 | A waitlist entry represents a request for a seat. The student receives `NOT_ENROLLED` and keeps their place in the queue. |

Subtotal: 7

### Area 5 - Waitlist and promotion

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Total

The assignment requires at least 20 invocations and at least 4 per member.

Note on counting: JUnit reports each row of a `@ParameterizedTest` as a
separate invocation. Ask the instructor whether the requirement counts
invocations or test methods, and record the answer here.

## Required elements and where they are

| Requirement | Location |
| --- | --- |
| Parameterized test | |
| Exception assertion | |
| Enrollment decision table | |
| Control-flow graph and basis paths | |
| Regression test | |

## What is deliberately not tested

List anything the group decided to leave out, and say why. Being explicit about
scope is part of a test design - it shows the gaps are deliberate.
