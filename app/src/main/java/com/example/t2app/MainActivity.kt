package com.example.t2app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.t2app.ui.AppViewModel
import com.example.t2app.ui.DashboardScreen
import com.example.t2app.ui.FactScreen
import com.example.t2app.ui.PlanScreen
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                File(getExternalFilesDir(null), "crash.txt")
                    .writeText(Log.getStackTraceString(error))
            } catch (_: Throwable) {
            }
            previousHandler?.uncaughtException(thread, error)
        }

        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                // Читаем файл ошибки СИНХРОННО, до построения интерфейса
                val crashFile = remember { File(getExternalFilesDir(null), "crash.txt") }
                val savedCrash = remember {
                    runCatching {
                        if (crashFile.exists()) crashFile.readText().take(9000) else null
                    }.getOrNull()
                }
                var crashText by remember { mutableStateOf(savedCrash) }

                if (crashText != null) {
                    CrashScreen(
                        text = crashText!!,
                        onClear = {
                            crashFile.delete()
                            crashText = null
                        }
                    )
                } else {
                    val vm: AppViewModel = viewModel()
                    MainTabs(vm)
                }
            }
        }
    }
}

@Composable
fun CrashScreen(text: String, onClear: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                "Ошибка запуска",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(8.dp))
            SelectionContainer {
                Text(
                    text,
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
                Text("Ошибка показана — открыть приложение")
            }
        }
    }
}

@Composable
fun MainTabs(vm: AppViewModel) {
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                    label = { Text("Итоги") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                    label = { Text("План") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    label = { Text("Факт") }
                )
            }
        }
    ) { padding ->
        Surface(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> DashboardScreen(vm)
                1 -> PlanScreen(vm)
                else -> FactScreen(vm)
            }
        }
    }
}
