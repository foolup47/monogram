package org.monogram.feature.dialog.ui

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import org.monogram.feature.dialog.R
import java.io.File

/**
 * Voice note recording for the composer.
 *
 * Recording uses the platform `MediaRecorder` (AAC in an MP4 container), so no media dependency is
 * added. The permission is asked for the first time the mic is used and never at startup; a refusal
 * leaves a plain line explaining what is needed instead of a dead button.
 *
 * The finished file goes to [onSendVoice] with its length in seconds; sending goes through the
 * existing upload pipeline with the `voice` kind, which is what makes it arrive as a voice message
 * rather than as a file.
 */
@Composable
internal fun VoiceMessageBar(
    enabled: Boolean,
    onSendVoice: (path: String, durationSeconds: Int) -> Unit,
) {
    val context = LocalContext.current
    var recording by remember { mutableStateOf(false) }
    var refused by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var output by remember { mutableStateOf<File?>(null) }
    var startedAt by remember { mutableLongStateOf(0L) }

    fun start() {
        failed = false
        val dir = File(context.cacheDir, "voice").apply { mkdirs() }
        val file = File(dir, "voice-${System.currentTimeMillis()}.m4a")
        @Suppress("DEPRECATION")
        val created = MediaRecorder()
        val started =
            runCatching {
                created.setAudioSource(MediaRecorder.AudioSource.MIC)
                created.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                created.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                created.setAudioChannels(1)
                created.setAudioSamplingRate(48_000)
                created.setAudioEncodingBitRate(32_000)
                created.setOutputFile(file.absolutePath)
                created.prepare()
                created.start()
            }
        if (started.isFailure) {
            runCatching { created.release() }
            failed = true
            return
        }
        recorder = created
        output = file
        startedAt = SystemClock.elapsedRealtime()
        elapsed = 0
        recording = true
    }

    fun stop(send: Boolean) {
        val active = recorder ?: return
        val seconds =
            ((SystemClock.elapsedRealtime() - startedAt) / 1000L).toInt().coerceAtLeast(1)
        var usable = true
        runCatching { active.stop() }.onFailure { usable = false }
        runCatching { active.release() }
        recorder = null
        recording = false
        val file = output
        output = null
        if (send && usable && file != null && file.length() > 0L) {
            onSendVoice(file.absolutePath, seconds)
        } else {
            file?.delete()
        }
    }

    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            refused = !granted
            if (granted) start()
        }

    fun onMic() {
        if (!enabled || recording) return
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) {
            refused = false
            start()
        } else {
            permission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            elapsed = ((SystemClock.elapsedRealtime() - startedAt) / 1000L).toInt()
            delay(200)
        }
    }

    if (!recording) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onMic() }, enabled = enabled) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = stringResource(R.string.dialog_voice_record),
                    tint =
                        if (enabled) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                )
            }
        }
        when {
            refused ->
                Text(
                    text = stringResource(R.string.dialog_voice_permission_denied),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                )

            failed ->
                Text(
                    text = stringResource(R.string.dialog_voice_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
                )
        }
        return
    }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.dialog_voice_recording, elapsed / 60, elapsed % 60),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = 8.dp),
        )
        Text(
            text = stringResource(R.string.dialog_voice_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { stop(send = false) }) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.dialog_voice_cancel),
            )
        }
        IconButton(onClick = { stop(send = true) }) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = stringResource(R.string.dialog_voice_send),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
