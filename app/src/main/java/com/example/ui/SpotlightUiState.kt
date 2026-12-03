package com.example.ui

import com.example.model.AppEntry
import com.example.model.CalcResult
import com.example.model.ContactEntry
import com.example.model.FileEntry
import com.example.model.IndexedFolder
import com.example.model.ScoredResult
import com.example.model.SearchCategory
import com.example.model.SystemSettingEntry
import com.example.ui.theme.ThemePreference

data class SpotlightUiState(
    val query: String = "",
    val selectedCategory: SearchCategory = SearchCategory.ALL,
    val isIndexing: Boolean = true,
    val hasContactsPermission: Boolean = false,
    val indexedFolders: List<IndexedFolder> = emptyList(),
    val totalIndexedFiles: Int = 0,
    val totalInstalledApps: Int = 0,
    val totalContacts: Int = 0,
    val recentQueries: List<String> = emptyList(),
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val autoFocusKeyboard: Boolean = true,
    val suggestedApps: List<AppEntry> = emptyList(),
    val featuredSystemSettings: List<SystemSettingEntry> = emptyList(),
    val calcResult: CalcResult? = null,
    val dialCandidate: String? = null,
    val appResults: List<ScoredResult<AppEntry>> = emptyList(),
    val contactResults: List<ScoredResult<ContactEntry>> = emptyList(),
    val fileResults: List<ScoredResult<FileEntry>> = emptyList(),
    val systemResults: List<ScoredResult<SystemSettingEntry>> = emptyList(),
    val lastSearchTimeMs: Long? = null,
    val isDefaultAssistant: Boolean = false,
    val isSettingsSheetOpen: Boolean = false
) {
    val isQueryEmpty: Boolean get() = query.trim().isEmpty()
    val totalMatches: Int
        get() = appResults.size + contactResults.size + fileResults.size + systemResults.size +
            (if (calcResult != null) 1 else 0) + (if (dialCandidate != null) 1 else 0)
}
