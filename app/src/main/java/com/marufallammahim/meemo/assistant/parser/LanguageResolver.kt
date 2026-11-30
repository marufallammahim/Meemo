package com.marufallammahim.meemo.assistant.parser

import com.marufallammahim.meemo.assistant.command.DetectedLanguage
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Detects whether a command is written/spoken in English, Bengali script (বাংলা),
 * or transliterated Banglish, and normalizes Bengali numerals (০-৯) to ASCII (0-9).
 */
@Singleton
class LanguageResolver @Inject constructor() {

    fun detectLanguage(input: String): DetectedLanguage {
        var hasBengaliScript = false
        var hasLatinScript = false
        for (ch in input) {
            when (Character.UnicodeScript.of(ch.code)) {
                Character.UnicodeScript.BENGALI -> hasBengaliScript = true
                Character.UnicodeScript.LATIN -> hasLatinScript = true
                else -> Unit
            }
            if (hasBengaliScript && hasLatinScript) return DetectedLanguage.MIXED_BANGLISH
        }
        if (hasBengaliScript) return DetectedLanguage.BENGALI

        val lower = input.lowercase(Locale.ROOT)
        val hasBanglishKeywords = BANGLISH_MARKER_PATTERNS.any { it.containsMatchIn(lower) }
        return if (hasBanglishKeywords) DetectedLanguage.MIXED_BANGLISH else DetectedLanguage.ENGLISH
    }

    fun convertBengaliDigitsToAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                '০' -> '0'
                '১' -> '1'
                '২' -> '2'
                '৩' -> '3'
                '৪' -> '4'
                '৫' -> '5'
                '৬' -> '6'
                '৭' -> '7'
                '৮' -> '8'
                '৯' -> '9'
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    companion object {
        private val BANGLISH_MARKERS = listOf(
            "kholo", "khulun", "chalu", "bondho", "koro", "korun",
            "koto", "baki", "komao", "barao", "shono", "bolo",
            "chalao", "bajao", "thamaw", "thamao", "porer", "ager"
        )
        private val BANGLISH_MARKER_PATTERNS = BANGLISH_MARKERS.map { marker ->
            Regex("\\b$marker\\b")
        }
    }
}
