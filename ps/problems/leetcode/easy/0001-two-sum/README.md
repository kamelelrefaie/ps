# Two Sum

- **Platform:** LeetCode
- **Difficulty:** Easy
- **URL:** <https://leetcode.com/problems/two-sum/>
- **Solved:** 2026-05-31
- **Time:** O(n)
- **Space:** O(n)

## Approach

Single pass hash map storing value -> index. For each element, check if `target - nums[i]` exists in the map.

## Mistakes / Notes

Remember to store index after checking complement to avoid using the same element twice.
