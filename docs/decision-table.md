# Enrollment Decision Table

Method: `RegistrationService.isEligible(Student student, Course course)`

## Conditions

| ID | Condition | Source |
| --- | --- | --- |
| C1 | The student record is active | `student.isActive()` |
| C2 | GPA reaches the course minimum | `student.getGpa() >= course.getMinGpa()` |
| C3 | Every prerequisite has been completed | `student.hasCompleted(p)` for all `p` |

## Action

| ID | Action |
| --- | --- |
| A1 | Student is eligible (`isEligible` returns `true`) |

## Table

Three independent yes/no conditions give `2^3 = 8` rules. All eight are listed
so that no combination is left untested.

| Rule | C1 active | C2 GPA ok | C3 prereqs ok | A1 eligible |
| --- | --- | --- | --- | --- |
| R1 | Y | Y | Y | **Y** |
| R2 | Y | Y | N | N |
| R3 | Y | N | Y | N |
| R4 | Y | N | N | N |
| R5 | N | Y | Y | N |
| R6 | N | Y | N | N |
| R7 | N | N | Y | N |
| R8 | N | N | N | N |

## Why only R1 is positive

The three conditions are joined by AND, so a single N anywhere is enough to
reject the student. R1 is the only rule where all three hold.

Rules R2 to R8 are not redundant even though they share the same action: each
one exercises a different `return false` statement or a different combination
of them, and a defect that drops one condition (for example an implementation
that forgets the GPA check) would still pass R2 and R5 while failing R3.

## Boundary values used with the table

The table says whether a condition holds, not which value makes it hold. The
boundary values are tested separately:

| Condition | Values tested | Why |
| --- | --- | --- |
| C2 | 1.99 / 2.00 / 2.01 against a 2.00 minimum | 2.00 is where `>=` differs from `>` |
| C3 | zero prerequisites, one of one, one of two | the loop must accept an empty set and reject a partial match |

## Implementation

The table is executed as a parameterized test:
`Area2EligibilityTest.enrollmentDecisionTable`, one invocation per rule.
