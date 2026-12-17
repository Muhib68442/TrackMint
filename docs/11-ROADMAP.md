# 11 — Roadmap and Status

V2 is feature-complete for the planned 2.0.0 scope and release-prepared. The
remaining work is user device QC and any explicitly requested follow-up. This
document is a retrospective, not a planning proposal.

## 1. Current status

| Area | Status |
|------|--------|
| Native Android rebuild | Complete |
| Core records/entries/totals | Complete |
| Backup, restore, CSV export | Complete |
| Statistics | Complete for preset ranges |
| Categories and reorder | Complete |
| Themes, typography, tap sounds | Complete |
| Branding, adaptive icons, shortcut | Complete |
| Release signing and R8 build | Complete locally |
| Unit tests | 91 passing |
| On-device release QC | Pending user verification |
| Push / tag | Not requested; branch is ahead of `origin/V2` |

## 2. Completed milestones

| Milestone | Result | Representative commits |
|-----------|--------|------------------------|
| M0 — Archive and planning | `V1` archived on its own branch; planning docs written | `917388b` |
| M1 — Native foundation | Compose, Material 3, Hilt, Room, DataStore, navigation, settings | `8601595` |
| M2 — Money tracking | Records, entries, totals, dashboard, calculator, invoice sharing | `8601595`, `769dd74` |
| M3 — Data safety | JSON v2 backup, merge/replace restore, CSV export, clear all data | `69b9fb8` |
| M4 — Insight and polish | Statistics, categories, dates/notes/category picker, search/filter/sort/undo, tap sounds | `5074771`, `3eccd29`, `5c60f5a`, `9887e54` |
| M5 — Release readiness | Category reorder, branding/icons/shortcut, signing, R8, version bump | `bdf3331`, `b2b6687`, `f3e9005` |

## 3. Completed work checklist

### Foundation

- [x] Kotlin 2.0.21, AGP 8.7.3, Gradle 8.9, version catalog.
- [x] Single `:app` module with MVVM + repositories and pure `core/` helpers.
- [x] Room schema v2 with committed `1.json` and `2.json`.
- [x] DataStore settings with documented keys and defaults.
- [x] Hilt DI and KSP code generation.
- [x] String-route navigation with a floating bottom bar.

### Core money flow

- [x] Record create/rename/note/delete with Undo.
- [x] Deposit/expense entries with date, note, category, edit, delete, Undo.
- [x] Integer minor-unit amounts and app-wide currency formatting.
- [x] Record and dashboard totals.
- [x] Calculator, invoice-style share/copy.
- [x] Search, filters, and sort for records and entries.

### Data safety

- [x] Versioned JSON v2 export/import via SAF.
- [x] Merge and replace import modes with validation warnings.
- [x] CSV export with BOM, RFC 4180-style quoting, and formula disarming.
- [x] Clear all data with confirmation; settings are kept.
- [x] Automatic Android backup/device transfer disabled.
- [x] No v1 backup import by decision.

### Insight and polish

- [x] Statistics with six preset ranges, monthly bars, and category donut.
- [x] Category CRUD, type, color/icon key, persisted order and reorder controls.
- [x] System/light/dark theme, dynamic-color opt-in, Poppins typography.
- [x] Font-size slider (0.85–1.30).
- [x] Fixed-on tap sounds.
- [x] Adaptive launcher icon, vector logo, dynamic quick-add shortcut.
- [x] About screen with version and changelog.

### Release readiness

- [x] Debug build and 91 JUnit tests passing.
- [x] R8/minify and resource shrink enabled and verified.
- [x] Real release keystore generated locally and git-ignored.
- [x] Signed release APK built and certificate verified.
- [x] Release manifest values verified.

## 4. Remaining / pending

### Pending user verification

- [ ] Install the signed release APK on a physical device.
- [ ] Verify launcher, adaptive, and monochrome icons.
- [ ] Verify light/dark and large-font layouts.
- [ ] Verify JSON export → clear → restore round-trip.
- [ ] Verify CSV export.
- [ ] Verify records, entries, totals, search, filters, sort, and undo.
- [ ] Verify category reorder.
- [ ] Verify quick-add shortcut.
- [ ] Verify tap sounds are fixed-on.
- [ ] Verify airplane-mode/offline behavior and process-death recovery.

### Deferred by decision

- Onboarding / first-run tutorial.
- Adaptive navigation rail/drawer and tablet list-detail layouts.
- Accent-color picker and high-contrast theme.
- Custom statistics range, balance-over-time line, top-expenses list.
- CSV import and per-range CSV export.
- v1 backup import.
- Record archive UI (column exists; no screen).
- Widgets, recurring entries, budgets, notifications.
- App lock, biometrics, cloud sync, multi-user support.
- Instrumented Compose UI tests and Room migration tests.
- Push/tag and public release decisions.

## 5. Retrospective critical path

```text
Native foundation → Records + entries + totals → Settings
→ Backup/CSV → Statistics + categories → Polish → Signing + R8 → Device QC
```

Import/export depended on a stable schema, so it followed the core data layer.
Statistics depended on entry dates and categories, so it followed both.

## 6. Risks and mitigations

| Risk | Mitigation in V2 |
|------|------------------|
| Money precision bugs | Integer minor units; `Money`/`EntryRules` unit tests |
| Data loss on replace/delete | Validation, confirmation dialogs, immediate Undo |
| Backup corruption | Strict format/schema checks, warnings, transactional writes |
| Migration breakage | Committed Room schemas 1 and 2; registered `MIGRATION_1_2` |
| Large-data stats lag | SQL aggregation, indexes, IO dispatchers |
| Theme contrast issues | Mint light/dark roles, semantic colors; manual contrast QC |
| Keystore loss | Keystore ignored by Git; user must back it up outside repo |
| Premature distribution | Signed release gated on user QC and explicit push request |

## 7. Definition of done for 2.0.0

- Implemented scope in [04-FEATURES.md](./04-FEATURES.md) is complete.
- Debug build and all unit tests pass.
- Signed R8 release build passes with verified manifest/certificate.
- Manual device QC in [12-TESTING.md](./12-TESTING.md#5-manual-qa-checklist) passes.
- Docs match the shipped code.
- Commit and push happen only when explicitly requested.

See [10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md#10-release-checklist).
