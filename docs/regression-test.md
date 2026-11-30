# Regression Test Record

> **Owner: Area 5.** This file is a template. Fill it in and delete this note.

The assignment asks for one test that fails while a defect is present, passes
after the fix, and stays in the final suite.

## The defect

**Where:** which class and method?

**What went wrong:** describe the defect in a sentence. Paste the defective
version of the code:

```java

```

**Why it mattered:** what would a user of the system have noticed? A defect
worth writing a regression test for is one that produces wrong behaviour, not
just untidy code.

**Why it was easy to miss:** this is the interesting part. Did some other
assertion still pass while the defect was present? Would a test that only
checked the return value have caught it?

## The test

Name the test method and the class it lives in.

Scenario, step by step:

1.
2.
3.

Assertions and what each one proves:

| Assertion | Reason |
| --- | --- |
| | |

Say which single assertion is the one that actually catches the defect.

## Reproducing the failure

Give instructions precise enough that someone else can reproduce it:

1.
2.
3.

Paste the failure output, or attach the screenshot you took:

```

```

## The fix

Paste the corrected code and explain why it is correct:

```java

```

## Status

State that the test remains in the final suite and why that matters.
