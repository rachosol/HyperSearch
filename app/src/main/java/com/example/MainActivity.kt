package com.example

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ActionLauncher
import com.example.model.FileEntry
import com.example.model.SearchCategory
import com.example.ui.SpotlightScreen
import com.example.ui.SpotlightViewModel
import com.example.ui.theme.LupaOsTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: SpotlightViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyShortcutCategory(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current

            val voiceIntent = remember {
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla para buscar en tu teléfono")
                }
            }
            val voiceAvailable = remember {
                voiceIntent.resolveActivity(context.packageManager) != null
            }

            val contactsPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.onContactsPermissionResult(granted)
                if (!granted) {
                    Toast.makeText(
                        context,
                        "Permiso de contactos denegado. Puedes activarlo en Ajustes.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val folderPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTree()
            ) { uri ->
                if (uri != null) {
                    viewModel.onSafFolderPicked(uri)
                }
            }

            val singleFileLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    val mime = context.contentResolver.getType(uri) ?: "*/*"
                    ActionLauncher.openFile(
                        context,
                        FileEntry(
                            documentId = uri.lastPathSegment ?: "file",
                            name = uri.lastPathSegment ?: "Archivo",
                            uri = uri,
                            mimeType = mime,
                            sizeBytes = 0L,
                            lastModifiedMillis = 0L,
                            folderName = ""
                        )
                    )
                }
            }

            val voiceSearchLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val spoken = result.data
                        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        ?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        viewModel.onQueryChange(spoken)
                    }
                }
            }

            val assistantRoleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.refreshAssistantStatus()
            }

            BackHandler(
                enabled = !uiState.isQueryEmpty || uiState.selectedCategory != SearchCategory.ALL
            ) {
                if (!uiState.isQueryEmpty) {
                    viewModel.clearQuery()
                } else {
                    viewModel.onCategorySelected(SearchCategory.ALL)
                }
            }

            LupaOsTheme(themePreference = uiState.themePreference) {
                SpotlightScreen(
                    uiState = uiState,
                    voiceAvailable = voiceAvailable,
                    onQueryChange = viewModel::onQueryChange,
                    onClearQuery = viewModel::clearQuery,
                    onCategorySelected = viewModel::onCategorySelected,
                    onVoiceSearchClick = {
                        runCatching { voiceSearchLauncher.launch(voiceIntent) }
                    },
                    onApplyRecentQuery = viewModel::applyRecentQuery,
                    onRemoveRecentQuery = viewModel::removeRecentQuery,
                    onClearHistory = viewModel::clearRecentQueries,
                    onLaunchApp = { app ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.launchApp(context, app.packageName)
                    },
                    onOpenAppInfo = { app ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.openAppInfo(context, app.packageName)
                    },
                    onViewContact = { contact ->
                        viewModel.recordSearchInteraction()
                        if (contact.lookupUri != null) {
                            ActionLauncher.viewContact(context, contact.lookupUri)
                        } else if (!contact.phoneNumber.isNullOrBlank()) {
                            ActionLauncher.dialNumber(context, contact.phoneNumber)
                        }
                    },
                    onDialNumber = { phone ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.dialNumber(context, phone)
                    },
                    onSmsNumber = { phone ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.sendSms(context, phone)
                    },
                    onOpenFile = { file ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.openFile(context, file)
                    },
                    onOpenSystemSetting = { setting ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.openSystemSetting(context, setting)
                    },
                    onCopyCalcResult = { value ->
                        val clipboard =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Resultado", value))
                        Toast.makeText(context, "Copiado: $value", Toast.LENGTH_SHORT).show()
                    },
                    onSearchWeb = { query ->
                        viewModel.recordSearchInteraction()
                        ActionLauncher.searchWeb(context, query)
                    },
                    onRequestContactsPermission = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onOpenAppSettings = {
                        ActionLauncher.openAppSettings(context)
                    },
                    onConfigureAssistantClick = {
                        val openSettingsFallback: () -> Unit = {
                            val voiceSettings = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(voiceSettings) }
                                .onFailure {
                                    val defaults = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    runCatching { context.startActivity(defaults) }
                                }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !uiState.isDefaultAssistant) {
                            val roleManager = context.getSystemService(RoleManager::class.java)
                            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)) {
                                runCatching {
                                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
                                    assistantRoleLauncher.launch(intent)
                                }.onFailure { openSettingsFallback() }
                            } else {
                                openSettingsFallback()
                            }
                        } else {
                            openSettingsFallback()
                        }
                    },
                    onLinkFolderClick = {
                        folderPickerLauncher.launch(null)
                    },
                    onPickSingleFileClick = {
                        singleFileLauncher.launch(arrayOf("*/*"))
                    },
                    onRemoveFolder = viewModel::removeSafFolder,
                    onSetSettingsSheetOpen = viewModel::setSettingsSheetOpen,
                    onThemeSelected = viewModel::setThemePreference,
                    onAutoFocusChanged = viewModel::setAutoFocusKeyboard,
                    onRefreshIndex = viewModel::refreshDeviceIndex,
                    onSearchSubmit = {
                        viewModel.recordSearchInteraction()
                        val current = uiState
                        when {
                            current.appResults.isNotEmpty() -> {
                                ActionLauncher.launchApp(
                                    context,
                                    current.appResults.first().item.packageName
                                )
                            }
                            current.systemResults.isNotEmpty() -> {
                                ActionLauncher.openSystemSetting(
                                    context,
                                    current.systemResults.first().item
                                )
                            }
                            current.fileResults.isNotEmpty() -> {
                                ActionLauncher.openFile(
                                    context,
                                    current.fileResults.first().item
                                )
                            }
                            current.contactResults.isNotEmpty() -> {
                                val top = current.contactResults.first().item
                                if (top.lookupUri != null) {
                                    ActionLauncher.viewContact(context, top.lookupUri)
                                } else if (!top.phoneNumber.isNullOrBlank()) {
                                    ActionLauncher.dialNumber(context, top.phoneNumber)
                                }
                            }
                            !current.isQueryEmpty && current.calcResult == null -> {
                                ActionLauncher.searchWeb(context, current.query.trim())
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAssistantStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyShortcutCategory(intent)
    }

    private fun applyShortcutCategory(intent: Intent?) {
        val catName = intent?.getStringExtra("initial_category") ?: return
        val category = runCatching { SearchCategory.valueOf(catName) }.getOrNull() ?: return
        viewModel.onCategorySelected(category)
    }
}
