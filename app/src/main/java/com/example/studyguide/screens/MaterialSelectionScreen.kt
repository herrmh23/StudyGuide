package com.example.studyguide.screens.AIToolScreens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.studyguide.R
import com.example.studyguide.viewModels.LibraryViewModel

@Composable
fun MaterialSelectionScreen(
    libraryViewModel: LibraryViewModel,
    initialSelection: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onCancel: () -> Unit
) {

    val folders = libraryViewModel.folders
    val files = libraryViewModel.files

    var currentFolderId by remember {
        mutableStateOf<String?>(null)
    }

    var selectedFileIds by remember {
        mutableStateOf(initialSelection)
    }

    val currentFolder = folders.find {
        it.id == currentFolderId
    }

    val visibleFolders = folders.filter {
        it.parentId == currentFolderId
    }

    val visibleFiles = files.filter {
        it.parentId == currentFolderId
    }

    val goBack: () -> Unit = {
        if (currentFolderId != null) {
            currentFolderId = currentFolder?.parentId
        } else {
            onCancel()
        }
    }

    BackHandler(onBack = goBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = goBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Select Materials",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        HorizontalDivider()

        Text(
            text = currentFolder?.name ?: "Home",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Select individual files or entire folders",
            style = MaterialTheme.typography.bodyMedium
        )

        // Browsable library
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Display folders
            items(visibleFolders, key = { it.id }) { folder ->

                val folderFileIds = libraryViewModel
                    .getFilesInFolder(folder.id)
                    .map { it.id }
                    .toSet()

                val allSelected =
                    folderFileIds.isNotEmpty() &&
                            selectedFileIds.containsAll(folderFileIds)

                val someSelected = folderFileIds.any {
                    it in selectedFileIds
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = allSelected,
                            enabled = folderFileIds.isNotEmpty(),
                            onCheckedChange = { checked ->
                                selectedFileIds = if (checked) {
                                    selectedFileIds + folderFileIds
                                } else {
                                    selectedFileIds - folderFileIds
                                }
                            }
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    currentFolderId = folder.id
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Icon(
                                painter = painterResource(R.drawable.ic_folder),
                                contentDescription = null
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(folder.name)

                                Text(
                                    text = "${folderFileIds.size} files" +
                                            if (someSelected && !allSelected)
                                                " • Partially selected"
                                            else "",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Icon(
                                painter = painterResource(R.drawable.ic_chevron),
                                contentDescription = "Open folder"
                            )
                        }
                    }
                }
            }

            // Display individual files
            items(visibleFiles, key = { it.id }) { file ->

                val isSelected = file.id in selectedFileIds

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedFileIds = if (isSelected) {
                                    selectedFileIds - file.id
                                } else {
                                    selectedFileIds + file.id
                                }
                            }
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                selectedFileIds = if (checked) {
                                    selectedFileIds + file.id
                                } else {
                                    selectedFileIds - file.id
                                }
                            }
                        )

                        Icon(
                            painter = painterResource(R.drawable.ic_document),
                            contentDescription = null
                        )

                        Text(file.name)
                    }
                }
            }

            if (visibleFolders.isEmpty() && visibleFiles.isEmpty()) {
                item {
                    Text("This folder is empty")
                }
            }
        }

        HorizontalDivider()

        // Selection information
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text("${selectedFileIds.size} files selected")

            TextButton(
                onClick = {
                    selectedFileIds = emptySet()
                }
            ) {
                Text("Clear All")
            }
        }

        // Confirm and cancel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    onConfirm(selectedFileIds)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Confirm")
            }
        }
    }
}