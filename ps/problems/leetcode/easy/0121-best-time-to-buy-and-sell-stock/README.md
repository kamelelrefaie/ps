# Best Time to Buy and Sell Stock (LeetCode 121)

- **Platform:** LeetCode
- **Difficulty:** Easy
- **URL:** <https://leetcode.com/problems/best-time-to-buy-and-sell-stock/>
- **Solved:** 2026-05-31
- **Time:** O(n)
- **Space:** O(1)

## Problem

Given `prices[i]` = stock price on day `i`, pick **one** buy day and **one later** sell day to maximize profit. Return `0` if no profit.

## Approach

One pass: track `minPrice` seen so far. At each day, update `result = max(result, price - minPrice)`, then `minPrice = min(minPrice, price)`.

## Mistakes / Notes

Do not initialize `minPrice` to `0` — use `Integer.MAX_VALUE` or `prices[0]`, otherwise profit is inflated.
