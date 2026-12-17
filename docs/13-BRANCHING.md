# 13 — Branching and Archive

This document reflects the repository state after the 2026-12-17 docs commit.
Git is authoritative if anything changes afterward.

## 1. Verified current state

| Item | Value |
|------|-------|
| Repo root | `G:\Trackmint v2.0.1` |
| Current branch | `V2` |
| Remote | `https://github.com/Muhib68442/TrackMint.git` |
| HEAD | `7423aca` · `docs: align V2 documentation with shipped release state` |
| `origin/V2` | `bdf3331` · `feat(categories): add persisted sort order and reorder controls` |
| Tracking state | `## V2...origin/V2 [ahead 3]` |
| Ahead commits | `b2b6687` branding/shortcut, `f3e9005` release prep, `7423aca` docs alignment |
| `master` | `273b76f` · tracks `origin/master` |
| `V1` | `4f75d96` · tracks `origin/V1` (pushed) |
| Working tree | Clean after the docs alignment commit |
| Push state | Nothing pushed by the assistant; pushes only on explicit request |

## 2. Branch history

```text
master  273b76f  Stability Testing 01
        │
        ├── V1  4f75d96  Archive V1                     (origin/V1)
        │
        └── V2  bdf3331  categories sort/reorder        (origin/V2)
                 └── b2b6687  branding + shortcut
                        └── f3e9005  release prep
                               └── 7423aca  docs alignment (HEAD, ahead 3)
```

## 3. Branch model

| Branch | Purpose | Status |
|--------|---------|--------|
| `master` | Original main line | Preserved, tracks `origin/master` |
| `V1` | Frozen archive of the HTML/CSS/jQuery web app | Done, pushed to `origin/V1` |
| `V2` | Active Android 2.0.0 development | Current, ahead of `origin/V2` by 2 |

Rules:

- `V1` is frozen; do not develop there.
- All new work happens on `V2`.
- `master` stays untouched until the user decides to merge/fast-forward.
- The `Trackmint V1/` folder is **not present** on `V2`; the archive lives on the
  `V1` branch only.
- Commits are made only when the user asks.
- Pushes and tags are made only when the user asks.

## 4. Current V2 tree

```text
Trackmint v2.0.1/
├── .git/
├── app/                   # Android application module
│   ├── schemas/           # committed Room schema JSON (1.json, 2.json)
│   ├── src/main/          # app code and resources
│   └── src/test/          # 91 JUnit tests
├── docs/                  # tracked documentation (17 Markdown files)
├── gradle/                # version catalog and wrapper
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── keystore.properties.example
└── .gitignore
```

Local-only, git-ignored files may exist:

```text
local.properties
keystore.properties
release.keystore
app/build/
```

No real passwords or keystore files are committed.

## 5. What is already done

- [x] `V1` branch created, committed (`Archive V1`), and pushed.
- [x] `V2` created with an upstream (`origin/V2`).
- [x] `Trackmint V1/` removed from V2; archive kept on `V1`.
- [x] Planning docs moved into tracked `docs/`.
- [x] Native Android app rebuilt with Room, Compose, Hilt, DataStore.
- [x] Core features, statistics, categories, backup/CSV, themes, branding,
      shortcut, and release signing scaffold implemented.
- [x] Docs audited and committed as `7423aca` on 2026-12-17.

## 6. What is not done

- [ ] The three ahead commits have not been pushed.
- [ ] No release tag has been created.
- [ ] Final on-device release QC has not been reported.
- [ ] No public-repository decision has been made by the user.

## 7. User-controlled Git workflow

Inspect state:

```powershell
cd "G:\Trackmint v2.0.1"
git status -sb
git diff --stat
```

Commit only when explicitly requested:

```powershell
git add docs
git commit -m "docs: align V2 documentation with shipped release state"
```

Push only when explicitly requested:

```powershell
git push origin V2
```

Optional tag only after verification and explicit request:

```powershell
git tag -a v2.0.0 -m "TrackMint v2.0.0" HEAD
git push origin v2.0.0
```

The assistant does not run commit or push without a direct request.

## 8. `.gitignore` essentials

Current ignored paths include:

```gitignore
*.iml
.gradle/
/local.properties
/.idea/
/build/
/captures/
.externalNativeBuild/
.cxx/
app/build/
app/release/
app/debug/

*.jks
*.keystore
keystore.properties
secrets.properties

*.log
.kotlin/
```

Keep `app/schemas/` committed: Room schema history is part of the project.

## 9. Safety notes

- The sample backup with personal data exists on the `V1`/`origin/V1` branch,
  not in the V2 tree. Publishing the repository is a user decision.
- Never commit a keystore, `keystore.properties`, or real passwords.
- Review `git status` before each commit.
- Builds and unit tests are run in the workspace; manual phone QC is done by
  the user.
