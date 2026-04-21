package ru.istu.lab5flightsearch

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val USER_PREFERENCES_NAME = "user_preferences"
private val LAST_SEARCH_CODE = stringPreferencesKey("last_search_code")

private val Context.dataStore by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

class UserPreferencesRepository(private val context: Context) {

    val lastSearchCode: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[LAST_SEARCH_CODE] ?: ""
        }

    suspend fun saveLastSearchCode(code: String) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SEARCH_CODE] = code
        }
    }

    suspend fun clearLastSearchCode() {
        context.dataStore.edit { preferences ->
            preferences.remove(LAST_SEARCH_CODE)
        }
    }
}