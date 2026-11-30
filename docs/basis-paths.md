# Control-Flow Graph and Basis Path Analysis

> **Owner: Area 3.** This file is a template. Fill it in and delete this note.

## Method

`RegistrationService.enroll(String studentId, String courseCode)`

It was chosen because it contains several decisions and each one produces a
different, observable result.

## 1. Numbered source

Copy the method here and give every statement or block a number (N1, N2, ...).
Group consecutive statements with no branch between them into one node.

```
N1   ...
N2   ...
```

## 2. Control-flow graph

Draw the graph. You can sketch it on paper and photograph it, draw it in
draw.io, or do it in text like this:

```
        N1
         |
        N2
      T / \ F
     N3    N4
```

Then list the edges, which is what you actually count:

| From | To | Condition |
| --- | --- | --- |
| | | |

## 3. Cyclomatic complexity

Count the nodes and edges from your own graph, then compute it twice:

```
V(G) = E - N + 2 = ?
V(G) = P + 1     = ?      (P = number of predicate nodes)
```

If the two numbers disagree, the graph is wrong - usually a missing edge or a
node that should have been split. Fix it before going on.

`V(G)` is the number of independent paths in the basis set.

## 4. Independent basis paths

List exactly `V(G)` paths. Each one must introduce at least one edge that none
of the earlier paths used.

| Path | Node sequence | Decisions | Outcome |
| --- | --- | --- | --- |
| P1 | | | |

## 5. Feasibility and mapping to tests

A path is feasible if some input can actually drive it. A path is infeasible
when two of its decisions contradict each other.

| Path | Feasible | Why / why not | Test that covers it |
| --- | --- | --- | --- |
| P1 | | | |

Say what coverage you reach once all the feasible paths are executed.

## 6. Exits that are not in the basis set

Some calls leave the method by throwing before the first decision is reached.
List them and say which tests cover them, and why they are not part of the
basis set above.
