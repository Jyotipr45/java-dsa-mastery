import java.util.ArrayList;
import java.util.List;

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
     * Returns the middle node in one pass with a slow and a fast pointer.
     * For an even length it returns the second of the two middle nodes.
     * Uses O(1) extra space.
     */
    public static ListNode middleNode(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        // fast moves two nodes, so both checks are needed before each move.
        // The loop stops when fast is on the last node (odd length) or has
        // just stepped past it (even length), which leaves slow on the
        // second middle.
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    /**
     * Two passes: count the nodes, then walk n / 2 steps from the head.
     * Integer division makes n / 2 the second middle for even n.
     */
    public static ListNode middleByCounting(ListNode head) {
        int length = 0;
        for (ListNode node = head; node != null; node = node.next) {
            length++;
        }
        ListNode node = head;
        for (int step = 0; step < length / 2; step++) {
            node = node.next;
        }
        return node;
    }

    /**
     * Copies every node reference into a list, then picks index n / 2.
     * One pass, but O(n) extra space.
     */
    public static ListNode middleByArrayList(ListNode head) {
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode node = head; node != null; node = node.next) {
            nodes.add(node);
        }
        return nodes.get(nodes.size() / 2);
    }

    /**
     * A common slip, kept here to show its result: stopping fast one move
     * earlier returns the first middle for even lengths, which this problem
     * does not want. (Assumes head is not null.)
     */
    public static ListNode middleStoppingEarly(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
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
            {1, 2, 3, 4, 5, 6},
            {7},
            {1, 2},
            {4, 4, 4, 4}
        };

        // None of the methods change the list, so all of them share one copy.
        // The answer is the middle node itself, so the program prints the list
        // from that node onwards, as the problem's examples do.
        for (int[] values : testCases) {
            ListNode head = build(values);
            System.out.println("input: " + toText(head));
            System.out.println("  fast and slow: " + toText(middleNode(head)));
            System.out.println("  counting:      " + toText(middleByCounting(head)));
            System.out.println("  array list:    " + toText(middleByArrayList(head)));
        }

        // The answer must be a node of the input list, not a copy.
        ListNode head = build(1, 2, 3, 4, 5);
        ListNode third = head.next.next;
        System.out.println("returns the original third node: " + (middleNode(head) == third));

        // With duplicate values only identity tells the two middles apart.
        ListNode same = build(4, 4, 4, 4);
        System.out.println("[4, 4, 4, 4] returns node index 2: " + (middleNode(same) == same.next.next));

        // Stopping fast one move early gives the first middle instead.
        System.out.println("stopping early on [1, 2, 3, 4, 5, 6]: " + middleStoppingEarly(build(1, 2, 3, 4, 5, 6)).val);
        System.out.println("stopping early on [1, 2, 3, 4, 5]: " + middleStoppingEarly(build(1, 2, 3, 4, 5)).val);

        // The longest list the constraints allow: 100 nodes holding 1 to 100.
        int[] longest = new int[100];
        for (int i = 0; i < longest.length; i++) {
            longest[i] = i + 1;
        }
        ListNode big = build(longest);
        System.out.println("100 nodes -> fast and slow " + middleNode(big).val
                + ", counting " + middleByCounting(big).val
                + ", array list " + middleByArrayList(big).val);
    }
}
