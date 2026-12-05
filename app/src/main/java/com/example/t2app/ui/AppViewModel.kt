package com.example.t2app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.t2app.data.AppDao
import com.example.t2app.data.AppDatabase
import com.example.t2app.data.DailyResult
import com.example.t2app.data.MonthlyPlan
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val dao: AppDao = AppDatabase.get(application).dao()

    private val _month = MutableStateFlow(LocalDate.now().let { "%04d-%02d".format(it.year, it.monthValue) })
    val month: StateFlow<String> = _month.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    /** Планы выбранного месяца: metricId -> значение */
    val plans: StateFlow<Map<Int, Double>> = _month
        .flatMapLatest { m -> dao.plansForMonth(m) }
        .map { list -> list.associate { it.metricId to it.value } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    /** Результаты по дням месяца: "yyyy-MM-dd" -> (metricId -> значение) */
    val results: StateFlow<Map<String, Map<Int, Double>>> = _month
        .flatMapLatest { m -> dao.resultsForMonth("$m-01", "$m-31") }
        .map { list ->
            list.groupBy { it.date }.mapValues { (_, v) -> v.associate { it.metricId to it.value } }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun shiftMonth(delta: Int) {
        val next = YearMonth.parse(_month.value).plusMonths(delta.toLong())
        _month.value = "%04d-%02d".format(next.year, next.monthValue)
    }

    fun shiftDate(delta: Int) {
        val d = _selectedDate.value.plusDays(delta.toLong())
        _selectedDate.value = d
        _month.value = "%04d-%02d".format(d.year, d.monthValue)
    }

    /** null (пустое поле) — план по показателю удаляется */
    fun savePlans(entries: Map<Int, Double?>) = viewModelScope.launch {
        val m = _month.value
        entries.forEach { (id, v) ->
            if (v == null) dao.deletePlan(m, id) else dao.upsertPlan(MonthlyPlan(m, id, v))
        }
    }

    fun saveDay(date: LocalDate, entries: Map<Int, Double?>) = viewModelScope.launch {
        val ds = date.toString()
        entries.forEach { (id, v) ->
            if (v == null) dao.deleteResult(ds, id) else dao.upsertResult(DailyResult(ds, id, v))
        }
    }
}
