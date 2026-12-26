package org.monogram.feature.dialog.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import org.monogram.feature.dialog.DialogComponent
import org.monogram.feature.dialog.DialogStore
import org.monogram.feature.dialog.R

/** Chat-level actions the dialog overflow menu offers, each confirmed before it runs. */
private enum class ChatAction { Block, Leave, DeleteChat, ClearHistory }

@Composable
internal fun DialogChatActionsMenu(
    component: DialogComponent,
    state: DialogStore.State,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<ChatAction?>(null) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val privateChat = !state.isSelf && !state.isGroup && !state.isChannel
    val memberChat = state.isGroup || state.isChannel
    val canRevoke = privateChat || state.canDeleteOthers

    IconButton(onClick = { menuOpen = true }) {
        Icon(
            imageVector = Icons.Outlined.MoreVert,
            contentDescription = stringResource(R.string.dialog_action_menu),
        )
    }
    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        if (privateChat) {
            val blocked = state.blockedByMe
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(
                            if (blocked) {
                                R.string.dialog_action_unblock
                            } else {
                                R.string.dialog_action_block
                            },
                        ),
                    )
                },
                onClick = {
                    menuOpen = false
                    if (blocked) {
                        component.onBlockUser()
                    } else {
                        pending = ChatAction.Block
                    }
                },
            )
        }
        if (!state.isSelf) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_action_clear_history)) },
                onClick = {
                    menuOpen = false
                    pending = ChatAction.ClearHistory
                },
            )
        }
        if (memberChat) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_action_leave)) },
                onClick = {
                    menuOpen = false
                    pending = ChatAction.Leave
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_action_invite_link)) },
                onClick = {
                    menuOpen = false
                    component.onExportInviteLink()
                },
            )
        }
        if (!state.isSelf && !state.isChannel) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.dialog_action_delete_chat)) },
                onClick = {
                    menuOpen = false
                    pending = ChatAction.DeleteChat
                },
            )
        }
    }
    when (pending) {
        ChatAction.Block -> AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.dialog_action_block_confirm, state.title)) },
            text = { Text(stringResource(R.string.dialog_action_block_confirm_hint)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        component.onBlockUser()
                    },
                ) {
                    Text(stringResource(R.string.dialog_action_block))
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )

        ChatAction.Leave -> AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.dialog_action_leave_confirm, state.title)) },
            text = { Text(stringResource(R.string.dialog_action_leave_confirm_hint)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        component.onLeaveChat()
                    },
                ) {
                    Text(stringResource(R.string.dialog_action_leave))
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )

        ChatAction.DeleteChat -> AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.dialog_action_delete_confirm, state.title)) },
            text = { Text(stringResource(R.string.dialog_action_delete_confirm_hint)) },
            confirmButton = {
                Column {
                    if (canRevoke) {
                        TextButton(
                            onClick = {
                                pending = null
                                component.onDeleteChat(revoke = true)
                            },
                        ) {
                            Text(stringResource(R.string.dialog_delete_for_everyone))
                        }
                    }
                    TextButton(
                        onClick = {
                            pending = null
                            component.onDeleteChat(revoke = false)
                        },
                    ) {
                        Text(stringResource(R.string.dialog_delete_for_me))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )

        ChatAction.ClearHistory -> AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.dialog_action_clear_confirm)) },
            text = { Text(stringResource(R.string.dialog_action_clear_confirm_hint)) },
            confirmButton = {
                Column {
                    if (canRevoke) {
                        TextButton(
                            onClick = {
                                pending = null
                                component.onClearHistory(revoke = true)
                            },
                        ) {
                            Text(stringResource(R.string.dialog_action_clear_for_everyone))
                        }
                    }
                    TextButton(
                        onClick = {
                            pending = null
                            component.onClearHistory(revoke = false)
                        },
                    ) {
                        Text(stringResource(R.string.dialog_action_clear_for_me))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )

        null -> Unit
    }
    state.inviteLink?.let { link ->
        AlertDialog(
            onDismissRequest = component::onClearInviteLink,
            title = { Text(stringResource(R.string.dialog_action_invite_link_title)) },
            text = {
                Column {
                    Text(link)
                    Text(
                        text = stringResource(R.string.dialog_action_invite_link_hint),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            clipboard.setClipEntry(
                                ClipEntry(
                                    android.content.ClipData.newPlainText("text", link),
                                ),
                            )
                        }
                        component.onClearInviteLink()
                    },
                ) {
                    Text(stringResource(R.string.dialog_action_copy_link))
                }
            },
            dismissButton = {
                TextButton(onClick = component::onClearInviteLink) {
                    Text(stringResource(R.string.dialog_action_close))
                }
            },
        )
    }
}
