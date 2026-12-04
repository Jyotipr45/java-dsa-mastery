# Middle of the Linked List

**Source:** [LeetCode 876](https://leetcode.com/problems/middle-of-the-linked-list/) · **Difficulty:** Easy · **Topic:** [Linked List](../../README.md) · **Patterns:** [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md)

## 1. Problem Statement

You are given the head of a singly linked list. Return its middle node. If the list has an even number of nodes, there are two middle nodes, and you must return the second one.

The answer is a node of the input list, not a copy. On LeetCode it is shown as the list that starts at that node.

**Constraints:**

- The number of nodes is in the range `[1, 100]`.
- `1 <= Node.val <= 100`

## 2. Examples

**Example 1**

```
Input:  head = 1 -> 2 -> 3 -> 4 -> 5 -> null
Output: 3 -> 4 -> 5 -> null
```

Five nodes have one middle, the third node.

**Example 2**

```
Input:  head = 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null
Output: 4 -> 5 -> 6 -> null
```

Six nodes have two middles, the nodes holding 3 and 4. The problem asks for the second, so the answer is the node holding 4.

## 3. Pattern Recognition

**What is the problem asking?** Find the node that is halfway along a list whose length you do not know, and choose the later one when there are two.

**What clues are present?**

- The input is a singly linked list. You can only move forward, and there is no length field or index.
- The target is a position defined as a fraction of the length (one half), not a fixed distance from either end.
- The problem says exactly which middle it wants for even lengths, which is a hint that the stopping condition matters.

**Which patterns should I consider?** Counting the nodes and then walking halfway (two passes), copying the nodes into an `ArrayList` and indexing it, and [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md): one pointer moves one step while the other moves two.

**Why does the chosen pattern fit?** When the fast pointer has gone the whole way, the slow pointer has gone half the way, so it stands at the middle. The pattern guide's [Why it works](../../../../Patterns/FastAndSlowPointers.md#why-it-works) section explains the step counting and how the loop condition decides which middle you get. With `while (fast != null && fast.next != null)` the slow pointer stops on the second middle, which is exactly what this problem wants. It needs one pass and two references.

**Why are the alternatives less suitable?** Counting first is also O(n) time and O(1) space and is easy to get right, so it is a perfectly good answer. It just walks the first half twice. Copying into an `ArrayList` makes the middle a simple index, `n / 2`, but uses O(n) extra space for one lookup. The fast and slow version matters more for what it leads to: the same loop detects cycles and finds where they start, where counting is not possible because the list never ends.

**What assumptions must hold?** The list must not contain a cycle, which the problem guarantees. The answer must be compared and returned as a node, not by value: in `4 -> 4 -> 4 -> 4`, every node holds 4, and only identity shows that the answer is the third node.

**How do the constraints influence the choice?** With at most 100 nodes, every approach is fast. The choice is about space and about which middle you return. The list always has at least one node, so `head` is never `null`, but the preferred loop handles `null` anyway.

## 4. Prerequisites

- [Linked List](../../README.md): nodes, `next` references and traversal.
- [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md): the middle of a list and which middle each loop condition returns.

## 5. Intuition

Two people walk along the same path from the same start, one twice as fast as the other. When the fast walker reaches the end, the slow walker is halfway. You never need to know how long the path is.

On a list, the fast pointer takes two `next` steps each time the slow pointer takes one. The only question is exactly when to stop. The fast pointer must stop when it cannot take two more steps, and the precise test decides whether the slow pointer ends on the first or the second middle of an even list.

## 6. Brute-Force Approach: Copy the Nodes

Walk the list once and add every node reference to an `ArrayList`. The middle is then at index `n / 2`. Integer division rounds down, which gives index 2 for five nodes (the only middle) and index 3 for six nodes (the second middle).

```
nodes = empty list
for each node from head:
    add node to nodes
return nodes[nodes.size / 2]
```

This is `middleByArrayList` in [Solution.java](Solution.java). It takes O(n) time and O(n) extra space. It is not slow, just wasteful: it stores every node to read one of them.

## 7. Improved Approach: Count, Then Walk

Walk the list once to count the nodes, `n`. Then start again at the head and take `n / 2` steps.

```
length = number of nodes
node = head
repeat length / 2 times:
    node = node.next
return node
```

This is `middleByCounting` in [Solution.java](Solution.java). It takes O(n) time, about `1.5n` steps in total, and O(1) extra space. It is a correct and acceptable answer. The fast and slow version below does the same work in one pass.

## 8. Preferred Approach: Fast and Slow Pointers

**Core idea:** Start `slow` and `fast` at the head. Move `slow` one step and `fast` two steps until `fast` cannot take two more steps. Then `slow` is the second middle.

**Invariant:** After `k` moves, `slow` is at index `k` and `fast` is at index `2k` (or `fast` is `null` because index `2k` is past the end).

**Why it is correct:** Let the list have `n` nodes, at indexes `0` to `n - 1`. The loop keeps going while `fast` and `fast.next` both exist, that is, while `2k + 1 <= n - 1`. It stops at the first `k` with `2k + 1 >= n`, which is `k = n / 2` rounded down. For odd `n = 5`, that is `k = 2`: `fast` is on the last node and `slow` on index 2, the only middle. For even `n = 6`, that is `k = 3`: `fast` has stepped to `null` and `slow` is on index 3, the second middle. Index `n / 2` is exactly the node the problem asks for in both cases, which is also why the counting and `ArrayList` versions use `n / 2`.

**Steps:**

1. Set `slow = head` and `fast = head`.
2. While `fast != null` and `fast.next != null`:
   1. `slow = slow.next`.
   2. `fast = fast.next.next`.
3. Return `slow`.

The order of the two checks in step 2 matters. `fast != null` must come first, so that `fast.next` is only read when `fast` exists. Java's `&&` stops at the first false condition, so the order protects against a `NullPointerException`.

**Trade-offs:** O(n) time, O(1) space and one pass. Counting first is just as good for this problem and some people find it easier to read. Prefer the fast and slow version when you need it as a building block, such as splitting a list for merge sort or checking a palindrome. Those usually need the first middle instead, so check which one the task wants.

## 9. Dry Run

**Input:** `1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null`. Each row shows the state after one move. The table was printed from a traced run of the loop.

| Move | `slow` | `fast` | Check before the next move |
|---|---|---|---|
| start | 1 | 1 | `fast` and `fast.next` (2) exist: move |
| 1 | 2 | 3 | `fast` and `fast.next` (4) exist: move |
| 2 | 3 | 5 | `fast` and `fast.next` (6) exist: move |
| 3 | 4 | `null` | `fast` is `null`: stop |

The loop stops after 3 moves, and `slow` is on the node holding 4, the second middle.

For the odd list `1 -> 2 -> 3 -> 4 -> 5 -> null`, the loop stops after 2 moves. `slow` is on 3 and `fast` is on 5, the last node, so `fast.next` is `null`. In an odd list `fast` stops on the last node, and in an even list it steps past the end. That difference is why both checks are needed.

## 10. Java Solution

See [Solution.java](Solution.java). `middleNode` is the fast and slow version, `middleByCounting` the two-pass version and `middleByArrayList` the copying version. `middleStoppingEarly` uses the other loop condition, kept to show that it returns the first middle. None of the methods change the list. The class has its own small `ListNode`, plus `build` and `toText` helpers. To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
input: 1 -> 2 -> 3 -> 4 -> 5 -> null
  fast and slow: 3 -> 4 -> 5 -> null
  counting:      3 -> 4 -> 5 -> null
  array list:    3 -> 4 -> 5 -> null
input: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null
  fast and slow: 4 -> 5 -> 6 -> null
  counting:      4 -> 5 -> 6 -> null
  array list:    4 -> 5 -> 6 -> null
input: 7 -> null
  fast and slow: 7 -> null
  counting:      7 -> null
  array list:    7 -> null
input: 1 -> 2 -> null
  fast and slow: 2 -> null
  counting:      2 -> null
  array list:    2 -> null
input: 4 -> 4 -> 4 -> 4 -> null
  fast and slow: 4 -> 4 -> null
  counting:      4 -> 4 -> null
  array list:    4 -> 4 -> null
returns the original third node: true
[4, 4, 4, 4] returns node index 2: true
stopping early on [1, 2, 3, 4, 5, 6]: 3
stopping early on [1, 2, 3, 4, 5]: 3
100 nodes -> fast and slow 51, counting 51, array list 51
```

The "stopping early" lines show that the other loop condition gives the same answer for odd lengths but the first middle, 3, for even lengths. The last line uses the longest list the constraints allow, where the second middle of 100 nodes is the 51st node.

Runs on Java 8, 11, 17, 21 and 25.

## 11. Complexity Analysis

- **Time:** O(n). The fast and slow loop runs `n / 2` times, with constant work each time. Counting walks `n` nodes and then `n / 2` more. Copying walks `n` nodes and reads one index.
- **Auxiliary space:** O(1) for the fast and slow and counting versions: two references or a counter, whatever the length. O(n) for the `ArrayList` version, one stored reference per node.

## 12. Edge Cases

- **One node.** `fast.next` is `null`, so the loop never runs, and the head is returned. It is the only middle.
- **Two nodes.** One move: `slow` goes to the second node and `fast` to `null`. The second node is the second middle, as Example 2's rule requires.
- **Duplicate values.** In `4 -> 4 -> 4 -> 4`, the printed list `4 -> 4 -> null` shows that the answer is the third node, and the program checks it by identity. Comparing values could not tell the nodes apart.
- **Empty list.** Not allowed by the constraints, but `middleNode(null)` returns `null` without an exception, because the first check fails. `middleStoppingEarly(null)` would throw a `NullPointerException`.
- **The longest list,** 100 nodes. The answer is the 51st node, index 50.

## 13. Common Mistakes

- **Using the other loop condition.** `while (fast.next != null && fast.next.next != null)` returns the first middle for even lengths: 3 instead of 4 for `1 -> 2 -> 3 -> 4 -> 5 -> 6`. It also fails on an empty list.
- **Checking `fast.next` before `fast`.** `while (fast.next != null && fast != null)` throws a `NullPointerException` on even lengths, when `fast` has stepped past the end.
- **Checking only `fast != null`.** Then `fast.next.next` is read when `fast` is on the last node of an odd list, and `fast.next` is `null`, which throws.
- **Returning a value instead of the node.** The problem asks for the node, and the caller may continue from it, for example to reverse the second half.
- **Walking `n / 2 + 1` steps in the counting version.** It is easy to mix up "the `k`-th node" and "`k` steps from the head". From index 0, `n / 2` steps reach index `n / 2`.

## 14. Interview Follow-ups

- **Return the first middle.** Use `while (fast.next != null && fast.next.next != null)`, or start `fast` at `head.next`. This is the version used to split a list into two halves where the first half is not shorter.
- **Delete the middle node** ([LeetCode 2095](https://leetcode.com/problems/delete-the-middle-node-of-a-linked-list/), Medium). You need the node before the middle, so keep a `previous` reference behind `slow`, or give `fast` a head start of two nodes.
- **Palindrome Linked List** ([LeetCode 234](https://leetcode.com/problems/palindrome-linked-list/), Easy). Find the middle, reverse the second half with [Reverse Linked List](../001-reverse-linked-list/README.md), and compare the two halves.
- **Sort List** ([LeetCode 148](https://leetcode.com/problems/sort-list/), Medium). Merge sort on a list splits it at the first middle on every level.
- **Linked List Cycle** ([LeetCode 141](https://leetcode.com/problems/linked-list-cycle/), Easy). The same two pointers, but compared after every move. If the list has a cycle, they meet.

## 15. Revision Summary

Move `slow` one step and `fast` two steps while `fast` and `fast.next` both exist. When the loop stops, `slow` is at index `n / 2`, the only middle for odd lengths and the second middle for even lengths, which is what this problem wants. The other loop condition returns the first middle instead. It runs in O(n) time with O(1) auxiliary space. Counting the nodes first is equally valid with two passes, and copying them into a list costs O(n) space.
