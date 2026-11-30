# Test Design

## Strategy

Every area is tested with the same four kinds of input:

| Kind | What it means here |
| --- | --- |
| Valid | input that satisfies every rule, so the operation must succeed |
| Invalid | input that breaks exactly one rule, so the failure points at that rule |
| Boundary | the values immediately around an edge: one below, on it, one above |
| State | what the system looks like *after* the call, not only what it returned |

The state check is the part that is easy to forget. A method can return the
right enum value and still leave the system wrong, so wherever an operation
changes something, the test asserts the change: seat counts, credit loads,
waitlist contents.

## Test inventory

Legend: **V** valid, **I** invalid, **B** boundary, **E** exception,
**S** state change, **P** parameterized.

### Area 1 - Student ID and course code validation

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `acceptsWellFormedId` | V | 1 | the reference value every other case is compared against |
| `lengthBoundary` | B, P | 3 | 7 / 8 / 9 characters catch an off-by-one such as `>= 8` |
| `firstDigitBoundary` | B, P | 2 | `0` is the only rejected first digit, `1` the smallest accepted one |
| `rejectsNonDigitIds` | I, P | 4 | each value breaks one clause: letter, space, punctuation, empty |
| `nullIsInvalidNotAnError` (ID) | I, P | 1 | a missing ID is a `false`, not a crash |
| `courseCodeFormatTable` | V, I, B, P | 8 | one character added or removed from each half of the code |
| `nullIsInvalidNotAnError` (code) | I, P | 1 | same reasoning as the ID |
| `requireValidStudentIdThrows` | E | 1 | a malformed ID must never reach the enrollment logic |
| `requireValidCourseCodeThrows` | E | 1 | same, for the course code |
| `strictVariantsAcceptValidInput` | V | 1 | stops an implementation that throws for everything from passing |

Subtotal: **23 invocations**

### Area 2 - Eligibility and prerequisites

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `enrollmentDecisionTable` | V, I, P | 8 | all `2^3` combinations of the three conditions |
| `gpaBoundary` | B, P | 3 | 1.99 / 2.00 / 2.01 separate a correct `>=` from a wrong `>` |
| `ineligibleStudentIsNotEnrolled` | I, S | 1 | a rejected attempt must leave the course untouched |

Subtotal: **12 invocations**

### Area 3 - Capacity and duplicate enrollment

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `capacityBoundary` | B, S | 1 | walks the seat count 2 to 1 to 0 and over the edge |
| `duplicateEnrollmentIsRejected` | I, S | 1 | the credits must not be charged twice |
| `malformedIdThrowsAndChangesNothing` | E, S | 1 | validation runs before any state change |

Subtotal: **3 invocations**

### Area 4 - Course withdrawal

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `withdrawalReleasesSeatAndCredits` | V, S | 1 | the seat and the credits must both come back |
| `deadlineBoundary` | B, P | 3 | week 10 is where a correct `<=` differs from a wrong `<` |
| `lateWithdrawalChangesNothing` | I, S | 1 | a rejected withdrawal must be a no-op |

Subtotal: **5 invocations**

### Area 5 - Waitlist and promotion

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| `promotionFollowsFifoOrder` | V, S | 1 | distinguishes a queue from an unordered set |
| `promotedStudentIsChargedCredits` | S | 1 | promotion must behave like a normal enrollment |
| `promotionOnEmptyWaitlistDoesNothing` | B, S | 1 | the empty queue must not throw or loop |
| `promotedStudentLeavesTheWaitlist` | regression, S | 1 | see `regression-test.md` |

Subtotal: **4 invocations**

### Total

**47 invocations** across 24 test methods, which already clears the 20 required.

Note on counting: each row of a `@ParameterizedTest` is reported by JUnit as a
separate invocation. Confirm with the instructor whether the requirement counts
invocations or test methods. Counting *methods* instead, Areas 2, 3 and 4 are
one method short of the four-per-member rule, which is what the `TODO` blocks
at the bottom of those classes are for.

## Required elements and where they are

| Requirement | Location |
| --- | --- |
| Parameterized test | `Area1ValidationTest.lengthBoundary` and 6 others |
| Exception assertion | `Area1ValidationTest.requireValidStudentIdThrows` |
| Enrollment decision table | `Area2EligibilityTest.enrollmentDecisionTable`, `docs/decision-table.md` |
| Control-flow graph and basis paths | `docs/basis-paths.md` |
| Regression test | `Area5WaitlistTest.promotedStudentLeavesTheWaitlist`, `docs/regression-test.md` |

## What is deliberately not tested

- Concurrency. The service is single threaded by design, so there are no
  interleaving cases to cover.
- Persistence. Students and courses live in memory, so there is no storage
  layer to test.
- `toString` output. It is for debugging and no behaviour depends on it.
