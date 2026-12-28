package org.monogram.network.bridge.chat

/**
 * `messages.deleteHistory` deletes one server-side slice per call and reports whether another slice
 * waits behind the same boundary. Repeats until the server has nothing left or [pageCap] is reached.
 *
 * Returns true only when the server reported no further slices. A false result means the caller must
 * treat the deletion as partial: some history is still on the server.
 */
internal suspend fun deleteHistorySlices(
    pageCap: Int = HISTORY_DELETION_PAGES,
    deleteSlice: suspend () -> Boolean,
): Boolean {
    if (pageCap <= 0) return false
    var page = 0
    while (true) {
        val more = deleteSlice()
        page++
        if (!more) return true
        if (page >= pageCap) return false
    }
}

internal const val HISTORY_DELETION_PAGES = 20
