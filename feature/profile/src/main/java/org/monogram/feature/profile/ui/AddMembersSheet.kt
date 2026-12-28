package org.monogram.feature.profile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import org.monogram.feature.profile.R
import org.monogram.network.bridge.MtprotoClient

/** What the add-members sheet is allowed to report back. */
internal sealed interface AddMembersResult {
    /** Everyone picked was added; the caller reloads the member list. */
    data object Added : AddMembersResult

    /** Some of the picks did not go through. [added] of [total] were added. */
    data class Partial(
        val added: Int,
        val total: Int,
    ) : AddMembersResult

    /** The server refused because this account does not administer the chat. */
    data object AdminsOnly : AddMembersResult

    /** Anything else: the sheet says so plainly and stays open. */
    data object Failed : AddMembersResult
}

/**
 * Picks contacts and adds them to an existing group or channel.
 *
 * A basic group takes one `messages.addChatUser` per person, so the result is reported as a count
 * rather than as success: three picks where the second is refused must not read as "added".
 */
@Composable
internal fun AddMembersSheet(
    client: MtprotoClient,
    chatId: PeerId,
    basicGroup: Boolean,
    onDismiss: () -> Unit,
    onAdded: () -> Unit,
) {
    var contacts by remember { mutableStateOf<List<ContactEntry>?>(null) }
    var contactsFailed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Set<PeerId>>(emptySet()) }
    var working by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<AddMembersResult?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        when (val loaded = client.getContacts()) {
            is Outcome.Ok -> contacts = loaded.value
            else -> contactsFailed = true
        }
    }

    fun add() {
        if (working || selected.isEmpty()) return
        working = true
        result = null
        scope.launch {
            val ids = selected.toList()
            val outcome: AddMembersResult =
                if (basicGroup) {
                    var added = 0
                    var adminsOnly = false
                    ids.forEach { member ->
                        when (val single = client.addGroupMember(chatId, member)) {
                            is Outcome.Ok -> added += 1
                            is Outcome.Err -> if (single.message.orEmpty().contains("ADMIN_REQUIRED", ignoreCase = true)) {
                                adminsOnly = true
                            }
                        }
                    }
                    when {
                        added == ids.size -> AddMembersResult.Added
                        added > 0 -> AddMembersResult.Partial(added, ids.size)
                        adminsOnly -> AddMembersResult.AdminsOnly
                        else -> AddMembersResult.Failed
                    }
                } else {
                    when (val invited = client.inviteChannelMembers(chatId, ids)) {
                        is Outcome.Ok -> AddMembersResult.Added
                        is Outcome.Err ->
                            if (invited.message.orEmpty().contains("ADMIN_REQUIRED", ignoreCase = true)) {
                                AddMembersResult.AdminsOnly
                            } else {
                                AddMembersResult.Failed
                            }
                    }
                }
            working = false
            result = outcome
            if (outcome is AddMembersResult.Added) onAdded()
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
                text = stringResource(R.string.profile_add_members),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )

            when {
                contactsFailed -> PlainLine(stringResource(R.string.profile_add_members_contacts_failed), true)

                contacts == null ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    }

                else -> {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        label = { Text(stringResource(R.string.profile_add_members_search)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val needle = query.trim()
                    val shown =
                        remember(contacts, needle) {
                            val all = contacts.orEmpty()
                            if (needle.isEmpty()) {
                                all
                            } else {
                                all.filter { contact ->
                                    contact.title.contains(needle, ignoreCase = true) ||
                                        contact.username?.contains(needle, ignoreCase = true) == true
                                }
                            }
                        }
                    if (shown.isEmpty()) {
                        PlainLine(
                            stringResource(
                                if (needle.isEmpty()) {
                                    R.string.profile_add_members_no_contacts
                                } else {
                                    R.string.profile_add_members_no_matches
                                },
                            ),
                            false,
                        )
                    } else {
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
                                            .clickable {
                                                selected =
                                                    if (isSelected) {
                                                        selected - contact.peerId
                                                    } else {
                                                        selected + contact.peerId
                                                    }
                                            }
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
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text =
                                            stringResource(
                                                if (isSelected) {
                                                    R.string.profile_add_members_selected
                                                } else {
                                                    R.string.profile_add_members_select
                                                },
                                            ),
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
                    }
                }
            }

            when (val shown = result) {
                null -> Unit
                is AddMembersResult.AdminsOnly -> PlainLine(stringResource(R.string.profile_add_members_admins_only), false)
                is AddMembersResult.Failed -> PlainLine(stringResource(R.string.profile_add_members_failed), true)
                is AddMembersResult.Partial ->
                    PlainLine(
                        stringResource(R.string.profile_add_members_partial, shown.added, shown.total),
                        false,
                    )

                is AddMembersResult.Added -> Unit
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = { if (!working) onDismiss() }, enabled = !working) {
                    Text(stringResource(R.string.profile_add_members_cancel))
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { add() }, enabled = !working && selected.isNotEmpty()) {
                    if (working) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.profile_add_members_confirm))
                    }
                }
            }
        }
    }
}

/** An informational line in the sheet: a refusal here is a fact about the chat, not an app error. */
@Composable
private fun PlainLine(
    text: String,
    error: Boolean,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color =
            if (error) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        modifier = Modifier.padding(vertical = 4.dp),
    )
}
