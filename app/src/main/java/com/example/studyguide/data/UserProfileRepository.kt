package com.example.studyguide.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.studyguide.models.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userProfileDataStore by preferencesDataStore(name = "user_profile")

class UserProfileRepository(context: Context) {
    private val dataStore = context.applicationContext.userProfileDataStore

    val profile: Flow<UserProfile> = dataStore.data.map { preferences ->
        UserProfile(
            name = preferences[NAME].orEmpty(),
            email = preferences[EMAIL].orEmpty()
        )
    }

    suspend fun save(profile: UserProfile) {
        dataStore.edit { preferences ->
            preferences[NAME] = profile.name
            if (profile.email.isEmpty()) {
                preferences.remove(EMAIL)
            } else {
                preferences[EMAIL] = profile.email
            }
        }
    }

    private companion object {
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
    }
}
