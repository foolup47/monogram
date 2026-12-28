package org.monogram.core.ui

import android.app.KeyguardManager
import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.monogram.core.common.AppLockTimeout

/**
 * The app lock's two preferences. The unlocked state itself is never stored: it lives in memory in
 * [org.monogram.core.ui.components.AppLockGate], so a restarted process always starts locked.
 */
object AppLockSettings {
    private const val PREFS = "app_lock"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_TIMEOUT = "timeout_seconds"

    data class State(
        val enabled: Boolean = false,
        val timeout: AppLockTimeout = AppLockTimeout.Immediately,
    )

    private val mutable = MutableStateFlow(State())
    val state: StateFlow<State> = mutable.asStateFlow()

    /** Call once at process start so the first composition already knows whether to lock. */
    fun load(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        mutable.value =
            State(
                enabled = prefs.getBoolean(KEY_ENABLED, false),
                timeout = AppLockTimeout.fromSeconds(
                    prefs.getInt(KEY_TIMEOUT, AppLockTimeout.Immediately.seconds),
                ),
            )
    }

    /** The lock needs a secure lock screen; enabling it without one would be a lock that opens itself. */
    fun canEnable(context: Context): Boolean {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return keyguard?.isDeviceSecure == true
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        if (enabled && !canEnable(context)) return
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putBoolean(KEY_ENABLED, enabled) }
        mutable.value = mutable.value.copy(enabled = enabled)
    }

    fun setTimeout(context: Context, timeout: AppLockTimeout) {
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putInt(KEY_TIMEOUT, timeout.seconds) }
        mutable.value = mutable.value.copy(timeout = timeout)
    }
}
