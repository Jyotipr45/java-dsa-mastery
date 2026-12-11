# Fast and Slow Pointers

## What

Fast and Slow Pointers moves two references along the same sequence at different speeds. Usually the slow one takes one step at a time and the fast one takes two. Because the fast pointer covers twice the distance, the gap between them tells you something about the shape of the sequence, without storing anything else.

The pattern is used in three ways:

- **Finding the middle.** When the fast pointer reaches the end, the slow pointer has gone half as far, so it stands at the middle.
- **Detecting a cycle.** If the sequence loops back on itself, the fast pointer can never reach an end. It keeps going round the loop and eventually lands on the same node as the slow pointer. This is Floyd's cycle detection, sometimes called the tortoise and the hare.
- **Finding where a cycle starts.** After the two pointers meet, one more walk at equal speed, from the head and from the meeting point, stops exactly at the first node of the cycle.

It is most often used on linked lists, where you cannot jump to an index or know the length in advance. It works just as well on any sequence where each value leads to exactly one next value, such as `x, f(x), f(f(x)), ...`. In every form it needs only O(1) extra space.

The [Linked List topic guide](../DSA/04-LinkedList/README.md) explains nodes, `next` references and traversal. This guide assumes them.

## When

Consider Fast and Slow Pointers when:

- You need the middle of a linked list, or a position defined as a fraction of its length, and you do not know the length.
- You must decide whether following `next` references, or applying some rule repeatedly, ever returns to a place already visited.
- You need the first node of a cycle, or the length of the cycle.
- The problem asks for O(1) extra space, which rules out remembering every visited node in a set.
- Each element leads to exactly one next element: a linked list, an array where `nums[i]` is the index to visit next, or a number transformed by a fixed rule.

## Why it works

**The middle.** Both pointers start at the head. After `k` moves the slow pointer has taken `k` steps and the fast pointer `2k` steps. The loop stops when the fast pointer cannot take two more steps, which happens when `2k` reaches the last node or just past it. At that moment `k` is half the length, rounded so that the slow pointer stands at the middle.

For a list of even length there are two middle nodes, and the loop condition decides which one you get:

- `while (fast != null && fast.next != null)` stops when `fast` falls off the end or sits on the last node. For `[1, 2, 3, 4, 5, 6]` it stops after 3 moves and returns the second middle, `4`.
- `while (fast.next != null && fast.next.next != null)` stops one move earlier and returns the first middle, `3`. This version needs a separate check for an empty list.

Splitting a list into two halves, as in merge sort or checking a palindrome, usually needs the first middle, so that the first half ends there. Read the problem to see which one it wants.

**Detecting a cycle.** Number the positions along the path that the pointers follow: the head is position 0, its `next` is position 1, and so on. Let `a` be the number of nodes before the cycle and `c` the number of nodes in the cycle. Every position from `a` onwards is inside the cycle, and positions `p` and `p + c` are the same node.

After `s` moves the slow pointer is at position `s` and the fast pointer at position `2s`. Once both are inside the cycle, they are on the same node exactly when their positions differ by a multiple of `c`. The difference is `2s - s = s`, so they meet at the first move `s` that is at least `a` and a multiple of `c`. Such a move always exists, and it is at most `a + c`. So the pointers are certain to meet, and the slow pointer takes no more than `a + c` steps, which is at most the number of nodes.

Another way to see it: once both pointers are in the cycle, each move takes the fast pointer one node closer to the slow one, measured forward around the cycle. The gap shrinks by exactly one each time, so the fast pointer cannot jump over the slow one, and the gap reaches zero within `c` moves.

If there is no cycle, the fast pointer reaches `null` and the loop stops. It gets there first, so the slow pointer never needs a null check of its own.

**Finding where the cycle starts.** The pointers meet at position `s`, and `s` is a multiple of `c`. Now start one pointer at the head and keep the other at the meeting point, and move both one step at a time. After `a` moves, the first pointer is at position `a`, which is the start of the cycle. The second is at position `s + a`, which is the same node, because `s` is a whole number of laps. Before that, the first pointer is still outside the cycle and the second is inside it, so they cannot meet earlier. Their first meeting is the start of the cycle.

The cycle length comes from the meeting point too: keep one pointer there and walk the other round the cycle, counting nodes until it returns.

**Why two steps.** A fast pointer that moves three or more steps still meets the slow one inside a cycle, but it can jump over it on some moves, the middle is no longer at half the distance, and the cycle-start argument above relies on the fast pointer having travelled exactly twice as far. Two steps is the standard choice because it is the smallest speed that gains on the slow pointer.

## How

**Middle of a list**

1. Start `slow` and `fast` at the head.
2. While `fast` and `fast.next` are both not null, move `slow` one step and `fast` two steps.
3. `slow` is the middle. For an even length it is the second middle.

**Cycle detection**

1. Start `slow` and `fast` at the head.
2. While `fast` and `fast.next` are both not null, move `slow` one step and `fast` two steps, then check whether they are the same node.
3. If they meet, there is a cycle. If `fast` reaches the end, there is none.

**Start of the cycle**

1. Find the meeting point as above. If there is none, there is no cycle.
2. Put one pointer at the head and one at the meeting point.
3. Move both one step at a time until they are the same node. That node is where the cycle starts.

Compare the pointers after moving them, not before. Both start at the head, so a check before the first move would report a cycle in every list.

**Pseudocode**

```
middle(head):
    slow = head
    fast = head
    while fast != null and fast.next != null:
        slow = slow.next
        fast = fast.next.next
    return slow

meetingPoint(head):
    slow = head
    fast = head
    while fast != null and fast.next != null:
        slow = slow.next
        fast = fast.next.next
        if slow is the same node as fast:
            return slow
    return null                     // fast reached the end: no cycle

cycleStart(head):
    meeting = meetingPoint(head)
    if meeting == null:
        return null
    fromHead = head
    fromMeeting = meeting
    while fromHead is not the same node as fromMeeting:
        fromHead = fromHead.next
        fromMeeting = fromMeeting.next
    return fromHead
```

**Worked example**

The list is `1 -> 2 -> 3 -> 4 -> 5 -> 6`, and the last node links back to the node holding `3`. Two nodes come before the cycle (`a = 2`), and the cycle holds `3, 4, 5, 6` (`c = 4`).

Phase 1 finds the meeting point:

| Move | slow | fast | Notes |
|---|---|---|---|
| start | 1 | 1 | both at the head |
| 1 | 2 | 3 | fast enters the cycle |
| 2 | 3 | 5 | slow enters the cycle; fast is 2 nodes behind it going round |
| 3 | 4 | 3 | fast went 5, 6, 3; now 1 node behind |
| 4 | 5 | 5 | same node: they meet |

The pointers meet after 4 moves. That is the first move that is at least `a = 2` and a multiple of `c = 4`, as the argument above predicts. Once slow entered the cycle at move 2, the gap shrank from 2 to 1 to 0.

Phase 2 starts one pointer at the head and one at the meeting point:

| Move | fromHead | fromMeeting |
|---|---|---|
| start | 1 | 5 |
| 1 | 2 | 6 |
| 2 | 3 | 3 |

They meet after `a = 2` moves, at `3`, the first node of the cycle. Walking round from the meeting point, `5 -> 6 -> 3 -> 4 -> 5`, counts the cycle length of 4.

**Java example**

```java
public class FastSlowPointersDemo {

    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    // Builds a list from the values. If cycleStart >= 0, the last node
    // links back to the node at that index, which creates a cycle.
    static ListNode build(int[] values, int cycleStart) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        ListNode loopTarget = null;
        for (int i = 0; i < values.length; i++) {
            tail.next = new ListNode(values[i]);
            tail = tail.next;
            if (i == cycleStart) {
                loopTarget = tail;
            }
        }
        tail.next = loopTarget;
        return dummy.next;
    }

    // Returns the second middle node for even lengths: [1, 2, 3, 4] gives 3.
    static ListNode middle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        // fast moves two nodes, so both checks are needed before each move
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    // Returns the first middle node for even lengths: [1, 2, 3, 4] gives 2.
    // Stopping fast one move earlier leaves slow one node earlier.
    static ListNode firstMiddle(ListNode head) {
        if (head == null) {
            return null;
        }
        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    // Floyd's cycle detection: returns the node where slow and fast meet,
    // or null if fast reaches the end of the list.
    static ListNode meetingPoint(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) { // same node, not equal values
                return slow;
            }
        }
        return null;
    }

    static boolean hasCycle(ListNode head) {
        return meetingPoint(head) != null;
    }

    // Returns the first node of the cycle, or null if there is none.
    static ListNode cycleStart(ListNode head) {
        ListNode meeting = meetingPoint(head);
        if (meeting == null) {
            return null;
        }
        // The head and the meeting point are the same distance from the
        // start of the cycle, measured along the list.
        ListNode fromHead = head;
        ListNode fromMeeting = meeting;
        while (fromHead != fromMeeting) {
            fromHead = fromHead.next;
            fromMeeting = fromMeeting.next;
        }
        return fromHead;
    }

    // Returns the number of nodes in the cycle, or 0 if there is none.
    static int cycleLength(ListNode head) {
        ListNode meeting = meetingPoint(head);
        if (meeting == null) {
            return 0;
        }
        int length = 1;
        for (ListNode node = meeting.next; node != meeting; node = node.next) {
            length++;
        }
        return length;
    }

    // The same idea on a sequence that is not a linked list: each number
    // leads to the sum of the squares of its digits. The number is happy
    // if the sequence reaches 1; otherwise it repeats forever.
    static int sumOfDigitSquares(int n) {
        int sum = 0;
        while (n > 0) {
            int digit = n % 10;
            sum += digit * digit;
            n /= 10;
        }
        return sum;
    }

    static boolean isHappy(int n) {
        int slow = n;
        int fast = sumOfDigitSquares(n);
        while (fast != 1 && slow != fast) {
            slow = sumOfDigitSquares(slow);
            fast = sumOfDigitSquares(sumOfDigitSquares(fast));
        }
        return fast == 1;
    }

    static String value(ListNode node) {
        return node == null ? "null" : String.valueOf(node.val);
    }

    public static void main(String[] args) {
        ListNode odd = build(new int[] {1, 2, 3, 4, 5}, -1);
        ListNode even = build(new int[] {1, 2, 3, 4, 5, 6}, -1);
        System.out.println("middle of [1, 2, 3, 4, 5]: " + value(middle(odd)));
        System.out.println("middle of [1, 2, 3, 4, 5, 6]: " + value(middle(even)));
        System.out.println("first middle of [1, 2, 3, 4, 5, 6]: " + value(firstMiddle(even)));
        System.out.println("middle of [7]: " + value(middle(build(new int[] {7}, -1))));
        System.out.println("middle of []: " + value(middle(null)));

        // 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> back to 3
        ListNode looped = build(new int[] {1, 2, 3, 4, 5, 6}, 2);
        System.out.println("cycle in [1, 2, 3, 4, 5, 6]: " + hasCycle(even));
        System.out.println("cycle when 6 links back to 3: " + hasCycle(looped));
        System.out.println("slow and fast meet at: " + value(meetingPoint(looped)));
        System.out.println("cycle starts at: " + value(cycleStart(looped)));
        System.out.println("cycle length: " + cycleLength(looped));

        // A single node that points to itself
        ListNode self = build(new int[] {9}, 0);
        System.out.println("cycle starts at (9 -> 9): " + value(cycleStart(self)));

        System.out.println("19 is happy: " + isHappy(19));
        System.out.println("2 is happy: " + isHappy(2));
    }
}
```

Output:

```
middle of [1, 2, 3, 4, 5]: 3
middle of [1, 2, 3, 4, 5, 6]: 4
first middle of [1, 2, 3, 4, 5, 6]: 3
middle of [7]: 7
middle of []: null
cycle in [1, 2, 3, 4, 5, 6]: false
cycle when 6 links back to 3: true
slow and fast meet at: 5
cycle starts at: 3
cycle length: 4
cycle starts at (9 -> 9): 9
19 is happy: true
2 is happy: false
```

The middle lines show both loop conditions on the same even list: the usual condition returns `4`, and stopping one move earlier returns `3`. Both handle a single node, and the usual condition returns `null` for an empty list without a special case.

The cycle lines match the worked example. The self-loop case has `a = 0`: the pointers meet on the only node, and phase 2 ends immediately because the head is already the meeting point.

`isHappy` applies the same idea to numbers instead of nodes. Each number leads to exactly one next number, so the sequence either reaches 1 or repeats forever, and the fast pointer finds out which without storing the numbers seen. For 19 the sequence is 19, 82, 68, 100, 1. For 2 it enters the loop 4, 16, 37, 58, 89, 145, 42, 20, 4. Here `fast` starts one step ahead, so the loop can test `slow != fast` at the top. The loop also stops as soon as `fast` reaches 1. That is a loop of its own, since 1 leads to 1, so the final check `fast == 1` tells a happy number apart from a real cycle.

## Problem clues

- "Middle of the linked list", "split the list into two halves", "second half": find the middle, and check which middle the problem wants for even lengths.
- "Does the list have a cycle?", "does the process ever repeat?", "loops endlessly": cycle detection.
- "Node where the cycle begins", "length of the loop": the second phase after the pointers meet.
- "Without modifying the list" together with "O(1) extra space": rules out a visited set and marking nodes, which leaves this pattern.
- A rule applied over and over, such as "replace the number by the sum of the squares of its digits", where the question is whether it reaches a target or repeats.
- An array of `n + 1` values in the range `1..n` read as "go to index `nums[i]`": the values form a linked structure, and a repeated value is where a cycle starts.
- "Palindrome linked list" or "reorder the list": find the middle first, then combine it with [reversing a list](../DSA/04-LinkedList/Easy/001-reverse-linked-list/README.md).

Clues are hints, not rules. Always check that the pattern's assumptions actually hold for the problem. Two references a fixed distance apart, such as finding the `k`-th node from the end, move at the same speed and belong to [Two Pointers](TwoPointers.md). On an array, the middle is just index `n / 2`, so this pattern adds nothing there.

## Complexity

- **Time:** O(n) for a list of `n` nodes. Finding the middle moves the slow pointer about `n / 2` steps. Cycle detection moves the slow pointer at most `a + c` steps, which is at most `n`, and the fast pointer twice that. Finding the start adds at most `a` more steps, and counting the cycle adds `c`. For a sequence built by a rule, `n` is the number of distinct values before the first repeat, and each step also costs whatever computing the next value costs.
- **Auxiliary space:** O(1). Only two references are stored, whatever the length of the list.

## Limitations

- It needs exactly one next element for each element. In a general graph, where a node can have several neighbours, use Depth-First Search with visiting states to find cycles.
- It answers whether there is a cycle and where it starts, but not which nodes form it. Listing the cycle takes one more walk round it.
- The cycle-start argument only works if both pointers start at the same place and the fast one moves exactly twice as fast. Starting `fast` at `head.next` for cycle detection is fine, but then phase 2 must account for the offset.
- Nodes must be compared by identity (`==`), not by value. Two different nodes can hold the same value, and the pattern must not confuse them.
- On a sequence built by a rule, you must know that it either ends or repeats. If the values can grow without limit and never repeat, the loop never stops.

## Alternatives

| Technique | Use it when | Trade-off |
|---|---|---|
| [Hashing](Hashing.md) with a set of visited nodes | You also need to know every node visited, or the code must be as simple as possible | O(n) time but O(n) extra space. A `HashSet<ListNode>` works by identity because `ListNode` does not override `equals` |
| Count the length, then walk to the middle | Finding the middle when two passes are acceptable | Same O(n) time and O(1) space, two passes instead of one, and easy to get right |
| Copy the nodes into an `ArrayList` | You need random access to many positions, not just the middle | O(n) extra space, but any position is then O(1) |
| Marking visited nodes | You may change the list, for example by redirecting `next` | O(1) space, but it destroys the input and is rarely acceptable |
| Brent's cycle detection | Computing the next value is expensive | Same O(1) space, usually fewer evaluations of the next value, but harder to explain and to adapt |
| [Two Pointers](TwoPointers.md) with a fixed gap | The position is a fixed distance from the end, not a fraction of the length | Both pointers move at the same speed |

## Practice problems

- [Middle of the Linked List](../DSA/04-LinkedList/Easy/002-middle-of-the-linked-list/README.md) (Linked List, Easy): the second middle for even lengths, compared with counting first and copying into an `ArrayList`.
- [Linked List Cycle](../DSA/04-LinkedList/Easy/003-linked-list-cycle/README.md) (Linked List, Easy): cycle detection, compared with a `HashSet` of visited nodes, and why the pointers are compared after moving.
- [Linked List Cycle II](../DSA/04-LinkedList/Medium/001-linked-list-cycle-ii/README.md) (Linked List, Medium): where the cycle starts, using both phases, compared with a `HashSet` of visited nodes, and why the meeting point itself is not the answer.
- [Palindrome Linked List](../DSA/04-LinkedList/Easy/004-palindrome-linked-list/README.md) (Linked List, Easy): the first middle, then reverse the second half, compare and restore it, and what goes wrong on even lengths with the second middle.

More problems that use the pattern directly, not in this repository yet:

- [Happy Number](https://leetcode.com/problems/happy-number/) (LeetCode 202, Easy): cycle detection on numbers.
- [Find the Duplicate Number](https://leetcode.com/problems/find-the-duplicate-number/) (LeetCode 287, Medium): read the array as a linked structure and find where its cycle starts.

## Quick revision

Move a slow pointer one step and a fast pointer two steps. When the fast pointer reaches the end, the slow pointer is at the middle, and the loop condition decides which middle you get for even lengths. If the fast pointer never reaches an end, it meets the slow pointer inside the cycle within `a + c` moves. Restarting one pointer at the head and moving both one step at a time then stops at the first node of the cycle, because the meeting point is a whole number of laps from the head. It runs in O(n) time with O(1) extra space, needs each element to have exactly one successor, and compares nodes by identity.
