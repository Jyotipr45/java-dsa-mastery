# Reverse Linked List

**Source:** [LeetCode 206](https://leetcode.com/problems/reverse-linked-list/) · **Difficulty:** Easy · **Topic:** [Linked List](../../README.md) · **Technique:** In-place reversal of `next` references

## 1. Problem Statement

You are given the head of a singly linked list. Reverse the list, so that the last node comes first and every node points to the one that used to come before it, and return the head of the reversed list. An empty list is given as `null`.

**Constraints:**

- The number of nodes is in the range `[0, 5000]`.
- `-5000 <= Node.val <= 5000`

The official follow-up asks for both an iterative and a recursive solution.

## 2. Examples

**Example 1**

```
Input:  head = 1 -> 2 -> 3 -> 4 -> 5 -> null
Output: 5 -> 4 -> 3 -> 2 -> 1 -> null
```

The node that held 5 is now the head, and the node that held 1 now points to `null`.

**Example 2**

```
Input:  head = 1 -> 2 -> null
Output: 2 -> 1 -> null
```

**Example 3**

```
Input:  head = null
Output: null
```

An empty list reversed is still empty.

## 3. Pattern Recognition

**What is the problem asking?** Turn every `next` reference around so that the list reads in the opposite order, and return the node that is now first.

**What clues are present?**

- The input is a linked list given only by its head, and you can only move forwards through `next`.
- The answer is the same nodes in a different order, which suggests changing links rather than creating new nodes.
- Changing `current.next` destroys the only reference to the rest of the list, so the order of the updates matters.
- The follow-up asks for an iterative and a recursive version, a hint that both are expected.

**Which patterns should I consider?** Copying the values into an array or stack and writing them back, iterative reversal with three references (`previous`, `current`, `next`), and recursion. None of the guides in the [patterns index](../../../../Patterns/README.md) is a direct fit. This is a basic linked list technique of its own, and it comes back inside many larger problems, such as reversing part of a list, checking whether a list is a palindrome or reordering a list.

**Why does the chosen pattern fit?** Reversing a list is the same as taking nodes off the front of the old list one at a time and adding each to the front of a new list. Adding at the front is the O(1) operation from the [Linked List guide](../../README.md#how-does-it-work). The new list is `previous`, the rest of the old list is `current`, and `next` holds on to the rest while `current.next` is changed. Each node is visited once and no new node is created.

**Why are the alternatives less suitable?** Copying the values uses O(n) extra space and changes the values instead of the links. That matters when nodes carry more data than one number, or when other code holds references to particular nodes. Recursion is short and correct, but it uses O(n) call stack. With at most 5000 nodes that is fine (the program reverses 5000 nodes recursively on every LTS JDK), but on JDK 21 with the default stack size a recursive reversal of 100,000 nodes throws `StackOverflowError` (checked by running it).

**What assumptions must hold?** The list must be singly linked and must not contain a cycle. With a cycle, the loop would never reach `null`. Nothing about the values matters: they are never compared, so negative values and duplicates need no special care.

**How do the constraints influence the choice?** With at most 5000 nodes, every approach here is fast enough, so the choice is about space and about what interviewers want to see. The in-place iterative version is the standard answer because it uses O(1) extra space and works for lists of any length. The values fit easily in an `int`.

## 4. Prerequisites

- [Linked List](../../README.md): nodes, `next` references, inserting at the head, and why you must save a reference before overwriting it.

## 5. Intuition

Imagine a stack of plates. Take the top plate off and start a new pile with it. Take the next plate and put it on top of the new pile. Keep going. When the old pile is empty, the new pile holds the same plates in the opposite order.

A linked list works the same way. The head is the top plate. Taking it off the old list means remembering what comes after it. Putting it on the new list means pointing its `next` at the current front of the new list. After one pass, the new list holds every node, reversed, and its front is the old last node.

## 6. Brute-Force Approach: Copy the Values

Walk the list and push every value onto a stack. Walk it again and pop the values back into the nodes. The last value pushed is popped first, so the values come out reversed.

```
stack = empty
for each node from head:
    push node.val
for each node from head:
    node.val = pop()
return head
```

This takes O(n) time and O(n) extra space for the stack. It is implemented as `reverseByStack` in [Solution.java](Solution.java), and the program uses it to check the other two versions. Its weakness is that it does not really reverse the list: the nodes stay in the same order and only their values move. If an interviewer asks you to reverse the links, or to do it in O(1) space, this does not count.

## 7. Preferred Approach: Iterative Reversal

**Core idea:** Walk the list once with two references, `previous` and `current`. At each node, save `current.next`, point `current.next` back at `previous`, then move both references one step forward.

**Invariant:** At the start of each loop iteration, `previous` is the head of the nodes already reversed (ending in `null`), and `current` is the head of the nodes not reversed yet. Together they contain every node exactly once.

**Why it is correct:** At the start, nothing is reversed: `previous = null` and `current = head`, so the invariant holds. Each iteration moves exactly one node, `current`, from the front of the unreversed part to the front of the reversed part, which keeps the invariant. Saving `next` first is what keeps the unreversed part reachable. Each iteration removes one node from the unreversed part, so after `n` iterations `current` is `null`, and `previous` is the head of the whole reversed list.

**Steps:**

1. Set `previous = null` and `current = head`.
2. While `current != null`:
   1. `next = current.next` (save the rest of the list).
   2. `current.next = previous` (turn this node around).
   3. `previous = current` (the reversed part now starts here).
   4. `current = next` (continue with the rest).
3. Return `previous`.

The order of steps 2.1 and 2.2 is the whole difficulty. If `current.next` is overwritten before it is saved, the only reference to the rest of the list is gone. `reverseWithoutSavingNext` in [Solution.java](Solution.java) makes that mistake: on `1 -> 2 -> 3 -> 4 -> 5` it returns `1 -> null`, and the other four nodes are lost.

**Trade-offs:** O(n) time and O(1) extra space, with no recursion depth limit. The only cost is that it is easy to get the update order wrong, so it is worth practising until the four lines feel natural.

## 8. Alternative: Recursive Reversal

Trust the function to reverse everything after `head`. Then only `head` is left to fix. Before the call, `head.next` was the second node. After the call that node is the tail of the reversed rest, and `head.next` still refers to it. So `head.next.next = head` attaches `head` after it, and `head.next = null` makes `head` the new tail.

```
reverse(head):
    if head is null or head.next is null:
        return head
    newHead = reverse(head.next)
    head.next.next = head
    head.next = null
    return newHead
```

For `1 -> 2 -> 3`, the calls go down to `reverse(3)`, which returns node 3 because it has no next node. Back in `reverse(2)`, `2.next` is node 3, so `3.next = 2` and `2.next = null`, giving `3 -> 2 -> null`. Back in `reverse(1)`, `1.next` is node 2, so `2.next = 1` and `1.next = null`, giving `3 -> 2 -> 1 -> null`. Every call returns the same `newHead`, node 3.

This is `reverseListRecursive` in [Solution.java](Solution.java). It takes O(n) time and O(n) space for the `n` stack frames. It is a good exercise in trusting recursion, which the [Recursion](../../../08-Recursion/README.md) topic builds on, but prefer the iterative version when the list can be long.

## 9. Dry Run

**Input:** `1 -> 2 -> 3 -> 4 -> 5 -> null`, iterative version. Each row shows the state after one loop iteration.

| Iteration | `next` saved | `current.next` set to | `previous` (reversed part) | `current` (rest) |
|---|---|---|---|---|
| start | | | `null` | `1 -> 2 -> 3 -> 4 -> 5 -> null` |
| 1 | 2 | `null` | `1 -> null` | `2 -> 3 -> 4 -> 5 -> null` |
| 2 | 3 | 1 | `2 -> 1 -> null` | `3 -> 4 -> 5 -> null` |
| 3 | 4 | 2 | `3 -> 2 -> 1 -> null` | `4 -> 5 -> null` |
| 4 | 5 | 3 | `4 -> 3 -> 2 -> 1 -> null` | `5 -> null` |
| 5 | `null` | 4 | `5 -> 4 -> 3 -> 2 -> 1 -> null` | `null` |

After iteration 5, `current` is `null`, so the loop ends and the method returns `previous`, the node holding 5.

In iteration 1, the node holding 1 points to `null`, because it will be the last node. In every later iteration, the node at `current` is pointed back at the node before it, and the two parts always hold all five nodes between them. No node is created or copied. The program checks this: after reversing `1 -> 2 -> 3`, the old head is the tail, and its `next` is `null`.

## 10. Java Solution

See [Solution.java](Solution.java). `reverseList` is the iterative version, `reverseListRecursive` the recursive one and `reverseByStack` the value-copying baseline. `reverseWithoutSavingNext` is the common bug, kept to show its result. The class has its own small `ListNode`, plus `build` and `toText` helpers to create and print lists. Each method changes the list it is given, so every call gets a freshly built list. To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
input: 1 -> 2 -> 3 -> 4 -> 5 -> null
  iterative: 5 -> 4 -> 3 -> 2 -> 1 -> null
  recursive: 5 -> 4 -> 3 -> 2 -> 1 -> null
  stack:     5 -> 4 -> 3 -> 2 -> 1 -> null
input: 1 -> 2 -> null
  iterative: 2 -> 1 -> null
  recursive: 2 -> 1 -> null
  stack:     2 -> 1 -> null
input: null
  iterative: null
  recursive: null
  stack:     null
input: 7 -> null
  iterative: 7 -> null
  recursive: 7 -> null
  stack:     7 -> null
input: -5000 -> 0 -> 5000 -> null
  iterative: 5000 -> 0 -> -5000 -> null
  recursive: 5000 -> 0 -> -5000 -> null
  stack:     5000 -> 0 -> -5000 -> null
old head is now the tail: true
without saving next: 1 -> null
5000 nodes -> iterative starts 5000 -> 4999, recursive starts 5000 -> 4999, same: true
```

The last line uses the longest list the constraints allow. Both versions agree, and the recursion, 5000 calls deep, runs with the default stack size.

Runs on Java 8, 11, 17, 21 and 25.

## 11. Complexity Analysis

- **Time:** O(n) for all three versions. The iterative and recursive versions handle each node once, with a constant number of reference changes. The stack version walks the list twice.
- **Auxiliary space:** O(1) for the iterative version: three references, whatever the length of the list. O(n) for the recursive version, one stack frame per node. O(n) for the stack version, one stored value per node.

## 12. Edge Cases

- **Empty list.** `head` is `null`, the loop never runs, and the method returns `previous`, which is `null`. The recursive version returns `head` straight away.
- **One node.** The loop runs once, points the node at `null` (where it already pointed) and returns it.
- **Two nodes.** The smallest case where links actually change, as in Example 2.
- **Negative values and duplicates.** Values are never compared, so `-5000 -> 0 -> 5000` is reversed like any other list.
- **The longest list,** 5000 nodes. The iterative version is unaffected. The recursive version goes 5000 calls deep, which works with the default stack, but it would not for much longer lists.

## 13. Common Mistakes

- **Not saving `next` before changing `current.next`.** This is the classic bug. On `1 -> 2 -> 3 -> 4 -> 5` it returns `1 -> null` and loses the rest of the list.
- **Returning `head` instead of `previous`.** After the loop, `head` still refers to the old first node, which is now the last node, so the result looks like a one-node list.
- **Starting `previous` at `head` instead of `null`.** The old head must become the tail and point to `null`. Starting at `head` makes the first iteration point the old head at itself, so the reversed list ends in a cycle and printing it never ends.
- **Forgetting `head.next = null` in the recursive version.** The old first and second nodes then point at each other, forming a cycle.
- **Testing only with one long example.** Check `null`, one node and two nodes. They catch most mistakes in the loop condition and the return value.

## 14. Interview Follow-ups

- **Reverse Linked List II** ([LeetCode 92](https://leetcode.com/problems/reverse-linked-list-ii/), Medium). Reverse only positions `left` to `right`. Use a dummy node, walk to the node before `left`, reverse that stretch with the same loop, then reconnect both ends.
- **Palindrome Linked List** ([LeetCode 234](https://leetcode.com/problems/palindrome-linked-list/), Easy). Find the middle with [fast and slow pointers](../../../../Patterns/FastAndSlowPointers.md), reverse the second half, and compare it with the first half in O(1) extra space.
- **Reverse Nodes in k-Group** ([LeetCode 25](https://leetcode.com/problems/reverse-nodes-in-k-group/), Hard). Reverse every block of `k` nodes. The same loop runs on each block, and the hard part is reconnecting the blocks.
- **Doubly linked list.** Swap `prev` and `next` in every node, and the old tail becomes the head.
- **Do not change the input.** If the original list must stay intact, build a new list by adding a copy of each node at the front. That costs O(n) extra space.

## 15. Revision Summary

Reversing a list means moving each node from the front of the old list to the front of a new one. Keep `previous` (the reversed part) and `current` (the rest), and in each step save `current.next`, point it at `previous`, then move both forward. Return `previous`. This runs in O(n) time with O(1) auxiliary space. The recursive version is shorter but uses O(n) stack, and copying the values reverses the values rather than the links.
