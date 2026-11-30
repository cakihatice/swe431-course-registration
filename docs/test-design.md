# Test Design

> **Owner: whole group.** This file is a template. Each member fills in their
> own section. Delete this note when you are done.

## Strategy

Describe, in your own words, the kinds of input the group decided to use and
why. At minimum you should be able to explain what you mean by valid, invalid
and boundary input, and why checking the system state after a call matters as
much as checking the return value.

## Test inventory

One table per area. Fill in your own.

Legend: **V** valid, **I** invalid, **B** boundary, **E** exception,
**S** state change, **P** parameterized.

### Area 1 - Student ID and course code validation

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Area 2 - Eligibility and prerequisites

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Area 3 - Capacity and duplicate enrollment

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Area 4 - Course withdrawal

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Area 5 - Waitlist and promotion

| Test | Kinds | Invocations | Why this input |
| --- | --- | --- | --- |
| | | | |

Subtotal:

### Total

The assignment requires at least 20 invocations and at least 4 per member.

Note on counting: JUnit reports each row of a `@ParameterizedTest` as a
separate invocation. Ask the instructor whether the requirement counts
invocations or test methods, and record the answer here.

## Required elements and where they are

| Requirement | Location |
| --- | --- |
| Parameterized test | |
| Exception assertion | |
| Enrollment decision table | |
| Control-flow graph and basis paths | |
| Regression test | |

## What is deliberately not tested

List anything the group decided to leave out, and say why. Being explicit about
scope is part of a test design - it shows the gaps are deliberate.
