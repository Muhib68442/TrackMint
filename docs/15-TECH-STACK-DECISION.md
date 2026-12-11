# 15 — Tech Stack Decision: Kotlin vs Capacitor

> **Status:** Decision support. Recommended default is **Kotlin + Jetpack
> Compose**, but Capacitor is a legitimate option if code reuse and speed win
> over native feel. This document is here so the choice is explicit, not hidden.

## 1. The question

TrackMint v1 is a small **HTML + CSS + jQuery + localStorage** app. The v2 goal
is a **true installable Android application** with **SQLite**. Two realistic
paths:

- **A. Native Android** — Kotlin + Jetpack Compose + Room.
- **B. Capacitor** — wrap the existing web app in a native shell, install it as
  an APK, and replace `localStorage` with a SQLite plugin.

Both produce an installable Android app. They differ in how "native" the result
is and how much v1 code you can reuse.

## 2. Short answer

**Kotlin is recommended** because the requirement emphasizes a true Android
application with a real SQLite database, modern UI, statistics, and long-term
maintainability. Kotlin gives direct access to SQLite (Room), native theming,
file pickers, and future Android features without a WebView or plugin layer.

**Capacitor would be the better choice** if the priority were to reuse the
existing HTML/CSS/jQuery as much as possible and ship in the shortest time,
possibly also targeting web/PWA later.

The two options are not "correct vs wrong"; they optimize for different goals.

## 3. Side-by-side comparison

| Criterion | Kotlin + Compose + Room | Capacitor |
|-----------|-------------------------|-----------|
| Installable APK/AAB | ✅ Native | ✅ Native shell + WebView |
| UI feel | ✅ True native, 60fps Compose | ⚠️ Web UI inside WebView |
| Reuse of v1 code | ❌ Rewrite UI/logic | ✅ High (HTML/CSS/JS reused) |
| SQLite | ✅ Room: compile-time SQL, migrations, Flow, transactions | ⚠️ Community plugin (`@capacitor-community/sqlite`) + JS API |
| Offline reliability | ✅ Local DB, no bridge | ✅ Mostly, but data access crosses JS↔native bridge |
| Startup / performance | ✅ Fast, no WebView boot | ⚠️ WebView + JS bundle startup |
| Long lists / charts | ✅ Compose lazy lists, native charts | ⚠️ DOM/Canvas; can lag with large data |
| Material 3 / dynamic color | ✅ Built in | ❌ Reimplement in CSS; no true Material You |
| Edge-to-edge / insets | ✅ First-class | ⚠️ Manual CSS + plugins |
| File import/export | ✅ Storage Access Framework | ⚠️ `@capacitor/filesystem` + share plugin |
| Native share sheet | ✅ Intent | ⚠️ Plugin |
| Widgets / notifications / biometrics later | ✅ Direct APIs | ⚠️ Plugins, may lag platform |
| Accessibility | ✅ Platform semantics | ⚠️ Web semantics in WebView |
| Testing | ✅ JUnit, Room, Compose UI tests | ⚠️ Web tests + plugin mocks |
| Type safety | ✅ Kotlin, compile-time SQL | ⚠️ JS/TS; runtime errors more likely |
| Tooling | ✅ Android Studio, previews, Lint, R8 | ⚠️ Web toolchain + Android Studio + Capacitor CLI |
| Maintenance | ✅ One platform stack | ⚠️ Capacitor + plugins + WebView + Android SDK |
| Security surface | ✅ No WebView/JS bridge | ⚠️ WebView + bridge + local web storage |
| Distribution | ✅ APK/AAB | ✅ APK/AAB |
| Also target web/PWA | ❌ Separate rewrite | ✅ Same codebase possible |
| Team skill fit (v1 = JS) | ❌ New language | ✅ Existing skills |
| Time to first working build | ⚠️ Slower | ✅ Fast (wrap existing app) |
| Long-term ceiling | ✅ High | ⚠️ Medium (web constraints return) |

Legend: ✅ strong · ⚠️ caveat · ❌ weak.

## 4. Why Kotlin, specifically

1. **SQLite is a first-class citizen.**
   Room generates and verifies SQL at compile time, supports typed DAOs,
   `Flow` streams, foreign keys, transactions, and migrations. For a money app,
   correctness and migration safety matter more than shaving a week off the
   first build.

2. **The requirement is a true Android app.**
   Native Compose gives real Material 3 components, dynamic color, edge-to-edge,
   adaptive layouts, and platform accessibility. A WebView UI is still a web UI
   with a native shell.

3. **No bridge tax.**
   Capacitor sends queries and results across a JS↔native bridge. For a
   statistics screen aggregating thousands of entries, native SQL keeps the work
   in one place with predictable performance.

4. **Files and platform features are direct.**
   Import/export uses the Storage Access Framework with no storage permission.
   Share, clipboard, and future widgets/notifications/biometrics are native APIs,
   not plugin roulette.

5. **One language, strong typing.**
   Kotlin + immutable UI state + typed errors reduce the class of bugs v1
   suffered from (string amounts, name-as-key storage, partial persistence).

6. **Longevity.**
   Compose/Room are the current official Android direction. Capacitor is healthy
   but adds a layer whose plugins can lag Android releases.

## 5. Why not Capacitor (honest version)

Capacitor is **not** a bad choice. It is a mature way to ship a web app as an
Android app, and it would let you reuse `index.html`, `style.css`, and much of
`script.js`. But:

- **You inherit the WebView.** Startup, scrolling, and complex charts feel less
  native. On low-end devices this is noticeable.
- **SQLite is a plugin.** `@capacitor-community/sqlite` works, but you depend on
  a community plugin for the core data layer. Room is maintained by Google and
  integrated with the platform.
- **Theming is CSS, not Material 3.** You can mimic Material, but you lose true
  dynamic color, native ripples, elevation semantics, and platform accessibility
  behavior.
- **More moving parts.** JS app + Capacitor + native shell + plugins + Android
  build. Debugging spans two runtimes.
- **v1 needs rework anyway.** Its known issues (name-as-key storage, string
  amounts, broken field persistence, no dates) are structural. Wrapping it does
  not fix them; you would still rewrite the data layer and much of the UI logic.
- **Security surface.** A WebView with a JS bridge and local web storage is a
  larger attack surface than a native app with a private SQLite database.

## 6. When Capacitor would be the right call

Choose Capacitor if **most** of these are true:

- You need a working APK within days/weeks.
- You want to keep HTML/CSS/JS and your current skills.
- The app will also ship as a web/PWA product.
- Native feel, dynamic color, widgets, and heavy statistics are not priorities.
- You are comfortable owning Capacitor + plugin upgrades.

Choose Kotlin if **most** of these are true:

- You want the best native UX and long-term Android fit.
- SQLite correctness and migrations are important (they are for money).
- You plan statistics, large lists, and future native features.
- You are willing to invest in learning Kotlin/Compose.
- You want a single, strongly typed codebase.

## 7. Cost and risk

| | Kotlin | Capacitor |
|---|--------|-----------|
| Up-front cost | Higher (new stack, rewrite) | Lower (reuse v1) |
| Data-layer rewrite | Required | Required (localStorage → SQLite plugin) |
| UI rewrite | Required (native) | Low/medium (restyle existing) |
| Long-term cost | Lower | Medium (plugins/WebView) |
| Performance risk | Low | Medium |
| Native integration risk | Low | Medium |
| Skill risk | Medium | Low (if you know JS) |

## 8. Recommendation

**Default: Kotlin + Compose + Room**, because the stated target is a true
Android application with SQLite, statistics, a new UI, and themes. That is
exactly where native pays off.

If your real priority is **speed and reusing v1**, say so and the plan can pivot
to Capacitor. The rest of the docs (schema, screens, import/export) remain
largely valid; only the implementation stack and some UI details change.

## 9. If you choose Capacitor later

A viable migration outline:

1. Keep the `V2` branch; add a Capacitor project.
2. Move v1 `index.html` / `res/` into the web root.
3. Replace `localStorage` access with a repository backed by
   `@capacitor-community/sqlite`.
4. Rebuild screens as a small SPA (or keep jQuery, but consider a light
   framework) and add import/export via `@capacitor/filesystem` + share.
5. Restyle with CSS variables for light/dark/accent themes.
6. Build/sign APK/AAB exactly as with native.

## 10. Decision record

| Date | Decision | By |
|------|----------|-----|
| 2026-12-11 | **Proposed:** Kotlin + Compose + Room | Planning agent |
| — | Confirm or override | You |

Once confirmed, record the final choice here and in
[14-OPEN-DECISIONS.md](./14-OPEN-DECISIONS.md).
