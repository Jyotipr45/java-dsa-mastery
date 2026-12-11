# Palindrome Linked List

**Source:** [LeetCode 234](https://leetcode.com/problems/palindrome-linked-list/) · **Difficulty:** Easy · **Topic:** [Linked List](../../README.md) · **Patterns:** [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md)

## 1. Problem Statement

You are given the head of a singly linked list. Return `true` if its values read the same from the front and from the back, and `false` otherwise.

**Constraints:**

- The number of nodes is in the range `[1, 10^5]`.
- `0 <= Node.val <= 9`

The official follow-up asks for O(n) time and O(1) extra space.

## 2. Examples

**Example 1**

```
Input:  head = 1 -> 2 -> 2 -> 1 -> null
Output: true
```

Read backwards, the values are `1, 2, 2, 1`, the same as forwards.

**Example 2**

```
Input:  head = 1 -> 2 -> null
Output: false
```

Backwards the values are `2, 1`, which differs from `1, 2`.

## 3. Pattern Recognition

**What is the problem asking?** Compare the first value with the last, the second with the second to last, and so on, on a structure that can only be walked forwards.

**What clues are present?**

- "Reads the same from both ends" is the usual job of two pointers from opposite ends, as in [Valid Palindrome](../../../02-String/Easy/002-valid-palindrome/README.md). A singly linked list has no way to step backwards, so that scan does not work directly.
- The comparison pairs the first half with the second half, so you need to know where the middle is, on a list whose length you do not know.
- The follow-up asks for O(1) extra space, which rules out copying the values somewhere that can be read backwards.

**Which patterns should I consider?** Copying the values into an `ArrayList` and using [Two Pointers](../../../../Patterns/TwoPointers.md) from both ends, pushing the values onto a stack, recursion that compares on the way back, and [Fast and Slow Pointers](../../../../Patterns/FastAndSlowPointers.md) to find the middle followed by [reversing](../001-reverse-linked-list/README.md) the second half in place.

**Why does the chosen pattern fit?** The missing piece is a backwards walk over the second half. Reversing the second half's `next` references gives exactly that, in O(1) space, and then both halves can be walked forwards side by side. To reverse "the second half" you first need its start, which is what the fast and slow pointers find in one pass. This problem needs the first middle for even lengths, so that both halves are the same length; the pattern guide's [Why it works](../../../../Patterns/FastAndSlowPointers.md#why-it-works) section explains how the loop condition chooses between the two middles.

**Why are the alternatives less suitable?** Copying the values is simple, safe and O(n) time, but uses O(n) extra space, which the follow-up does not allow. A stack has the same cost. Recursion looks space-free but keeps one stack frame per node, so it is O(n) space too, and at 10^5 nodes it can throw `StackOverflowError` with the default stack, as [Reverse Linked List](../001-reverse-linked-list/README.md) shows for its recursive version.

**What assumptions must hold?** The list has no cycle. The method is allowed to change the list temporarily. If another thread reads the list at the same time, or the list is shared and must never change, the in-place approach is not safe and the copying approach is the right one.

**How do the constraints influence the choice?** Up to 10^5 nodes means O(n²) comparisons (walking to the `i`-th node from the end each time) would be about 5 × 10^9 steps, which is too slow. Any O(n) approach is fine for time, so the choice is about space and about whether the input may be touched. Values are 0 to 9, so there is no overflow to think about.

## 4. Prerequisites

- [Linked List](../../README.md): nodes, `next` references and traversal.
- [Middle of the Linked List](../002-middle-of-the-linked-list/README.md): the fast and slow loop and which middle each loop condition returns.
- [Reverse Linked List](../001-reverse-linked-list/README.md): the iterative reversal with `previous`, `current` and `next`.

## 5. Intuition

A palindrome check pairs position `i` with position `n - 1 - i`. On an array you put one pointer at each end and move them towards each other. On a singly linked list the right pointer cannot move left.

So change the list so that it can. Cut it in the middle and reverse the second half. Now the old last node is the head of the second half, and walking forwards through it visits the second half from the back. Walk both halves forwards together and compare. When you are done, reverse the second half again so the caller gets back the list it passed in.

## 6. Brute-Force Approach: Copy the Values

Walk the list once and add every value to an `ArrayList<Integer>`. Then check it with two indexes from both ends, the same scan as [Valid Palindrome](../../../02-String/Easy/002-valid-palindrome/README.md).

```
values = empty list
for each node from head:
    add node.val to values
left = 0, right = values.size - 1
while left < right:
    if values[left] != values[right]: return false
    left++, right--
return true
```

This is `isPalindromeByArrayList` in [Solution.java](Solution.java). It takes O(n) time and O(n) extra space, and never touches the list. In an interview it is a good first answer, and it is the right answer when the list must not be changed even for a moment. It fails only the O(1) space follow-up.

The comparison uses `intValue()`. Comparing two `Integer` objects with `!=` compares references, which only happens to work for values from -128 to 127, because Java caches those boxes. With values 0 to 9 it would pass here, but it is a bug waiting for a different input.

## 7. Preferred Approach: Reverse the Second Half

**Core idea:** Find the first middle with fast and slow pointers, reverse the nodes after it, compare the first half with the reversed second half, then reverse the second half back and reattach it.

**Invariant:** During the comparison, after `k` comparisons `left` is at index `k` and `right` is at index `n - 1 - k`, and all earlier pairs were equal.

**Why it is correct:** With `while (fast.next != null && fast.next.next != null)`, the slow pointer, here `firstMiddle`, stops at index `(n - 1) / 2`. For `n = 6` that is index 2, so the second half is indexes 3 to 5, three nodes. For `n = 5` it is index 2, the true middle, and the second half is indexes 3 and 4. In both cases the second half has `n / 2` nodes and the first half has at least that many. Reversing the second half makes it start at index `n - 1`, so walking `right` forwards visits `n - 1, n - 2, ...`, while `left` visits `0, 1, ...`. The loop runs while `right` is not `null`, which is exactly `n / 2` comparisons: every pair `(i, n - 1 - i)` once. For odd lengths the middle value pairs with itself, and it is never compared, which is correct. Reversing again restores every `next` reference in the second half. `firstMiddle.next` was never changed, so it still points to the node that is now the reversed half's tail, which is why the restored head must be reattached.

**Steps:**

1. If `head` is `null`, return `true`.
2. Set `firstMiddle = head` and `fast = head`. While `fast.next != null` and `fast.next.next != null`, move `firstMiddle` one step and `fast` two.
3. `secondHalf = reverse(firstMiddle.next)`.
4. Walk `left` from `head` and `right` from `secondHalf` while `right != null`. If two values differ, record `false` and stop.
5. `firstMiddle.next = reverse(secondHalf)` to put the list back.
6. Return the result.

Step 5 runs whether the answer is `true` or `false`, so the code records the answer and breaks out of the loop instead of returning from inside it.

**Trade-offs:** O(n) time and O(1) extra space, which meets the follow-up. The cost is that the list is changed while the method runs, so it must not be read by anyone else during that time, and the method must not exit early without restoring it. If you cannot guarantee that, copy the values instead.

## 8. Dry Run

**Input:** `1 -> 2 -> 3 -> 3 -> 2 -> 1 -> null`. Nodes are written as index(value), because the values repeat. The tables were printed from a traced run of the code.

Finding the first middle:

| Move | `firstMiddle` | `fast` | Check before the next move |
|---|---|---|---|
| start | 0(1) | 0(1) | `fast.next` 1(2) and `fast.next.next` 2(3) exist: move |
| 1 | 1(2) | 2(3) | `fast.next` 3(3) and `fast.next.next` 4(2) exist: move |
| 2 | 2(3) | 4(2) | `fast.next` 5(1) exists, `fast.next.next` is `null`: stop |

`firstMiddle` is 2(3), the first of the two middle nodes. Reversing from 3(3) gives the second half `5(1) -> 4(2) -> 3(3) -> null`. Node 2(3) still points to 3(3), which is now the last node of the reversed half, so the list from the head reads `0 -> 1 -> 2 -> 3` and stops.

Comparing:

| Comparison | `left` | `right` | Equal? |
|---|---|---|---|
| 1 | 0(1) | 5(1) | yes |
| 2 | 1(2) | 4(2) | yes |
| 3 | 2(3) | 3(3) | yes |

`right` becomes `null`, so the loop ends with `true`. Reversing `5 -> 4 -> 3` again gives `3 -> 4 -> 5`, and `firstMiddle.next = 3(3)` reattaches it. The list is back to its original six nodes in their original order.

## 9. Java Solution

See [Solution.java](Solution.java). `isPalindrome` is the preferred version and `isPalindromeByArrayList` the copying version. `isPalindromeUsingSecondMiddle` and `isPalindromeWithoutRestoring` are kept to show two mistakes. `reverse` is the iterative reversal from Reverse Linked List. The program checks by identity that `isPalindrome` leaves every node in place. To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
input: 1 -> 2 -> 2 -> 1 -> null
  reverse half: true, list unchanged: true
  array list:   true
input: 1 -> 2 -> null
  reverse half: false, list unchanged: true
  array list:   false
input: 1 -> 2 -> 3 -> 2 -> 1 -> null
  reverse half: true, list unchanged: true
  array list:   true
input: 1 -> 2 -> 3 -> 3 -> 2 -> 1 -> null
  reverse half: true, list unchanged: true
  array list:   true
input: 7 -> null
  reverse half: true, list unchanged: true
  array list:   true
input: 4 -> 4 -> null
  reverse half: true, list unchanged: true
  array list:   true
input: 1 -> 2 -> 3 -> 1 -> null
  reverse half: false, list unchanged: true
  array list:   false
input: 1 -> 2 -> 3 -> 4 -> 2 -> 1 -> null
  reverse half: false, list unchanged: true
  array list:   false
input: 0 -> 0 -> 9 -> 0 -> null
  reverse half: false, list unchanged: true
  array list:   false
second middle on [1, 2, 3, 1]: true
second middle on [1, 2, 3, 2, 1]: true
without restoring: true, list is now 1 -> 2 -> 2 -> null
10^5 nodes, palindrome: true, unchanged: true
10^5 nodes, inner value changed: false, unchanged: true, array list: false
```

`[1, 2, 3, 4, 2, 1]` differs only in the inner pair, and `[0, 0, 9, 0]` differs only in the second pair, so a check that skips a pair would get them wrong. The "second middle" lines show that mistake: `[1, 2, 3, 1]` is wrongly reported as a palindrome, while the odd list is still right. The "without restoring" line shows the caller's list after the method returns: the last node is gone. The last two lines use the longest list the constraints allow, once as a palindrome and once with the value at index `n / 2` changed, which is the last pair the loop compares.

Runs on Java 8, 11, 17, 21 and 25.

## 10. Complexity Analysis

- **Time:** O(n). Finding the middle takes about `n / 2` moves, each reversal touches `n / 2` nodes, and the comparison makes at most `n / 2` comparisons. That is about `2n` steps, each constant work. The copying version walks `n` nodes and makes at most `n / 2` comparisons.
- **Auxiliary space:** O(1) for the preferred version: a fixed number of references, whatever the length. The input list itself is not counted, even though it is changed and restored. O(n) for the copying version, one boxed value per node.

## 11. Edge Cases

- **One node.** The middle loop does not run, `firstMiddle` is the head, the second half is empty, and nothing is compared. The answer is `true`, and restoring sets `head.next` back to `null`.
- **Two nodes.** `firstMiddle` is the head and the second half is the second node. `[4, 4]` is `true` and `[1, 2]` is `false`.
- **Odd length.** The middle node stays at the end of the first half and is never compared with anything, which is correct because it pairs with itself.
- **A difference in the inner pair.** `[1, 2, 3, 4, 2, 1]` differs only at indexes 2 and 3. The loop compares that pair last and returns `false`.
- **Empty list.** Not allowed by the constraints, but `isPalindrome(null)` returns `true` without an exception, matching the copying version: an empty sequence reads the same both ways.
- **The longest list,** 10^5 nodes. The reversal is iterative, so there is no recursion depth to worry about.

## 12. Common Mistakes

- **Pairing the second middle with the wrong split.** If you use the `while (fast != null && fast.next != null)` loop from Middle of the Linked List but still reverse from `middle.next`, the second half of an even list is one node short and the inner pair is never compared. `isPalindromeUsingSecondMiddle` returns `true` for `[1, 2, 3, 1]`. Odd lengths are unaffected, which is why this bug survives a quick test on `[1, 2, 3, 2, 1]`. (Reversing from the second middle itself, not the node after it, is a correct variant.)
- **Not restoring the list.** The method returns the right answer, but the caller's list is damaged. After `isPalindromeWithoutRestoring` on `[1, 2, 2, 1]`, the list reads `1 -> 2 -> 2 -> null`: the first middle still points to the old third node, which now ends the reversed half, and the last node can no longer be reached from the head.
- **Returning from inside the comparison loop.** An early `return false` skips the restoring step. Record the answer, break, restore, then return.
- **Looping while `left != null`.** The first half is the longer one for odd lengths, so `right` runs out first and reading `right.val` throws a `NullPointerException`. Let the shorter, reversed half decide when to stop.
- **Comparing `Integer` objects with `==` in the copying version.** It compares references and only works by accident for small values: on `[1000, 7, 7, 1000]` the outer `Integer` objects are different objects, so `==` reports them as different.

## 13. Interview Follow-ups

- **Do not modify the list, even temporarily.** Use the copying version, or a stack of the first half's values filled while finding the middle. Both are O(n) space. Keeping O(1) space without any change means walking from the head to node `n - 1 - i` for every `i`, which is O(n²) time.
- **Recursive solution.** Recurse to the end, keep a `front` reference outside the recursion, and compare on the way back, moving `front` forwards each time. It is short, but uses O(n) stack space.
- **Doubly linked list.** With `prev` references, put one pointer at the head and one at the tail and move them towards each other, exactly like [Valid Palindrome](../../../02-String/Easy/002-valid-palindrome/README.md). No reversal is needed.
- **Reorder List** ([LeetCode 143](https://leetcode.com/problems/reorder-list/), Medium). The same first two steps, first middle and reverse the second half, followed by merging the two halves alternately instead of comparing them.

## 14. Revision Summary

A singly linked list cannot be read backwards, so reverse its second half to make that possible. Find the first middle with `while (fast.next != null && fast.next.next != null)`, reverse the nodes after it, walk both halves forwards while the reversed half lasts, then reverse it back and reattach it so the caller's list is unchanged. It takes O(n) time and O(1) auxiliary space. If the list must not change even temporarily, copy the values and check them with two pointers in O(n) space.
