package org.monogram.core.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.monogram.core.common.shouldLock
import org.monogram.core.ui.AppLockSettings
import org.monogram.core.ui.R

/**
 * Screen lock for the whole app. While locked the content is not composed at all, so nothing behind
 * the gate is rendered, read by accessibility services, or refreshed on screen.
 *
 * This is a deterrent against someone picking up an unlocked phone, not encryption: the device holds
 * the credential and Android draws the confirmation dialog, so no key is derived from it and no app
 * data is encrypted with it.
 */
@Composable
fun AppLockGate(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val settings by AppLockSettings.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var unlocked by remember { mutableStateOf(false) }
    var leftForegroundAt by remember { mutableStateOf<Long?>(null) }
    val enabledNow by rememberUpdatedState(settings.enabled)
    val timeoutNow by rememberUpdatedState(settings.timeout)
    val unlockedNow by rememberUpdatedState(unlocked)
    val leftNow by rememberUpdatedState(leftForegroundAt)

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_STOP -> leftForegroundAt = SystemClock.elapsedRealtime()
                    Lifecycle.Event.ON_START -> {
                        val left = leftNow
                        if (
                            left != null &&
                            shouldLock(
                                enabled = enabledNow,
                                unlocked = unlockedNow,
                                leftForegroundAtElapsedMs = left,
                                nowElapsedMs = SystemClock.elapsedRealtime(),
                                timeout = timeoutNow,
                            )
                        ) {
                            unlocked = false
                        }
                        leftForegroundAt = null
                    }

                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                unlocked = true
                leftForegroundAt = null
            }
        }
    var cannotAuthenticate by remember { mutableStateOf(false) }
    val requestUnlock: () -> Unit = {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val intent = keyguard?.createConfirmDeviceCredentialIntent(null, null)
        cannotAuthenticate = intent == null
        if (intent != null) launcher.launch(intent)
    }

    if (!settings.enabled || unlocked) {
        content()
        return
    }
    LaunchedEffect(Unit) { requestUnlock() }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_lock_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.app_lock_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            if (cannotAuthenticate) {
                Text(
                    text = stringResource(R.string.app_lock_no_screen_lock),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            Text(
                text = stringResource(R.string.app_lock_limits),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
            Button(onClick = requestUnlock, modifier = Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.app_lock_unlock))
            }
        }
    }
}
