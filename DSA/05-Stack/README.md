# Stack

**Roadmap:** Stage 3: Linear structures in the [learning roadmap](../../ROADMAP.md).

## What is it?

A stack is a collection where you only work with one end, called the top. You add a value by pushing it onto the top, and you remove a value by popping it off the top. You can also peek at the top value without removing it. Nothing below the top can be reached until everything above it is gone.

This rule is called last in, first out (LIFO): the value pushed most recently is always the first one popped. A pile of plates works the same way. You put a clean plate on top, and you take the top plate when you need one.

```
push 1, push 2, push 3        pop -> 3        pop -> 2

   | 3 |  <- top
   | 2 |                       | 2 |  <- top
   | 1 |                       | 1 |              | 1 |  <- top
   +---+                       +---+              +---+
```

## Why does it exist?

Many problems need to remember things in the order they were started and finish them in the reverse order. An opening bracket must be closed before the bracket that was opened before it. An undo button must reverse the most recent edit first. A function that calls another function must wait until that call returns. In each case the thing you need next is the most recent unfinished one, and a stack keeps exactly that on top.

You could do the same with a plain list and index arithmetic, but a stack makes the rule part of the structure. Code that can only push, pop and peek cannot accidentally reach into the middle, and every operation it uses is O(1).

The Java runtime itself uses a stack for method calls. Each call pushes a frame holding its local variables, and returning pops it. This is why very deep recursion throws `StackOverflowError`, and why any recursive algorithm can be rewritten as a loop with an explicit stack. The [Recursion](../08-Recursion/README.md) topic comes back to this.

## How does it work?

A stack is an idea, not a particular layout in memory. It is usually built on one of the two structures you have already met.

**Array-backed.** Keep the values in an [array](../01-Array/README.md) and a counter `top` for how many are stored. Push writes to `values[top]` and increments `top`. Pop decrements `top` and returns `values[top]`. All the work happens at the end of the array, so nothing is ever shifted. When the array is full, push copies everything into a larger array. Doubling the size each time makes that copy rare enough that push is O(1) amortized: `n` pushes cost O(n) in total, including all the copies. This is the same reasoning as `ArrayList`'s growth.

**Linked.** Keep the values in a singly [linked list](../04-LinkedList/README.md) and treat the head as the top. Push is "insert at the head" and pop is "remove the head", both O(1) without any amortization. The cost is a node object for every value, which uses more memory and is slower in practice because the nodes are scattered in memory.

In both versions, popping or peeking an empty stack is an error. Decide what your code should do in that case: check `isEmpty()` first, or rely on a method that returns `null` instead of throwing.

### Stacks in Java

Use `ArrayDeque` through the `Deque` interface:

```java
Deque<Integer> stack = new ArrayDeque<>();
stack.push(5);           // add to the top
int top = stack.peek();  // read the top
int value = stack.pop(); // remove the top
```

`ArrayDeque` is a resizable array used as a circular buffer, so it supports O(1) work at both ends. As a stack, `push`, `pop` and `peek` all work at the front of the deque (they are the same as `addFirst`, `removeFirst` and `peekFirst`). Printing it or iterating over it goes from the top down. A few details matter:

- `pop()` on an empty deque throws `NoSuchElementException`, while `peek()` and `poll()` return `null`.
- `ArrayDeque` does not accept `null`, so `push(null)` throws `NullPointerException`. This is what lets `peek()` use `null` to mean "empty".
- `add` and `offer` put the value at the back, not the front. If you mix `add` with `pop`, the deque behaves like a queue. Stick to `push`, `pop` and `peek`.

Java also has an older `java.util.Stack` class. Avoid it in new code. It extends `Vector`, so every method is synchronized (a cost you do not need in single-threaded code), and it inherits list methods such as `get(i)` and `add(i, x)` that let code break the stack rule. It also prints and iterates from the bottom up, the opposite of `ArrayDeque`, which surprises people who switch between them. Its own documentation recommends `Deque` instead. You will still see it in older code and some interview answers, so it helps to recognize it.

For a stack of primitive values in performance-sensitive code, a plain `int[]` with a `top` counter avoids boxing every value into an `Integer`. The `IntStack` class in the example below is exactly that.

## Visual explanation

The most common use of a stack is checking that brackets are balanced. Here is the stack, drawn bottom to top, after each character of `([]{})`:

| Character | Action | Stack (bottom to top) |
|---|---|---|
| `(` | push | `(` |
| `[` | push | `( [` |
| `]` | pop `[`, it matches | `(` |
| `{` | push | `( {` |
| `}` | pop `{`, it matches | `(` |
| `)` | pop `(`, it matches | empty |

Every closing bracket is compared with the top of the stack, which is the most recent opening bracket still waiting to be closed. The string is balanced because every comparison matched and the stack is empty at the end.

The two ways it can fail are worth noticing. For `([)]`, the `)` arrives while `[` is on top, so the pop does not match. For `(()`, every comparison matches, but one `(` is still on the stack at the end. Forgetting that final emptiness check is a classic mistake.

## Operations and complexity

`n` is the number of values in the stack.

| Operation | Time | Notes |
|---|---|---|
| Push | O(1) amortized for array-backed, O(1) for linked | An array-backed push that triggers a resize is O(n), but this is rare |
| Pop | O(1) | |
| Peek | O(1) | |
| Is empty, size | O(1) | Both implementations know their size without counting |
| Search for a value | O(n) | You must look past every value above it |
| Read the value `k` places below the top | O(k) by popping | `ArrayDeque` has no index access; `Stack.get(i)` does, but using it means you do not really want a stack |

Each operation uses O(1) extra space. The stack itself uses O(n) space. An array-backed stack may also hold unused capacity: right after it doubles, up to half the array is empty. Neither `IntStack` nor `ArrayDeque` shrinks its array when values are popped.

## When should I use it?

Use a stack when the item you need next is always the most recent one you have not finished with. Typical cases:

- Matching and nesting: balanced brackets, matching HTML or XML tags, simplifying a file path with `..` segments, decoding nested strings like `3[a2[c]]`.
- Undo and back: an editor's undo history, a browser's back button, removing characters when you see a backspace.
- Evaluating expressions: computing a postfix (reverse Polish) expression such as `3 4 + 2 *`, where each operator pops its two operands and pushes the result, and converting ordinary infix expressions with operator precedence.
- Replacing recursion: depth-first traversal of a tree or graph with an explicit stack, which avoids `StackOverflowError` on very deep inputs.
- Reversing: pushing values and popping them back gives them in reverse order. [Reverse Linked List](../04-LinkedList/Easy/001-reverse-linked-list/README.md) uses this as its baseline approach.
- Next greater or next smaller element: for each value, find the first larger (or smaller) value to its right. A stack of values still waiting for their answer solves this in O(n), and this idea is the Monotonic Stack pattern.

The clues are usually about nesting ("valid", "balanced", "matching"), about undoing the latest action, or about each element looking for the nearest element on one side with some property.

## When should I avoid it?

Avoid a stack when:

- You need to process items in the order they arrived. That is first in, first out, which is a [queue](../06-Queue/README.md). Breadth-first search, task scheduling and level-order traversal need a queue, not a stack.
- You need to look at or change values in the middle. Use an array or `ArrayList`.
- You need the smallest or largest value at any time. A heap (a priority queue) gives that directly. If you also need stack order, the Min Stack technique keeps the current minimum next to each pushed value.
- You need both ends. `ArrayDeque` already supports work at the front and the back, so use it as a deque rather than forcing the problem into a stack.

## Java implementation

This example builds a small array-backed stack of `int` values, then shows `ArrayDeque` used as a stack and how the legacy `Stack` class differs. It ends with two typical uses: checking balanced brackets and finding the next greater element.

```java
import java.util.*;

public class StackBasics {

    // A minimal array-backed stack of ints. top is the number of values stored,
    // so the top value sits at values[top - 1].
    static class IntStack {
        private int[] values = new int[2];
        private int top = 0;

        void push(int value) {
            if (top == values.length) {
                // Full: copy into an array twice as large. This O(n) copy is rare,
                // so push is O(1) amortized.
                values = Arrays.copyOf(values, values.length * 2);
            }
            values[top++] = value;
        }

        int pop() {
            if (top == 0) {
                throw new IllegalStateException("pop on an empty stack");
            }
            return values[--top];
        }

        int peek() {
            if (top == 0) {
                throw new IllegalStateException("peek on an empty stack");
            }
            return values[top - 1];
        }

        boolean isEmpty() {
            return top == 0;
        }

        int capacity() {
            return values.length;
        }
    }

    // Every closing bracket must match the most recent unmatched opening bracket
    static boolean isBalanced(String text) {
        Deque<Character> open = new ArrayDeque<>();
        for (char c : text.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                open.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                if (open.isEmpty()) {
                    return false; // a closer with nothing to close
                }
                char last = open.pop();
                if ((c == ')' && last != '(') || (c == ']' && last != '[') || (c == '}' && last != '{')) {
                    return false;
                }
            }
        }
        return open.isEmpty(); // anything left open is unmatched
    }

    // For each value, the first larger value to its right, or -1.
    // The stack holds indexes still waiting for their answer.
    static int[] nextGreater(int[] nums) {
        int[] answer = new int[nums.length];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int i = 0; i < nums.length; i++) {
            while (!waiting.isEmpty() && nums[waiting.peek()] < nums[i]) {
                answer[waiting.pop()] = nums[i];
            }
            waiting.push(i);
        }
        return answer;
    }

    public static void main(String[] args) {
        IntStack ints = new IntStack();
        for (int value = 1; value <= 5; value++) {
            ints.push(value);
        }
        System.out.println("IntStack peek = " + ints.peek() + ", capacity = " + ints.capacity());
        StringBuilder popped = new StringBuilder();
        while (!ints.isEmpty()) {
            popped.append(ints.pop()).append(' ');
        }
        System.out.println("IntStack pops = " + popped.toString().trim());
        try {
            ints.pop();
        } catch (IllegalStateException e) {
            System.out.println("IntStack pop on empty: " + e.getMessage());
        }

        // ArrayDeque used as a stack: push, pop and peek all work at the front
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(10);
        stack.push(20);
        stack.push(30);
        System.out.println("ArrayDeque = " + stack + ", peek = " + stack.peek());
        System.out.println("pop = " + stack.pop() + ", then " + stack);
        stack.clear();
        System.out.println("empty peek = " + stack.peek());
        try {
            stack.pop();
        } catch (NoSuchElementException e) {
            System.out.println("empty pop throws NoSuchElementException");
        }
        try {
            stack.push(null);
        } catch (NullPointerException e) {
            System.out.println("push(null) throws NullPointerException");
        }

        // add puts the value at the back, so mixing add with pop gives a queue
        Deque<Integer> mixed = new ArrayDeque<>();
        mixed.add(10);
        mixed.add(20);
        mixed.add(30);
        System.out.println("add 10, 20, 30 then pop = " + mixed.pop());

        // The legacy Stack class prints and iterates from the bottom
        Stack<Integer> legacy = new Stack<>();
        legacy.push(10);
        legacy.push(20);
        legacy.push(30);
        System.out.println("Stack = " + legacy + ", peek = " + legacy.peek() + ", get(0) = " + legacy.get(0));

        String[] samples = {"([]{})", "([)]", "(()", "())", ""};
        for (String sample : samples) {
            System.out.println("isBalanced(\"" + sample + "\") = " + isBalanced(sample));
        }

        int[] nums = {2, 7, 3, 5, 4, 6, 8};
        System.out.println("nextGreater(" + Arrays.toString(nums) + ") = " + Arrays.toString(nextGreater(nums)));
    }
}
```

Output:

```
IntStack peek = 5, capacity = 8
IntStack pops = 5 4 3 2 1
IntStack pop on empty: pop on an empty stack
ArrayDeque = [30, 20, 10], peek = 30
pop = 30, then [20, 10]
empty peek = null
empty pop throws NoSuchElementException
push(null) throws NullPointerException
add 10, 20, 30 then pop = 10
Stack = [10, 20, 30], peek = 30, get(0) = 10
isBalanced("([]{})") = true
isBalanced("([)]") = false
isBalanced("(()") = false
isBalanced("())") = false
isBalanced("") = true
nextGreater([2, 7, 3, 5, 4, 6, 8]) = [7, 8, 5, 6, 6, 8, -1]
```

`IntStack` starts with room for two values and doubles twice, to 4 and then 8, while five values are pushed. The values come back in reverse order, because the last value pushed is the first popped.

`ArrayDeque` prints `[30, 20, 10]`, top first, while the legacy `Stack` holding the same pushes prints `[10, 20, 30]`, bottom first, and lets you call `get(0)` on the bottom value. Both have 30 on top. The line `add 10, 20, 30 then pop = 10` shows the `add` trap: `add` puts values at the back, so `pop` returns the oldest one, as a queue would.

`nextGreater` keeps the indexes of values that have not found a larger value yet. When a new value arrives, it is the answer for every waiting value smaller than it, so those are popped. For `[2, 7, 3, 5, 4, 6, 8]`, the 6 at index 5 pops both the 4 and the 5, giving both of them the answer 6. Each index is pushed once and popped at most once, so the whole loop is O(n) even though it contains a `while` loop. Storing indexes rather than values is what lets the method write each answer into the right place. This is the core of the Monotonic Stack pattern.

## Common mistakes

- **Popping an empty stack.** `ArrayDeque.pop()` throws `NoSuchElementException`, and `Stack.pop()` throws `EmptyStackException`. Check `isEmpty()` first. In bracket matching, a closing bracket with an empty stack means the string is unbalanced, not that the program should crash.
- **Forgetting the final check.** After the loop, anything left on the stack was never closed. `(()` passes every comparison and is still unbalanced.
- **Mixing `add` with `pop` on a `Deque`.** `add` and `offer` work at the back, `push` and `pop` at the front. Use one family of methods for each stack.
- **Expecting the same order from `ArrayDeque` and `Stack`.** Printing or iterating an `ArrayDeque` goes from the top down, a `Stack` from the bottom up.
- **Pushing values when you need indexes.** Problems that ask for distances or positions, such as how many days until a warmer temperature, need the index on the stack. You can always read the value from the index, but not the other way round.
- **Comparing boxed values with `==`.** `stack.peek() == other.peek()` on two `Deque<Integer>` compares references and only works reliably for small values. Use `equals`, or unbox to `int` first.
- **Using recursion for very deep inputs.** The call stack is much smaller than the heap. When the depth can reach hundreds of thousands, use an explicit stack instead.

## Related patterns

The full guides are listed in the [patterns index](../../Patterns/README.md).

- [Monotonic Stack](../../Patterns/MonotonicStack.md) for next greater or next smaller element problems, where the stack stays sorted as values are pushed and popped.
- Depth-First Search (guide planned), which uses a stack, either the call stack through recursion or an explicit `Deque`, to go as deep as possible before backing up.

## Practice problems

### Easy

- [001. Valid Parentheses](Easy/001-valid-parentheses/README.md): push opening brackets and check each closing bracket against the top, compared with deleting adjacent pairs and with a single counter that misses `([)]`.

### Medium

- [001. Daily Temperatures](Medium/001-daily-temperatures/README.md): a stack of days still waiting for a warmer day, each popped with its distance, compared with scanning forward from every day and with a right-to-left table of the next index of each temperature.
- [002. Next Greater Element II](Medium/002-next-greater-element-ii/README.md): the same stack over two passes of a circular array, pushing only in the first, compared with checking up to `n - 1` positions from each element and with running the ordinary loop on a doubled copy.
- [003. Online Stock Span](Medium/003-online-stock-span/README.md): previous greater on a stream, with a stack of `(price, span)` pairs that absorbs every earlier day no higher than today's, compared with walking back over the price history and with a stack of indexes plus a history list.

### Hard

None yet.
