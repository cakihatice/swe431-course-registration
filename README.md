# SWE431 - Course Registration System (JUnit 5 Group Project)

A small course registration system in Java, verified with JUnit 5.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer (or an IDE with Maven support)

## How to run the tests

### Command line

```bash
mvn test
```

### Eclipse

1. `File > Import > Maven > Existing Maven Projects`
2. Select the folder that contains `pom.xml`, click `Finish`
3. Wait for Maven to download JUnit 5 (first run only)
4. Right-click the project > `Run As > JUnit Test`

### VS Code

1. Install the `Extension Pack for Java`
2. `File > Open Folder` and pick the project folder
3. Open the Testing panel in the sidebar and press Run All Tests

## Coverage report

```bash
mvn clean test
```

Then open `target/site/jacoco/index.html` in a browser.

In Eclipse you can also use `Run As > Coverage As > JUnit Test` with EclEmma,
which ships with Eclipse by default.

## Project layout

```
src/main/java/com/swe431/registration/
    Validator.java              Area 1 - ID and course code format rules
    RegistrationService.java    Areas 2-5 - eligibility, capacity, withdrawal, waitlist
    model/
        Student.java
        Course.java
        EnrollmentResult.java
        WithdrawalResult.java
    exception/
        ValidationException.java
        NotFoundException.java

src/test/java/com/swe431/registration/
    Area1ValidationTest.java    Area 1 (complete worked example)
    Area2EligibilityTest.java   Area 2 + the enrollment decision table
    Area3CapacityTest.java      Area 3
    Area4WithdrawalTest.java    Area 4
    Area5WaitlistTest.java      Area 5 + the regression test

docs/
    test-design.md              what is tested and why
    decision-table.md           enrollment decision table
    basis-paths.md              control-flow graph and basis paths for enroll()
    regression-test.md          the defect, the test, and the fix
    contributions.md            per-member contribution record
```

## Business rules

| Rule | Value |
| --- | --- |
| Student ID | exactly 8 digits, first digit not `0` |
| Course code | exactly 3 uppercase letters + exactly 3 digits |
| Credit limit | 21 credits per semester |
| Withdrawal deadline | week 10 (week 11 is already too late) |
| Waitlist order | first in, first out |
| Eligibility | active student AND GPA >= course minimum AND all prerequisites completed |

## Division of work

| Member | Area | Test class |
| --- | --- | --- |
| 1 | Student ID and course code validation | `Area1ValidationTest` |
| 2 | Enrollment eligibility and prerequisites | `Area2EligibilityTest` |
| 3 | Course capacity and duplicate enrollment | `Area3CapacityTest` |
| 4 | Course withdrawal | `Area4WithdrawalTest` |
| 5 | Waitlist and promotion | `Area5WaitlistTest` |

Each test class has a `TODO` block at the bottom listing the tests its owner
still has to write, with the suggested inputs and the reason each one matters.
