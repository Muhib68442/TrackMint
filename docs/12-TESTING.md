# 12 — Testing

## 1. Strategy

| Level | Tool | Scope |
|-------|------|-------|
| Unit | JUnit 4/5 | Money math, validators, use cases, import mapping |
| Coroutine | `kotlinx-coroutines-test`, Turbine | Flow/state behavior |
| Database | Room in-memory + schema tests | DAOs, relations, migrations |
| UI | Compose UI Test, Robolectric | Screens, navigation, dialogs |
| Manual | Device/emulator | Theming, accessibility, files, real UX |

Target: meaningful coverage of money math, persistence, import/export, and
critical user flows. Avoid asserting on cosmetic details.

## 2. Unit tests

### Money and currency
- USD `1234` minor → `$12.34`.
- JPY `1234` minor → `¥1,234` (0 decimals).
- Negative balance formatting.
- Parsing `"1,234.56"`, `"1234,56"` (locale), `" 42 "`.
- Reject `0`, negative, `NaN`, `Infinity`, excess decimals.
- Rounding half-up for division.

### Balance / totals
- Deposits only → remaining positive.
- Expenses only → remaining negative.
- Mixed entries → correct net.
- Empty record → zero totals.

### Calculator
- `500-120-30+50` → `400`.
- Parentheses and precedence.
- Divide by zero → error, no crash.
- Injection attempt `alert(1)` → rejected by whitelist.

### Statistics
- Monthly bucketing across year boundaries.
- Category grouping with null category → "Uncategorized".
- Savings rate with zero deposits → null.
- Date range boundaries (inclusive start/end).

### Import mapping
- v1 `+`/`-` mapping and string amount conversion.
- v1 settings mapping.
- v2 round-trip losslessness.
- Invalid amount / missing fields → warnings, not crash.

## 3. Database tests

- Insert record → observe list.
- Add entries → totals projection correct.
- Delete record → entries cascade.
- Delete category → entries keep `category_id = null`.
- Update entry → `updated_at` changes.
- Duplicate record names allowed.
- Transaction rollback: failing insert leaves no partial data.
- Migration `1 → 2` using exported schema JSON.

```kotlin
@RunWith(AndroidJUnit4::class)
class RecordDaoTest {
    private lateinit var db: TrackMintDatabase

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TrackMintDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After fun tearDown() = db.close()

    @Test fun deletingRecordCascadesEntries() = runTest {
        val recordId = db.recordDao().insert(record("Tour"))
        db.entryDao().insert(entry(recordId, amountMinor = 1000))
        db.recordDao().deleteById(recordId)
        assertEquals(0, db.entryDao().observeForRecord(recordId).first().size)
    }
}
```

## 4. Import/export tests

Use fixtures from [08-IMPORT-EXPORT.md](./08-IMPORT-EXPORT.md#14-testing-fixtures):

| Fixture | Expected |
|---------|----------|
| `valid_v2.json` | Imports all records/entries/settings |
| `valid_v1.json` | Converts to v2 correctly |
| `invalid_json.txt` | Rejected cleanly |
| `missing_fields.json` | Validation error, no partial write |
| `future_schema.json` | Rejected with version message |
| `empty.json` | No-op or empty state |
| `large_10k_entries.json` | Completes within target time |

Round-trip test:
```
seed DB → export → clear → import → assert equality (records, entries, settings)
```

## 5. Compose UI tests

- Dashboard empty state → create record → appears.
- Records list → open detail → add deposit → total updates.
- Add expense → remaining decreases.
- Edit entry → persists after navigating back and forward.
- Delete record → confirm → removed.
- Currency change → symbols update.
- Theme change → colors update (semantic assertions).
- Import dialog → select file (mock) → summary shown.
- Statistics range change → data reloads.

## 6. Accessibility testing

- TalkBack traversal on Dashboard, Records, Record detail, Add entry.
- Content descriptions present on all icon buttons.
- Touch targets ≥ 48dp (use `assertTouchHeightIsAtLeast`).
- Font scale 200%: no clipped text, no overlapping.
- Contrast check for every accent + light/dark.
- Color-blind simulation for deposit/expense distinction.

## 7. Performance testing

- Seed 10,000 records / 100,000 entries → app launch and stats under 2s.
- Scrolling record list stays smooth (60fps target).
- Import of 10k entries completes with progress and no ANR.
- Memory stable after navigating repeatedly.

## 8. Manual QA checklist

### Records
- [ ] Create with empty name blocked.
- [ ] Create with 80+ chars handled.
- [ ] Create duplicate name shows warning.
- [ ] Rename persists after restart.
- [ ] Delete cascades and confirms.
- [ ] Undo restores data (if implemented).

### Entries
- [ ] Add deposit and expense with decimals.
- [ ] Add JPY amount (no decimals).
- [ ] Backdate an entry.
- [ ] Edit label/amount/type/date/category.
- [ ] Delete entry updates totals.
- [ ] Empty label/amount blocked.

### Totals
- [ ] Deposits, expenses, remaining correct.
- [ ] Negative remaining styled correctly.
- [ ] Dashboard totals match record detail.

### Calculator
- [ ] Basic expression correct.
- [ ] Result inserts into amount.
- [ ] Invalid input handled.

### Statistics
- [ ] Each preset range works.
- [ ] Custom range validation.
- [ ] Monthly chart matches totals.
- [ ] Category donut sums to expenses.
- [ ] Empty range shows empty state.

### Import/Export
- [ ] Export creates a file at chosen location.
- [ ] Export → clear → import restores exactly.
- [ ] v1 backup imports.
- [ ] Invalid file rejected without data loss.
- [ ] Merge vs replace behaves as described.
- [ ] Cancel import leaves data unchanged.

### Settings/Themes
- [ ] Currency applies app-wide.
- [ ] System/light/dark works.
- [ ] Every accent is legible.
- [ ] Dynamic color on/off (API 31+).
- [ ] Font size persists.
- [ ] Clear all data returns to onboarding.

### Non-functional
- [ ] No network permission in manifest.
- [ ] Works in airplane mode.
- [ ] Works after process death.
- [ ] Works on API 24 and latest.
- [ ] Landscape and tablet layouts usable.
- [ ] RTL layout not broken.

## 9. Test data

- Small: 2 records, 5 entries.
- Medium: 10 records, 200 entries across 6 months.
- Large: 100 records, 10,000 entries.
- Currency variants: BDT, USD, JPY.
- Edge: negative balance, zero entries, duplicate names, emoji names.

## 10. Tooling

- `./gradlew test` — unit tests.
- `./gradlew connectedAndroidTest` — instrumented tests (device/emulator).
- `./gradlew lint` — Android lint.
- `./gradlew dependencyUpdates` (plugin) — optional.
- Room schema JSON committed for migration tests (or generated in CI).
