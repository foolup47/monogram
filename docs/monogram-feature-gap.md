# Monogram: جدول فجوات المميزات مقابل تليجرام الرسمي وTelegram X

## المقدمة

هذا المستند يجيب سؤالًا واحدًا: لو أردنا نسخة متفرعة نظيفة من Monogram تحتوي كل مميزات عميل تليجرام الرسمي لأندرويد وTelegram X، فما الناقص اليوم بالضبط، وبأي ترتيب يُبنى؟

كل حكم هنا مبني على قراءة المصادر نفسها لا على الذاكرة. قرأت الفرع `develop` في `monogram-android/monogram` عند الإصدار 0.6.0 (آخر دفعة 22 ديسمبر 2026)، والنسخة المتفرعة `foolup47/monogram` (أُنشئت 26 ديسمبر 2026، الفرع الافتراضي `develop`)، وشجرة كود عميل تليجرام الرسمي على فرع `master` (آخر دفعة 8 ديسمبر 2026)، و`TGX-Android/Telegram-X` عند الإصدار 0.29.3.1840.

بنية Monogram وقت القراءة: 1226 ملفًا، 923 منها Kotlin، و21 وحدة Gradle موزعة على `app`, `core/{common,database,markup,models,ui}`, `feature/{auth,chats,dialog,folders,profile,settings}`, `network/{bridge,http}`, `native/{mtproto-rs,markup-rs}`.

الخلاصة في سطر واحد: Monogram 0.6.0 اليوم عميل مراسلة جيد، وليس عميل تليجرام بعد. لا يمكنك إنشاء مجموعة، ولا إضافة عضو، ولا حظر أحد، ولا تسجيل رسالة صوتية، ولا قفل التطبيق. هذه أربع حواجز تفصل عن الاستخدام اليومي، وليست تفاصيل.

ملاحظة عن المرجعين: Telegram X يغطي جزءًا فقط من مجموعة المميزات. عنده مكالمات (حزمة `voip` ووحدة `tgcalls`) وكاميرا داخلية ومحرك ثيمات، لكن ملفات القصص عنده ثلاثة ملفات بلا واجهة، وصفر ملفات لميزات الأعمال أو المجتمعات. لذلك «كل مميزات الاثنين» تعني عمليًا: كل مميزات العميل الرسمي، زائد ما يخصّ X من مكالمات ومحرك ثيمات وكاميرا.

## المرحلة 1: ما يجب أن يوجد قبل أن يكون التطبيق صالحًا للاستخدام اليومي

| الميزة | موجودة اليوم (نعم/جزئي/لا + الدليل) | الأولوية |
|---|---|---|
| تسجيل الدخول بالرقم والكود والتحقق بخطوتين | نعم · `feature/auth/AuthScreen.kt`, `AuthOtpField.kt`, `AuthPasswordField.kt` | P0 |
| الدخول بكود QR وبـ Passkey | نعم · `AuthQrScreen.kt`, `network/bridge/session/Passkeys.kt` (إصدار 0.4.3) | P1 |
| إرسال واستقبال نص | نعم · `MessageOps.sendText`, تحديث `NewMessage` في `MtprotoClient.kt` | P0 |
| صور وفيديو وملفات وألبومات | نعم · `sendUploadedMedia`, `sendUploadedAlbum`, `AttachGallery.kt` | P0 |
| تسجيل وإرسال رسالة صوتية | لا · لا صلاحية RECORD_AUDIO في أي manifest، ولا MediaRecorder أو AudioRecord، ولا `sendVoice` في `MessageOps.kt`. التشغيل فقط، والإصدار 0.4.1 يذكر حرفيًا "voice message playback" | P0 |
| كاميرا داخل التطبيق | لا · صلاحية CAMERA موجودة في وحدة `feature/settings` فقط لمسح QR (`DeviceQrScanner.kt`) | P1 |
| بدء محادثة جديدة وقائمة جهات اتصال | جزئي · لا شاشة جهات اتصال ولا زر محادثة جديدة، والوصول عبر البحث العام `feature/chats/GlobalSearch.kt` و`contactsSearch` | P0 |
| مزامنة دفتر هاتف الجهاز | لا · لا READ_CONTACTS في أي manifest، والمسألة #93 مفتوحة | P1 |
| إنشاء مجموعة | لا · لا `createChat` ولا `channels.createChannel` في `ChatOps.kt` أو `MessageOps.kt` | P0 |
| إنشاء قناة | لا · نفس الدليل | P0 |
| إضافة أعضاء ودعوتهم | لا · `messages.addChatUser` مذكور في تعليق فقط (`MtprotoNative.kt:830`) | P1 |
| مغادرة محادثة أو حذفها من القائمة | لا · لا `leaveChat` ولا حذف محادثة في `ChatOps.kt` | P0 |
| حظر مستخدم | لا · يوجد `unblockUser` فقط (`DialogExecutor.kt:1848`) | P0 |
| حذف كل الرسائل ومسح السجل | لا · المسألة #203 مفتوحة، ولا `clearHistory` | P1 |
| تعديل وحذف الرسائل | نعم · `editText`, `deleteMessage` | P0 |
| الرد والاقتباس والسحب للرد | نعم · `MessageReplyQuote.kt`, `SwipeToReply.kt` | P0 |
| إعادة التوجيه | نعم · `forwardMessage(s)`, `ForwardPicker.kt` | P0 |
| عارض الصور والفيديو وتشغيل الصوت بسرعات | نعم · `MessageMediaViewer.kt`, `VideoPlayer.kt`, `MediaPlaybackSession.kt` | P0 |
| البحث العام وداخل المحادثة | نعم · `GlobalSearch.kt`, `searchMessages`, `searchMessagesPage` | P0 |
| عرض الملف الشخصي والوسائط المشتركة | نعم · `ProfileContent.kt`, `ProfileSharedMedia.kt` | P0 |
| تعديل ملفك الشخصي (اسم، نبذة، يوزر، صورة) | لا · لا `updateProfile` ولا `setProfilePhoto` ولا نصوص `edit_profile` | P0 |
| الكتم والتثبيت وتعليم كمقروء أو غير مقروء | نعم · `EffectiveMute.kt`, `markDialogUnread`, `PinnedSurfaces.kt` | P0 |
| المجلدات والأرشيف | نعم · `FoldersStore.kt`, `ARCHIVE_FOLDER_ID`, نص `chats_folder_archive` | P1 |
| إشعارات فورية والرد من الإشعار | نعم · FCM وUnifiedPush (README)، و`NotificationPresenter.kt` يستخدم RemoteInput | P0 |
| قفل التطبيق برمز أو بصمة | لا · لا Passcode ولا BiometricPrompt ولا USE_BIOMETRIC في الكود | P0 |
| إعدادات الخصوصية والأمان | لا · صفحات الإعدادات في `SettingsPage.kt` هي: Home, Passkeys, Devices, Proxy, Data, AutoDownload, TextTools, Appearance, Wallpaper, Folders, Notifications, Logs. لا صفحة خصوصية | P1 |
| تفعيل التحقق بخطوتين من داخل التطبيق | لا · `checkPassword` يُستخدم للدخول فقط | P1 |
| إدارة الأجهزة والجلسات | نعم · `DevicesSettings.kt`, `DeviceQrScanner.kt` | P1 |
| العربية وواجهة من اليمين لليسار | لا · لا يوجد `values-ar` (الموجود: es, hy, ja, pt-BR, ru, sk, tr, uk, zh)، والمسألة #342 مفتوحة | P0 لك تحديدًا |
| تحميل الوسائط والتحميل التلقائي وإدارة التخزين | نعم · `DialogDownloads.kt`, `SettingsAutoDownload.kt`, `SettingsData.kt` | P1 |
| تعدد الحسابات | نعم · إصدار 0.5.0، `AccountMenuItem.kt` | P1 |

## المرحلة 2: ما يتوقعه أي شخص من عميل تليجرام

| الميزة | موجودة اليوم | الأولوية |
|---|---|---|
| مكالمات صوتية وفيديو فردية | لا · المسألتان #383 و#319 مفتوحتان، ولا أي `phone.*` في الكود، وواجهة `MtprotoClient` لا تحتوي أي دالة مكالمة | P0 |
| مكالمات جماعية وبث مباشر | لا · لا GroupCall ولا VoiceChat | P1 |
| المحادثات السرية | لا · صفر نتائج لـ secretChat أو encryptedChat | P1 |
| القصص (Stories) | لا · فقط اسم قناة إشعار (`NotificationChannels.kt:25`) وعلم كتم في `NotificationPolicy.kt` | P1 |
| التفاعلات | نعم · `ReactionBar.kt`, `getReactionUsers` | P1 |
| التعليقات على القنوات | نعم · `CommentFooter.kt`, `getDiscussionMessage` | P1 |
| المواضيع (Forum) | جزئي · `DialogForum.kt` موجود، لكن #330 (تبويبات) و#376 (ترتيب زمني) مفتوحتان | P1 |
| الاستفتاءات | نعم · `sendPollWithOptions`, `sendPollVote`, `closePoll` | P1 |
| اختبارات الاستفتاء (Quiz) | غير مؤكد · يوجد نص `dialog_poll_quiz` فقط، ولا دليل على إنشاء اختبار | P2 |
| قوائم مهام داخل الدردشة | نعم · `sendChecklistWithOptions`, `appendChecklistItems`, واختبارات ChecklistCreation | P2 |
| رسائل مجدولة وصامتة | نعم · `ScheduledQueueScreen.kt`, `SendOptionsMenu.kt` | P1 |
| ترجمة وملخص وذكاء اصطناعي | نعم · إصدار 0.6.0، `TextToolsApi.kt` (ترجمة، ملخص، محرر، نغمات) | P1 |
| الملصقات والإيموجي المخصص | نعم · `StickerPackSheet.kt`, `CustomEmoji.kt`, `getStickerPack` | P1 |
| لوحة إيموجي متحركة كتليجرام | جزئي · لوحة الإيموجي مأخوذة من النظام (`SystemEmojiCatalog.kt`) | P2 |
| الملصقات المميزة والمتصدرة | لا · لا `featuredStickers` | P2 |
| GIFs المحفوظة | نعم · `SavedGifSheet.kt`, `getSavedGifs` (بلا سقف محلي، والمسألة #331 مفتوحة) | P1 |
| البوتات: أوامر وأزرار وإنلاين وكول باك | نعم · `BotKeyboard.kt`, `InlineBotResultsOverlay.kt`, `getInlineBotResults`, `getBotCallbackAnswer` | P1 |
| تطبيقات الويب والميني أب | لا · لا WebView إلا تضمين Instant View (`InstantViewEmbed.kt`)، و`WebOps.kt` فيه `getWebPage` و`getWebPagePreview` فقط | P1 |
| النجوم والهدايا وبريميوم والدفع | لا · بريميوم يُقرأ كعلم لعدد التحميلات فقط (`MonogramApp.kt:608`)، والمسألة #108 مفتوحة، ولا واجهة دفع | P1 |
| ميزات الأعمال (ردود سريعة، ترحيب، ساعات عمل) | لا · لا شيء خارج كتالوج الأخطاء | P2 |
| المجتمعات (Communities) | لا · نص رسالة نظام فقط (`ServiceMessages.kt:75`) | P2 |
| إدارة الصلاحيات وسجل القناة والإحصائيات | لا · `adminRights` في كتالوج الأخطاء فقط | P1 |
| إنشاء روابط دعوة | لا · لا `exportChatInvite`. الانضمام برابط مدعوم (`TelegramLinks.kt`) | P1 |
| مشاركة الموقع والموقع المباشر | نعم · `LiveLocationNotices.kt`, `sendLocation`, `sendLocationWithOptions` | P1 |
| إرسال جهة اتصال | نعم · `sendContactWithOptions` | P1 |
| حفظ الوسائط في المعرض | نعم · `MessageMediaViewerSaverTest`, `MediaShareActions.kt` | P2 |
| ويدجت الشاشة الرئيسية | لا · المسألة #353 مفتوحة، ولا AppWidgetProvider (الرسمي فيه وحدة Rust باسم twidget تحت `jni/twidget`) | P2 |
| تصدير البيانات | لا · صفر نتائج | P2 |
| وضع توفير الطاقة أو الوضع الخفيف | لا · الرسمي فيه `LiteModeSettingsActivity` | P2 |

## المرحلة 3: صقل وتفاصيل

| الميزة | موجودة اليوم | الأولوية |
|---|---|---|
| Instant View | نعم · `InstantViewController.kt` وأحد عشر ملفًا مرافقًا (الرسمي عنده أيضًا) | P2 |
| Markdown وLaTeX وتلوين الكود | نعم · `MarkdownEditor.kt`, `LatexImage.kt`, `CodeHighlight.kt`, `native/markup-rs` | P2 |
| معاينة الروابط | نعم · `DialogLinkPreview.kt`, `WebpagePreviewCard.kt` | P2 |
| ألوان Material You والسمات | نعم · `AppearanceSettings.kt`, موارد `values-v31` | P2 |
| الوضع الليلي التلقائي | غير مؤكد · لا `autoNightMode` صريح | P2 |
| استيراد ثيمات تليجرام | لا · المسألة #89 مفتوحة | P2 |
| البحث داخل الإعدادات | لا · المسألة #240 مفتوحة | P2 |
| شاشة تعريف أولى | لا · المسألة #106 مفتوحة | P2 |
| إزالة أدوات التتبع من الروابط | لا · المسألة #104 مفتوحة | P2 |
| الإرسال باسم قناة | لا · المسألة #272 مفتوحة | P2 |
| محرر صور وقص قبل الإرسال | لا · لا crop ولا photo editor | P2 |
| تخطيطات التابلت والطي | نعم · README يذكر Material 3 وتكيّف الشاشات | P2 |
| الوكيل | نعم ومتقدّم · `ProxySettingsStore.kt`, `ProxyHealthMonitor.kt`, `ProxyCheckQueue.kt` (0.4.1) | P2 |
| إشعارات متقدمة وفقاعات | نعم · `NotificationChannels.kt`, إصدار 0.4.1 | P2 |

## ما هو معماري مكلف، لا شاشة تُضاف

1. المكالمات، فردية وجماعية وبث. تحتاج طبقة أصلية كاملة: WebRTC مع tgcalls وtgcrypto، وإشارات عبر MTProto، وإدارة صوت واهتزاز وبروكسي وسماعة. الرسمي عنده `TMessagesProj/jni/tgcalls` وX عنده وحدة `tgcalls` كاملة. تقديري أسابيع إلى أشهر، وأثقل بند في القائمة.
2. المحادثات السرية. ليست واجهة، بل تنفيذ طبقة E2E داخل mono-rs: تبادل مفاتيح DH، اشتقاق مفاتيح لكل رسالة، إعادة توليد، وتخزين محلي فقط. أعمق من كل بند آخر في القائمة.
3. القصص. نموذج بيانات جديد ومخزن منفصل وشريط قصص وعارض فيديو ومسجّل كاميرا وخصوصية ووضع تخفي، ثم قصص مباشرة تحتاج نفس بنية RTC في بند المكالمات.
4. تطبيقات الويب. تحتاج WebView معزولًا وجسر Telegram WebApp ودفع. التطبيق اليوم لا يفتح أي WebView إلا لتضمين Instant View.
5. الدفع والنجوم وبريميوم. مزود دفع وتدفق كامل وحالات فشل واسترداد وسياسات متجر. بند مالي وحسّاس، ليس شاشة.
6. المجتمعات. نوع ند جديد في الطبقة وقاعدة البيانات، وليس شاشة إضافية.
7. الثيمات. الرسمي يوزّع ثيمات `.attheme`، وMonogram يعتمد ألوان Compose، فاستيراد ثيمات تليجرام يحتاج محرك ثيمات مستقل.
8. العربية وRTL. Compose يدعم الاتجاه، لكن كل تخطيط مخصص يحتاج تدقيقًا وترجمة 9 لغات قائمة، أي عمل عرضي يمس كل الشاشات.

## ما يتفوق فيه Monogram أصلًا

- الحجم والبنية: أزال TDLib في 0.4.0 واستبدله بـ MTProto مكتوب بـ Rust، وأعلن حجمًا تحت 30 ميغابايت، مقابل عميل رسمي ضخم بمكتبة أصلية ثقيلة.
- Kotlin وCompose وMaterial 3 بتخطيطات تتكيف مع التابلت والطي (README).
- محرر Markdown وHTML كامل داخل المحرر، مع LaTeX وتلوين كود عبر markup-rs. الرسمي عنده عرض LaTeX وتلوين كود، لكن ليس محررًا كاملًا بهذا الشكل.
- دعم UnifiedPush إلى جانب FCM، أي إشعارات بلا خدمات جوجل. الرسمي يعتمد FCM.
- إدارة بروكسي أعمق: طابور فحص لكل بروكسي، ومراقبة صحة وزمن استجابة.
- قرار تصميمي بعدم إدراج إعلانات القنوات ولا NFT ولا عملات (README)، بينما الرسمي يعرض رسائل ممولة وعنده محفظة TON.
- الترجمة والملخص بالذكاء الاصطناعي مع مزود متوافق OpenAI تختاره أنت، لا مزود تليجرام فقط (0.6.0).

## ما لم أستطع تأكيده

- اختبارات الاستفتاء (Quiz) كإنشاء، لا كعرض.
- الملصقات المميزة.
- الرسائل ذاتية الحذف وTTL للمحادثة: لا كود، لكن لم أستبعد أنها تُدار من الخادم فقط.
- الوضع الليلي التلقائي.
- خيارات جودة إرسال الفيديو: يوجد `VideoCompress.kt` و`VideoQuality.kt`، لكن لم أتحقق من الخيارات المعروضة للمستخدم.

## ترتيب العمل المقترح

1. دفعة الحواجز الخمسة (كلها صغيرة، وبعضها أيام): حظر مستخدم، مغادرة أو حذف محادثة، تعديل الملف الشخصي، قفل التطبيق، تسجيل رسالة صوتية مع صلاحية RECORD_AUDIO.
2. دفعة الهيكل الاجتماعي: إنشاء مجموعة وقناة، إضافة أعضاء، روابط دعوة، قائمة جهات اتصال ومزامنة دفتر الهاتف، حذف السجل.
3. دفعة الخصوصية: صفحة Privacy وأمان، تفعيل 2FA، إدارة المحظورين.
4. العربية وRTL، لأنها بوابة الاستخدام عندك شخصيًا، ويمكن تنفيذها بالتوازي مع أي دفعة.
5. المكالمات، بوصفها المشروع الكبير الأول، ثم القصص، ثم المحادثات السرية، ثم تطبيقات الويب، ثم الدفع.

## المصادر

- Monogram: https://github.com/monogram-android/monogram · الإصدارات: https://github.com/monogram-android/monogram/releases · المسائل: https://github.com/monogram-android/monogram/issues
- النسخة المتفرعة: https://github.com/foolup47/monogram (فرع develop، أُنشئت 26 ديسمبر 2026)
- عميل تليجرام الرسمي: https://github.com/TelegramMessenger/Telegram-Android (DrKLO/Telegram يحوّل إليه)
- Telegram X: https://github.com/TGX-Android/Telegram-X
- مسائل مفتوحة استندت إليها: #383 و#319 (المكالمات)، #342 (RTL)، #203 (حذف كل الرسائل)، #93 (مزامنة الجهات)، #99 (إرسال جهات)، #108 (بريميوم)، #330 و#376 (المواضيع)، #353 (ويدجت)، #240 (بحث الإعدادات)، #106 (تعريف أولى)، #104 (التتبع)، #272 (الإرسال باسم قناة)، #89 (ثيمات)، #331 (GIFs)
