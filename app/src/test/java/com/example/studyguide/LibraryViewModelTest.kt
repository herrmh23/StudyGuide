package com.example.studyguide

import com.example.studyguide.models.StudyFile
import com.example.studyguide.viewModels.LibraryViewModel
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LibraryViewModelTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val library = LibraryViewModel()

    @Test
    fun renamePreservesFolderContentsAndFileStoragePath() {
        library.addFolder("Course", null)
        val folder = library.folders.single()
        val storedCopy = temporaryFolder.newFile()
        val file = addFile(storedCopy, folder.id)

        library.renameFolder(folder.id, "  Math  ")
        library.renameFile(file.id, "  Notes.pdf  ")
        library.renameFile(file.id, " ")

        assertEquals(folder.copy(name = "Math"), library.folders.single())
        assertEquals(file.copy(name = "Notes.pdf"), library.getFilesInFolder(folder.id).single())
        assertTrue(storedCopy.exists())
    }

    @Test
    fun deleteFolderRemovesNestedItemsAndKeepsUnrelatedFiles() = runBlocking {
        library.addFolder("Course", null)
        val course = library.folders.single()
        library.addFolder("Week 1", course.id)
        val week = library.folders.last()
        val nestedCopy = temporaryFolder.newFile()
        val unrelatedCopy = temporaryFolder.newFile()
        addFile(nestedCopy, week.id)
        val unrelated = addFile(unrelatedCopy, null)

        assertTrue(library.deleteFolder(course.id))

        assertTrue(library.folders.isEmpty())
        assertEquals(listOf(unrelated), library.files)
        assertFalse(nestedCopy.exists())
        assertTrue(unrelatedCopy.exists())
        assertTrue(library.deleteFile(unrelated.id))
        assertTrue(library.files.isEmpty())
        assertFalse(unrelatedCopy.exists())
    }

    @Test
    fun failedFolderDeleteKeepsFailedItemsAndAllowsRetry() = runBlocking {
        library.addFolder("Course", null)
        val course = library.folders.single()
        val removable = temporaryFolder.newFile()
        val blocked = temporaryFolder.newFolder()
        val child = File(blocked, "child").apply { writeText("contents") }
        addFile(removable, course.id)
        val blockedFile = addFile(blocked, course.id)

        assertFalse(library.deleteFolder(course.id))
        assertEquals(listOf(course), library.folders)
        assertEquals(listOf(blockedFile), library.files)
        assertFalse(removable.exists())

        assertTrue(child.delete())
        assertTrue(library.deleteFolder(course.id))
        assertTrue(library.folders.isEmpty())
        assertTrue(library.files.isEmpty())
    }

    private fun addFile(storedCopy: File, parentId: String?): StudyFile {
        val file = StudyFile(
            name = "Original.pdf",
            parentId = parentId,
            filePath = storedCopy.absolutePath,
            mimeType = "application/pdf"
        )
        library.addFile(file)
        return file
    }
}
