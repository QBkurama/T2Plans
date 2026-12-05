package com.example.t2app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.t2app.data.Group
import com.example.t2app.data.Metric
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun FactScreen(vm: AppViewModel) {
    val date by vm.selectedDate.collectAsState()
    val resultsByDate by vm.results.collectAsState()
    val plans by vm.plans.collectAsState()
    val month by vm.month.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    val drafts = remember { mutableStateMapOf<Int, String>() }

    val dayResults = resultsByDate[date.toString()] ?: emptyMap()

    // При смене дня поля заполняются сохраненными значениями
    LaunchedEffect(date, dayResults) {
        Metric.entries.forEach { m ->
            drafts[m.id] = dayResults[m.id]?.let { trimNum(it) } ?: ""
        }
    }

    val days = YearMonth.parse(month).lengthOfMonth()

    Column(Modifier.fillMaxSize()) {
        val title = date.format(DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru")))
        MonthHeader(
            title = title,
            onPrev = { vm.shiftDate(-1) },
            onNext = { vm.shiftDate(1) }
        )

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Т2") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Максимус") })
        }

        val metrics = Metric.entries.filter {
            it.group == (if (tab == 0) Group.T2 else Group.MAXIMUS)
        }

        LazyColumn(Modifier.weight(1f)) {
            items(metrics, key = { it.id }) { m ->
                val plan = plans[m.id] ?: 0.0
                MetricInputRow(
                    metric = m,
                    value = drafts[m.id] ?: "",
                    onValueChange = { drafts[m.id] = it },
                    hint = "план/день: ${fmt(plan / days, m.isMoney)}"
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
        }

        Button(
            onClick = {
                vm.saveDay(date, drafts.mapValues { (_, s) -> parseNum(s) })
                scope.launch { snackbarHostState.showSnackbar("Результаты за ${date.dayOfMonth}-е сохранены") }
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Сохранить день")
        }
        SnackbarHost(snackbarHostState)
    }
}
