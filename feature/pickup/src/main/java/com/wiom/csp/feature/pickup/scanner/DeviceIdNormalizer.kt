package com.wiom.csp.feature.pickup.scanner

/**
 * Handles OCR misread normalization and device ID matching.
 * Mirrors the Flutter partner app's normalization logic.
 */
object DeviceIdNormalizer {

    private val OCR_SUBSTITUTIONS = mapOf(
        'O' to '0', 'o' to '0',
        'I' to '1', 'l' to '1', 'L' to '1',
        'S' to '5', 's' to '5',
        'Z' to '2', 'z' to '2',
        'B' to '8',
        'G' to '6', 'g' to '9',
        'T' to '7',
        'D' to '0',
        'C' to '0',
        'Q' to '0',
    )

    /** Strip whitespace, dashes, special chars and uppercase. */
    fun normalize(raw: String): String =
        raw.replace(Regex("[\\s\\-_./]"), "").uppercase()

    /**
     * Check if [scannedText] matches [expectedDeviceId] using fuzzy OCR matching.
     * Tries exact containment first, then applies character substitutions for common
     * OCR misreads (O→0, I→1, S→5, etc.).
     */
    fun matches(scannedText: String, expectedDeviceId: String): Boolean {
        val normalizedScan = normalize(scannedText)
        val normalizedExpected = normalize(expectedDeviceId)

        if (normalizedExpected.isEmpty()) return false
        // Reject very short scans — OCR noise like "R" or "7" would false-match
        if (normalizedScan.length < 4) return false

        // Scanned text must contain the expected ID (not the other way around)
        if (normalizedScan.contains(normalizedExpected)) return true

        // Apply OCR substitutions and check again
        val substitutedScan = applySubstitutions(normalizedScan)
        val substitutedExpected = applySubstitutions(normalizedExpected)

        return substitutedScan.contains(substitutedExpected)
    }

    private fun applySubstitutions(text: String): String =
        text.map { OCR_SUBSTITUTIONS[it] ?: it }.joinToString("")
}
