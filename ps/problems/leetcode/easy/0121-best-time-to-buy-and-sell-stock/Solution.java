package p0121besttimetobuyandsellstock;

/**
 * LeetCode 121 - Best Time to Buy and Sell Stock
 * One buy, one sell; maximize profit. Time: O(n), Space: O(1)
 */
public class Solution {

    public int maxProfit(int[] prices) {
        int result = 0;
        int minPrice = Integer.MAX_VALUE;

        for (int price : prices) {
            result = Math.max(result, price - minPrice);
            minPrice = Math.min(minPrice, price);
        }
        return result;
    }
}
