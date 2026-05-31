# /ps-new

User message includes **URL** (+ optional `easy|medium|hard`, LeetCode number).

## 1. Scaffold

```powershell
.\ps.ps1 add URL DIFFICULTY NUMBER
```

Or `cd ps` + `mvn -q exec:java "-Dexec.args=-add URL DIFFICULTY NUMBER"` then `-regen`.

If already exists, show existing `ps/problems/...` path.

## 2. Fetch problem

Web-fetch URL for examples and constraints when possible.

## 3. Edit new folder under `ps/problems/.../`

- **SolutionTest.java** — real JUnit tests from examples (fail until implemented)
- **Solution.java** — signature + TODO stub only
- **metadata.yml** — complexities TBD if unknown

Templates live in `ps/templates/problem/`; do not leave generic scaffold fails.

## 4. Tell user

- Full path to **Solution.java**
- Problem id for `/ps-submit` and reviews
- Next: code → `/ps-hint` → `/ps-review` → `/ps-submit`
