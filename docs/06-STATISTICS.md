# 06 — Statistics

## 1. Purpose

Give the user an at-a-glance understanding of where money comes from and goes,
over a chosen time range, without leaving the device.

## 2. Time ranges

| Preset | Meaning |
|--------|---------|
| This month | 1st of current month → today |
| Last month | Previous calendar month |
| Last 3 months | Rolling 3 months |
| Last 6 months | Rolling 6 months |
| This year | Jan 1 → today |
| All time | First entry → today |
| Custom | User-picked start/end (inclusive) |

Ranges are computed in the device's local timezone. Date boundaries use
start-of-day and end-of-day epoch millis.

## 3. Summary metrics

| Metric | Definition |
|--------|------------|
| Total deposits | Σ `amount_minor` where `type = deposit` |
| Total expenses | Σ `amount_minor` where `type = expense` |
| Net / remaining | deposits − expenses |
| Savings rate | net ÷ deposits × 100 (guard divide-by-zero) |
| Entry count | count of entries in range |
| Record count | distinct records with entries in range |
| Average expense | total expenses ÷ expense entry count |
| Average daily spend | total expenses ÷ number of days in range |
| Top expense | largest single expense entry |
| Top record | record with largest total expenses |

## 4. Charts

### 4.1 Monthly flow (bar or grouped bar)
- X-axis: months in range (`YYYY-MM`).
- Y-axis: amount.
- Two series: deposits, expenses (accent + error colors).
- Tooltip on tap: month + both values.
- If range < 2 months, fall back to a single summary bar.

### 4.2 Category breakdown (donut)
- Expense totals grouped by category.
- "Uncategorized" included when `category_id IS NULL`.
- Legend with name, amount, percentage.
- Tap slice/legend to highlight.
- If only one category, show a horizontal bar instead of a donut.

### 4.3 Balance over time (line) — P1
- Running balance across entries in the range.
- Useful for long ranges; hidden for very short ranges.

### 4.4 Top records (list)
- Ranked by total expense (or net) in range.
- Show name, total, entry count.
- Tap → record detail.

### 4.5 Top expenses (list) — P1
- Largest individual expense entries with date, label, record.

## 5. Query logic

All aggregation is done in SQL (`StatsDao`) and mapped to domain models.

```sql
-- Monthly buckets
SELECT strftime('%Y-%m', entry_date/1000, 'unixepoch', 'localtime') AS month,
       SUM(CASE WHEN type = 1 THEN amount_minor ELSE 0 END) AS deposits,
       SUM(CASE WHEN type = 0 THEN amount_minor ELSE 0 END) AS expenses
FROM entries
WHERE entry_date BETWEEN :from AND :to
GROUP BY month
ORDER BY month;

-- Category totals (expenses only)
SELECT COALESCE(c.name, 'Uncategorized') AS category,
       COALESCE(c.color_hex, '#7F8C8D') AS color,
       SUM(e.amount_minor) AS total
FROM entries e
LEFT JOIN categories c ON c.id = e.category_id
WHERE e.type = 0 AND e.entry_date BETWEEN :from AND :to
GROUP BY e.category_id
ORDER BY total DESC;
```

## 6. Domain model

```kotlin
data class StatisticsSummary(
    val depositsMinor: Long,
    val expensesMinor: Long,
    val netMinor: Long,
    val savingsRate: Double?,
    val entryCount: Int,
    val recordCount: Int,
    val averageExpenseMinor: Long?,
    val averageDailySpendMinor: Long?,
    val topExpense: EntrySummary?,
    val topRecord: RecordSummary?
)

data class MonthlyBucket(val month: String, val depositsMinor: Long, val expensesMinor: Long)

data class CategorySlice(
    val categoryId: Long?,
    val name: String,
    val colorHex: String,
    val amountMinor: Long,
    val percent: Float
)
```

## 7. UI state

```kotlin
data class StatisticsUiState(
    val range: StatsRange = StatsRange.ThisMonth,
    val customStart: Long? = null,
    val customEnd: Long? = null,
    val summary: StatisticsSummary? = null,
    val monthly: List<MonthlyBucket> = emptyList(),
    val categories: List<CategorySlice> = emptyList(),
    val topRecords: List<RecordSummary> = emptyList(),
    val topExpenses: List<EntrySummary> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)
```

## 8. Formatting

- All amounts formatted via the app currency (symbol + 2 decimals, JPY 0).
- Percentages: one decimal, e.g., `42.3%`.
- Month labels localized (`MMM yyyy`).
- Negative net shown with `−` and error color.
- Charts use compact notation for large values (e.g., `৳1.2L` optional) —
  avoid abbreviations unless confirmed; default to full numbers.

## 9. Edge cases

| Case | Behavior |
|------|----------|
| No entries in range | Empty state: "No data in this period" + change range |
| Range with only deposits | Expense metrics show 0; savings rate 100% |
| Range with only expenses | Deposits 0; savings rate `—` |
| Zero deposits | Savings rate `—` (no divide by zero) |
| Single category | Donut → bar fallback |
| Very large range | Limit monthly buckets; still aggregate all |
| Custom end < start | Inline validation; disable Apply |
| Entries with no date (legacy) | Import assigns a date; never null |
| Currency changed | Stats reinterpret minor units in new currency (no conversion) |

## 10. Performance

- Aggregation queries run on `Dispatchers.IO`.
- Recompute when range or data changes; `Flow` + `stateIn` with debounce.
- Cancellation: a new range cancels the previous job.
- Indexes on `entry_date`, `record_id`, `category_id` support grouping/filtering.
- For very large datasets, consider pre-aggregated cache later; not needed for
  single-user expected volumes (tens of thousands of rows).

## 11. Export interaction

Statistics screen offers "Export range as CSV" (P2) using the current filter.
Export uses the same formatter and includes a header row.

## 12. Accessibility

- Charts provide a text summary for TalkBack.
- Legend items are focusable with amount + percentage.
- Color is never the only differentiator; patterns/labels included.
