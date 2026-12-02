# Regression Test Record

The assignment asks for one test that fails while a defect is present, passes
after the fix, and stays in the final suite.

## The defect

**Where:** `RegistrationService.promoteFromWaitlist(String)`.

**What went wrong:** the line that removes the promoted student from the
waitlist was missing. The student was added to the course but stayed on the
waitlist at the same time. Defective version:

```java
String candidateId = course.peekWaitlist();
Student candidate = students.get(candidateId);

// The candidate leaves the queue whether or not the seat is taken.
// course.removeFromWaitlist(candidateId);      <-- this line was missing

if (candidate == null || !isEligible(candidate, course)) {
    continue;
}
if (candidate.getCurrentCredits() + course.getCredits() > MAX_CREDITS_PER_SEMESTER) {
    continue;
}

course.addStudent(candidateId);
candidate.addCredits(course.getCredits());
return true;
```

**Why it mattered:** a promoted student is listed as enrolled *and* as waiting.
The next time a seat opens, the system looks at the head of the waitlist again
and finds the same student, who is already in the course, so the queue no
longer moves correctly. If the student at the head is not eligible, the loop
never moves past them and the program hangs.

**Why it was easy to miss:** the visible result of a promotion still looked
right. `course.isEnrolled(...)` returned `true`, the enrolled set had the
correct student in it, and the student's credits went up by 3. A test that
only checks "did the student get into the course?" passes. Promotion changes
two collections (the enrolled set and the waitlist), and the defect is only
visible in the second one.

We ran the suite with the defect in place. Seven of the nine tests in
`Area5WaitlistTest` still passed. The only other failure was
`ineligibleCandidateIsSkipped`, and it failed with a timeout, which shows that
something is wrong but not what. No test pointed at the actual cause until we
wrote the regression test.

## The test

`Area5WaitlistTest.promotedStudentLeavesWaitlist()`, tagged `@Tag("regression")`.

Scenario, step by step:

1. `setUp()` creates SWE431 with a single seat and enrolls student 20210001.
2. Student 20210002 tries to enroll, the course is full, so 20210002 goes on the waitlist.
3. Student 20210001 withdraws. A seat opens and 20210002 is promoted automatically.

Assertions and what each one proves:

| Assertion | Reason |
| --- | --- |
| `assertTrue(course.isEnrolled("20210002"))` | The promotion happened at all. This passes even with the defect. |
| `assertFalse(course.isWaitlisted("20210002"))` | The promoted student left the waitlist. |

The second assertion, `assertFalse(course.isWaitlisted("20210002"))`, is the
one that catches the defect.

## Reproducing the failure

1. In `RegistrationService.promoteFromWaitlist`, comment out the line
   `course.removeFromWaitlist(candidateId);`.
2. Run `mvn test` (or right-click `Area5WaitlistTest` > Run As > JUnit Test).
3. `promotedStudentLeavesWaitlist` fails. Restore the line and run again: all tests pass.

Failure output:

```
$ mvn test -Dtest=Area5WaitlistTest
[ERROR] Failures:
[ERROR]   Area5WaitlistTest.promotedStudentLeavesWaitlist:152 a promoted student must not stay on the waitlist ==> expected: <false> but was: <true>
[ERROR] Errors:
[ERROR]   Area5WaitlistTest.ineligibleCandidateIsSkipped ? Timeout ineligibleCandidateIsSkipped() timed out after 2 seconds
[ERROR] Tests run: 9, Failures: 1, Errors: 1, Skipped: 0
[INFO] BUILD FAILURE
```

After restoring the line:

```
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

(Screenshot of the failing run: see the presentation slides.)

## The fix

```java
String candidateId = course.peekWaitlist();
Student candidate = students.get(candidateId);

// The candidate leaves the queue whether or not the seat is taken.
course.removeFromWaitlist(candidateId);
```

The candidate is removed from the waitlist before any check. If they are
promoted they are no longer waiting. If they are skipped they are dropped from
the queue, so the loop always makes progress and moves on to the next student.

## Status

The test stays in the final suite. If someone removes or moves that line
again later, for example while refactoring the loop, the test fails
immediately with a message that names the problem.
