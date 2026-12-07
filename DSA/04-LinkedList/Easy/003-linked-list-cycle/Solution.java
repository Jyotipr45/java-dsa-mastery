import java.util.HashSet;
import java.util.Set;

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
     * Floyd's cycle detection: slow moves one node, fast moves two, and they
     * are compared after every move. They meet only if the list has a cycle.
     * Uses O(1) extra space and does not change the list.
     */
    public static boolean hasCycle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        // If there is no cycle, fast reaches the end first, so slow never
        // needs a null check of its own.
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            // Compare after moving: both start at the head, so comparing
            // first would report a cycle in every list. == asks whether the
            // two references are the same node, not whether values match.
            if (slow == fast) {
                return true;
            }
        }
        return false;
    }

    /**
     * Remembers every node visited. Seeing a node a second time means the
     * walk has come back round, so there is a cycle. O(n) extra space.
     * ListNode does not override equals or hashCode, so the set compares
     * nodes by identity, which is what this needs.
     */
    public static boolean hasCycleWithSet(ListNode head) {
        Set<ListNode> visited = new HashSet<>();
        for (ListNode node = head; node != null; node = node.next) {
            if (!visited.add(node)) {
                return true;
            }
        }
        return false;
    }

    /**
     * A common slip, kept here to show its result: comparing the pointers
     * before moving them. Both start at the head, so every non-empty list
     * is reported as having a cycle.
     */
    public static boolean hasCycleComparingFirst(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            if (slow == fast) {
                return true;
            }
            slow = slow.next;
            fast = fast.next.next;
        }
        return false;
    }

    /**
     * Runs the same loop as hasCycle and returns how many times slow moved
     * before the answer was known. Used only to show the bound on the work.
     */
    static int slowMoves(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        int moves = 0;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            moves++;
            if (slow == fast) {
                break;
            }
        }
        return moves;
    }

    /**
     * Builds a list from the values and, if pos is not -1, links the last
     * node back to the node at index pos, the way the problem describes
     * its input. pos is only used here; hasCycle never sees it.
     */
    static ListNode build(int[] values, int pos) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        ListNode target = null;
        for (int i = 0; i < values.length; i++) {
            tail.next = new ListNode(values[i]);
            tail = tail.next;
            if (i == pos) {
                target = tail;
            }
        }
        if (target != null) {
            tail.next = target;
        }
        return dummy.next;
    }

    /** Describes a test by its values and pos. A cyclic list is never printed. */
    static String describe(int[] values, int pos) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(values[i]);
        }
        return sb.append("], pos ").append(pos).toString();
    }

    public static void main(String[] args) {
        int[][] testValues = {
            {3, 2, 0, -4},
            {1, 2},
            {1},
            {},
            {1},
            {1, 2},
            {1, 2, 3, 4, 5, 6},
            {1, 2, 3, 4, 5},
            {7, 7, 7, 7}
        };
        int[] testPos = {1, 0, -1, -1, 0, 1, 2, -1, -1};

        // Each method only reads the list, so all of them share one copy.
        for (int t = 0; t < testValues.length; t++) {
            ListNode head = build(testValues[t], testPos[t]);
            System.out.println(describe(testValues[t], testPos[t])
                    + " -> floyd " + hasCycle(head)
                    + ", set " + hasCycleWithSet(head)
                    + ", slow moves " + slowMoves(head));
        }

        // Comparing before moving reports a cycle in every non-empty list.
        System.out.println("comparing first on [1, 2, 3, 4, 5], pos -1: "
                + hasCycleComparingFirst(build(new int[] {1, 2, 3, 4, 5}, -1)));
        System.out.println("comparing first on [], pos -1: "
                + hasCycleComparingFirst(build(new int[] {}, -1)));

        // The longest list the constraints allow: 10^4 nodes. The cycle at
        // pos 0 is the longest possible and at pos 9999 the shortest.
        int[] longest = new int[10000];
        for (int i = 0; i < longest.length; i++) {
            longest[i] = i - 5000;
        }
        int[] bigPos = {-1, 0, 9999};
        for (int pos : bigPos) {
            ListNode big = build(longest, pos);
            System.out.println("10000 nodes, pos " + pos
                    + " -> floyd " + hasCycle(big)
                    + ", set " + hasCycleWithSet(big)
                    + ", slow moves " + slowMoves(big));
        }
    }
}
