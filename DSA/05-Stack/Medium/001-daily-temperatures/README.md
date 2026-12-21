# Daily Temperatures

**Source:** [LeetCode 739](https://leetcode.com/problems/daily-temperatures/) · **Difficulty:** Medium · **Topic:** [Stack](../../README.md) · **Patterns:** [Monotonic Stack](../../../../Patterns/MonotonicStack.md)

## 1. Problem Statement

You are given an array `temperatures`, where `temperatures[i]` is the temperature on day `i`. For every day, return how many days you have to wait after it to get a strictly warmer temperature. If no later day is warmer, the answer for that day is 0.

**Constraints:**

- `1 <= temperatures.length <= 10^5`
- `30 <= temperatures[i] <= 100`

These are the long-standing published constraints. The LeetCode page could not be opened while this guide was written, so they were not rechecked against it.

## 2. Examples

**Example 1**

```
Input:  temperatures = [73, 74, 75, 71, 69, 72, 76, 73]
Output: [1, 1, 4, 2, 1, 1, 0, 0]
```

Day 2 is 75. Days 3, 4 and 5 are colder (71, 69, 72), and day 6 is 76, so day 2 waits 6 - 2 = 4 days. Days 6 and 7 have no warmer day after them, so their answers are 0.

**Example 2**

```
Input:  temperatures = [30, 40, 50, 60]
Output: [1, 1, 1, 0]
```

The temperature rises every day, so every day except the last waits one day.

**Example 3**

```
Input:  temperatures = [30, 60, 90]
Output: [1, 1, 0]
```

## 3. Pattern Recognition

**What is the problem asking?** For each position, find the nearest position to its right with a strictly greater value, and return the distance between them, or 0 if there is none.

**What clues are present?**

- "How many days until a warmer day" asks, for every element, about the first larger element to its right. That is the next greater element, measured as a distance.
- The answer for a day depends only on the nearest warmer day, not on how much warmer it is or on anything after it.
- A brute-force solution has an inner loop that walks right from each day until it finds something warmer, and with up to 10^5 days that inner loop can cost O(n²).

**Which patterns should I consider?** Scanning forward from every day, a right-to-left scan that remembers the next index of each temperature (possible only because the range of temperatures is small), and a [monotonic stack](../../../../Patterns/MonotonicStack.md) of the days still waiting for a warmer day.

**Why does the chosen pattern fit?** This is the next greater element problem with one change: the answer is `i - day` instead of the warmer value. The Monotonic Stack guide's [next greater loop](../../../../Patterns/MonotonicStack.md#how) does exactly this, and its "steps to greater" output line is this problem's answer. The stack holds the days that have not found a warmer day yet. When a warmer day arrives, every colder day waiting on top has found its answer. The guide's [Why it works](../../../../Patterns/MonotonicStack.md#why-it-works) section explains why those days are always on top and why each day is pushed and popped only once.

**Why are the alternatives less suitable?** Scanning forward from every day is simple and correct, but on a long run of equal or falling temperatures each day scans to the end, which is O(n²). The next-index table is O(71 · n) because it checks every warmer temperature for every day. That is fast here, but it depends on the range 30 to 100 and stops working if temperatures can be any `int`.

**What assumptions must hold?** "Warmer" means strictly warmer, so a day with the same temperature does not count. That decides the comparison in the loop. The answer is a distance, so the stack must store indexes, not temperatures.

**How do the constraints influence the choice?** With n up to 10^5, the O(n²) scan can do about 5 · 10^9 comparisons on a flat or falling input, which is too slow. Both O(n) and O(71 · n) are fine. The small value range is what makes the table approach possible at all.

## 4. Prerequisites

- [Stack](../../README.md): push, pop and peek with `ArrayDeque`, and the short `nextGreater` example in its [Java implementation](../../README.md#java-implementation).
- [Monotonic Stack](../../../../Patterns/MonotonicStack.md): why the stack stays sorted, why each index is popped at most once, and how the strictness of the comparison treats equal values.

## 5. Intuition

Read the days from left to right. A day cannot know its answer when you reach it, because the warmer day is still in the future. So put it aside and keep it waiting.

Which days are waiting? If a colder day comes after a warmer one, the colder one has not been answered, and neither has the warmer one. If a warmer day comes after a colder one, the colder one has just been answered. So the waiting days always get colder (or stay equal) from the oldest to the newest. When today's temperature arrives, the waiting days it beats are exactly the newest ones, the coldest. Remove them from the newest end, record the distance for each, and stop at the first waiting day that is at least as warm as today. Then today joins the waiting days.

Removing from the newest end is last in, first out, so the waiting days live on a stack.

## 6. Brute-Force Approach

For each day, walk forward until you find a warmer day.

```
for i from 0 to n - 1:
    answer[i] = 0
    for j from i + 1 to n - 1:
        if temperatures[j] > temperatures[i]:
            answer[i] = j - i
            stop the inner loop
```

When temperatures fall or stay flat, no inner loop stops early, so it does about n² / 2 comparisons. That is O(n²) time and O(1) auxiliary space. `dailyTemperaturesBruteForce` in the solution file is this approach, and the program uses it to check the other two on every sample.

## 7. Improved Approach

The temperatures can only be 30 to 100, which allows a different idea. Scan the days from right to left, and keep a table `nextIndexOf[t]`: the nearest index to the right of the current day where temperature `t` appears. For day `i`, look at every temperature warmer than `temperatures[i]`, take the smallest index among them, and the answer is that index minus `i`. Then record `i` as the nearest index of its own temperature.

```
nextIndexOf[30..100] = "not seen"
for i from n - 1 down to 0:
    nearest = smallest nextIndexOf[t] for t from temperatures[i] + 1 to 100
    answer[i] = nearest - i, or 0 if nothing warmer was seen
    nextIndexOf[temperatures[i]] = i
```

Each day checks at most 70 warmer temperatures, so this is O(n · W) time, where W = 71 is the number of possible temperatures, and O(W) auxiliary space. It is a good example of using a small value range, and `dailyTemperaturesNextIndexTable` in the solution file implements it. But it only works because the range is small. The stack does not care about the range.

## 8. Preferred Approach

**Core idea:** Keep a stack of the indexes of days that are still waiting for a warmer day. For each new day, pop every waiting day that is strictly colder and set its answer to the distance. Then push the new day.

**Invariant:** Before day `i` is processed, the stack holds exactly the days before `i` that have no warmer day yet among days up to `i - 1`, and their temperatures never increase from bottom to top.

**Why it is correct:** This is the next greater loop from the Monotonic Stack guide, so its [Why it works](../../../../Patterns/MonotonicStack.md#why-it-works) argument applies unchanged. In short: a waiting day that is colder than day `i` has found its first warmer day in `i`, because every day between them was no warmer than it (otherwise it would have been popped earlier). The sorted order means all of those days are on top, and the first waiting day that is not colder stops the popping. Days left on the stack at the end never found a warmer day, so their answer stays 0, which is the value a new `int[]` already holds.

**Steps:**

1. Create `answer` as a new `int[n]`, which starts as all zeros, and an empty `Deque<Integer> waiting`.
2. For each day `i`:
   1. While the stack is not empty and `temperatures[waiting.peek()] < temperatures[i]`, pop `day` and set `answer[day] = i - day`.
   2. Push `i`.
3. Return `answer`.

**Trade-offs:** The stack uses up to n entries, while the table approach uses a fixed 71. Using `Deque<Integer>` boxes each index. An `int[]` of size n with a `top` counter, like the `IntStack` in the Stack guide, does the same job without boxing. Another common version scans from right to left and keeps a stack of warmer days ahead, answering each day from the top after popping. That is the guide's "previous greater" loop run backwards, with the same O(n) cost.

## 9. Dry Run

**Input:** `temperatures = [73, 74, 75, 71, 69, 72, 76, 73]`

The stack is shown from bottom to top as `index(temperature)`.

| i | temperatures[i] | Popped, with answer `i - day` | Stack after pushing i |
|---|---|---|---|
| 0 | 73 | none | 0(73) |
| 1 | 74 | day 0, answer 1 | 1(74) |
| 2 | 75 | day 1, answer 1 | 2(75) |
| 3 | 71 | none | 2(75) 3(71) |
| 4 | 69 | none | 2(75) 3(71) 4(69) |
| 5 | 72 | day 4, answer 1; day 3, answer 2 | 2(75) 5(72) |
| 6 | 76 | day 5, answer 1; day 2, answer 4 | 6(76) |
| 7 | 73 | none | 6(76) 7(73) |

At `i = 5`, 72 is warmer than 69 and 71, so both are popped, newest first, and the 75 underneath stops the popping. Day 2 (75) is still waiting with days 3 and 4 already answered, which is why its answer, found at `i = 6`, is 4 and not 1. At the end, days 6 and 7 are still on the stack and keep the answer 0.

The result is `[1, 1, 4, 2, 1, 1, 0, 0]`. Eight days were pushed and six were popped.

## 10. Java Solution

See [Solution.java](Solution.java). To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
[73, 74, 75, 71, 69, 72, 76, 73] -> [1, 1, 4, 2, 1, 1, 0, 0], other approaches agree: true
[30, 40, 50, 60] -> [1, 1, 1, 0], other approaches agree: true
[30, 60, 90] -> [1, 1, 0], other approaches agree: true
[50] -> [0], other approaches agree: true
[90, 80, 70, 60] -> [0, 0, 0, 0], other approaches agree: true
[55, 55, 55] -> [0, 0, 0], other approaches agree: true
[70, 70, 75] -> [2, 1, 0], other approaches agree: true
popping on <=, [70, 70, 75] -> [1, 1, 0]
popping on <=, [55, 55, 55] -> [1, 1, 0]
10^5 days, first answer 99999, second to last 1, last 0, matches table: true
2000 random inputs, all three approaches agree: true
```

The first three lines are the examples above. "Other approaches agree" means the brute force and the next-index table gave the same answer as the stack. A single day, falling temperatures and flat temperatures all give zeros without any special case, because the loop never pops.

The two "popping on <=" lines are the strictness mistake. In `[70, 70, 75]`, the first 70 should wait two days for the 75, but popping on `<=` lets the second 70 answer it with 1. In `[55, 55, 55]` no day is warmer than another, yet it reports 1 for the first two days.

The "10^5 days" line is the largest input: 99,999 days at 30 degrees and one last day at 31. Equal temperatures never pop each other, so the stack grows to 99,999 entries, and the last day answers all of them at once. The first day waits 99,999 days. The last line runs all three approaches on 2000 random arrays, many with only a few distinct temperatures so that repeats are common.

Runs on Java 8, 11, 17, 21 and 25.

## 11. Complexity Analysis

- **Time:** O(n), where n is the number of days. Each index is pushed once and popped at most once, so the inner `while` loop runs at most n times across the whole scan. Every push, pop and comparison is O(1).
- **Auxiliary space:** O(n) for the stack in the worst case, reached when no day is ever popped until the end, as with falling or flat temperatures. The `answer` array is also O(n), but it is the required output, not extra working space.

## 12. Edge Cases

- **A single day.** It is pushed and never popped, so the answer is `[0]`.
- **Falling temperatures,** such as `[90, 80, 70, 60]`. Nothing is ever popped, every answer is 0, and the stack holds every day.
- **Equal temperatures,** such as `[55, 55, 55]`. An equal day is not warmer, so nothing is popped and every answer is 0. This is the case where the comparison's strictness matters.
- **A warmer day after a long run of colder ones.** One day can pop up to n - 1 entries, as in the 10^5-day sample. That single step is O(n), but the total is still O(n).
- **The last day.** It can never have a warmer day after it, and it is always left on the stack, so its answer is always 0.

## 13. Common Mistakes

- **Popping on `<=` instead of `<`.** An equal temperature is then counted as warmer. The program shows it giving `[1, 1, 0]` for `[70, 70, 75]` instead of `[2, 1, 0]`. Tests with distinct temperatures will not catch this.
- **Storing temperatures instead of indexes.** You can then tell that a warmer day arrived, but not how far back the waiting day was, and not which slot of `answer` to fill.
- **Writing the answer as the warmer temperature or its index.** The problem wants the distance `i - day`. The Monotonic Stack guide's `nextGreater` returns the index; this problem subtracts.
- **Filling the leftover days with -1.** Days that never find a warmer day get 0 here, not -1 as in the pattern guide's next greater variant. A new `int[]` is already 0, so no clean-up loop is needed.
- **Mixing `add` with `pop`.** `add` puts the index at the back of the `ArrayDeque` while `pop` and `peek` work at the front, so the loop would compare against the oldest day instead of the newest. Use `push`, `pop` and `peek` only.

## 14. Interview Follow-ups

- **The next warmer temperature itself, not the wait.** Store `temperatures[i]` into `answer[day]` instead of `i - day`. This is the plain next greater element, as in the Monotonic Stack guide.
- **The temperatures wrap round, so the search continues from the start.** ([LeetCode 503](https://leetcode.com/problems/next-greater-element-ii/), Next Greater Element II). Run the loop over `2n` steps with `i = k % n`, pushing only in the first pass, as the guide's [circular arrays](../../../../Patterns/MonotonicStack.md#how) part describes.
- **Days arrive one at a time, and each day asks how many consecutive earlier days were no warmer.** ([LeetCode 901](https://leetcode.com/problems/online-stock-span/), Online Stock Span). That is previous greater rather than next greater, so each day is answered as soon as it arrives.
- **O(1) extra space besides the output.** Scan from right to left and jump through the answers already computed: from day `j = i + 1`, while `temperatures[j] <= temperatures[i]` and `answer[j] > 0`, move to `j + answer[j]`. If `temperatures[j]` is then warmer, the answer is `j - i`; otherwise it is 0. Each jump skips days that are no warmer than day `j`, so they cannot be warmer than day `i` either. It uses the output array itself as the "stack".

## 15. Revision Summary

This is next greater element with the answer written as a distance. Keep a stack of indexes of days still waiting for a warmer day; their temperatures never increase from bottom to top. Each new day pops every strictly colder waiting day and records `i - day`, and days left at the end keep 0. Each index is pushed and popped at most once, so it runs in O(n) time with O(n) stack space. Pop on `<`, not `<=`, because an equal temperature is not warmer, and store indexes because the answer is a distance.
