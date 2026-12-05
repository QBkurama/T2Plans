package com.example.t2app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.t2app.data.Group
import com.example.t2app.data.Metric
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DashRow(
    val metric: Metric,
    val plan: Double,
    val dailyPlan: Double,
    val factToday: Double,
    val fact: Double,
    val forecast: Double?,
    val percent: Double?
)

@Composable
fun DashboardScreen(vm: AppViewModel) {
    val plans by vm.plans.collectAsState()
    val results by vm.results.collectAsState()
    val month by vm.month.collectAsState()

    val today = remember { LocalDate.now() }
    val todayKey = "%04d-%02d".format(today.year, today.monthValue)
    val ym = YearMonth.parse(month)
    val daysInMonth = ym.lengthOfMonth()
    val elapsed = when {
        month == todayKey -> today.dayOfMonth
        month > todayKey -> 0
        else -> daysInMonth
    }

    fun buildRow(m: Metric): DashRow {
        val plan = plans[m.id] ?: 0.0
        val fact = results.values.sumOf { it[m.id] ?: 0.0 }
        val factToday = results[today.toString()]?.get(m.id) ?: 0.0
        val dailyPlan = plan / daysInMonth
        val forecast = if (elapsed > 0) fact / elapsed * daysInMonth else null
        val percent = if (plan > 0) fact / plan * 100 else null
        return DashRow(m, plan, dailyPlan, factToday, fact, forecast, percent)
    }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            val title = DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru"))
                .format(ym.atDay(1))
            MonthHeader(
                title = title.replaceFirstChar { it.uppercase() },
                onPrev = { vm.shiftMonth(-1) },
                onNext = { vm.shiftMonth(1) }
            )
            if (elapsed > 0) {
                Text(
                    "Прошло дней: $elapsed из $daysInMonth",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
        }

        Group.entries.forEach { g ->
            item(key = "header_${g.name}") {
                Text(
                    g.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                )
                HorizontalDivider()
            }
            items(
                items = Metric.entries.filter { it.group == g },
                key = { "${g.name}_${it.id}" }
            ) { m ->
                DashMetricRow(buildRow(m))
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun DashMetricRow(row: DashRow) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                row.metric.title,
                modifier = Modifier.weight(1f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                "сегодня: ${fmt(row.factToday, row.metric.isMoney)}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            InfoCell("План", fmt(row.plan, row.metric.isMoney), Modifier.weight(1f))
            InfoCell("План/день", fmt(row.dailyPlan, row.metric.isMoney), Modifier.weight(1f))
            InfoCell("Факт", fmt(row.fact, row.metric.isMoney), Modifier.weight(1f))
            InfoCell("Прогноз", fmtOrNull(row.forecast, row.metric.isMoney), Modifier.weight(1f))
            InfoCell(
                "Выполнение",
                row.percent?.let { "${it.toInt()}%" } ?: "—",
                Modifier.weight(1f),
                percentColor(row.percent)
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}

@Composable
private fun InfoCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 13.sp, color = color)
    }
}
