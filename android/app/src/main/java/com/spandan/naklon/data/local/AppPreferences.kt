package com.spandan.naklon.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "naklon_prefs")

data class UserPrefs(
    val localOnlyMode: Boolean = false,
    val userEmail: String? = null,
    val userName: String? = null,
    val lastSyncAt: Long = 0L,
    val driveFolderId: String? = null
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val LOCAL_ONLY = booleanPreferencesKey("local_only_mode")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val LAST_SYNC_AT = longPreferencesKey("last_sync_at")
        val DRIVE_FOLDER_ID = stringPreferencesKey("drive_folder_id")
    }

    val prefs: Flow<UserPrefs> = context.dataStore.data.map { data ->
        UserPrefs(
            localOnlyMode = data[Keys.LOCAL_ONLY] ?: false,
            userEmail = data[Keys.USER_EMAIL],
            userName = data[Keys.USER_NAME],
            lastSyncAt = data[Keys.LAST_SYNC_AT] ?: 0L,
            driveFolderId = data[Keys.DRIVE_FOLDER_ID]
        )
    }

    suspend fun setLocalOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOCAL_ONLY] = enabled }
    }

    suspend fun setSignedInUser(email: String, fullName: String?) {
        context.dataStore.edit {
            it[Keys.LOCAL_ONLY] = false
            it[Keys.USER_EMAIL] = email
            if (fullName != null) it[Keys.USER_NAME] = fullName
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit {
            it.remove(Keys.USER_EMAIL)
            it.remove(Keys.USER_NAME)
            it.remove(Keys.DRIVE_FOLDER_ID)
        }
    }

    suspend fun setLastSync(timestamp: Long, folderId: String? = null) {
        context.dataStore.edit {
            it[Keys.LAST_SYNC_AT] = timestamp
            if (folderId != null) it[Keys.DRIVE_FOLDER_ID] = folderId
        }
    }
}
