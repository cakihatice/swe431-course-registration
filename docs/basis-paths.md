# Control-Flow Graph and Basis Path Analysis

Method under analysis: `RegistrationService.enroll(String studentId, String courseCode)`

This method was chosen because it contains five decisions and every one of them
produces a different, observable outcome.

## 1. Numbered source

```
N1   Validator.requireValidStudentId(studentId)
     Validator.requireValidCourseCode(courseCode)
     student = findStudent(studentId)
     course  = findCourse(courseCode)

N2   D1: if (course.isEnrolled(studentId))
N3        return ALREADY_ENROLLED

N4   D2: if (!isEligible(student, course))
N5        return NOT_ELIGIBLE

N6   D3: if (student.getCurrentCredits() + course.getCredits() > MAX_CREDITS)
N7        return CREDIT_LIMIT_EXCEEDED

N8   D4: if (course.isFull())
N9        D5: if (course.isWaitlisted(studentId))
N10           return ALREADY_WAITLISTED
N11        course.addToWaitlist(studentId)
           return WAITLISTED

N12  course.addStudent(studentId)
     student.addCredits(course.getCredits())
     return ENROLLED

N13  exit
```

## 2. Control-flow graph

```
                    N1
                     |
                    N2  (D1 duplicate?)
                  T / \ F
                  N3   N4  (D2 ineligible?)
                   |  T / \ F
                   |  N5   N6  (D3 over credit limit?)
                   |   |  T / \ F
                   |   |  N7   N8  (D4 course full?)
                   |   |   |  T / \ F
                   |   |   |  N9   N12
                   |   |   | T/ \F   |
                   |   |   | N10 N11 |
                   |   |   |  |   |  |
                   +---+---+--+---+--+
                             |
                            N13
```

Edge list:

| From | To | Condition |
| --- | --- | --- |
| N1 | N2 | - |
| N2 | N3 | D1 true |
| N2 | N4 | D1 false |
| N4 | N5 | D2 true |
| N4 | N6 | D2 false |
| N6 | N7 | D3 true |
| N6 | N8 | D3 false |
| N8 | N9 | D4 true |
| N8 | N12 | D4 false |
| N9 | N10 | D5 true |
| N9 | N11 | D5 false |
| N3, N5, N7, N10, N11, N12 | N13 | - |

## 3. Cyclomatic complexity

Nodes `N = 13`, edges `E = 17`, predicate nodes `P = 5` (D1..D5).

```
V(G) = E - N + 2 = 17 - 13 + 2 = 6
V(G) = P + 1     = 5 + 1       = 6
```

Both formulas agree, so the basis set contains **6 independent paths**.

## 4. Independent basis paths

| Path | Node sequence | Decisions | Outcome |
| --- | --- | --- | --- |
| P1 | N1-N2-N3-N13 | D1 = T | `ALREADY_ENROLLED` |
| P2 | N1-N2-N4-N5-N13 | D1 = F, D2 = T | `NOT_ELIGIBLE` |
| P3 | N1-N2-N4-N6-N7-N13 | D1 = F, D2 = F, D3 = T | `CREDIT_LIMIT_EXCEEDED` |
| P4 | N1-N2-N4-N6-N8-N12-N13 | D1 = F, D2 = F, D3 = F, D4 = F | `ENROLLED` |
| P5 | N1-N2-N4-N6-N8-N9-N11-N13 | D1 = F, D2 = F, D3 = F, D4 = T, D5 = F | `WAITLISTED` |
| P6 | N1-N2-N4-N6-N8-N9-N10-N13 | D1 = F, D2 = F, D3 = F, D4 = T, D5 = T | `ALREADY_WAITLISTED` |

## 5. Feasibility and mapping to tests

All six paths are feasible: no two decisions contradict each other, because
each one reads a different piece of state (enrollment set, eligibility,
credit load, seat count, waitlist).

| Path | Feasible | Test that covers it |
| --- | --- | --- |
| P1 | yes | `Area3CapacityTest.duplicateEnrollmentIsRejected` |
| P2 | yes | `Area2EligibilityTest.ineligibleStudentIsNotEnrolled` |
| P3 | yes | TODO 3 in `Area3CapacityTest` (credit limit) |
| P4 | yes | `Area3CapacityTest.capacityBoundary` (first two enrollments) |
| P5 | yes | `Area3CapacityTest.capacityBoundary` (third student) |
| P6 | yes | TODO 2 in `Area3CapacityTest` (already waitlisted) |

Executing these six paths covers every edge of the graph, so branch coverage of
`enroll` reaches 100 percent.

## 6. Paths that leave the method before N2

`requireValidStudentId` and `requireValidCourseCode` throw a
`ValidationException`, and `findStudent` / `findCourse` throw a
`NotFoundException`. These exits are not part of the basis set above because
they leave N1 abnormally, but they still need tests:

- `Area1ValidationTest.requireValidStudentIdThrows`
- `Area3CapacityTest.malformedIdThrowsAndChangesNothing`
- TODO 4 in `Area3CapacityTest` (unknown but well-formed course code)
