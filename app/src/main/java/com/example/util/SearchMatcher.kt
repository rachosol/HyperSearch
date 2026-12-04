package com.example.util

import java.text.Normalizer
import java.util.Locale

object SearchMatcher {

    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val ftsTokenSplitRegex = Regex("[^a-z0-9]+")

    fun normalize(input: String): String {
        if (input.isEmpty()) return ""
        val decomposed = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
        return diacriticsRegex.replace(decomposed, "").lowercase(Locale.ROOT)
    }

    fun extractInitials(input: String): String {
        if (input.isEmpty()) return ""
        val raw = buildString {
            for (i in input.indices) {
                val c = input[i]
                if (i == 0 || !input[i - 1].isLetterOrDigit() || c.isUpperCase()) {
                    if (c.isLetterOrDigit()) append(c)
                }
            }
        }
        return normalize(raw)
    }

    /**
     * Converts a user query into a safe SQLite FTS4 prefix query (e.g. "factur pdf" -> "factur* pdf*").
     */
    fun buildFtsPrefixQuery(rawQuery: String): String? {
        val norm = normalize(rawQuery)
        if (norm.isEmpty()) return null
        val tokens = norm.split(ftsTokenSplitRegex).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return null
        return tokens.joinToString(" ") { "$it*" }
    }

    /**
     * Ultra-fast scoring over pre-normalized strings (zero Normalizer/Regex allocations during typing).
     */
    fun scorePreNormalized(
        normalizedQuery: String,
        queryTokens: List<String>,
        normalizedPrimary: String,
        initials: String = "",
        normalizedSecondaries: List<String> = emptyList()
    ): Int {
        if (normalizedQuery.isEmpty()) return 0
        if (normalizedPrimary == normalizedQuery) return 100
        if (normalizedPrimary.startsWith(normalizedQuery)) return 90

        val words = normalizedPrimary.split(' ', '-', '_', '.', '/')
        if (words.any { it.startsWith(normalizedQuery) }) return 80
        if (normalizedPrimary.contains(normalizedQuery)) return 68

        for (sec in normalizedSecondaries) {
            if (sec == normalizedQuery) return 66
        }

        if (queryTokens.size > 1) {
            val allMatch = queryTokens.all { tok ->
                normalizedPrimary.contains(tok) || normalizedSecondaries.any { it.contains(tok) }
            }
            if (allMatch) return 60
        }

        for (sec in normalizedSecondaries) {
            if (sec.startsWith(normalizedQuery)) return 52
            if (sec.contains(normalizedQuery)) return 44
        }

        if (normalizedQuery.length in 2..6) {
            if (initials.isNotEmpty() && initials.contains(normalizedQuery)) return 38
            if (isSubsequence(normalizedQuery, normalizedPrimary)) return 26
        }

        return 0
    }

    /**
     * Convenience scorer for un-normalized inputs (e.g. unit tests or one-off items).
     */
    fun scoreMatch(
        rawQuery: String,
        primaryText: String,
        secondaryTexts: List<String> = emptyList()
    ): Int {
        val normQuery = normalize(rawQuery)
        if (normQuery.isEmpty()) return 0
        val tokens = normQuery.split(' ').filter { it.isNotBlank() }
        return scorePreNormalized(
            normalizedQuery = normQuery,
            queryTokens = tokens,
            normalizedPrimary = normalize(primaryText),
            initials = extractInitials(primaryText),
            normalizedSecondaries = secondaryTexts.map(::normalize)
        )
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        var ni = 0
        var hi = 0
        while (ni < needle.length && hi < haystack.length) {
            if (needle[ni] == haystack[hi]) ni++
            hi++
        }
        return ni == needle.length
    }

    fun findHighlightRange(originalText: String, rawQuery: String): IntRange? {
        val query = normalize(rawQuery)
        if (query.isEmpty() || originalText.isEmpty()) return null

        val normChars = StringBuilder()
        val indexMap = mutableListOf<Int>()
        for (i in originalText.indices) {
            val decomposed = Normalizer.normalize(originalText[i].toString(), Normalizer.Form.NFD)
            val cleaned = diacriticsRegex.replace(decomposed, "").lowercase(Locale.ROOT)
            for (ch in cleaned) {
                normChars.append(ch)
                indexMap.add(i)
            }
        }

        val normString = normChars.toString()
        val matchStart = normString.indexOf(query)
        if (matchStart >= 0) {
            val origStart = indexMap[matchStart]
            val origEnd = indexMap[(matchStart + query.length - 1).coerceAtMost(indexMap.lastIndex)]
            return origStart..origEnd
        }

        val firstToken = query.split(' ').firstOrNull { it.isNotBlank() } ?: return null
        val tokStart = normString.indexOf(firstToken)
        if (tokStart >= 0) {
            val origStart = indexMap[tokStart]
            val origEnd = indexMap[(tokStart + firstToken.length - 1).coerceAtMost(indexMap.lastIndex)]
            return origStart..origEnd
        }
        return null
    }
}
