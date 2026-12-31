package org.monogram.core.ui

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

/**
 * Message text size inside a chat, changed by pinching the message list.
 *
 * It is a multiplier on top of the size the appearance settings already set, which is how a pinch
 * behaves everywhere else: the base size stays the user's setting, and the pinch is a read-this-
 * bigger adjustment to it. The multiplier is stored in its own small preference file so it survives
 * a restart, and [load] is called once at process start for the same reason the app lock's state is.
 */
object ChatTextScale {
    const val MIN = 0.8f
    const val MAX = 1.6f
    const val DEFAULT = 1f

    private const val PREFS = "chat_text_scale"
    private const val KEY_SCALE = "scale"

    var scale: Float by mutableStateOf(DEFAULT)
        private set

    private var prefs: android.content.SharedPreferences? = null

    /** Call once at process start so the first composition already renders at the saved size. */
    fun load(context: Context) {
        val store = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = store
        scale = store.getFloat(KEY_SCALE, DEFAULT).coerceIn(MIN, MAX)
    }

    /** Multiplies the current scale by a pinch factor and keeps it inside [MIN]..[MAX]. */
    fun zoomBy(factor: Float) {
        if (!factor.isFinite() || factor <= 0f) return
        set((scale * factor))
    }

    fun set(value: Float) {
        if (!value.isFinite()) return
        val clamped = value.coerceIn(MIN, MAX)
        if (clamped == scale) return
        scale = clamped
        prefs?.edit { putFloat(KEY_SCALE, clamped) }
    }

    fun reset() {
        set(DEFAULT)
    }
}

/** The multiplier message text is rendered at; 1 outside a chat. */
val LocalChatTextScale = compositionLocalOf { ChatTextScale.DEFAULT }
