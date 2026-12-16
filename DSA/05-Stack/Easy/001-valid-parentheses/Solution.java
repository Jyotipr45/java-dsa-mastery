import java.util.ArrayDeque;
import java.util.Deque;

public class Solution {

    /**
     * Returns true if every closing bracket in s closes the most recent
     * unclosed opening bracket of the same type, and no opening bracket is
     * left unclosed. s contains only the characters ()[]{}.
     */
    public static boolean isValid(String s) {
        // Opening brackets that are still waiting for their closing bracket.
        // The top is always the one that must be closed next.
        Deque<Character> open = new ArrayDeque<>();

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(' || c == '[' || c == '{') {
                open.push(c);
            } else {
                // A closing bracket with nothing to close.
                if (open.isEmpty()) {
                    return false;
                }
                // It must close the most recent opening bracket, and the types must match.
                char last = open.pop();
                if (!matches(last, c)) {
                    return false;
                }
            }
        }
        // Anything still on the stack was opened and never closed.
        return open.isEmpty();
    }

    static boolean matches(char opening, char closing) {
        return (opening == '(' && closing == ')')
            || (opening == '[' && closing == ']')
            || (opening == '{' && closing == '}');
    }

    /**
     * Brute force: an adjacent pair such as "()" can always be removed from a
     * valid string, so keep removing pairs until none are left.
     * O(n^2) time in the worst case, O(n) extra space for the new strings.
     */
    public static boolean isValidByRemovingPairs(String s) {
        String current = s;
        while (true) {
            String next = current.replace("()", "").replace("[]", "").replace("{}", "");
            if (next.equals(current)) {
                return current.isEmpty();
            }
            current = next;
        }
    }

    /**
     * Incorrect for this problem: one counter checks only that brackets are
     * balanced in number and never close too early. It ignores the types and
     * the order of different types.
     */
    public static boolean isValidByCounter(String s) {
        int depth = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(' || c == '[' || c == '{') {
                depth++;
            } else {
                depth--;
                if (depth < 0) {
                    return false;
                }
            }
        }
        return depth == 0;
    }

    /** Incorrect: the stack version without the final emptiness check. */
    public static boolean isValidWithoutFinalCheck(String s) {
        Deque<Character> open = new ArrayDeque<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(' || c == '[' || c == '{') {
                open.push(c);
            } else {
                if (open.isEmpty() || !matches(open.pop(), c)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void main(String[] args) {
        String[] testCases = {"()", "()[]{}", "(]", "([])", "{[()()]}", "([)]", "(()", "())", "]", "(", "){"};

        for (String s : testCases) {
            boolean answer = isValid(s);
            boolean sameAsBruteForce = answer == isValidByRemovingPairs(s);
            System.out.println("\"" + s + "\" -> " + answer + ", matches pair removal: " + sameAsBruteForce);
        }

        System.out.println("one counter, \"([)]\" -> " + isValidByCounter("([)]"));
        System.out.println("one counter, \"(]\" -> " + isValidByCounter("(]"));
        System.out.println("no final check, \"(()\" -> " + isValidWithoutFinalCheck("(()"));

        // The largest input allowed: 5000 opening brackets, then 5000 closing ones.
        StringBuilder nested = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            nested.append('(');
        }
        for (int i = 0; i < 5000; i++) {
            nested.append(')');
        }
        System.out.println("5000 nested pairs -> " + isValid(nested.toString()));
    }
}
