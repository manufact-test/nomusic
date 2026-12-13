> **OWNER RESULT — A1-397 NOT ACCEPTED, 13.12.2026.** The A1-397 APK was installed over CELIKOM on HONOR 50. Song identity/version status remained unstable across «Моя волна», our songs and app restart; the two song actions still receive inconsistent state. A system account-access prompt reappeared. The new private diagnostic is analyzed in [A1-398](A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md). A1-397 is not accepted; do not make another APK yet.  
> 
> **Important correction to the scope below:** the account prompt was previously closed after A1-396 but is now reopened by new owner evidence. A1-397 did not functionally modify the AccountManager/Passport bridge; however the A1-397 diagnostic shows that the existing bridge is active and account-add attempts are repeatedly denied. The exact Android grant-access trigger is not yet proven. See A1-398 for the bounded facts and next task.  
>
> The standard native ARM13 job in workflow #49134859661 completed with **FAILURE / NO_GO** (0/25 resumed observations; FCK response boundary NO_GO). The owner build-only job #49134859668 succeeded and produced a private draft APK, but that is not a full CI PASS or owner acceptance.  
>
> This A1-397 document remains the historical implementation specification. The current work order and owner evidence are superseded by A1-398 and the updated [NEXT-CHAT](NEXT-CHAT.md).

# A1-397 — исправить привязку FileInfo ID к текущей песне и исключить случайные статусы

Дата: 13.12.2026  
Статус: A1-396 проверена владельцем на HONOR 50; song identity/status — FAIL. Реализация A1-397 ещё НЕ начиналась.

## 0. Главное для следующего чата

Продолжить существующую CELIKOM Android A1. Не начинать с нуля, не менять MAINLINE-1 и не уходить во внутренний патч Яндекс Музыки.

**Задача теперь не в том, чтобы просто дождаться загрузки статуса. Нужно гарантировать, что Publisher Track ID, presence-ответ и кнопки относятся к той песне, которая действительно сейчас выбрана в существующей MediaSession.**

На A1-396 владелец увидел случайные и противоречивые состояния при переключении между «Моей волной» и нашими песнями. В текущем коде найден конкретный опасный путь: FileInfo-запрос текущей песни A после playback-state callback может быть принят за prefetch следующей песни B. Это статически подтверждённая ошибка логики корреляции и главный кандидат на исправление. Она хорошо объясняет наблюдаемое поведение, но ещё не подтверждена отдельной runtime-диагностикой на телефоне.

**Не заканчивать очередным обзором кода.** Сначала написать тест, который воспроизводит этот путь на текущей реализации, затем исправить только существующую верхнеуровневую CELIKOM-корреляцию, прогнать регрессии и подготовить одну новую owner-test APK.

## 1. Репозиторий и точка продолжения

- GitHub: manufact-test/nomusic
- Единственная рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Live branch HEAD на момент создания handoff: a879973805bb9a5261ff7f1379108b75004eafd1
- Последний Android runtime code HEAD на момент сборки A1-396: 705e0b1117fa263a344f721b7d67ae3d39d4977c
- A1-396 callback regression test commit: a2ae584c5e1a95cf7d9a42a379111e4aca8c4f34.
- A1-396 runtime correlation/access-cache change: 473b92ffaceae2820ffc601d5015e7b7d569a969.
- Final A1-396 runtime code change: 705e0b1117fa263a344f721b7d67ae3d39d4977c.
- Successful owner build run: 49128164507, built from workflow commit f9016f13a2180eeaaf56ee5ff0e184e8ecfd2ccb.
- A1-395 packaging-only commit: a1a746a0a8e5f5e328df589c53921c7a1a8db6bf
- A1-396 output-name/workflow correction: f9016f13a2180eeaaf56ee5ff0e184e8ecfd2ccb
- Последний workflow-only commit, исключающий private x64 research из owner build-only: 3b68da792b71d597b8777c76296245e48497163b
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

Проверить live branch HEAD перед работой. Не считать HEAD ветки Android runtime code HEAD: после runtime code HEAD 705e0b1117fa263a344f721b7d67ae3d39d4977c в ветке идут только packaging/workflow/docs-коммиты и handoff-документация. В A1-397 менять runtime только при наличии failing test и точного обоснования.

### A1-396, уже установленная владельцем

- APK: CELIKOM-A1-396-UPPER-LEVEL-SONG-STATE-RESTORE-HONOR50-20261213.apk
- SHA-256: 9a338e8a65ddcfc5338c0666781d49d7531ff3369ff934ba386682988dcbf150
- Package: pro.celikom.yandex.nativeclonelab
- Install mode: UPDATE_EXISTING.
- A1-396 Draft Release — private owner test, не product release.

A1-396 была собрана на runtime-коде 705e0b1117fa263a344f721b7d67ae3d39d4977c (после song-correlation change 473b92ffaceae2820ffc601d5015e7b7d569a969) с packaging-настройкой A1-395. Успешный owner build run 49128164507 использовал workflow commit f9016f13a2180eeaaf56ee5ff0e184e8ecfd2ccb; сам f9016 менял только имя APK/упаковочную проверку. Не путать успешный build/CI с успешной ручной проверкой song identity.

## 2. Фактический результат проверки владельцем на HONOR 50

### PASS — промокод

Промокод/строка доступа больше не прыгает. Владелец явно подтвердил, что проблема исчезла.

- Закрыть задачу скачка промокода.
- Не менять заново WebView snapshot, entitlement cache, auth/me или геометрию панели без новой воспроизводимой регрессии.
- Сохранить стабильность промокода как regression requirement.

### PASS — системные запросы Android пока не повторились

На A1-396 не появлялись новые системные окна с запросами доступа к телефону, почте или неизвестным аккаунтам.

Владелец попросил закрыть эту тему и вернуться к ней только если окна появятся снова.

- Считать «не воспроизвелось на A1-396; закрыто владельцем с наблюдением».
- Не менять AccountManager, account type, SyncProvider authority, Passport, токены, permissions или manifest в рамках A1-397.
- Не открывать эту тему заново без нового системного окна/скриншота.

### FAIL — song identity / presence / actions

Наблюдение владельца:

1. Сначала была открыта «Моя волна». На нескольких песнях показывалось, что они загружены/готовы; основные кнопки выглядели доступными.
2. Затем владелец перешёл на наши песни. На одной песне отображалось, что это наша песня.
3. На следующей нашей песне появлялось сообщение, что CELIKOM-версия ещё не успела подгрузиться, хотя кнопки были недоступны.
4. Чем больше владелец переключал песни, тем менее предсказуемыми становились статусы.
5. После примерно десяти переключений владелец вернулся на «Мою волну», и там уже показывалось, что песня загружена, хотя для этой песни такого результата быть не должно.

Это не принять как «маленькую задержку». Результат A1-396 по подменам не принят. Не выдавать A1-396 повторно и не считать задачу закрытой.

Не переинтерпретировать слова владельца как точный статус API: это наблюдение UI. Важно зафиксировать сам факт противоречия и ложного положительного состояния после переключений.

**Важно про disabled-кнопки:** если внутренний статус в этот момент checking/unknown/error, обе кнопки должны оставаться disabled — это намеренная fail-closed защита. Не «чинить» симптом их принудительным включением. Формулировка владельца «не успел подгрузиться» — описание увиденного текста, а не точное имя внутреннего versionStatus; не выводить внутреннее состояние только из этой фразы.

## 3. Найденный опасный путь в текущей корреляции

Рабочий код находится в существующем CELIKOM-owned модуле:

android/native-yandex-hooklab/exit-callsite-witness-module/

Ключевые места в runtime code HEAD 705e0b1117fa263a344f721b7d67ae3d39d4977c:

- ExitCallsiteWitness.java, примерно строки 5022–5062: rememberFileInfoRequestTrackId().
- ExitCallsiteWitness.java, примерно строки 5065–5128: bindPendingFileInfoRequestTrackId().
- ExitCallsiteWitness.java, примерно строки 9211–9229: MediaSession.setMetadata hook.
- ExitCallsiteWitness.java, примерно строки 9249–9265: MediaSession.setActive hook.
- ExitCallsiteWitness.java, примерно строки 9315–9331: MediaSession.setPlaybackState hook.
- ExitCallsiteWitness.java, примерно строки 9368–9445: publishCurrentCustomerMediaSession().
- ExitCallsiteWitness.java, примерно строки 9447–9496: selectLatestActiveCustomerMediaSession().
- NativeCurrentSong.java: PublisherFileInfoRevisionCorrelation, особенно claimForCurrentMetadata() и claimForNextMetadata().
- NativeCurrentSongTest.java: примерно строки 320–356 и 372–401.

### Как именно возникает риск неправильной привязки

В существующем коде есть два разных значения:

- customerActiveMediaSessions — используется в том числе как sequence/порядок выбора активной MediaSession;
- customerSessionMetadataCallbackSequences — хранит sequence последнего metadata callback.

Playback-state callback увеличивает customerMediaSessionSequence и обновляет customerActiveMediaSessions, но не обновляет customerSessionMetadataCallbackSequences. Повторный setActive(true) также увеличивает active sequence, а metadata callback sequence обновляется только при первой активации уже известной сессии. Это сохраняет различие между состоянием/приоритетом воспроизведения и metadata identity, но дальше корреляция использует расхождение этих счётчиков как признак того, current это request или prefetch.

rememberFileInfoRequestTrackId() записывает для FileInfo request:
- MediaSession object identity;
- owner epoch;
- metadata sequence;
- текущую song revision;
- callback sequence;
- metadata callback sequence.

claimForCurrentMetadata() требует, чтобы request callback sequence совпадал с metadata callback sequence. Поэтому FileInfo request текущей песни A, захваченный после playback-state callback, не проходит current-claim.

Затем claimForNextMetadata() допускает request из предыдущей metadata generation, если одновременно выполняются условия:
- request metadata sequence + 1 равен новой metadata sequence;
- request song revision отличается от новой revision;
- request callback sequence больше metadata callback sequence;
- request callback sequence меньше текущего callback sequence.

Следовательно, такой запрос A может быть принят за prefetch B.

### Детерминированная последовательность для failing test

Использовать в тесте условные значения:

1. Песня A опубликована: metadata sequence = 20, song revision = 17, metadata callback sequence = 200, active callback sequence = 200.
2. Приходит обычный playback-state callback для той же A. Active callback sequence становится 201. Metadata callback sequence остаётся 200.
3. FileInfo request для текущей A захватывается сейчас: metadata sequence = 20, revision = 17, callback sequence = 201, metadata callback sequence = 200.
4. Затем приходит metadata B: metadata sequence = 21, revision = 18, callback sequence = 202, metadata callback sequence = 202.
5. claimForCurrentMetadata() не принимает запрос A, потому что 201 != 200.
6. claimForNextMetadata() принимает его как предыдущую generation: 20 + 1 = 21, 17 != 18, 201 > 200 и 201 < 202.

Итог: publisher Track ID, полученный для A, может быть привязан к revision B. После этого currentPublisherTrackIdForRevision() возвращает этот ID для новой revision, а refreshCustomerSongStatus() отправляет presence-запрос с чужим track_id. Серверный ответ уже выглядит корректным для неправильного ID, поэтому UI способен показать ложное наличие версии.

Это объясняет, почему состояние может казаться правильным на первых песнях, а затем «плыть» при серии переключений.

**Граница доказательства:** статический путь подтверждён исходным кодом. Не утверждать, что каждый конкретный сбой владельца вызван только им, пока новый тест не воспроизвёл сценарий и исправленная APK не прошла повторный HONOR 50 прогон.

## 4. Почему прежний тест не поймал эту ошибку

В NativeCurrentSongTest.java тест около строк 320–356 заявляет, что current-track request не должен превращаться в prefetch после playback-state callback.

Но тест записывает request со значениями callback sequence = 200 и metadata callback sequence = 200. То есть request моделируется ДО playback-state callback, а не ПОСЛЕ него.

Отдельный тест настоящего prefetch записывает callback sequence = 211 и metadata callback sequence = 210. Он проверяет допустимый prefetch, но не проверяет, что точно такую же последовательность может иметь current-track request, если он пришёл после обычного playback-state callback.

Именно отсутствующий сценарий нужно добавить первым. Не ограничиваться проверкой текстовых фрагментов исходника: нужен поведенческий тест самой модели корреляции.

## 5. Требование к исправлению

Нужно убрать возможность случайного переноса publisher Track ID между песнями, сохранив работу корректного current-track и prefetch flow.

Следующий чат обязан:

1. Сначала добавить failing regression test для последовательности из раздела 3 и убедиться, что текущая реализация действительно ошибочно принимает A за B.
2. Установить, есть ли в уже существующей верхнеуровневой цепочке CELIKOM надёжный признак, который отличает FileInfo request текущей песни от настоящего prefetch следующей песни.
3. Не считать любой playback-state callback доказательством смены песни или prefetch. Pause/resume/buffering сами по себе не меняют metadata identity.
4. Разделить семантику выбора/приоритета активной MediaSession и идентичность конкретной metadata generation/request.
5. Сохранить защиту от поздних callbacks, смены owner epoch, другой MediaSession, неоднозначных pending requests и повторного использования устаревшей revision.
6. Если для конкретного request нельзя доказать принадлежность текущей или следующей песне, не угадывать. Безопасный unknown лучше ложного approved/pending/none. При этом нельзя оставлять штатный однозначный flow неработающим — его нужно отдельно доказать тестами.
7. Только после этого менять реализацию и повторно прогнать весь обязательный набор тестов.

**Не делать простой противоположный workaround:** нельзя безусловно привязывать каждый FileInfo ID к текущей песне, потому что реальный prefetch следующего трека тогда сможет испортить текущую песню. Нельзя и просто удалять все проверки callback sequence. Нужно доказать различие двух случаев или безопасно обрабатывать неоднозначность.

## 6. Обязательные regression tests

### A. Текущий трек после playback-state callback — P0

- Metadata A опубликована.
- Для A приходит pause/resume/buffering/playback-state callback.
- FileInfo request текущей A приходит после этого callback.
- До следующей metadata generation запрос не должен менять чужую песню.
- После появления B publisher ID A не должен привязываться к B.
- currentPublisherTrackIdForRevision(B) не должен возвращать publisher ID A.

### B. Настоящий prefetch следующей песни — P0

- Сохранить проверку настоящего prefetch B.
- Доказать, что B привязывается только к metadata/revision B.
- Если существующие верхнеуровневые события не позволяют однозначно отличить prefetch от current request, ambiguous request не должен угадываться.

### C. Переходы и возврат — P0

- A → B → A.
- «Моя волна» → наша песня → «Моя волна» → наша песня.
- Серия из 10+ разных треков.
- Повторное появление того же трека с новой metadata revision.
- Обычная песня без CELIKOM-версии.
- Наша песня с подтверждённой CELIKOM-версией.

### D. Устаревшие ответы и несколько сессий — P1

- Поздний FileInfo callback A после перехода на B.
- Поздний presence response A после перехода на B.
- Смена owner epoch/logout.
- Смена активной MediaSession.
- Два неоднозначных pending request — ни один не выбирается случайно.
- Повторный setActive/playback-state callback не создаёт ложную metadata identity.

### E. Единый UI state — P0

Проверить, что title, publisher Track ID, versionStatus, revision, owner epoch и кнопки публикуются согласованно для одного snapshot.

Контракт:
- approved — версия подтверждена, обе основные кнопки видимы и disabled;
- pending — версия на проверке, обе кнопки видимы и disabled;
- none — версии нет, действия доступны только по существующим правилам аккаунта/длительности;
- checking/unknown/error — не показывать ложное наличие или отсутствие версии; обе кнопки видимы и disabled, пока действие небезопасно.

Ни один старый callback или ответ не должен менять статус нового трека. Не допускать ситуации, когда текст относится к одной песне, а доступность кнопок — к другой.

## 7. Что оставить без изменений

- MAINLINE-1 и frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261.
- Существующую цепочку MediaSession metadata → существующий FileInfo API proxy request → Publisher Track ID → revision/owner epoch → CELIKOM presence.
- Publisher Track ID и MediaSession Snapshot.id — разные пространства идентификаторов. Не сравнивать их напрямую и не подменять один другим.
- Существующие TTL, unique-candidate, request sequence, owner epoch, MediaSession identity и stale-callback guards.
- Настоящий Яндекс-плеер и его интерфейс.
- «Сохранить диагностику» — уже стабильна, не трогать.
- Промокод — на A1-396 стабилен, не трогать.
- Account/Passport/SyncProvider/account type — не трогать; системные окна на A1-396 не воспроизвелись, вопрос закрыт владельцем с наблюдением.
- Кнопки «Загрузить версию» и «Предложить песню» — не переставлять, не скрывать, не менять бизнес-правила.
- Не менять Start, Stop, «Вернуть оригинал», audio source, decoder, playback pipeline, original patched app, backend или серверные endpoints.

### Запрещено

- Не исследовать и не переписывать внутренний патч Яндекс Музыки.
- Не добавлять новый observer, detector, polling, собственный player или новый источник Track ID.
- Не добавлять новые запросы к Яндексу или новые backend endpoints.
- Не угадывать песню по title/artist.
- Не ослаблять проверки ради зелёного теста.
- Не менять package identity, signer, account type или permissions без отдельного запроса владельца.

## 8. Порядок реализации

1. Получить live HEAD ветки и проверить runtime code HEAD.
2. Открыть только перечисленные методы верхнеуровневой корреляции и соответствующие тесты.
3. Добавить failing test из раздела 3. Показать, какое условие текущего claimForNextMetadata принимает запрос A за B.
4. Добавить контрольные тесты на настоящий prefetch B и неоднозначность.
5. Найти минимальное исправление в существующей CELIKOM-owned логике. Не менять архитектуру.
6. Прогнать NativeCurrentSongTest, A1-392/A1-393/A1-396 regression suites и все обязательные проверки workflow.
7. Проверить, что промокод и неподвижная «Сохранить диагностику» не регрессировали.
8. Собрать одну новую APK через существующий .github/workflows/android-a1-388-owner-build-only.yml.
9. Создать один новый private GitHub Draft Release. Не публиковать product release.
10. Скачать APK обратно из Draft Release, сверить SHA-256, provenance, package и owner signer.
11. Передать владельцу только эту APK для UPDATE_EXISTING на HONOR 50. Не просить удалять CELIKOM, оригинальную Яндекс Музыку, очищать данные или выходить из аккаунта.
12. После ручной проверки владельцем обновить NEXT-CHAT.md и этот handoff фактическим результатом.

## 9. Условия приёмки

A1-397 не считается готовой, пока одновременно не выполнено:

- Failing test из раздела 3 сначала воспроизводит дефект, затем проходит после исправления.
- Настоящий prefetch B не ломается и не присваивается текущей A.
- A→B→A и возврат из «Моей волны» дают точную песню и точный статус.
- 10+ последовательных переключений не приводят к накоплению/переносу чужих статусов.
- Поздние callbacks/responses не меняют текущую песню.
- UI text и кнопки соответствуют одной и той же revision.
- Все обязательные CI/regression tests зелёные.
- APK собрана существующим owner build-only workflow и проверена по SHA/provenance/signature.
- Владелец подтверждает поведение на HONOR 50.

CI GREEN не заменяет ручную проверку. Не объявлять подмены исправленными только по успешной сборке.

## 10. Первое сообщение следующему чату

Продолжаем CELIKOM Android A1. Рабочая ветка и все ограничения указаны в docs/android/NEXT-CHAT.md. Сначала прочитай только этот A1-397 handoff и проверь live branch HEAD.

A1-396 на HONOR 50: промокод больше не прыгает — PASS; новых системных запросов разрешений не было — вопрос закрыт владельцем с наблюдением; song identity/status при переключениях — FAIL. Владелец наблюдал случайные статусы и ложное наличие загруженной версии после возврата на «Мою волну».

В коде найден конкретный риск: FileInfo request текущей песни A, пришедший после обычного playback-state callback, не проходит claimForCurrentMetadata(), но может пройти claimForNextMetadata() при следующей metadata generation и привязаться к B. Смотри точные методы, значения sequence и недостающий тест в разделе 3 этого документа.

Не уходи во внутренний патч Яндекс Музыки. Не меняй аудио, MAINLINE-1, Start/Stop/Restore, backend, аккаунты, промокод и «Сохранить диагностику». Не добавляй observers, detectors, polling, новые ID или запросы к Яндексу.

Сначала сделай failing behavioral test на request A после playback-state callback → metadata B. Затем докажи, что настоящий prefetch B не ломается. После этого исправляй только существующую верхнеуровневую CELIKOM-корреляцию, проходи регрессии и готовь одну owner-test APK. Не заканчивай очередной диагностикой без рабочего результата.
