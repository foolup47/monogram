package org.monogram.core.common

/**
 * Masks the digits of a formatted phone number except the country prefix and the last [visibleTail]
 * digits, so a screen does not show the full number to whoever is looking at it. Separators and the
 * leading "+" are kept, which keeps the result recognisable.
 */
fun maskPhone(number: String, visibleTail: Int = 2): String {
    val trimmed = number.trim()
    val digitIndices = trimmed.indices.filter { trimmed[it].isDigit() }
    if (digitIndices.size <= visibleTail) return trimmed
    val prefixCount = if (trimmed.startsWith("+")) minOf(2, digitIndices.size - visibleTail) else 0
    val kept = digitIndices.take(prefixCount).toSet() + digitIndices.takeLast(visibleTail).toSet()
    return buildString(trimmed.length) {
        trimmed.forEachIndexed { index, char ->
            append(if (char.isDigit() && index !in kept) '\u2022' else char)
        }
    }
}

/** True for a line that is a phone number rather than a username or a label. */
fun looksLikePhone(line: String): Boolean {
    val trimmed = line.trim()
    if (trimmed.isEmpty()) return false
    if (trimmed.any { it.isLetter() }) return false
    return trimmed.count { it.isDigit() } >= 5
}

/**
 * Masks the phone line of a settings subtitle such as "@handle\n+20 10 2622 0815" and leaves the
 * other lines untouched. [reveal] passes the subtitle through for an explicit reveal toggle.
 */
fun maskPhoneInSubtitle(
    subtitle: String,
    reveal: Boolean,
): String {
    if (reveal) return subtitle
    return subtitle.lineSequence().joinToString("\n") { line ->
        if (looksLikePhone(line)) maskPhone(line) else line
    }
}
