package org.monogram.core.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockPolicyTest {
    @Test
    fun disabledNeverLocks() {
        assertFalse(shouldLock(enabled = false, unlocked = false, leftForegroundAtElapsedMs = 0L, nowElapsedMs = 10_000L, timeout = AppLockTimeout.Immediately))
    }

    @Test
    fun aColdStartLocks() {
        assertTrue(shouldLock(enabled = true, unlocked = false, leftForegroundAtElapsedMs = null, nowElapsedMs = 0L, timeout = AppLockTimeout.OneHour))
    }

    @Test
    fun stayingInTheForegroundKeepsItUnlocked() {
        assertFalse(shouldLock(enabled = true, unlocked = true, leftForegroundAtElapsedMs = null, nowElapsedMs = 10_000L, timeout = AppLockTimeout.Immediately))
    }

    @Test
    fun locksWhenTheTimeoutHasElapsed() {
        assertTrue(shouldLock(enabled = true, unlocked = true, leftForegroundAtElapsedMs = 1_000L, nowElapsedMs = 61_000L, timeout = AppLockTimeout.OneMinute))
    }

    @Test
    fun staysUnlockedBelowTheTimeout() {
        assertFalse(shouldLock(enabled = true, unlocked = true, leftForegroundAtElapsedMs = 1_000L, nowElapsedMs = 60_000L, timeout = AppLockTimeout.OneMinute))
    }

    @Test
    fun theImmediateTimeoutLocksOnAnyReturn() {
        assertTrue(shouldLock(enabled = true, unlocked = true, leftForegroundAtElapsedMs = 5_000L, nowElapsedMs = 5_001L, timeout = AppLockTimeout.Immediately))
    }

    @Test
    fun untilClosedOnlyLocksOnColdStart() {
        assertFalse(shouldLock(enabled = true, unlocked = true, leftForegroundAtElapsedMs = 0L, nowElapsedMs = 86_400_000L, timeout = AppLockTimeout.UntilClosed))
    }

    @Test
    fun aTimestampFromTheFutureLocks() {
        assertTrue(shouldLock(enabled = true, unlocked = true, leftForegroundAtElapsedMs = 90_000L, nowElapsedMs = 1_000L, timeout = AppLockTimeout.OneHour))
    }

    @Test
    fun timeoutsRoundTripThroughTheirStoredSeconds() {
        AppLockTimeout.entries.forEach { timeout ->
            assertTrue(timeout == AppLockTimeout.fromSeconds(timeout.seconds))
        }
    }
}
