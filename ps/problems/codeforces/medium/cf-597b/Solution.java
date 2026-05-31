package cf597b;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Codeforces 597B - Restaurant
 * Greedy interval scheduling: sort by finish time, take next compatible order.
 * Time: O(n log n), Space: O(n)
 */
public class Solution {

    /**
     * @param intervals each row is [start, finish] (1-based times as in problem)
     * @return maximum number of non-overlapping orders (end == next start is NOT allowed)
     */
    public int maxOrders(int[][] intervals) {
        Arrays.sort(intervals, Comparator.comparingInt(a -> a[1]));
        int count = 0;
        int lastFinish = 0;

        for (int[] interval : intervals) {
            if (interval[0] > lastFinish) {
                count++;
                lastFinish = interval[1];
            }
        }

        return count;
    }

    /** Competitive programming style: parse stdin format from problem statement. */
    public int solveFromInput(String input) {
        String[] tokens = input.trim().split("\\s+");
        int idx = 0;
        int n = Integer.parseInt(tokens[idx++]);
        int[][] intervals = new int[n][2];
        for (int i = 0; i < n; i++) {
            intervals[i][0] = Integer.parseInt(tokens[idx++]);
            intervals[i][1] = Integer.parseInt(tokens[idx++]);
        }
        return maxOrders(intervals);
    }
}
