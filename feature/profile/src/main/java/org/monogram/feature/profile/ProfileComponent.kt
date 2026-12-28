package org.monogram.feature.profile

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import org.monogram.core.database.SessionMetadataStore
import org.monogram.core.models.PeerId
import org.monogram.network.bridge.MtprotoClient
import org.monogram.network.http.MediaRepository

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileComponent(
    componentContext: ComponentContext,
    storeFactory: StoreFactory,
    private val client: MtprotoClient,
    sessionStore: SessionMetadataStore?,
    val mediaRepository: MediaRepository?,
    private val peerId: PeerId,
    private val onBack: () -> Unit,
    private val onOpenChat: (PeerId) -> Unit = {},
    private val onOpenProfile: (PeerId) -> Unit = onOpenChat,
) : ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        ProfileStoreFactory(
            storeFactory,
            client,
            sessionStore,
            peerId,
            onChatRemoved = { onBack.invoke() },
        ).create()
    }

    val state: StateFlow<ProfileStore.State> = store.stateFlow

    /** Bridge handle for the add-members sheet, which talks to the ops directly. */
    val bridgeClient: MtprotoClient get() = client

    fun onRefresh() = store.accept(ProfileStore.Intent.Refresh)
    fun onBack() = onBack.invoke()
    fun onMessage() = onOpenChat(peerId)

    fun onOpenPeer(peer: PeerId) = onOpenProfile(peer)

    fun onOpenCommonChat(peer: PeerId) = onOpenChat(peer)

    fun onSelectPanel(panel: ProfilePanel) = store.accept(ProfileStore.Intent.SelectPanel(panel))

    fun onLoadMore(panel: ProfilePanel) = store.accept(ProfileStore.Intent.LoadMore(panel))

    fun onBlock() = store.accept(ProfileStore.Intent.Block)

    fun onUnblock() = store.accept(ProfileStore.Intent.Unblock)

    fun onLeave() = store.accept(ProfileStore.Intent.Leave)

    fun onExportInviteLink() = store.accept(ProfileStore.Intent.ExportInviteLink)

    fun onClearInviteLink() = store.accept(ProfileStore.Intent.ClearInviteLink)

    fun onSaveProfile(
        firstName: String,
        lastName: String,
        about: String,
    ) = store.accept(ProfileStore.Intent.UpdateProfile(firstName, lastName, about))

    fun onSaveUsername(username: String) =
        store.accept(ProfileStore.Intent.UpdateUsername(username))

    fun onUploadPhoto(
        path: String,
        mimeType: String,
        fileName: String,
    ) = store.accept(ProfileStore.Intent.UploadPhoto(path, mimeType, fileName))
}
