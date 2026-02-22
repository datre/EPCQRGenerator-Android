package com.epcqr.generator.utils

object IBANValidator {

    fun validate(iban: String): Boolean {
        val cleaned = iban.replace(" ", "").uppercase()
        if (cleaned.length < 15 || cleaned.length > 34) return false
        if (!cleaned.matches(Regex("[A-Z]{2}[0-9]{2}[A-Z0-9]+"))) return false

        // Move first 4 chars to end, then convert letters → digits
        val rearranged = cleaned.substring(4) + cleaned.substring(0, 4)
        val numeric = buildString {
            for (ch in rearranged) {
                if (ch.isDigit()) append(ch)
                else append(ch.code - 'A'.code + 10)
            }
        }

        // Mod-97 check
        var remainder = 0
        for (ch in numeric) {
            remainder = (remainder * 10 + ch.digitToInt()) % 97
        }
        return remainder == 1
    }

    fun format(iban: String): String =
        iban.replace(" ", "").chunked(4).joinToString(" ")
}