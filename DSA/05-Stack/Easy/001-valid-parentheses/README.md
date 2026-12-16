# Valid Parentheses

**Source:** [LeetCode 20](https://leetcode.com/problems/valid-parentheses/) · **Difficulty:** Easy · **Topic:** [Stack](../../README.md)

## 1. Problem Statement

You are given a string `s` made only of the six bracket characters `(`, `)`, `[`, `]`, `{` and `}`. Return `true` if the brackets are valid and `false` otherwise.

The brackets are valid when three things hold. Every closing bracket has an opening bracket of the same type before it. Brackets are closed in the right order, so the bracket opened most recently is closed first. And no opening bracket is left without its closing bracket.

**Constraints:**

- `1 <= s.length <= 10^4`
- `s` contains only the characters `()[]{}`.

## 2. Examples

**Example 1**

```
Input:  s = "()[]{}"
Output: true
```

Each pair opens and closes before the next one starts.

**Example 2**

```
Input:  s = "(]"
Output: false
```

The `]` would have to close the `(`, but the types differ.

**Example 3**

```
Input:  s = "([])"
Output: true
```

The `[]` pair sits inside the `()` pair. The inner pair is closed before the outer one, which is the right order.

## 3. Pattern Recognition

**What is the problem asking?** Does each closing bracket close the most recent opening bracket that is still open, with a matching type, and is everything closed by the end?

**What clues are present?**

- The brackets nest. An inner pair must be finished before the pair around it, so the bracket that has to be closed next is always the one opened most recently.
- When a closing bracket arrives, only one opening bracket matters: the latest one still waiting. Everything opened before it has to wait until it is closed.
- There are several bracket types, so the code must remember which type each waiting bracket was, not just how many are waiting.

**Which patterns should I consider?** Repeatedly deleting adjacent pairs such as `()`, a single counter of open brackets, and a [stack](../../README.md) of the opening brackets still waiting.

**Why does the chosen pattern fit?** "The most recent unfinished thing is the one you need next" is the definition of last in, first out. A stack keeps the waiting opening brackets in the order they were opened, with the latest on top. Each closing bracket is checked against the top in O(1), and popping it reveals the next bracket that must be closed. The Stack guide's [visual explanation](../../README.md#visual-explanation) traces exactly this for `([]{})`.

**Why are the alternatives less suitable?** Deleting pairs is correct, because a valid string always contains an adjacent matching pair and removing it leaves a valid string. But each pass rebuilds the string and a deeply nested input loses only one pair per pass, so it takes O(n²) time. A single counter is fast, but it only knows how many brackets are open, not which ones. It accepts `([)]` and even `(]`, as the program output below shows. A counter works only when there is one bracket type.

**What assumptions must hold?** The input contains only bracket characters, as the constraints say, so every character that is not an opening bracket is a closing one. If other characters could appear, the code would need to skip them explicitly.

**How do the constraints influence the choice?** With up to 10^4 characters, even the O(n²) pair deletion finishes quickly, so the constraints do not rule it out. The stack is still the expected answer because it is O(n), shorter to reason about, and it is the version interviewers ask for.

## 4. Prerequisites

- [Stack](../../README.md): push, pop and peek, why `ArrayDeque` is used instead of the legacy `Stack` class, and the bracket-matching trace in that guide, which this problem turns into a full solution.

## 5. Intuition

Read the string from left to right and keep a pile of the opening brackets you have not closed yet. An opening bracket goes on top of the pile. A closing bracket can only close the bracket on top, because anything lower down was opened earlier and must stay open until the top one is closed. So compare the closing bracket with the top. If the pile is empty, or the types differ, the string is invalid. If they match, remove the top and carry on.

When the string ends, the pile must be empty. A bracket still on the pile was opened and never closed.

## 6. Brute-Force Approach

In a valid string that is not empty, some opening bracket is immediately followed by its matching closing bracket. The innermost pair is always like that. Removing that pair leaves a string that is valid if and only if the original was. So keep deleting adjacent pairs until nothing changes, and check whether the string is empty.

```
current = s
repeat:
    next = current with every "()", "[]" and "{}" removed
    if next == current:
        return current is empty
    current = next
```

Each pass reads and rebuilds the string, which is O(n). For a deeply nested string such as `((((...))))` each pass removes only the innermost pair, so it takes about n / 2 passes. That is O(n²) time in the worst case, and O(n) extra space for the new strings. `isValidByRemovingPairs` in the solution file is this approach, and the program checks that it agrees with the stack version on every sample.

## 7. Preferred Approach

**Core idea:** Push every opening bracket onto a stack. For every closing bracket, pop the top and check that it is the matching opening bracket. At the end, the stack must be empty.

**Invariant:** After reading the first `i` characters without returning `false`, the stack holds exactly the opening brackets among them that are not yet closed, in the order they were opened, with the most recent on top.

**Why it is correct:** The invariant holds at the start, with an empty stack. An opening bracket becomes the most recent unclosed bracket, so pushing it keeps the invariant. A closing bracket must close the most recent unclosed bracket, which by the invariant is the top. If the stack is empty, there is nothing for it to close, and if the top has a different type, the order or type rule is broken. Either way the string is invalid and `false` is correct. If it matches, popping the top keeps the invariant. After the last character, every closing bracket has been matched correctly, so the string is valid exactly when no opening bracket is left, which is what `open.isEmpty()` checks.

**Steps:**

1. Create an empty `Deque<Character> open = new ArrayDeque<>()`.
2. For each character `c` in `s`:
   1. If `c` is `(`, `[` or `{`, push it.
   2. Otherwise, if the stack is empty, return `false`.
   3. Otherwise, pop the top. If it is not the opening bracket that matches `c`, return `false`.
3. Return `open.isEmpty()`.

**Trade-offs:** A `Deque<Character>` boxes each `char` into a `Character`. For speed, a `char[]` of size `s.length()` with a `top` counter does the same job without boxing, like the `IntStack` in the Stack guide. Another common style pushes the expected closing bracket instead of the opening one (push `)` when `(` arrives), so the check becomes `c == open.pop()` without a `matches` helper. All of these are O(n) time and O(n) space.

## 8. Dry Run

**Input:** `s = "{[()()]}"`

| Step | Index | Character | Action | Stack (bottom to top) |
|---|---|---|---|---|
| 1 | 0 | `{` | push | `{` |
| 2 | 1 | `[` | push | `{ [` |
| 3 | 2 | `(` | push | `{ [ (` |
| 4 | 3 | `)` | pop `(`, it matches | `{ [` |
| 5 | 4 | `(` | push | `{ [ (` |
| 6 | 5 | `)` | pop `(`, it matches | `{ [` |
| 7 | 6 | `]` | pop `[`, it matches | `{` |
| 8 | 7 | `}` | pop `{`, it matches | empty |

The loop ends with an empty stack, so the method returns `true`.

Steps 3 to 6 show two sibling pairs inside the `[]`. Each `)` closes only the `(` opened just before it, and the `[` underneath waits. Only when both inner pairs are finished can `]` close the `[`, and then `}` closes the `{`.

For `"([)]"`, the first two steps push `(` and `[`. The third character `)` pops the top, which is `[`. The types differ, so the method returns `false` straight away. The count of open brackets was fine at that point, which is exactly what a single counter would miss.

## 9. Java Solution

See [Solution.java](Solution.java). To run it:

```bash
javac Solution.java
java Solution
```

Expected output:

```
"()" -> true, matches pair removal: true
"()[]{}" -> true, matches pair removal: true
"(]" -> false, matches pair removal: true
"([])" -> true, matches pair removal: true
"{[()()]}" -> true, matches pair removal: true
"([)]" -> false, matches pair removal: true
"(()" -> false, matches pair removal: true
"())" -> false, matches pair removal: true
"]" -> false, matches pair removal: true
"(" -> false, matches pair removal: true
"){" -> false, matches pair removal: true
one counter, "([)]" -> true
one counter, "(]" -> true
no final check, "(()" -> true
5000 nested pairs -> true
```

The "matches pair removal" column compares the stack version with the brute force on every sample. The next two lines show the single counter accepting `([)]` and `(]`, both invalid: it only counts brackets and never looks at their types. The "no final check" line is the stack version without the `open.isEmpty()` at the end. For `(()` every comparison matches, so it returns `true` although one `(` is never closed. The last line is the largest input allowed, 5000 opening brackets followed by 5000 closing ones, where the stack grows to 5000 entries.

Runs on Java 8, 11, 17, 21 and 25.

## 10. Complexity Analysis

- **Time:** O(n), where n is the length of `s`. Each character is read once, and each opening bracket is pushed once and popped at most once. Push, pop and the type check are O(1).
- **Auxiliary space:** O(n). In the worst case, such as a string of only opening brackets or the first half of a deeply nested string, every character read so far is on the stack at the same time.

## 11. Edge Cases

- **A closing bracket first,** such as `"]"` or `"){"`. The stack is empty when it arrives, so the method returns `false` instead of calling `pop()` on an empty `ArrayDeque`, which would throw `NoSuchElementException`.
- **Only opening brackets,** such as `"("`. No comparison ever fails, and the final `open.isEmpty()` returns `false`.
- **The right count but the wrong order,** such as `"([)]"`. Caught when `)` meets `[` on top.
- **Mismatched types,** such as `"(]"`. Caught by the type check.
- **An odd length.** It can never be valid, because brackets come in pairs. The stack version returns `false` for it anyway, and some solutions check `s.length() % 2 != 0` first to stop early.
- **Deep nesting.** The stack can hold up to n / 2 brackets for a valid string, and up to n for an invalid one. An explicit `ArrayDeque` handles 10^4 easily, while a recursive solution would use the much smaller call stack.

## 12. Common Mistakes

- **Leaving out the final emptiness check.** `(()` then returns `true`, as the program shows.
- **Popping without checking for an empty stack.** `"]"` then throws `NoSuchElementException` instead of returning `false`.
- **Using one counter for several bracket types.** It cannot tell `(` from `[`, so it accepts `([)]` and `(]`. Three separate counters fail the same way on `([)]`, because the order between types is lost.
- **Comparing the wrong pair.** `matches(c, last)` with the arguments swapped compares a closing bracket with the opening one and always fails. Keep the order "opening, then closing", or push the expected closing bracket so there is nothing to swap.
- **Mixing `add` with `pop` on the `Deque`.** `add` puts the bracket at the back, so `pop` would return the oldest bracket instead of the newest, and `"([])"` would be rejected. Use `push`, `pop` and `peek` only, as the Stack guide explains.

## 13. Interview Follow-ups

- **Only one bracket type, in O(1) space.** With only `(` and `)`, the stack would hold only `(`, so its size is all that matters, and a counter is enough: increase on `(`, decrease on `)`, fail if it goes negative, and require zero at the end.
- **What is the longest valid substring?** ([LeetCode 32](https://leetcode.com/problems/longest-valid-parentheses/), Longest Valid Parentheses). Push indexes instead of characters, with a starting index of `-1` at the bottom, so that the distance from the current index to the new top gives the length of the valid run that just ended.
- **What is the fewest brackets to remove or add to make it valid?** ([LeetCode 1249](https://leetcode.com/problems/minimum-remove-to-make-valid-parentheses/) and [LeetCode 921](https://leetcode.com/problems/minimum-add-to-make-parentheses-valid/)). Track unmatched brackets with a stack of indexes or with counters, and remove or add exactly those.
- **The string contains other characters too,** such as code or a math expression. Skip anything that is not a bracket. The rest of the algorithm does not change.

## 14. Revision Summary

Brackets nest, so the bracket that must be closed next is always the most recently opened one that is still open, which is exactly what the top of a stack holds. Push opening brackets, and for each closing bracket check that the stack is not empty and that the popped bracket has the same type. Finish by checking that the stack is empty, because `(()` passes every comparison. It takes O(n) time and O(n) auxiliary space. A single counter is not enough once there is more than one bracket type.
