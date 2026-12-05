package com.example.studyguide.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyguide.data.UserProfileRepository
import com.example.studyguide.models.UserProfile
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserProfileRepository(application)

    val savedProfile: StateFlow<Result<UserProfile>?> = repository.profile
        .map { Result.success(it) }
        .catch { error ->
            if (error is IOException) emit(Result.failure(error)) else throw error
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    suspend fun saveProfile(profile: UserProfile) {
        repository.save(profile)
    }
}
