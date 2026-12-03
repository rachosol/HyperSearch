package com.example.ui

import android.app.Application
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.UserHandle
import android.provider.ContactsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppIconCache
import com.example.data.DeviceSearchRepository
import com.example.data.SearchPreferencesRepository
import com.example.model.AppEntry
import com.example.model.ContactEntry
import com.example.model.FileEntry
import com.example.model.IndexedFolder
import com.example.model.ScoredResult
import com.example.model.SearchCategory
import com.example.model.SystemSettingEntry
import com.example.ui.theme.ThemePreference
import com.example.util.MathEvaluator
import com.example.util.SearchMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SpotlightViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceRepo = DeviceSearchRepository(application)
    private val prefsRepo = SearchPreferencesRepository(application)

    private val _uiState = MutableStateFlow(SpotlightUiState())
    val uiState: StateFlow<SpotlightUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow(SearchCategory.ALL)
    private val indexEpochFlow = MutableStateFlow(0L)

    // Pre-normalized RAM Hot Cache for sub-5ms response on Apps & HyperOS System Options
    private data class HotAppRecord(
        val entry: AppEntry,
        val normalizedLabel: String,
        val initials: String,
        val normalizedPkg: String
    )

    private data class HotSystemRecord(
        val entry: SystemSettingEntry,
        val normalizedTitle: String,
        val initials: String,
        val normalizedSecondaries: List<String>
    )

    private val hotAppsFlow = MutableStateFlow<List<HotAppRecord>>(emptyList())
    @Volatile
    private var hotSystemRecords: List<HotSystemRecord> = emptyList()
    private var lastLocaleTag: String = ""

    private fun buildHotSystemRecords(): List<HotSystemRecord> =
        deviceRepo.getSystemSettingsCatalog().map { setting ->
            HotSystemRecord(
                entry = setting,
                normalizedTitle = SearchMatcher.normalize(setting.title),
                initials = SearchMatcher.extractInitials(setting.title),
                normalizedSecondaries = (setting.keywords + setting.subtitle + setting.categoryTag)
                    .map(SearchMatcher::normalize)
            )
        }

    private val phoneCandidateRegex = Regex("^\\+?[0-9\\s\\-()]{5,18}$")
    private var syncedFolders: Set<String> = emptySet()
    private var contactsObserverRegistered = false
    private var contactSyncDebounceJob: Job? = null
    private var appSyncDebounceJob: Job? = null

    private val launcherApps =
        application.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

    private val launcherAppsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            AppIconCache.evict(packageName)
            scheduleAppSync()
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            scheduleAppSync()
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            AppIconCache.evict(packageName)
            scheduleAppSync()
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) {
            packageNames.forEach(AppIconCache::evict)
            scheduleAppSync()
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) {
            packageNames.forEach(AppIconCache::evict)
            scheduleAppSync()
        }
    }

    private val contactsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            contactSyncDebounceJob?.cancel()
            contactSyncDebounceJob = viewModelScope.launch {
                delay(1500)
                deviceRepo.syncContactsToDb()
                indexEpochFlow.update { it + 1 }
            }
        }
    }

    private data class QueryOutcome(
        val query: String,
        val category: SearchCategory,
        val calcResult: com.example.model.CalcResult?,
        val dialCandidate: String?,
        val apps: List<ScoredResult<AppEntry>>,
        val contacts: List<ScoredResult<ContactEntry>>,
        val files: List<ScoredResult<FileEntry>>,
        val systems: List<ScoredResult<SystemSettingEntry>>,
        val elapsedMs: Long?
    )

    init {
        refreshLocaleIfNeeded()
        _uiState.update {
            it.copy(
                hasContactsPermission = deviceRepo.hasContactsPermission(),
                isDefaultAssistant = checkIsDefaultAssistant()
            )
        }

        registerEventObservers()
        observeRoomStreams()
        observePreferences()
        startQueryPipeline()
        refreshDeviceIndex()
    }

    private fun registerEventObservers() {
        runCatching {
            launcherApps?.registerCallback(launcherAppsCallback, Handler(Looper.getMainLooper()))
        }
        maybeRegisterContactsObserver()
    }

    private fun maybeRegisterContactsObserver() {
        if (!contactsObserverRegistered && deviceRepo.hasContactsPermission()) {
            runCatching {
                getApplication<Application>().contentResolver.registerContentObserver(
                    ContactsContract.Contacts.CONTENT_URI,
                    true,
                    contactsObserver
                )
                contactsObserverRegistered = true
            }
        }
    }

    private fun scheduleAppSync() {
        appSyncDebounceJob?.cancel()
        appSyncDebounceJob = viewModelScope.launch {
            delay(400)
            deviceRepo.syncInstalledAppsToDb()
            indexEpochFlow.update { it + 1 }
        }
    }

    private fun observeRoomStreams() {
        viewModelScope.launch {
            deviceRepo.observeApps().collectLatest { entities ->
                val hotRecords = entities.map { entity ->
                    HotAppRecord(
                        entry = AppEntry(label = entity.label, packageName = entity.packageName),
                        normalizedLabel = entity.normalizedLabel,
                        initials = entity.initials,
                        normalizedPkg = entity.packageName.lowercase()
                    )
                }
                hotAppsFlow.value = hotRecords
                _uiState.update {
                    it.copy(
                        totalInstalledApps = hotRecords.size
                    )
                }
            }
        }

        viewModelScope.launch {
            deviceRepo.observeContactCount().collectLatest { count ->
                _uiState.update { it.copy(totalContacts = count) }
            }
        }

        viewModelScope.launch {
            deviceRepo.observeFileCount().collectLatest { count ->
                _uiState.update { it.copy(totalIndexedFiles = count) }
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            combine(
                prefsRepo.prefsFlow,
                deviceRepo.observeFolderCounts()
            ) { prefs, folderCounts ->
                prefs to folderCounts
            }.collectLatest { (prefs, folderCounts) ->
                val countMap = folderCounts.associateBy { it.treeUri }
                val defaultFolderLabel = getApplication<Application>().getString(R.string.default_folder_short)
                val safFolders = prefs.folderUris.map { uriStr ->
                    val stats = countMap[uriStr]
                    IndexedFolder(
                        uriString = uriStr,
                        displayName = stats?.treeDisplayName ?: Uri.parse(uriStr).lastPathSegment.orEmpty().ifBlank { defaultFolderLabel },
                        fileCount = stats?.fileCount ?: 0
                    )
                }
                val manualStats = countMap[DeviceSearchRepository.MANUAL_FILES_TREE_URI]
                val folders = if (manualStats != null && manualStats.fileCount > 0) {
                    safFolders + IndexedFolder(
                        uriString = DeviceSearchRepository.MANUAL_FILES_TREE_URI,
                        displayName = manualStats.treeDisplayName,
                        fileCount = manualStats.fileCount
                    )
                } else {
                    safFolders
                }

                _uiState.update {
                    it.copy(
                        recentQueries = prefs.recentQueries,
                        themePreference = prefs.themePreference,
                        autoFocusKeyboard = prefs.autoFocusKeyboard,
                        isPrefsLoaded = true,
                        indexedFolders = folders
                    )
                }

                // Delta sync only newly added or unlinked SAF folders
                val currentSet = prefs.folderUris.toSet()
                val removed = syncedFolders - currentSet
                val added = currentSet - syncedFolders
                if (removed.isNotEmpty() || added.isNotEmpty()) {
                    syncedFolders = currentSet
                    deviceRepo.pruneUnlinkedTrees(prefs.folderUris)
                    for (uriStr in added) {
                        deviceRepo.syncSafFolderToDb(Uri.parse(uriStr))
                    }
                    indexEpochFlow.update { it + 1 }
                }
            }
        }
    }

    private fun startQueryPipeline() {
        viewModelScope.launch {
            combine(
                queryFlow,
                categoryFlow,
                hotAppsFlow,
                indexEpochFlow
            ) { q, cat, apps, _ ->
                Triple(q, cat, apps)
            }.flatMapLatest { (rawInput, category, hotApps) ->
                flow {
                    val trimmed = rawInput.trim()
                    if (trimmed.isEmpty()) {
                        val appsPreview = if (category == SearchCategory.APPS) {
                            hotApps.map { ScoredResult(it.entry, 100) }
                        } else emptyList()
                        val contactsPreview = if (category == SearchCategory.CONTACTS) {
                            deviceRepo.getTopContacts().map { ScoredResult(it, 100) }
                        } else emptyList()
                        val filesPreview = if (category == SearchCategory.FILES) {
                            deviceRepo.getRecentFiles().map { ScoredResult(it, 100) }
                        } else emptyList()
                        val systemPreview = if (category == SearchCategory.SYSTEM) {
                            hotSystemRecords.map { ScoredResult(it.entry, 100) }
                        } else emptyList()

                        emit(
                            QueryOutcome(
                                query = rawInput,
                                category = category,
                                calcResult = null,
                                dialCandidate = null,
                                apps = appsPreview,
                                contacts = contactsPreview,
                                files = filesPreview,
                                systems = systemPreview,
                                elapsedMs = null
                            )
                        )
                        return@flow
                    }

                    val startNs = SystemClock.elapsedRealtimeNanos()
                    val normQuery = SearchMatcher.normalize(trimmed)
                    val queryTokens = normQuery.split(' ').filter { it.isNotBlank() }

                    val outcome = coroutineScope {
                        val appsDeferred = async(Dispatchers.Default) {
                            if (category == SearchCategory.ALL || category == SearchCategory.APPS) {
                                hotApps.mapNotNull { rec ->
                                    val score = SearchMatcher.scorePreNormalized(
                                        normalizedQuery = normQuery,
                                        queryTokens = queryTokens,
                                        normalizedPrimary = rec.normalizedLabel,
                                        initials = rec.initials,
                                        normalizedSecondaries = listOf(rec.normalizedPkg)
                                    )
                                    if (score > 0) ScoredResult(rec.entry, score) else null
                                }.sortedByDescending { it.score }.take(30)
                            } else emptyList()
                        }

                        val systemDeferred = async(Dispatchers.Default) {
                            if (category == SearchCategory.ALL || category == SearchCategory.SYSTEM) {
                                hotSystemRecords.mapNotNull { rec ->
                                    val score = SearchMatcher.scorePreNormalized(
                                        normalizedQuery = normQuery,
                                        queryTokens = queryTokens,
                                        normalizedPrimary = rec.normalizedTitle,
                                        initials = rec.initials,
                                        normalizedSecondaries = rec.normalizedSecondaries
                                    )
                                    if (score > 0) ScoredResult(rec.entry, score) else null
                                }.sortedByDescending { it.score }.take(25)
                            } else emptyList()
                        }

                        val contactsDeferred = async(Dispatchers.IO) {
                            if (category == SearchCategory.ALL || category == SearchCategory.CONTACTS) {
                                deviceRepo.searchContactsFts(trimmed, normQuery, queryTokens)
                            } else emptyList()
                        }

                        val filesDeferred = async(Dispatchers.IO) {
                            if (category == SearchCategory.ALL || category == SearchCategory.FILES) {
                                deviceRepo.searchFilesFts(trimmed, normQuery, queryTokens)
                            } else emptyList()
                        }

                        val calc = if (category == SearchCategory.ALL) {
                            MathEvaluator.evaluate(trimmed)
                        } else null
                        val dial = if (
                            category == SearchCategory.ALL &&
                            calc == null &&
                            phoneCandidateRegex.matches(trimmed) &&
                            trimmed.count { it.isDigit() } >= 5
                        ) {
                            trimmed
                        } else null

                        val appsRes = appsDeferred.await()
                        val sysRes = systemDeferred.await()
                        val contactsRes = contactsDeferred.await()
                        val filesRes = filesDeferred.await()
                        val elapsed = ((SystemClock.elapsedRealtimeNanos() - startNs) / 1_000_000L)
                            .coerceAtLeast(1L)

                        QueryOutcome(
                            query = rawInput,
                            category = category,
                            calcResult = calc,
                            dialCandidate = dial,
                            apps = appsRes,
                            contacts = contactsRes,
                            files = filesRes,
                            systems = sysRes,
                            elapsedMs = elapsed
                        )
                    }
                    emit(outcome)
                }.flowOn(Dispatchers.Default)
            }.collectLatest { outcome ->
                _uiState.update {
                    it.copy(
                        calcResult = outcome.calcResult,
                        dialCandidate = outcome.dialCandidate,
                        appResults = outcome.apps,
                        contactResults = outcome.contacts,
                        fileResults = outcome.files,
                        systemResults = outcome.systems,
                        lastSearchTimeMs = outcome.elapsedMs
                    )
                }
            }
        }
    }

    fun refreshDeviceIndex() {
        viewModelScope.launch {
            _uiState.update { it.copy(isIndexing = true) }
            coroutineScope {
                val appsJob = async { deviceRepo.syncInstalledAppsToDb() }
                val contactsJob = async { deviceRepo.syncContactsToDb() }
                val foldersJob = async {
                    for (uriStr in syncedFolders) {
                        deviceRepo.syncSafFolderToDb(Uri.parse(uriStr))
                    }
                }
                appsJob.await()
                contactsJob.await()
                foldersJob.await()
            }
            _uiState.update {
                it.copy(
                    isIndexing = false,
                    hasContactsPermission = deviceRepo.hasContactsPermission()
                )
            }
            indexEpochFlow.update { it + 1 }
        }
    }

    fun onContactsPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            if (granted) {
                maybeRegisterContactsObserver()
                deviceRepo.syncContactsToDb()
            } else {
                deviceRepo.syncContactsToDb()
            }
            _uiState.update { it.copy(hasContactsPermission = granted) }
            indexEpochFlow.update { it + 1 }
        }
    }

    fun onSafFolderPicked(uri: Uri) {
        val context = getApplication<Application>()
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Best-effort persistable grant
        }
        viewModelScope.launch {
            prefsRepo.addFolderUri(uri.toString())
        }
    }

    fun onMultipleFilesPicked(uris: List<Uri>, onIndexed: (Int) -> Unit = {}) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val count = deviceRepo.indexPickedFilesToDb(uris)
            indexEpochFlow.update { it + 1 }
            onIndexed(count)
        }
    }

    fun removeSafFolder(uriString: String) {
        val context = getApplication<Application>()
        try {
            context.contentResolver.releasePersistableUriPermission(
                Uri.parse(uriString),
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
            // Ignore if already released
        }
        viewModelScope.launch {
            prefsRepo.removeFolderUri(uriString)
            deviceRepo.removeSafFolderFromDb(uriString)
            indexEpochFlow.update { it + 1 }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        queryFlow.value = newQuery
    }

    fun clearQuery() {
        _uiState.update { it.copy(query = "") }
        queryFlow.value = ""
    }

    fun onCategorySelected(category: SearchCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
        categoryFlow.value = category
    }

    fun applyRecentQuery(recent: String) {
        _uiState.update { it.copy(query = recent) }
        queryFlow.value = recent
    }

    fun recordSearchInteraction() {
        val current = _uiState.value.query.trim()
        if (current.length >= 2) {
            viewModelScope.launch {
                prefsRepo.addRecentQuery(current)
            }
        }
    }

    fun removeRecentQuery(query: String) {
        viewModelScope.launch {
            prefsRepo.removeRecentQuery(query)
        }
    }

    fun clearRecentQueries() {
        viewModelScope.launch {
            prefsRepo.clearRecentQueries()
        }
    }

    fun setSettingsSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isSettingsSheetOpen = open) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            prefsRepo.setThemePreference(theme)
        }
    }

    fun setAutoFocusKeyboard(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoFocusKeyboard(enabled)
        }
    }

    fun refreshAssistantStatus() {
        _uiState.update { it.copy(isDefaultAssistant = checkIsDefaultAssistant()) }
    }

    fun refreshLocaleIfNeeded() {
        val currentTag = java.util.Locale.getDefault().toLanguageTag()
        if (currentTag == lastLocaleTag && hotSystemRecords.isNotEmpty()) return
        lastLocaleTag = currentTag
        val records = buildHotSystemRecords()
        hotSystemRecords = records
        _uiState.update {
            it.copy(
                featuredSystemSettings = records
                    .map { r -> r.entry }
                    .filter { s -> s.isHyperOsFeatured }
            )
        }
        indexEpochFlow.update { it + 1 }
    }

    private fun checkIsDefaultAssistant(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val rm = getApplication<Application>().getSystemService(RoleManager::class.java) ?: return false
        return runCatching {
            rm.isRoleAvailable(RoleManager.ROLE_ASSISTANT) && rm.isRoleHeld(RoleManager.ROLE_ASSISTANT)
        }.getOrDefault(false)
    }

    override fun onCleared() {
        super.onCleared()
        runCatching {
            launcherApps?.unregisterCallback(launcherAppsCallback)
        }
        if (contactsObserverRegistered) {
            runCatching {
                getApplication<Application>().contentResolver.unregisterContentObserver(contactsObserver)
            }
            contactsObserverRegistered = false
        }
    }
}
