package org.monogram.feature.profile.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.monogram.core.models.Profile
import org.monogram.feature.profile.ProfileComponent
import org.monogram.feature.profile.ProfileStore
import org.monogram.feature.profile.R
import java.io.File

/** Profile-level actions the overflow menu offers, each confirmed before it runs. */
private enum class ProfileAction { Block, Leave }

@Composable
internal fun ProfileActionsMenu(
    component: ProfileComponent,
    state: ProfileStore.State,
) {
    val profile = state.profile
    var menuOpen by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<ProfileAction?>(null) }
    var editing by remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val memberChat = profile != null && profile.kind in MemberKinds
    val userChat = profile != null && profile.kind == "user" && !profile.isSelf

    IconButton(onClick = { menuOpen = true }) {
        Icon(
            imageVector = Icons.Outlined.MoreVert,
            contentDescription = stringResource(R.string.profile_action_menu),
        )
    }
    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        if (profile?.isSelf == true) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.profile_action_edit)) },
                onClick = {
                    menuOpen = false
                    editing = true
                },
            )
        }
        if (userChat) {
            val blocked = profile?.blockedByMe == true
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(
                            if (blocked) {
                                R.string.profile_action_unblock
                            } else {
                                R.string.profile_action_block
                            },
                        ),
                    )
                },
                onClick = {
                    menuOpen = false
                    if (blocked) {
                        component.onUnblock()
                    } else {
                        pending = ProfileAction.Block
                    }
                },
            )
        }
        if (memberChat) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.profile_action_leave)) },
                onClick = {
                    menuOpen = false
                    pending = ProfileAction.Leave
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.profile_action_invite_link)) },
                onClick = {
                    menuOpen = false
                    component.onExportInviteLink()
                },
            )
        }
    }
    val title = profile?.title.orEmpty()
    when (pending) {
        ProfileAction.Block -> AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.profile_action_block_confirm, title)) },
            text = { Text(stringResource(R.string.profile_action_block_confirm_hint)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        component.onBlock()
                    },
                ) {
                    Text(stringResource(R.string.profile_action_block))
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(R.string.profile_edit_cancel))
                }
            },
        )

        ProfileAction.Leave -> AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.profile_action_leave_confirm, title)) },
            text = { Text(stringResource(R.string.profile_action_leave_confirm_hint)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        component.onLeave()
                    },
                ) {
                    Text(stringResource(R.string.profile_action_leave))
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(R.string.profile_edit_cancel))
                }
            },
        )

        null -> Unit
    }
    if (editing && profile != null) {
        EditProfileDialog(
            profile = profile,
            saving = state.savingProfile,
            component = component,
            onDismiss = { editing = false },
        )
    }
    state.inviteLink?.let { link ->
        AlertDialog(
            onDismissRequest = component::onClearInviteLink,
            title = { Text(stringResource(R.string.profile_action_invite_link_title)) },
            text = {
                Column {
                    Text(link)
                    Text(
                        text = stringResource(R.string.profile_action_invite_link_hint),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            clipboard.setClipEntry(
                                ClipEntry(android.content.ClipData.newPlainText("text", link)),
                            )
                        }
                        component.onClearInviteLink()
                    },
                ) {
                    Text(stringResource(R.string.profile_action_copy_link))
                }
            },
            dismissButton = {
                TextButton(onClick = component::onClearInviteLink) {
                    Text(stringResource(R.string.profile_action_close))
                }
            },
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: Profile,
    saving: Boolean,
    component: ProfileComponent,
    onDismiss: () -> Unit,
) {
    var firstName by remember(profile.id) { mutableStateOf(profile.title.substringBefore(' ')) }
    var lastName by remember(profile.id) { mutableStateOf(profile.title.substringAfter(' ', "")) }
    var about by remember(profile.id) { mutableStateOf(profile.about.orEmpty()) }
    var username by remember(profile.id) { mutableStateOf(profile.username.orEmpty()) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val picked = copyPickedPhoto(context, uri)
            if (picked != null) {
                component.onUploadPhoto(picked.path, picked.mimeType, picked.fileName)
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text(stringResource(R.string.profile_edit_first_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text(stringResource(R.string.profile_edit_last_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.profile_edit_username)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = about,
                    onValueChange = { about = it },
                    label = { Text(stringResource(R.string.profile_edit_bio)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        enabled = !saving,
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    ) {
                        Text(stringResource(R.string.profile_edit_change_photo))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving && firstName.isNotBlank(),
                onClick = {
                    component.onSaveProfile(firstName, lastName, about)
                    val current = profile.username.orEmpty()
                    if (username.trim() != current) {
                        component.onSaveUsername(username.trim())
                    }
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.profile_edit_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.profile_edit_cancel))
            }
        },
    )
}

private val MemberKinds = setOf("chat", "group", "channel")

private data class PickedPhoto(
    val path: String,
    val mimeType: String,
    val fileName: String,
)

private suspend fun copyPickedPhoto(context: Context, uri: Uri): PickedPhoto? =
    withContext(Dispatchers.IO) {
        val mimeType = context.contentResolver.getType(uri).orEmpty().ifBlank { "image/jpeg" }
        val extension = when {
            mimeType.contains("png") -> "png"
            mimeType.contains("webp") -> "webp"
            else -> "jpg"
        }
        val destination = File(context.cacheDir, "profile-photo-${System.nanoTime()}.$extension")
        val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
        try {
            input.use { source ->
                destination.outputStream().use { target ->
                    source.copyTo(target, DEFAULT_BUFFER_SIZE)
                }
            }
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            destination.delete()
            return@withContext null
        }
        if (destination.length() <= 0L) {
            destination.delete()
            return@withContext null
        }
        PickedPhoto(destination.absolutePath, mimeType, destination.name)
    }
