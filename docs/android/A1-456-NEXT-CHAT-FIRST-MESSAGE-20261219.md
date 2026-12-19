# ПЕРВОЕ СООБЩЕНИЕ СЛЕДУЮЩЕМУ ГЛАВНОМУ ANDROID-ЧАТУ — A1-456

Продолжаем **CELIKOM Android A1, Stop/Start P0 + ложные статусы песен**. Ты новый главный чат. Предыдущий чат **не исправил P0**, а APK **24025589 владелец отклонил на HONOR 50**. Больше не повторяй «сверить ID / ещё попробовать reselect» без изучения всей истории — это многократно делалось.

**ОБЯЗАТЕЛЬНО прочитай полностью, до любых изменений:**

**Новую решающую передачу:** [A1-456: 24025589 FAIL → 24025588 GOLDEN](A1-456-24025589-REJECTED-24025588-GOLDEN-ROLLBACK-HANDOFF-20261219.md).

**И старые (это НЕ опционально):**
- [A1-405 HISTORY AND REGRESSION LEDGER](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md) — вся история ложных NONE и аудио, попытки восстановления и ошибки.
- [A1-405 FALSE NONE root-cause](A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md) и [owner false-NONE evidence](A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md).
- [A1-405 три статусные стратегии](A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md).
- [A1-438 Stop/Start failure](A1-438-24025586-OWNER-FAIL-START-RECOVERY-AND-PANEL-FLICKER-DZ-20261218.md) и [три уже согласованные аудиостратегии](A1-438-THREE-SOURCE-STRATEGIES-ITERATIVE-RESEARCH-20261218.md).
- [A1-436 24025585 earlier Start/reprepare failed proof](A1-436-24025585-HONOR50-OWNER-AUDIO-OBSERVED-STOP-START-FORENSICS-20261218.md).
- [A1-P0 experimental 24025589](https://github.com/manufact-test/nomusic/blob/experiment/android-a1-stop-start-p0-20261219/docs/android/A1-P0-STOP-START-EXPERIMENTAL-IMPLEMENTATION-HANDOFF-20261219.md).
- [Основная UI-передача](A1-MAIN-UI-NEXT-CHAT-HANDOFF-20261219.md).

**ЗАМОРОЖЕН ПОЛНЫЙ GOLDEN v24025588:**
- GitHub `manufact-test/nomusic`.
- Frozen branch `recovery/android-a1-v24025588-golden-source-20261219`, HEAD **`09d8a1e3c445b060bcab94e392a094c506823627`**, whole Git tree **`96882028367d6689146ec28aa3fea1199db49713`**. Ветка уже создана и SHA сверены — НЕ ПЕРЕДВИГАЙ И НЕ МЕНЯЙ её!
- Оригинальный signed APK `CELIKOM-A1-MAIN-24025588-UI-P0-OPEN.apk`, SHA256 `3b3366f36adedb1fbee5533844e195fd4bf8b0bb25905fb7f459e6f773955d2d`. Резервный ZIP с APK и manifest в **приватной ChatGPT Library `/CELIKOM/Android/CELIKOM-A1-GOLDEN-24025588-RESTORE-20261219.zip`**; folder https://chatgpt.com/library/d/6ae37a5c106c8191a8c9b8a20c21eb35. Не выкладывать APK/ключи в публичный GitHub.
- **Твоя рабочая ветка должна начинаться ОТ GOLDEN SHA, а не от main/v89.** Не делай выборочного «отката трёх файлов»: целиком восстановить исходное дерево, тесты, workflow, Android assets, package/signing. Живая main ветка осталась историей отклонённого эксперимента.
- Владелец уже устанавливал 24025589: для безопасного UPDATE_EXISTING поверх неё нужен номер **строго больше 24025589** и тот же сертификат SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`. Не предлагай удалять приложение/данные. Не выдавай простую старую 24025588 APK как in-place downgrade.

**ФАКТЫ с реального HONOR 50:** Stop — текущая заранее открытая CELIKOM-версия может доиграть, потом оригинал (это согласованная семантика, не отдельный новый баг). Start — зелёный статус и signed grant, но реальная подмена не возвращается даже при следующих переключениях. Скрин «Ау — 10AGE, Ramil'»: UI утверждает «Версия ещё не загружена» и показывает «Загрузить/Предложить», хотя владелец говорит, что версия есть. Raw диагностика `CELIKOM-A1-Diagnostics-1797670803862.txt` передана владельцем; она обезличена и НЕ может самостоятельно отождествить digest с песней. В логах `START_GRANT_WAIT=GRANT_READY`, `START_FRESH_RELOAD=REPREPARE_REQUESTED`, `PLAYER_CONTROL=PLAY_FROM_MEDIA_ID`, **DTO_PATCH_0/нет подтверждения нового выбранного звука**; для статусов ранее известная ловушка: metadata NOT_INDEXED → numeric fallback → `NONE` неправильной редакции. **CI v89 был PASS, но owner PHONE FAIL — не повторять этот способ как готовый.**

**ЗАДАЧА:** сначала восстанови из документов уже опробованные пути A1-405/413–427/436/438/эксперимент 24025589 и найдите реальное не закрытое техническое звено, вместо повторной сверки или новых общих догадок. Затем при наличии причинно проверяемого решения исправь P0 и отдельно false NONE, не ломая **рабочую обычную подмену v88**, безопасные grants/owner, аккаунт, диагностику и UI. Из v89 **можно отдельно взять только маленькую полезную UI-правку**: убрать серую фразу о приложенной диагностике в техподдержке, но после сверки pristine baseline. Никаких Player.stop/pause, слепого seek/reselect, поздней DTO-мутации, подмешивания MP3 в AAC, подмены ID, запретных старых обходов.

**РЕЛИЗ:** после реальных source/JS/JVM/HTTP/Android compile gates — **одна приватная подписанная APK** `versionCode>24025589` поверх текущей, тот же package/cert, оригинал не размещать в открытом GitHub. `modeEnabled` и подписанный grant не считать акустическим успехом. P0 закрыть только после проверки владельцем на HONOR 50: Stop → следующие оригиналы → Start → действительно звучат одобренные CELIKOM-версии; плюс верные статусы и отсутствие ложной возможности загружать уже имеющиеся версии.

**Владелец в этом чате просил только сохранить GOLDEN, обновить документы и дать передачу.** Никаких новых фиксов/релизов при передаче не было. Не объявляй, что что-то исправлено, пока это не подтверждено; после исследования переходи к реальной работе.
