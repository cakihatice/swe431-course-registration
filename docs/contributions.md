# Contribution Record

Fill in the names and keep this file up to date as work is done. The assignment
asks for a brief record of each member's contribution.

| Member | Name | Area | Test class | Tests written | Other work |
| --- | --- | --- | --- | --- | --- |
| 1 | | Student ID and course code validation | `Area1ValidationTest` | | |
| 2 | | Enrollment eligibility and prerequisites | `Area2EligibilityTest` | | |
| 3 | Sude Nur Yıldırım | Course capacity and duplicate enrollment | `Area3CapacityTest` | 6 new tests + 1 worked example | Capacity boundary tests (`lastSeatIsGiven`, `studentBeyondCapacityGetsNoSeat`) and duplicate enrollment/credit/seat-preservation tests. Wrote `docs/basis-paths.md`. Draw CFG. |
| 4 | Ebrar Sena Kılıçkaya | Course withdrawal | `Area4WithdrawalTest` | 6 new tests + 1 completed example | Documented all 7 test cases in `docs/test-design.md`. All 7 passed after merging into `main`. |
| 5 | Ömer Faruk Soylu | Waitlist and promotion | `Area5WaitlistTest` | 7 new tests + 1 regression test (`promotedStudentLeavesWaitlist`) | Wrote `docs/regression-test.md` (defect, failing run, fix) and the Area 5 section of `docs/test-design.md`. All 9 tests in `Area5WaitlistTest` pass. |

## Shared deliverables

Assign an owner to each of these so nothing is left until the last day.

| Deliverable | Owner | Done |
| --- | --- | --- |
| `docs/decision-table.md` | | |
| `docs/basis-paths.md` (control-flow graph drawing) | Sude Nur Yıldırım | Yes |
| `docs/regression-test.md` | Ömer Faruk Soylu | Yes |
| `docs/test-design.md` | | |
| Coverage report (`mvn clean test`, then `target/site/jacoco/index.html`) | | |
| `README.md` | | |
| Presentation slides | | |

## Presentation plan

15 minutes for the group, about 3 minutes each. Every member explains one test
they designed and why they chose it. The full JUnit suite is run live.

| Member | Test they will present | Minutes |
| --- | --- | --- |
| 1 | | 3 |
| 2 | | 3 |
| 3 | `duplicateOnFullCourseIsStillAlreadyEnrolled` | 3 |
| 4 | `withdrawalIsRejectedInWeekEleven` | 3 |
| 5 | `promotedStudentLeavesWaitlist` (regression test) | 3 |

Leave the last minute for running `mvn test` in front of the class.
