import java.util.ArrayDeque;
import java.util.Deque;

public class Solution {

    /** A singly linked list node, as used by the problem. */
    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    /**
     * Reverses the list in place by turning every next reference around,
     * and returns the new head (the old last node). Uses O(1) extra space.
     */
    public static ListNode reverseList(ListNode head) {
        ListNode previous = null;   // the reversed part built so far
        ListNode current = head;    // the first node not reversed yet

        while (current != null) {
            // Save the rest of the list first: the next line overwrites the
            // only reference to it.
            ListNode next = current.next;
            current.next = previous;  // turn this node's reference around
            previous = current;       // the reversed part now starts here
            current = next;           // move on to the rest of the list
        }
        return previous;
    }

    /**
     * Recursive version: reverse everything after head, then put head at the end.
     * Uses O(n) space for the call stack.
     */
    public static ListNode reverseListRecursive(ListNode head) {
        if (head == null || head.next == null) {
            return head;  // an empty or one-node list is already reversed
        }
        ListNode newHead = reverseListRecursive(head.next);
        // head.next is still the node after head, which is now the tail of the
        // reversed rest. Attach head after it and make head the new tail.
        head.next.next = head;
        head.next = null;
        return newHead;
    }

    /**
     * Baseline for comparison: pushes the values onto a stack and writes them back
     * in reverse order. Uses O(n) extra space and changes values, not links.
     */
    public static ListNode reverseByStack(ListNode head) {
        Deque<Integer> stack = new ArrayDeque<>();
        for (ListNode node = head; node != null; node = node.next) {
            stack.push(node.val);
        }
        for (ListNode node = head; node != null; node = node.next) {
            node.val = stack.pop();
        }
        return head;
    }

    /**
     * A common bug, kept here to show what goes wrong: it changes current.next
     * before saving it, so the loop follows the new reference backwards and
     * the rest of the list is lost.
     */
    public static ListNode reverseWithoutSavingNext(ListNode head) {
        ListNode previous = null;
        ListNode current = head;
        while (current != null) {
            current.next = previous;
            previous = current;
            current = current.next;  // this is now the old previous, not the rest
        }
        return previous;
    }

    static ListNode build(int... values) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        for (int value : values) {
            tail.next = new ListNode(value);
            tail = tail.next;
        }
        return dummy.next;
    }

    static String toText(ListNode head) {
        StringBuilder sb = new StringBuilder();
        for (ListNode node = head; node != null; node = node.next) {
            sb.append(node.val).append(" -> ");
        }
        return sb.append("null").toString();
    }

    public static void main(String[] args) {
        int[][] testCases = {
            {1, 2, 3, 4, 5},
            {1, 2},
            {},
            {7},
            {-5000, 0, 5000}
        };

        // Each method changes the list, so each one gets a freshly built copy.
        for (int[] values : testCases) {
            System.out.println("input: " + toText(build(values)));
            System.out.println("  iterative: " + toText(reverseList(build(values))));
            System.out.println("  recursive: " + toText(reverseListRecursive(build(values))));
            System.out.println("  stack:     " + toText(reverseByStack(build(values))));
        }

        // The iterative version reuses the same nodes: the old head becomes the tail.
        ListNode head = build(1, 2, 3);
        ListNode oldHead = head;
        ListNode reversed = reverseList(head);
        System.out.println("old head is now the tail: " + (reversed.next.next == oldHead && oldHead.next == null));

        // Forgetting to save next loses everything after the first node.
        System.out.println("without saving next: " + toText(reverseWithoutSavingNext(build(1, 2, 3, 4, 5))));

        // The largest list the constraints allow: 5000 nodes. The recursion is 5000
        // calls deep, which the default stack handles.
        int[] large = new int[5000];
        for (int i = 0; i < large.length; i++) {
            large[i] = i + 1;
        }
        ListNode bigIterative = reverseList(build(large));
        ListNode bigRecursive = reverseListRecursive(build(large));
        System.out.println("5000 nodes -> iterative starts " + bigIterative.val + " -> " + bigIterative.next.val
                + ", recursive starts " + bigRecursive.val + " -> " + bigRecursive.next.val
                + ", same: " + toText(bigIterative).equals(toText(bigRecursive)));
    }
}
