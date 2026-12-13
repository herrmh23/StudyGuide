package com.example.studyguide.models.dataStorage

import com.example.studyguide.models.Folder
import com.example.studyguide.models.StudyFile

data class LibraryData(
    val folders: List<Folder> = emptyList(),
    val files: List<StudyFile> = emptyList()
)