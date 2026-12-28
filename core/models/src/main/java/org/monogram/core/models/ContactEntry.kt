package org.monogram.core.models

/** One row of the signed-in account's own contact list (`contacts.getContacts`). */
data class ContactEntry(
    val peerId: PeerId,
    val title: String,
    val username: String? = null,
    val kind: String = "",
    val isBot: Boolean = false,
    val isGroup: Boolean = false,
    val isChannel: Boolean = false,
)
