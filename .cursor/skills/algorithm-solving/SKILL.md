---
name: algorithm-solving
description: >-
  Java algorithms repo workflow: slash commands /ps-day /ps-new /ps-hint /ps-review
  /ps-submit, scaffold problems under ps/problems/, run ps.ps1 and Maven for the user.
  Use for LeetCode/Codeforces links, daily start, hints, code review, or submit.
---

# Algorithm Solving

## User never runs commands

From repo root or `ps/`:

```powershell
.\ps.ps1 today
.\ps.ps1 add URL easy
.\ps.ps1 done
```

Or: `cd ps` then `mvn -q exec:java "-Dexec.args=-add URL medium"`

## Slash commands

| Command | You do |
|---------|--------|
| `/ps-day` | `ps.ps1 today` — reviews first, then stats |
| `/ps-new` | `-add` URL, fetch examples, fill tests + stub in new folder |
| `/ps-hint` | Hints only, no full solution |
| `/ps-review` | Critique `Solution.java` (not submit) |
| `/ps-submit` | `ps.ps1 done` (tests + `-submit`): sync `problems.json`, regenerate `README.md` + all `docs/*.svg` charts |

Command prompts: `.cursor/commands/ps-*.md`

## Code location

`ps/problems/<platform>/<difficulty>/<folder>/Solution.java`

## Submit → stats + GitHub

`/ps-submit` must run `.\ps.ps1 done` or `mvn -q exec:java "-Dexec.args=-submit"` so:

- `tracker/problems.json` is synced from `metadata.yml`
- `README.md` stats tables are regenerated
- `docs/difficulty-chart.svg`, `platform-chart.svg`, `activity-chart.svg` are regenerated

Then remind: commit `ps/problems/...`, `ps/tracker/`, `ps/README.md`, `ps/docs/` — push when ready.

## Docs

- [ps/DAILY.md](ps/DAILY.md)
- Templates: [ps/templates/problem/](ps/templates/problem/)
