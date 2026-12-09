# Linked List Cycle

**Source:** [LeetCode 141](https://leetcode.com/problems/linked-list-cycle/) · **Difficulty:** Easy · **Topic:** [Linked List](../../README.md) · **Patterns:** [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md), [Hashing](../../../../Patterns/Hashing.md)

## 1. Problem Statement

You are given the head of a singly linked list. Return `true` if the list contains a cycle and `false` otherwise. A list has a cycle when following `next` from some node eventually leads back to that same node, so the walk never reaches `null`.

The problem describes each test as an array of values plus an index `pos`: the last node links back to the node at index `pos`, or to `null` when `pos` is `-1`. Your function receives only `head`. It never sees `pos`.

**Constraints:**

- The number of nodes is in the range `[0, 10^4]`.
- `-10^5 <= Node.val <= 10^5`
- `pos` is `-1` or a valid index in the list.

**Follow-up:** can you solve it using O(1) memory?

## 2. Examples

**Example 1**

```
Input:  values = [3, 2, 0, -4], pos = 1
Output: true
```

The last node, holding -4, links back to index 1, the node holding 2. The walk goes 3, 2, 0, -4, 2, 0, -4, ... forever.

**Example 2**

```
Input:  values = [1, 2], pos = 0
Output: true
```

The second node links back to the first.

**Example 3**

```
Input:  values = [1], pos = -1
Output: false
```

The only node links to `null`.

## 3. Pattern Recognition

**What is the problem asking?** Decide whether walking forward along `next` ever ends. You cannot just walk until `null` and wait, because in a cyclic list that moment never comes. You need a way to notice that the walk has come back to a node it has already passed.

**What clues are present?**

- The input is a singly linked list, so the only move is forward along `next`.
- The question is about the shape of the links, not about the values. Values can repeat, so a repeated value does not mean a repeated node.
- The list may never end, so any method that first counts the nodes or walks to the end cannot work.
- The follow-up asks for O(1) memory, which rules out remembering the visited nodes.

**Which patterns should I consider?** A [Hashing](../../../../Patterns/Hashing.md) seen set: remember every node visited and stop when one comes up again. And [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md): move one pointer one step and another two steps, and check whether they ever stand on the same node.

**Why does the chosen pattern fit?** If there is no cycle, the fast pointer reaches the end and the answer is `false`. If there is a cycle, both pointers end up going round it, and the fast one gains exactly one node on the slow one each move, so it cannot jump over it and must land on it. The pattern guide's [Why it works](../../../../Patterns/FastAndSlowPointers.md#why-it-works) section gives the full argument: the pointers meet at the first move that is at least the number of nodes before the cycle and a multiple of the cycle length, which is never more than the number of nodes. This needs two references and nothing else, which answers the follow-up.

**Why are the alternatives less suitable?** The seen set is correct, simple and also O(n) time, so it is a fine first answer. Its cost is O(n) extra memory, one entry per node, which is what the follow-up asks you to avoid. Marking visited nodes (for example by changing their values or redirecting their `next`) also uses O(1) memory but destroys the input, which a caller would not expect from a yes or no question.

**What assumptions must hold?** Nodes must be compared by identity (`==`), not by value. In `[7, 7, 7, 7]` with no cycle every node holds 7, and a value comparison would report a cycle. In the seen set, the same applies: store the nodes themselves, not their values. `ListNode` does not override `equals` or `hashCode`, so a `HashSet<ListNode>` compares nodes by identity.

**How do the constraints influence the choice?** At most 10^4 nodes means every approach is fast, so the choice is about memory and about not changing the list. The list can be empty, so `head` may be `null`, and both methods must return `false` for it. The values never matter, so their range needs no care.

## 4. Prerequisites

- [Linked List](../../README.md): nodes, `next` references, and why `==` is the right test for "same node".
- [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md): cycle detection and why the pointers must meet.
- [Hashing](../../../../Patterns/Hashing.md): the seen set used by the first approach.
- [Middle of the Linked List](../002-middle-of-the-linked-list/README.md) uses the same loop without the cycle check.

## 5. Intuition

Picture two runners on a track that may be a straight road or may end in a loop. On a straight road the faster runner simply reaches the end. On a loop, the faster runner keeps lapping and eventually catches the slower one from behind. So "did they ever meet?" answers "is there a loop?".

The faster runner must be compared with the slower one after every move, because a cycle is only proved by actually standing on the same node.

## 6. Brute-Force Approach: Remember Every Node

Walk the list and put each node into a `HashSet`. If adding a node fails because it is already there, the walk has come back round, so there is a cycle. If the walk reaches `null`, there is none.

```
visited = empty set of nodes
for each node from head:
    if node is already in visited:
        return true
    add node to visited
return false
```

This is `hasCycleWithSet` in [Solution.java](Solution.java). It uses `visited.add(node)`, which returns `false` when the node was already present, so the check and the insert are one call. It takes O(n) time, because every node is added once and the first repeated node is found at most one step after the last new one, and O(n) extra space.

There is no separate "improved" approach between this and the preferred one. Counting the nodes first, as in Middle of the Linked List, is not possible here: in a cyclic list the count never ends.

## 7. Preferred Approach: Floyd's Fast and Slow Pointers

**Core idea:** Start `slow` and `fast` at the head. Move `slow` one step and `fast` two steps. After each move, if they are the same node, there is a cycle. If `fast` reaches the end, there is none.

**Invariant:** After `k` moves, `slow` has taken `k` steps and `fast` has taken `2k` steps along the same path from the head.

**Why it is correct:**

- No cycle: `fast` is always ahead of `slow`, so they can only be the same node if the path loops back. `fast` reaches `null` or the last node, the loop stops and the method returns `false`. It never returns `true` by mistake, because two different positions on a path without a cycle are different nodes.
- A cycle: `fast` can never reach `null`, so the loop only ends when they meet. Once both are inside the cycle, the forward distance from `fast` to `slow` shrinks by one each move, so it reaches zero. The [pattern guide](../../../../Patterns/FastAndSlowPointers.md#why-it-works) shows that this happens within the number of nodes.

**Steps:**

1. Set `slow = head` and `fast = head`.
2. While `fast != null` and `fast.next != null`:
   1. `slow = slow.next`.
   2. `fast = fast.next.next`.
   3. If `slow == fast`, return `true`.
3. Return `false`.

The comparison comes after the moves. Both pointers start on the head, so comparing first would report a cycle in every non-empty list. `slow` needs no null check, because `fast` walks the same path ahead of it and reaches the end first.

**Trade-offs:** O(n) time and O(1) space, and the list is not changed. The seen set is easier to explain and does the same amount of walking, but stores every node. Floyd's method also leads straight to the next questions, where the cycle starts and how long it is, using only the meeting point.

## 8. Dry Run

**Input:** `values = [3, 2, 0, -4]`, `pos = 1`. The last node links back to index 1. Each row shows the state after one move, with the node's value and its index in brackets, because values alone cannot tell nodes apart in general. The table was printed from a traced run of the loop.

| Move | `slow` | `fast` | Same node? |
|---|---|---|---|
| start | 3 [0] | 3 [0] | not checked |
| 1 | 2 [1] | 0 [2] | no |
| 2 | 0 [2] | 2 [1] | no |
| 3 | -4 [3] | -4 [3] | yes: return `true` |

At move 2, `fast` went from index 2 to -4 at index 3, and then followed the link back to index 1. From there it is one node behind `slow` going round the cycle `2, 0, -4`. One more move closes that gap.

Here 1 node comes before the cycle and the cycle holds 3 nodes, so the guide's rule predicts the meeting at the first move that is at least 1 and a multiple of 3, which is move 3.

For `[1, 2, 3, 4, 5]` with `pos = -1`, the pointers are at 2 and 3 after move 1 and at 3 and 5 after move 2. Then `fast.next` is `null`, the loop stops after 2 moves, and the method returns `false`.

## 9. Java Solution

See [Solution.java](Solution.java). `hasCycle` is Floyd's method and `hasCycleWithSet` the seen set. `hasCycleComparingFirst` is kept to show what goes wrong when the pointers are compared before they move. `slowMoves` runs the same loop and counts the moves, to show how much work is done. `build` creates the list from values and `pos`, as the problem describes the input. The program never prints a cyclic list, because that would never end; it prints the values and `pos` instead. To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
[3, 2, 0, -4], pos 1 -> floyd true, set true, slow moves 3
[1, 2], pos 0 -> floyd true, set true, slow moves 2
[1], pos -1 -> floyd false, set false, slow moves 0
[], pos -1 -> floyd false, set false, slow moves 0
[1], pos 0 -> floyd true, set true, slow moves 1
[1, 2], pos 1 -> floyd true, set true, slow moves 1
[1, 2, 3, 4, 5, 6], pos 2 -> floyd true, set true, slow moves 4
[1, 2, 3, 4, 5], pos -1 -> floyd false, set false, slow moves 2
[7, 7, 7, 7], pos -1 -> floyd false, set false, slow moves 2
comparing first on [1, 2, 3, 4, 5], pos -1: true
comparing first on [], pos -1: false
10000 nodes, pos -1 -> floyd false, set false, slow moves 5000
10000 nodes, pos 0 -> floyd true, set true, slow moves 10000
10000 nodes, pos 9999 -> floyd true, set true, slow moves 9999
```

The first three lines are the problem's examples. `[1, 2, 3, 4, 5, 6]` with `pos = 2` is the worked example in the pattern guide, and meets after 4 moves there too. The "comparing first" lines show that version calling a plain five-node list cyclic. The last three lines use the longest list the constraints allow: without a cycle `slow` stops after 5000 moves, and with the longest cycle (`pos = 0`) or the shortest (`pos = 9999`, the last node linking to itself) it moves at most as many times as there are nodes.

Runs on Java 8, 11, 17, 21 and 25.

## 10. Complexity Analysis

- **Time:** O(n). Without a cycle, `fast` reaches the end after about `n / 2` moves. With a cycle, the pointers meet at the first move that is at least `a` (the nodes before the cycle) and a multiple of `c` (the cycle length), which is at most `a + c = n`. Each move is constant work. The seen set visits each node once and stops at the first repeat.
- **Auxiliary space:** O(1) for Floyd's method: two references, whatever the length. O(n) for the seen set, one entry per distinct node.

## 11. Edge Cases

- **Empty list.** `head` is `null`, so `fast != null` fails, the loop never runs and the answer is `false`. The seen set's loop also never runs.
- **One node without a cycle.** `fast.next` is `null`, so the answer is `false` after 0 moves.
- **One node linking to itself** (`[1]`, `pos = 0`). After one move both pointers are back on that node, so the answer is `true`.
- **The last node linking to itself** (`[1, 2]`, `pos = 1`, or 10^4 nodes with `pos = 9999`). The cycle has length 1, and the pointers meet as soon as `slow` reaches the last node.
- **Duplicate values.** `[7, 7, 7, 7]` with no cycle returns `false`, because the nodes are compared by identity.

## 12. Common Mistakes

- **Comparing before moving.** Both pointers start at the head, so the first check is always true. The program shows it returning `true` for `[1, 2, 3, 4, 5]` with no cycle.
- **Comparing values instead of nodes.** `slow.val == fast.val` reports a cycle in `[7, 7, 7]` and in `[1, 2, 1, 2, 1]`, neither of which has one. On an even-length list it also throws a `NullPointerException`, because `fast` steps to `null` before the comparison.
- **Storing values in the seen set.** A `Set<Integer>` of values reports a cycle in `[1, 1]` with no cycle. Store the nodes.
- **Checking only `fast != null`.** On a list without a cycle, `fast.next.next` is read when `fast` is on the last node, and `fast.next` is `null`, which throws. The same two checks as in [Middle of the Linked List](../002-middle-of-the-linked-list/README.md) are needed, in the same order.
- **Printing or counting the list to debug it.** In a cyclic list, a loop until `null` never ends. Print the values and `pos` you built it from instead.

## 13. Interview Follow-ups

- **Where does the cycle start?** ([Linked List Cycle II](../../Medium/001-linked-list-cycle-ii/README.md), LeetCode 142, Medium). From the meeting point, move one pointer from the head and one from the meeting point, one step each. They meet at the start of the cycle. The pattern guide explains why.
- **How long is the cycle?** Keep one pointer at the meeting point and walk the other round, counting nodes until it comes back.
- **Happy Number** ([LeetCode 202](https://leetcode.com/problems/happy-number/), Easy). The same detection on a sequence of numbers instead of nodes, where "next" is a function.
- **Find the Duplicate Number** ([LeetCode 287](https://leetcode.com/problems/find-the-duplicate-number/), Medium). Read the array as links from index to value; the duplicate is where the cycle starts.
- **Return the node, not a boolean.** Floyd's method gives a meeting point, which is a node inside the cycle but usually not its start. Say which one you return.

## 14. Revision Summary

Move `slow` one step and `fast` two steps while `fast` and `fast.next` exist, and compare them by identity after every move. If they meet, there is a cycle; if `fast` reaches the end, there is none. Inside a cycle the gap shrinks by one per move, so they always meet within `n` moves. It runs in O(n) time with O(1) auxiliary space. A `HashSet` of visited nodes is the simpler O(n) space alternative. Compare nodes, never values, and never compare before the first move.
