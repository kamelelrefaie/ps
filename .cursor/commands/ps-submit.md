# /ps-submit

Finalize the current problem and **refresh all portfolio stats** (registry, README, SVG charts).

## 1. Problem folder

`ps/problems/<platform>/<difficulty>/<folder>/`

## 2. Quality

- Complete `Solution.java` (warn if still stub-only)
- Update `README.md`: approach, time/space, mistakes
- Update `metadata.yml`: timeComplexity, spaceComplexity, notes, mistakes

## 3. Run (you execute — user does not)

```powershell
.\ps.ps1 done
```

This runs tests, then:

```powershell
mvn -q exec:java "-Dexec.args=-submit"
```

Which **must**:

1. Sync every `metadata.yml` → `tracker/problems.json`
2. Regenerate `ps/README.md` (counts, recent problems, review queue)
3. Regenerate `ps/docs/difficulty-chart.svg`, `platform-chart.svg`, `activity-chart.svg`

If tests already passed, you may run `-submit` alone after editing metadata.

## 4. Confirm to user

List what was updated:

- `tracker/problems.json`
- `README.md` + `docs/*.svg`
- Problem folder path (for GitHub)

Show brief stats: total solved, easy/medium/hard.

`git status` — stage `ps/problems/`, `ps/tracker/`, `ps/README.md`, `ps/docs/`. **Commit/push only if user asks.**

Optional spaced review: `.\ps.ps1 review PROBLEM_ID good`
