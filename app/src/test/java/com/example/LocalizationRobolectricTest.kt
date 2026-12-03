package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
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

    private fun localizedContext(locale: Locale): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
        }
        return base.createConfigurationContext(config)
    }

    @Test
    fun localizedStrings_resolveAcrossAllSupportedLocales() {
        val expectedCatAll = mapOf(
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

        expectedCatAll.forEach { (locale, expectedLabel) ->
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
}
