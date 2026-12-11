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
     * Finds the first middle, reverses the second half in place, compares the
     * two halves, then reverses the second half back so the caller gets the
     * list unchanged. O(n) time and O(1) extra space.
     */
    public static boolean isPalindrome(ListNode head) {
        if (head == null) {
            return true;
        }

        // The first middle: for even lengths the first half ends here, so the
        // two halves have the same length. For odd lengths it is the true
        // middle, which stays with the first half and is never compared.
        ListNode firstMiddle = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            firstMiddle = firstMiddle.next;
            fast = fast.next.next;
        }

        ListNode secondHalf = reverse(firstMiddle.next);

        // The reversed second half is never longer than the first half, so it
        // decides when to stop.
        boolean palindrome = true;
        ListNode left = head;
        ListNode right = secondHalf;
        while (right != null) {
            if (left.val != right.val) {
                palindrome = false;
                break;
            }
            left = left.next;
            right = right.next;
        }

        // Put the second half back. firstMiddle.next still points at the node
        // that is now the tail of the reversed half, so reattach the new head.
        firstMiddle.next = reverse(secondHalf);
        return palindrome;
    }

    /** The iterative reversal from Reverse Linked List. */
    static ListNode reverse(ListNode head) {
        ListNode previous = null;
        ListNode current = head;
        while (current != null) {
            ListNode next = current.next;
            current.next = previous;
            previous = current;
            current = next;
        }
        return previous;
    }

    /**
     * Copies the values into a list and checks it with two pointers from both
     * ends. Simple, and leaves the input alone, but uses O(n) extra space.
     */
    public static boolean isPalindromeByArrayList(ListNode head) {
        List<Integer> values = new ArrayList<>();
        for (ListNode node = head; node != null; node = node.next) {
            values.add(node.val);
        }
        int left = 0;
        int right = values.size() - 1;
        while (left < right) {
            // intValue() compares the numbers, not the Integer objects.
            if (values.get(left).intValue() != values.get(right).intValue()) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    /**
     * A common slip, kept here to show its result: it finds the second middle
     * but still reverses from the node after it. For even lengths the second
     * half is then one node short, and the inner pair is never compared.
     */
    public static boolean isPalindromeUsingSecondMiddle(ListNode head) {
        ListNode middle = head;
        ListNode fast = head;
        while (fast != null && fast.next != null) {
            middle = middle.next;
            fast = fast.next.next;
        }
        ListNode secondHalf = reverse(middle.next);
        boolean palindrome = true;
        ListNode left = head;
        ListNode right = secondHalf;
        while (right != null) {
            if (left.val != right.val) {
                palindrome = false;
                break;
            }
            left = left.next;
            right = right.next;
        }
        middle.next = reverse(secondHalf);
        return palindrome;
    }

    /**
     * The preferred method without the last step, kept here to show what the
     * caller is left with when the second half is not reversed back.
     */
    public static boolean isPalindromeWithoutRestoring(ListNode head) {
        ListNode firstMiddle = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            firstMiddle = firstMiddle.next;
            fast = fast.next.next;
        }
        ListNode right = reverse(firstMiddle.next);
        ListNode left = head;
        while (right != null) {
            if (left.val != right.val) {
                return false;
            }
            left = left.next;
            right = right.next;
        }
        return true;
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

    /** True when the list still holds exactly these node objects, in order. */
    static boolean sameNodes(ListNode head, ListNode[] nodes) {
        ListNode node = head;
        for (ListNode expected : nodes) {
            if (node != expected) {
                return false;
            }
            node = node.next;
        }
        return node == null;
    }

    static ListNode[] nodesOf(ListNode head) {
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode node = head; node != null; node = node.next) {
            nodes.add(node);
        }
        return nodes.toArray(new ListNode[0]);
    }

    public static void main(String[] args) {
        int[][] testCases = {
            {1, 2, 2, 1},
            {1, 2},
            {1, 2, 3, 2, 1},
            {1, 2, 3, 3, 2, 1},
            {7},
            {4, 4},
            {1, 2, 3, 1},
            {1, 2, 3, 4, 2, 1},
            {0, 0, 9, 0}
        };

        for (int[] values : testCases) {
            ListNode head = build(values);
            ListNode[] before = nodesOf(head);
            System.out.println("input: " + toText(head));
            System.out.println("  reverse half: " + isPalindrome(head)
                    + ", list unchanged: " + sameNodes(head, before));
            System.out.println("  array list:   " + isPalindromeByArrayList(head));
        }

        // Using the second middle skips the inner pair on even lengths.
        System.out.println("second middle on [1, 2, 3, 1]: " + isPalindromeUsingSecondMiddle(build(1, 2, 3, 1)));
        System.out.println("second middle on [1, 2, 3, 2, 1]: " + isPalindromeUsingSecondMiddle(build(1, 2, 3, 2, 1)));

        // Without the restoring step the caller's list loses its second half.
        ListNode notRestored = build(1, 2, 2, 1);
        System.out.println("without restoring: " + isPalindromeWithoutRestoring(notRestored)
                + ", list is now " + toText(notRestored));

        // The longest list the constraints allow: 10^5 nodes holding 0 to 9.
        int n = 100000;
        int[] longest = new int[n];
        for (int i = 0; i < n / 2; i++) {
            longest[i] = i % 10;
            longest[n - 1 - i] = i % 10;
        }
        ListNode big = build(longest);
        ListNode[] bigNodes = nodesOf(big);
        System.out.println("10^5 nodes, palindrome: " + isPalindrome(big)
                + ", unchanged: " + sameNodes(big, bigNodes));
        // Change one value of the inner pair, the last pair to be compared.
        bigNodes[n / 2].val = (bigNodes[n / 2].val + 1) % 10;
        System.out.println("10^5 nodes, inner value changed: " + isPalindrome(big)
                + ", unchanged: " + sameNodes(big, bigNodes)
                + ", array list: " + isPalindromeByArrayList(big));
    }
}
