import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

public class Solution {

    /**
     * For each day, returns how many days you have to wait for a strictly
     * warmer temperature, or 0 if no later day is warmer.
     */
    public static int[] dailyTemperatures(int[] temperatures) {
        int[] answer = new int[temperatures.length]; // starts as all 0: "no warmer day"
        // Indexes of days still waiting for a warmer day. Their temperatures
        // never increase from bottom to top.
        Deque<Integer> waiting = new ArrayDeque<>();

        for (int i = 0; i < temperatures.length; i++) {
            // Day i is the first warmer day for every waiting day that is colder.
            // Those days sit on top, because the stack is sorted. Strictly colder
            // only: a day with the same temperature is not warmer, so it keeps waiting.
            while (!waiting.isEmpty() && temperatures[waiting.peek()] < temperatures[i]) {
                int day = waiting.pop();
                answer[day] = i - day;
            }
            waiting.push(i);
        }
        // Days still on the stack never found a warmer day; their answer stays 0.
        return answer;
    }

    // Brute force: from each day, scan forward until a warmer day. O(n^2) in
    // the worst case, such as a run of equal or falling temperatures.
    static int[] dailyTemperaturesBruteForce(int[] temperatures) {
        int[] answer = new int[temperatures.length];
        for (int i = 0; i < temperatures.length; i++) {
            for (int j = i + 1; j < temperatures.length; j++) {
                if (temperatures[j] > temperatures[i]) {
                    answer[i] = j - i;
                    break;
                }
            }
        }
        return answer;
    }

    // Uses the small temperature range (30 to 100). Scan from right to left
    // and remember the nearest later index of every temperature seen so far.
    // The answer for day i is the nearest of those indexes over all warmer
    // temperatures. O(n * W) time, where W = 71 is the size of the range.
    static int[] dailyTemperaturesNextIndexTable(int[] temperatures) {
        int[] answer = new int[temperatures.length];
        int[] nextIndexOf = new int[101];
        Arrays.fill(nextIndexOf, Integer.MAX_VALUE); // not seen yet
        for (int i = temperatures.length - 1; i >= 0; i--) {
            int nearest = Integer.MAX_VALUE;
            for (int t = temperatures[i] + 1; t <= 100; t++) {
                nearest = Math.min(nearest, nextIndexOf[t]);
            }
            if (nearest != Integer.MAX_VALUE) {
                answer[i] = nearest - i;
            }
            nextIndexOf[temperatures[i]] = i;
        }
        return answer;
    }

    // A common mistake: popping on equal temperatures as well. A day with the
    // same temperature is then counted as "warmer".
    static int[] dailyTemperaturesPoppingEqual(int[] temperatures) {
        int[] answer = new int[temperatures.length];
        Deque<Integer> waiting = new ArrayDeque<>();
        for (int i = 0; i < temperatures.length; i++) {
            while (!waiting.isEmpty() && temperatures[waiting.peek()] <= temperatures[i]) {
                int day = waiting.pop();
                answer[day] = i - day;
            }
            waiting.push(i);
        }
        return answer;
    }

    static void show(int[] temperatures) {
        int[] answer = dailyTemperatures(temperatures);
        boolean agree = Arrays.equals(answer, dailyTemperaturesBruteForce(temperatures))
                && Arrays.equals(answer, dailyTemperaturesNextIndexTable(temperatures));
        System.out.println(Arrays.toString(temperatures) + " -> " + Arrays.toString(answer)
                + ", other approaches agree: " + agree);
    }

    public static void main(String[] args) {
        show(new int[] {73, 74, 75, 71, 69, 72, 76, 73});
        show(new int[] {30, 40, 50, 60});
        show(new int[] {30, 60, 90});
        show(new int[] {50});
        show(new int[] {90, 80, 70, 60});
        show(new int[] {55, 55, 55});
        show(new int[] {70, 70, 75});

        int[] equal = {70, 70, 75};
        System.out.println("popping on <=, [70, 70, 75] -> "
                + Arrays.toString(dailyTemperaturesPoppingEqual(equal)));
        int[] flat = {55, 55, 55};
        System.out.println("popping on <=, [55, 55, 55] -> "
                + Arrays.toString(dailyTemperaturesPoppingEqual(flat)));

        // Largest input: 10^5 days at 30 degrees, then one day at 31. Every day
        // waits on the stack until the last day answers all of them at once.
        int n = 100000;
        int[] large = new int[n];
        Arrays.fill(large, 30);
        large[n - 1] = 31;
        int[] largeAnswer = dailyTemperatures(large);
        System.out.println("10^5 days, first answer " + largeAnswer[0]
                + ", second to last " + largeAnswer[n - 2]
                + ", last " + largeAnswer[n - 1]
                + ", matches table: " + Arrays.equals(largeAnswer, dailyTemperaturesNextIndexTable(large)));

        // Random inputs with a fixed seed, so the output is the same on every run.
        Random random = new Random(739);
        boolean allAgree = true;
        for (int test = 0; test < 2000; test++) {
            int[] temperatures = new int[1 + random.nextInt(300)];
            int range = 1 + random.nextInt(71); // few distinct values means many repeats
            for (int i = 0; i < temperatures.length; i++) {
                temperatures[i] = 30 + random.nextInt(range);
            }
            int[] expected = dailyTemperaturesBruteForce(temperatures);
            allAgree &= Arrays.equals(expected, dailyTemperatures(temperatures))
                    && Arrays.equals(expected, dailyTemperaturesNextIndexTable(temperatures));
        }
        System.out.println("2000 random inputs, all three approaches agree: " + allAgree);
    }
}
