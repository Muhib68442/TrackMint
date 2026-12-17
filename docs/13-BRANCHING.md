# 13 — Branching and Archive (Current State)

> Updated after the repository was reinitialized and the `V1` / `V2` branches
> were created. This document now reflects the **actual** state.

## 1. Current repository state (verified)

| Item | Value |
|------|-------|
| Repo root | `G:\Trackmint v2.0.1` |
| Current branch | `V2` |
| Remote | `https://github.com/Muhib68442/TrackMint.git` |
| `master` | `273b76f` · tracks `origin/master` |
| `V1` | `4f75d96` · tracks `origin/V1` (pushed) |
| `V2` | `917388b` · **no upstream yet** (not pushed) |
| Working tree | Clean except untracked `docs/` |
| Latest V2 commit | `917388b move V1 files for reference` |
| Archive commit (V1) | `4f75d96 Archive V1` |

### Branch history

```
master  273b76f  Stability Testing 01
          │
          ├── V1  4f75d96  Archive V1                 (origin/V1)
          │
          └── V2  917388b  move V1 files for reference (current, no upstream)
```

### Working tree layout on V2

```
Trackmint v2.0.1/
├── .git/
├── docs/                  # planning docs (untracked)
└── Trackmint V1/          # frozen v1 web app (committed on V2 for reference)
    ├── res/
    ├── Slides/
    ├── index.html
    └── trackmint_backup_28-08-2025-_23-20-24.json
```

> Note the folder name is **`Trackmint V1`** (capital V), not `Trackmint v1`.
> Earlier drafts used lowercase; all current docs now use the real name.

## 2. Branch model

| Branch | Purpose | Status |
|--------|---------|--------|
| `master` | Original main line | Preserved, tracks `origin/master` |
| `V1` | Frozen archive of the web app | Done, pushed to `origin/V1` |
| `V2` | Active Android development | Current, **needs upstream** |

Rules:
- `V1` is frozen; do not develop there.
- All new work happens on `V2`.
- `master` stays untouched until v2 is accepted, then you decide whether to
  merge/fast-forward.
- Keep `Trackmint V1/` on V2 as a read-only reference (your current choice).
  It duplicates the V1 branch but is harmless and useful while porting.

## 3. What is already done

- ✅ `V1` branch created and committed (`Archive V1`).
- ✅ `V1` pushed to `origin/V1`.
- ✅ `V2` created and currently checked out.
- ✅ V1 files moved into `Trackmint V1/` on V2 for reference.
- ✅ Planning docs written in `docs/` (untracked).
- ❌ `V2` has no upstream and has not been pushed.
- ❌ `docs/` is not committed yet.

## 4. Next commands (you run)

### Step 1 — Commit the planning docs on V2
```bash
cd "G:\Trackmint v2.0.1"
git status
git add docs
git commit -m "docs: add TrackMint v2 planning documentation"
```

### Step 2 — Publish V2
```bash
git push -u origin V2
```
After this, `V2` tracks `origin/V2`.

### Step 3 — Optional: tag the v1 archive
```bash
git tag -a v1.0.3 -m "TrackMint v1.0.3 final web release" V1
git push origin v1.0.3
```

### Step 4 — Continue v2 development
```bash
git checkout V2
# scaffold the Android project, then:
git add .
git commit -m "feat: scaffold TrackMint v2 Android app"
```

## 5. Optional cleanup later

You currently keep the archive on both `V1` and `V2`. If you later want a lean
V2 tree:

```bash
# on V2
git rm -r "Trackmint V1"
git commit -m "chore: remove v1 archive from V2 (kept on V1 branch)"
```

The archive remains fully recoverable from `V1` / `origin/V1`.

## 6. Recommended V2 layout (target)

```
Trackmint v2.0.1/          (V2 branch)
├── docs/                  # planning + architecture
├── app/                   # Android application module
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
└── Trackmint V1/          # optional reference copy
```

On V1:

```
Trackmint v2.0.1/          (V1 branch)
└── Trackmint V1/          # HTML/CSS/JS/jQuery app + slides + sample backup
```

## 7. `.gitignore` (recommended for V2)

```gitignore
# Android
*.iml
.gradle/
/local.properties
/.idea/
/build/
/captures/
.externalNativeBuild/
.cxx/
app/build/

# Secrets / signing
*.jks
*.keystore
keystore.properties

# OS
.DS_Store
Thumbs.db
```

Keep `app/schemas/` **committed** if you want Room migration tests to verify
schema history.

## 8. Safety notes

- The sample backup `trackmint_backup_28-08-2025-_23-20-24.json` contains example
  personal records. It is inside `Trackmint V1/`; avoid publishing it if you
  make the repository public. It is already on `V1`/`origin/V1`, so decide
  deliberately.
- Never commit a keystore or passwords.
- Review `git status` before each commit.
- Commits are made only when requested. Pushes are made only when requested.
