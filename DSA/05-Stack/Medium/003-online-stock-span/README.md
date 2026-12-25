# Online Stock Span

**Source:** [LeetCode 901](https://leetcode.com/problems/online-stock-span/) · **Difficulty:** Medium · **Topic:** [Stack](../../README.md) · **Patterns:** [Monotonic Stack](../../../../Patterns/MonotonicStack.md)

## 1. Problem Statement

Design a class `StockSpanner` that receives a stock's price one day at a time. Each call `next(price)` must return the span of that day's price: the number of consecutive days, counting today and going backwards, on which the price was less than or equal to today's price. The span always includes today, so it is at least 1.

The prices arrive as a stream. When `next` is called, the class has seen only today's price and the earlier ones, and it must answer before the next price is known.

**Constraints:**

- `1 <= price <= 10^5`
- At most `10^4` calls are made to `next`.

These are the long-standing published constraints. The LeetCode page could not be opened while this guide was written, so they were not rechecked against it.

## 2. Examples

**Example 1**

```
Calls:   next(100), next(80), next(60), next(70), next(60), next(75), next(85)
Returns: 1, 1, 1, 2, 1, 4, 6
```

On the day with price 75, the prices going backwards are 60, 70 and 60, all no higher than 75, and then 80, which stops the count. That is 3 earlier days plus today, a span of 4. On the day with price 85, the count passes 75, 60, 70, 60 and 80 and stops at 100, a span of 6.

**Example 2**

```
Calls:   next(7), next(2), next(1), next(2)
Returns: 1, 1, 1, 3
```

The last 2 counts the 1 and also the earlier 2, because an equal price is "less than or equal". The 7 stops it, so the span is 3.

## 3. Pattern Recognition

**What is the problem asking?** For each new price, how far back does the run of earlier prices that are no higher than it reach? Equivalently, how far back is the nearest earlier day with a strictly higher price?

**What clues are present?**

- "Consecutive days going backwards" whose price is at most today's is a question about the nearest earlier day that breaks the condition, which is the previous greater element.
- The answer is a distance, today's position minus the position of that previous greater day.
- The input is a stream: each day must be answered when it arrives, using only the past.
- A brute-force solution walks back from today until it meets a higher price, which can cost O(n) per call.

**Which patterns should I consider?** Walking back over a stored price history on every call, the [Monotonic Stack](../../../../Patterns/MonotonicStack.md) guide's previous greater loop with a stack of indexes and the history kept in a list, and a monotonic stack of `(price, span)` pairs that needs no history at all.

**Why does the chosen pattern fit?** The span ends at the previous strictly greater price, and the Monotonic Stack guide's [previous greater loop](../../../../Patterns/MonotonicStack.md#how) finds exactly that in a single left-to-right pass. That pass also suits a stream, because previous greater answers each element as soon as it arrives, unlike next greater, whose answers stay open until a larger value appears (see the guide's [Limitations](../../../../Patterns/MonotonicStack.md#limitations)). The guide's "previous-greater view" in [Why it works](../../../../Patterns/MonotonicStack.md#why-it-works) explains why an earlier price that is no higher than today's can be thrown away: today is closer and at least as high, so no later day will ever stop at it.

**Why are the alternatives less suitable?** Walking back is correct but costs up to `n` steps per call. With rising prices, the total is about n²/2, which is 5 × 10^7 steps for 10^4 calls. The stack of indexes is O(n) in total, but it needs the full price history in a list only to read the price at an index. Storing `(price, span)` pairs keeps what is needed on the stack itself.

**What assumptions must hold?** The span counts prices that are less than or equal to today's, so an equal earlier price is part of the span and does not stop it. That decides the comparison in the loop: pop on `<=`. The days are given in order, one per call, and the answer depends only on earlier days.

**How do the constraints influence the choice?** With at most 10^4 calls, even the O(n²) walk back would finish in time, so the constraints do not force the stack. An interviewer still expects the amortized O(1) solution, because the problem is a textbook use of it. Spans are at most 10^4 and prices at most 10^5, so `int` is enough everywhere.

## 4. Prerequisites

- [Stack](../../README.md): push, pop and peek with `ArrayDeque`.
- [Monotonic Stack](../../../../Patterns/MonotonicStack.md): the previous greater loop, the "candidates" view of the stack, and why strictness matters.
- [Daily Temperatures](../001-daily-temperatures/README.md): the next greater loop with the answer written as a distance. This problem looks backwards instead of forwards.

## 5. Intuition

Picture the prices as bars. Today's span reaches back across every bar that is no taller than today's, and stops at the first taller bar.

Suppose yesterday's price was 60 with a span of 1, and today's price is 70. Today's span covers yesterday. Now suppose tomorrow's price is 75. Tomorrow's span will cover today, and it will also cover yesterday, because yesterday's 60 was already shown to be no higher than today's 70. So once today has "absorbed" yesterday, nobody needs to look at yesterday separately again. Today's span of 2 says how many days it stands for.

This suggests a stack of entries `(price, span)`. When a new price arrives, every entry on top with a price no higher than it is absorbed: pop it and add its span to the new day's span. The first entry that is strictly higher stops the popping, and it is the previous greater day. Then push the new day with its total span.

The entries left on the stack are the days that have not been absorbed yet. Their prices strictly decrease from bottom to top, because any entry with a higher or equal price above it would have absorbed it.

## 6. Brute-Force Approach

Keep every price in a list. On each call, add today's price and walk backwards while the earlier price is no higher than today's.

```
next(price):
    append price to prices
    span = 1
    j = index of yesterday
    while j >= 0 and prices[j] <= price:
        span = span + 1
        j = j - 1
    return span
```

Each call takes O(span) time, which is O(n) in the worst case. With rising prices, the spans are 1, 2, 3 and so on, so n calls cost about n²/2 steps in total. The list takes O(n) space. `StockSpannerBruteForce` in the solution file is this approach, and the program uses it to check the other two.

## 7. Improved Approach

Use the previous greater loop from the Monotonic Stack guide directly. Keep every price in a list and a stack of day indexes. On each call, pop the indexes whose price is no higher than today's, then the index on top, if any, is the previous greater day, and the span is `today - top`. If the stack is empty, every earlier day is covered and the span is `today + 1`. Then push today's index.

```
next(price):
    today = size of prices
    append price to prices
    while stack is not empty and prices[top of stack] <= price:
        pop stack
    span = today + 1 if the stack is empty, otherwise today - top of stack
    push today
    return span
```

This is amortized O(1) per call, because each index is pushed once and popped at most once. It needs the whole price history in a list, O(n) space, even though most of those prices are never read again. `StockSpannerWithHistory` in the solution file implements it.

## 8. Preferred Approach

**Core idea:** Keep a stack of `(price, span)` pairs. On each call, start with a span of 1, pop every pair whose price is less than or equal to today's and add its span, then push today's price with the total span and return it.

**Invariant:** The prices on the stack strictly decrease from bottom to top. Each pair stands for a block of consecutive days that ends at the pair's own day, and its span is the length of that block. The blocks on the stack cover all the days seen so far, with no gaps and no overlaps, and every day inside a block has a price no higher than the price of the day that ends it.

**Why it is correct:** When today's price arrives, the top pair's block ends yesterday. If its price is no higher than today's, every day in its block is also no higher than today's, so the whole block belongs to today's span. Popping it and adding its span keeps the count right without visiting those days. The popping stops at the first pair whose price is strictly higher than today's. That day is the nearest earlier day with a higher price, because every day after it is inside one of the blocks just absorbed. So the span is exactly the days after that pair, plus today. After pushing today, the stack still strictly decreases, because the pair below today is strictly higher. This is the guide's previous greater loop, where the span stored with each pair replaces the subtraction of indexes.

**Steps:**

1. Keep a `Deque<int[]> stack`, where each entry is `{price, span}`.
2. In `next(price)`, set `span = 1`.
3. While the stack is not empty and `stack.peek()[0] <= price`, add `stack.pop()[1]` to `span`.
4. Push `{price, span}` and return `span`.

**Trade-offs:** The stack holds at most one entry per day, so the worst case is still O(n) space, reached with strictly falling prices, where nothing is ever popped. But nothing else is stored: no history list and no day counter. Each entry is a small `int[]`, which costs an object per call. Two parallel `int[]` arrays with a `top` counter would avoid that if the number of calls were known in advance.

## 9. Dry Run

**Calls:** `next(100), next(80), next(60), next(70), next(60), next(75), next(85)`

The stack is shown from bottom to top as `(price, span)`.

| Day | price | Popped, with span added | Span returned | Stack after the call |
|---|---|---|---|---|
| 0 | 100 | none | 1 | (100, 1) |
| 1 | 80 | none | 1 | (100, 1) (80, 1) |
| 2 | 60 | none | 1 | (100, 1) (80, 1) (60, 1) |
| 3 | 70 | (60, 1) | 1 + 1 = 2 | (100, 1) (80, 1) (70, 2) |
| 4 | 60 | none | 1 | (100, 1) (80, 1) (70, 2) (60, 1) |
| 5 | 75 | (60, 1), then (70, 2) | 1 + 1 + 2 = 4 | (100, 1) (80, 1) (75, 4) |
| 6 | 85 | (75, 4), then (80, 1) | 1 + 4 + 1 = 6 | (100, 1) (85, 6) |

On day 3, the 70 absorbs the 60 from day 2, so the pair `(70, 2)` stands for days 2 and 3. On day 5, the 75 pops the 60 from day 4 and then the `(70, 2)` pair, picking up days 2, 3 and 4 in two pops instead of three steps. The 80 stops it. On day 6, the 85 pops `(75, 4)`, which already stands for days 2 to 5, and then the 80, and the 100 stops it. The prices on the stack strictly decrease from bottom to top after every call.

Seven pairs were pushed and five were popped.

## 10. Java Solution

See [Solution.java](Solution.java). `StockSpanner` is a static nested class with the `next` method the problem asks for, and `main` feeds it prices one at a time. To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
[100, 80, 60, 70, 60, 75, 85] -> [1, 1, 1, 2, 1, 4, 6], other approaches agree: true
[7, 2, 1, 2] -> [1, 1, 1, 3], other approaches agree: true
[5] -> [1], other approaches agree: true
[3, 3, 3] -> [1, 2, 3], other approaches agree: true
[1, 2, 3, 4] -> [1, 2, 3, 4], other approaches agree: true
[4, 3, 2, 1] -> [1, 1, 1, 1], other approaches agree: true
popping on <, [7, 2, 1, 2] -> [1, 1, 1, 2]
popping on <, [3, 3, 3] -> [1, 1, 1]
10^4 rising prices, last span 10000, matches brute force: true
10^4 falling prices, last span 1, matches brute force: true
2000 random inputs, all three approaches agree: true
```

Each line shows the prices fed in order and the spans returned. "Other approaches agree" means the brute force and the stack of indexes with a history list gave the same spans. The first two lines are the examples above. A single call returns 1. Equal prices extend the span: `[3, 3, 3]` gives 1, 2, 3. Rising prices make every span reach back to the first day, and falling prices make every span 1.

The two "popping on <" lines show the mistake of popping only strictly lower prices. An equal earlier price then stops the span instead of joining it, so the last 2 in `[7, 2, 1, 2]` gets 2 instead of 3, and `[3, 3, 3]` gets all 1s. Tests with distinct prices will not catch this.

The "10^4" lines use the largest number of calls. With rising prices, every call pops exactly one pair, the previous day's, which already stands for all earlier days, so the last span is 10000 after only 9999 pops in total. With falling prices nothing is ever popped and the stack grows to 10^4 pairs. The last line checks all three approaches on 2000 random price streams with many repeated prices.

Runs on Java 8, 11, 17, 21 and 25.

## 11. Complexity Analysis

- **Time:** amortized O(1) per call, O(n) in total for `n` calls. Each call pushes exactly one pair, and each pair is popped at most once, so across all calls the `while` loop runs at most `n` times. A single call can still take O(n) time, such as a very high price after a long fall, which pops everything. That is the same amortized argument as in the Monotonic Stack guide.
- **Auxiliary space:** O(n) in the worst case for the stack, reached with strictly falling prices, where every day stays on the stack. With rising prices the stack never holds more than one pair. There is no other storage.

## 12. Edge Cases

- **The first call.** The stack is empty, so nothing is popped and the span is 1.
- **Equal prices,** such as `[3, 3, 3]`. Each equal price is absorbed, so the spans grow 1, 2, 3. This is where the `<=` matters.
- **A price higher than everything before it.** It empties the stack, and its span covers every day so far, like the last 4 in `[1, 2, 3, 4]` with span 4.
- **Strictly falling prices.** Every span is 1 and the stack keeps every day. This is the worst case for space, not for time.
- **A long fall followed by a new high.** One call pops many pairs and is slow by itself, but those pairs were each pushed by an earlier cheap call, so the total stays O(n).

## 13. Common Mistakes

- **Popping on `<` instead of `<=`.** An equal earlier price then blocks the span. The program shows `[3, 3, 3]` returning all 1s instead of 1, 2, 3. This is the opposite of [Daily Temperatures](../001-daily-temperatures/README.md), where popping on `<=` is the mistake, because there an equal temperature is not warmer. Read the problem's wording each time instead of copying a comparison.
- **Adding 1 for each popped pair instead of its span.** The popped pair may stand for several days. In the dry run, day 5 would return 3 instead of 4, because the `(70, 2)` pair covers two days.
- **Pushing only the price.** Without the span, the popped days are lost, and the only way to recover the count is to keep the history and the indexes, as in the improved approach.
- **Pushing today before popping.** Today's own pair would then be on top and stop or confuse the loop. Pop first, then push.
- **Storing all prices and walking back.** It is correct and passes these constraints, but it is O(n) per call, which is the inefficiency the problem is meant to teach you to remove.

## 14. Interview Follow-ups

- **Return the previous higher price itself instead of the span.** Store `(price)` only and, after popping, read the price on top, or report "none" if the stack is empty. That is the plain previous greater element.
- **Count days with a strictly lower price only.** Pop on `<` instead of `<=`. Equal prices then stop the span.
- **Answer for all days at once from an array, not a stream.** Run the guide's previous greater loop over the array with a stack of indexes and compute `i - top`, as in the improved approach. There is no need for the span pairs when the whole array is available.
- **How many days until the price is higher.** That looks forwards instead of backwards, so it is next greater, exactly [Daily Temperatures](../001-daily-temperatures/README.md). It cannot be answered on a stream until the higher price arrives.
- **The span of each day in both directions,** the widest window in which the day's price is the maximum. Combine previous greater and next greater, the same idea that [Largest Rectangle in Histogram](https://leetcode.com/problems/largest-rectangle-in-histogram/) (LeetCode 84) uses with smaller values.

## 15. Revision Summary

The span is the distance back to the previous strictly higher price, so this is previous greater on a stream. Keep a stack of `(price, span)` pairs with strictly falling prices. On each call, start at 1, pop every pair whose price is less than or equal to today's and add its span, then push today with the total. Each pair is pushed once and popped at most once, so each call is amortized O(1), with O(n) stack space in the worst case. Pop on `<=` because equal prices count, and add the popped span, not 1.
