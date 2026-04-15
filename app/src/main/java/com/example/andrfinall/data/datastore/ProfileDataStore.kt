package com.example.andrfinall.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

class ProfileDataStore(private val context: Context) {

    companion object {
        private val FULL_NAME_KEY = stringPreferencesKey("full_name")
        private val RESUME_URL_KEY = stringPreferencesKey("resume_url")
        private val PHOTO_URI_KEY = stringPreferencesKey("photo_uri")
        private val JOB_TITLE_KEY = stringPreferencesKey("job_title")
        private val FAVORITE_TIME_KEY = stringPreferencesKey("favorite_time")
    }

    val profileFlow: Flow<Profile> = context.dataStore.data.map { preferences ->
        Profile(
            fullName = preferences[FULL_NAME_KEY] ?: "",
            resumeUrl = preferences[RESUME_URL_KEY] ?: "",
            photoUri = preferences[PHOTO_URI_KEY],
            jobTitle = preferences[JOB_TITLE_KEY] ?: "",
            favoriteTime = preferences[FAVORITE_TIME_KEY] ?: ""
        )
    }

    suspend fun updateProfile(profile: Profile) {
        context.dataStore.edit { preferences ->
            preferences[FULL_NAME_KEY] = profile.fullName
            preferences[RESUME_URL_KEY] = profile.resumeUrl
            if (profile.photoUri != null) {
                preferences[PHOTO_URI_KEY] = profile.photoUri
            } else {
                preferences.remove(PHOTO_URI_KEY)
            }
            preferences[JOB_TITLE_KEY] = profile.jobTitle
            preferences[FAVORITE_TIME_KEY] = profile.favoriteTime
        }
    }
}

data class Profile(
    val fullName: String = "",
    val resumeUrl: String = "",
    val photoUri: String? = null,
    val jobTitle: String = "",
    val favoriteTime: String = ""
)