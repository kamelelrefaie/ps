import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.StringTokenizer;

/**
 * Codeforces 597B - Restaurant
 * Submit this file on Codeforces (Java 17 or Java 21).
 * https://codeforces.com/problemset/problem/597/B
 */
public class Main {
    public static void main(String[] args) throws Exception {
        FastReader in = new FastReader();
        int n = in.nextInt();
        int[][] intervals = new int[n][2];
        for (int i = 0; i < n; i++) {
            intervals[i][0] = in.nextInt();
            intervals[i][1] = in.nextInt();
        }

        Arrays.sort(intervals, Comparator.comparingInt(a -> a[1]));
        int count = 0;
        int lastFinish = 0;
        for (int[] order : intervals) {
            if (order[0] > lastFinish) {
                count++;
                lastFinish = order[1];
            }
        }
        System.out.println(count);
    }

  /** Skips blank lines; reads integers token-by-token (safe for Codeforces stdin). */
    static final class FastReader {
        private final BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer st = new StringTokenizer("");

        int nextInt() throws Exception {
            while (!st.hasMoreTokens()) {
                st = new StringTokenizer(br.readLine());
            }
            return Integer.parseInt(st.nextToken());
        }
    }
}
