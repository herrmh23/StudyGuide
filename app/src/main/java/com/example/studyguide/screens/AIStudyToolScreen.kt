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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.studyguide.screens.AIToolScreens.MaterialSelectionScreen
import com.example.studyguide.components.SelectedMaterialCard
import androidx.compose.ui.Alignment

@Composable
fun AIStudyToolsScreen(
    libraryViewModel: LibraryViewModel
) {


    val folders = libraryViewModel.folders
    val files = libraryViewModel.files

    var showMaterialSelection by remember {
        mutableStateOf(false)
    }

    var selectedFileIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    val selectedFiles = files.filter {
        it.id in selectedFileIds

    }

    val context = LocalContext.current
    val connectionFlow = remember(context) {
        observeInternetConnection(context)

    }
    val isConnected by connectionFlow.collectAsState(
        initial = isInternetAvailable(context)
    )

    if (showMaterialSelection) {

        MaterialSelectionScreen(
            libraryViewModel = libraryViewModel,
            initialSelection = selectedFileIds,
            onConfirm = { selection ->
                selectedFileIds = selection
                showMaterialSelection = false
            },
            onCancel = {
                showMaterialSelection = false
            }
        )

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

        val toolsEnabled =
            isConnected && selectedFiles.isNotEmpty()

        Spacer(modifier = Modifier.height(20.dp))

        //material selection button card thing
        MaterialSelectionCard(
            selectedCount = selectedFiles.size,
            onClick = {
                showMaterialSelection = true
            }
        )

        //no files selected explination
        if (selectedFiles.isEmpty()) {
            Text(
                text = "Select learning materials to enable study tools.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selectedFiles.isNotEmpty()) {

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Selected Materials (${selectedFiles.size})",
                    style = MaterialTheme.typography.titleMedium
                )

                TextButton(
                    onClick = {
                        selectedFileIds = emptySet()
                    }
                ) {
                    Text("Clear All")
                }
            }

            selectedFiles.forEach { file ->

                SelectedMaterialCard(
                    fileName = file.name,
                    onRemove = {
                        selectedFileIds = selectedFileIds - file.id
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        //testing text
//        Text("Available folders: ${folders.size}")
//        Text("Available files: ${files.size}")



        //temporary for demo purposes
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { /* TODO */ },
            enabled = toolsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Summary")
        }

        Button(
            onClick = { /* TODO */ },
            enabled = toolsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Study Guide")
        }

        Button(
            onClick = { /* TODO */ },
            enabled = toolsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Quiz")
        }


    }
}