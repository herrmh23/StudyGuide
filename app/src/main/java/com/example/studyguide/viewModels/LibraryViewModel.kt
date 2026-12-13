package com.example.studyguide.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.studyguide.models.Folder
import com.example.studyguide.models.StudyFile
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyguide.data.LibraryRepository
import com.example.studyguide.models.dataStorage.LibraryData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LibraryViewModel(application: Application):
    AndroidViewModel(application) {

    private val repository = LibraryRepository(application)
    private val saveMutex = Mutex()

    var isLoading by mutableStateOf(true)
        private set

    var storageError by mutableStateOf<String?>(null)
        private set

    var isSaving by mutableStateOf(false)
        private set

    private var libraryLoaded = false

    var folders by mutableStateOf<List<Folder>>(emptyList())
        private set //allows other screens to read info but not modify

    var files by mutableStateOf<List<StudyFile>>(emptyList())
        private set

    //persistent storage methods
    init {
        loadLibrary()
    }

    fun loadLibrary() {
        viewModelScope.launch {
            isLoading = true
            storageError = null
            libraryLoaded = false

            try {
                val library = repository.loadLibrary()

                folders = library.folders
                files = library.files

                libraryLoaded = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                storageError = "Unable to laod saved Library."
            } finally {
                isLoading = false
            }
        }
    }

    private fun saveLibrary() {
        if (!libraryLoaded) return

        viewModelScope.launch {
            saveMutex.withLock {
                isSaving = true

                try {
                    repository.saveLibrary(
                        LibraryData(
                            folders = folders,
                            files = files
                        )
                    )

                    storageError = null
                } catch (e: CancellationException){
                    throw e
                } catch (e: Exception) {
                    storageError = "Unable to save library."
                } finally {
                    isSaving = false
                }
            }
        }
    }

    fun retryStorage() {
        if(libraryLoaded) {
            saveLibrary()
        } else {
            loadLibrary()
        }
    }

    fun addFolder(name: String, parentId: String?) {
        if(!libraryLoaded) return

        folders = folders + Folder(
            name = name,
            parentId = parentId
        )

        saveLibrary()
    }

    fun addFile(file: StudyFile) {
        if(!libraryLoaded) return

        val parentId = file.parentId?.takeIf { id ->
            folders.any { it.id == id } }
        files = files + file.copy(parentId = parentId)

        saveLibrary()
    }

    fun renameFolder(id: String, name: String) {
        if(!libraryLoaded) return

        val newName = name.trim()
        if (newName.isEmpty()) return
        folders = folders.map {
            if (it.id == id) it.copy(name = newName) else it
        }

        saveLibrary()
    }

    fun renameFile(id: String, name: String) {
        if(!libraryLoaded) return

        val newName = name.trim()
        if (newName.isEmpty()) return
        files = files.map {
            if (it.id == id) it.copy(name = newName) else it
        }

        saveLibrary()
    }

    // Finish updating the library even if the screen closes while files are being removed.
    suspend fun deleteFile(id: String): Boolean =
        withContext(NonCancellable) {
            if(!libraryLoaded) return@withContext false

        val deleted = deleteFiles(files.filter {
            it.id == id
        })

            saveLibrary()

            deleted
    }

    suspend fun deleteFolder(id: String): Boolean =
        withContext(NonCancellable) {

            if(!libraryLoaded) return@withContext false

        val folderIds = folderTreeIds(id)
        if (!deleteFiles(files.filter { it.parentId in folderIds })) return@withContext false

        // An import may have finished while the disk operation was in progress.
        val remainingIds = folderTreeIds(id)
        if (files.any { it.parentId in remainingIds }) return@withContext false
        folders = folders.filterNot { it.id in remainingIds }

            saveLibrary()

            true
    }

    fun getFilesInFolder(folderId: String): List<StudyFile> {
        val folderIds = folderTreeIds(folderId)
        val filesByParent = files.groupBy { it.parentId }
        return folderIds.flatMap { filesByParent[it].orEmpty() }
    }

    private fun folderTreeIds(rootId: String): Set<String> {
        val childrenByParent = folders.groupBy { it.parentId }
        val ids = mutableSetOf<String>()
        val pending = ArrayDeque(listOf(rootId))
        while (pending.isNotEmpty()) {
            val id = pending.removeLast()
            if (ids.add(id)) {
                childrenByParent[id].orEmpty().asReversed().forEach { pending.addLast(it.id) }
            }
        }
        return ids
    }

    private suspend fun deleteFiles(targets: List<StudyFile>): Boolean {
        val deletedIds = withContext(Dispatchers.IO) {
            targets.mapNotNull { file ->
                try {
                    Files.deleteIfExists(File(file.filePath).toPath())
                    file.id
                } catch (_: IOException) {
                    null
                } catch (_: SecurityException) {
                    null
                }
            }.toSet()
        }
        files = files.filterNot { it.id in deletedIds }
        return deletedIds.size == targets.size
    }
}
