package org.monogram.network.bridge.chat

import org.monogram.core.common.Outcome
import org.monogram.core.models.Chat
import org.monogram.core.models.Folder
import org.monogram.core.models.ForumTopicsPage
import org.monogram.core.models.PeerId
import org.monogram.network.bridge.DialogPage

/**
 * Outcome of a history deletion. [complete] is false when the server still reported history
 * behind the same boundary after the page cap, so part of the chat was left behind.
 */
data class HistoryDeletion(
    val complete: Boolean,
)

data class JoinMembership(
    val joined: Boolean,
    val canSendPlain: Boolean,
    val canSendPhotos: Boolean,
    val canSendPolls: Boolean = false,
)

interface ChatOps {
    suspend fun getChats(): Outcome<List<Chat>>

    suspend fun getChatsPage(): Outcome<DialogPage> = getChats().withoutDialogOffset()

    suspend fun loadMoreChats(
        offsetDate: Int,
        offsetId: Int,
        offsetPeerId: Long,
    ): Outcome<List<Chat>>

    suspend fun getFolders(): Outcome<List<Folder>>

    suspend fun getFolderDialogs(ids: List<PeerId>): Outcome<List<Chat>> = Outcome.Ok(emptyList())

    suspend fun updateFolder(folder: Folder): Outcome<Unit> = Outcome.Err("unsupported")

    suspend fun deleteFolder(id: Int): Outcome<Unit> = Outcome.Err("unsupported")

    suspend fun updateFolderOrder(order: List<Int>): Outcome<Unit> = Outcome.Err("unsupported")

    /**
     * One page of a folder's dialogs (`messages.getDialogs` with `folder_id`).
     * The main list keeps using [loadMoreChats]; a folder pages its own stream so a rule-based
     * folder can grow past whatever the main page happened to contain.
     */
    suspend fun loadMoreFolderChats(
        folderId: Int,
        offsetDate: Int,
        offsetId: Int,
        offsetPeerId: Long,
    ): Outcome<List<Chat>> = Outcome.Err("unsupported")

    suspend fun loadMoreFolderChatsPage(
        folderId: Int,
        offsetDate: Int,
        offsetId: Int,
        offsetPeerId: Long,
    ): Outcome<DialogPage> = loadMoreFolderChats(folderId, offsetDate, offsetId, offsetPeerId).withoutDialogOffset()

    suspend fun loadDialogCatalogPage(
        folderId: Int,
        offsetDate: Int,
        offsetId: Int,
        offsetPeerId: Long,
    ): Outcome<DialogPage> = loadMoreFolderChatsPage(folderId, offsetDate, offsetId, offsetPeerId)

    suspend fun readHistory(
        chatId: PeerId,
        maxId: Int,
    ): Outcome<Unit>

    /** https://core.telegram.org/method/messages.markDialogUnread */
    suspend fun markDialogUnread(
        chatId: PeerId,
        unread: Boolean,
    ): Outcome<Unit> = Outcome.Err("unsupported")

    suspend fun readDiscussion(
        chatId: PeerId,
        msgId: Int,
        readMaxId: Int,
    ): Outcome<Unit> = Outcome.Err("unsupported")

    suspend fun setTyping(
        chatId: PeerId,
        typing: Boolean,
    ): Outcome<Unit>

    suspend fun updateStatus(offline: Boolean): Outcome<Unit> = Outcome.Ok(Unit)

    suspend fun getForumTopics(
        chatId: PeerId,
        offsetDate: Int = 0,
        offsetId: Int = 0,
        offsetTopic: Int = 0,
        limit: Int = 40,
    ): Outcome<ForumTopicsPage> = Outcome.Err("unsupported")

    suspend fun getForumTopicsById(
        chatId: PeerId,
        topicIds: List<Int>,
    ): Outcome<ForumTopicsPage> = Outcome.Err("unsupported")

    /** Hide or unhide the General topic. https://core.telegram.org/method/messages.editForumTopic */
    suspend fun editForumTopicHidden(
        chatId: PeerId,
        topicId: Int,
        hidden: Boolean,
    ): Outcome<Unit> = Outcome.Err("unsupported")

    suspend fun getGroupAdminTags(chatId: PeerId): Outcome<Map<PeerId, String>> = Outcome.Ok(emptyMap())

    suspend fun joinChat(chatId: PeerId): Outcome<JoinMembership> = Outcome.Err("unsupported")

    suspend fun noteLocalChat(chat: Chat) = Unit

    suspend fun unblockUser(chatId: PeerId): Outcome<Unit> = Outcome.Err("unsupported")

    /** https://core.telegram.org/method/contacts.block */
    suspend fun blockUser(chatId: PeerId): Outcome<Unit> = Outcome.Err("unsupported")

    /** `channels.leaveChannel` for channels and `messages.deleteChatUser` for groups. */
    suspend fun leaveChat(chatId: PeerId): Outcome<Unit> = Outcome.Err("unsupported")

    /** `messages.deleteHistory` for a dialog the account drops from its list. */
    suspend fun deleteChat(chatId: PeerId, revoke: Boolean): Outcome<HistoryDeletion> =
        Outcome.Err("unsupported")

    /** `messages.clearHistory` / `channels.deleteHistory`, keeping the dialog. */
    suspend fun clearHistory(chatId: PeerId, revoke: Boolean): Outcome<HistoryDeletion> =
        Outcome.Err("unsupported")

    /** `messages.createChat` with the first members. */
    suspend fun createGroup(
        title: String,
        memberIds: List<PeerId>,
    ): Outcome<Unit> = Outcome.Err("unsupported")

    /** `channels.createChannel`; `broadcast` false creates a megagroup. */
    suspend fun createChannel(
        title: String,
        about: String,
        broadcast: Boolean,
        memberIds: List<PeerId> = emptyList(),
    ): Outcome<PeerId> = Outcome.Err("unsupported")

    /** `messages.addChatUser` for a basic group. */
    suspend fun addGroupMember(
        chatId: PeerId,
        userId: PeerId,
    ): Outcome<Unit> = Outcome.Err("unsupported")

    /** `channels.inviteToChannel` for a channel or megagroup. */
    suspend fun inviteChannelMembers(
        chatId: PeerId,
        memberIds: List<PeerId>,
    ): Outcome<Unit> = Outcome.Err("unsupported")

    /** `messages.exportChatInvite` for a group or channel. */
    suspend fun exportInviteLink(chatId: PeerId): Outcome<String> = Outcome.Err("unsupported")
}

private fun Outcome<List<Chat>>.withoutDialogOffset(): Outcome<DialogPage> =
    when (this) {
        is Outcome.Ok -> Outcome.Ok(DialogPage(value, nextOffset = null))
        is Outcome.Err -> this
    }
