package com.example

import com.example.util.MathEvaluator
import com.example.util.SearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchLogicTest {

    @Test
    fun mathEvaluator_calculatesExpressionsCleanly() {
        assertEquals("302.5", MathEvaluator.evaluate("250 * 1.21")?.formattedResult)
        assertEquals("14", MathEvaluator.evaluate("2 + 3 * 4")?.formattedResult)
        assertEquals("20", MathEvaluator.evaluate("(2 + 3) * 4")?.formattedResult)
        assertEquals("8", MathEvaluator.evaluate("2^3")?.formattedResult)
        assertNull(MathEvaluator.evaluate("whatsapp"))
        assertNull(MathEvaluator.evaluate("10 / 0"))
    }

    @Test
    fun searchMatcher_handlesAccentsAndInitials() {
        val exactScore = SearchMatcher.scoreMatch("configuracion", "Configuración de Brillo")
        val noMatchScore = SearchMatcher.scoreMatch("xyz123", "Configuración de Brillo")
        val acronymScore = SearchMatcher.scoreMatch("wa", "WhatsApp")

        assertTrue(exactScore > 60)
        assertEquals(0, noMatchScore)
        assertTrue(acronymScore > 0)

        val range = SearchMatcher.findHighlightRange("Configuración", "config")
        assertNotNull(range)
        assertEquals(0..5, range)
    }

    @Test
    fun searchMatcher_buildsFtsPrefixQueriesAndScoresPreNormalized() {
        assertEquals("factur* pdf*", SearchMatcher.buildFtsPrefixQuery("Factúr/PDF"))
        assertNull(SearchMatcher.buildFtsPrefixQuery("   "))

        val score = SearchMatcher.scorePreNormalized(
            normalizedQuery = "brillo",
            queryTokens = listOf("brillo"),
            normalizedPrimary = "pantalla y brillo",
            initials = "pyb",
            normalizedSecondaries = listOf("display", "hz")
        )
        assertEquals(80, score)
    }
}
