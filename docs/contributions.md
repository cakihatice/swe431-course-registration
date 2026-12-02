# Contribution Record

Fill in the names and keep this file up to date as work is done. The assignment
asks for a brief record of each member's contribution.

| Member | Name | Area | Test class | Tests written | Other work |
| --- | --- | --- | --- | --- | --- |
| 1 | Hatice Çakı | Student ID and course code validation | `Area1ValidationTest` | 8 test methods, 18 invocations | Project setup, GitHub repository, Area 1 section of test design |
| 2 | İbrahim Can | Enrollment eligibility and prerequisites | `EligibilityTest` | 15 new test invocations + 1 worked example | Wrote `docs/decision-table.md` and tested all eight eligibility rules, GPA boundary values, courses with no prerequisites, partially completed prerequisites, and enrollment rejection without adding the student to the course roster. |
| 3 | Sude Nur Yıldırım | Course capacity and duplicate enrollment | `Area3CapacityTest` | 6 new tests + 1 worked example | Capacity boundary tests (`lastSeatIsGiven`, `studentBeyondCapacityGetsNoSeat`) and duplicate enrollment/credit/seat-preservation tests. Wrote `docs/basis-paths.md`. Draw CFG. |
| 4 | Ebrar Sena Kılıçkaya | Course withdrawal | `Area4WithdrawalTest` | 6 new tests + 1 completed example | Documented all 7 test cases in `docs/test-design.md`. All 7 passed after merging into `main`. |
| 5 | Ömer Faruk Soylu | Waitlist and promotion | `Area5WaitlistTest` | 7 new tests + 1 regression test (`promotedStudentLeavesWaitlist`) | Wrote `docs/regression-test.md` (defect, failing run, fix) and the Area 5 section of `docs/test-design.md`. All 9 tests in `Area5WaitlistTest` pass. |

## Shared deliverables

Assign an owner to each of these so nothing is left until the last day.

| Deliverable | Owner | Done |
| --- | --- | --- |
| `docs/decision-table.md` | İbrahim Can | Yes |
| `docs/basis-paths.md` (control-flow graph drawing) | Sude Nur Yıldırım | Yes |
| `docs/regression-test.md` | Ömer Faruk Soylu | Yes |
| `docs/test-design.md` | Everybody | |
| Coverage report (`mvn clean test`, then `target/site/jacoco/index.html`) | Hatice Çakı | Yes |
| `README.md` | Hatice Çakı | Yes |
| Presentation slides | Ebrar Sena Kılıçkaya | |

## Presentation plan

15 minutes for the group, about 3 minutes each. Every member explains one test
they designed and why they chose it. The full JUnit suite is run live.

| Member | Test they will present | Minutes |
| --- | --- | --- |
| Hatice Çakı |`lengthBoundary` | 3 |
| İbrahim Can | `enrollRejectsStudentWithMissingPrerequisite` | 3 |
| Sude Nur Yıldırım | `duplicateOnFullCourseIsStillAlreadyEnrolled` | 3 |
| Ebrar Sena Kılıçkaya | `withdrawalIsRejectedInWeekEleven` | 3 |
| Ömer Faruk Soylu | `promotedStudentLeavesWaitlist` (regression test) | 3 |

Leave the last minute for running `mvn test` in front of the class.
