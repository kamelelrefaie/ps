# Restaurant (Codeforces 597B)

- **Platform:** Codeforces
- **Difficulty:** Medium
- **URL:** <https://codeforces.com/problemset/problem/597/B>
- **Solved:** 2026-05-31
- **Time:** O(n log n)
- **Space:** O(n)

## Problem

Given `n` rental orders `[l_i, r_i]`, choose the **maximum** number of orders such that no two overlap. If one order ends at time `t`, another cannot start at `t`.

## Approach

Greedy: sort orders by finish time `r_i`, take each order with `l_i >` last chosen finish (strict — sharing an endpoint is not allowed).

- Time: O(n log n)
- Space: O(n)

## Codeforces submit

See [CODEFORCES.md](CODEFORCES.md) — copy `ps/codeforces-submissions/597B-Restaurant/Main.java` into the Codeforces submit box.

## Mistakes / Notes

First attempt: used index instead of last finish time when greedy scanning.
