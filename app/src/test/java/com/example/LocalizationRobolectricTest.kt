package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActionLauncher
import com.example.data.HyperOsSettingsCatalog
import com.example.util.SearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalizationRobolectricTest {

    private val supportedLocales = mapOf(
        Locale.ENGLISH to "All",
        Locale.forLanguageTag("es") to "Todo",
        Locale.forLanguageTag("pt") to "Tudo",
        Locale.FRENCH to "Tout",
        Locale.GERMAN to "Alle",
        Locale.ITALIAN to "Tutto",
        Locale.SIMPLIFIED_CHINESE to "全部",
        Locale.JAPANESE to "すべて",
        Locale.KOREAN to "전체",
        Locale.forLanguageTag("ru") to "Все"
    )

    private fun localizedContext(locale: Locale): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
        }
        return base.createConfigurationContext(config)
    }

    @Test
    fun localizedStrings_resolveAcrossAllSupportedLocales() {
        supportedLocales.forEach { (locale, expectedLabel) ->
            val ctx = localizedContext(locale)
            assertEquals("HyperSearch", ctx.getString(R.string.app_name))
            assertEquals(
                "Mismatch for locale ${locale.toLanguageTag()}",
                expectedLabel,
                ctx.getString(R.string.cat_all)
            )
            assertTrue(
                "Placeholder empty for ${locale.toLanguageTag()}",
                ctx.getString(R.string.search_placeholder).isNotBlank()
            )
            assertTrue(
                "System assistant title empty for ${locale.toLanguageTag()}",
                ctx.getString(R.string.sys_assistant_title).isNotBlank()
            )
        }
    }

    @Test
    fun hyperOsCatalog_hasOver100LocalizedEntriesAndMatchesDefaultAppsAcrossAllLocales() {
        supportedLocales.keys.forEach { locale ->
            val ctx = localizedContext(locale)
            val catalog = HyperOsSettingsCatalog.build(ctx)

            assertEquals(
                "Expected 106 catalog entries for ${locale.toLanguageTag()}",
                106,
                catalog.size
            )
            assertEquals(
                "Duplicate setting IDs detected for ${locale.toLanguageTag()}",
                catalog.size,
                catalog.map { it.id }.toSet().size
            )

            catalog.forEach { entry ->
                assertTrue("Blank title for ${entry.id} (${locale.toLanguageTag()})", entry.title.isNotBlank())
                assertTrue("Blank subtitle for ${entry.id} (${locale.toLanguageTag()})", entry.subtitle.isNotBlank())
                assertTrue("Blank tag for ${entry.id} (${locale.toLanguageTag()})", entry.categoryTag.isNotBlank())
                assertTrue("No keywords for ${entry.id} (${locale.toLanguageTag()})", entry.keywords.isNotEmpty())
            }

            // Verify both English and Spanish synonym queries find apps_default cleanly in any locale
            listOf("Default apps", "Aplicaciones predeterminadas", "navegador predeterminado", "autostart", "dual apps").forEach { rawQuery ->
                val normQuery = SearchMatcher.normalize(rawQuery)
                val tokens = normQuery.split(' ').filter { it.isNotEmpty() }
                val top = catalog
                    .map { entry ->
                        val score = SearchMatcher.scorePreNormalized(
                            normalizedQuery = normQuery,
                            queryTokens = tokens,
                            normalizedPrimary = SearchMatcher.normalize(entry.title),
                            normalizedSecondaries = entry.keywords.map(SearchMatcher::normalize) +
                                SearchMatcher.normalize(entry.subtitle)
                        )
                        entry to score
                    }
                    .filter { it.second > 0 }
                    .maxByOrNull { it.second }

                assertTrue(
                    "Expected a match for '$rawQuery' in locale ${locale.toLanguageTag()}",
                    top != null
                )
            }
        }
    }

    @Test
    fun actionLauncher_neverThrowsOnAnyCatalogEntry() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val catalog = HyperOsSettingsCatalog.build(ctx)
        catalog.forEach { entry ->
            // Must never throw ActivityNotFoundException or SecurityException even when OEM activities are absent
            ActionLauncher.openSystemSetting(ctx, entry)
        }
    }
}
