# Connect to GitHub

## One-time setup

### 1. Create a repository on GitHub

1. Go to [https://github.com/new](https://github.com/new)
2. Repository name: e.g. `problem-solving` or `ps2026`
3. **Public** (so recruiters can see it)
4. Do **not** add README, .gitignore, or license (this repo already has them)
5. Click **Create repository**

### 2. Link and push (replace YOUR_USER and REPO_NAME)

In a terminal from this folder (`ps2026`):

```powershell
git remote add origin https://github.com/YOUR_USER/REPO_NAME.git
git branch -M main
git push -u origin main
```

Use SSH if you prefer:

```powershell
git remote add origin git@github.com:YOUR_USER/REPO_NAME.git
git push -u origin main
```

### 3. Verify on GitHub

Open your repo page. You should see:

- `ps/README.md` — stats and charts (portfolio front page: set GitHub **About** link to raw README or use repo root README below)
- `ps/problems/` — your solutions
- `ps/docs/*.svg` — charts

**Tip:** Pin the repo on your GitHub profile for interviews.

---

## After each solved problem

In Cursor: **`/ps-submit`**

Then:

```powershell
git add ps/problems ps/tracker ps/README.md ps/docs
git commit -m "Add: problem name"
git push
```

---

## Optional: GitHub CLI

Install [GitHub CLI](https://cli.github.com/), then from `ps2026`:

```powershell
gh auth login
gh repo create problem-solving --public --source=. --remote=origin --push
```

---

## Make the portfolio README visible at repo root

GitHub shows the root `README.md` on the repo home page. The stats live in `ps/README.md`. Either:

- Copy or symlink content (run `-regen` keeps `ps/README.md` updated), or
- Add a short root README (already present) linking to [ps/README.md](ps/README.md)

After push, visit: `https://github.com/YOUR_USER/REPO_NAME`
