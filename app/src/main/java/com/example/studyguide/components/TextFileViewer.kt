package com.example.studyguide.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun TextFileViewer(filePath: String) {

    var content by remember(filePath) {
        mutableStateOf("")
    }

    var isLoading by remember(filePath) {
        mutableStateOf(true)
    }

    var error by remember(filePath) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(filePath) {

        isLoading = true
        error = null

        try {
            content = withContext(Dispatchers.IO) {
                val file = File(filePath)

                require(file.length() <= 2 * 1024 * 1024) {
                    "Text file is too large to display."
                }

                file.readText(Charsets.UTF_8)
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Unable to open text file."
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        when {
            isLoading -> {
                CircularProgressIndicator()
            }

            error != null -> {
                Text(
                    text = error.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                Text(
                    text = content,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}