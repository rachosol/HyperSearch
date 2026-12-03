package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.searchDataStore: DataStore<Preferences> by preferencesDataStore(name = "lupaos_prefs")

data class PersistedPrefs(
    val recentQueries: List<String> = emptyList(),
    val folderUris: List<String> = emptyList(),
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val autoFocusKeyboard: Boolean = true
)

class SearchPreferencesRepository(private val context: Context) {

    private object Keys {
        val RECENT_QUERIES = stringPreferencesKey("recent_queries_csv")
        val FOLDER_URIS = stringPreferencesKey("saf_folder_uris")
        val THEME_PREF = stringPreferencesKey("theme_preference")
        val AUTO_FOCUS = booleanPreferencesKey("auto_focus_keyboard")
    }

    private companion object {
        const val DELIM = "\u001F"
        const val MAX_RECENTS = 10
    }

    val prefsFlow: Flow<PersistedPrefs> = context.searchDataStore.data.map { prefs ->
        val recents = prefs[Keys.RECENT_QUERIES]
            ?.split(DELIM)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val folders = prefs[Keys.FOLDER_URIS]
            ?.split(DELIM)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val theme = prefs[Keys.THEME_PREF]?.let { raw ->
            runCatching { ThemePreference.valueOf(raw) }.getOrDefault(ThemePreference.SYSTEM)
        } ?: ThemePreference.SYSTEM
        val autoFocus = prefs[Keys.AUTO_FOCUS] ?: true

        PersistedPrefs(
            recentQueries = recents,
            folderUris = folders,
            themePreference = theme,
            autoFocusKeyboard = autoFocus
        )
    }

    suspend fun addRecentQuery(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        context.searchDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_QUERIES]
                ?.split(DELIM)
                ?.filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
                ?: emptyList()
            val updated = (listOf(clean) + current).take(MAX_RECENTS)
            prefs[Keys.RECENT_QUERIES] = updated.joinToString(DELIM)
        }
    }

    suspend fun removeRecentQuery(query: String) {
        context.searchDataStore.edit { prefs ->
            val updated = prefs[Keys.RECENT_QUERIES]
                ?.split(DELIM)
                ?.filter { it.isNotBlank() && it != query }
                ?: emptyList()
            prefs[Keys.RECENT_QUERIES] = updated.joinToString(DELIM)
        }
    }

    suspend fun clearRecentQueries() {
        context.searchDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_QUERIES)
        }
    }

    suspend fun addFolderUri(uriString: String) {
        context.searchDataStore.edit { prefs ->
            val current = prefs[Keys.FOLDER_URIS]
                ?.split(DELIM)
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            if (!current.contains(uriString)) {
                prefs[Keys.FOLDER_URIS] = (current + uriString).joinToString(DELIM)
            }
        }
    }

    suspend fun removeFolderUri(uriString: String) {
        context.searchDataStore.edit { prefs ->
            val updated = prefs[Keys.FOLDER_URIS]
                ?.split(DELIM)
                ?.filter { it.isNotBlank() && it != uriString }
                ?: emptyList()
            prefs[Keys.FOLDER_URIS] = updated.joinToString(DELIM)
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.searchDataStore.edit { prefs ->
            prefs[Keys.THEME_PREF] = theme.name
        }
    }

    suspend fun setAutoFocusKeyboard(enabled: Boolean) {
        context.searchDataStore.edit { prefs ->
            prefs[Keys.AUTO_FOCUS] = enabled
        }
    }
}
