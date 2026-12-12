package com.muhib68442.trackmint.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.muhib68442.trackmint.core.calc.ExpressionCalculator
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.core.sound.rememberClickSound
import com.muhib68442.trackmint.ui.theme.trackMintColors
import java.math.RoundingMode

private val KEY_ROWS = listOf(
    listOf("C", "(", ")", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "⌫", "="),
)

/**
 * Standalone quick calculator opened from the entry amount field. The user can
 * work out a value, then apply it straight back into the amount.
 */
@Composable
fun CalculatorDialog(
    currency: Currency,
    initialExpression: String,
    onDismiss: () -> Unit,
    onUse: (String) -> Unit,
) {
    var expression by rememberSaveable {
        mutableStateOf(initialExpression.trim().removePrefix("="))
    }

    val evaluated = ExpressionCalculator.evaluate(expression)
    val minor = remember(evaluated, currency) {
        evaluated
            ?.setScale(currency.decimals, RoundingMode.HALF_UP)
            ?.let { Money.parse(it.toPlainText(), currency) }
            ?.takeIf { it > 0 }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Calculator",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close calculator",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = expression.ifBlank { "0" },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (minor != null) {
                                "= ${Money.format(minor, currency)}"
                            } else {
                                "Type a calculation, then use the result."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (minor != null) {
                                MaterialTheme.trackMintColors.success
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                KEY_ROWS.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { label ->
                            CalculatorKey(
                                label = label,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    when (label) {
                                        "C" -> expression = ""
                                        "⌫" -> expression = expression.dropLast(1)
                                        "=" -> {
                                            val result = ExpressionCalculator.evaluate(expression)
                                            if (result != null) {
                                                expression = result.stripTrailingZeros().toPlainString()
                                            }
                                        }
                                        else -> expression += label
                                    }
                                },
                            )
                        }
                    }
                }

                PrimaryButton(
                    text = if (minor != null) {
                        "Use ${Money.format(minor, currency)}"
                    } else {
                        "Use value"
                    },
                    enabled = minor != null,
                    onClick = {
                        minor?.let { onUse(Money.toPlainString(it, currency)) }
                    },
                )
            }
        }
    }
}

private fun java.math.BigDecimal.toPlainText(): String =
    stripTrailingZeros().toPlainString()

@Composable
private fun CalculatorKey(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val clickSound = rememberClickSound()
    val isOperator = label in setOf("÷", "×", "−", "+")
    val isAction = label == "C" || label == "⌫"
    val isEquals = label == "="

    val container = when {
        isEquals -> MaterialTheme.colorScheme.primary
        isOperator -> MaterialTheme.colorScheme.primaryContainer
        isAction -> MaterialTheme.colorScheme.surfaceContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = when {
        isEquals -> MaterialTheme.colorScheme.onPrimary
        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(container)
            .clickable {
                clickSound()
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (label == "⌫") {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                tint = content,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isEquals) FontWeight.Bold else FontWeight.Medium,
                color = content,
            )
        }
    }
}
