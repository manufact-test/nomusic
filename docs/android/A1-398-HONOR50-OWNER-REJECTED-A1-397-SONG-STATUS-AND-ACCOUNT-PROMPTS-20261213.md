# A1-398 — HONOR 50 отклонил A1-397: нестабильный song status и повторный запрос доступа к аккаунту

Дата: 13.12.2026  
Статус: **A1-397 NOT ACCEPTED.** Владелец установил A1-397 поверх CELIKOM на HONOR 50. Нестабильное определение песни/наличия версии осталось. Повторно появилось системное окно запроса доступа к аккаунту Яндекса. Новую APK пока не собирать.

## 0. Главное для следующего чата

Это прямое продолжение CELIKOM Android A1. Не начинать с нуля и не менять MAINLINE-1.

Теперь есть две независимые P0-задачи:

1. **Song identity / presence / две кнопки:** A1-397 не исправила поведение на реальном HONOR 50. Нужно выяснить, почему FileInfo Publisher Track ID редко связывается с текущей metadata revision, и почему отображаемый статус/доступность «Загрузить версию» и «Предложить песню» остаются непредсказуемыми.
2. **Account access prompt:** снова появилось системное окно Android с запросом доступа приложения «Яндекс Музыка» к аккаунту Яндекса. Владелец не подтвердил, что хочет предоставлять такой доступ. Не нажимать «Разрешить». Нужно установить точный package/API/call path, который вызывает запрос, и устранить нежелательный запрос без обхода Android account ownership и без потери существующей CELIKOM-сессии.

Это две отдельные задачи. Не исправлять одну через изменение другой.

**A1-397 не принята.** Успешная сборка APK и зелёные отдельные JVM/static tests не означают, что song status исправлен. Не выдавать новую APK до доказанного исправления и обязательных CI gates.

## 1. Репозиторий и точка продолжения

- GitHub: `manufact-test/nomusic`
- Единственная рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Branch HEAD перед этим документационным обновлением: `d6fe4aeff70235533d8598ede54e3bccec0240c3`
- Последний функциональный runtime code commit A1-397: `a4b9b20d281bd6701e9227ded988ac5f501cd822` (ExitCallsiteWitness correlation call).
- Последний функциональный NativeCurrentSong commit: `085c015890899ac8f39adaaef497d3e3cae66bd0`.
- База runtime code до A1-397: `705e0b1117fa263a344f721b7d67ae3d39d4977c`.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

После этого документа получить live branch HEAD заново. Не считать HEAD ветки runtime code HEAD.

### A1-397 APK, которую проверил владелец

- Draft Release ID: `480599475`
- Draft tag: `celikom-a1-397-owner-test-49134859668-1`
- Release: [CELIKOM A1-397 — HONOR 50 owner test](https://github.com/manufact-test/nomusic/releases/tag/untagged-72a00b0da8a57ce019a0)
- APK: `CELIKOM-A1-397-SONG-IDENTITY-CORRELATION-REPAIR-HONOR50-20261213.apk`
- Размер: `71,974,892` bytes
- SHA-256: `581220147e1160536995eabdeb6253441918bdeae3a9b305089c2d0160de8036`
- Build-only run: `49134859668` — SUCCESS; приватный Draft Release создан.
- Product release не опубликован.

**CI status нельзя представлять как полный PASS:**
- Standard workflow run `49134859661`: `jvm-issuer-proxy-contract` — SUCCESS.
- Job `actual-2025-own-lspatch2-disposable-native-arm13` — **FAILURE / NO_GO**.
- В его отчёте: `observed_samples=25`, `resumed_observations=0`, `stable=false`, `fck_response_boundary_gate=NO_GO`, `fck_response_hook_status=NOT_SEEN`, `native_clone_main_75s=false`. Audio/account не тестировались.
- Owner build-only run прошёл и создал APK через существующий manual owner-test path, но это не превращает ARM13 NO_GO в PASS.

Не повторять сборку с manual exception как будто все gates зелёные. Следующая APK — только после реального устранения причин и честного прохождения обязательных gates либо отдельного разрешения владельца на конкретный исключительный тест.

## 2. Что владелец сообщил после установки A1-397

Последовательность наблюдений:

1. Первый вход в «Мою волну»: статус показал, что песня не найдена / предложил попробовать ещё раз.
2. Переход на нашу песню из альбома: статус отображался корректно.
3. Возврат в «Мою волну»: в этот раз статус тоже отображался корректно.
4. После выхода из CELIKOM и повторного запуска началась нестабильность: часть песен показывается правильно, часть — неправильно, часть остаётся без статуса.
5. Снова появилось системное окно «Запрос доступа» с приложением «Яндекс Музыка» и аккаунтом Яндекса. Владелец не подтверждал, что хочет выдавать это разрешение.

Итог:
- A1-397 по song identity / presence / buttons — **FAIL**.
- Возврат системного account access prompt — **новый FAIL / security concern**.
- Не просить удалить CELIKOM, очищать данные, выходить из аккаунта или менять настройки аккаунтов.
- Если окно снова открыто, безопасное действие — «Отклонить», не «Разрешить».

## 3. Диагностика A1-397: song identity и кнопки

Приватный файл владельца:
- `CELIKOM-A1-Diagnostics-1797180581687.txt`
- 2,706 строк; 244,637 bytes.
- SHA-256: `564eeb51ad5d58c1a08e4e575882aaa51dda03a8675e7aaffa7317de76047d82`.

Сырой TXT не добавлять в публичный GitHub-репозиторий. Использовать только агрегированные безопасные счётчики и enum-причины.

### Что видно в логе

- `CUSTOMER_CURRENT_SONG`: 122 `IDENTITY / EXACT_TRACK_ID`, 10 `IDENTITY / UNKNOWN`, 1 `ACTIVE_MEDIASESSION / OBSERVER_READY`. Это наблюдение MediaSession identity; само по себе оно **не доказывает**, что Publisher Track ID привязан к этой revision.
- `AUDIO_FCK_REQUEST / TRACK_ID_RECORDED`: 9 запросов FileInfo.
- В `MAINLINE_PLAYBACK_TRACE` только **1** `FILEINFO_REQUEST / TRACK_ID_BOUND_TO_CURRENT_REVISION`. Следовательно, в этой сессии из девяти захваченных FileInfo requests только один отражён как привязанный к current revision. Остальные не доказаны как привязанные к текущей песне.
- `CUSTOMER_VERSION_STATUS`: только 2 события `PRESENCE_OK / APPROVED`. В экспорте нет безопасной связи этих двух ответов с конкретным title/MediaSession revision/Publisher Track ID и состоянием кнопок. Нельзя доказать, что оба APPROVED относятся именно к песням, которые владелец видел в этот момент.
- `AUDIO_FCK_REPLACEMENT`: 4 `FILEINFO_DTO / PATCHED`, 5 `OWNER_GRANT / PENDING_OR_UNAVAILABLE`.
- `AUDIO_FCK_RESPONSE_JOIN`: 9 `RESPONSE_NOT_ELIGIBLE` и 9 `NO_CURRENT_SOURCE`. Это отдельная audio grant/source correlation цепочка. Не смешивать её с CELIKOM presence UI и не менять аудиотракт ради кнопок.
- `MAINLINE_AUDIT_PROOF`: `EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY_SOURCE_FIRST_READ_ONLY_YES`. Это ещё одна граница audio evidence, а не доказательство причины кнопок.
- `A1_SOURCE_PROBE`: `CURRENT_CREATOR_SOURCE_JOIN / NOT_ATTEMPTED`, `CURRENT_READ_NO_EXACT_SETTER / NONE`, `SOURCE_FIRST / NOT_CONNECTED`, `SEEK / NOT_VERIFIED`. Оставить это в отдельном frozen audio контуре.

### Вывод по song status

A1-397 изменила верхнеуровневую корреляцию, но реальная сессия всё ещё показывает крайне малое число привязок FileInfo request к current revision — 1 из 9. Это согласуется с частыми UNKNOWN/неподтверждёнными статусами. При этом лог не позволяет установить, какой из двух APPROVED ответов владелец видел на какой песне; поэтому нельзя объявлять конкретный false-positive response доказанным только по этому TXT.

Не добавлять ещё один heuristic на основе callback timing, пока не установлено, почему существующие запросы не проходят текущий claim и при каких условиях реально происходит prefetch.

### Что важно в существующем UI

- `NativeCurrentSong.State.canSuggest()` разрешает Suggest только если есть song snapshot, пользователь CELIKOM вошёл, статус не обновляется и `versionStatus == "none"`.
- `canUpload()` дополнительно требует валидную длительность.
- `NativeCelikomWebPanel.renderCurrentSong()` выставляет disabled/aria-disabled для «Предложить песню» и «Загрузить версию» из `canSuggest` / `canUpload` полученного native state.
- Значит, не надо принудительно включать кнопки в JS или менять бизнес-правила. Сначала исправить достоверность native song snapshot → Publisher Track ID → versionStatus; затем доказать, что один и тот же snapshot/revision управляет текстом и обеими кнопками.

Контракт остаётся fail-closed:
- `approved` / `pending` — обе кнопки недоступны;
- `none` — действия доступны только по существующим правилам аккаунта и длительности;
- `checking` / `unknown` / `error` — обе кнопки disabled;
- обычная песня из «Моей волны» не должна получать ложный `approved` или `pending`.

## 4. Диагностика A1-397: повторный запрос доступа к аккаунту

### Что фактически присутствует в коде

Сравнение runtime code от `705e0b1117fa263a344f721b7d67ae3d39d4977c` до A1-397 показало, что функциональные изменения A1-397 затрагивали только:
- `NativeCurrentSong.java`;
- верхнеуровневые методы корреляции в `ExitCallsiteWitness.java`.

AccountManager/Passport bridge не был функционально изменён A1-397. Он уже существовал в A1-396 runtime baseline. Поэтому нельзя утверждать, что A1-397 впервые добавила этот bridge. Но новый owner diagnostic доказывает, что bridge активно исполняется в этой установке.

### Факты из нового TXT

- `ACCOUNT_BRIDGE / QUERY / STOCK_TO_OWN`: 48.
- `ACCOUNT_BRIDGE / CONSTRUCTOR / STOCK_TO_OWN`: 48.
- `ACCOUNT_ADD / CLONE_OWN / DENIED`: 96.
- `ACCOUNT_QUERY / PUBLISHER_TYPE / ZERO`: 192.
- `ACCOUNT_QUERY / CLONE_OWN / ZERO`: 6.
- `ACCOUNT_REGISTRY / ANDROID / RETURN`: 102.
- `ACCOUNT_OWNER`: 6 раз `OWN_ABSENT / PUBLISHER_PRESENT`.
- `ACCOUNT_STATE / CLONE_OWN / ZERO`: 6 раз.
- `MASTER_TOKEN_HOOK / REGISTERED`: 6.
- `MASTER_TOKEN_DECRYPT_HOOK / REGISTERED`: 6.
- При этом фактических событий `MASTER_TOKEN_READ` и `MASTER_TOKEN_DECRYPT` в TXT — **0**.
- `PASSPORT_OBSERVER / REGISTERED` и `PASSPORT_PROCESS / APPLICATION_READY`: по 5.

### Что делает существующий bridge

В `ExitCallsiteWitness.installCloneAccountTypeBridge()`:
- перехватывается публичный `Account(String,String)` и тип издателя remap-ится в clone-owned account type;
- `AccountManager.getAccountsByType(stockType)` направляется на clone-owned type;
- `addAccountExplicitly` не подменяет результат и не подавляет исключение — операция проходит в реальный Android AccountManager, а hook только классифицирует результат;
- отдельно регистрируются read-only наблюдения registry/password/decrypt.

В новом логе clone-owned authenticator отсутствует, publisher authenticator присутствует, clone-owned account count равен нулю, а попытки `addAccountExplicitly` для `CLONE_OWN` заканчиваются `DENIED`.

**Граница доказательства:** этот лог подтверждает повторные account bridge / account-add события, но не показывает точный Android API или точный caller, который открыл системный экран grant-access. Нельзя объявлять `addAccountExplicitly DENIED` непосредственной причиной окна: это не доказано. Также нельзя считать одну лишь регистрацию master-token hooks фактическим чтением/дешифрованием токена — соответствующих runtime events нет.

### Задача следующего чата по account prompt

1. Установить фактический requesting package/UID и точный Android system component/API, который запускает экран grant-access. Не полагаться только на отображаемое имя «Яндекс Музыка».
2. Статически проследить существующий Passport/AccountManager call path в точной версии встроенного подписанного Yandex APK и clone process.
3. Сопоставить его с уже имеющимся `installCloneAccountTypeBridge()`, account type/resource ownership и NAV17 provider authority contract.
4. Только если статического call path недостаточно — расширить существующую диагностику одним узким privacy-safe reason event в уже существующем месте вызова. Не добавлять общий observer, polling или массовое логирование.
5. Не записывать account name, телефон, email, UID, token, password, cookie, Bundle contents или сырые stack traces.
6. Исправлять только доказанную причину запроса. Не отключать весь bridge наугад и не перенаправлять запросы на чужой publisher account.

**Запрещено без отдельного согласования:**
- нажимать/автоматически подтверждать account grant;
- обходить Android account ownership или выдавать разрешение от имени владельца;
- подменять токены, пароли, cookies или успешный auth result;
- удалять/пересоздавать аккаунты, очищать app data, logout, uninstall;
- менять signer, package identity, account type, permissions или manifest наугад;
- ломать NAV17 provider authority fix.

## 5. План работ A1-398

### P0-A — Account access prompt

- Найти точный API/caller/package, который запрашивает доступ.
- Понять, почему это снова происходит на HONOR 50, хотя на A1-396 пользователь не видел prompt.
- Устранить именно нежелательный запрос, сохранив существующую CELIKOM-сессию и оригинальный Yandex Music.
- Доказать, что при обычном запуске и переходах prompt больше не появляется.
- Никаких account changes до доказанного call path.

### P0-B — Song identity / presence / buttons

- Проверить live HEAD и только уже существующие точки:
  - `rememberFileInfoRequestTrackId()`;
  - `bindPendingFileInfoRequestTrackId()`;
  - `publishCurrentCustomerMediaSession()`;
  - `NativeCurrentSong.PublisherFileInfoRevisionCorrelation`;
  - `NativeCurrentSong.State`;
  - `refreshCustomerSongStatus()`;
  - `NativeCelikomWebPanel.publishSongState()` и `renderCurrentSong()`.
- Найти, почему в реальной диагностике из 9 FileInfo requests только 1 привязан к current revision.
- Не смешивать MediaSession Snapshot.id и Publisher Track ID.
- Не считать разницу callback sequence сама по себе доказательством prefetch.
- Проверить, как current Publisher Track ID сохраняется на A→B→A и при возврате после перезапуска приложения.
- Сохранить owner epoch, MediaSession identity, revision, TTL, unique-candidate и stale response guards.
- Если точное различие current request / true prefetch невозможно доказать существующими событиями, оставить неоднозначный запрос unbound, но отдельно найти путь, который позволяет штатному current request получать Publisher ID без угадывания.
- Исправить первопричину binding, а не включать кнопки в UI вручную.

### Required tests

1. Текущий трек A: playback-state callback → FileInfo request A → metadata B. A не должен переноситься на B.
2. Настоящий prefetch B должен привязаться только к B, когда есть достаточное доказательство.
3. A→B→A с повторным появлением того же MediaSession track на новой revision.
4. «Моя волна» → наша песня → «Моя волна» → наша песня.
5. Не менее 12 последовательных переходов.
6. Закрыть/открыть CELIKOM panel и полностью перезапустить CELIKOM во время воспроизведения.
7. Поздний FileInfo response и поздний presence response старой песни.
8. Смена owner epoch и смена активной MediaSession.
9. Два неоднозначных pending requests — ни один не выбирается случайно.
10. Проверить на каждом переходе: title/artist, MediaSession identity, Publisher Track ID (только безопасный fingerprint), metadata revision, owner epoch, versionStatus, canSuggest, canUpload и disabled-состояние обеих кнопок.

Для каждого теста проверять не только метод корреляции, но и итоговый `NativeCurrentSong.State` + данные, отправленные в WebPanel. Не менять UI business rules, чтобы тест стал зелёным.

## 6. Что не трогать

- Внутренний патч Яндекс Музыки.
- MAINLINE-1, frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, decoder, Cipher, AudioTrack, original player.
- Start, Stop, «Вернуть оригинал».
- Backend, server endpoints, entitlement/presence API contract.
- Промокод — на A1-396 владелец подтвердил PASS.
- Кнопку «Сохранить диагностику» — владелец подтвердил стабильность.
- Package identity, signer, способ UPDATE_EXISTING.
- Не добавлять новый Track ID source, generic observer, detector, polling, альтернативный player или новые запросы к Яндексу.
- Не публиковать product release.

AccountManager/Passport/permissions теперь **открытая отдельная задача только из-за нового owner evidence**. Это не разрешение на слепое переписывание account subsystem: сначала доказать точный call path.

## 7. Условия приёмки

A1-398 не принимается, пока:
- account prompt не устранён доказанным способом и не проверен на HONOR 50;
- current FileInfo Publisher Track ID связывается с правильной metadata revision без ложных переносов;
- настоящие prefetch requests не ломаются;
- A→B→A, My Wave transitions, 12+ switches и app restart дают правильный status;
- две кнопки всегда отражают тот же current snapshot/revision, что и название песни;
- approved/pending/none/unknown/checking/error ведут себя по существующим fail-closed правилам;
- обязательный JVM/static/native ARM13 CI имеет честный PASS; NO_GO нельзя переименовывать в PASS;
- только после этого собрана одна новая private UPDATE_EXISTING owner-test APK и создан Draft Release.

Никаких промежуточных APK только ради «посмотреть, стало ли лучше». Не просить владельца повторять полный альбом. Для нового owner test достаточно заранее согласованного короткого сценария A→B→A, My Wave ↔ our songs, app restart и подтверждения отсутствия account prompt.

## 8. Первое сообщение следующему чату

Продолжаем CELIKOM Android A1. Это прямое продолжение. Не начинай с нуля и не меняй MAINLINE-1.

GitHub: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Сначала прочитай `docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md`, затем A1-397 handoff и `docs/android/NEXT-CHAT.md`. Получи live branch HEAD. Последний functional runtime code commit A1-397: `a4b9b20d281bd6701e9227ded988ac5f501cd822`; база до A1-397: `705e0b1117fa263a344f721b7d67ae3d39d4977c`.

A1-397 APK установлена владельцем на HONOR 50 и **отклонена**. Статусы снова непредсказуемы: My Wave сначала показывала unknown, наша песня показывала статус, возврат на My Wave иногда выглядел правильным, но после перезапуска CELIKOM состояние стало смешанным. Повторно появилось системное окно доступа приложения «Яндекс Музыка» к аккаунту Яндекса. Владелец не хочет выдавать неизвестный доступ.

Две отдельные P0-задачи:
1. Установить точный package/API/caller, вызывающий Android account-access prompt. В диагностике 48 stock→own account query remaps, 48 constructor remaps, 96 denied clone-owned add attempts, publisher authenticator present / clone-owned authenticator absent. Это сильная зацепка, но точный prompt-trigger API пока не доказан. Не отключай AccountManager bridge наугад, не проси разрешение, не меняй account type/permissions, не трогай существующую сессию. Не логируй account names, phone/email, tokens, cookies или passwords.
2. Исправить current-song identity/presence/button gating. В новом TXT 9 FileInfo requests captured, но только 1 FILEINFO_REQUEST bound to current revision; 2 PRESENCE_OK APPROVED без безопасной привязки к конкретному title/revision. Не добавляй ещё один heuristic по timing. Найди, почему current requests остаются unbound и как корректно сохранить настоящий prefetch B. Проверь NativeCurrentSong.State и NativeCelikomWebPanel: обе кнопки должны зависеть от того же snapshot/revision, что и название. Не включай кнопки вручную и не меняй бизнес-правила.

Сначала отдели доказанный факт от гипотезы. Используй уже существующие источники и методы; никаких новых Track ID sources, generic observers, detectors, polling, новых backend endpoints или запросов к Яндексу. Если диагностика нужна, расширяй только существующий точный hook минимальным privacy-safe reason enum.

Не трогай внутренний патч Яндекс Музыки, MAINLINE-1, аудиотракт, Start/Stop/Restore, backend, промокод и кнопку «Сохранить диагностику». Audio response/source join failures из этого TXT — отдельная цепочка, не смешивать с version-status UI.

A1-397 owner build-only workflow был успешен, но standard native ARM13 gate завершился FAILURE: 0/25 resumed observations, FCK response boundary NO_GO. Не называй CI полностью зелёным и не используй manual owner-test exception как PASS. Пока не собирай APK. Сначала доказанное исправление, поведенческие регрессии, честный CI; затем одна private UPDATE_EXISTING APK и HONOR 50 test. Product release не публиковать.


## 9. Addendum A1-399 — checkpoint после первых исправлений (13.12.2026)

**Этот addendum и документ [A1-399 handoff](A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md) новее старого раздела 8 выше и заменяют его как актуальную точку продолжения.** Старый раздел 8 сохраняется как историческое сообщение до новых коммитов.

Текущая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Последний non-documentation checkpoint: `7377d6f94b424f17066ad61c3e14ee069af851c4`; после него записаны только handoff-документы.  
Последний runtime code commit: `3a3c1f33e590392cda2b3343ee3a6efca072f4b7`.

Что сделано:
- Добавлен failing regression, доказавший ошибочную привязку current A к B по callback sequence; исходный JVM run упал на assertion line 381.
- Затем добавлен `prefetchProven`: по умолчанию false, next-song claim принимает только explicit true. JVM A1-394 на commits c625 и 3a3 прошёл.
- Добавлен read-only AccountManager witness для `getAuthToken` и `getAuthTokenByFeatures`, с bounded API/caller/process/account-type evidence.
- Добавлен bounded account witness summary и классификация resumed account grant/picker Activity.

Что не сделано:
- Production `recentFileInfoRequests.record()` всё ещё использует overload без boolean, поэтому каждый реальный запрос записывается с `prefetchProven=false`; настоящий prefetch не может пройти next-song claim. Не считать P0-B закрытой.
- `NativeCurrentSong.State` всё ещё не содержит ownerEpoch/stateSequence; WebPanel/JS защищён только revision. Единая публикация статуса и двух кнопок ещё не исправлена.
- Реальный account prompt trigger не пойман: runtime witness events отсутствуют; точный requester/API/caller не установлен.
- Latest account isolated workflow #49146244425 падает на `IndentationError` line 297; предыдущий run #49146178734 падал на `IndexError`.
- Native ARM13 #49146178717: 25 observations, 0 resumed, `native_clone_main_75s=false`, FCK response boundary NO_GO.
- x64 compile #49146178787 был IN_PROGRESS на последней проверке; перепроверить.

**APK не собирать.** Все P0, поведенческие регрессии и обязательные CI gates должны быть закрыты до одной приватной UPDATE_EXISTING APK. Полная детализация и первое сообщение следующему чату — в A1-399 handoff.
