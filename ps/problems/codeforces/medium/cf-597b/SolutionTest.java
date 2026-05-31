package cf597b;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SolutionTest {
    private final Solution solution = new Solution();

    @Test
    void example1_twoOrdersOnlyOneFits() {
        assertEquals(1, solution.maxOrders(new int[][]{{7, 11}, {4, 7}}));
    }

    @Test
    void example2_fiveChainPickThree() {
        assertEquals(3, solution.maxOrders(new int[][]{
                {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}
        }));
    }

    @Test
    void example3_sixOrdersPickTwo() {
        assertEquals(2, solution.maxOrders(new int[][]{
                {4, 8}, {1, 6}, {5, 7}, {2, 4}, {3, 5}, {1, 3}
        }));
    }

    @Test
    void solveFromInput_matchesExample1() {
        String input = "2\n7 11\n4 7\n";
        assertEquals(1, solution.solveFromInput(input));
    }

}
