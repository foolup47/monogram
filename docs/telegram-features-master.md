# كتالوج مميزات تليجرام الكامل، مع Graph Messenger وTelegram X

## ما هذا الملف

هذا هو المستند المرجعي الوحيد للعمل على نسخة Monogram المتفرعة. يجيب سؤالًا واحدًا: ما المميزات التي يجب أن توجد، وما الموجود منها اليوم، وبأي كلفة، وبأي ترتيب.

ثلاث طبقات مرجعية، لا مصدر واحد:

1. **عميل تليجرام الرسمي لأندرويد** هو الأساس، وهو أكبر مجموعة مميزات في الثلاثة.
2. **Graph Messenger** نسخة متفرعة من العميل الرسمي نفسه، فأساسه هو الأساس، وفوقه طبقة إضافية هي قيمته الحقيقية.
3. **Telegram X** يغطي جزءًا من الأساس، وانفراداته إدارية وتشخيصية أكثر منها اجتماعية.

## كيف تقرأه

- **الجزء الأول** أساس تليجرام الرسمي، 22 قسمًا، كل صف ميزة واحدة. عمود الحالة يحمل الدليل من شجرة Monogram، وعمود الملاحظة يُملأ فقط عند الحالة `جزئي` أو `غير مؤكد` أو حين يفعل Monogram الشيء بطريقة مختلفة.
- **الجزء الثاني** طبقة Graph Messenger، وفيه عمود رابع للكلفة، لأنه حيث حُكمت الكلفة صفًا بصف. أما صفوف الأساس فكلفتها في الجزء الخامس بالمجموعة لا صفًا بصف، لأنها بنود بناء كبيرة تُخطَّط كوحدات.
- **الجزء الثالث** ما ينفرد به Telegram X، والرابع ما ينفرد به Monogram.
- **الجزء الخامس** هو خطة العمل: الدفعات مرتبة بالكلفة لا بالمصدر، وكل بند فيها محال إلى القسم الذي يشرحه.
- **الجزء الأخير** بصمات المصادر، ثم ما لم أستطع تأكيده، ثم روابط المصادر.

معاني الحالة: `نعم` موجودة وتعمل، `جزئي` موجودة ناقصة، `لا` غير موجودة، `غير مؤكد` لم أستطع إثباتها أو نفيها.

معاني الكلفة: `شاشة` واجهة فوق بيانات موجودة أصلًا في `network/bridge`، و`نداء خدمة` يحتاج دالة MTProto جديدة أو جدولًا محليًا صغيرًا، و`معماري` يحتاج نظامًا فرعيًا جديدًا مثل تخزين مشفّر أو معالجة صوت أو خدمة خلفية أو مدفوعات.

كل الأحكام مأخوذة من الشجرات نفسها لا من الذاكرة. الصفوف التي حالتها `لا` تذكر غالبًا ملف العميل الرسمي الذي يثبت أن المرجع يملكها فعلًا.


## الجزء الأول: أساس تليجرام الرسمي

العميل الرسمي عند الإصدار 13.4.6 (7421). الترتيب من الحساب إلى المنصات. هذا هو الأساس الذي لا معنى للطبقة فوقه بدونه.


### 1. الحساب وتسجيل الدخول

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| تسجيل الدخول برقم الهاتف وكود التحقق | نعم · `feature/auth/AuthScreen.kt`, `AuthOtpField.kt` | — |
| اختيار الدولة وبادئة الرقم | نعم · `feature/auth/PhoneInput.kt`, `AuthPhoneStep.kt` | — |
| إعادة إرسال الكود | نعم · `AuthStore.resend` عبر `SessionOps.resendAuthCode` | — |
| التحقق بخطوتين عند الدخول (كلمة مرور SRP) | نعم · `AuthPasswordField.kt`, `SessionOps.checkPassword` | — |
| الدخول بكود QR | نعم · `AuthQrScreen.kt`, `SessionOps.exportLoginToken/pollLoginToken` | — |
| الدخول بـ Passkey | نعم · `network/bridge/session/Passkeys.kt` (أُضيف في 0.4.3) | — |
| الدخول بالبريد الإلكتروني | غير مؤكد · لا أثر في `AuthStore.kt`، والرسمي فيه `LoginActivity.java` | قد يكون مدعومًا على مستوى الخادم فقط |
| تفعيل التحقق بخطوتين من داخل التطبيق | لا · الرسمي: `TwoStepVerificationSetupActivity.java` | `checkPassword` يُستخدم للدخول فقط |
| تغيير رقم الهاتف | لا · X: `SettingsPhoneController.java`، والرسمي يتولاها داخل `SettingsActivity.java` | — |
| حذف الحساب نهائيًا | لا · الرسمي: `LogoutActivity.java`, X: `EditDeleteAccountReasonController.java` | — |
| تسجيل الخروج | غير مؤكد · يوجد نداء `auth.logOut` في `SessionCore.kt:1420`، ولا صفحة خروج في `SettingsPage.kt` | قد يكون في قائمة الحساب `AccountMenuItem.kt` |
| إدارة الجلسات والأجهزة النشطة | نعم · `feature/settings/ui/DevicesSettings.kt` | — |
| إدارة Passkeys | نعم · `feature/settings/ui/PasskeysSettings.kt` | — |
| المواقع المتصلة (Active sessions/websites) | لا · X: `SettingsWebsitesController.java` | — |
| تنبيه الحساب المجمّد | لا · الرسمي: `AccountFrozenAlert.java` | — |
| الدخول على Wear OS | لا · الرسمي: `WearAuthSheet.java` | — |
| شارة بريميوم في الاسم والملف | لا · الرسمي: `PremiumPreviewFragment.java`, `UnlockPremiumView.java` | — |


### 2. قائمة المحادثات

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| قائمة المحادثات مع آخر رسالة | نعم · `feature/chats/ui/ChatRows.kt`, `ChatsLazyList.kt` | — |
| مجلدات المحادثات | نعم · `feature/folders/FoldersStore.kt`, `feature/chats/FolderMembership.kt` | — |
| شريط شرائح المجلدات أعلى القائمة | نعم · `feature/chats/FolderChips.kt` | — |
| الأرشيف | نعم · `ARCHIVE_FOLDER_ID` في `core/models`, نص `chats_folder_archive` | — |
| تثبيت محادثة | نعم · `ChatsStore` مع `chats_pinned` | — |
| كتم محادثة ومؤقت الكتم | نعم · `feature/chats/EffectiveMute.kt` | — |
| تعليم كمقروء أو غير مقروء | نعم · `markDialogUnread`, `chats_mark_unread` | — |
| عدادات غير المقروء والإشارات والتفاعلات | نعم · `ChatUnreadBadgesTest`, `UnreadMentions`, `UnreadReactions` | — |
| المسودات السحابية بين الأجهزة | نعم · `DialogDrafts.kt`, `CloudDraftSync.kt` | — |
| مؤشر الكتابة | نعم · `MtprotoUpdate.PeerTyping`, `TypingStatus.kt` | — |
| حالة الاتصال والشبكة | نعم · `network/bridge/ConnectionStatus.kt` | — |
| حالة الاتصال بالبروكسي | نعم · نص `chats_connecting_to_proxy`, `ProxyHealthMonitor.kt` | — |
| سحب المحادثة للأرشفة أو الكتم | جزئي · `FolderSwipe.kt` للمجلدات، ولا إعداد لسحب المحادثة | الرسمي فيه `SwipeGestureSettingsView.java` |
| معاينة المحادثة (chat preview) | لا · مسألة #105 مفتوحة | — |
| تبويبات رئيسية قابلة للتبديل | لا · الرسمي: `MainTabsActivity.java`, `MainTabsLayout` | — |
| شرائح القصص أعلى القائمة | لا · الرسمي: `ui/Stories/DialogStoriesCell.java` | — |
| تبويب الأخبار | لا · الرسمي: `NewsActivity.java` | ميزة جديدة في 13.x |
| اختصارات محادثة على الشاشة الرئيسية | لا · مسألة #353 مفتوحة | — |
| ويدجت قائمة المحادثات | لا · مسألة #353 مفتوحة، الرسمي: `ChatsWidgetConfigActivity.java` | — |


### 3. المراسلة

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| إرسال نص واستقباله | نعم · `MessageOps.sendText`, تحديث `NewMessage` | — |
| تنسيق النص (عريض، مائل، كود، اقتباس) | نعم · `ui/MessageMarkup.kt`, نصوص `dialog_format_*` | — |
| سبويلر | نعم · نص `dialog_format_spoiler`, `MessageEntities.kt` | — |
| الرد والاقتباس | نعم · `MessageReplyQuote.kt` | — |
| السحب للرد | نعم · `SwipeToReply.kt` | — |
| إعادة التوجيه | نعم · `forwardMessage(s)`, `ForwardPicker.kt` | — |
| إعادة التوجيه بإخفاء المرسل | غير مؤكد · لا خيار ظاهر في `ForwardPicker.kt` | — |
| تعديل الرسائل | نعم · `MessageOps.editText` | — |
| الحذف للجميع أو لي | نعم · `deleteMessage`, نصوص `dialog_delete_for_everyone` | — |
| تثبيت الرسائل وقائمتها | نعم · `getPinnedMessages`, `PinnedSurfaces.kt` | — |
| الرسائل المجدولة وقائمتها | نعم · `feature/dialog/scheduled/ScheduledQueueScreen.kt` | — |
| الرسائل الصامتة | نعم · `SendOptionsMenu.kt`, `SendOptionsMapping.kt` | — |
| الرسائل ذاتية الحذف وTTL | لا · الرسمي: `AutoDeleteMessagesActivity.java` | — |
| التفاعلات على الرسائل | نعم · `ui/ReactionBar.kt`, `getReactionUsers` | — |
| التفاعل بالنقر المزدوج | غير مؤكد · الرسمي: `ReactionsDoubleTapManageActivity.java` | لم أجد إعدادًا مطابقًا |
| التفاعلات المخصصة | لا · الرسمي: `ChatCustomReactionsEditActivity.java` | — |
| تأثيرات الرسائل | لا · الرسمي: `EditTextEffects.java`, `FireworksEffect.java` | — |
| التعليقات على منشورات القنوات | نعم · `ui/CommentFooter.kt`, `getDiscussionMessage` | — |
| الردود المتسلسلة | نعم · `getReplies`, `getNewerRepliesPage` | — |
| المواضيع في المجموعات | جزئي · `store/DialogForum.kt`, `ui/TopicsContent.kt`، والمسألتان #330 و#376 مفتوحتان | بلا تبويبات وبلا ترتيب زمني صحيح |
| الاستفتاءات | نعم · `sendPollWithOptions`, `sendPollVote`, `closePoll` | — |
| اختبارات الاستفتاء (Quiz) | غير مؤكد · نص `dialog_poll_quiz` موجود، ولا دليل على إنشاء اختبار | — |
| قوائم المهام (Checklists) | نعم · `sendChecklistWithOptions`, `appendChecklistItems`, اختبارات `ChecklistCreation` | ميزة حديثة في الرسمي أيضًا: `TodoItemMenu.java` |
| النرد والرموز العشوائية | نعم · `sendDiceWithOptions`, نص `dialog_dice_result` | — |
| الألعاب داخل تليجرام | لا · الرسمي: `GameController` في X، و`PlayingGameDrawable.java` | — |
| مشاركة الموقع | نعم · `sendLocation`, `LocationPickerSheet.kt` | — |
| الموقع المباشر | نعم · `sendLocationWithOptions`, `LiveLocationNotices.kt` | — |
| إرسال جهة اتصال | نعم · `sendContactWithOptions` | — |
| الرسائل الصوتية (إرسال) | لا · لا صلاحية RECORD_AUDIO، ولا MediaRecorder، ولا `sendVoice` | التشغيل فقط، وإصدار 0.4.1 يذكر "voice message playback" |
| الرسائل الصوتية (تشغيل) | نعم · `ui/AudioMessagePlayback.kt`, `PanelPlayback.kt` | — |
| الفيديو الدائري (إرسال) | غير مؤكد · `VideoNoteBubble.kt` للتشغيل، ولا أثر لإرسال | — |
| الفيديو الدائري (تشغيل) | نعم · `ui/VideoNoteBubble.kt` | — |
| الصور والفيديو | نعم · `sendUploadedMedia`, `AttachGallery.kt` | — |
| الملفات والمستندات | نعم · `sendUploadedMedia`, `FileBubbles.kt` | — |
| الألبومات | نعم · `sendUploadedAlbum`, `ui/AlbumMosaic.kt` | — |
| GIF والملصقات في الرسالة | نعم · `GifMosaic.kt`, `sendSticker`, `StickerPlayer.kt` | — |
| الإيموجي المخصص | نعم · `ui/CustomEmoji.kt`, `getEmojiStickers` | — |
| معاينة الروابط | نعم · `DialogLinkPreview.kt`, `WebpagePreviewCard.kt` | — |
| Instant View | نعم · `ui/InstantViewController.kt` وأحد عشر ملفًا مرافقًا | الرسمي عنده أيضًا في `iv/` |
| ترجمة الرسائل | نعم · `translateMessageTexts` في `TextToolsApi.kt` (0.6.0) | — |
| ملخص الرسائل | نعم · `summarizeMessageText` (0.6.0) | — |
| نسخ الصوت إلى نص (Transcribe) | لا · الرسمي: `TranscribeButton.java` | — |
| الإشارة إلى مستخدم (@) | نعم · `DialogMentions.kt`, `MentionOverlay.kt` | — |
| الهاشتاق | جزئي · تمييز في `MessageEntities.kt` فقط، والرسمي فيه `HashtagActivity.java` | لا شاشة بحث بالهاشتاق |
| الانتقال إلى تاريخ | نعم · `dialog_jump_date`, `dialog_jump_confirm` | — |
| البحث داخل المحادثة مع فلاتر | نعم · `searchMessages`, `searchMessagesFiltered` | — |
| تحديد الكل والنسخ واللصق | نعم · `dialog_select_all`, `dialog_copy_selected`, `dialog_paste` | — |
| الإرسال باسم قناة | لا · مسألة #272 مفتوحة، الرسمي: `SenderSelectPopup.java` | — |
| الردود السريعة | لا · الرسمي: `QuickRepliesActivity.java` | — |
| الرسائل المحفوظة | نعم · نص `chats_saved_messages` | كدردشة مع النفس |
| إشعارات القراءة | نعم · `DialogReadReceipts.kt`, `readReceiptConfig` | — |
| رابط الرسالة ونسخه | نعم · `TelegramLinks.kt`, `dialog_copy` | — |
| تعديل الوسائط بعد الإرسال | نعم · `replaceUploadedMedia` (0.4.3) | — |
| اختيار شكل معاينة الرابط قبل الإرسال | نعم · نص `dialog_link_preview_choice` | — |
| محرر Markdown كامل | نعم · `ui/MarkdownEditor.kt`, `ComposerMarkdown.kt` | — |


### 4. الوسائط والتخزين

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| عارض الصور مع التكبير | نعم · `ui/MessageMediaViewer.kt`, `MediaViewerPages.kt` | — |
| مشغل فيديو داخلي | نعم · `ui/VideoPlayer.kt`, `ChatInlineVideo.kt` | — |
| سرعات التشغيل | نعم · `MediaPlaybackSession.kt` | — |
| اختيار جودة التنزيل | نعم · `VideoQuality.kt`, `DialogMediaSendOptions.kt` | — |
| ضغط الفيديو قبل الإرسال | نعم · `ui/VideoCompress.kt` | — |
| تحميل مع تقدم وإلغاء وإعادة محاولة | نعم · `DialogDownloads.kt`, `downloadMessageMediaChunk` | — |
| تنزيل تلقائي لكل نوع شبكة | نعم · `SettingsAutoDownload.kt` | — |
| إدارة التخزين والكاش | نعم · `SettingsData.kt`, `CacheClear.kt`, `StorageRing.kt` | — |
| حفظ الوسائط في المعرض | نعم · `MediaShareActions.kt`, اختبار `MessageMediaViewerSaverTest` | — |
| مشغل صوت في الخلفية | نعم · `MonogramMediaSessionService.kt` | — |
| محرر صور وقص قبل الإرسال | لا · الرسمي: `PhotoCropActivity.java`, `PhotoFilterView.java` | — |
| صانع صور رمزية (Avatar constructor) | لا · الرسمي: `AvatarConstructorFragment.java` | — |
| الصور الحية والفيديو القصير | غير مؤكد · الرسمي: `MotionPhotoDrawable.java`, `LivePhotoButton.java` | — |
| مشغل ويب للفيديو المضمّن | لا · الرسمي: `WebPlayerView.java` | — |
| بث مباشر RTMP | لا · الرسمي: `RtmpStreamActivity.java` | — |


### 5. المجموعات

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| إنشاء مجموعة | لا · لا `createChat` ولا `messages.createChat` في `ChatOps.kt` | الرسمي: `GroupCreateActivity.java` |
| إنشاء مجموعة وإضافة أول أعضاء | لا · الرسمي: `GroupCreateFinalActivity.java` | — |
| إضافة أعضاء إلى مجموعة | لا · `messages.addChatUser` في تعليق فقط (`MtprotoNative.kt:830`) | — |
| دعوة عبر رابط | لا · لا `exportChatInvite`، والانضمام برابط مدعوم عبر `TelegramLinks.kt` | — |
| طلبات الانضمام | لا · الرسمي: `MemberRequestsActivity.java`, X: `ChatJoinRequestsController` | — |
| قائمة الأعضاء | نعم · `getProfileMembers`, `ProfileMembers.kt` | — |
| وسوم المشرفين | نعم · `getGroupAdminTags` | — |
| صلاحيات المشرفين وتعديلها | لا · الرسمي: `ChatRightsEditActivity.java`, `ChatUsersActivity.java` | — |
| حظر أو تقييد عضو | لا · `adminRights` مذكور في كتالوج الأخطاء فقط | — |
| مغادرة المجموعة | لا · لا `leaveChat` في `ChatOps.kt` | — |
| الوضع البطيء | لا · الرسمي: `BasePermissionsActivity.java` | — |
| مكالمة جماعية داخل المجموعة | لا · الرسمي: `GroupCallActivity.java` | — |
| إحصاءات المجموعة | لا · الرسمي: `StatisticActivity.java` | — |
| سجل الأحداث الحديثة | لا · الرسمي: `ChannelAdminLogActivity.java` | — |
| تحويل إلى مجموعة خارقة | لا · الرسمي: `GigagroupConvertAlert.java` | — |


### 6. القنوات

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| إنشاء قناة | لا · لا `channels.createChannel` في الكود | الرسمي: `ChannelCreateActivity.java` |
| إدارة القناة (الاسم، الوصف، الصورة) | لا · لا `updateProfile`-شبيه للقنوات | — |
| سجل الأحداث | لا · الرسمي: `ChannelAdminLogActivity.java` | — |
| إحصاءات القناة | لا · الرسمي: `StatisticActivity.java` | — |
| مراجعة المنشورات المقترحة | لا · الرسمي: `PostSuggestionsEditActivity.java` | — |
| دردشة مرتبطة | لا · الرسمي: `EditLinkedChatController` في X | — |
| تعليقات على المنشورات | نعم · `CommentFooter.kt` | — |
| توقيع المنشور | لا · الرسمي: `ChatEditTypeActivity.java` | — |
| تحقيق الدخل والإعلانات | لا · الرسمي: `ChannelMonetizationLayout.java`, `RevenueSharingAdsInfoBottomSheet.java` | — |
| التعزيزات (Boosts) | لا · الرسمي: `BoostsActivity.java` | — |
| المسابقات والهدايا (Giveaways) | لا · الرسمي: `ui/Gifts` و`Giveaway` في الرسمي | — |
| برنامج الشراكة (Affiliate) | لا · الرسمي: `AffiliateProgramFragment.java` | — |
| المحتوى المقيّد في القناة | لا · X: `SharedRestrictionController.java` | — |


### 7. المحادثات السرية

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| بدء محادثة سرية | لا · صفر نتائج لـ secretChat/encryptedChat | الرسمي يدعمها داخل `ChatActivity.java` |
| مؤقت الحذف في المحادثة السرية | لا | — |
| تحذير لقطة الشاشة | لا | — |
| عارض الوسائط السرية | لا · الرسمي: `SecretMediaViewer.java` | — |
| مشغل الصوت السري | لا · الرسمي: `SecretVoicePlayer.java` | — |
| مكالمة سرية | لا | — |
| مفتاح التشفير المرئي (بصمة الإيموجي) | لا · X: `EncryptionKeyController.java` | — |


### 8. المكالمات

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| مكالمة صوتية فردية | لا · المسألتان #383 و#319 مفتوحتان، ولا `phone.*` في الكود | الرسمي: `VoIPFragment.java` |
| مكالمة فيديو | لا | — |
| مشاركة الشاشة | لا | — |
| مكالمة جماعية | لا · الرسمي: `GroupCallActivity.java` | — |
| البث المباشر ومشاهدته | لا · الرسمي: `RtmpStreamActivity.java`, `ui/VoiceLive` | — |
| سجل المكالمات | لا · الرسمي: `CallLogActivity.java`, X: `CallListController` | — |
| أزرار الكتم ومكبر الصوت والسماعة | لا | — |
| تحويل مكالمة إلى فيديو | لا | — |


### 9. القصص (Stories)

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| نشر قصة | لا · الرسمي: `ui/Stories/StoryRecorder.java` | Monogram فيه اسم قناة إشعار فقط (`NotificationChannels.kt:25`) |
| عارض القصص | لا · الرسمي: `ui/Stories/StoryViewer.java` | — |
| خصوصية القصص والاستثناءات | لا · الرسمي: `StoryPrivacyBottomSheet.java` | — |
| وضع التخفي (Stealth mode) | لا · الرسمي: `StealthModeAlert.java` | — |
| التفاعلات على القصص | لا · الرسمي: `StoriesLikeButton.java` | — |
| القصص المباشرة | لا · الرسمي: `LiveStoryPipContent.java` | — |
| أرشيف القصص والتمييز | لا · الرسمي: `SelfStoryViewsPage.java` | — |
| القصص على الملف الشخصي | لا · الرسمي: `ProfileStoriesView.java` | — |
| كتم إشعارات القصص | جزئي · `NotificationPolicy.kt` يقرأ `storiesMuted` | علم فقط بلا قصص |


### 10. الملف الشخصي وجهات الاتصال

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| عرض الملف الشخصي | نعم · `ProfileContent.kt`, `ProfileHeader.kt` | — |
| الوسائط المشتركة | نعم · `ProfileSharedMedia.kt` | — |
| المحادثات والقنوات المشتركة | نعم · `getCommonChats` | — |
| تعديل الاسم | لا · لا `updateProfile` في الكود | — |
| تعديل النبذة | لا | — |
| تعديل اسم المستخدم | لا | — |
| تغيير الصورة الشخصية | لا · لا `setProfilePhoto` | — |
| عيد الميلاد | لا · الرسمي: `ProfileBirthdayEffect.java`, `SuggestBirthdayActionLayout` | — |
| جهات الاتصال: قائمة مستقلة | لا · لا شاشة جهات اتصال، فقط `contactsSearch` | — |
| مزامنة دفتر هاتف الجهاز | لا · لا READ_CONTACTS في أي manifest، والمسألة #93 مفتوحة | — |
| إضافة جهة اتصال بالرقم | غير مؤكد · `importContacts` موجود في `MessageOps.kt` ويُستخدم في `DialogContactImport.kt` | الاستخدام المؤكد هو حفظ جهة مستلمة |
| دعوة أصدقاء | لا · الرسمي: `InviteContactsActivity.java` | — |
| رمز QR للملف الشخصي | لا · الرسمي: `QrShareActivity.java` | — |
| حزم الهدايا في الملف | لا · الرسمي: `ui/Gifts/AcquiredGiftsSheet.java`, `GiftAuctionController.java` | — |
| الموسيقى في الملف | لا · الرسمي: `ProfileMusicView.java` | — |
| قائمة المحظورين | لا · يوجد `unblockUser` فقط | — |


### 11. الخصوصية والأمان

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| صفحة الخصوصية والأمان | لا · صفحات `SettingsPage.kt` لا تحتوي خصوصية | الرسمي: `PrivacySettingsActivity.java` |
| ضبط آخر ظهور | لا · الرسمي: `PrivacyControlActivity.java` | — |
| ضبط من يرى رقم الهاتف | لا | — |
| استثناءات الخصوصية | لا · الرسمي: `PrivacyUsersActivity.java`, X: `PrivacyExceptionController` | — |
| قفل التطبيق برمز | لا · لا Passcode ولا BiometricPrompt | الرسمي: `PasscodeActivity.java`, X: `PasscodeController` |
| القفل بالبصمة | لا · لا USE_BIOMETRIC في أي manifest | — |
| تفعيل 2FA | لا | — |
| المحتوى الحساس | لا · الرسمي: `SensitiveContent` في `PrivacySettingsActivity` | — |
| اللغات المقيّدة | لا · الرسمي: `RestrictedLanguagesSelectActivity.java` | — |
| حذف الحساب | لا | — |
| الجلسات | نعم · `DevicesSettings.kt` | — |
| Passkeys | نعم · `PasskeysSettings.kt` | — |
| المواقع المتصلة | لا · X: `SettingsWebsitesController` | — |
| تحذير لقطة الشاشة | لا | — |


### 12. الإشعارات

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| إشعارات فورية عبر FCM | نعم · README, `push/NotificationPresenter.kt` | — |
| إشعارات عبر UnifiedPush | نعم · README، إصدار 0.4.1 | الرسمي لا يذكره |
| قنوات إشعار مصنّفة | نعم · `NotificationChannels.kt` (رسائل، مجموعات، قصص، تفاعلات) | — |
| صوت وإهتزاز لكل محادثة | نعم · `Notify.sound`, `NotificationsStore.kt` | — |
| استثناءات الإشعارات | نعم · `SettingsPage.NotificationExceptions` | — |
| الرد من الإشعار | نعم · RemoteInput في `NotificationPresenter.kt:2247` | — |
| الفقاعات | نعم · إصدار 0.4.1 | — |
| إشعار منبثق داخل التطبيق | نعم · `decision.popup` في `NotificationPresenter.kt:1418` | — |
| شارة العد على الأيقونة | نعم · `chats_unread_mentions` وعدادات القائمة | — |
| إشعارات القصص | جزئي · قناة موجودة، وبلا قصص فعلية | — |
| إعدادات إشعارات لكل محادثة | نعم · `ProfileNotifications` مكافئ عبر `updateNotifySettings` | — |


### 13. البحث

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| بحث عام (أشخاص، مجموعات، قنوات) | نعم · `GlobalSearch.kt`, `searchGlobal` | — |
| بحث في الرسائل | نعم · `searchMessages`, `searchMessagesPage` | — |
| فلاتر وسائط في البحث | نعم · `searchMessagesFiltered` | — |
| بحث جهات الاتصال | نعم · `contactsSearch` | — |
| البحث بالهاشتاق | جزئي · تمييز فقط، بلا شاشة | — |
| تبويبات وفلاتر في واجهة البحث | لا · الرسمي: `SearchTabsAndFiltersLayout.java` | — |
| البحث داخل الإعدادات | لا · مسألة #240 مفتوحة | — |
| البحث بالاسم المستعار (username) | نعم · `resolveUsername` | — |


### 14. الملصقات والإيموجي

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| تصفح حزم الملصقات وتثبيتها | نعم · `getStickerPack`, `getAllStickers`, `StickerPackSheet.kt` | — |
| الملصقات المتحركة | نعم · `VpxStickerPlayer.kt`, `StickerPlayer.kt`, `native/mtproto-rs/src/lottie.rs` | — |
| الملصقات المميزة والمتصدرة | لا · لا `featuredStickers` | الرسمي: `FeaturedStickersActivity.java`, X: `StickersTrendingController` |
| حزم الإيموجي المخصص | نعم · `getEmojiStickers`, `CustomEmoji.kt` | — |
| لوحة الإيموجي | جزئي · `SystemEmojiCatalog.kt` يعتمد إيموجي النظام | الرسمي فيه لوحة متحركة كاملة `EmojiView.java` |
| حالة الإيموجي (Emoji status) | جزئي · عرض فقط عبر `MtprotoUpdate.PeerEmojiStatus` | لا تعيين لحالتك |
| GIFs المحفوظة | نعم · `SavedGifSheet.kt`, `getSavedGifs` | المسألة #331 تطلب سقفًا محليًا أكبر |
| بحث GIF | جزئي · عبر البوتات الإنلاين `getInlineBotResults` | لا بحث Tenor مستقل |
| ملصقات المجموعة | لا · الرسمي: `GroupStickersActivity.java` | — |


### 15. البوتات

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| ملف البوت ووصفه | نعم · `ProfileContent.kt`, `getProfile` | — |
| أوامر البوت | نعم · `BotKeyboard.kt` | — |
| أزرار البوت وردود الكول باك | نعم · `getBotCallbackAnswer` | — |
| البوتات الإنلاين | نعم · `InlineBotResultsOverlay.kt`, `getInlineBotResults` | — |
| أزرار الويب (Web App) | لا · `ReplyButtonType.WebApp` يُقرأ ثم يُرفض في `DialogInteractions.kt:360` | — |
| تطبيقات صغيرة (Mini Apps) | لا · لا WebView إلا تضمين Instant View | الرسمي: `WebviewActivity.java`, `BotProfileWidgetActivity.java` |
| الدفع عبر بوت | لا · الرسمي: `PaymentFormActivity.java` | — |
| ألعاب البوت | لا · X: `GameController` | — |
| ويدجت البوت | لا · الرسمي: `WidgetSandboxPlayer.java` | — |


### 16. الدفع والبريميوم

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| الاشتراك في بريميوم | لا · `premium` يُقرأ كعلم لعدد التحميلات فقط (`MonogramApp.kt:608`) | المسألة #108 مفتوحة |
| شراء النجوم | لا · الرسمي: `StarsIntroActivity.java`, `BotStarsActivity.java` | — |
| إرسال الهدايا | لا · الرسمي: `ui/Gifts` | — |
| الوسائط المدفوعة | لا · الرسمي: `PaidReactionButton.java`, وسائط مدفوعة في `MessageObject` | — |
| محفظة TON | لا · الرسمي: `WalletActivity.java` و`ui/TON` | — |
| ستيكنغ TON | لا · الرسمي: `StakedDiceSheet.java`, `WalletStakeFragment.java` | — |
| نموذج الدفع | لا · الرسمي: `PaymentFormActivity.java` | — |
| الاشتراكات المتكررة | لا | — |
| عرض/شراء عبر Google Play | لا | — |


### 17. ميزات الأعمال

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| ملف أعمال | لا · الرسمي: `ui/Business` (22 ملفًا) | — |
| ساعات العمل | لا · الرسمي: `OpeningHoursActivity.java` | — |
| الموقع والعنوان | لا · الرسمي: `LocationActivity.java` | — |
| روابط الأعمال | لا · الرسمي: `BusinessLinksActivity.java` | — |
| رسائل الغياب التلقائية | لا · الرسمي: `AwayMessagesActivity.java` | — |
| رسائل الترحيب | لا · الرسمي: `GreetMessagesActivity.java` | — |
| ردود سريعة | لا · الرسمي: `QuickRepliesActivity.java` | — |
| بوتات الأعمال | لا · الرسمي: `ChatbotsActivity.java` | — |


### 18. المجتمعات (Communities)

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| إنشاء مجتمع | لا · الرسمي: `CommunityCreateActivity.java` | — |
| تعديل المجتمع | لا · الرسمي: `CommunityEditActivity.java` | — |
| طلبات الانضمام للمجتمع | لا · الرسمي: `CommunityPendingRequestsActivity.java` | — |
| روابط المجتمع | لا · الرسمي: `CommunityLinkView.java` | — |
| عرض المجتمع في المحادثة | جزئي · `ServiceMessages.kt:75` يعرض رسالة نظام `community_change` | نص فقط بلا بنية |


### 19. الإعدادات العامة

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| شاشة إعدادات موحدة | نعم · `SettingsHome.kt` | — |
| بحث داخل الإعدادات | لا · مسألة #240 مفتوحة | — |
| اختيار لغة الواجهة | لا · لا `LanguageSelect` ولا `AppCompatDelegate.setApplicationLocales` | الرسمي: `LanguageSelectActivity.java` |
| ترجمة الواجهة | جزئي · 9 لغات فقط (es, hy, ja, pt-BR, ru, sk, tr, uk, zh) بلا عربية | — |
| استهلاك البيانات | جزئي · `SettingsData.kt`، والرسمي فيه `DataUsage2Activity.java` بتفصيل لكل نوع | — |
| إدارة التخزين والكاش | نعم · `SettingsData.kt`, `CacheClear.kt`, `StorageRing.kt` | — |
| البروكسي | نعم ومتقدّم · `ProxySettingsStore.kt`, `ProxyHealthMonitor.kt`, `ProxyCheckQueue.kt` | الرسمي: `ProxyListActivity.java` بلا مراقبة صحة |
| أدوات المطور والسجلات | نعم · `SettingsLogs.kt`, `SettingsDebugStats.kt` | — |
| الأسئلة الشائعة وحول التطبيق | لا · لا أثر لصفحة About أو FAQ | X: `TelegramFaqController` |
| التحقق من التحديثات | نعم · `update/AppUpdateManager.kt`, `AppUpdateController.kt` | — |
| إعداد الحذف التلقائي للرسائل | لا · الرسمي: `AutoDeleteMessagesActivity.java` | — |
| حذف كل الرسائل | لا · مسألة #203 مفتوحة | — |


### 20. المظهر

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| سمة فاتحة وداكنة | نعم · `AppearanceSettings.kt`, موارد `values-night` | — |
| ألوان Material You الديناميكية | نعم · موارد `values-v31`, `values-night-v31` | — |
| خلفيات المحادثات | نعم · `WallpaperStore.kt`, `WallpaperSettings.kt`, `WallpaperPattern.kt` | — |
| خلفية لكل محادثة | جزئي · `WallpaperRepository` معرّف، ولم أتحقق من ربطه بمحادثة واحدة | — |
| ثيمات دردشة جاهزة | لا · لا `ChatTheme` | الرسمي: `ChatThemeBottomSheet.java` |
| ألوان فقاعات قابلة للتخصيص | لا · الرسمي: `BubbleActivity.java`, `PeerColorActivity.java` | — |
| حجم خط الرسائل | نعم · `AppearanceSettings.messageTextSize` | — |
| استيراد ثيمات تليجرام | لا · مسألة #89 مفتوحة | — |
| تغيير أيقونة التطبيق | لا · الرسمي: `LauncherIconController.java` | — |
| تخصيص التبويبات الرئيسية | لا · الرسمي: `MainTabsLayout.java` | — |
| زوايا الرسائل وشكل الفقاعة | لا · الرسمي: `BubbleActivity.java` | — |
| محرر ثيمات كامل | لا · X: `ThemeListController.java`, `ThemeController.java` | — |


### 21. إمكانية الوصول

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| دعم قارئ الشاشة | جزئي · `contentDescription` مذكور في ملفين فقط (`CrashActivity.kt`, `UpdatePromptSheet.kt`) | Compose يوفّر أساسًا، لكن التغطية غير مؤكدة |
| تكبير الخط | نعم · `AppearanceSettings.messageTextSize` | — |
| تقليل الحركة | غير مؤكد · لا إعداد ظاهر | الرسمي فيه `Accessibility` داخل `SettingsActivity` |
| تباين عالٍ | غير مؤكد | — |
| واجهة من اليمين لليسار | لا · لا `values-ar`، والمسألة #342 مفتوحة | — |
| دعم لوحة مفاتيح خارجية | غير مؤكد | — |


### 22. المنصات والتكامل

| الميزة | Monogram اليوم | ملاحظة |
|---|---|---|
| استقبال المشاركة من تطبيقات أخرى | نعم · مسألة #309 مغلقة، و`ShareActivity` مكافئ عبر نية المشاركة | — |
| ويدجت الشاشة الرئيسية | لا · مسألة #353 مفتوحة، الرسمي فيه وحدة Rust باسم twidget | — |
| Wear OS | لا | — |
| اختصارات سريعة للمحادثات | لا | — |
| فقاعات الإشعارات | نعم · 0.4.1 | — |
| تخطيطات التابلت والطي | نعم · README، Material 3 | — |
| شاشة الانهيار | نعم · `CrashActivity.kt` | — |
| إشعارات بلا خدمات جوجل | نعم · UnifiedPush | — |
| تشغيل وسائط في الخلفية | نعم · `MonogramMediaSessionService.kt` | — |


## الجزء الثاني: طبقة Graph Messenger

Graph نسخة متفرعة من العميل الرسمي، وهو يعلن في كل تحديث «Upgraded to Telegram version 13.4.6». لذلك لا يعيد هذا الجزء تعداد الأساس، بل يغطي ما أضافه فوقه فقط. وفيه خمسة بنود لا تُنسخ بلا خادم، وهي مسجلة صراحة.


### تحقق من ادعاءات التسويق

قارنت صفحة المميزات الرسمية ووصف متجر Play بقناته ومتاجر APK، ووجدت فروقًا تستحق التسجيل:

| الادعاء | ما وجدته |
|---|---|
| «50M+ تحميل» و«4.5 تقييم» على موقعه | متجر Play نفسه يعرض «10M+» وتقييمًا بين 3.7 و4.0 حسب اللغة واليوم، و323 ألف تقييم. الموقع يبالغ. |
| «End-to-End Encrypted» في صفحته | الوصف نفسه يقول «Every message … protected by Telegram server encryption»، أي تشفير عميل-خادم لا طرف-طرف. التشفير طرف-طرف في تليجرام للمحادثات السرية والمكالمات فقط. الادعاء تسويقي. |
| «حسابات غير محدودة» | مؤكد في وصف المتجر وفي الموقع، وفي تعليقات المستخدمين من له حسابان وحسابان مخفيان. |
| «Graph Premium لإزالة الإعلانات» | مؤكد من قناته: «Graph Messenger Premium Subscription can be used to remove advertisements» عبر `@GraphPremiumBot`، والدفع بـ Telegram Stars. والمتجر يضع شارة «Contains ads». |
| «12 لغة» | مذكور في صفحة المميزات. |
| «ألعاب صغيرة ومتصفح داخلي وماسح QR» | مذكور في صفحة المميزات فقط، ولم أجد تفصيلًا في القناة. |

إشارة مخاطر: تحديث نوفمبر 2026 كسر فتح المحادثات عند شريحة من المستخدمين، ونشر الفريق حلًا مؤقتًا عبر `tg://settings/graph/117` ثم أصدر 13.2.2.1 و13.2.2.2 خلال يومين. هذا نمط متوقع في نسخة تتقدّم على أساس متحرك، ويستحق أن نتذكره في إيقاع نسختنا.

---


### G1. الحسابات والمصادقة

| الميزة | ما تفعله | Monogram اليوم | كلفة الإضافة |
|---|---|---|---|
| الحسابات المخفية | يخفي حسابًا كاملًا من الواجهة، ويُفتح بالضغط المطوّل على صورة الحساب أعلى القائمة | لا · لا شيء في `feature/chats` أو `feature/settings` | معماري · تخزين محلي مشفّر وبوابة فتح |
| القسم المخفي | يخفي محادثات وجهات اتصال، برمز أو نمط | لا | معماري · نفس البنية السابقة |
| قفل محادثة محددة | قفل محادثة واحدة دون غيرها | لا | معماري · نفس البنية |
| القفل المتقدم | نمط، وقفل فوري عند مغادرة التطبيق | لا · لا Passcode ولا PatternLock | معماري · أمن محلي |
| تسجيل الدخول كحساب بوت | الدخول بتوكن من BotFather، والرد والتعديل وإرسال رسائل مدفوعة | لا · لا `importBotAuthorization` | نداء خدمة + شاشة · رخيص نسبيًا |


### G2. التنقل والعرض

| الميزة | ما تفعله | Monogram اليوم | كلفة الإضافة |
|---|---|---|---|
| Timeline | خط زمني واحد يجمع رسائل القنوات كلها، مع إمكانية التفاعل والرد من داخله | لا · لا نموذج تغذية عابر للمحادثات في `feature/chats` | معماري · نموذج بيانات واستعلامات وشاشة |
| Hashtags+ | متابعة هاشتاقات محددة، عرض رسائلها، تعديل اتجاه العرض، إضافة الهاشتاق إلى قائمة المحادثات وإلى الشاشة الرئيسية | لا · `MessageEntities.kt` يلوّن الهاشتاق فقط | نداء خدمة + شاشة · بحث بالهاشتاق ثم شاشة تجميع |
| تبويبات ومجلدات | تنظيم المحادثات في تبويبات | جزئي · المجلدات موجودة (`FoldersStore.kt`)، ولا تبويبات | شاشة |
| وضع «إظهار غير المقروء» للمجلد | ضغط مطوّل على تبويب المجلد فيخفي المقروء | لا · `FolderChips.kt` بلا هذا الوضع | شاشة |
| شريط المحادثات الأخيرة داخل المحادثة | شريط أفقي لتبديل المحادثات دون رجوع للقائمة | لا | شاشة |
| تخصيص عناصر القائمة الرئيسية | ترتيب وإظهار/إخفاء عناصر القائمة | لا | شاشة |
| طي الرسائل الطويلة | تقصير الرسالة الطويلة وزر للتوسيع | لا | شاشة · أرخص بند في الملف |
| قرصة لتغيير حجم نص الرسالة | تصغير/تكبير النص بإيماءة داخل المحادثة | لا · الحجم من `AppearanceSettings` فقط | شاشة |
| المفضلة | حفظ محادثات ورسائل وإيموجي وملصقات في مكان واحد، مع إعادة ترتيب | لا · كلمة favorite تظهر في سياقات أخرى فقط | معماري · جدول محلي وشاشة |
| الإيموجي المفضلة | تبويب إيموجي مفضلة داخل لوحة الإيموجي | لا · `SystemEmojiCatalog.kt` بلا مفضلة | شاشة |
| تبويب News | خلاصة شخصية (بريميوم، طرح تدريجي) | لا | معماري + خادم · لا يُنسخ بلا خادم Graph |


### G3. الرسائل والتوجيه

| الميزة | ما تفعله | Monogram اليوم | كلفة الإضافة |
|---|---|---|---|
| Special Forward | اختيار عدة رسائل وتحريرها قبل التوجيه: تعديل النص، استبدال الروابط، إضافة بادئة أو لاحقة، إعادة ترتيب | لا · `ForwardPicker.kt` يوجّه كما هو | شاشة + نداء · معالجة نصية محلية ثم `forwardMessages` |
| Multi Forward | توجيه إلى عدة محادثات، مع حذف الاقتباس أو التعليق أو معاينة الرابط، وتوجيه عدة وسائط كألبوم | جزئي · `forwardMessages` موجود، والخيارات لا | شاشة + نداء |
| Link Extractor | استخراج الروابط واليوزرات والإيميلات والأرقام والهاشتاقات وأزرار البوت من رسالة، بضغط مطوّل على زر النسخ | لا | شاشة · تحليل نصي محلي |
| الحذف الجماعي | حذف أعداد كبيرة من الرسائل بسرعة | جزئي · حذف فردي وتحديد متعدد داخل المحادثة | نداء خدمة + شاشة |
| الرسم وإرساله | لوحة رسم، إرسال الرسم كرسالة أو تحويله إلى ملصق | لا | شاشة + رفع · يحتاج تحويل صورة إلى ملصق |
| آلة الرد التلقائي | رسائل جاهزة تُرسل تلقائيًا عند عدم الرد أو الانشغال | لا · لا autoReply في الكود | نداء خدمة + خدمة خلفية |
| إشعارات متقدمة | صوت ونمط اهتزاز مخصص لكل محادثة | جزئي · `Notify.sound` موجود، ولا نمط اهتزاز | شاشة |
| مشاركة وسائط بلا فقدان جودة | إرسال الملف كما هو دون ضغط | جزئي · `MediaSendOptions` فيه خيارات إرسال، ولم أتحقق من «بلا ضغط» صريحًا | شاشة |
| معرفة تغييرات جهات الاتصال | صفحة تجمع تغيّر الاسم واليوزر والرقم والصورة | لا | معماري · سجل محلي ومراقبة تحديثات |
| جهة اتصال خاصة | إشعار عند اتصال شخص محدد أو انقطاعه | لا | نداء + خدمة خلفية · يعتمد على `PeerStatus` |
| متتبع جهات الاتصال | سجل ظهور لجهات محددة، ضمن ما تسمح به خصوصيتها | لا | معماري · سجل زمني محلي |
| فلاتر بريميوم | إظهار مستخدمي بريميوم فقط في الجهات أو الأعضاء، وحذف البريميوم من مجموعة | لا · لا `premium` إلا كعلم تحميل في `MonogramApp.kt:608` | شاشة + نداء |


### G4. الصوت والفيديو

| الميزة | ما تفعله | Monogram اليوم | كلفة الإضافة |
|---|---|---|---|
| Voice Changer في الرسائل الصوتية | تغيير الصوت عند التسجيل | لا · لا تسجيل صوت أصلًا | معماري · مسجل + معالجة صوت |
| Voice Changer في المكالمات | تغيير الصوت أثناء المكالمة | لا · لا مكالمات | معماري · يحتاج RTC أولًا |
| Voice Changer لرسائل الفيديو | تغيير الصوت في الفيديو الدائري | لا | معماري |
| اختيار الكاميرا قبل التسجيل | أمامية أو خلفية قبل بدء رسالة فيديو | لا | معماري · مسار تصوير |
| قسم إعدادات للمكالمات والتسجيل | إعدادات مجمعة للمكالمات وتسجيل الصوت والفيديو | لا | شاشة · بعد وجود الميزات |


### G5. الأدوات

| الميزة | ما تفعله | Monogram اليوم | كلفة الإضافة |
|---|---|---|---|
| مدير التنزيلات | طابور تنزيلات، إيقاف واستئناف، ترتيب، تقييد بالواي فاي | جزئي · `DialogDownloads.kt` يعرض تنزيلات المحادثة فقط، ولا إيقاف/استئناف | شاشة + خدمة |
| متصفح داخلي | فتح الروابط داخل التطبيق | لا · `InstantViewEmbed.kt` هو الـWebView الوحيد | معماري |
| ماسح QR | مسح رموز داخل التطبيق | جزئي · `DeviceQrScanner.kt` لمسح جلسة الجهاز فقط | شاشة |
| ألعاب صغيرة | ألعاب داخل التطبيق | لا · `sendDiceWithOptions` نرد فقط | شاشة |
| ID Finder | الوصول إلى ملف بالمعرّف الرقمي | لا · `resolveUsername` لليوزر فقط | نداء خدمة + شاشة · رخيص |
| أدوات الذكاء الاصطناعي | تحليل نبرة الرسالة، تلخيص مقال، استخراج نقاط، إعادة صياغة، شرح موضوع، تجميل الأسماء، إضافة إيموجي | جزئي · `TextToolsApi.kt` فيه ترجمة وملخص ومحرر ونغمات | نداء + شاشة · الأساس موجود |


### G6. التجاري وما يعتمد على خادم Graph

| الميزة | ما تفعله | Monogram اليوم | كلفة الإضافة |
|---|---|---|---|
| إعلانات داخل التطبيق | المتجر يضع شارة «Contains ads»، والقناة تبيع إزالتها | لا · قرار تصميمي في README ضد الإعلانات | معماري + شريك إعلاني |
| Graph Premium | اشتراك يزيل الإعلانات، يُشترى من `@GraphPremiumBot` بـ Telegram Stars | لا | معماري · مدفوعات + خادم |
| مسابقات وجوائز | مهام يومية وصناديق جوائز وسحب 500 دولار | لا | خادم · لا يُنسخ |
| قصص بخلفيات متحركة | قصص تليجرام مع خلفية متحركة | لا · لا قصص أصلًا | معماري |
| خلاصة News | تغذية شخصية داخل التطبيق | لا | خادم · لا يُنسخ |

---


## الجزء الثالث: ما ينفرد به Telegram X

X يغطي جزءًا من الأساس، وملفاته تظهر أنه يفتقد القصص وميزات الأعمال والمجتمعات. انفراداته الحقيقية إدارية وتشخيصية.

| الميزة | الدليل | ملاحظة |
|---|---|---|
| مفاتيح تجارب وميزات مخفية | `ui/FeatureToggles.java` | — |
| إحصاءات الشبكة | `ui/SettingsNetworkStatsController.java` | — |
| ملفات السجل من الإعدادات | `ui/SettingsLogFilesController.java` | — |
| إعدادات المواقع داخل المتصفح الداخلي | `ui/SettingsWebsitesController.java` | — |
| روابط دعوة للمجلدات | `ui/ChatFolderInviteLinkController.java`, `EditChatFolderInviteLinkController.java` | الرسمي فيه `FilterChatlistActivity` بلا روابط دعوة للمجلد |
| أعضاء رابط الدعوة | `ui/ChatLinkMembersController.java` | — |
| المحتوى المقيّد | `ui/SharedRestrictionController.java` | — |
| قائمة رسالة على صفحات (متفاعلون، مشاهدون) | `ui/MessageOptionsPagerController.java`, `MessageOptionsReactedController.java`, `MessageOptionsSeenController.java` | — |
| سجل المكالمات | `ui/CallListController.java` | — |
| إحصاءات الدردشة | `ui/ChatStatisticsController.java` | — |
| محرر ثيمات ومتصفح ثيمات | `ui/ThemeController.java`, `ThemeListController.java` | — |
| كاميرا داخلية كاملة | `ui/camera/` (22 ملفًا) | — |
| اختيار الحالة بإيموجي | `ui/EmojiStatusListController.java`, `EmojiStatusSelectorEmojiPage.java` | — |
| أسئلة تليجرام الشائعة داخل التطبيق | `ui/TelegramFaqController.java` | — |


## الجزء الرابع: ما ينفرد به Monogram

هذه ليست فجوات، بل ما يجب الحفاظ عليه أثناء إعادة البناء، وإلا خسرنا ميزة قائمة.

| الميزة | الدليل | ملاحظة |
|---|---|---|
| محرر Markdown وHTML كامل داخل المحرر | `ui/MarkdownEditor.kt`, `ComposerMarkdown.kt` (0.4.1 و0.6.0) | الرسمي يعرض LaTeX ويولّد Markdown، لكن بلا محرر كامل |
| عرض LaTeX والرياضيات | `ui/LatexImage.kt`, `ui/MathSpans.kt`, `native/markup-rs` | — |
| تلوين كود عبر مكتبة Rust محلية | `ui/CodeHighlight.kt`, `native/markup-rs` | — |
| مزود ذكاء اصطناعي متوافق OpenAI تختاره بنفسك | `TextToolsApi.kt` (ترجمة، ملخص، محرر، نغمات) | الرسمي يستخدم مزود تليجرام فقط |
| إشعارات UnifiedPush إلى جانب FCM | README، 0.4.1 | — |
| مراقبة صحة البروكسي وطابور فحص | `ProxyHealthMonitor.kt`, `ProxyCheckQueue.kt` | — |
| صفحة دعم/رعاية داخل التطبيق | `app/src/main/java/org/monogram/sponsor/SponsorSyncManager.kt` | — |
| محرك MTProto بلغة Rust بلا TDLib وحجم تحت 30 ميغابايت | 0.4.0 في سجل الإصدارات، `native/mtproto-rs` | — |
| قرار تصميمي بعدم إدراج إعلانات ولا NFT ولا عملات | README | ليس ميزة واجهة، لكنه فرق مقصود |


## الجزء الخامس: الدفعات مرتبة بالكلفة

الترتيب هنا بالكلفة لا بالمصدر. كل بند محال إلى القسم الذي يشرحه، والدفعة تُنجز كاملة قبل الانتقال إلى التي بعدها، مع بناء يعمل بعد كل دفعة.

### دفعة 0: متطلبات لا ميزات

- التوقيع الدائم للـAPK، وإلا لم يُثبَّت كل بناء فوق سابقه.
- العربية وواجهة من اليمين لليسار (القسم 1 من الأساس)، لأنها بوابة الاستخدام اليومي عندك شخصيًا ويمكن حشرها في أي دفعة.

### دفعة 1: شاشات رخيصة، أيام لكل بند وأسبوع للدفعة

أعلى عائد على الجهد، ومعظمها لا يلمس طبقة الشبكة.

من الأساس (الأقسام 5 و10 و11 و13 و19): حظر مستخدم، مغادرة محادثة أو حذفها، تعديل الملف الشخصي، حذف كل الرسائل، إنشاء روابط الدعوة، قائمة جهات الاتصال، واجهة إدارة الصلاحيات، تبويبات البحث، شاشة الهاشتاق.
من Graph (الجزء الثاني): طي الرسائل الطويلة، القرصة لتغيير حجم النص، الإيموجي المفضلة، ID Finder، Link Extractor، Special Forward، شريط المحادثات الأخيرة، وضع «إظهار غير المقروء»، تخصيص القائمة، فلاتر بريميوم، خيار «بلا ضغط» في مشاركة الوسائط، تبويبات المجلدات.
من X (الجزء الثالث): مفاتيح التجارب، إحصاءات الشبكة، ملفات السجل، إعدادات المواقع.

### دفعة 2: نداءات خدمة صغيرة، أسبوع لكل بند

- إنشاء مجموعة وقناة، إضافة أعضاء، طلبات الانضمام، سجل الأحداث (القسم 5 و6 من الأساس).
- الحذف الجماعي، التوجيه المتعدد (Graph).
- جهة اتصال خاصة، والدخول كحساب بوت (Graph).
- إيموجي ستاتوس، وثيمات الدردشة (الأساس، القسم 14 و20).
- إشعارات مخصصة لكل محادثة بنمط اهتزاز (Graph).
- إحصاءات القناة والمجموعة (الأساس، القسم 5 و6).

### دفعة 3: أنظمة محلية، أسابيع

هذه تحتاج جدولًا محليًا أو خدمة خلفية، ولا تحتاج تغييرًا في MTProto.

- الأمن المحلي كبنية واحدة: الحسابات المخفية، القسم المخفي، القفل المتقدم، قفل محادثة واحدة. أربع ميزات في السوق، وبنية واحدة في الكود، تُنفّذ معًا أو لا تُنفَّذ.
- قفل التطبيق بالرمز والبصمة (الأساس، القسم 11).
- صفحة الخصوصية والأمان وتفعيل 2FA وقائمة المحظورين (الأساس، القسم 11).
- المفضلة: رسائل ومحادثات وإيموجي (Graph).
- مدير تنزيلات كامل بإيقاف واستئناف وطابور (Graph).
- معرفة تغييرات جهات الاتصال، ومتتبع الظهور (Graph).
- آلة الرد التلقائي (Graph).
- Hashtags+ (Graph).

### دفعة 4: وسائط وصوت، أشهر

- تسجيل صوتي مع صلاحية RECORD_AUDIO وVoice Changer للرسائل (الأساس، القسم 3، وGraph).
- كاميرا داخلية واختيار الكاميرا قبل التسجيل (الأساس، وGraph).
- محرر صور وقص قبل الإرسال (الأساس، القسم 4).
- الرسم وتحويله إلى ملصق (Graph).
- مشغل ويب للفيديو المضمّن، وبث RTMP (الأساس، القسم 4 و8).
- القصص: نشر وعرض وخصوصية (الأساس، القسم 9).

### دفعة 5: معمارية كبيرة، أشهر لكل بند

- المكالمات الفردية أولًا، ثم الجماعية والبث (الأساس، القسم 8). أثقل بند في الملف كله.
- المحادثات السرية (الأساس، القسم 7).
- تطبيقات الويب والميني أب (الأساس، القسم 15).
- الدفع والنجوم والبريميوم (الأساس، القسم 16).
- المجتمعات (الأساس، القسم 18).
- Timeline (Graph).
- إدارة القنوات المتقدمة: إعلانات وتعزيزات وإحصاءات (الأساس، القسم 6).

### دفعة 6: لا تُنسخ بلا خادم

إعلانات Graph، وGraph Premium لإزالة الإعلانات عبر Telegram Stars، وخلاصة News، والمسابقات والجوائز. كلها تحتاج خادمًا خاصًا أو شريكًا إعلانيًا. أي أن «كل مميزات Graph» فيها خمسة بنود مستحيلة بلا بنية خلفية.


## بصمات المصادر

| المستودع | المرجع | الالتزام | التاريخ |
|---|---|---|---|
| Monogram | `monogram-android/monogram`، فرع `develop`، الإصدار 0.6.0 | `d8f2c2d6a2c6cd800548bfed5c9787d56b5047c4` | 22 ديسمبر 2026 |
| تليجرام الرسمي | `TelegramMessenger/Telegram-Android` (DrKLO/Telegram يحوّل إليه)، فرع `master`، الإصدار 13.4.6 (7421) | `4a0740dc2a41e53bbb563eee9dafdcf3999bb8d7` | 8 ديسمبر 2026 |
| Telegram X | `TGX-Android/Telegram-X`، فرع `main`، الإصدار 0.29.3.1840 | `ec7971cf821afc81822eb6e1bfb8d2e668f44e8a` | 21 ديسمبر 2026 |

مقياس الشجرة وقت القراءة: Monogram 1226 ملفًا (923 Kotlin، 21 وحدة Gradle)، الرسمي 9059 ملفًا، X نحو 120 وحدة تحكم في `ui/` وحدها.


Graph Messenger مغلق المصدر، فبصمته إصدار لا التزام: الإصدار 13.4.6.2 على متجر Play بتاريخ 14 ديسمبر 2026، وحزمته `ir.ilmili.telegraph`، وقاعدته Telegram 13.4.6.


## ما لم أستطع تأكيده

### من أساس تليجرام

- الدخول بالبريد الإلكتروني في Monogram.
- تسجيل الخروج من داخل الإعدادات، مع وجود نداء `auth.logOut` في `SessionCore.kt`.
- إرسال الفيديو الدائري من Monogram، مع وجود التشغيل فقط.
- إعادة التوجيه بإخفاء المرسل.
- التفاعل بالنقر المزدوج.
- إنشاء اختبار استفتاء (Quiz).
- إضافة جهة اتصال بالرقم، مع وجود `importContacts`.
- خلفية لكل محادثة على حدة.
- تقليل الحركة والتباين العالي ودعم لوحة المفاتيح الخارجية.
- الصور الحية وMotion Photos.
- بحث GIF المستقل بلا بوت.


### من طبقة Graph

- تفاصيل «ألعاب صغيرة» داخل التطبيق: الاسم فقط من صفحة المميزات.
- خيار «بلا فقدان جودة» بشكل صريح في واجهة الإرسال.
- نمط الاهتزاز المخصص لكل محادثة: مذكور في وصف المتجر، ولم أجد تفصيلًا في القناة.
- «12 لغة»: العدد من صفحة المميزات، ولم أجد قائمة اللغات.
- هل «الحسابات المخفية» و«القسم المخفي» بنية واحدة أم بنيتان: الوصف يفصلهما، والقناة تذكر فتح الحساب المخفي بالضغط المطوّل على الصورة، وهذا يرجّح أنهما بنيتان متجاورتان في نفس النظام.


## المصادر

- Monogram: https://github.com/monogram-android/monogram · الإصدارات: https://github.com/monogram-android/monogram/releases · المسائل: https://github.com/monogram-android/monogram/issues
- النسخة المتفرعة: https://github.com/foolup47/monogram
- عميل تليجرام الرسمي: https://github.com/TelegramMessenger/Telegram-Android (DrKLO/Telegram يحوّل إليه)
- Telegram X: https://github.com/TGX-Android/Telegram-X
- مسائل Monogram المفتوحة التي استُند إليها: #383 و#319 (المكالمات)، #342 (RTL)، #203 (حذف كل الرسائل)، #93 (مزامنة الجهات)، #99 (إرسال جهات)، #108 (بريميوم)، #330 و#376 (المواضيع)، #353 (ويدجت)، #240 (بحث الإعدادات)، #106 (تعريف أولى)، #104 (التتبع)، #272 (الإرسال باسم قناة)، #89 (ثيمات)، #331 (GIFs)، #105 (معاينة المحادثة)


### مصادر Graph Messenger

- متجر Play: https://play.google.com/store/apps/details?id=ir.ilmili.telegraph (الوصف الكامل، «What’s new» للإصدار 13.4.6.2 بتاريخ 14 ديسمبر 2026، التقييمات، شارة «Contains ads»)
- صفحة المميزات الرسمية: https://graphmessenger.com/en/features (وبالفارسية https://graphmessenger.com/fa/features)
- الموقع: https://graphmessenger.com/
- القناة الرسمية: https://t.me/GraphMessenger (1.1 مليون مشترك، سجل التحديثات، وبحث القناة عن Premium وTimeline وHidden)
- قناة الجوائز: https://t.me/s/graphprize
- APKMirror: https://www.apkmirror.com/apk/databite/graph-messenger/ (13.4.6.2، 14 ديسمبر 2026)
- APKPure: https://apkpure.com/graph-messenger/ir.ilmili.telegraph (سجل 12.6.4.1: قائمة المحادثات في التوجيه، عرض صلاحيات المجموعة بلا إشراف، القناة المرتبطة في ملف المجموعة، أدوات Graph AI بالضغط المطوّل على زر تليجرام AI)
- مرجع Monogram الذي قُورنت به الحالات: `monogram-android/monogram` عند `d8f2c2d6` (فرع `develop`، الإصدار 0.6.0)
