package com.muhib68442.trackmint.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.core.sound.rememberClickSound
import com.muhib68442.trackmint.domain.model.CategoryStat
import com.muhib68442.trackmint.domain.model.MonthlyStat
import com.muhib68442.trackmint.domain.model.StatsRange
import com.muhib68442.trackmint.ui.components.EmptyState
import com.muhib68442.trackmint.ui.components.ScreenHeader
import com.muhib68442.trackmint.ui.components.SectionHeader
import com.muhib68442.trackmint.ui.components.TrackMintCard
import com.muhib68442.trackmint.ui.statistics.StatisticsUiState
import com.muhib68442.trackmint.ui.statistics.StatisticsViewModel
import com.muhib68442.trackmint.ui.theme.trackMintColors
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = "Statistics",
                subtitle = "Your money at a glance",
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                RangePills(
                    selected = state.range,
                    onSelect = viewModel::selectRange,
                )
            }

            when {
                state.isLoading -> item {
                    Text(
                        text = "Loading…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                !state.hasData -> item {
                    EmptyState(
                        title = "No data in ${state.range.label.lowercase()}",
                        message = "Add deposits or expenses, or pick another range.",
                        icon = Icons.Outlined.Insights,
                    )
                }

                else -> {
                    item { NetHero(state) }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FlowTile(
                                modifier = Modifier.weight(1f),
                                label = "In",
                                value = Money.format(state.depositsMinor, state.currency),
                                color = MaterialTheme.trackMintColors.success,
                            )
                            FlowTile(
                                modifier = Modifier.weight(1f),
                                label = "Out",
                                value = Money.format(state.expensesMinor, state.currency),
                                color = MaterialTheme.trackMintColors.danger,
                            )
                        }
                    }
                    if (state.monthly.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SectionHeader("Monthly flow")
                                TrackMintCard {
                                    MonthlyChart(state.monthly)
                                    Spacer(Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        LegendDot("Deposits", MaterialTheme.trackMintColors.success)
                                        LegendDot("Expenses", MaterialTheme.trackMintColors.danger)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader("Where money went")
                            TrackMintCard {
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
}

@Composable
private fun RangePills(
    selected: StatsRange,
    onSelect: (StatsRange) -> Unit,
) {
    val clickSound = rememberClickSound()
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(StatsRange.entries) { range ->
            val isSelected = range == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    )
                    .clickable {
                        if (!isSelected) {
                            clickSound()
                            onSelect(range)
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = range.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun NetHero(state: StatisticsUiState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(MaterialTheme.trackMintColors.heroGradient)),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 44.dp, y = (-52).dp)
                .size(170.dp)
                .background(Color.White.copy(alpha = 0.08f), CircleShape),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-36).dp, y = 50.dp)
                .size(120.dp)
                .background(Color.White.copy(alpha = 0.06f), CircleShape),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Net · ${state.range.label}",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.82f),
            )
            Text(
                text = Money.format(state.netMinor, state.currency),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            val savings = state.savingsRatePercent
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f),
            ) {
                Text(
                    text = if (savings == null) {
                        "No deposits in this period"
                    } else {
                        "Savings rate ${String.format(Locale.getDefault(), "%.1f%%", savings)}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun FlowTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    TrackMintCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
            .height(168.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    AnimatedBar(
                        fraction = month.depositsMinor.toFloat() / max.toFloat(),
                        color = MaterialTheme.trackMintColors.success,
                        modifier = Modifier.weight(1f),
                    )
                    AnimatedBar(
                        fraction = month.expensesMinor.toFloat() / max.toFloat(),
                        color = MaterialTheme.trackMintColors.danger,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = monthLabel(month.month),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }

    if (monthly.size > MAX_CHART_MONTHS) {
        Text(
            text = "Showing the last $MAX_CHART_MONTHS of ${monthly.size} months.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
private fun AnimatedBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val target = fraction.coerceIn(if (fraction > 0f) 0.03f else 0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 650),
        label = "barHeight",
    )
    Box(
        modifier = modifier
            .fillMaxHeight(animated)
            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
            .background(color),
    )
}

@Composable
private fun LegendDot(label: String, color: Color) {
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CategoryBreakdown(
    categories: List<CategoryStat>,
    totalExpensesMinor: Long,
    currency: com.muhib68442.trackmint.core.money.Currency,
) {
    if (categories.isEmpty()) {
        Text(
            text = "No categorized expenses in this period.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    val top = categories.take(MAX_CATEGORIES)
    val palette = MaterialTheme.trackMintColors.chart

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        DonutChart(
            slices = top.mapIndexed { index, stat ->
                DonutSlice(
                    fraction = if (totalExpensesMinor > 0) {
                        stat.amountMinor.toFloat() / totalExpensesMinor.toFloat()
                    } else {
                        0f
                    },
                    color = palette[index % palette.size],
                )
            },
            centerLabel = "Spent",
            centerValue = Money.format(totalExpensesMinor, currency),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            top.forEachIndexed { index, category ->
                val fraction = if (totalExpensesMinor > 0) {
                    category.amountMinor.toFloat() / totalExpensesMinor.toFloat()
                } else {
                    0f
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(palette[index % palette.size]),
                    )
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = String.format(Locale.getDefault(), "%.0f%%", fraction * 100),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = Money.format(category.amountMinor, currency),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(palette[index % palette.size]),
                    )
                }
            }
        }
    }
}

private data class DonutSlice(val fraction: Float, val color: Color)

@Composable
private fun DonutChart(
    slices: List<DonutSlice>,
    centerLabel: String,
    centerValue: String,
) {
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 750),
        label = "donut",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        modifier = Modifier.size(168.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 24.dp.toPx()
            val inset = strokeWidth / 2
            val arcSize = androidx.compose.ui.geometry.Size(
                width = size.width - strokeWidth,
                height = size.height - strokeWidth,
            )
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )

            var startAngle = -90f
            slices.forEach { slice ->
                val sweep = slice.fraction * 360f * progress
                if (sweep > 0f) {
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 3f).coerceAtLeast(0f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
                startAngle += slice.fraction * 360f
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = centerValue,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(112.dp),
            )
        }
    }
}

private const val MAX_CHART_MONTHS = 6
private const val MAX_CATEGORIES = 5

private val monthFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMM", Locale.getDefault())

private fun monthLabel(key: String): String =
    runCatching { YearMonth.parse(key).format(monthFormatter) }.getOrNull() ?: key
