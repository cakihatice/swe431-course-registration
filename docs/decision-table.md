# Enrollment Decision Table

## What a decision table is

A decision table lists the outcome for every combination of conditions. The
three independent yes/no conditions below give `2^3 = 8` rules.

## Method

`RegistrationService.isEligible(Student student, Course course)`

## Conditions

| ID | Condition | Where it is checked |
| --- | --- | --- |
| C1 | The student is active. | `student.isActive()` |
| C2 | The student's GPA meets or exceeds the course minimum. | The guard rejects `student.getGpa() < course.getMinGpa()`. |
| C3 | The student has passed every required prerequisite. | `student.hasCompleted(prerequisite)` for each entry in `course.getPrerequisites()`. |

## Action

| ID | Action |
| --- | --- |
| A1 | Return whether the student is eligible for the course. |

## Table

| Rule | C1 | C2 | C3 | A1 |
| --- | --- | --- | --- | --- |
| R1 | `true` | `true` | `true` | `true` |
| R2 | `true` | `true` | `false` | `false` |
| R3 | `true` | `false` | `true` | `false` |
| R4 | `true` | `false` | `false` | `false` |
| R5 | `false` | `true` | `true` | `false` |
| R6 | `false` | `true` | `false` | `false` |
| R7 | `false` | `false` | `true` | `false` |
| R8 | `false` | `false` | `false` | `false` |

## Why the table looks the way it does

Eligibility requires C1 AND C2 AND C3. Only R1 satisfies all three; a single
failed condition is enough to make the student ineligible.

## Are the negative rules redundant?

The rules with exactly one failed condition show that each check is necessary:

- **R2** fails only C3. Removing the prerequisite check would incorrectly return `true`.
- **R3** fails only C2. Removing the minimum GPA check would incorrectly return `true`.
- **R5** fails only C1. Removing the active-status check would incorrectly return `true`.

Each of these rules expects `false`, so the incorrect `true` fails the test.
Rules with multiple failed conditions could still return `false` after one
check is removed because another condition would still block eligibility.

## Boundary values

`Area2EligibilityTest.minimumGpaBoundary` keeps the student active and SWE211
completed so that only GPA varies around SWE431's 2.00 minimum.

| GPA | Expected eligibility | Why |
| --- | --- | --- |
| 1.99 | `false` | Just below the minimum. |
| 2.00 | `true` | Exactly at the minimum; verifies that equality is accepted. |
| 2.01 | `true` | Just above the minimum. |

## Implementation

`Area2EligibilityTest.eligibilityDecisionTable` runs one `@CsvSource` row per
rule in R1–R8 order. It uses SWE431 with a 2.00 GPA minimum and SWE211 as its
prerequisite. GPAs of 3.00 and 1.50 make C2 pass and fail, respectively; passing
or omitting SWE211 controls C3.
