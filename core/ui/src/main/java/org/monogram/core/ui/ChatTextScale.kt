package org.monogram.core.ui

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Message text size inside a chat, changed by pinching the message list.
 *
 * It is deliberately process-wide and in memory: the pinch is a quick read-this-bigger gesture, not
 * a settings screen, and a chat reopened later comes back at the size the user last chose without
 * anything written to disk. When this grows up it should seed from the appearance settings and
 * persist there, which is a storage change rather than a UI one.
 */
object ChatTextScale {
    const val MIN = 0.8f
    const val MAX = 1.6f
    const val DEFAULT = 1f

    var scale: Float by mutableStateOf(DEFAULT)
        private set

    /** Multiplies the current scale by a pinch factor and keeps it inside [MIN]..[MAX]. */
    fun zoomBy(factor: Float) {
        if (!factor.isFinite() || factor <= 0f) return
        scale = (scale * factor).coerceIn(MIN, MAX)
    }

    fun reset() {
        scale = DEFAULT
    }
}

/** The multiplier message text is rendered at; 1 outside a chat. */
val LocalChatTextScale = compositionLocalOf { ChatTextScale.DEFAULT }
