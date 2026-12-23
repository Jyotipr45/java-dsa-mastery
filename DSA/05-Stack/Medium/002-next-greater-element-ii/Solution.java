import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

public class Solution {

    /**
     * For each position of a circular array, returns the first strictly greater
     * value found by walking right and wrapping round to the start, or -1 if
     * there is none.
     */
    public static int[] nextGreaterElements(int[] nums) {
        int n = nums.length;
        int[] answer = new int[n];
        Arrays.fill(answer, -1);
        // Indexes still waiting for a greater value. Their values never
        // increase from bottom to top.
        Deque<Integer> waiting = new ArrayDeque<>();

        // Two passes over the indexes. In the second pass, the values before
        // a waiting index get their chance to answer it.
        for (int k = 0; k < 2 * n; k++) {
            int i = k % n;
            // Strictly smaller only: an equal value is not greater.
            while (!waiting.isEmpty() && nums[waiting.peek()] < nums[i]) {
                answer[waiting.pop()] = nums[i];
            }
            // Every index already waits after the first pass. Pushing it again
            // in the second pass would only add work.
            if (k < n) {
                waiting.push(i);
            }
        }
        // Indexes still on the stack hold the maximum value; nothing is greater.
        return answer;
    }

    // Brute force: from each index, check the next n - 1 positions, wrapping
    // round with % n. O(n^2) in the worst case, such as all values equal.
    static int[] nextGreaterElementsBruteForce(int[] nums) {
        int n = nums.length;
        int[] answer = new int[n];
        Arrays.fill(answer, -1);
        for (int i = 0; i < n; i++) {
            for (int step = 1; step < n; step++) {
                int j = (i + step) % n;
                if (nums[j] > nums[i]) {
                    answer[i] = nums[j];
                    break;
                }
            }
        }
        return answer;
    }

    // Copy the array twice into a new array of length 2n, run the ordinary
    // next greater loop on it, and keep the first n answers. Same answers,
    // but O(n) extra space for the copy.
    static int[] nextGreaterElementsDoubled(int[] nums) {
        int n = nums.length;
        int[] doubled = new int[2 * n];
        for (int k = 0; k < 2 * n; k++) {
            doubled[k] = nums[k % n];
        }
        int[] answerDoubled = new int[2 * n];
        Arrays.fill(answerDoubled, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int k = 0; k < 2 * n; k++) {
            while (!waiting.isEmpty() && doubled[waiting.peek()] < doubled[k]) {
                answerDoubled[waiting.pop()] = doubled[k];
            }
            waiting.push(k);
        }
        return Arrays.copyOf(answerDoubled, n);
    }

    // A mistake: one pass only, as for a normal array. Values that can only
    // be answered by wrapping round stay -1.
    static int[] nextGreaterOnePass(int[] nums) {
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

    // A mistake: popping on equal values as well. An equal value is then
    // reported as "greater".
    static int[] nextGreaterPoppingEqual(int[] nums) {
        int n = nums.length;
        int[] answer = new int[n];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int k = 0; k < 2 * n; k++) {
            int i = k % n;
            while (!waiting.isEmpty() && nums[waiting.peek()] <= nums[i]) {
                answer[waiting.pop()] = nums[i];
            }
            if (k < n) {
                waiting.push(i);
            }
        }
        return answer;
    }

    // Pushes in both passes and counts the pushes, to show what the k < n
    // guard saves. pushes[0] receives the count.
    static int[] nextGreaterPushingTwice(int[] nums, int[] pushes) {
        int n = nums.length;
        int[] answer = new int[n];
        Arrays.fill(answer, -1);
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int k = 0; k < 2 * n; k++) {
            int i = k % n;
            while (!waiting.isEmpty() && nums[waiting.peek()] < nums[i]) {
                answer[waiting.pop()] = nums[i];
            }
            waiting.push(i);
            pushes[0]++;
        }
        return answer;
    }

    static void show(int[] nums) {
        int[] answer = nextGreaterElements(nums);
        boolean agree = Arrays.equals(answer, nextGreaterElementsBruteForce(nums))
                && Arrays.equals(answer, nextGreaterElementsDoubled(nums));
        System.out.println(Arrays.toString(nums) + " -> " + Arrays.toString(answer)
                + ", other approaches agree: " + agree);
    }

    public static void main(String[] args) {
        show(new int[] {1, 2, 1});
        show(new int[] {1, 2, 3, 4, 3});
        show(new int[] {5, 1, 4, 2, 3});
        show(new int[] {7});
        show(new int[] {5, 5, 5});
        show(new int[] {2, 2, 3});
        show(new int[] {-3, -1, -2});

        int[] wrap = {5, 1, 4, 2, 3};
        System.out.println("one pass only, [5, 1, 4, 2, 3] -> "
                + Arrays.toString(nextGreaterOnePass(wrap)));
        int[] flat = {5, 5, 5};
        System.out.println("popping on <=, [5, 5, 5] -> "
                + Arrays.toString(nextGreaterPoppingEqual(flat)));
        int[] pushes = new int[1];
        int[] twice = nextGreaterPushingTwice(wrap, pushes);
        System.out.println("pushing in both passes, [5, 1, 4, 2, 3] -> " + Arrays.toString(twice)
                + ", same answers: " + Arrays.equals(twice, nextGreaterElements(wrap))
                + ", pushes: " + pushes[0] + " instead of " + wrap.length);

        // Largest input: 10^4 strictly decreasing values starting at 10^9.
        // Every index waits through the first pass, and index 0 answers all
        // of them as soon as the second pass begins.
        int n = 10000;
        int[] large = new int[n];
        for (int i = 0; i < n; i++) {
            large[i] = 1000000000 - i;
        }
        int[] largeAnswer = nextGreaterElements(large);
        System.out.println("10^4 decreasing values, first answer " + largeAnswer[0]
                + ", second " + largeAnswer[1]
                + ", last " + largeAnswer[n - 1]
                + ", matches brute force: "
                + Arrays.equals(largeAnswer, nextGreaterElementsBruteForce(large)));

        // Random inputs with a fixed seed, so the output is the same on every run.
        // Small ranges around zero give negative values and many repeats.
        Random random = new Random(503);
        boolean allAgree = true;
        for (int test = 0; test < 2000; test++) {
            int[] nums = new int[1 + random.nextInt(200)];
            int range = 1 + random.nextInt(20);
            for (int i = 0; i < nums.length; i++) {
                nums[i] = random.nextInt(2 * range + 1) - range;
            }
            int[] expected = nextGreaterElementsBruteForce(nums);
            allAgree &= Arrays.equals(expected, nextGreaterElements(nums))
                    && Arrays.equals(expected, nextGreaterElementsDoubled(nums));
        }
        System.out.println("2000 random inputs, all three approaches agree: " + allAgree);
    }
}
