package com.example.myapplication.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StateFlowScreen() {
    val counterStateFlow = remember { kotlinx.coroutines.flow.MutableStateFlow(0) }
    val counterValue by counterStateFlow.collectAsState()

    val isAutoIncrementingStateFlow = remember { kotlinx.coroutines.flow.MutableStateFlow(false) }
    val isAutoIncrementingValue by isAutoIncrementingStateFlow.collectAsState()

    val scope = rememberCoroutineScope()
    var autoIncrementJob by remember { mutableStateOf<Job?>(null) }

    fun increment() = run { counterStateFlow.value += 1 }
    fun decrement() = run { counterStateFlow.value -= 1 }
    fun reset() = run { counterStateFlow.value = 0 }
    fun incrementBy(value: Int) = run { counterStateFlow.value += value }

    fun toggleAutoIncrement() {
        if (isAutoIncrementingValue) {
            isAutoIncrementingStateFlow.value = false
            autoIncrementJob?.cancel()
            autoIncrementJob = null
        } else {
            isAutoIncrementingStateFlow.value = true
            autoIncrementJob = scope.launch {
                while (true) {
                    delay(1000)
                    counterStateFlow.value += 1
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { autoIncrementJob?.cancel() }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = counterValue.toString(),
            style = MaterialTheme.typography.displayLarge
        )

        if (isAutoIncrementingValue) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Автоинкремент активен")
            }
        }

        Row {
            Button(onClick = { decrement() }) { Text("-1") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { increment() }) { Text("+1") }
        }

        Button(onClick = { reset() }) { Text("Сброс") }
        Button(onClick = { incrementBy(5) }) { Text("+5") }
        Button(onClick = { toggleAutoIncrement() }) {
            Text(if (isAutoIncrementingValue) "Остановить" else "Запустить автоинкремент")
        }
    }
}