package com.example

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.HyperOsSettingsCatalog
import com.example.model.AppEntry
import com.example.model.CalcResult
import com.example.model.ContactEntry
import com.example.model.FileEntry
import com.example.model.IndexedFolder
import com.example.model.ScoredResult
import com.example.model.SearchCategory
import com.example.ui.SpotlightScreen
import com.example.ui.SpotlightUiState
import com.example.ui.components.SourcesAndHyperOsSheetContent
import com.example.ui.theme.LupaOsTheme
import com.example.ui.theme.ThemePreference
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class ScreenshotGeneratorTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun capture_01_home() {
        val homeState = SpotlightUiState(
            query = "",
            selectedCategory = SearchCategory.ALL,
            isIndexing = false,
            hasContactsPermission = true,
            totalInstalledApps = 86,
            totalContacts = 142,
            totalIndexedFiles = 318,
            recentQueries = listOf("Default apps", "120Hz", "Wi-Fi", "Dual apps"),
            themePreference = ThemePreference.DARK,
            autoFocusKeyboard = false,
            isPrefsLoaded = true,
            isDefaultAssistant = true
        )

        composeRule.setContent {
            LupaOsTheme(
                themePreference = ThemePreference.DARK,
                crossWindowBlurEnabled = true
            ) {
                SimulatedBlurredWallpaper {
                    RenderSpotlight(homeState)
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("01_home.png")
    }

    @Test
    fun capture_02_feature() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = HyperOsSettingsCatalog.build(context)
        val byId = catalog.associateBy { it.id }

        val featuredSettings = listOfNotNull(
            byId["apps_default"],
            byId["apps_default_browser"],
            byId["apps_dual"]
        ).mapIndexed { index, entry -> ScoredResult(entry, 100 - index * 5) }

        val searchState = SpotlightUiState(
            query = "default",
            selectedCategory = SearchCategory.ALL,
            isIndexing = false,
            hasContactsPermission = true,
            totalInstalledApps = 86,
            totalContacts = 142,
            totalIndexedFiles = 318,
            themePreference = ThemePreference.DARK,
            autoFocusKeyboard = false,
            isPrefsLoaded = true,
            lastSearchTimeMs = 2L,
            calcResult = CalcResult(expression = "240 * 1.15", formattedResult = "276"),
            appResults = listOf(
                ScoredResult(AppEntry("Browser", "com.android.browser"), 92)
            ),
            systemResults = featuredSettings,
            contactResults = listOf(
                ScoredResult(
                    ContactEntry(
                        id = 1L,
                        displayName = "Elena Vance",
                        phoneNumber = "+1 555-0194",
                        lookupUri = null,
                        photoUri = null
                    ),
                    78
                )
            ),
            fileResults = listOf(
                ScoredResult(
                    FileEntry(
                        documentId = "doc_1",
                        name = "HyperOS_User_Guide.pdf",
                        uri = Uri.parse("content://docs/HyperOS_User_Guide.pdf"),
                        mimeType = "application/pdf",
                        sizeBytes = 2_480_000L,
                        lastModifiedMillis = 1_765_000_000_000L,
                        folderName = "Downloads"
                    ),
                    74
                )
            )
        )

        composeRule.setContent {
            LupaOsTheme(
                themePreference = ThemePreference.DARK,
                crossWindowBlurEnabled = true
            ) {
                SimulatedBlurredWallpaper {
                    RenderSpotlight(searchState)
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("02_feature.png")
    }

    @Test
    fun capture_03_settings() {
        val settingsState = SpotlightUiState(
            query = "",
            selectedCategory = SearchCategory.ALL,
            isIndexing = false,
            hasContactsPermission = true,
            indexedFolders = listOf(
                IndexedFolder("content://tree/documents", "Documents", 124)
            ),
            totalInstalledApps = 86,
            totalContacts = 142,
            totalIndexedFiles = 124,
            recentQueries = emptyList(),
            themePreference = ThemePreference.DARK,
            autoFocusKeyboard = false,
            isPrefsLoaded = true,
            isDefaultAssistant = true,
            isSettingsSheetOpen = false
        )

        composeRule.setContent {
            LupaOsTheme(
                themePreference = ThemePreference.DARK,
                crossWindowBlurEnabled = true
            ) {
                SimulatedBlurredWallpaper {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f))
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                SourcesAndHyperOsSheetContent(
                                    uiState = settingsState,
                                    onLinkFolderClick = {},
                                    onPickSingleFileClick = {},
                                    onRemoveFolder = {},
                                    onRequestContactsPermission = {},
                                    onOpenAppSettings = {},
                                    onConfigureAssistantClick = {},
                                    onThemeSelected = {},
                                    onAutoFocusChanged = {},
                                    onClearHistory = {}
                                )
                            }
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("03_settings.png")
    }

    @Composable
    private fun SimulatedBlurredWallpaper(content: @Composable () -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A1428),
                            Color(0xFF10203E),
                            Color(0xFF08101E)
                        )
                    )
                )
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF2B6CFF).copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(size.width * 0.82f, size.height * 0.16f),
                            radius = size.width * 0.72f
                        ),
                        center = Offset(size.width * 0.82f, size.height * 0.16f),
                        radius = size.width * 0.72f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF00B8D4).copy(alpha = 0.30f), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.72f),
                            radius = size.width * 0.68f
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.72f),
                        radius = size.width * 0.68f
                    )
                }
        ) {
            content()
        }
    }

    @Composable
    private fun RenderSpotlight(state: SpotlightUiState) {
        SpotlightScreen(
            uiState = state,
            voiceAvailable = true,
            onQueryChange = {},
            onClearQuery = {},
            onCategorySelected = {},
            onVoiceSearchClick = {},
            onApplyRecentQuery = {},
            onRemoveRecentQuery = {},
            onClearHistory = {},
            onLaunchApp = {},
            onOpenAppInfo = {},
            onViewContact = {},
            onDialNumber = {},
            onSmsNumber = {},
            onOpenFile = {},
            onOpenSystemSetting = {},
            onCopyCalcResult = {},
            onRequestContactsPermission = {},
            onOpenAppSettings = {},
            onConfigureAssistantClick = {},
            onLinkFolderClick = {},
            onPickSingleFileClick = {},
            onRemoveFolder = {},
            onSetSettingsSheetOpen = {},
            onThemeSelected = {},
            onAutoFocusChanged = {},
            onRefreshIndex = {},
            onDismissSpotlight = {},
            onSearchSubmit = {}
        )
    }
}
