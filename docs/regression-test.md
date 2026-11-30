# Regression Test Record

Required by the assignment: one test that fails while the defect is present and
passes after the fix, kept in the final suite.

## The defect

**Where:** `RegistrationService.promoteFromWaitlist(String courseCode)`

**What went wrong:** the method enrolled the candidate at the head of the
waitlist but never removed them from the queue, so the student ended up
enrolled *and* still waiting.

Defective version:

```java
String candidateId = course.peekWaitlist();
Student candidate  = students.get(candidateId);

// the removal was missing here

course.addStudent(candidateId);
candidate.addCredits(course.getCredits());
return true;
```

**Why it matters:** the next time a seat opened, the same student sat at the
head of the queue again and was promoted a second time, taking the seat away
from the person who was actually waiting. The enrolled set is a `Set`, so the
duplicate enrollment was silently swallowed and the bug was invisible from the
seat count alone. Only the waitlist state exposed it.

## The test

`Area5WaitlistTest.promotedStudentLeavesTheWaitlist`, tagged `@Tag("regression")`.

Scenario:

1. Course `SWE431` has one seat, taken by student `20210001`
2. Students `20210002` and `20210003` join the waitlist, in that order
3. Student `20210001` withdraws, which frees the seat and triggers promotion

Assertions:

| Assertion | Reason |
| --- | --- |
| `20210002` is enrolled | the first student in line gets the seat |
| `20210002` is **not** waitlisted | this is the assertion the defect breaks |
| waitlist size is 1 | the queue shrank by exactly one |
| `20210003` is at the head | the remaining student moved up |

The second assertion is the one that matters. A test that only checked
`isEnrolled` would have passed against the defective version.

## Reproducing the failure

1. Open `RegistrationService.promoteFromWaitlist`
2. Comment out the line `course.removeFromWaitlist(candidateId);`
3. Run `mvn test`

Result with the defect present:

```
promotedStudentLeavesTheWaitlist  FAILED
  expected: a student who already has a seat must not stay on the waitlist
  but the waitlist still contained 20210002

promotionFollowsFifoOrder         FAILED
  expected waitlist size 1 but was 2
```

Restoring the line makes both tests pass again.

## The fix

The candidate is taken off the queue before the seat is handed out, and the
removal happens whether or not the seat is actually taken, so an ineligible
candidate cannot block the queue forever:

```java
String candidateId = course.peekWaitlist();
Student candidate  = students.get(candidateId);

// The candidate leaves the queue whether or not the seat is taken.
course.removeFromWaitlist(candidateId);

if (candidate == null || !isEligible(candidate, course)) {
    continue;
}
```

## Status

The test stays in the final suite so the defect cannot come back unnoticed.
