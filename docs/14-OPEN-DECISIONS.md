# 14 — Decision Record

This is now a decision record, not a request for confirmation. Confirmed rows
describe shipped V2 behavior. Historical proposals are labeled as superseded so
they cannot be mistaken for current scope.

## 1. Confirmed and implemented

| Item | Decision | Where it is visible |
|------|----------|---------------------|
| Stack | Kotlin 2.0.21, Jetpack Compose/Material 3, Room 2.6.1, Hilt 2.52 | `gradle/libs.versions.toml`, `app/build.gradle.kts` |
| Identity | `com.muhib68442.trackmint`, debug suffix `.debug`, label `TrackMint` | Gradle + manifest |
| SDK / JVM | min 24, target/compile 35, JVM 17 | Gradle config |
| Version | `versionCode = 2`, `versionName = "2.0.0"` | Gradle config |
| Modules | Single `:app`, MVVM + repositories, pure helpers in `core/` | Package tree |
| Navigation | String routes, one `NavHost`, floating icon-only bottom bar, no onboarding | `ui/navigation/` |
| Records | Stable IDs, duplicate names allowed, hard delete + immediate Undo | Repository + UI |
| Entries | Deposit/expense, date, note, category, edit, delete, Undo | Repository + UI |
| Money | Integer minor units, app-wide currency, no conversion on change | `core/money/` |
| Categories | Included with type/color/icon key and persisted `sort_order` | Room schema v2 + Categories screen |
| Category limits | No monthly budgets or per-category limits; this is event-based accounting | Product scope |
| Backup | JSON format `trackmint-backup`, schema v2, merge/replace, 25 MB cap | `core/backup/`, `data/backup/` |
| v1 import | Not implemented and explicitly out of scope | No adapter exists |
| CSV | Export only, all entries, not range-scoped | `CsvExporter`, Backup & data |
| Auto backup | Android auto backup/device transfer disabled | Manifest + extraction rules |
| Themes | System/Light/Dark, dynamic color opt-in (off by default) | `ui/theme/`, DataStore |
| Accent | Fixed mint palette; no accent picker | `Color.kt` |
| Typography | Poppins for all Material 3 roles, slider 0.85–1.30 | `Type.kt`, Settings |
| Tap sounds | Fixed on; settings toggle intentionally commented out | `core/sound/`, Settings |
| Statistics | Six preset ranges, monthly bars, category donut, custom Compose `Canvas` | `ui/statistics/`, `ui/screens/StatisticsScreen.kt` |
| Archive | `V1` branch only; no `Trackmint V1/` folder on V2 | Git tree |
| Release key | New local release keystore generated; ignored by Git; passwords not committed | `keystore.properties`, `.gitignore` |
| Workflow | Assistant asks before commits and never pushes unless asked; user does phone QC | Project constraints |

## 2. Historical proposals (superseded)

These were planning recommendations. They are retained only to explain why some
older docs used different wording.

| Historical proposal | Actual shipped decision |
|---------------------|-------------------------|
| Type-safe `@Serializable` routes | Plain string routes via `TopLevelDestination` and `Routes` |
| Adaptive bottom bar → rail → drawer | Floating icon-only bottom bar on top-level routes only |
| Onboarding / first-run tutorial | Not implemented; no first-run flag or route |
| Navigation rail labels always visible | Icon-only navigation; labels are content descriptions |
| Vico for charts | No chart library; custom Compose `Canvas` and animated bars |
| Balance-over-time line chart in P1 | Not implemented in 2.0.0 |
| Top expenses list in P1 | Not implemented in 2.0.0 |
| CSV import / range CSV export | Not implemented; CSV export is all-entry only |
| v1 backup import | Not implemented by decision |
| Dynamic color on by default | Off by default; opt-in on API 31+ |
| Selectable accent set | Fixed mint accent |
| Poppins titles only | Poppins across all typography roles |
| 16 dp cards | 6 / 8 / 10 / 12 / 16 dp shape scale, no shadows |
| Keep `Trackmint V1/` on V2 | Removed from V2; archive remains on `V1` |
| `com.trackmint.app` package | `com.muhib68442.trackmint` |
| Tap-sound setting | Fixed-on sound; toggle code commented out |
| Widgets / budgets / recurring entries | Deferred; not part of event-based accounting scope |
| Instrumented UI/Room tests | Not written; 91 JUnit unit tests exist |

## 3. Open or pending

These are not contradictions in the code; they are remaining decisions or work.

| Item | Status |
|------|--------|
| On-device release QC | Pending user verification |
| Push `b2b6687` and `f3e9005` to `origin/V2` | Not requested |
| Tag `v2.0.0` | Not created; only after explicit request |
| Public-repository/sample-backup decision | User decision; sample data exists only on `V1`/`origin/V1` |
| Accent picker / high-contrast theme | Deferred |
| Adaptive/tablet layouts | Deferred |
| Custom statistics range and extra charts | Deferred |
| CSV import, encrypted backups | Deferred / out of scope |
| Archive UI, widgets, budgets, recurring entries, notifications | Deferred / out of scope |
| App lock, biometrics, cloud sync | Out of scope |
| Compose UI tests, Room migration tests | Not implemented |

## 4. How decisions are recorded

When behavior changes, update the code and the matching docs in the same
change. If a proposal is intentionally rejected, move it to the "Historical
proposals" table with the shipped decision beside it. Do not restore old
defaults such as `on by default`, Vico, v1 import, or adaptive navigation as
current behavior.

See [15-TECH-STACK-DECISION.md](./15-TECH-STACK-DECISION.md) for the native
stack rationale and [11-ROADMAP.md](./11-ROADMAP.md) for the implementation
status.
