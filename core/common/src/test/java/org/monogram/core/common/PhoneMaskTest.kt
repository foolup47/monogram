package org.monogram.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneMaskTest {
    @Test
    fun keepsTheCountryPrefixAndTheLastDigits() {
        assertEquals("+20 \u2022\u2022 \u2022\u2022\u2022\u2022 0815", maskPhone("+20 10 2622 0815", visibleTail = 4))
    }

    @Test
    fun masksEveryDigitButTheTail() {
        assertEquals("+20\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u202215", maskPhone("+201026220815"))
    }

    @Test
    fun leavesShortNumbersRecognisable() {
        assertEquals("+20 12", maskPhone("+20 12"))
    }

    @Test
    fun leavesTheEmptyValueAlone() {
        assertEquals("", maskPhone(""))
    }

    @Test
    fun recognisesPhoneLinesOnly() {
        assertTrue(looksLikePhone("+20 10 2622 0815"))
        assertTrue(looksLikePhone("201026220815"))
        assertFalse(looksLikePhone("@abdo"))
        assertFalse(looksLikePhone("Telegram"))
        assertFalse(looksLikePhone(""))
        assertFalse(looksLikePhone("1234"))
    }

    @Test
    fun masksOnlyThePhoneLineOfASubtitle() {
        val subtitle = "@abdo\n+20 10 2622 0815"
        assertEquals("@abdo\n+20 \u2022\u2022 \u2022\u2022\u2022\u2022 \u2022\u202215", maskPhoneInSubtitle(subtitle, reveal = false))
    }

    @Test
    fun revealPassesTheSubtitleThrough() {
        val subtitle = "@abdo\n+20 10 2622 0815"
        assertEquals(subtitle, maskPhoneInSubtitle(subtitle, reveal = true))
    }
}
