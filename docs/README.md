# TrackMint v2 — Documentation

> **Status:** v2.0.0 implemented and release-prepared; final on-device QC pending
> **Branch:** `V2` (ahead of `origin/V2`; not pushed by the assistant)
> **Platform:** Native Android, single user, offline-first
> **Database:** Room over SQLite, schema version 2
> **Last updated:** 2026-12-17

## What this folder is

This folder documents the implemented TrackMint v2 Android app. It is a rewrite
of the earlier HTML/CSS/jQuery/localStorage app; v2 is a native Android app with
a local SQLite database, Material 3 styling, statistics, and explicit backups.

Where a statement here conflicts with code, the code is authoritative. Update
this documentation in the same change as any behavior change.

The documents are tracked in Git. The `Trackmint V1/` folder is not present on
the `V2` branch; the archived web app lives on the `V1` branch.

## Documentation map

| # | Document | Purpose |
|---|----------|---------|
| 00 | [README.md](./README.md) | Index and current project summary |
| 01 | [01-PROJECT-OVERVIEW.md](./01-PROJECT-OVERVIEW.md) | Scope, goals, v1 → v2 comparison |
| 02 | [02-ARCHITECTURE.md](./02-ARCHITECTURE.md) | Actual stack, layers, packages, data flow |
| 03 | [03-DATABASE.md](./03-DATABASE.md) | Schema v2, entities, DAOs, migration, settings |
| 04 | [04-FEATURES.md](./04-FEATURES.md) | Implemented features and deferred features |
| 05 | [05-UI-UX.md](./05-UI-UX.md) | Current screens, shell, components, tokens |
| 06 | [06-STATISTICS.md](./06-STATISTICS.md) | Implemented ranges, metrics, charts, queries |
| 07 | [07-THEMES.md](./07-THEMES.md) | Theme, colors, typography, font scaling |
| 08 | [08-IMPORT-EXPORT.md](./08-IMPORT-EXPORT.md) | JSON v2 backup, CSV export, SAF, validation |
| 09 | [09-NAVIGATION.md](./09-NAVIGATION.md) | String routes, nav graph, shortcut, back behavior |
| 10 | [10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md) | Build, signing, R8, release checklist |
| 11 | [11-ROADMAP.md](./11-ROADMAP.md) | Completed work and remaining work |
| 12 | [12-TESTING.md](./12-TESTING.md) | Existing unit tests and manual QA checklist |
| 13 | [13-BRANCHING.md](./13-BRANCHING.md) | Branch state and repository workflow |
| 14 | [14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md) | Decision record and deferred items |
| 15 | [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md) | Kotlin decision rationale |
| 16 | [16-DEVELOPMENT-SETUP.md](./16-DEVELOPMENT-SETUP.md) | Local setup and commands |

## Stack at a glance

| Concern | Current value |
|---------|----------------|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3, Compose BOM 2024.12.01 |
| Architecture | MVVM + repositories; shared pure logic in `core/` |
| Database | Room 2.6.1 over SQLite, schema v2 |
| Async | Coroutines 1.9.0 + Flow |
| DI | Hilt 2.52 with KSP |
| Navigation | Navigation Compose 2.8.5, string routes |
| Preferences | DataStore Preferences 1.1.1 |
| Serialization | kotlinx.serialization 1.7.3 |
| Charts | Custom Compose `Canvas`; no chart library |
| File I/O | Storage Access Framework; no storage permission |
| Currencies | BDT, INR, USD, EUR, CAD, GBP, JPY, Others |
| Min / target / compile SDK | 24 / 35 / 35 |
| Version | `versionCode = 2`, `versionName = "2.0.0"` |
| Build | AGP 8.7.3, Gradle 8.9, Gradle Kotlin DSL + version catalog |
| Testing | JUnit 4 unit tests only; no instrumented test sources |

## Workflow constraints

- The assistant asks before each commit and never pushes unless asked.
- Builds and unit tests are run in the workspace; the user performs manual phone QC.
- `release.keystore`, `*.keystore`, and `keystore.properties` are git-ignored.
  Real passwords are never written to documentation or committed.
- Automatic Android backup and device transfer are disabled. Data is backed up
  through the app's explicit JSON backup and CSV export.
- There is no v1 backup import. v1 is historical context only.

## Current repository layout (V2)

```text
Trackmint v2.0.1/
├── app/                   # Android application module
│   ├── schemas/           # committed Room schema JSON (1.json, 2.json)
│   └── src/               # main, test, and resources
├── docs/                  # tracked documentation
├── gradle/                # version catalog and wrapper metadata
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── .gitignore
```

The local `release.keystore` and `keystore.properties` may exist but are ignored.

## Build and verification

See [16-DEVELOPMENT-SETUP.md](./16-DEVELOPMENT-SETUP.md) for local setup and
[10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md) for signing and release
checks. Current automated status: debug build passes, 91 JUnit tests pass, and
the R8/minified signed release build passes. Final release smoke testing on a
physical device is still pending.
