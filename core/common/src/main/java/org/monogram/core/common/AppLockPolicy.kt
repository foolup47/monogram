package org.monogram.core.common

/** How long the app may sit in the background before the lock surface comes back. */
enum class AppLockTimeout(val seconds: Int) {
    Immediately(0),
    ThirtySeconds(30),
    OneMinute(60),
    FiveMinutes(300),
    OneHour(3600),

    /** Locks on the next cold start only; leaving the app does not lock it. */
    UntilClosed(-1);

    companion object {
        fun fromSeconds(seconds: Int): AppLockTimeout =
            entries.firstOrNull { it.seconds == seconds } ?: Immediately
    }
}

/**
 * True when the app must show the lock surface.
 *
 * [leftForegroundAtElapsedMs] is null while the app has not left the foreground in this process.
 * Timestamps come from [android.os.SystemClock.elapsedRealtime], so moving the wall clock cannot
 * unlock the app; a timestamp from the future is treated as expired.
 */
fun shouldLock(
    enabled: Boolean,
    unlocked: Boolean,
    leftForegroundAtElapsedMs: Long?,
    nowElapsedMs: Long,
    timeout: AppLockTimeout,
): Boolean {
    if (!enabled) return false
    if (!unlocked) return true
    val leftAt = leftForegroundAtElapsedMs ?: return false
    if (timeout == AppLockTimeout.UntilClosed) return false
    val away = nowElapsedMs - leftAt
    if (away < 0L) return true
    return away >= timeout.seconds * 1000L
}
