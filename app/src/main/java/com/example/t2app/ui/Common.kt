package com.example.t2app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.t2app.data.Metric
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val moneyFmt = DecimalFormat("#,##0").apply {
    val symbols = DecimalFormatSymbols(Locale("ru"))
    symbols.groupingSeparator = ' '
    decimalFormatSymbols = symbols
}

fun fmt(v: Double, money: Boolean): String = when {
    money -> moneyFmt.format(v)
    v == v.toLong().toDouble() -> v.toLong().toString()
    else -> String.format(Locale.US, "%.1f", v)
}

fun fmtOrNull(v: Double?, money: Boolean): String = if (v == null) "—" else fmt(v, money)

fun trimNum(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

fun parseNum(s: String?): Double? =
    s?.trim()?.replace(',', '.')?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()

fun percentColor(p: Double?): Color = when {
    p == null -> Color(0xFF9E9E9E)
    p >= 100.0 -> Color(0xFF2E7D32)
    p >= 70.0 -> Color(0xFFF9A825)
    else -> Color(0xFFC62828)
}

@Composable
fun MonthHeader(title: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        IconButton(onClick = onPrev) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Назад")
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Вперед")
        }
    }
}

@Composable
fun MetricInputRow(
    metric: Metric,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(metric.title, style = MaterialTheme.typography.bodyLarge)
            if (hint != null) {
                Text(
                    hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = { s -> if (s.matches(Regex("[0-9]*[.,]?[0-9]*"))) onValueChange(s) },
            modifier = Modifier.width(150.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}
