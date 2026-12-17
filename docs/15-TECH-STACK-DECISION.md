# 15 — Tech Stack Decision: Kotlin vs Capacitor

> **Status:** Decision made and implemented. TrackMint v2 uses Kotlin +
> Jetpack Compose + Room. Capacitor was evaluated during planning and was not
> chosen. This document keeps the rationale as a historical decision record.

## 1. The question

TrackMint v1 was an HTML + CSS + jQuery + `localStorage` web app. The v2 goal
was a true installable Android app with SQLite, a modern Material 3 UI,
statistics, and reliable local data. Two paths were considered:

- **A. Native Android** — Kotlin + Jetpack Compose + Room (chosen).
- **B. Capacitor** — wrap the web app and replace `localStorage` with a SQLite
  plugin (not chosen).

## 2. Decision

**Kotlin + Jetpack Compose + Room was selected and shipped.**

Implemented versions are in `gradle/libs.versions.toml`: Kotlin 2.0.21, AGP
8.7.3, Compose BOM 2024.12.01, Room 2.6.1, Hilt 2.52, Navigation Compose 2.8.5,
and DataStore 1.1.1. Charts are custom Compose `Canvas` drawings; no chart
library was added.

Capacitor would have been preferable only if reusing the old web code and
shipping fastest mattered more than native feel and a first-class SQLite layer.

## 3. Side-by-side comparison

| Criterion | Kotlin + Compose + Room (chosen) | Capacitor (not chosen) |
|-----------|----------------------------------|------------------------|
| Installable APK | Native | Native shell + WebView |
| UI feel | Native Material 3, custom Canvas charts | Web UI inside WebView |
| Reuse of v1 code | None; UI and data rewritten | High at first, but v1 data layer still needed rework |
| SQLite | Room: typed DAOs, transactions, migrations, Flow | Community SQLite plugin + JS bridge |
| Offline reliability | Local DB, no bridge | Data crosses JS↔native bridge |
| Startup/performance | No WebView boot | WebView + JS bundle startup |
| Material 3 / dynamic color | Built in; dynamic color is opt-in and off by default | Reimplemented in CSS; no true Material You |
| Edge-to-edge/insets | First-class | Manual CSS + plugins |
| File import/export | Storage Access Framework | Filesystem/share plugins |
| Native share sheet | `Intent.ACTION_SEND` | Plugin |
| Widgets/notifications/biometrics | Direct APIs available, but not implemented in 2.0.0 | Plugins, may lag platform |
| Accessibility | Platform semantics | Web semantics in WebView |
| Testing | JUnit 4 unit tests; no instrumented sources today | Web tests + plugin mocks |
| Type safety | Kotlin, immutable UI state, compile-time SQL | JS/TS, runtime errors more likely |
| Tooling | Android Studio, Compose previews, Lint, R8 | Web toolchain + Android Studio + Capacitor CLI |
| Maintenance | One platform stack | Capacitor + plugins + WebView + Android SDK |
| Security surface | No WebView/JS bridge | WebView + bridge + local web storage |
| Distribution | APK/AAB | APK/AAB |
| Also target web/PWA | Separate rewrite | Same codebase possible |
| Team skill fit | New Kotlin stack | Existing JS skills |
| Time to first build | Slower | Faster |
| Long-term ceiling | High | Medium |

Legend: this is a planning comparison, not a claim that unimplemented native
features are present in v2.0.0.

## 4. Why Kotlin was chosen

1. **SQLite is first-class.** Room gives typed DAOs, transactions, foreign
   keys, Flow observation, and registered migrations. Room schema JSON for v1
   and v2 is committed under `app/schemas/`.

2. **The requirement was a real Android app.** Compose provides Material 3
   components, edge-to-edge support, platform semantics, and direct access to
   themes and file pickers.

3. **No bridge tax.** Statistics aggregate with SQL in `StatsDao`; results flow
   to the UI without crossing a JS/native boundary.

4. **Files and platform features are direct.** SAF handles JSON/CSV files
   without storage permission; sharing uses an Android `Intent`.

5. **Strong typing fixed v1's structural problems.** Stable IDs replaced
   name-as-key storage, integer minor units replaced string amounts, and dates
   went into a real column.

6. **Longevity.** Compose, Room, Hilt, and KSP are the current Android toolchain
   used by this project.

## 5. Why Capacitor was not chosen

Capacitor is a mature option, but for this app it would have meant:

- Reusing a WebView and its startup/scrolling characteristics.
- Depending on a community plugin for the primary data layer.
- Reimplementing Material 3 behavior in CSS.
- Debugging across JS and native runtimes.
- Still rewriting v1's storage model and amount handling.

Those costs outweighed the benefit of reusing the old UI code.

## 6. Historical "when Capacitor would win" criteria

These were the conditions that would have changed the decision; none of them
became the priority:

- Need an APK within days/weeks.
- Keep HTML/CSS/JS and existing skills.
- Ship the same codebase as a web/PWA product.
- Native feel, dynamic color, and heavy statistics are not priorities.
- Comfortable owning Capacitor/plugin upgrades.

## 7. Cost and risk comparison

| | Kotlin (chosen) | Capacitor (not chosen) |
|---|-----------------|------------------------|
| Up-front cost | Higher: new stack and rewrite | Lower: wrap v1 |
| Data-layer rewrite | Required | Required: `localStorage` → SQLite plugin |
| UI rewrite | Required | Low/medium restyle |
| Long-term cost | Lower | Medium: plugins/WebView |
| Performance risk | Low | Medium |
| Native integration risk | Low | Medium |
| Skill risk | Medium | Low for existing JS skills |

## 8. What shipped

- Single `:app` module, Kotlin + Compose + Material 3.
- Room schema v2 with Hilt/KSP and committed schema history.
- DataStore settings and kotlinx.serialization JSON backups.
- SAF export/import, CSV export, share sheet, adaptive launcher icon.
- Custom Compose charts, Poppins typography, fixed mint palette.
- 91 JUnit tests and a signed R8 release build.

## 9. If Capacitor is reconsidered later

This is **not planned**; it is only a record of the alternative. A future pivot
would keep the `V2` branch history, add a Capacitor project, move the archived v1
assets from the `V1` branch into a web root, replace `localStorage` with a
SQLite-backed repository, and reimplement import/export and theming. It would be
a new product decision and would require fresh documentation.

## 10. Decision record

| Date | Decision | Notes |
|------|----------|-------|
| 2026-12-11 | Initial proposal: Kotlin + Compose + Room | Planning phase; Capacitor compared as the alternative |
| 2026-12-17 | Confirmed and implemented | User chose the native stack; code and release build shipped on `V2` |

See [14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md) for the full decision record.
