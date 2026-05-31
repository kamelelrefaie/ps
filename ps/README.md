# Problem Solving (Java)

> Living algorithms practice repo for LeetCode, Codeforces, and interview prep.
> Solutions in Java with tests, spaced-repetition review, and automated progress tracking.

*Last updated: 2026-05-31*

## Progress Snapshot

| Metric | Count |
|--------|------:|
| **Total solved** | **3** |
| Easy | 2 |
| Medium | 1 |
| Hard | 0 |
| Solved today | 3 |
| Solved this week | 3 |
| Due for review | 0 |

## Charts

![Difficulty](docs/difficulty-chart.svg)

![Platform](docs/platform-chart.svg)

![Activity](docs/activity-chart.svg)

## Recent Problems

| Date | Problem | Difficulty | Platform | Link |
|------|---------|------------|----------|------|
| 2026-05-31 | [Two Sum](problems/leetcode/easy/0001-two-sum) | Easy | LeetCode | [problem](https://leetcode.com/problems/two-sum/) |
| 2026-05-31 | [Restaurant](problems/codeforces/medium/cf-597b) | Medium | Codeforces | [problem](https://codeforces.com/problemset/problem/597/B) |
| 2026-05-31 | [Best Time To Buy And Sell Stock](problems/leetcode/easy/0121-best-time-to-buy-and-sell-stock) | Easy | LeetCode | [problem](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/) |

## Review Queue (Due Today)

_Nothing due today. Great job staying on top of reviews._

## Daily Workflow

Type **`/`** in Cursor: `/ps-day` · `/ps-new` · `/ps-hint` · `/ps-review` · `/ps-submit`

**See [DAILY.md](DAILY.md)** — cheat sheet. Code in `problems/.../Solution.java`. Push to GitHub after `/ps-submit`.

## Repository Layout

```text
ps/
  problems/          # One folder per problem (Solution + tests + metadata)
  tracker/           # problems.json registry
  docs/              # Generated SVG charts (auto-updated)
  src/main/java/     # Tracker CLI and shared utilities
  (repo root) .cursor/commands/  # /ps-day, /ps-new, ...
```

## Review Grades

| Grade | Meaning | Effect |
|-------|---------|--------|
| `again` | Could not solve from scratch | Review tomorrow |
| `hard` | Solved with significant hints | Shorter interval |
| `good` | Solved with minor struggle | Normal interval growth |
| `easy` | Instant recall | Longer interval |

---

_Stats and charts are generated locally. Run `-regen` after manual edits to `tracker/problems.json`._
