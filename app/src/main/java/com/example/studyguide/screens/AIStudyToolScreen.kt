package com.example.studyguide.screens

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.studyguide.utils.isInternetAvailable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.studyguide.utils.observeInternetConnection
import com.example.studyguide.components.OfflineNotice
import androidx.compose.material3.Button
import com.example.studyguide.viewModels.LibraryViewModel
import com.example.studyguide.components.MaterialSelectionCard

@Composable
fun AIStudyToolsScreen(
    libraryViewModel: LibraryViewModel
) {


    val folders = libraryViewModel.folders
    val files = libraryViewModel.files
    val context = LocalContext.current
    val connectionFlow = remember(context) {
        observeInternetConnection(context)
    }
    val isConnected by connectionFlow.collectAsState(
        initial = isInternetAvailable(context)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "AI Study Tools",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Turn your documents into study resources",
            style = MaterialTheme.typography.bodyLarge
        )

        //no internet pop-up
        Spacer(modifier = Modifier.height(20.dp))

        if (!isConnected) {
            OfflineNotice()
        }

        Spacer(modifier = Modifier.height(20.dp))

        MaterialSelectionCard(
            selectedCount = 0,
            onClick = { /* TODO */ }
        )

        Text("Available folders: ${folders.size}")
        Text("Available files: ${files.size}")



        //temporary for demo purposes
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { /* TODO */ },
            enabled = isConnected,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Summary")
        }

        Button(
            onClick = { /* TODO */ },
            enabled = isConnected,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Study Guide")
        }

        Button(
            onClick = { /* TODO */ },
            enabled = isConnected,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Quiz")
        }


    }
}