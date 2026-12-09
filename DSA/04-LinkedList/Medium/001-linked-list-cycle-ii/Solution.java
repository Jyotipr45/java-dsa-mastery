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
     * Floyd's method in two phases. Phase 1 is the cycle check from Linked
     * List Cycle and finds a meeting point inside the cycle. Phase 2 moves
     * one pointer from the head and one from the meeting point, one step
     * each; they first meet at the start of the cycle. O(1) extra space, and
     * the list is only read.
     */
    public static ListNode detectCycle(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                // The meeting point is a whole number of laps from the head,
                // so a walk of a steps from either place ends on the same
                // node: the start of the cycle.
                ListNode fromHead = head;
                ListNode fromMeeting = slow;
                while (fromHead != fromMeeting) {
                    fromHead = fromHead.next;
                    fromMeeting = fromMeeting.next;
                }
                return fromHead;
            }
        }
        // fast reached the end, so there is no cycle.
        return null;
    }

    /**
     * Remembers every node visited. The first node seen twice is the first
     * node the walk comes back to, which is the start of the cycle.
     * O(n) extra space. ListNode does not override equals or hashCode, so the
     * set compares nodes by identity.
     */
    public static ListNode detectCycleWithSet(ListNode head) {
        Set<ListNode> visited = new HashSet<>();
        for (ListNode node = head; node != null; node = node.next) {
            if (!visited.add(node)) {
                return node;
            }
        }
        return null;
    }

    /**
     * A common slip, kept here to show its result: stopping after phase 1
     * and returning the meeting point. It is a node inside the cycle, but
     * usually not the first one.
     */
    public static ListNode meetingPoint(ListNode head) {
        ListNode slow = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                return slow;
            }
        }
        return null;
    }

    /**
     * Builds a list from the values and, if pos is not -1, links the last
     * node back to the node at index pos, the way the problem describes
     * its input. pos is only used here; detectCycle never sees it.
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

    /**
     * Names a node by its index, found by identity, and its value. Values can
     * repeat, so the value alone does not say which node was returned. The
     * walk stops after size nodes, so it ends even on a cyclic list.
     */
    static String name(ListNode head, ListNode node, int size) {
        if (node == null) {
            return "null";
        }
        ListNode current = head;
        for (int index = 0; index < size; index++) {
            if (current == node) {
                return "index " + index + " (value " + node.val + ")";
            }
            current = current.next;
        }
        return "a node not in the list";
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
            {7, 7, 7, 7},
            {1, 2, 3, 4, 5}
        };
        int[] testPos = {1, 0, -1, -1, 0, 1, 2, 2, -1};

        // Each method only reads the list, so all of them share one copy.
        for (int t = 0; t < testValues.length; t++) {
            int[] values = testValues[t];
            ListNode head = build(values, testPos[t]);
            System.out.println(describe(values, testPos[t])
                    + " -> floyd " + name(head, detectCycle(head), values.length)
                    + ", set " + name(head, detectCycleWithSet(head), values.length));
        }

        // Stopping after phase 1 returns the meeting point, not the start.
        int[] guideValues = {1, 2, 3, 4, 5, 6};
        ListNode guideList = build(guideValues, 2);
        System.out.println("meeting point on " + describe(guideValues, 2) + ": "
                + name(guideList, meetingPoint(guideList), guideValues.length));

        // The longest list the constraints allow: 10^4 nodes.
        int[] longest = new int[10000];
        for (int i = 0; i < longest.length; i++) {
            longest[i] = i - 5000;
        }
        int[] bigPos = {-1, 0, 5000, 9999};
        for (int pos : bigPos) {
            ListNode big = build(longest, pos);
            System.out.println("10000 nodes, pos " + pos
                    + " -> floyd " + name(big, detectCycle(big), longest.length)
                    + ", set " + name(big, detectCycleWithSet(big), longest.length));
        }
    }
}
