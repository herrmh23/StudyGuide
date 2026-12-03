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

class LibraryViewModel : ViewModel() {

    var folders by mutableStateOf<List<Folder>>(emptyList())
        private set //allows other screens to read info but not modify

    var files by mutableStateOf<List<StudyFile>>(emptyList())
        private set

    fun addFolder(name: String, parentId: String?) {
        folders = folders + Folder(
            name = name,
            parentId = parentId
        )
    }

    fun addFile(file: StudyFile) {
        val parentId = file.parentId?.takeIf { id -> folders.any { it.id == id } }
        files = files + file.copy(parentId = parentId)
    }

    fun renameFolder(id: String, name: String) {
        val newName = name.trim()
        if (newName.isEmpty()) return
        folders = folders.map { if (it.id == id) it.copy(name = newName) else it }
    }

    fun renameFile(id: String, name: String) {
        val newName = name.trim()
        if (newName.isEmpty()) return
        files = files.map { if (it.id == id) it.copy(name = newName) else it }
    }

    // Finish updating the library even if the screen closes while files are being removed.
    suspend fun deleteFile(id: String): Boolean = withContext(NonCancellable) {
        deleteFiles(files.filter { it.id == id })
    }

    suspend fun deleteFolder(id: String): Boolean = withContext(NonCancellable) {
        val folderIds = folderTreeIds(id)
        if (!deleteFiles(files.filter { it.parentId in folderIds })) return@withContext false

        // An import may have finished while the disk operation was in progress.
        val remainingIds = folderTreeIds(id)
        if (files.any { it.parentId in remainingIds }) return@withContext false
        folders = folders.filterNot { it.id in remainingIds }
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
