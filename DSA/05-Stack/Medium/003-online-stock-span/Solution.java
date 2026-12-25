import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class Solution {

    /**
     * Receives one daily price per call and returns that day's span: the
     * number of consecutive days, ending today and going backwards, whose
     * price was less than or equal to today's.
     */
    static class StockSpanner {
        // Each entry is {price, span}. The prices never increase from bottom
        // to top. A popped entry's span covers the days it had already
        // absorbed, so those days never need to be visited again.
        private final Deque<int[]> stack = new ArrayDeque<>();

        public int next(int price) {
            int span = 1; // today itself
            // Less than or equal: the span counts days with price <= today's.
            while (!stack.isEmpty() && stack.peek()[0] <= price) {
                span += stack.pop()[1];
            }
            stack.push(new int[] {price, span});
            return span;
        }
    }

    // Brute force: keep every price and walk back from today until a strictly
    // greater price appears. O(n) per call, O(n^2) in total for rising prices.
    static class StockSpannerBruteForce {
        private final List<Integer> prices = new ArrayList<>();

        public int next(int price) {
            prices.add(price);
            int span = 1;
            for (int j = prices.size() - 2; j >= 0 && prices.get(j) <= price; j--) {
                span++;
            }
            return span;
        }
    }

    // The previous greater loop from the Monotonic Stack guide: keep every
    // price in a list and a stack of indexes. The span is the distance to the
    // nearest earlier day with a strictly greater price.
    static class StockSpannerWithHistory {
        private final List<Integer> prices = new ArrayList<>();
        private final Deque<Integer> candidates = new ArrayDeque<>();

        public int next(int price) {
            int today = prices.size();
            prices.add(price);
            while (!candidates.isEmpty() && prices.get(candidates.peek()) <= price) {
                candidates.pop();
            }
            int span = candidates.isEmpty() ? today + 1 : today - candidates.peek();
            candidates.push(today);
            return span;
        }
    }

    // A mistake: popping only strictly smaller prices. An equal earlier price
    // then stops the span instead of being counted.
    static class StockSpannerPoppingSmallerOnly {
        private final Deque<int[]> stack = new ArrayDeque<>();

        public int next(int price) {
            int span = 1;
            while (!stack.isEmpty() && stack.peek()[0] < price) {
                span += stack.pop()[1];
            }
            stack.push(new int[] {price, span});
            return span;
        }
    }

    // Feeds the prices one at a time, as the problem does, and collects the spans.
    static int[] spans(int[] prices) {
        StockSpanner spanner = new StockSpanner();
        int[] result = new int[prices.length];
        for (int i = 0; i < prices.length; i++) {
            result[i] = spanner.next(prices[i]);
        }
        return result;
    }

    static int[] spansBruteForce(int[] prices) {
        StockSpannerBruteForce spanner = new StockSpannerBruteForce();
        int[] result = new int[prices.length];
        for (int i = 0; i < prices.length; i++) {
            result[i] = spanner.next(prices[i]);
        }
        return result;
    }

    static int[] spansWithHistory(int[] prices) {
        StockSpannerWithHistory spanner = new StockSpannerWithHistory();
        int[] result = new int[prices.length];
        for (int i = 0; i < prices.length; i++) {
            result[i] = spanner.next(prices[i]);
        }
        return result;
    }

    static int[] spansPoppingSmallerOnly(int[] prices) {
        StockSpannerPoppingSmallerOnly spanner = new StockSpannerPoppingSmallerOnly();
        int[] result = new int[prices.length];
        for (int i = 0; i < prices.length; i++) {
            result[i] = spanner.next(prices[i]);
        }
        return result;
    }

    static void show(int[] prices) {
        int[] answer = spans(prices);
        boolean agree = Arrays.equals(answer, spansBruteForce(prices))
                && Arrays.equals(answer, spansWithHistory(prices));
        System.out.println(Arrays.toString(prices) + " -> " + Arrays.toString(answer)
                + ", other approaches agree: " + agree);
    }

    public static void main(String[] args) {
        show(new int[] {100, 80, 60, 70, 60, 75, 85});
        show(new int[] {7, 2, 1, 2});
        show(new int[] {5});
        show(new int[] {3, 3, 3});
        show(new int[] {1, 2, 3, 4});
        show(new int[] {4, 3, 2, 1});

        int[] repeated = {7, 2, 1, 2};
        System.out.println("popping on <, [7, 2, 1, 2] -> "
                + Arrays.toString(spansPoppingSmallerOnly(repeated)));
        int[] flat = {3, 3, 3};
        System.out.println("popping on <, [3, 3, 3] -> "
                + Arrays.toString(spansPoppingSmallerOnly(flat)));

        // Largest input: 10^4 calls. Rising prices make every span reach back
        // to the first day; falling prices make every span 1.
        int n = 10000;
        int[] rising = new int[n];
        int[] falling = new int[n];
        for (int i = 0; i < n; i++) {
            rising[i] = 1 + i;
            falling[i] = 100000 - i;
        }
        int[] risingSpans = spans(rising);
        int[] fallingSpans = spans(falling);
        System.out.println("10^4 rising prices, last span " + risingSpans[n - 1]
                + ", matches brute force: " + Arrays.equals(risingSpans, spansBruteForce(rising)));
        System.out.println("10^4 falling prices, last span " + fallingSpans[n - 1]
                + ", matches brute force: " + Arrays.equals(fallingSpans, spansBruteForce(falling)));

        // Random inputs with a fixed seed, so the output is the same on every
        // run. Small price ranges give many repeated prices.
        Random random = new Random(901);
        boolean allAgree = true;
        for (int test = 0; test < 2000; test++) {
            int[] prices = new int[1 + random.nextInt(200)];
            int range = 1 + random.nextInt(20);
            for (int i = 0; i < prices.length; i++) {
                prices[i] = 1 + random.nextInt(range);
            }
            int[] expected = spansBruteForce(prices);
            allAgree &= Arrays.equals(expected, spans(prices))
                    && Arrays.equals(expected, spansWithHistory(prices));
        }
        System.out.println("2000 random inputs, all three approaches agree: " + allAgree);
    }
}
