package org.monogram.network.bridge.chat

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryDeletionTest {
    @Test
    fun stopsAfterTheFirstSliceTheServerFinishes() = runTest {
        var calls = 0
        val complete = deleteHistorySlices {
            calls += 1
            false
        }
        assertTrue(complete)
        assertEquals(1, calls)
    }

    @Test
    fun keepsDeletingWhileTheServerReportsMore() = runTest {
        var calls = 0
        val complete = deleteHistorySlices {
            calls += 1
            calls < 3
        }
        assertTrue(complete)
        assertEquals(3, calls)
    }

    @Test
    fun reportsPartialWhenThePageCapStopsTheLoop() = runTest {
        var calls = 0
        val complete = deleteHistorySlices(pageCap = 4) {
            calls += 1
            true
        }
        assertFalse(complete)
        assertEquals(4, calls)
    }

    @Test
    fun reportsPartialWithoutDeletingWhenTheCapIsZero() = runTest {
        var calls = 0
        val complete = deleteHistorySlices(pageCap = 0) {
            calls += 1
            false
        }
        assertFalse(complete)
        assertEquals(0, calls)
    }

    @Test
    fun usesTheProductionCapByDefault() = runTest {
        var calls = 0
        val complete = deleteHistorySlices {
            calls += 1
            true
        }
        assertFalse(complete)
        assertEquals(HISTORY_DELETION_PAGES, calls)
    }
}
