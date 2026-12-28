package org.monogram.feature.chats.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.monogram.core.common.Outcome
import org.monogram.core.models.ContactEntry
import org.monogram.core.models.PeerId
import org.monogram.core.ui.components.AppModalSheet
import org.monogram.network.bridge.MtprotoClient
import org.monogram.feature.chats.R

/**
 * "New chat" entry point: a sheet with New group, New channel and New message, then a title
 * field plus a contact picker for the two create flows, or the picker alone for a direct chat.
 *
 * State is local to this composable on purpose: the create flows are a short-lived overlay and
 * nothing in them needs to survive process death or reach the chat list store.
 */
private enum class NewChatStep { Menu, Group, Channel, Message }

@Composable
internal fun NewChatFlow(
    client: MtprotoClient,
    onOpenChat: (PeerId) -> Unit,
    onDismiss: () -> Unit,
) {
    var step by remember { mutableStateOf(NewChatStep.Menu) }
    var contacts by remember { mutableStateOf<List<ContactEntry>?>(null) }
    var contactsFailed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Set<PeerId>>(emptySet()) }
    var working by remember { mutableStateOf(false) }
    var createFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        when (val result = client.getContacts()) {
            is Outcome.Ok -> contacts = result.value
            else -> contactsFailed = true
        }
    }

    fun create(group: Boolean) {
        if (working || title.isBlank()) return
        working = true
        createFailed = false
        scope.launch {
            val ids = selected.toList()
            val result =
                if (group) {
                    client.createGroup(title.trim(), ids)
                } else {
                    client.createChannel(title.trim(), about = "", broadcast = true)
                }
            working = false
            when (result) {
                is Outcome.Ok -> onDismiss()
                else -> createFailed = true
            }
        }
    }

    AppModalSheet(onDismissRequest = { if (!working) onDismiss() }) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text =
                    stringResource(
                        when (step) {
                            NewChatStep.Menu -> R.string.chats_new_chat
                            NewChatStep.Group -> R.string.chats_new_group
                            NewChatStep.Channel -> R.string.chats_new_channel
                            NewChatStep.Message -> R.string.chats_new_message
                        },
                    ),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )

            when (step) {
                NewChatStep.Menu -> {
                    SheetRow(stringResource(R.string.chats_new_group)) { step = NewChatStep.Group }
                    SheetRow(stringResource(R.string.chats_new_channel)) { step = NewChatStep.Channel }
                    SheetRow(stringResource(R.string.chats_new_message)) { step = NewChatStep.Message }
                }

                NewChatStep.Group, NewChatStep.Channel -> {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            createFailed = false
                        },
                        singleLine = true,
                        label = { Text(stringResource(R.string.chats_new_chat_title)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (step == NewChatStep.Group) {
                        ContactPicker(
                            contacts = contacts,
                            contactsFailed = contactsFailed,
                            query = query,
                            onQueryChanged = { query = it },
                            selected = selected,
                            onToggle = { peer ->
                                selected = if (peer in selected) selected - peer else selected + peer
                            },
                            multiple = true,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.chats_new_channel_members_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (createFailed) {
                        Text(
                            text = stringResource(R.string.chats_new_chat_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { if (!working) onDismiss() }, enabled = !working) {
                            Text(stringResource(R.string.chats_new_chat_cancel))
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            onClick = { create(group = step == NewChatStep.Group) },
                            enabled = !working && title.isNotBlank(),
                        ) {
                            if (working) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    text =
                                        stringResource(
                                            if (step == NewChatStep.Group) {
                                                R.string.chats_new_group_create
                                            } else {
                                                R.string.chats_new_channel_create
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }

                NewChatStep.Message -> {
                    ContactPicker(
                        contacts = contacts,
                        contactsFailed = contactsFailed,
                        query = query,
                        onQueryChanged = { query = it },
                        selected = selected,
                        onToggle = { peer ->
                            onOpenChat(peer)
                            onDismiss()
                        },
                        multiple = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetRow(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp, horizontal = 4.dp),
    )
}

/**
 * Contact list for the create flows and for a direct chat. Shows a spinner while the account's
 * contacts load and a plain failure line when `contacts.getContacts` did not answer, so an empty
 * list is never mistaken for "this account has no contacts".
 */
@Composable
private fun ContactPicker(
    contacts: List<ContactEntry>?,
    contactsFailed: Boolean,
    query: String,
    onQueryChanged: (String) -> Unit,
    selected: Set<PeerId>,
    onToggle: (PeerId) -> Unit,
    multiple: Boolean,
) {
    if (contactsFailed) {
        Text(
            text = stringResource(R.string.chats_new_chat_contacts_failed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        return
    }
    if (contacts == null) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        }
        return
    }
    if (multiple) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            singleLine = true,
            label = { Text(stringResource(R.string.chats_new_chat_search)) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    val needle = query.trim()
    val shown =
        remember(contacts, needle) {
            if (needle.isEmpty()) {
                contacts
            } else {
                contacts.filter { contact ->
                    contact.title.contains(needle, ignoreCase = true) ||
                        contact.username?.contains(needle, ignoreCase = true) == true
                }
            }
        }
    if (shown.isEmpty()) {
        Text(
            text =
                stringResource(
                    if (needle.isEmpty()) R.string.chats_new_chat_no_contacts else R.string.chats_new_chat_no_matches,
                ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        return
    }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp)
                .verticalScroll(rememberScrollState()),
    ) {
        shown.forEach { contact ->
            val isSelected = contact.peerId in selected
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(contact.peerId) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.title,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    contact.username?.let { username ->
                        Text(
                            text = "@$username",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (multiple) {
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text =
                            if (isSelected) {
                                stringResource(R.string.chats_new_chat_selected)
                            } else {
                                stringResource(R.string.chats_new_chat_select)
                            },
                        style = MaterialTheme.typography.labelMedium,
                        color =
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}
