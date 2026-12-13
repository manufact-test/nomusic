# A1-400 — техническое задание на исправление Android regression и подключения current song UI

Дата: 13.12.2026  
Статус: **IMPLEMENTATION SPEC / NOT YET FIXED.** Документ сохраняет согласованный объём работ и передачу следующему чату. Он не утверждает, что две задачи уже исправлены.

## 1. Цель: довести обе задачи до рабочей APK

Нужно закончить две связанные, но самостоятельные задачи CELIKOM Android A1:

1. **Android regression — восстановить последнюю достоверно работавшую конфигурацию.** Найти все версии/коммиты/сборки, где Android работал нормально, определить первую версию и точное изменение, после которого появилась регрессия, затем вернуть минимально необходимое поведение без широкого отката и без нарушения текущих рабочих частей.
2. **Current song → CELIKOM UI — подключить наш UI к уже существующему потоку песни.** Источник и место, где текущая песня уже поступает в интерфейс, существуют. Нужно проследить фактический production path и правильно подключить/согласовать наш существующий потребитель и публикацию состояния. Не строить параллельную систему обнаружения песни.

**Конечный deliverable — не ещё один отчёт и не просто зелёная компиляция.** После исправлений и полного PASS обязательных проверок собрать одну приватную UPDATE_EXISTING APK для проверки владельцем на HONOR 50, проверить package/signature/provenance, посчитать SHA-256 и передать APK вместе с коротким сценарием приёмки.

## 2. Репозиторий и подтверждённая точка сохранения

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Live branch HEAD на момент подготовки этого документа: a951291ecac50da3a5b2669e73a239eaf2666ff1
- Последний code/workflow checkpoint: 7377d6f94b424f17066ad61c3e14ee069af851c4
- Последний runtime application code commit, указанный в handoff: 3a3c1f33e590392cda2b3343ee3a6efca072f4b7
- Runtime prefetch-proof commit: c625d2442e6903663c2e320642067be73d95f6d0
- Последний функциональный runtime commit A1-397: a4b9b20d281bd6701e9227ded988ac5f501cd822
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.

Проверено сравнением 7377d6f... → a951291...: HEAD опережает checkpoint на 6 коммитов; в compare перечислены только документационные изменения:
- docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
- docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md
- docs/android/NEXT-CHAT.md

Следовательно, между этими точками не зафиксировано runtime application code changes. Всё равно перед каждым изменением повторно получить live HEAD и проверить compare. Не делать reset/rebase и не считать старый HEAD актуальным после новых коммитов.

## 3. Обязательное чтение перед работой

1. Этот документ — актуальное ТЗ и порядок выполнения.
2. docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md — состояние последних попыток, известные незакрытые места и CI.
3. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md — исходные наблюдения владельца HONOR 50 и история.
4. docs/android/NEXT-CHAT.md — краткий индекс.
5. docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md — только история, не использовать как более свежий источник состояния.

Если фактический код расходится с handoff-документами, доверять коду и свежим CI/runtime evidence, затем обновить документацию.

## 4. Задача 1 — Android regression: найти хорошую версию и восстановить её

### 4.1. Составить доказанную карту хороших и плохих версий

Исследовать не только текущую ветку, но и все связанные Android/A1 branches, tags, commits, PRs, GitHub Actions runs и сохранившиеся artifacts.

Для каждой версии, которую предлагается считать GOOD или BAD, зафиксировать:
- commit SHA и parent SHA;
- branch/tag/PR;
- workflow run ID, workflow name, job и итоговый статус;
- artifact name/ID, если он сохранился, и его commit provenance;
- device model и реальный сценарий проверки;
- Android version/API level;
- ABI (native ARM13, x64 и другие реально присутствующие варианты);
- package/application ID, build variant и способ установки/обновления;
- результат реального запуска и наблюдаемое поведение;
- ссылку на run, artifact, commit и/или owner evidence.

**GOOD нельзя присваивать только по compile, JVM, unit tests или сообщению в commit.** Нужен результат на целевом Android runtime или достоверный owner/device evidence. Если данных не хватает — статус UNKNOWN, а не GOOD.

Сформировать одну таблицу GOOD / BAD / UNKNOWN. Не смешивать разные device/API/ABI/variant в одну строку.

### 4.2. Найти первый bad commit

1. Установить последний достоверно хороший commit/build для каждого затронутого Android device/API/ABI.
2. Установить первый достоверно плохой commit/build.
3. Проследить все commits между ними, связанные PR и workflow runs.
4. Найти минимальный diff, после которого поведение изменилось.
5. Разделить причину на доказанный root cause, сопутствующие изменения и неподтверждённые гипотезы.
6. Проверить, не было ли нескольких независимых регрессий или поздних изменений, которые мешали простому восстановлению.

Особое внимание уделить только реально изменённым участкам Android compatibility:
- manifest, package/application identity и provider authority;
- permissions, exported/foreground-service declarations и namespace;
- Android API/version-specific code paths;
- lifecycle, process startup/resume и owner-control hooks;
- Metrica initialization и связанные startup hooks;
- native library packaging/ABI и split APK install order;
- build variants, dependencies и packaging configuration.

Не предполагать, что проблема находится в одном из этих пунктов: это список для проверки по реальному diff.

### 4.3. Восстановить минимальным изменением

После нахождения первого bad commit:
- сравнить last-good → first-bad и отдельно first-bad → current;
- определить точный набор строк/файлов, вызвавший регрессию;
- выбрать минимальный безопасный вариант: revert конкретного изменения, cherry-pick проверенного исправления либо узкий forward-fix;
- сохранить все независимые последующие исправления, которые не относятся к регрессии;
- не делать общий rollback ветки и не менять архитектуру ради возврата старого поведения.

До изменения кода записать в handoff: точные SHA, файл, метод/фрагмент, почему выбран revert/cherry-pick/fix и какие соседние изменения нельзя откатывать.

### 4.4. Проверить восстановление

Проверки должны повторять ту же матрицу, на которой было установлено GOOD/BAD:
- тот же Android device/API;
- тот же ABI/build variant;
- тот же install/update сценарий;
- startup, resume, повторный запуск и ключевые owner-control действия;
- проверка provider/permission/lifecycle поведения;
- проверка Metrica только в рамках исходного ожидаемого поведения.

Сначала доказать исправление на существующих CI/device gates. Не добавлять диагностические патчи и новые instrumentation hooks только ради получения зелёного статуса. Если старый device/artifact evidence недоступен, явно записать ограничение и не подменять его compile-only результатом.

## 5. Задача 2 — Current song: правильно подключить существующий поток к нашему UI

### 5.1. Не создавать второй источник песни

Исследовать существующую цепочку целиком:

Yandex Music current-song metadata → существующий CELIKOM hook/proxy/event → существующее native current-song state/publisher → NativeCelikomWebPanel → JS/WebPanel renderCurrentSong() → canSuggest / canUpload.

Проверить реальный production call path, а не только тестовые helper APIs. Найти точку, где данные о текущей песне уже появляются и где наш потребитель перестаёт получать/согласованно публиковать их.

Ориентиры из текущего handoff, которые нужно проверить в live code:
- rememberFileInfoRequestTrackId();
- bindPendingFileInfoRequestTrackId();
- recentFileInfoRequests.record() и все его production call sites;
- publishCurrentCustomerMediaSession();
- NativeCurrentSong.PublisherFileInfoRevisionCorrelation;
- NativeCurrentSong.State;
- refreshCustomerSongStatus();
- NativeCelikomWebPanel.publishSongState();
- JS renderCurrentSong();
- существующие canSuggest() и canUpload().

Не считать эти имена исчерпывающим списком. Проследить фактический caller/callee path до конца и подтвердить, какие именно значения реально проходят через production.

### 5.2. Подключить наш потребитель к существующему событию/состоянию

Нужно:
1. Установить, где текущая песня уже обновляется в CELIKOM и каким существующим callback/event/state это сопровождается.
2. Установить, где наш текущий consumer/state теряет событие, получает не тот snapshot или публикует данные раздельно.
3. Исправить подключение в существующем месте: корректно принять существующее обновление и передать его дальше в текущий publisher/UI.
4. Если нужен адаптер, он должен быть узким адаптером существующего события/состояния, а не новым универсальным observer/detector.
5. Не делать polling, не перехватывать всё подряд, не добавлять второй источник current song и не отправлять дополнительные запросы к Яндексу.

### 5.3. Корреляция FileInfo и Publisher Track ID

В A1-399 handoff зафиксировано следующее незакрытое место, которое необходимо перепроверить на live code:
- guard prefetchProven уже добавлен в PublisherFileInfoRevisionCorrelation;
- старый production overload recentFileInfoRequests.record(..., nowMs) задаёт prefetchProven=false;
- в handoff указано, что production call site не передаёт explicit true, поэтому настоящий next-song claim может оставаться недоступным.

Порядок:
1. Проследить все реальные FileInfo request call sites и исходные аргументы до recentFileInfoRequests.record().
2. Найти уже существующий точный признак, который отличает current-song request от настоящего next-song prefetch, если он реально присутствует в call path.
3. Передавать/сохранять этот признак через существующий вызов, не выводить его из callback timing, отличия Track ID, названия метода или warm-cache side effect.
4. Сохранить разделение current request и prefetch request: ID песни A не должен привязываться к metadata/revision B.
5. Если существующий production path не даёт доказательства prefetch, не выдумывать его и не добавлять новый источник. Исправить передачу текущей песни через однозначный existing current-song path; неоднозначный prefetch не связывать с чужой revision.
6. Не сравнивать MediaSession Snapshot.id и Publisher Track ID напрямую: это разные идентификаторы.

### 5.4. Публиковать согласованное состояние UI

Проверить, что данные одного UI update принадлежат одной песне и одной metadata revision:
- title / artist;
- Publisher Track ID или безопасное состояние unknown;
- metadata revision;
- owner epoch;
- монотонный state sequence, если он нужен существующему state contract для защиты от запоздавших сообщений;
- versionStatus;
- canSuggest;
- canUpload.

В A1-399 handoff указано, что NativeCurrentSong.State пока не содержит ownerEpoch/stateSequence, NativeCelikomWebPanel.publishSongState() их не публикует, а JS проверяет только revision. Перепроверить текущие файлы до изменений.

Исправление должно быть функциональным: один согласованный snapshot и корректное отбрасывание устаревшего update. Не добавлять отдельный диагностический поток. Существующие бизнес-правила canSuggest()/canUpload() не расширять и не обходить.

При unknown/checking/error или неподтверждённой корреляции обе кнопки должны оставаться disabled. Старое enabled-состояние не должно переживать смену песни/revision/owner.

### 5.5. Регрессионные проверки song → UI

Добавить/обновить поведенческие тесты существующего потока:
- current song A приходит после обычного playback-state callback — A не превращается в prefetch B;
- настоящий prefetch B, если его принадлежность подтверждается существующим call path, относится только к B;
- A → B → A;
- «Моя волна» → наша песня → «Моя волна» → наша песня;
- не менее 12 последовательных переключений;
- повторное появление той же песни с новой metadata revision;
- закрытие/открытие WebPanel и перезапуск CELIKOM;
- поздние FileInfo и presence callbacks старой песни;
- смена owner epoch и активной MediaSession;
- проверка итогового NativeCurrentSong.State и реально опубликованного JS payload, а не только helper method.

На каждом шаге title/artist, Track ID, revision, owner, status и доступность обеих кнопок должны относиться к одному snapshot.

## 6. Существующий AccountManager prompt — не расширять объём в третью задачу

В A1-399 зафиксирован read-only witness для getAuthToken/getAuthTokenByFeatures, но реальный runtime trigger prompt не установлен. Это существующий риск из истории HONOR 50, а не разрешение начинать отдельное переписывание account subsystem.

- Не добавлять новые AccountManager hooks или диагностические патчи.
- Не менять аккаунты, ownership, account type, permissions, токены, signer или package identity.
- Проверить по уже имеющимся owner evidence/runtime logs, не является ли prompt частью Android regression.
- Если prompt повторяется, зафиксировать его как acceptance failure и не обходить его автоматически.
- Не удалять аккаунты, не очищать app data, не делать logout/uninstall и не просить владельца выдавать неизвестное разрешение.

## 7. Запреты — обязательны для обеих задач

Не менять:
- внутренний патч Яндекс Музыки;
- MAINLINE-1 и frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261;
- decoder, Cipher, AudioTrack, playback pipeline и audio response/source join;
- Start, Stop, «Вернуть оригинал»;
- backend/server endpoints и entitlement contract;
- промокод;
- кнопку «Сохранить диагностику»;
- signer, package identity и способ UPDATE_EXISTING.

Не добавлять:
- новые Track ID sources;
- generic observers, detectors или polling;
- альтернативный player;
- новые запросы к Яндексу;
- параллельную систему обнаружения current song;
- новые диагностические patches/instrumentation только ради тестов.

Не собирать APK и не создавать release до полного выполнения критериев PASS.

## 8. CI и известные результаты, которые нужно обновить

Из A1-399 handoff:
- JVM A1-394 #49146178730 — SUCCESS на runtime commit 3a3c1f3; 159 NativeCurrentSongTest cases и перечисленные suites прошли.
- Native ARM13 #49146178717 — FAILURE / NO_GO: 25 observations, 0 resumed; native_clone_main_75s=false; FCK response boundary NO_GO.
- Account isolated #49146244425 — FAILURE: IndentationError line 297.
- Предыдущий account workflow #49146178734 — FAILURE: IndexError.
- x64 compile #49146178787 — был IN_PROGRESS на момент handoff.
- JVM A1-394 #49144814291 — намеренно упал на новом regression assertion line 381, воспроизведя A→B correlation bug.
- Native ARM13 #49145544019 — FAILURE.
- Account owner build-only был skipped; после A1-397 новая APK не собрана.

Это исторические статусы, не текущие. В следующем чате первым делом обновить каждый run, job, logs, artifacts и head_sha. Отдельно найти новые связанные runs для current HEAD и последнего runtime code commit. NO_GO/FAILURE/IN_PROGRESS/SKIPPED не переименовывать в PASS.

## 9. Последовательность выполнения

### Этап 0 — сохранение и инвентаризация
- Получить live branch HEAD.
- Сверить его с checkpoint и frozen baseline.
- Прочитать документы из раздела 3.
- Получить актуальные CI statuses и owner evidence.
- Зафиксировать baseline, не менять код.

### Этап 1 — Android regression forensic
- Собрать таблицу всех известных GOOD/BAD/UNKNOWN builds.
- Найти last-good и first-bad для каждого затронутого Android target.
- Получить точный diff и root cause.
- Подготовить минимальный revert/cherry-pick/forward-fix с SHA и файлами.
- Только после доказательства причины внести узкое изменение.

### Этап 2 — song event/data-flow forensic
- Нарисовать короткую схему реального production path от existing current-song metadata до WebPanel.
- Подтвердить точные production call sites и реальные аргументы.
- Найти конкретный разрыв между уже поступающими данными и нашим UI consumer.
- Подготовить минимальный функциональный diff в существующем adapter/state/publisher.
- Не вводить новый источник событий/ID или диагностическую подсистему.

### Этап 3 — реализация и тесты
- Делать Android restore и song/UI fix отдельными логическими коммитами, чтобы их эффекты можно было проверять независимо.
- Добавить поведенческие regression tests на найденные дефекты.
- Проверить, что frozen audio baseline и все перечисленные запретные зоны не затронуты.
- Прогнать обязательные JVM/static suites, x64 compile, standard native ARM13 и соответствующие owner/device gates.
- При любом NO_GO остановиться и исправить причину, а не подавлять gate.

### Этап 4 — проверка на реальном Android
- Повторить матрицу, на которой подтверждалась хорошая версия.
- Проверить HONOR 50 и точный Android/API target владельца.
- Проверить normal launch/resume, переключения песен, My Wave transitions, повторное открытие panel и полный restart.
- Убедиться, что системный account prompt не появился; никаких account changes не выполнять.
- Получить явный owner acceptance для обеих задач.

### Этап 5 — APK и передача
Только после всех PASS:
1. Использовать существующий owner build-only workflow: .github/workflows/android-a1-388-owner-build-only.yml.
2. Собрать одну приватную UPDATE_EXISTING APK для HONOR 50.
3. Проверить package identity, signer, ABI, artifact provenance и возможность штатного обновления поверх установленной версии.
4. Создать приватный GitHub Draft Release; product release не публиковать.
5. Скачать APK обратно и проверить SHA-256.
6. Передать владельцу сам APK, SHA-256, commit SHA, workflow run и короткий сценарий приёмки.
7. Не просить uninstall, очистку данных или logout.

## 10. Финальные критерии PASS

**Android regression PASS**
- last-good и first-bad версии доказаны по commit/build/device/API/ABI;
- root cause подтверждён точным diff;
- минимальный restore исправляет поведение на том же target;
- package/signature/update path сохранены;
- обязательные CI и runtime gates зелёные.

**Current song → UI PASS**
- production path подтверждён от существующего источника до JS UI;
- наш consumer получает правильные updates без второго источника/observer/polling;
- current song и prefetch не путаются;
- UI state и обе кнопки относятся к одной песне/revision/owner;
- все переключения и late-callback regressions проходят.

**Delivery PASS**
- owner build-only workflow завершился SUCCESS;
- APK соответствует package/signature/provenance и UPDATE_EXISTING;
- SHA-256 рассчитан и проверен;
- приватный Draft Release создан;
- APK передана владельцу для проверки на HONOR 50.

Пока любой пункт не выполнен, статус задачи остаётся OPEN / NOT READY FOR APK. Не объявлять работу завершённой только по зелёной компиляции или JVM.

## 11. Первое сообщение следующему чату — отправить целиком

Продолжаем CELIKOM Android A1. Это прямое продолжение текущей разработки. Нужно не ограничиться новой диагностикой: исправить две задачи, пройти реальные проверки и в конце передать мне одну рабочую APK для проверки на HONOR 50.

Репозиторий: manufact-test/nomusic  
Ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
Live HEAD на момент handoff: a951291ecac50da3a5b2669e73a239eaf2666ff1  
Последний code/workflow checkpoint: 7377d6f94b424f17066ad61c3e14ee069af851c4  
Последний runtime application code commit из handoff: 3a3c1f33e590392cda2b3343ee3a6efca072f4b7  
Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — не трогать.

Сначала прочитай:
1. docs/android/A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md
2. docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md
3. docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
4. docs/android/NEXT-CHAT.md
5. docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md — только история.

Перед изменениями получи live HEAD и актуальные CI. Между 7377d6f и a951291 было шесть коммитов только с документацией; runtime code не менялся. Повтори compare на текущем HEAD.

**Задача 1 — Android regression.** Найди все последние достоверно хорошие версии Android по commit/build/device/API/ABI/variant и все плохие. Не считай compile/JVM доказательством нормальной работы на устройстве. Установи точный first-bad commit, сравни его с last-good, найди root cause и восстанови минимальным revert/cherry-pick/forward-fix. Не откатывай всю ветку и не трогай независимые рабочие изменения. Сохрани package identity, signer и UPDATE_EXISTING.

**Задача 2 — current song в нашем интерфейсе.** Песня уже приходит в существующий поток и есть понятная точка подключения. Проследи реальный production path от current-song metadata до native state/publisher и JS WebPanel. Найди, где наш consumer подключён неправильно или теряет согласованное состояние, и исправь именно это место. Используй существующие события/callback/state; если нужен адаптер — только узкий адаптер к существующему событию. Не создавай второй источник песни, новый Track ID, generic observer, detector, polling, дополнительные запросы к Яндексу или новые диагностические patches.

Проверь production call sites recentFileInfoRequests.record(), реальную передачу prefetch provenance, MediaSession metadata revision, Publisher Track ID, owner epoch, state sequence, snapshot/publishSongState, renderCurrentSong и canSuggest/canUpload. Не сравнивай MediaSession Snapshot.id с Publisher Track ID. Текущая песня A не должна привязываться к следующей B. Обе кнопки и текст песни должны зависеть от одного snapshot/revision; stale callbacks не должны менять новый трек.

Текущие известные незакрытые места из A1-399:
- production recorder, согласно handoff, использует overload без prefetchProven; перепроверь в live code;
- NativeCurrentSong.State / WebPanel / JS, согласно handoff, не имеют полной ownerEpoch + stateSequence защиты;
- Native ARM13 #49146178717 — NO_GO (25 observations / 0 resumed);
- account isolated #49146244425 — FAIL на IndentationError line 297;
- x64 compile #49146178787 был IN_PROGRESS — проверь актуальный результат;
- JVM A1-394 #49146178730 проходил 159 NativeCurrentSongTest cases, но это не device PASS.

Account prompt из A1-399 — существующий safety risk, а не третья задача для переписывания: не добавляй новые hooks, не меняй аккаунты/ownership/permissions/tokens и не обходи Android ownership. Проверяй только уже имеющиеся evidence и не допускай повторного нежелательного prompt на owner acceptance.

Запреты: не трогай внутренний патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, decoder/Cipher/AudioTrack, Start/Stop/«Вернуть оригинал», backend/endpoints, промокод, «Сохранить диагностику», package identity, signer и UPDATE_EXISTING. Не делай новые generic observers, detectors, polling, новые Track ID sources и новые запросы к Яндексу.

Порядок: сначала подтвердить last-good/first-bad и existing song event flow; затем сделать два минимальных логических исправления отдельными коммитами; добавить поведенческие regression tests; пройти JVM/static, x64 compile, standard native ARM13 и реальные device/owner gates. Не подавлять NO_GO и не выдавать compile за runtime PASS.

**Не собирай APK до полного PASS.** После PASS используй существующий owner build-only workflow .github/workflows/android-a1-388-owner-build-only.yml, собери одну приватную UPDATE_EXISTING APK для HONOR 50, проверь package/signature/provenance, SHA-256 и создай приватный GitHub Draft Release без публикации product release. В конце отдай мне APK, SHA-256, commit/workflow ссылки и короткий сценарий проверки. Не заканчивай только отчётом или планом — конечная цель именно исправленная APK.


---

## Addendum A1-401 — актуализация после проверки live branch, 13.12.2026

Этот addendum supersedes старые checkpoint SHA и CI статусы в исходной версии A1-400. Полное текущее состояние, доказательства, открытые места, ограничения и первое сообщение следующему чату находятся в новом документе:

- docs/android/A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md

### Текущая точка
- Live HEAD до документационных изменений A1-401: 20cda8e50e559317b514042e05a0fa0d74ea0fc8.
- Последний runtime code commit: c7a2fbf60eaf6c362823941d6a78dba39b9c01bd.
- Пользовательский checkpoint 2fe3e0c1d793f5c3e9b379b8bb9071bec7d26eb8 уже superseded.
- Frozen audio baseline остаётся 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261.

### Android regression — не закрыта
Исторические Android 13 ARM13 startup/coexistence GOOD остаются доказанными только в рамках соответствующих idle startup gates: commit 7536d7fe18cf4af7d2d10f0bb40fdfcf51222889, paired #43632882413 и clone-alone #43632882460 — SUCCESS 25/25. Текущий clone-alone diagnostic #49161768142 на c7a2fbf — NO_GO, 25 observations / 0 resumed, publisher intentionally absent и disposable signer. Это не сопоставимый paired product BAD и не доказывает first-bad. Standard A1-394 #49161981773 на HEAD 20cda8e был IN_PROGRESS: JVM SUCCESS, ARM13 job IN_PROGRESS. Получить итог и доказать first-bad только на одинаковом workflow/configuration/device/API/ABI.

### Song → UI — частично исправлено, не принято
После исходного checkpoint 2fe3e0c в ветке появились:
- f37774e: current metadata request A больше не теряется из-за playback-state callback; current claim сравнивает metadata callback sequence.
- 8995ea8: ownerEpoch/stateSequence/publisherTrackIdOwnerEpoch в NativeCurrentSong.State и WebPanel payload.
- c7a2fbf: owner epoch guards для Publisher Track ID и signed approvals.
- последующие test-only commits довели HEAD до 20cda8e.

Главное открытое место: production recentFileInfoRequests.record() около ExitCallsiteWitness.java:5147 всё ещё использует overload без prefetchProven, то есть production записывает false. Тестовая true-prefetch fixture не доказывает реальный production provenance. Найти существующий точный признак либо оставить ambiguous prefetch unbound; не вводить эвристики/новые observers/polling/Track ID sources.

### Актуальный CI на момент handoff
- #49161981773 — standard A1-394 на 20cda8e: JVM SUCCESS, ARM13 IN_PROGRESS.
- #49161768142 — clone-alone ARM13 на c7a2fbf: FAILURE / NO_GO, 0/25 resumed, publisher absent, disposable signer.
- #49161768208 — account isolated на c7a2fbf: FAILURE, IndexError в Python contract.
- #49161768161 — x64 compile на c7a2fbf: QUEUED.
- #49161981787 — owner build-only на 20cda8e: SKIPPED.
- #49146178787 — x64 SUCCESS только на старом 3a3c1f3.
- #49146178730 — overall FAILURE: JVM job SUCCESS, native ARM13 job FAILURE.

Ни одна новая APK не собрана. Account prompt остаётся safety/acceptance risk; не переписывать AccountManager и не обходить Android account ownership. Все ограничения A1-400 остаются обязательными.
