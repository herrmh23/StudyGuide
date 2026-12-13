package com.example.studyguide.data

import android.content.Context
import android.util.AtomicFile
import com.example.studyguide.models.dataStorage.LibraryData
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException

class LibraryRepository(context: Context) {

    private val gson = Gson()

    private val libraryFile = AtomicFile(
        File(context.filesDir, "library.json")
    )

    suspend fun loadLibrary(): LibraryData =
        withContext(Dispatchers.IO) {

            val json = try {
                libraryFile.openRead().bufferedReader().use {
                    it.readText()
                }
            } catch (e: FileNotFoundException) {
                return@withContext LibraryData()
            }

            val library = gson.fromJson(
                json,
                LibraryData::class.java
            ) ?: throw IllegalStateException("Invalid library data")

            require(library.folders != null)
            require(library.files != null)

            library
        }

    suspend fun saveLibrary(library: LibraryData) =
        withContext(Dispatchers.IO) {

            val json = gson.toJson(library)
            val outputStream = libraryFile.startWrite()

            try {
                outputStream.write(json.toByteArray(Charsets.UTF_8))
                libraryFile.finishWrite(outputStream)
            } catch (e: Exception) {
                libraryFile.failWrite(outputStream)
                throw e
            }
        }
}