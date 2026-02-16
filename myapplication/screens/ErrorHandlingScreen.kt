package com.example.myapplication.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

suspend fun riskyOperation(success: Boolean): String {
    delay(1000)
    if (!success) throw IllegalStateException("Операция не удалась")
    return "Операция выполнена успешно"
}

fun riskyFlow(): kotlinx.coroutines.flow.Flow<String> = kotlinx.coroutines.flow.flow {
    emit("Шаг 1")
    delay(500)
    emit("Шаг 2")
    delay(500)
    throw RuntimeException("Ошибка на шаге 3!")
    emit("Шаг 3")
}.catch { exception ->
    emit("Ошибка обработана: ${exception.message}")
}

suspend fun safeOperation(success: Boolean): Result<String> {
    return try {
        delay(1000)
        if (!success) {
            Result.failure(IllegalStateException("Операция не удалась"))
        } else {
            Result.success("Операция выполнена успешно")
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}

@Composable
fun ErrorHandlingScreen() {
    var result by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        result?.let {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(text = it, modifier = Modifier.padding(12.dp))
            }
        }

        errorMessage?.let {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(text = "Ошибка: $it", modifier = Modifier.padding(12.dp))
            }
        }

        Button(onClick = {
            result = null; errorMessage = null
            scope.launch {
                try {
                    result = riskyOperation(true)
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Неизвестная ошибка"
                }
            }
        }) {
            Text("Успешная операция")
        }

        Button(onClick = {
            result = null; errorMessage = null
            scope.launch {
                try {
                    result = riskyOperation(false)
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Неизвестная ошибка"
                }
            }
        }) {
            Text("Операция с ошибкой")
        }

        Button(onClick = {
            result = null; errorMessage = null
            scope.launch {
                riskyFlow().collect { value ->
                    result = value
                    delay(500)
                }
            }
        }) {
            Text("Flow с обработкой ошибок")
        }

        Button(onClick = {
            result = null; errorMessage = null
            scope.launch {
                val res = safeOperation(false)
                res.fold(
                    onSuccess = { result = it },
                    onFailure = { errorMessage = it.message ?: "Неизвестная ошибка" }
                )
            }
        }) {
            Text("Безопасная операция")
        }
    }
}