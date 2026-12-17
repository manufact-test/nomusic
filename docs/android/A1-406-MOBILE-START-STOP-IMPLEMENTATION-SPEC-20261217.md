# CELIKOM Android A1-406 — мобильные «Старт» / «Стоп», убрать «Вернуть оригинал»

> **АРХИВ / OWNER REJECTED 17.12.2026:** A1-406 была реализована в подписанной APK **24025566** (build #50051562417), но ручная проверка HONOR 50 выявила неработающее ожидаемое переключение Start/Stop, отсутствующие CTA в notification, двойные панели и визуальные скачки. Этот документ сохраняет **исходное ТЗ до реализации**, поэтому фразы ниже «не реализовано» исторические, а не актуальные. **Действующее ТЗ: [A1-407 owner rejection/remediation](A1-407-24025566-HONOR50-OWNER-REJECTION-REMEDIATION-SPEC-20261217.md)**; [текущий NEXT-CHAT](NEXT-CHAT.md).


**Дата решения владельца:** 17.12.2026  
**Статус:** согласован объём, **реализация НЕ начата; Android-код НЕ менять в документационном checkpoint**.  
**Репозиторий:** `manufact-test/nomusic`  
**Изолированная ветка A1-406:** `experiment/android-a1-406-start-stop-owner-20261217`  
**База ветки / последняя практически проверенная Android-версия:** commit `5ea054478b7e5c360002f9853a290a8d5a584afd`, owner APK versionCode **24025565** (исходники APK на `00ed460a2947b1a2dfea2f762ad296c141f5dc09`; последующие изменения в базе были документационными).  
**Build 24025565:** [CI #50040694419](https://github.com/manufact-test/nomusic/actions/runs/50040694419) PASS, signer/UPDATE_EXISTING подтверждены. Owner сообщил, что звук и статусы в основном в порядке, [разбор диагностики](A1-405-24025565-HONOR50-OWNER-DIAGNOSTIC-20261217.md); не считать это тотальным PASS всех 1539 песен.  
**Frozen audio code baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Действующая рабочая схема MAINLINE-1/FILEINFO сохраняется. Базовую ветку A1-405 не переписывать и не перепроверять с нуля.

## 1. Принятое владельцем решение

1. **Полностью убрать кнопку «Вернуть оригинал» / «Включить оригинал» из мобильного CELIKOM Android UI**. Она больше не нужна как пользовательская функция. Это НЕ разрешение удалять автоматический original/fail-open fallback, переписывать аудиомеханизм или ломать воспроизведение оригинального Яндекса.
2. **Остаются две кнопки: «Старт» и «Стоп».** Сделать их функциональными, предсказуемыми и безопасными. Обе управляют **подменой CELIKOM**, а не обычными Yandex Play/Pause/Stop.
3. **Веб-расширение Chrome, Windows, сервер, каталог, другие UI, аккаунты и подписка остаются без изменений**. Удаление restore относится **только к мобильному Android UI**.
4. Сейчас только анализ, документация и передача задачи. **Никакой APK и никаких изменений runtime в этом checkpoint**.

### Требуемая семантика (без обещаний невозможного)

- **Старт**: после подтверждения owner session/entitlement разрешает подмену CELIKOM для текущего и последующих треков. Если текущий Yandex source можно безопасно обновить через уже доказанный точный контракт — проверить и использовать; если нельзя — не останавливать музыку и не заявлять ложный «CELIKOM уже звучит». Различать «режим включён» и «фактически воспроизводится CELIKOM».
- **Стоп**: немедленно отзывает право на **новые** подмены/grants/отложенные повторные запуски, отменяет pending Start и удерживает явный выбор пользователя. **Не должен автоматически вызывать Yandex Player.stop() / MediaSession.stop()**, ставить на паузу, перескакивать на другой трек, делать небезопасный reselect или перекраивать текущий decoder. Уже открытый аудиопоток может остаться до естественной смены источника: это нужно явно учесть в UI/проверках, а не утверждать немедленную смену на оригинал. Мгновенное переключение на оригинал **не цель A1-406**.
- Обычный Яндекс должен оставаться доступен при отсутствии версии, остановленном CELIKOM и ошибках подмены; preserve fail-open. Не превращать «Стоп» в чёрный экран или немую музыку.
- Если user нажал Stop во время Start/auth/network/grant wait — **Stop выигрывает**: никакой поздний callback или auto-start не должен снова включить CELIKOM. Повторный Start — только новая явная команда либо ранее согласованное существующее автоматическое включение, не в обход Stop.
- При отказе/недоступности нельзя показывать «Работает» как подтверждённый звук. Показывать честное состояние и повторяемое действие.

## 2. Подтверждённая карта текущего кода — не искать заново

Корень Android: `android/native-yandex-hooklab/exit-callsite-witness-module/`. Java package: `pro.celikom.a1exitwitness`. Ориентировочные строки верны на базе `5ea0544`, проверять в live HEAD перед правкой.

| Слой | Файл / ориентир | Что уже установлено |
|---|---|---|
| Мобильный HTML и JS | `app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java` | `ORIGINAL_HTML` содержит три data-action: `start`, `stop`, `restore` (стр. 42); рядом CSS и инжектируемый `EXTENSION_JS` (стр. 43–45); allowlist `ACTIONS` включает все три (стр. 47–52). `Bridge.post` → `dispatch` (стр. 336–343, 651+). |
| Mobile dispatch | тот же файл, `dispatch` 671–686 | Start → `commands.start()` + слепой `snapshot` через 1300ms; Stop → `commands.stop()` + мгновенный `snapshot`; Restore → `commands.restore()` + мгновенный `snapshot`. Нет подтверждения завершения audio-switch. |
| Mobile UI state | тот же файл, embedded JS `applySnapshot`, `snapshot()` 617–649 | Показывает «Работает» из `control.enabled()`, **не из факта звучания версии**. Кнопки переключаются на базе этого булева состояния. Проверить последовательность постов и инвалидацию устаревших состояний. |
| Команды верхнего уровня | `ExitCallsiteWitness.java` 11489–11738 | Анонимный `NativeCelikomWebPanel.Commands`: start 11500–11513, stop 11514–11587, restore 11588–11728. Работа с `CURRENT_CUSTOMER_SONG`, exact renderer и selected publisher MediaSession здесь. |
| Server auth/enable | `NativeOwnerControlPlane.java` `start(Status)` 1304–1346 | `config` → access/session → `auth/activate` → entitlement → `bridge.startForAuthenticatedOwner` + `enabled=true`; callback async. Не путать server ENABLED с verified audio switch. |
| Local revoke | `NativeOwnerControlPlane.java` `stop()` 1347–1357 | epoch++, pending grant invalidate, `bridge.stopForAuthenticatedOwner()`, `revokeOwnerDecodedAudio()`; **existing decoder/source не переписывается посреди песни**. Это полезный изолированный механизм отключения подмены. |
| Start source grant | `ExitCallsiteWitness.java` `requestManualCurrentTrackStart` 11955–12113; `whenCurrentTrackAudioReady` в `NativeOwnerControlPlane.java` 587–620 | Правильно требует original source-bound `currentExactPublisherTrackIdForSource()`, проверенный signed grant, затем попытка exact reselect. Сохранять worker thread, strict owner epoch и current revision. |
| Start completion | `ExitCallsiteWitness.java` `schedulePublisherStartVerification` 7464–7519 | **Конкретный кандидат на баг:** после ожидания grant по `exactPublisherTrackId`, проверка `hasFreshFileInfoGrant(attempt.pinned.id,...)` / `hasVerifiedCurrentTrackReplacement(attempt.pinned.id)` берёт ID UI/MediaSession из `pinned.id`. Они не обязаны быть одним original source Track ID. НЕ исправлять слепой подстановкой каталожного metadata ID: источник должен быть доказан. |
| Stop side effect | `ExitCallsiteWitness.java` 11544–11585, `dispatchExactOwnerPlayerStop` 7385–7415 | После `control.stop()` вызывается **Yandex Player.stop()** на точном плеере и fallback `NativePublisherTransport.stop()` через MediaSession. Вероятно, это противоречит требуемому смыслу Stop и рискует обрывать музыку. Требует минимального отделения STOP_CELIKOM от STOP_PLAYER. |
| Exact player/transport | `NativeRendererStreamEvidence.java` 670–817, 831–908, 1040+; `NativePublisherTransport.java` 28–205 | Существуют identity-guards, source reload tickets, position/seek; но direct transport dispatch **не доказывает audible**. Их нельзя обходить и нельзя вырывать вместе с удаляемой UI restore (часть нужна Start). |
| Historical control research | `docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`; `A1-338...`, `A1-339...`, `A1-340...` | В оригинальном Yandex #120 подтверждены direct `Player.play()`/`pause()`, но MediaSession dispatch→точный текущий Player receiver доказан не полностью. Поэтому не вводить новые абстрактные transport callbacks «по имени». |

**Важнейшая граница:** `NativeWindowSongPresence` после A1-405 разрешает статус APPROVED/получение server catalogue ID для UI. **Это не доказательство**, что MediaSession ID, catalogue ID и source setter Publisher Track ID совпадают и что можно безопасно переключить звук. Не присваивать status-derived ID прав доступа к audio source. Сохранить `APPROVED/PENDING/NONE`, My Wave CTA, текущий UI status, а также accepted audio.

## 3. План реализации для следующего чата (последовательно, без нового общего расследования)

**Этап 0. Сохранение и сфокусированная диагностика (read-only).**
- Проверить live HEAD новой ветки, сравнить с `5ea054478b7e5c360002f9853a290a8d5a584afd`. Убедиться, что на момент начала это docs-only.
- Прочитать перечисленные выше конкретные методы и `NativePublisherTransport`, `NativeRendererStreamEvidence`, `NativeCurrentSong.State`, JS `applySnapshot`. Не начинать общий DEX scan/Hostinger investigation.
- Изучить существующие `CUSTOMER_PUBLISHER_TRANSPORT`, `MAINLINE_OWNER_AUTO_START`, `START_GRANT_WAIT`, `RESTORE`/stop traces в сохранённых owner evidence, если доступны; в последнем owner TXT **не было нажатий этих кнопок**. Не считать статический вывод runtime доказательством.
- Зафиксировать точный command/state table: ID источник, revision, owner epoch, источник активации, возможные pending continuations, результат Stop.

**Этап 1. Убрать Restore только из мобильного UI.**
- Удалить мобильный `data-action=restore` из `ORIGINAL_HTML`; очистить только связанные мобильные CSS и JS listeners/allowlist/dispatch, если необходимо. `NativeCelikomWebPanel.Commands.restore` и тяжёлый internal restore code **не удалять вслепую**: сначала отделить от логики Start и fallback, потом оставить недостижимым или удалить только после proving no dependency.
- Не менять `extension/src/popup/popup.ts` или `extension/src/player/replacement-controller.ts`, server/backend or Windows.
- Проверить что верстка двух кнопок, upload/suggest, доступ, диагностическая кнопка и закрытие panel не затронуты.

**Этап 2. Реальный «Стоп» = revoke mode, НЕ player.stop.**
- Уточнить реальные call sites `control.stop()` и эффекты `ownerManualStopped` / auto-start; удалить лишь лишнее user STOP→`dispatchExactOwnerPlayerStop` (не функцию, пока она необходима другим control paths). Сохранить epoch/grants invalidation and any separate internal safety stop triggers.
- Никакого forced restart current source. При активной подмене сохранять безопасное воспроизведение, запрещая новые CELIKOM grants/DTO patches; после естественной смены трека — только оригинал. Проверить, что Stop не мешает оригинальному Yandex транспортному управлению.
- Учитывать Stop during STARTING, in-flight `auth/activate`, pending FileInfo grant, song change, close/reopen panel, app activity lifecycle и restart. Явный Stop не должен отменяться автостартером/логином без documented policy.
- **Проверка восприятия:** Stop может выключить дальнейшую подмену без мгновенной замены *уже открытого* аудиопотока. Не маскировать это словами «оригинал восстановлен».

**Этап 3. Настоящий «Старт».**
- Сохранить существующий правильный источник `currentExactPublisherTrackIdForSource()` для audio/grant.
- Найти и устранить точную несогласованность между exact audio ID и pinned UI ID в `schedulePublisherStartVerification`, а также остальные такие же сравнения в start attempt/restore paths. Хранить доказанный exact audio ID в pinned attempt с неизменяемой owner/revision/source generation идентичностью; не брать случайный UID из snapshot.
- `start` config/entitlement/network логика и аудиозапуск должны быть последовательны и выдавать подтверждённое состояние по результату, а не после фиксированных 1300ms. Нельзя запускать второй Player, задерживать обычное playback, мутировать decoder или принимать stale callbacks.
- Если на уже играющем треке невозможно доказать safe reselect/position, включить право на **следующие** FileInfo без ложного заявления про текущий audio; для настоящего успеха mid-song требовать отдельный accurate source evidence и отсутствие остановки музыки.

**Этап 4. Реальное состояние кнопок.**
- Один authority для user intent/start-stop generation + owner epoch (конкретное место выбрать после чтения call graph), отличающий `STOPPED`, `STARTING`, `ENABLED`, `FAILED` и **audio actually substituted**. Не использовать только `control.enabled()` для утверждения о текущем звуке.
- Race handling: START→STOP, STOP→START, login/verify auto-Start после явного Stop, повторный тап, A→B→A, сессия/epoch сменились, WebPanel reopened. Старые completion никогда не меняют новую intent.
- Не вводить polling, 3-секундные задержки UI и постоянные retries ради фиктивного успеха.

**Этап 5. Регрессии, CI, одна APK и HONOR 50.**
- Добавить tests на мобильный DOM/no restore action, `Bridge.post`/action dispatch, stop→no Yandex stop, start exact ID vs mismatching MediaSession/catalog ID, last-intent-wins, grant wait timeout, no entitlement, pending song revision, preserved playback, status CTA.
- Использовать существующие тесты: `android/native-yandex-hooklab/tests/a1-386-publisher-reload/src/pro/celikom/a1exitwitness/NativePublisherReloadTicketTest.java`, `android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeRendererStreamEvidenceTest.java`, `android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs`, A1-405 status HTTP/JS fixtures, source compile only. Без изменения owner audio paths — подтверждать protected diff.
- **Workflow caveat:** существующие `android-a1-405-*-jvm.yml`, `android-a1-405-source-compile-only.yml` и owner-build-only **жёстко привязаны к ветке A1-405**. При разработке обеспечить CI именно для изолированной A1-406 (минимальные controlled workflow copies/dispatch). Не объявлять тесты со старой ветки PASS нового кода.
- После всех зелёных тестов и безопасного source compile — одна подписанная приватная Android **UPDATE_EXISTING** APK для HONOR 50, **версия больше 24025565** (вероятный следующий versionCode 24025566, но проверить действующий максимум). Проверить все hardcoded version gates + CI fixtures **до** полного build (в A1-405 на этом были две остановки). Signer/package/draft-only без публикации, без удаления приложения/очистки данных.
- Manual matrix: включённая approved-песня, настоящая отсутствующая из My Wave, «Хлоп-Хлоп», «Кокаин 2025», «Сверху видно всё», 12+ переходов, Stop during start, Start/Stop repeatedly, обычное управление Яндексом, длительное воспроизведение, сон/пробуждение, popup close/reopen, restart, отсутствие account/passport prompt. Проверить отсутствие паузы/обрыва/скачка по позиции и что status CTA на уже загруженных версиях не разблокируются.
- Любой regress audio/status → **NO_GO** и точечный revert в новой ветке; базовая 24025565 и старую ветку не трогать. Не заявлять успех без owner HONOR 50.

## 4. Не менять / отдельные исторические решения

- MAINLINE-1: `FileInfo` request/response patch, signed grant/Range check, Cipher passthrough, original source setter/period, decoder, MediaCodec, AudioTrack, timing/latency и seek, upload/song status resolver, owner entitlement backend.
- Системный Android Account/Passport, signer, package name, device permissions, A1-404, Chrome extension original button and browser fail-open.
- Не перезапускать расследование «Хлоп-Хлоп» и «Кокаин» (A1-405): рабочие версии сохранять, если не получено новое доказательство ошибки.
- Не удалять механизмы original fail-open, просто **убрать ненужную ручную кнопку из mobile UI**.
- Не добавлять второй ExoPlayer, глобальные Player hooks, brute-force identity, silent fallback to unrelated tracks, бесконечные retries или горячее переписывание текущего AudioTrack.

## 5. Дополнительные материалы / источник истины

- [A1-405 owner diagnostic 24025565](A1-405-24025565-HONOR50-OWNER-DIAGNOSTIC-20261217.md)
- [A1-405 owner evidence / signed build](A1-405-24025564-READONLY-CAUSE-AND-SAFETY-BOUNDARY-20261217.md)
- [A1-337 player/control map](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md)
- [A1-338 cross-DEX control dispatch](A1-338-MAINLINE-1-CROSS-DEX-CONTROL-DISPATCH-STAGE-B-IDENTITY-20261210.md)
- [A1-339 MediaSession Runnable dispatch](A1-339-MAINLINE-1-MEDIASESSION-RUNNABLE-DISPATCH-20261210.md)
- [A1-340 exact Runnable candidates](A1-340-MAINLINE-1-EXACT-RUNNABLE-CANDIDATE-CONTROL-PATHS-20261210.md)
- [A1-386 original Stop/Restore previous experiments](A1-386-EXACT-STOP-FRESH-RESELECT-IN-PROGRESS-20261212.md)
- [Next chat first message](A1-406-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md)

**Вердикт этого checkpoint:** решение пользователя записано, scope передан; на A1-406 изменены **только документы**. Ни AUDIO, ни WebPanel runtime, ни APK пока не менялись.
