# TrackMint v2 — Documentation

> **Status:** Implementation in progress (scaffold + core screens)
> **Branch:** `V2` (current) · `V1` archived
> **Platform:** Native Android (see [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md))
> **Database:** SQLite (via Room)
> **User model:** Single user, offline-first
> **Last updated:** 2026-12-11

## What this folder is

This folder is the source of truth for the TrackMint v2 Android rewrite. It
contains architecture, database, UI, feature, theme, statistics, import/export,
navigation, build, testing, branching, and open-decision documents.

TrackMint v1 was a manually coded **HTML + CSS + jQuery + localStorage** web
app. v2 is a **true installable Android application** with a real SQLite
database, a modern Material 3 UI, statistics, and import/export.

## Documentation map

| # | Document | Purpose |
|---|----------|---------|
| 00 | [README.md](./README.md) | Index and project summary |
| 01 | [01-PROJECT-OVERVIEW.md](./01-PROJECT-OVERVIEW.md) | Goals, scope, v1 → v2 comparison |
| 02 | [02-ARCHITECTURE.md](./02-ARCHITECTURE.md) | Tech stack, layers, modules, data flow |
| 03 | [03-DATABASE.md](./03-DATABASE.md) | Schema, entities, DAOs, queries, migrations |
| 04 | [04-FEATURES.md](./04-FEATURES.md) | Feature matrix, user stories, acceptance criteria |
| 05 | [05-UI-UX.md](./05-UI-UX.md) | Screen layouts, components, menu/title design |
| 06 | [06-STATISTICS.md](./06-STATISTICS.md) | Metrics, filters, charts, query logic |
| 07 | [07-THEMES.md](./07-THEMES.md) | Material 3 theming, dark mode, accent themes |
| 08 | [08-IMPORT-EXPORT.md](./08-IMPORT-EXPORT.md) | JSON/CSV formats, v1 compatibility, SAF |
| 09 | [09-NAVIGATION.md](./09-NAVIGATION.md) | Nav graph, routes, back handling, adaptive nav |
| 10 | [10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md) | Gradle setup, signing, APK/AAB generation |
| 11 | [11-ROADMAP.md](./11-ROADMAP.md) | Milestones, tasks, risks |
| 12 | [12-TESTING.md](./12-TESTING.md) | Test strategy and QA checklist |
| 13 | [13-BRANCHING.md](./13-BRANCHING.md) | V1 archive / V2 development branch state |
| 14 | [14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md) | Decisions that need your confirmation |
| 15 | [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md) | Kotlin vs Capacitor rationale and trade-offs |
| 16 | [16-DEVELOPMENT-SETUP.md](./16-DEVELOPMENT-SETUP.md) | Prerequisites, first open, build commands |

## Recommended stack at a glance

> Kotlin is the proposed default; the full comparison with Capacitor is in
> [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md).

| Concern | Recommendation |
|---------|----------------|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository + unidirectional data flow |
| Database | Room 2.6.1 over SQLite (schema v1) |
| Async | Coroutines + Flow |
| DI | Hilt 2.52 (KSP) |
| Navigation | Navigation Compose (string routes) |
| Preferences | DataStore (Preferences) |
| Serialization | kotlinx.serialization (for import/export) |
| Charts | Vico (Compose-native, later milestone) |
| File I/O | Storage Access Framework (no storage permission) |
| Min / target SDK | 24 / 35 (**confirmed**) |
| Build | Gradle Kotlin DSL + version catalog, AGP 8.7.3 / Gradle 8.9 |

## Constraints respected

- ✅ No commits or pushes by the agent; branch setup and pushes are yours.
- ✅ No files created outside `G:\Trackmint v2.0.1`.
- ✅ No Gradle/SDK downloads or builds run by the agent.
- ✅ No sensitive operations (keystores, accounts, credentials).
- ⏳ Remaining visual/product choices are tracked in
  [14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md).

## Current repository layout (V2)

```
Trackmint v2.0.1/          (branch V2)
├── app/                   # Android application module
├── docs/                  # documentation (untracked)
├── gradle/                # version catalog + wrapper metadata
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
└── Trackmint V1/          # v1 reference copy (scheduled for removal)
```

`Trackmint V1/` is still present locally but is committed removal-pending:
the archive lives on the `V1` branch. See [13-BRANCHING.md](./13-BRANCHING.md).

## Build/run

The agent cannot run Gradle. See
[16-DEVELOPMENT-SETUP.md](./16-DEVELOPMENT-SETUP.md) for the first-open steps,
JDK/Gradle requirements and commands.

See [13-BRANCHING.md](./13-BRANCHING.md) for the verified branch state and the
next commit/push commands.
