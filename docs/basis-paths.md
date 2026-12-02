# Control-Flow Graph and Basis Path Analysis

> **Owner: Area 3 – Sude Nur YILDIRIM**

## Method

`RegistrationService.enroll(String studentId, String courseCode)`

It was chosen because it contains several decisions and each one produces a different, observable result.

## 1. Numbered source

| Node | Source Code / Statement |
|---|---|
| N1 | Validate IDs, `findStudent`, `findCourse` |
| D1 | `if (course.isEnrolled(studentId))` |
| R1 | `return ALREADY_ENROLLED` |
| D2 | `if (!isEligible(student, course))` |
| R2 | `return NOT_ELIGIBLE` |
| D3 | `if (credits + course credits > 21)` |
| R3 | `return CREDIT_LIMIT_EXCEEDED` |
| D4 | `if (course.isFull())` |
| D5 | `if (course.isWaitlisted(studentId))` |
| R4 | `return ALREADY_WAITLISTED` |
| B1 | `addToWaitlist` |
| R5 | `return WAITLISTED` |
| B2 | `addStudent` |
| B3 | `addCredits` |
| R6 | `return ENROLLED` |
| X | Exit |

## 2. Control-flow graph

<img width="1342" height="558" alt="CFG" src="https://github.com/user-attachments/assets/5eafaee4-615a-434a-8e2f-42cd8027b8b6" />


### Edge List

| From | To | Condition |
|---|---|---|
| N1 | D1 | Entry |
| D1 | R1 | True |
| D1 | D2 | False |
| D2 | R2 | True |
| D2 | D3 | False |
| D3 | R3 | True |
| D3 | D4 | False |
| D4 | D5 | True |
| D4 | B2 | False |
| D5 | R4 | True |
| D5 | B1 | False |
| B1 | R5 | Sequential |
| B2 | B3 | Sequential |
| B3 | R6 | Sequential |
| R1 | X | Return |
| R2 | X | Return |
| R3 | X | Return |
| R4 | X | Return |
| R5 | X | Return |
| R6 | X | Return |

## 3. Cyclomatic complexity

- Nodes (N) = 16
- Edges (E) = 20
- Predicate nodes (P) = 5

**Using the first formula:**

`V(G) = E - N + 2`

`V(G) = 20 - 16 + 2 = 6`

**Using the second formula:**

`V(G) = P + 1`

`V(G) = 5 + 1 = 6`

Both calculations give the same result.

Therefore, the cyclomatic complexity is **6**, meaning that six independent basis paths are required.

## 4. Independent basis paths

| Path | Node Sequence | Decisions | Outcome |
|---|---|---|---|
| P1 | N1-D1-R1-X | D1 = True | ALREADY_ENROLLED |
| P2 | N1-D1-D2-R2-X | D1 = False, D2 = True | NOT_ELIGIBLE |
| P3 | N1-D1-D2-D3-R3-X | D1 = False, D2 = False, D3 = True | CREDIT_LIMIT_EXCEEDED |
| P4 | N1-D1-D2-D3-D4-B2-B3-R6-X | D1 = False, D2 = False, D3 = False, D4 = False | ENROLLED |
| P5 | N1-D1-D2-D3-D4-D5-R4-X | D1 = False, D2 = False, D3 = False, D4 = True, D5 = True | ALREADY_WAITLISTED |
| P6 | N1-D1-D2-D3-D4-D5-B1-R5-X | D1 = False, D2 = False, D3 = False, D4 = True, D5 = False | WAITLISTED |

Each path introduces at least one new edge that was not used by the previous paths.

## 5. Feasibility and mapping to tests

All six basis paths are feasible because each decision combination can be reached with appropriate inputs.

| Path | Feasible | Why / Why Not | Test That Covers It |
|---|---|---|---|
| P1 | Yes | The student is already enrolled in the course. | `duplicateEnrollmentIsRejected`, `duplicateDoesNotChargeCreditsTwice`, `duplicateOnFullCourseIsStillAlreadyEnrolled` |
| P2 | Yes | The student does not meet the eligibility requirements. | Area 2 eligibility test |
| P3 | Yes | The student's current credits plus course credits exceed 21. | Credit-limit test from another member |
| P4 | Yes | The student is eligible, has enough credit capacity, and the course has a free seat. | `studentIsEnrolledWhenSeatsAreFree`, `lastSeatIsGiven`, `duplicateDoesNotUseUpASeat` |
| P5 | Yes | The course is full and the student is already on the waitlist. | Area 5 waitlist test |
| P6 | Yes | The course is full and the student is not already on the waitlist. | `studentBeyondCapacityGetsNoSeat` |

### Area 3 Test Coverage

The Area 3 tests cover three of the six independent basis paths:

**P1 – Duplicate Enrollment**

- `duplicateEnrollmentIsRejected()`
- `duplicateDoesNotChargeCreditsTwice()`
- `duplicateOnFullCourseIsStillAlreadyEnrolled()`

These tests verify that duplicate enrollment is rejected, credits are not charged twice, and an already enrolled student is not added to the waitlist when the course is full.

**P4 – Successful Enrollment**

- `studentIsEnrolledWhenSeatsAreFree()`
- `lastSeatIsGiven()`
- `duplicateDoesNotUseUpASeat()`

These tests verify successful enrollment when seats are available, including the last available seat.

**P6 – Course Capacity**

- `studentBeyondCapacityGetsNoSeat()`

This test verifies that a student cannot exceed the course capacity and is placed on the waitlist instead. It also checks that no credits are charged.

P2, P3, and P5 belong to other testing areas and are covered by the corresponding group members' tests.

Therefore, Area 3 covers the duplicate enrollment and course capacity paths within its assigned scope.

## 6. Exits that are not in the basis set

Some method calls can throw exceptions before reaching the first decision node.

These include:

| Exception | Cause |
|---|---|
| `ValidationException` | Invalid student ID or course code |
| `NotFoundException` | Student or course cannot be found |

These exceptions are abnormal exits and are not included in the six basis paths because they occur before the decision nodes.

They should be tested separately using `assertThrows`.

The `Area3CapacityTest.java` file focuses on course capacity and duplicate enrollment. It does not contain these exception tests, which are handled separately in the corresponding validation and not-found tests.
