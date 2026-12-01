package com.example.studyguide.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.studyguide.models.Folder
import com.example.studyguide.models.StudyFile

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
        files = files + file
    }




}