# Next Greater Element II

**Source:** [LeetCode 503](https://leetcode.com/problems/next-greater-element-ii/) · **Difficulty:** Medium · **Topic:** [Stack](../../README.md) · **Patterns:** [Monotonic Stack](../../../../Patterns/MonotonicStack.md)

## 1. Problem Statement

You are given an integer array `nums` that is circular: after the last element, the next element is the first one again. For every element, return the first value that is strictly greater than it when you walk to the right from it, wrapping round to the start if needed. If no such value exists, the answer for that element is -1.

**Constraints:**

- `1 <= nums.length <= 10^4`
- `-10^9 <= nums[i] <= 10^9`

These are the long-standing published constraints. The LeetCode page could not be opened while this guide was written, so they were not rechecked against it.

## 2. Examples

**Example 1**

```
Input:  nums = [1, 2, 1]
Output: [2, -1, 2]
```

The first 1 finds 2 right after it. The 2 is the largest value, so nothing is greater. The last 1 has nothing after it, wraps round to the first 1, which is not greater, and then finds the 2.

**Example 2**

```
Input:  nums = [1, 2, 3, 4, 3]
Output: [2, 3, 4, -1, 4]
```

Only the last 3 needs to wrap round. It passes 1, 2 and 3 at the start before reaching the 4.

**Example 3**

```
Input:  nums = [5, 1, 4, 2, 3]
Output: [-1, 4, 5, 3, 5]
```

The 4 and the last 3 have nothing greater to their right in the ordinary sense. Both find the 5 by wrapping round to the start. The 5 is the maximum, so its answer is -1.

## 3. Pattern Recognition

**What is the problem asking?** For each position, find the nearest strictly greater value to its right, where "to the right" continues from the end back to the start, and return that value or -1.

**What clues are present?**

- "The next greater number" for every element is the next greater element question, asked for every position at once.
- The array is circular, so the search for an element may pass the end and continue from index 0, but it never needs more than `n - 1` steps.
- The answer depends only on the first greater value found, not on anything after it.
- A brute-force solution walks right from each element until it finds something greater, which can cost O(n²).

**Which patterns should I consider?** Scanning up to `n - 1` positions from every element with wraparound, running the ordinary next greater loop on a doubled copy of the array, and a [monotonic stack](../../../../Patterns/MonotonicStack.md) that walks the indexes twice without making a copy.

**Why does the chosen pattern fit?** Without the wraparound this is exactly the Monotonic Stack guide's [next greater loop](../../../../Patterns/MonotonicStack.md#how), already used in [Daily Temperatures](../001-daily-temperatures/README.md). After one pass, the indexes still on the stack are the ones that found nothing greater to their right. The only values that could still answer them are the ones before them, at the start of the array. A second pass over the indexes, without pushing anything new, lets those values pop and answer them. This is the guide's circular arrays part, and its [Why it works](../../../../Patterns/MonotonicStack.md#why-it-works) argument still applies because the second pass is just the first pass continued over the next `n` positions.

**Why are the alternatives less suitable?** The brute force is correct but does up to `n - 1` comparisons per element when values repeat or nothing is greater, about 10^8 comparisons for 10^4 equal values. The doubled copy gives the same answers in O(n) time, but it builds a second array of length `2n` and a stack that can hold `2n` indexes. Walking the indexes with `k % n` gives the same effect with no copy.

**What assumptions must hold?** "Greater" means strictly greater, so an equal value does not answer an earlier one. That decides the comparison in the loop. The answer is the value, not the index or the distance, but the stack still stores indexes so that each answer goes into the right slot and equal values at different positions are kept apart.

**How do the constraints influence the choice?** With n up to 10^4, the O(n²) brute force is about 10^8 steps in the worst case, which is slow but may still pass. The O(n) stack is the solution an interviewer expects. Values reach ±10^9, which fits in an `int`, and the algorithm only compares values without adding them, so there is no overflow to worry about. Values can be negative, so -1 can also be a real answer (see Edge Cases).

## 4. Prerequisites

- [Stack](../../README.md): push, pop and peek with `ArrayDeque`.
- [Monotonic Stack](../../../../Patterns/MonotonicStack.md): the next greater loop, why the stack stays sorted, how strictness treats equal values, and the circular arrays part.
- [Daily Temperatures](../001-daily-temperatures/README.md): the same loop on an ordinary array. This problem adds only the wraparound.

## 5. Intuition

Start by ignoring the circle. One left-to-right pass with a monotonic stack answers every element that has a greater value somewhere to its right. What is left on the stack after that pass? The elements that found nothing greater to their right, and their values never increase from bottom to top.

For those elements, the search continues from index 0. So walk the array a second time and keep popping as before. Every element was already pushed in the first pass, so the second pass only answers, it never adds. When the second pass reaches an element's own position again, the element has seen all other values. If it is still on the stack at the end, nothing in the whole array is greater than it, which happens only for copies of the maximum value.

Writing the second pass as indexes `k` from `n` to `2n - 1`, with `i = k % n`, is the same as gluing a copy of the array to its end, without building the copy.

## 6. Brute-Force Approach

For each element, check the next `n - 1` positions in circular order.

```
for i from 0 to n - 1:
    answer[i] = -1
    for step from 1 to n - 1:
        j = (i + step) mod n
        if nums[j] > nums[i]:
            answer[i] = nums[j]
            stop the inner loop
```

When all values are equal, or for the maximum, no inner loop stops early, so the worst case is about n² comparisons. That is O(n²) time and O(1) auxiliary space. `nextGreaterElementsBruteForce` in the solution file is this approach, and the program uses it to check the other two.

## 7. Improved Approach

Build an array `doubled` of length `2n` that holds `nums` twice in a row. In the doubled array, the next `n - 1` positions after index `i` are exactly the circular positions after `i` in `nums`. Run the ordinary next greater loop on `doubled` and keep the first `n` answers.

```
doubled = nums followed by nums
run next greater on doubled
answer = first n entries
```

This is O(n) time and O(n) auxiliary space for the copy, plus a stack that can hold up to `2n` indexes. It is easy to reason about, and `nextGreaterElementsDoubled` in the solution file implements it. The preferred approach is the same idea without the copy.

## 8. Preferred Approach

**Core idea:** Run the next greater loop over `2n` steps, with `i = k % n`. Pop every waiting index whose value is strictly smaller than `nums[i]` and set its answer to `nums[i]`. Push `i` only during the first `n` steps.

**Invariant:** At every step the values at the waiting indexes never increase from bottom to top. After step `k`, each index on the stack has found nothing greater among the positions after it up to position `k` in circular order.

**Why it is correct:** The first `n` steps are the ordinary next greater loop, so every element with a greater value to its right is answered correctly, as the Monotonic Stack guide's [Why it works](../../../../Patterns/MonotonicStack.md#why-it-works) section shows. In the second `n` steps, the loop continues as if the array had been copied after itself. A waiting index `j` is popped by the first value after it, in circular order, that is greater than `nums[j]`, for the same reason as in the first pass: every value between them was no greater than `nums[j]`, otherwise `j` would have been popped earlier. By the time `k` reaches `n + j`, index `j` has been compared with every other position, so an index still on the stack at the end really has no greater value. Pushing again in the second pass is not needed, because every index is already waiting or already answered.

**Steps:**

1. Create `answer` of length `n` filled with -1, and an empty `Deque<Integer> waiting`.
2. For `k` from 0 to `2n - 1`, with `i = k % n`:
   1. While the stack is not empty and `nums[waiting.peek()] < nums[i]`, pop the index and set its answer to `nums[i]`.
   2. If `k < n`, push `i`.
3. Return `answer`.

**Trade-offs:** The loop runs `2n` steps, so it does about twice the work of a single pass. The stack holds up to `n` boxed `Integer` indexes. An `int[]` of size `n` with a `top` counter, like the `IntStack` in the Stack guide, avoids the boxing.

## 9. Dry Run

**Input:** `nums = [5, 1, 4, 2, 3]`

The stack is shown from bottom to top as `index(value)`.

| k | i = k % n | nums[i] | Popped, with answer `nums[i]` | Pushed? | Stack after the step |
|---|---|---|---|---|---|
| 0 | 0 | 5 | none | yes | 0(5) |
| 1 | 1 | 1 | none | yes | 0(5) 1(1) |
| 2 | 2 | 4 | index 1, answer 4 | yes | 0(5) 2(4) |
| 3 | 3 | 2 | none | yes | 0(5) 2(4) 3(2) |
| 4 | 4 | 3 | index 3, answer 3 | yes | 0(5) 2(4) 4(3) |
| 5 | 0 | 5 | index 4, answer 5; index 2, answer 5 | no | 0(5) |
| 6 | 1 | 1 | none | no | 0(5) |
| 7 | 2 | 4 | none | no | 0(5) |
| 8 | 3 | 2 | none | no | 0(5) |
| 9 | 4 | 3 | none | no | 0(5) |

After the first pass (k = 4), three indexes are still waiting: 0 (5), 2 (4) and 4 (3). A one-pass solution would stop here and leave their answers at -1. At `k = 5` the second pass reaches index 0 again, and its 5 pops the 3 and then the 4, newest first. The 5 itself is never popped, because only a strictly greater value could pop it and the array has none. Steps 6 to 9 change nothing.

The result is `[-1, 4, 5, 3, 5]`. Five indexes were pushed and four were popped.

## 10. Java Solution

See [Solution.java](Solution.java). To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
[1, 2, 1] -> [2, -1, 2], other approaches agree: true
[1, 2, 3, 4, 3] -> [2, 3, 4, -1, 4], other approaches agree: true
[5, 1, 4, 2, 3] -> [-1, 4, 5, 3, 5], other approaches agree: true
[7] -> [-1], other approaches agree: true
[5, 5, 5] -> [-1, -1, -1], other approaches agree: true
[2, 2, 3] -> [3, 3, -1], other approaches agree: true
[-3, -1, -2] -> [-1, -1, -1], other approaches agree: true
one pass only, [5, 1, 4, 2, 3] -> [-1, 4, -1, 3, -1]
popping on <=, [5, 5, 5] -> [5, 5, 5]
pushing in both passes, [5, 1, 4, 2, 3] -> [-1, 4, 5, 3, 5], same answers: true, pushes: 10 instead of 5
10^4 decreasing values, first answer -1, second 1000000000, last 1000000000, matches brute force: true
2000 random inputs, all three approaches agree: true
```

The first three lines are the examples above. "Other approaches agree" means the brute force and the doubled copy gave the same answer as the stack. A single element and all-equal values give -1 everywhere without a special case. In `[2, 2, 3]` both 2s wait for the 3, and the 3 finds nothing greater even after wrapping round.

In `[-3, -1, -2]`, the first answer is a real value, -1, which is greater than -3. The other two answers are -1 because the -1 is the maximum and the -2 wraps round to it. The output cannot tell these apart. That is how the problem defines the answer, but it is worth knowing (see Edge Cases).

The "one pass only" line is the ordinary next greater loop. The 4 and the last 3 can only be answered by wrapping round, so they keep -1. The "popping on <=" line shows that counting an equal value as greater turns `[5, 5, 5]` into `[5, 5, 5]` instead of all -1.

The "pushing in both passes" line answers the question of what happens if the `k < n` guard is left out. The answers do not change: an index pushed again in the second pass could only be popped by a greater value to its right before the end of the array, and if one existed, the first copy was already answered by it. The copy only doubles the pushes, from 5 to 10, and makes the stack larger.

The "10^4 decreasing values" line is the largest input: 10^9, 10^9 - 1 and so on. No value is popped in the first pass, so the stack grows to 10^4 entries, and the first step of the second pass pops all but index 0. The last line runs all three approaches on 2000 random arrays with negative values and many repeats.

Runs on Java 8, 11, 17, 21 and 25.

## 11. Complexity Analysis

- **Time:** O(n). The loop runs `2n` steps. Each index is pushed once, in the first pass, and popped at most once, so the inner `while` loop runs at most `n` times across both passes. Every push, pop and comparison is O(1).
- **Auxiliary space:** O(n) for the stack, which holds at most `n` indexes because nothing is pushed in the second pass. The worst case is a strictly decreasing array, where every index is still waiting at the end of the first pass. The `answer` array is also O(n), but it is the required output.

## 12. Edge Cases

- **A single element.** It is pushed, never popped, and its answer is -1. In circular terms its only "next" element is itself, which is not greater.
- **All values equal,** such as `[5, 5, 5]`. Nothing is greater, so every answer is -1. This is where the strictness of the comparison matters.
- **Several copies of the maximum.** None of them is ever popped, so they all keep -1. In `[1, 2, 1, 2]` both 2s keep -1.
- **The answer is only found by wrapping round,** like the 4 and the last 3 in `[5, 1, 4, 2, 3]`. A one-pass solution misses these.
- **Negative values.** -1 is used both as "no greater value" and as a possible real answer. The problem defines it this way. If you need to tell them apart, keep the answer index (with -1 meaning none) and read the value from `nums` afterwards, as the Monotonic Stack guide's example does.
- **Values near ±10^9.** They fit in an `int`, and the algorithm never adds values, so there is no overflow.

## 13. Common Mistakes

- **Running only one pass.** It treats the array as ordinary and leaves every element that needs the wraparound at -1. The program shows `[-1, 4, -1, 3, -1]` for `[5, 1, 4, 2, 3]`.
- **Popping on `<=` instead of `<`.** Equal values then answer each other. The program shows `[5, 5, 5]` becoming `[5, 5, 5]` instead of all -1. Tests with distinct values will not catch this.
- **Pushing in the second pass as well.** The answers stay correct, as the program shows, but the stack can grow to `2n` indexes and the work doubles. The `k < n` guard keeps the stack at `n`.
- **Using `k` instead of `k % n` as the index.** For `k >= n` this reads past the end of the array and throws `ArrayIndexOutOfBoundsException`.
- **Storing values instead of indexes.** Then you know a greater value arrived but not which slot of `answer` to fill.
- **Writing the index or the distance into `answer`.** This problem wants the greater value itself, unlike Daily Temperatures, which wants the distance.

## 14. Interview Follow-ups

- **Return the distance instead of the value.** Store `(i - j + n) % n` for a popped index `j`. Because the circle is walked forwards, `i` can be smaller than `j` in the second pass, which is why `+ n` is needed.
- **Next smaller element in a circular array.** Flip the comparison to `nums[waiting.peek()] > nums[i]`. Everything else stays the same.
- **The answers for a subset of values, looked up from another array.** ([LeetCode 496](https://leetcode.com/problems/next-greater-element-i/), Next Greater Element I). Run the ordinary next greater loop on the main array, store each value's answer in a `HashMap`, and look up the subset.
- **Solve it with the doubled copy.** Some interviewers ask for it first because it is easier to argue. Then ask yourself how to remove the copy, which leads to `k % n`.
- **Previous greater in a circular array.** Run the previous greater loop from the guide over `2n` steps, and record answers only during the second pass, when every index has seen the values before it in circular order.

## 15. Revision Summary

This is next greater element on a circular array. Run the monotonic stack loop over `2n` steps with `i = k % n`, popping every waiting index whose value is strictly smaller and recording `nums[i]` as its answer, and push only during the first pass. The second pass lets values at the start answer elements near the end, and anything left on the stack is a copy of the maximum with answer -1. Each index is pushed once and popped at most once, so it runs in O(n) time with O(n) stack space. Pop on `<`, store indexes, and remember that one pass is not enough.
