package com.muhib68442.trackmint.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.domain.model.CategoryStat
import com.muhib68442.trackmint.domain.model.MonthlyStat
import com.muhib68442.trackmint.domain.model.StatsRange
import com.muhib68442.trackmint.ui.statistics.StatisticsUiState
import com.muhib68442.trackmint.ui.statistics.StatisticsViewModel
import com.muhib68442.trackmint.ui.theme.trackMintColors
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Statistics") }) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                RangeChips(
                    selected = state.range,
                    onSelect = viewModel::selectRange,
                )
            }

            when {
                state.isLoading -> item {
                    Text(
                        "Loading…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                !state.hasData -> item { EmptyStatistics(state.range) }

                else -> {
                    item { SummaryCards(state) }
                    item {
                        SectionCard("Monthly flow") {
                            MonthlyChart(state.monthly)
                            Spacer(Modifier.height(12.dp))
                            ChartLegend()
                        }
                    }
                    item {
                        SectionCard("Where money went") {
                            CategoryBreakdown(
                                categories = state.categories,
                                totalExpensesMinor = state.expensesMinor,
                                currency = state.currency,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeChips(
    selected: StatsRange,
    onSelect: (StatsRange) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(StatsRange.entries) { range ->
            FilterChip(
                selected = range == selected,
                onClick = { onSelect(range) },
                label = { Text(range.label) },
            )
        }
    }
}

@Composable
private fun SummaryCards(state: StatisticsUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                label = "Deposits",
                value = Money.format(state.depositsMinor, state.currency),
                valueColor = MaterialTheme.trackMintColors.success,
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                label = "Expenses",
                value = Money.format(state.expensesMinor, state.currency),
                valueColor = MaterialTheme.trackMintColors.danger,
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Net for ${state.range.label.lowercase()}", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = Money.format(state.netMinor, state.currency),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                val savings = state.savingsRatePercent
                Text(
                    text = if (savings == null) {
                        "Savings rate — no deposits in this period"
                    } else {
                        "Savings rate ${String.format(Locale.getDefault(), "%.1f%%", savings)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Card {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun MonthlyChart(monthly: List<MonthlyStat>) {
    val visible = monthly.takeLast(MAX_CHART_MONTHS)
    val max = visible.maxOfOrNull { maxOf(it.depositsMinor, it.expensesMinor) }
        ?.coerceAtLeast(1L)
        ?: 1L

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        visible.forEach { month ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Bar(
                        amountMinor = month.depositsMinor,
                        max = max,
                        color = MaterialTheme.trackMintColors.success,
                        modifier = Modifier.weight(1f),
                    )
                    Bar(
                        amountMinor = month.expensesMinor,
                        max = max,
                        color = MaterialTheme.trackMintColors.danger,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = monthLabel(month.month),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }

    if (monthly.size > MAX_CHART_MONTHS) {
        Text(
            text = "Showing the last $MAX_CHART_MONTHS months of ${monthly.size}.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun Bar(
    amountMinor: Long,
    max: Long,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val fraction = if (max <= 0) 0f else (amountMinor.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxHeight(fraction.coerceAtLeast(if (amountMinor > 0) 0.03f else 0f))
            .clip(MaterialTheme.shapes.extraSmall)
            .background(color),
    )
}

@Composable
private fun ChartLegend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendItem("Deposits", MaterialTheme.trackMintColors.success)
        LegendItem("Expenses", MaterialTheme.trackMintColors.danger)
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun CategoryBreakdown(
    categories: List<CategoryStat>,
    totalExpensesMinor: Long,
    currency: Currency,
) {
    if (categories.isEmpty()) {
        Text(
            "No categorized expenses in this period.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        categories.take(MAX_CATEGORIES).forEach { category ->
            val fraction = if (totalExpensesMinor > 0) {
                category.amountMinor.toFloat() / totalExpensesMinor.toFloat()
            } else {
                0f
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = Money.format(category.amountMinor, currency),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                LinearProgressIndicator(
                    progress = { fraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                )
                Text(
                    text = String.format(Locale.getDefault(), "%.1f%%", fraction * 100),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyStatistics(range: StatsRange) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Insights,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = "No data in ${range.label.lowercase()}",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Add deposits or expenses, or pick another range.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private const val MAX_CHART_MONTHS = 6
private const val MAX_CATEGORIES = 8

private val monthFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM", Locale.getDefault())

private fun monthLabel(key: String): String =
    runCatching { YearMonth.parse(key).format(monthFormatter) }.getOrNull() ?: key
