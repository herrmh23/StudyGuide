package com.example.studyguide.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.studyguide.R
import com.example.studyguide.components.FileButton
import com.example.studyguide.components.FolderButton
import com.example.studyguide.components.LibraryItemMenu
import com.example.studyguide.utils.importFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.studyguide.viewModels.LibraryViewModel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.CancellationException


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileScreen(libraryViewModel: LibraryViewModel,
               onFileSelected: (String) -> Unit) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var folderName by rememberSaveable { mutableStateOf("") }
    var showAddMenu by remember { mutableStateOf(false) }

    var currentFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var itemId by rememberSaveable { mutableStateOf<String?>(null) }
    var renameDraft by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val folders = libraryViewModel.folders
    val files = libraryViewModel.files

    val gridState = rememberSaveable(currentFolderId, saver = LazyGridState.Saver) {
        LazyGridState()
    }
    val foldersById = folders.associateBy { it.id }
    val foldersByParent = folders.groupBy { it.parentId }
    val currentFolder = currentFolderId?.let(foldersById::get)
    val visibleFolders = foldersByParent[currentFolderId].orEmpty()
    val filesByParent = files.groupBy { (it.parentId) }
    val visibleFiles = filesByParent[currentFolderId].orEmpty()
    val goBack = { currentFolderId = currentFolder?.parentId }
    val openCreateDialog = {
        folderName = ""
        showDialog = true
    }
    val colors = MaterialTheme.colorScheme

    //region Access File Selection Tools
    //allows for file picker to be opened and file to be picked
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val filePicker =
        rememberLauncherForActivityResult( //allows app to launch another android service
            contract = ActivityResultContracts.OpenMultipleDocuments()
        ) { uris -> //file id
            if (uris.isNotEmpty()) { //if a file is picked
                val parentId = currentFolderId

                scope.launch {
                    var importedCount = 0
                    var failedCount = 0

                    for (uri in uris) {
                        try {
                            val newFile = withContext(Dispatchers.IO) {
                                importFile(
                                    context = context,
                                    uri = uri,
                                    parentId = parentId
                                )
                            }

                            libraryViewModel.addFile(newFile)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            failedCount++
                        }
                    }

                    Toast.makeText(
                        context,
                        "Imported: $importedCount | Failed: $failedCount",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    //endregion

    if (libraryViewModel.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val storageError = libraryViewModel.storageError

    if (storageError != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(storageError)

            Button(
                onClick = {
                    libraryViewModel.retryStorage()
                }
            ) {
                Text("Retry")
            }
        }
        return
    }

    LaunchedEffect(folders, currentFolderId) {
        if (currentFolderId != null &&
            folders.none { it.id == currentFolderId }
        ) {
            currentFolderId = null
        }
    }

    BackHandler(enabled = currentFolder != null, onBack = goBack)


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                navigationIcon = {
                    if (currentFolder != null) {
                        IconButton(onClick = goBack) {
                            Icon(
                                painter = painterResource(R.drawable.ic_back),
                                contentDescription = stringResource(R.string.back_to_parent)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface)
            )
        },
        floatingActionButton = {
            Box {
                FloatingActionButton(
                    onClick = {
                        showAddMenu = !showAddMenu
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.new_folder)
                    )
                }

                DropdownMenu(
                    expanded = showAddMenu,
                    onDismissRequest = { showAddMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("New Folder") },
                        onClick = {
                            showAddMenu = false
                            folderName = ""
                            showDialog = true
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("New File") },
                        onClick = {
                            showAddMenu = false

                            filePicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "text/plain"
                                )
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                state = gridState,
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = 24.dp,
                    end = 20.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier.padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (currentFolder != null) {
                            val ancestors =
                                generateSequence(currentFolder.parentId?.let(foldersById::get)) {
                                    it.parentId?.let(foldersById::get)
                                }.toList().asReversed()
                            val path =
                                listOf(stringResource(R.string.home)) + ancestors.map { it.name }
                            Text(
                                text = path.joinToString(" / "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Text(
                            text = currentFolder?.name
                                ?: stringResource(R.string.learning_materials),
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = if (currentFolder == null) {
                                stringResource(R.string.library_description)
                            } else {
                                folderCountLabel(visibleFolders.size)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                if (visibleFolders.isEmpty() && visibleFiles.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.empty_folders),
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = openCreateDialog) {
                                Text(stringResource(R.string.new_folder))
                            }
                        }
                    }
                }
                //display folders
                items(visibleFolders, key = { it.id }) { folder ->
                    FolderButton(
                        title = folder.name,
                        subtitle = folderCountLabel(foldersByParent[folder.id].orEmpty().size) + " - " + fileCountLabel(
                            filesByParent[folder.id].orEmpty().size
                        ),
                        trailingContent = {
                            LibraryItemMenu(
                                name = folder.name,
                                enabled = !deleting,
                                onRename = {
                                    renameDraft = folder.name
                                    itemId = folder.id
                                },
                                onDelete = {
                                    renameDraft = null
                                    itemId = folder.id
                                }
                            )
                        },
                        onClick = { if (!deleting) currentFolderId = folder.id }
                    )
                }
                //display files
                items(visibleFiles, key = { it.id }) { file ->
                    FileButton(
                        title = file.name,
                        onClick = {
                            if(!deleting) {
                                onFileSelected(file.id)
                            }
                        }
                    ) {
                        LibraryItemMenu(
                            name = file.name,
                            enabled = !deleting,
                            onRename = {
                                renameDraft = file.name
                                itemId = file.id
                            },
                            onDelete = {
                                renameDraft = null
                                itemId = file.id
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.new_folder)) },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text(stringResource(R.string.folder_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = folderName.isNotBlank(),
                    onClick = {
                        libraryViewModel.addFolder(
                            name = folderName.trim(),
                            parentId = currentFolderId
                        )
                        showDialog = false
                    }
                ) { Text(stringResource(R.string.create_folder)) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
    val targetId = itemId
    val targetFolder = targetId?.let(foldersById::get)
    val targetName = targetFolder?.name ?: files.find { it.id == targetId }?.name
    if (targetId != null && targetName != null) {
        val draft = renameDraft
        val closeDialog = { itemId = null }
        AlertDialog(
            onDismissRequest = closeDialog,
            title = {
                Text(stringResource(if (draft != null) R.string.rename_item else R.string.delete_item))
            },
            text = {
                if (draft != null) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { renameDraft = it },
                        label = {
                            Text(stringResource(if (targetFolder != null) R.string.folder_name else R.string.file_name))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                } else {
                    Text(
                        stringResource(
                            if (targetFolder != null) R.string.delete_folder_confirmation
                            else R.string.delete_file_confirmation,
                            targetName
                        )
                    )
                }
            },
            confirmButton = {
                if (draft != null) {
                    Button(
                        enabled = draft.isNotBlank(),
                        onClick = {
                            if (targetFolder != null) {
                                libraryViewModel.renameFolder(targetId, draft)
                            } else {
                                libraryViewModel.renameFile(targetId, draft)
                            }
                            closeDialog()
                        }
                    ) { Text(stringResource(R.string.rename_item)) }
                } else {
                    TextButton(
                        onClick = {
                            closeDialog()
                            deleting = true
                            scope.launch {
                                try {
                                    val deleted = if (targetFolder != null) {
                                        libraryViewModel.deleteFolder(targetId)
                                    } else {
                                        libraryViewModel.deleteFile(targetId)
                                    }
                                    if (!deleted) {
                                        Toast.makeText(
                                            context,
                                            R.string.delete_item_failed,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                } finally {
                                    deleting = false
                                }
                            }
                        }
                    ) { Text(stringResource(R.string.delete_item), color = colors.error) }
                }
            },
            dismissButton = {
                TextButton(onClick = closeDialog) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

}

@Composable
private fun folderCountLabel(count: Int): String =
    pluralStringResource(R.plurals.folder_count, count, count)

@Composable
private fun fileCountLabel(count: Int): String =
    pluralStringResource(R.plurals.file_count, count, count)
