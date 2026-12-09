# Linked List Cycle II

**Source:** [LeetCode 142](https://leetcode.com/problems/linked-list-cycle-ii/) · **Difficulty:** Medium · **Topic:** [Linked List](../../README.md) · **Patterns:** [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md), [Hashing](../../../../Patterns/Hashing.md)

## 1. Problem Statement

You are given the head of a singly linked list. Return the node where the cycle begins, or `null` if the list has no cycle. The list must not be modified.

As in [Linked List Cycle](../../Easy/003-linked-list-cycle/README.md), each test is described as an array of values plus an index `pos`: the last node links back to the node at index `pos`, or to `null` when `pos` is `-1`. Your function receives only `head`. It never sees `pos`.

**Constraints:**

- The number of nodes is in the range `[0, 10^4]`.
- `-10^5 <= Node.val <= 10^5`
- `pos` is `-1` or a valid index in the list.

**Follow-up:** can you solve it using O(1) memory?

## 2. Examples

**Example 1**

```
Input:  values = [3, 2, 0, -4], pos = 1
Output: the node at index 1 (value 2)
```

The last node, holding -4, links back to the node holding 2, so the cycle starts there.

**Example 2**

```
Input:  values = [1, 2], pos = 0
Output: the node at index 0 (value 1)
```

The second node links back to the first, so the whole list is the cycle.

**Example 3**

```
Input:  values = [1], pos = -1
Output: null
```

There is no cycle.

## 3. Pattern Recognition

**What is the problem asking?** Linked List Cycle asked whether the walk along `next` ever comes back to a node it has passed. This problem asks for the first node it comes back to. That node is the only one with two incoming links: one from the node before it on the way in, and one from the last node of the cycle.

**What clues are present?**

- It is the same input as Linked List Cycle, a singly linked list that may never end, so you cannot count the nodes or walk to the end first.
- The answer is a node, not a value. Values can repeat, so the node must be found and compared by identity.
- The list must not be modified, which rules out marking visited nodes by changing their values or links.
- The follow-up asks for O(1) memory, which rules out remembering the visited nodes.

**Which patterns should I consider?** A [Hashing](../../../../Patterns/Hashing.md) seen set: walk the list and return the first node that is already in the set. And [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md) in two phases: detect the cycle exactly as in Linked List Cycle, then use the meeting point to find the start.

**Why does the chosen pattern fit?** Phase 1 finds a node inside the cycle without extra memory, and the pattern guide shows that this meeting point is a whole number of laps from the head. Phase 2 uses that fact: a pointer from the head and a pointer from the meeting point, moving one step at a time, reach the start of the cycle together, and cannot meet anywhere before it. The guide's [Finding where the cycle starts](../../../../Patterns/FastAndSlowPointers.md#why-it-works) argument gives the details; this README does not repeat them. The whole method needs four references, which answers the follow-up.

**Why are the alternatives less suitable?** The seen set is correct and short, and it answers the question directly, because the first node seen twice is exactly the start of the cycle. Its cost is one set entry per node, which the follow-up asks you to avoid. Marking nodes also uses O(1) memory but changes the list, which the problem forbids.

**What assumptions must hold?** Nodes are compared with `==`, never by value. In `[7, 7, 7, 7]` with `pos = 2`, every node holds 7, so only identity can say which node is the start. Phase 2 also depends on phase 1 moving `fast` exactly twice as far as `slow`, starting from the same node. If either pointer starts somewhere else, the meeting point is no longer a whole number of laps from the head.

**How do the constraints influence the choice?** At most 10^4 nodes means every approach is fast, so the choice is about memory and about not changing the list. The list can be empty, so `head` may be `null`. The values never matter.

## 4. Prerequisites

- [Linked List](../../README.md): nodes, `next` references, and why `==` is the right test for "same node".
- [Linked List Cycle](../../Easy/003-linked-list-cycle/README.md): phase 1 of this problem is that loop, unchanged.
- [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md): why the pointers meet, and why the second walk stops at the start of the cycle.
- [Hashing](../../../../Patterns/Hashing.md): the seen set used by the first approach.

## 5. Intuition

Call the number of nodes before the cycle `a` and the cycle length `c`. Phase 1 stops after `s` moves, and `s` is a multiple of `c`. So `slow` has walked `s` steps from the head, and walking `a` more steps from there is the same as walking `a` steps from the head and then going round the cycle a whole number of times. Both walks end on the node at position `a`, which is the start of the cycle.

You do not know `a`, and you do not need it. Start one pointer at the head and one at the meeting point and step them together. The first node where they stand together is the answer, and it takes exactly `a` steps.

## 6. Brute-Force Approach: Remember Every Node

Walk the list and add each node to a `HashSet`. The first node that is already in the set is the first node the walk returns to, which is the start of the cycle. If the walk reaches `null`, there is no cycle.

```
visited = empty set of nodes
for each node from head:
    if node is already in visited:
        return node
    add node to visited
return null
```

This is `detectCycleWithSet` in [Solution.java](Solution.java). It is the same loop as in Linked List Cycle, except it returns the repeated node instead of `true`. It visits each of the `n` nodes once and stops on the first repeat, so it takes O(n) time and O(n) extra space.

There is no separate improved approach. Every way of finding the start without a set or without changing the list goes through a meeting point.

## 7. Preferred Approach: Floyd's Two Phases

**Core idea:** Run Floyd's cycle check. If `fast` reaches the end, return `null`. If the pointers meet, start one pointer at the head and one at the meeting point, move both one step at a time, and return the node where they first stand together.

**Invariants:**

- Phase 1: after `k` moves, `slow` has taken `k` steps and `fast` `2k` steps from the head.
- Phase 2: after `j` moves, `fromHead` is at position `j` and `fromMeeting` at position `s + j`, where `s` is the number of phase 1 moves.

**Why it is correct:**

- No cycle: phase 1 is exactly the check from Linked List Cycle, which returns only when `fast` reaches the end. The method returns `null`.
- A cycle: phase 1 stops at a move `s` that is a multiple of `c`. In phase 2, positions `j` and `s + j` are the same node once `j >= a`, because `s` is a whole number of laps. For `j < a`, `fromHead` is still before the cycle and `fromMeeting` is inside it, so they are different nodes. The first `j` where they are the same is therefore `a`, the start of the cycle.

**Steps:**

1. Set `slow = head` and `fast = head`.
2. While `fast != null` and `fast.next != null`:
   1. `slow = slow.next` and `fast = fast.next.next`.
   2. If `slow == fast`:
      1. Set `fromHead = head` and `fromMeeting = slow`.
      2. While `fromHead != fromMeeting`, move each one step.
      3. Return `fromHead`.
3. Return `null`.

When the cycle starts at the head (`a = 0`), the meeting point is the head itself, so the phase 2 loop runs zero times and returns `head`.

**Trade-offs:** O(n) time and O(1) space, and the list is only read. The seen set is simpler to explain and also O(n) time, but stores every node.

## 8. Dry Run

**Input:** `values = [3, 2, 0, -4]`, `pos = 1`. One node comes before the cycle (`a = 1`) and the cycle holds `2, 0, -4` (`c = 3`). Each cell shows the node's value and its index in brackets. The tables were printed from a traced run of the same loops.

Phase 1 is the same as in Linked List Cycle:

| Move | `slow` | `fast` | Same node? |
|---|---|---|---|
| start | 3 [0] | 3 [0] | not checked |
| 1 | 2 [1] | 0 [2] | no |
| 2 | 0 [2] | 2 [1] | no |
| 3 | -4 [3] | -4 [3] | yes: the meeting point is index 3 |

The pointers meet after `s = 3` moves, the first move that is at least `a = 1` and a multiple of `c = 3`. The meeting point is -4, which is inside the cycle but is not where it starts.

Phase 2:

| Move | `fromHead` | `fromMeeting` | Same node? |
|---|---|---|---|
| start | 3 [0] | -4 [3] | no |
| 1 | 2 [1] | 2 [1] | yes: return index 1 |

`fromMeeting` followed the last node's link back to index 1, while `fromHead` stepped from the head to index 1. They meet after `a = 1` move, at the start of the cycle.

The pattern guide's [worked example](../../../../Patterns/FastAndSlowPointers.md#how), `[1, 2, 3, 4, 5, 6]` with the last node linking to 3, shows a longer phase 2: the pointers meet at 5, and phase 2 takes 2 moves to reach 3. The program below checks both results.

## 9. Java Solution

See [Solution.java](Solution.java). `detectCycle` is Floyd's two-phase method and `detectCycleWithSet` the seen set. `meetingPoint` stops after phase 1, to show that the meeting point is not the answer. `build` creates the list from values and `pos`. `name` prints the returned node as its index, found by identity, and its value, because values can repeat and do not say which node came back. The program never prints a cyclic list. To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
[3, 2, 0, -4], pos 1 -> floyd index 1 (value 2), set index 1 (value 2)
[1, 2], pos 0 -> floyd index 0 (value 1), set index 0 (value 1)
[1], pos -1 -> floyd null, set null
[], pos -1 -> floyd null, set null
[1], pos 0 -> floyd index 0 (value 1), set index 0 (value 1)
[1, 2], pos 1 -> floyd index 1 (value 2), set index 1 (value 2)
[1, 2, 3, 4, 5, 6], pos 2 -> floyd index 2 (value 3), set index 2 (value 3)
[7, 7, 7, 7], pos 2 -> floyd index 2 (value 7), set index 2 (value 7)
[1, 2, 3, 4, 5], pos -1 -> floyd null, set null
meeting point on [1, 2, 3, 4, 5, 6], pos 2: index 4 (value 5)
10000 nodes, pos -1 -> floyd null, set null
10000 nodes, pos 0 -> floyd index 0 (value -5000), set index 0 (value -5000)
10000 nodes, pos 5000 -> floyd index 5000 (value 0), set index 5000 (value 0)
10000 nodes, pos 9999 -> floyd index 9999 (value 4999), set index 9999 (value 4999)
```

The first three lines are the problem's examples. In every test the returned index equals `pos`, and both methods agree. `[7, 7, 7, 7]` shows why the index matters: every node holds 7, and only the index says that the start was found. The "meeting point" line uses the pattern guide's example: phase 1 stops on 5 at index 4, while the cycle starts on 3 at index 2. The last four lines use the longest list the constraints allow, with no cycle, the longest cycle, a cycle starting in the middle and a last node that links to itself.

Runs on Java 8, 11, 17, 21 and 25.

## 10. Complexity Analysis

- **Time:** O(n). Phase 1 takes at most `a + c = n` moves when there is a cycle and about `n / 2` when there is not, as shown in [Linked List Cycle](../../Easy/003-linked-list-cycle/README.md#10-complexity-analysis). Phase 2 takes exactly `a` moves, which is less than `n`. Each move is constant work. The seen set visits each node once.
- **Auxiliary space:** O(1) for Floyd's method: four references, whatever the length. O(n) for the seen set, one entry per node.

## 11. Edge Cases

- **Empty list.** `head` is `null`, the phase 1 loop never runs, and the answer is `null`.
- **One node without a cycle.** `fast.next` is `null`, so the answer is `null` after 0 moves.
- **The cycle starts at the head** (`[1, 2]` with `pos = 0`, or 10^4 nodes with `pos = 0`). Here `a = 0`, so the meeting point is the head itself and phase 2 makes no moves.
- **A node that links to itself** (`[1]` with `pos = 0`, or `[1, 2]` with `pos = 1`). The cycle has length 1. Phase 1 meets on that node, and phase 2 walks the nodes before it.
- **Duplicate values.** `[7, 7, 7, 7]` with `pos = 2` returns the node at index 2. Comparing values instead of nodes returns index 0 or 1, depending on the method (see Common Mistakes).

## 12. Common Mistakes

- **Returning the meeting point.** Phase 1 ends on a node inside the cycle, but usually not the first one. The program shows it returning index 4 instead of index 2 for the guide's example, and in Example 1 it would return -4 instead of 2. It happens to be right when the cycle starts at the head, as in Example 2, which can hide the bug.
- **Comparing values instead of nodes.** With `[7, 7, 7, 7]` and `pos = 2`, comparing `val` in both phases returns the head, index 0. A seen set of values returns index 1, the first repeated value, and does the same even when the list has no cycle. Compare and store nodes.
- **Starting the pointers on different nodes.** Some cycle checks start `fast` at `head.next` so that the loop can test `slow != fast` at the top. That is fine for a yes or no answer, but then `fast` is no longer exactly twice as far as `slow`, and the meeting point is not a whole number of laps from the head. Phase 2 from that point can go round forever: on Example 1 the pointers meet at index 2, and the two phase 2 pointers then circle the cycle one node apart and never meet. Start both at `head`.
- **Moving `fromMeeting` two steps in phase 2.** Both phase 2 pointers move one step at a time. The argument needs them to cover the same distance `a`.
- **Breaking the list to find the start.** Setting `next` to `null` or changing values finds the answer, but the problem forbids modifying the list.

## 13. Interview Follow-ups

- **How long is the cycle?** Keep one pointer at the meeting point and walk the other round, counting nodes until it comes back.
- **How many nodes are in the whole list?** The start index from phase 2 is `a`, so the total is `a + c`.
- **Find the Duplicate Number** ([LeetCode 287](https://leetcode.com/problems/find-the-duplicate-number/), Medium). Read the array as links from index `i` to `nums[i]`. The duplicate value is where the cycle starts, found with the same two phases and O(1) extra space.
- **Intersection of Two Linked Lists** ([LeetCode 160](https://leetcode.com/problems/intersection-of-two-linked-lists/), Easy). A different problem with a similar answer: find the first shared node of two lists by walking two pointers that cover equal distances.

## 14. Revision Summary

Run Floyd's cycle check with both pointers starting at the head. If `fast` reaches the end, return `null`. If they meet, start one pointer at the head and one at the meeting point and move both one step at a time; they first stand together at the start of the cycle, because the meeting point is a whole number of laps from the head. It runs in O(n) time with O(1) auxiliary space and only reads the list. A `HashSet` of visited nodes, returning the first repeat, is the simpler O(n) space alternative. Compare nodes by identity, and never return the meeting point itself.
