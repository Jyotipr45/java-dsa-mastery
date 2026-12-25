# Monotonic Stack

## What

A monotonic stack is an ordinary stack that is kept sorted. Before a new element is pushed, every element on top that would break the order is popped. Because each popped element is removed at the moment a "better" element arrives, the pops themselves carry the answer.

The pattern answers one family of questions in a single pass: for every position in a sequence, which is the nearest position to its right (or left) holding a greater (or smaller) value? That gives four variants:

- **Next greater:** the first strictly greater value to the right.
- **Next smaller:** the first strictly smaller value to the right.
- **Previous greater:** the first strictly greater value to the left.
- **Previous smaller:** the first strictly smaller value to the left.

Checking every later element for every position takes O(n²). The monotonic stack does it in O(n).

The [Stack topic guide](../DSA/05-Stack/README.md) explains push, pop and peek, why `ArrayDeque` is used as the stack, and already traces a short `nextGreater` method. This guide builds on that example instead of repeating it.

A note on names. Some books call the stack used for next greater a "decreasing" stack, others an "increasing" one, depending on whether they read it from the top or the bottom and which variant they mean. This guide avoids the labels and always says what the values look like from bottom to top.

## When

Consider a monotonic stack when:

- For each element you need the nearest element to one side that is larger or smaller than it, or the distance to it.
- You need how far a value "reaches" in one direction before something blocks it: how many days until a warmer day, how many earlier days had a price no higher than today's.
- You need, for each element, the range in which it is the minimum or the maximum. That range ends at the previous smaller and next smaller elements (or greater, for the maximum).
- A brute-force solution has an inner loop that scans outwards from each position until it finds something bigger or smaller, and n is too large for O(n²).
- You are building a result left to right and a new element should cancel earlier elements that are worse than it, as when removing digits to make the smallest number.

## Why it works

Take next greater as the main case. Scan the array from left to right and keep a stack of indexes that have not found their next greater value yet. Call them the waiting indexes.

**The stack stays sorted.** The values at the waiting indexes never increase from bottom to top. Suppose a waiting index `j` sits below a waiting index `k`, so `j < k`. If `nums[k]` were greater than `nums[j]`, then `k` would be the answer for `j`, and `j` would have been popped when `k` arrived. So `nums[j] >= nums[k]`.

**The pops give the right answers.** When index `i` arrives, the waiting indexes whose value is smaller than `nums[i]` are exactly the ones `i` answers. Because the stack is sorted, they form a block at the top, so popping until the top is no longer smaller finds all of them and nothing else. For each popped index `j`, every index between `j` and `i` held a value no greater than `nums[j]`, otherwise `j` would have been popped earlier. So `i` really is the first greater value to the right of `j`. After the pops, everything left is at least `nums[i]`, so pushing `i` keeps the order.

**Indexes left at the end have no answer.** Nothing to their right was greater, so their answer stays -1.

**The previous-greater view.** The same stack can be read the other way. Scanning left to right, an earlier index `j` with `nums[j] <= nums[i]` can never be the previous greater element for anything after `i`: `i` is closer and at least as large, so it would always be found first. Throwing `j` away is therefore safe. After those pops, whatever is on top is the nearest earlier value that is strictly greater than `nums[i]`, which is the answer for `i`. Then `i` is pushed as a candidate for later positions.

So the stack can be thought of in two ways: as positions still waiting for an answer (next greater, answered when popped) or as candidates that could still be an answer (previous greater, answered from the top after popping). Both views keep the same sorted order.

**Why O(n) despite the inner `while`.** Each index is pushed exactly once and popped at most once. The `while` loop performs one pop per iteration, so across the whole scan it runs at most `n` times in total. Some steps pop many indexes and others pop none, but the total is bounded. This is an amortized argument: the average cost per element is O(1).

**Why store indexes.** Storing indexes rather than values lets you write each answer into the right slot, compute the distance `i - j`, and tell apart equal values at different positions. The value is always available as `nums[index]`.

**Strict or not.** The comparison in the `while` loop decides how equal values are treated. For next strictly greater, pop while `nums[top] < nums[i]`: an equal value does not answer an earlier one, so it waits on the stack above it. Popping on `<=` would report an equal value as "greater". For previous strictly greater, pop while `nums[top] <= nums[i]`, because an equal earlier value is not a valid answer and is blocked by `i` anyway. Swap the comparisons for the smaller variants. When a problem says "greater than or equal", change the strictness to match.

## How

**Next greater (or smaller) to the right**

1. Create an answer array filled with -1 and an empty stack of indexes.
2. Scan `i` from left to right.
3. While the stack is not empty and the value at the top index is smaller than `nums[i]`, pop the top index and record `i` as its answer. For next smaller, pop while the top value is greater.
4. Push `i`.
5. Indexes still on the stack at the end have no answer.

**Previous greater (or smaller) to the left**

1. Create an answer array and an empty stack of indexes.
2. Scan `i` from left to right.
3. While the stack is not empty and the value at the top index is not greater than `nums[i]`, pop it. For previous smaller, pop while the top value is not smaller.
4. The answer for `i` is the top index, or -1 if the stack is empty.
5. Push `i`.

Scanning from right to left swaps the roles: the "previous" loop run backwards finds the next element, and the "next" loop run backwards finds the previous one. Pick whichever direction reads more clearly.

**Circular arrays**

When the search wraps round from the end to the start, run the next-greater loop over `2n` steps with `i = k % n`, and push only during the first `n` steps. The second pass gives the waiting indexes a chance to be answered by values before them.

**Pseudocode**

```
nextGreater(nums):
    answer = array of n values, all -1
    stack = empty stack of indexes
    for i from 0 to n - 1:
        while stack is not empty and nums[top of stack] < nums[i]:
            answer[pop stack] = i
        push i
    return answer

previousGreater(nums):
    answer = array of n values
    stack = empty stack of indexes
    for i from 0 to n - 1:
        while stack is not empty and nums[top of stack] <= nums[i]:
            pop stack
        answer[i] = top of stack, or -1 if the stack is empty
        push i
    return answer
```

**Worked example**

Find the next greater element for `nums = [6, 2, 1, 4, 4, 7, 3]`. The stack is shown from bottom to top as `index(value)`.

| i | nums[i] | Popped (and answered with i) | Stack after pushing i |
|---|---|---|---|
| 0 | 6 | none | 0(6) |
| 1 | 2 | none | 0(6) 1(2) |
| 2 | 1 | none | 0(6) 1(2) 2(1) |
| 3 | 4 | 2, then 1 | 0(6) 3(4) |
| 4 | 4 | none | 0(6) 3(4) 4(4) |
| 5 | 7 | 4, then 3, then 0 | 5(7) |
| 6 | 3 | none | 5(7) 6(3) |

The values on the stack never increase from bottom to top. At `i = 3`, the 4 is greater than the 1 and the 2 on top, so both get index 3 as their answer, and the 6 below them stops the popping. At `i = 4` the second 4 is equal to the top, not greater, so nothing is popped and it waits above the first 4. At `i = 5` the 7 answers three waiting indexes at once. Indexes 5 and 6 are still waiting at the end, so their answer is -1.

The answer indexes are `[5, 3, 3, 5, 5, -1, -1]`, which are the values `[7, 4, 4, 7, 7, -1, -1]`. Seven indexes were pushed and five were popped, never more pops than pushes.

**Java example**

The example implements all four variants, the circular version, the brute force for comparison, and the equal-values mistake. It returns indexes and converts them to values only for printing.

```java
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

public class MonotonicStackDemo {

    // For each index, the index of the first strictly greater value to its
    // right, or -1. The stack holds indexes still waiting for an answer.
    // Their values never increase from bottom to top.
    static int[] nextGreater(int[] nums) {
        int[] answer = new int[nums.length];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            // nums[i] answers every waiting index with a smaller value.
            // Those sit on top, because the stack is sorted.
            while (!waiting.isEmpty() && nums[waiting.peek()] < nums[i]) {
                answer[waiting.pop()] = i;
            }
            waiting.push(i);
        }
        return answer; // indexes left on the stack have no greater value
    }

    // First strictly smaller value to the right: the same loop with the
    // comparison flipped. Values on the stack never decrease.
    static int[] nextSmaller(int[] nums) {
        int[] answer = new int[nums.length];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            while (!waiting.isEmpty() && nums[waiting.peek()] > nums[i]) {
                answer[waiting.pop()] = i;
            }
            waiting.push(i);
        }
        return answer;
    }

    // First strictly greater value to the left. An earlier index whose
    // value is not greater than nums[i] can never be the answer for any
    // later index, because i is closer and at least as large, so it is
    // discarded. Whatever is left on top is the answer for i.
    static int[] previousGreater(int[] nums) {
        int[] answer = new int[nums.length];
        Deque<Integer> candidates = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            while (!candidates.isEmpty() && nums[candidates.peek()] <= nums[i]) {
                candidates.pop();
            }
            answer[i] = candidates.isEmpty() ? -1 : candidates.peek();
            candidates.push(i);
        }
        return answer;
    }

    // First strictly smaller value to the left.
    static int[] previousSmaller(int[] nums) {
        int[] answer = new int[nums.length];
        Deque<Integer> candidates = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            while (!candidates.isEmpty() && nums[candidates.peek()] >= nums[i]) {
                candidates.pop();
            }
            answer[i] = candidates.isEmpty() ? -1 : candidates.peek();
            candidates.push(i);
        }
        return answer;
    }

    // Circular array: after the last index, the search wraps round to the
    // start. Two passes over the indexes let every value see all others.
    // Indexes are pushed only in the first pass.
    static int[] nextGreaterCircular(int[] nums) {
        int n = nums.length;
        int[] answer = new int[n];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int k = 0; k < 2 * n; k++) {
            int i = k % n;
            while (!waiting.isEmpty() && nums[waiting.peek()] < nums[i]) {
                answer[waiting.pop()] = i;
            }
            if (k < n) {
                waiting.push(i);
            }
        }
        return answer;
    }

    // A common mistake: popping on equal values as well. An equal value is
    // then reported as "greater".
    static int[] nextGreaterPoppingEqual(int[] nums) {
        int[] answer = new int[nums.length];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            while (!waiting.isEmpty() && nums[waiting.peek()] <= nums[i]) {
                answer[waiting.pop()] = i;
            }
            waiting.push(i);
        }
        return answer;
    }

    // Brute force for comparison: check every later index. O(n^2).
    static int[] nextGreaterBruteForce(int[] nums) {
        int[] answer = new int[nums.length];
        Arrays.fill(answer, -1);
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if (nums[j] > nums[i]) {
                    answer[i] = j;
                    break;
                }
            }
        }
        return answer;
    }

    // Turns answer indexes into values, keeping -1 for "none".
    static String values(int[] nums, int[] indexes) {
        int[] result = new int[indexes.length];
        for (int i = 0; i < indexes.length; i++) {
            result[i] = indexes[i] == -1 ? -1 : nums[indexes[i]];
        }
        return Arrays.toString(result);
    }

    public static void main(String[] args) {
        int[] nums = {6, 2, 1, 4, 4, 7, 3};
        System.out.println("nums             = " + Arrays.toString(nums));
        System.out.println("next greater     = " + Arrays.toString(nextGreater(nums))
                + " values " + values(nums, nextGreater(nums)));
        System.out.println("next smaller     = " + Arrays.toString(nextSmaller(nums))
                + " values " + values(nums, nextSmaller(nums)));
        System.out.println("previous greater = " + Arrays.toString(previousGreater(nums))
                + " values " + values(nums, previousGreater(nums)));
        System.out.println("previous smaller = " + Arrays.toString(previousSmaller(nums))
                + " values " + values(nums, previousSmaller(nums)));
        System.out.println("brute force      = " + Arrays.toString(nextGreaterBruteForce(nums)));

        int[] next = nextGreater(nums);
        int[] distance = new int[nums.length];
        for (int i = 0; i < nums.length; i++) {
            distance[i] = next[i] == -1 ? 0 : next[i] - i;
        }
        System.out.println("steps to greater = " + Arrays.toString(distance));

        int[] ring = {3, 8, 4, 1, 2};
        System.out.println("circular " + Arrays.toString(ring) + " = "
                + values(ring, nextGreaterCircular(ring)));

        int[] equal = {2, 2, 3};
        System.out.println("next greater of [2, 2, 3] with <  = "
                + values(equal, nextGreater(equal)));
        System.out.println("next greater of [2, 2, 3] with <= = "
                + values(equal, nextGreaterPoppingEqual(equal)));

        System.out.println("next greater of [] = " + Arrays.toString(nextGreater(new int[0])));
        System.out.println("next greater of [9, 7, 5] = "
                + Arrays.toString(nextGreater(new int[] {9, 7, 5})));
    }
}
```

Output:

```
nums             = [6, 2, 1, 4, 4, 7, 3]
next greater     = [5, 3, 3, 5, 5, -1, -1] values [7, 4, 4, 7, 7, -1, -1]
next smaller     = [1, 2, -1, 6, 6, 6, -1] values [2, 1, -1, 3, 3, 3, -1]
previous greater = [-1, 0, 1, 0, 0, -1, 5] values [-1, 6, 2, 6, 6, -1, 7]
previous smaller = [-1, -1, -1, 2, 2, 4, 2] values [-1, -1, -1, 1, 1, 4, 1]
brute force      = [5, 3, 3, 5, 5, -1, -1]
steps to greater = [5, 2, 1, 2, 1, 0, 0]
circular [3, 8, 4, 1, 2] = [8, -1, 8, 2, 3]
next greater of [2, 2, 3] with <  = [3, 3, -1]
next greater of [2, 2, 3] with <= = [2, 3, -1]
next greater of [] = []
next greater of [9, 7, 5] = [-1, -1, -1]
```

The first four answer lines are the four variants on the worked example's array, each shown as indexes and as values. The next greater line matches the table above, and the brute force agrees with it. Each "previous" answer is found by reading the top of the stack after popping, so, for example, both 4s get index 2 (value 1) as their previous smaller element. The first 4 finds the 1 directly on top. The second 4 first pops the first 4, which is equal and so not strictly smaller, and then finds the 1.

The "steps to greater" line is `next[i] - i`, with 0 where there is no greater value. That distance is what problems such as "how many days until a warmer temperature" ask for, and it is the reason the stack stores indexes.

In the circular line, 4 and 3 find 8 only by wrapping round to the start, and 8, the maximum, has no answer even then.

The last lines show the strictness mistake. With `<`, the first 2 in `[2, 2, 3]` waits for the 3. With `<=`, it is popped by the second 2 and reports 2 as its "greater" value. An empty array and a strictly decreasing array both work without special cases: the loop never pops, and every answer stays -1.

## Problem clues

- "Next greater element", "next larger number", "first element to the right that is bigger": next greater.
- "How many days until a warmer day", "how long until the price rises": next greater, and the answer is the distance between indexes.
- "How many consecutive previous days had a price less than or equal to today's" (the stock span): previous greater, and the span is the distance to it.
- "Nearest smaller value to the left": previous smaller.
- "Largest rectangle in a histogram", "the range where this element is the minimum", "sum of the minimums of all subarrays": each element needs both its previous smaller and its next smaller element.
- "The array is circular" combined with any of the above: the two-pass version.
- "Remove k digits to make the smallest number", "smallest subsequence", "remove letters so each appears once in the smallest order": keep a stack sorted while building the answer, popping earlier elements that a smaller new element should replace.

Clues are hints, not rules. Always check that the pattern's assumptions actually hold for the problem. "Greater" in these problems means the nearest greater element by position. If the problem wants the smallest value larger than `x` anywhere in a collection, that is a sorted-order question for binary search or a `TreeMap`, not a monotonic stack. If it wants the maximum of every window of fixed size, elements also leave from the front, which needs a monotonic queue instead.

## Complexity

- **Time:** O(n) for an array of `n` elements. Each index is pushed once and popped at most once, so the inner `while` loop runs at most `n` times across the whole scan. The circular version runs `2n` steps and still pushes each index once, so it is also O(n).
- **Auxiliary space:** O(n) in the worst case for the stack, reached when no element is ever popped, as in a strictly decreasing array for next greater. The answer array is also O(n), but it is the output rather than extra working space.

## Limitations

- It finds the nearest qualifying element by position, one per element. It does not find the k-th greater element, the largest element to the right, or the count of greater elements to the right (that needs a sorted structure such as a Fenwick tree or merge sort).
- It works on a sequence processed in one direction. It does not answer arbitrary queries such as "the first value greater than x after position p" for many different `x` and `p`; a segment tree or sparse table handles those.
- For next greater, an element's answer is known only when a greater element arrives, which may be at the very end. On a stream, the answers for earlier elements can stay open indefinitely. Previous greater, in contrast, answers each element as soon as it arrives, which is why it suits online problems such as the stock span.
- Elements can only leave from the top. When elements must also expire from the bottom, as in a sliding window, a stack is not enough and a deque is needed.
- The comparison must match the problem exactly. Getting the strictness wrong gives wrong answers only when values repeat, so the bug can survive tests that use distinct values.

## Alternatives

| Technique | Use it when | Trade-off |
|---|---|---|
| Brute force, scanning outwards from each element | n is small, or you need a quick reference to test against | O(n²) time in the worst case, such as a decreasing array, but no extra space and nothing to get wrong |
| Monotonic Queue (guide planned) | You need the maximum or minimum of every sliding window | Same amortized O(n), but a deque lets old elements leave from the front |
| Binary search or a `TreeMap` | You need the smallest value greater than `x` in sorted order, not the nearest by position | O(log n) per query, answers a different question |
| Sparse table or segment tree | Many range queries, such as the maximum of any `[l, r]` | O(n log n) or O(n) preprocessing, O(1) or O(log n) per query, much more code |
| [Two Pointers](TwoPointers.md) | Some problems, such as trapping rain water, have both a stack solution and a two-pointer solution | Two pointers can reach O(1) space, but its argument is specific to the problem |

## Practice problems

- [Daily Temperatures](../DSA/05-Stack/Medium/001-daily-temperatures/README.md) (Stack, Medium): next greater, returning the distance, with a run that shows popping on `<=` giving the wrong wait for repeated temperatures.
- [Next Greater Element II](../DSA/05-Stack/Medium/002-next-greater-element-ii/README.md) (Stack, Medium): the circular version, two passes with `i = k % n`, with runs that show one pass missing the wrapped answers.
- [Online Stock Span](../DSA/05-Stack/Medium/003-online-stock-span/README.md) (Stack, Medium): previous greater on a stream, storing `(price, span)` pairs, with a run that shows popping on `<` cutting the span at an equal price.

The [Stack topic guide](../DSA/05-Stack/README.md#java-implementation) also runs `nextGreater` on a second example. These problems from other sources use the pattern directly:

- [Next Greater Element I](https://leetcode.com/problems/next-greater-element-i/) (LeetCode 496, Easy): next greater, looked up through a hash map.
- [Largest Rectangle in Histogram](https://leetcode.com/problems/largest-rectangle-in-histogram/) (LeetCode 84, Hard): previous smaller and next smaller for every bar.

## Quick revision

Keep a stack of indexes whose values stay sorted, and before pushing a new index, pop everything on top that it beats. For next greater, each popped index has just found its answer; for previous greater, the top left after popping is the answer for the new index. It works because a popped element is either answered or can never be an answer again, and the order of the stack means the elements to pop are always on top. Each index is pushed once and popped at most once, so the scan is O(n) time with O(n) stack space. Match the comparison's strictness to the problem, store indexes rather than values, and use a deque instead when elements must leave from the front.
