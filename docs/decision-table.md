# Enrollment Decision Table

> **Owner: Area 2.** This file is a template. Fill it in and delete this note.

## What a decision table is

A decision table lists every combination of the conditions a piece of logic
checks, and the action that results from each combination. It is a way of
proving you have not left a combination untested.

With `n` independent yes/no conditions there are `2^n` rules.

## Method

`RegistrationService.isEligible(Student student, Course course)`

## Conditions

Read the method and list every separate thing it checks.

| ID | Condition | Where it is checked |
| --- | --- | --- |
| C1 | | |
| C2 | | |
| C3 | | |

## Action

| ID | Action |
| --- | --- |
| A1 | |

## Table

Add one row per combination. How many rows should there be?

| Rule | C1 | C2 | C3 | A1 |
| --- | --- | --- | --- | --- |
| R1 | | | | |
| R2 | | | | |

## Why the table looks the way it does

Explain in a sentence or two why only some rules produce a positive action.
What does that tell you about how the conditions are combined?

## Are the negative rules redundant?

Several rules will share the same action. Argue whether they are still worth
testing separately. Think about a defect that drops one of the conditions -
which rules would still pass?

## Boundary values

The table records whether a condition holds, not which value makes it hold.
List the boundary values you tested separately and why you picked them.

| Condition | Values tested | Why |
| --- | --- | --- |
| | | |

## Implementation

Name the test that executes this table.
