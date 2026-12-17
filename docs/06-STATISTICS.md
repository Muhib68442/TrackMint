# 06 — Statistics

## 1. Purpose

Statistics gives an at-a-glance view of money flowing into and out of records
over a preset period, entirely on device.

## 2. Implemented time ranges

| Preset | Meaning |
|--------|---------|
| This month | 1st of the current month through today |
| Last month | Entire previous calendar month |
| Last 3 months | First day of the month two months ago through today |
| Last 6 months | First day of the month five months ago through today |
| This year | January 1 through today |
| All time | `0..Long.MAX_VALUE` |

Bounds are computed in the device timezone by `StatsRanges.bounds()` using
start-of-day and end-of-day millis. A custom date range is not implemented.

## 3. Implemented metrics

| Metric | Definition |
|--------|------------|
| Deposits | Sum of `amount_minor` where `type = 1` in range |
| Expenses | Sum of `amount_minor` where `type = 0` in range |
| Net | Deposits − expenses |
| Savings rate | Net ÷ deposits × 100; null when deposits are zero |
| Monthly buckets | Deposits and expenses grouped by local `YYYY-MM` |
| Category split | Expense totals grouped by category, with Uncategorized included |

All amounts use the active display currency; no conversion is applied.

## 4. Implemented charts

### Monthly flow

- Monthly deposits and expenses are rendered as animated paired bars.
- Month keys come from `strftime('%Y-%m', entry_date / 1000, 'unixepoch', 'localtime')`.
- The UI shows the range label and formatted amounts beside the chart.

### Category donut

- Expense totals are drawn as a donut with Compose `Canvas`.
- A legend lists category name, formatted amount, and percentage.
- Uncategorized entries are included when `category_id` is null.
- A categorical palette is defined in `ui/theme/Color.kt`.

There are no tap tooltips or chart interactions in the current implementation.

## 5. Not implemented

- Custom start/end date picker
- Balance-over-time line chart
- Top records list
- Top individual expenses list
- Statistics-screen CSV export
- Savings-rate goal or budget threshold

The CSV export in Backup & data exports all entries, not the selected range.

## 6. Query logic

`StatsDao` performs aggregation in SQL:

```sql
SELECT COALESCE(SUM(amount_minor), 0)
FROM entries
WHERE type = 1 AND entry_date BETWEEN :from AND :to;

SELECT COALESCE(SUM(amount_minor), 0)
FROM entries
WHERE type = 0 AND entry_date BETWEEN :from AND :to;

SELECT strftime('%Y-%m', entry_date / 1000, 'unixepoch', 'localtime') AS month,
       COALESCE(SUM(CASE WHEN type = 1 THEN amount_minor ELSE 0 END), 0) AS deposits,
       COALESCE(SUM(CASE WHEN type = 0 THEN amount_minor ELSE 0 END), 0) AS expenses
FROM entries
WHERE entry_date BETWEEN :from AND :to
GROUP BY month
ORDER BY month;

SELECT COALESCE(c.name, 'Uncategorized') AS category,
       COALESCE(SUM(e.amount_minor), 0) AS total
FROM entries e
LEFT JOIN categories c ON c.id = e.category_id
WHERE e.type = 0 AND e.entry_date BETWEEN :from AND :to
GROUP BY e.category_id
ORDER BY total DESC;
```

`StatisticsRepositoryImpl` combines these Flows into `StatisticsData`.

## 7. State and models

```kotlin
data class StatisticsUiState(
    val isLoading: Boolean = true,
    val range: StatsRange = StatsRange.THIS_MONTH,
    val currency: Currency = Currency.BDT,
    val depositsMinor: Long = 0,
    val expensesMinor: Long = 0,
    val monthly: List<MonthlyStat> = emptyList(),
    val categories: List<CategoryStat> = emptyList(),
)
```

`netMinor` and `savingsRatePercent` are computed properties.
`StatsRange` is an enum with the six presets listed above.

## 8. Flow behavior

- `StatisticsViewModel` holds the selected range in a `MutableStateFlow`.
- Range and settings are combined, then `flatMapLatest` switches the observed
  database bounds.
- Results are exposed as `StateFlow` with `SharingStarted.WhileSubscribed(5_000)`.
- Changing a range replaces the previous query; no manual refresh is needed.

## 9. Formatting and edge cases

- Money uses `Money.format`, so JPY has 0 decimals and other currencies have 2.
- Percentages are displayed with one decimal.
- Negative net uses the app's semantic danger color.
- No data in range shows an empty state.
- Zero deposits shows "No deposits in this period" rather than dividing by zero.
- `StatsRangesTest` covers inclusive bounds for presets.
