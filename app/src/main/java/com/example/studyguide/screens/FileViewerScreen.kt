package com.example.studyguide.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.studyguide.R
import com.example.studyguide.components.PdfViewer
import com.example.studyguide.components.TextFileViewer
import com.example.studyguide.models.StudyFile
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileViewerScreen(
    file: StudyFile,
    onBack: () -> Unit
) {

    val localFile = File(file.filePath)

    if (!localFile.isFile || localFile.length() == 0L) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("This file is missing or empty.")

            Text("Please remove it and import it again.")

            TextButton(onClick = onBack) {
                Text("Go Back")
            }
        }

        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = file.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_back
                            ),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {

            when (file.mimeType) {

                "application/pdf" -> {
                    PdfViewer(filePath = file.filePath)
                }

                "text/plain" -> {
                    TextFileViewer(filePath = file.filePath)
                }

                else -> {
                    Text(
                        text = "Unsupported file type.",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}