# 11 — Roadmap

## 1. Milestones

### M0 — Planning (current)
- [x] Read and analyze v1.
- [x] Write architecture, database, UI, feature, theme, stats, import/export,
      navigation, build, testing, and branching docs.
- [ ] Confirm open decisions (package name, navigation, fonts, categories).
- [ ] Create `V1` archive branch and `V2` development branch (user commits).

### M1 — Project skeleton
- [ ] Android Studio project created with package + min SDK.
- [ ] Gradle + version catalog + Hilt + Compose configured.
- [ ] Theme with light/dark and one accent.
- [ ] Empty navigation shell (4 destinations).
- [ ] Room database classes + schema export.
- [ ] DataStore settings.

### M2 — Core money tracking (MVP)
- [ ] Records CRUD.
- [ ] Entries CRUD (deposit/expense).
- [ ] Record detail with totals and remaining.
- [ ] Dashboard summary + recent records.
- [ ] Settings: currency, theme, font size.
- [ ] Delete confirmations + undo.

### M3 — Data safety
- [ ] JSON export (SAF).
- [ ] JSON import with replace/merge.
- [ ] v1 backup import adapter.
- [ ] Clear all data with confirmation.
- [ ] Round-trip tests.

### M4 — Insight and polish
- [ ] Statistics screen with ranges and charts.
- [ ] Categories + management.
- [ ] Search / sort / filter.
- [ ] Quick calculator.
- [ ] Share/copy record.
- [ ] Onboarding.
- [ ] About screen with changelog.

### M5 — Release readiness
- [ ] Accessibility pass (TalkBack, font scale, contrast).
- [ ] Adaptive layouts (rail/drawer/list-detail).
- [ ] Performance check with 10k+ entries.
- [ ] Release signing + APK/AAB (user).
- [ ] Device testing on API 24 and latest.

## 2. Suggested task breakdown (M2 example)

| Task | Estimate | Depends on |
|------|----------|------------|
| Room entities + DAOs | 1–2 d | M1 |
| Repository interfaces + impl | 1 d | Room |
| Records list screen | 1–2 d | Repo |
| Add/rename/delete record | 1 d | Records UI |
| Record detail + totals | 1–2 d | Entries repo |
| Add/edit entry sheet | 2 d | Detail UI |
| Dashboard summary | 1–2 d | Repo |
| Currency/theme/font settings | 1–2 d | DataStore |

Estimates are indicative, not commitments.

## 3. Critical path

```
Room schema → Repositories → Record detail + entries → Dashboard
→ Settings → Import/Export → Statistics → Polish → Release
```

Import/Export depends on a stable schema; do it after M2. Statistics depends on
`entryDate` and categories; do it after M2/M3.

## 4. Risks and mitigations

| Risk | Impact | Mitigation |
|------|--------|------------|
| Scope creep (categories, charts, widgets) | Delay MVP | Ship M2 first; gate extras behind P1/P2 |
| Money precision bugs | Wrong balances | Integer minor units + unit tests |
| v1 import edge cases | Data loss | Fixture-based tests, warnings, rollback |
| Room migrations forgotten | Crashes on update | Schema export + migration tests |
| Large-data stats lag | Slow UI | SQL aggregation + indices + IO dispatcher |
| Theme contrast issues | Accessibility | Contrast checks for every accent |
| Adaptive layout complexity | Time | Start compact, add rail/drawer in M5 |
| Keystore loss | Can't update app | User backs up keystore outside repo |
| Backup corruption | Data loss | Validate before replace; export reminders |

## 5. Out of scope (v2.0)

- Multi-user / cloud sync
- App lock / biometrics
- Widgets, notifications, recurring entries
- Bank integrations
- Encrypted backups
- iOS / web

## 6. Definition of done (milestone)

- All listed tasks complete.
- Tests for the milestone pass.
- No known data-loss bug.
- UI works in light/dark and large font.
- Docs updated if behavior changed.

## 7. Release readiness checklist

See [10-BUILD-AND-RELEASE.md](./10-BUILD-AND-RELEASE.md#11-release-checklist)
and [12-TESTING.md](./12-TESTING.md#8-manual-qa-checklist).
