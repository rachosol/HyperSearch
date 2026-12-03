package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.ContactEntry
import com.example.model.FileEntry
import com.example.model.SearchCategory
import com.example.model.SystemSettingEntry
import com.example.ui.components.AppResultRow
import com.example.ui.components.CalculatorResultCard
import com.example.ui.components.CategoryFilterRow
import com.example.ui.components.ContactResultRow
import com.example.ui.components.DialNumberCard
import com.example.ui.components.FileResultRow
import com.example.ui.components.HyperOsShortcutTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourcesAndHyperOsSheet
import com.example.ui.components.SpotlightSearchBar
import com.example.ui.components.SystemSettingRow
import com.example.ui.components.WebSearchFallbackCard
import com.example.ui.theme.AccentApps
import com.example.ui.theme.AccentCalc
import com.example.ui.theme.AccentContacts
import com.example.ui.theme.AccentFiles
import com.example.ui.theme.AccentSystem
import com.example.ui.theme.LocalCrossWindowBlurEnabled
import com.example.ui.theme.LocalDarkTheme
import com.example.ui.theme.ThemePreference
import com.example.ui.theme.frostedBorderStroke
import com.example.ui.theme.frostedSurfaceColor
import androidx.compose.ui.focus.FocusRequester

@Composable
fun SpotlightScreen(
    uiState: SpotlightUiState,
    voiceAvailable: Boolean,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onCategorySelected: (SearchCategory) -> Unit,
    onVoiceSearchClick: () -> Unit,
    onApplyRecentQuery: (String) -> Unit,
    onRemoveRecentQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onViewContact: (ContactEntry) -> Unit,
    onDialNumber: (String) -> Unit,
    onSmsNumber: (String) -> Unit,
    onOpenFile: (FileEntry) -> Unit,
    onOpenSystemSetting: (SystemSettingEntry) -> Unit,
    onCopyCalcResult: (String) -> Unit,
    onSearchWeb: (String) -> Unit,
    onRequestContactsPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onConfigureAssistantClick: () -> Unit,
    onLinkFolderClick: () -> Unit,
    onPickSingleFileClick: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onSetSettingsSheetOpen: (Boolean) -> Unit,
    onThemeSelected: (ThemePreference) -> Unit,
    onAutoFocusChanged: (Boolean) -> Unit,
    onRefreshIndex: () -> Unit,
    onDismissSpotlight: () -> Unit,
    onSearchSubmit: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var hasAppliedInitialAutoFocus by remember { mutableStateOf(false) }
    val primaryGlow = MaterialTheme.colorScheme.primary
    val secondaryGlow = MaterialTheme.colorScheme.secondary
    val blurEnabled = LocalCrossWindowBlurEnabled.current
    val darkTheme = LocalDarkTheme.current
    val scrimAlpha by animateFloatAsState(
        targetValue = when {
            blurEnabled && darkTheme -> 0.44f
            blurEnabled -> 0.48f
            darkTheme -> 0.78f
            else -> 0.82f
        },
        label = "spotlight_scrim_alpha"
    )

    LaunchedEffect(uiState.isPrefsLoaded) {
        if (uiState.isPrefsLoaded && !hasAppliedInitialAutoFocus) {
            hasAppliedInitialAutoFocus = true
            if (uiState.autoFocusKeyboard) {
                runCatching { focusRequester.requestFocus() }
                keyboardController?.show()
            } else {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
            }
        }
    }

    val counts = remember(
        uiState.appResults,
        uiState.contactResults,
        uiState.fileResults,
        uiState.systemResults,
        uiState.totalMatches
    ) {
        mapOf(
            SearchCategory.ALL to uiState.totalMatches,
            SearchCategory.APPS to uiState.appResults.size,
            SearchCategory.CONTACTS to uiState.contactResults.size,
            SearchCategory.FILES to uiState.fileResults.size,
            SearchCategory.SYSTEM to uiState.systemResults.size
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = scrimAlpha))
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryGlow.copy(alpha = if (blurEnabled) 0.14f else 0.16f),
                                secondaryGlow.copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                }
                .pointerInput(onDismissSpotlight) {
                    detectTapGestures { onDismissSpotlight() }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
                    .statusBarsPadding()
                    .imePadding()
            ) {
                // Top Brand & Index Status Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val subtitleText = if (!uiState.isQueryEmpty && uiState.lastSearchTimeMs != null) {
                            "${uiState.totalMatches} resultados en ${uiState.lastSearchTimeMs} ms"
                        } else {
                            "${uiState.totalInstalledApps} apps · ${uiState.totalContacts} contactos · ${uiState.totalIndexedFiles} archivos"
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRefreshIndex,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("refresh_index_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar índice del dispositivo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismissSpotlight,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_spotlight_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_spotlight),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Floating Spotlight Search Bar
                SpotlightSearchBar(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    onClear = onClearQuery,
                    onSearchSubmit = onSearchSubmit,
                    onVoiceSearchClick = onVoiceSearchClick,
                    onOpenSettingsClick = { onSetSettingsSheetOpen(true) },
                    focusRequester = focusRequester,
                    voiceAvailable = voiceAvailable,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Chips
                CategoryFilterRow(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = onCategorySelected,
                    counts = counts,
                    isQueryEmpty = uiState.isQueryEmpty,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                AnimatedVisibility(
                    visible = uiState.isIndexing,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                            .height(2.dp)
                    )
                }

                // Main Scrollable Content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.isQueryEmpty && uiState.selectedCategory == SearchCategory.ALL) {
                        // ZERO-QUERY HUB ("Centro de Acceso Rápido")
                        if (uiState.recentQueries.isNotEmpty()) {
                            item(key = "recents_header") {
                                SectionHeader(
                                    title = "Búsquedas recientes",
                                    accentColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            item(key = "recents_row") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.recentQueries.forEach { recent ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = frostedSurfaceColor(elevated = false),
                                            border = frostedBorderStroke(),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onApplyRecentQuery(recent) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(
                                                    start = 10.dp,
                                                    end = 4.dp,
                                                    top = 4.dp,
                                                    bottom = 4.dp
                                                ),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.History,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = recent,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                IconButton(
                                                    onClick = { onRemoveRecentQuery(recent) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = stringResource(R.string.cd_remove_recent),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // HyperOS Bento Shortcuts
                        item(key = "hyperos_shortcuts_header") {
                            SectionHeader(
                                title = "Atajos rápidos HyperOS",
                                accentColor = AccentSystem
                            )
                        }
                        val shortcutPairs = uiState.featuredSystemSettings.chunked(2)
                        items(shortcutPairs, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { setting ->
                                    HyperOsShortcutTile(
                                        entry = setting,
                                        onClick = { onOpenSystemSetting(setting) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Sources Onboarding Cards when Contacts or Folders are not yet linked
                        if (!uiState.hasContactsPermission || uiState.indexedFolders.isEmpty()) {
                            item(key = "sources_setup_header") {
                                SectionHeader(
                                    title = "Ampliar fuentes locales",
                                    accentColor = AccentFiles
                                )
                            }
                        }
                        if (!uiState.hasContactsPermission) {
                            item(key = "setup_contacts_card") {
                                SourcePromptCard(
                                    icon = Icons.Rounded.Contacts,
                                    accent = AccentContacts,
                                    title = "Buscar en tus contactos",
                                    description = "Concede acceso a Contactos para llamar o escribir directamente desde la lupa.",
                                    buttonLabel = "Permitir",
                                    onClick = onRequestContactsPermission,
                                    testTag = "enable_contacts_card_btn"
                                )
                            }
                        }
                        if (uiState.indexedFolders.isEmpty()) {
                            item(key = "setup_files_card") {
                                FilesSourcePromptCard(
                                    onPickFiles = onPickSingleFileClick,
                                    onLinkFolder = onLinkFolderClick,
                                    testTagPrimary = "pick_files_card_btn",
                                    testTagSecondary = "link_folder_card_btn"
                                )
                            }
                        }
                    } else {
                        // ACTIVE SEARCH OR CATEGORY BROWSE MODE
                        // Prompt banners if browsing Contacts or Files without sources
                        if (uiState.selectedCategory == SearchCategory.CONTACTS && !uiState.hasContactsPermission) {
                            item(key = "contacts_permission_banner") {
                                SourcePromptCard(
                                    icon = Icons.Rounded.Contacts,
                                    accent = AccentContacts,
                                    title = "Acceso a contactos desactivado",
                                    description = "Activa el permiso de contactos para buscar personas, llamar o enviar SMS.",
                                    buttonLabel = "Conceder",
                                    onClick = onRequestContactsPermission,
                                    testTag = "contacts_tab_grant_btn"
                                )
                            }
                        }

                        if (uiState.selectedCategory == SearchCategory.FILES && uiState.indexedFolders.isEmpty()) {
                            item(key = "files_folder_banner") {
                                FilesSourcePromptCard(
                                    onPickFiles = onPickSingleFileClick,
                                    onLinkFolder = onLinkFolderClick,
                                    testTagPrimary = "files_tab_pick_btn",
                                    testTagSecondary = "files_tab_link_btn"
                                )
                            }
                        }

                        if (uiState.calcResult != null) {
                            item(key = "calc_header") {
                                SectionHeader(
                                    title = "Cálculo instantáneo",
                                    accentColor = AccentCalc
                                )
                            }
                            item(key = "calc_card") {
                                CalculatorResultCard(
                                    calcResult = uiState.calcResult,
                                    onCopyResult = onCopyCalcResult
                                )
                            }
                        }

                        if (uiState.dialCandidate != null) {
                            item(key = "dial_card") {
                                DialNumberCard(
                                    phoneNumber = uiState.dialCandidate,
                                    onDial = { onDialNumber(uiState.dialCandidate) },
                                    onSms = { onSmsNumber(uiState.dialCandidate) }
                                )
                            }
                        }

                        if (uiState.appResults.isNotEmpty()) {
                            item(key = "apps_header") {
                                SectionHeader(
                                    title = "Aplicaciones",
                                    accentColor = AccentApps,
                                    count = uiState.appResults.size
                                )
                            }
                            items(
                                items = uiState.appResults,
                                key = { "app_${it.item.packageName}" }
                            ) { scored ->
                                AppResultRow(
                                    app = scored.item,
                                    query = uiState.query,
                                    onLaunch = { onLaunchApp(scored.item) },
                                    onOpenInfo = { onOpenAppInfo(scored.item) }
                                )
                            }
                        }

                        if (uiState.systemResults.isNotEmpty()) {
                            item(key = "system_header") {
                                SectionHeader(
                                    title = "Opciones del sistema · HyperOS",
                                    accentColor = AccentSystem,
                                    count = uiState.systemResults.size
                                )
                            }
                            items(
                                items = uiState.systemResults,
                                key = { "sys_${it.item.id}" }
                            ) { scored ->
                                SystemSettingRow(
                                    entry = scored.item,
                                    query = uiState.query,
                                    onClick = { onOpenSystemSetting(scored.item) }
                                )
                            }
                        }

                        if (uiState.contactResults.isNotEmpty()) {
                            item(key = "contacts_header") {
                                SectionHeader(
                                    title = "Contactos",
                                    accentColor = AccentContacts,
                                    count = uiState.contactResults.size
                                )
                            }
                            items(
                                items = uiState.contactResults,
                                key = { "contact_${it.item.id}" }
                            ) { scored ->
                                ContactResultRow(
                                    contact = scored.item,
                                    query = uiState.query,
                                    onViewContact = { onViewContact(scored.item) },
                                    onDial = onDialNumber,
                                    onSms = onSmsNumber
                                )
                            }
                        }

                        if (uiState.fileResults.isNotEmpty()) {
                            item(key = "files_header") {
                                SectionHeader(
                                    title = "Archivos",
                                    accentColor = AccentFiles,
                                    count = uiState.fileResults.size
                                )
                            }
                            items(
                                items = uiState.fileResults,
                                key = { "file_${it.item.uri}" }
                            ) { scored ->
                                FileResultRow(
                                    file = scored.item,
                                    query = uiState.query,
                                    onOpenFile = { onOpenFile(scored.item) }
                                )
                            }
                        }

                        if (!uiState.isQueryEmpty && uiState.totalMatches == 0) {
                            item(key = "empty_results") {
                                EmptySearchState(
                                    query = uiState.query,
                                    hasContactsPermission = uiState.hasContactsPermission,
                                    hasLinkedFolders = uiState.indexedFolders.isNotEmpty(),
                                    onLinkFolder = onLinkFolderClick,
                                    onGrantContacts = onRequestContactsPermission
                                )
                            }
                        }

                        if (!uiState.isQueryEmpty) {
                            item(key = "web_fallback") {
                                Spacer(modifier = Modifier.height(4.dp))
                                WebSearchFallbackCard(
                                    query = uiState.query.trim(),
                                    onClick = { onSearchWeb(uiState.query.trim()) }
                                )
                            }
                        }
                    }

                    item(key = "bottom_nav_spacer") {
                        Spacer(modifier = Modifier.navigationBarsPadding())
                    }
                }
            }
        }
    }

    if (uiState.isSettingsSheetOpen) {
        SourcesAndHyperOsSheet(
            uiState = uiState,
            onDismiss = { onSetSettingsSheetOpen(false) },
            onLinkFolderClick = onLinkFolderClick,
            onPickSingleFileClick = onPickSingleFileClick,
            onRemoveFolder = onRemoveFolder,
            onRequestContactsPermission = onRequestContactsPermission,
            onOpenAppSettings = onOpenAppSettings,
            onConfigureAssistantClick = onConfigureAssistantClick,
            onThemeSelected = onThemeSelected,
            onAutoFocusChanged = onAutoFocusChanged,
            onClearHistory = onClearHistory
        )
    }
}

@Composable
private fun SourcePromptCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    title: String,
    description: String,
    buttonLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke(accent = accent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier.testTag(testTag)
            ) {
                Text(buttonLabel)
            }
        }
    }
}

@Composable
private fun FilesSourcePromptCard(
    onPickFiles: () -> Unit,
    onLinkFolder: () -> Unit,
    testTagPrimary: String,
    testTagSecondary: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke(accent = AccentFiles)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentFiles.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = AccentFiles,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Indexar archivos y descargas",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Android/HyperOS bloquea elegir la raíz de «Descargas». Usa «Elegir archivos» para archivos en Descargas o vincula una subcarpeta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onPickFiles,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(testTagPrimary)
                ) {
                    Text("Elegir archivos")
                }
                FilledTonalButton(
                    onClick = onLinkFolder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(testTagSecondary)
                ) {
                    Text("Subcarpeta")
                }
            }
        }
    }
}

@Composable
private fun EmptySearchState(
    query: String,
    hasContactsPermission: Boolean,
    hasLinkedFolders: Boolean,
    onLinkFolder: () -> Unit,
    onGrantContacts: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        color = frostedSurfaceColor(elevated = false),
        border = frostedBorderStroke()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "Sin resultados locales para «$query»",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Prueba otra palabra clave, una operación matemática (ej. 125*4) o busca directamente en la Web.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!hasLinkedFolders || !hasContactsPermission) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!hasLinkedFolders) {
                        Button(onClick = onLinkFolder) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Indexar carpeta")
                        }
                    }
                    if (!hasContactsPermission) {
                        FilledTonalButton(onClick = onGrantContacts) {
                            Text("Activar contactos")
                        }
                    }
                }
            }
        }
    }
}
