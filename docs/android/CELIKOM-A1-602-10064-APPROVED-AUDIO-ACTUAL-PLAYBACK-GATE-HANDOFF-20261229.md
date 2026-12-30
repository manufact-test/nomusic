> **SUPERSEDED BY OWNER CLARIFICATION 30.12.2026:** this A1-602 handoff contains the incorrect waiting-label requirement «Версия песни CELIKOM одобрена · ожидаем подключения». The owner explicitly rejected that wording and clarified the real task. Do NOT implement this handoff's user-facing waiting label. Read and follow [A1-603 corrected handoff](CELIKOM-A1-603-OWNER-CORRECTED-UI-PLAYBACK-HANDOFF-20261230.md) first. A1-602 remains historical evidence of what was implemented and built in 100.64.

# CELIKOM A1-602 — approved audio must wait for actual playback
## Handoff, completion task and private APK 100.64

**Дата:** 29.12.2026  
**Репозиторий:** manufact-test/nomusic  
**Рабочая ветка:** main  
**Статус:** частичная реализация уже находится в main; задача НЕ завершена; APK 100.64 НЕ собрана и НЕ передана.

## 1. Единственная задача

Одобрение песни администратором не означает, что CELIKOM уже работает на текущей песне.

Требуемое поведение:

1. После серверного APPROVED показывать ожидающее состояние: «Версия песни CELIKOM одобрена · ожидаем подключения».
2. Не считать работу подтверждённой только по факту APPROVED, выбора CELIKOM Source или положительного чтения байтов в состоянии PAUSED/BUFFERING.
3. Подтверждение работы — для ТОЙ ЖЕ текущей песни одновременно доказаны:
   - точная выбранная песня и её Publisher Track ID;
   - положительное чтение именно CELIKOM-аудиоданных выбранным текущим Source;
   - реальное состояние воспроизведения PLAYING.
4. Только после первого такого подтверждения показывать рабочий статус «CELIKOM-аудио поступает в плеер» и блокировать обе верхние кнопки действий: «Загрузить версию» и «Предложить песню».
5. Одинаковое поведение обязательно в основном окне CELIKOM и в Android notification shade.
6. До первого подтверждённого PLAYING обе кнопки открытия действий должны оставаться доступными. При этом внутренние submit/upload-действия по-прежнему обязаны соблюдать все существующие native/server/ID-B/rights gates: эта задача НЕ разрешает повторный POST, повторную загрузку или обход проверки.
7. После подтверждения PLAYING зафиксировать результат только для точной song/revision/Publisher ID/owner/account identity. При смене песни, revision, Publisher ID, owner/session/account старое подтверждение не переносить. PAUSED или BUFFERING без предшествующего подтверждённого PLAYING не являются доказательством работы.

Не смешивать статус аудиоверсии с Suggest receipt/request status. Нижний статус песни и доступность кнопок — разные UI-представления, но они должны использовать одно и то же доказательство фактического воспроизведения.

## 2. Текущая база и последняя APK

На момент передачи:

- Последний application-source HEAD: `eeef7a2bd8873b384d565294a4c2d7935267f9ee`; после него в main добавлены только docs-only handoff commits. Перед началом работы обязательно получи актуальный main HEAD.
- Последняя выпущенная приватная APK: CELIKOM 100.63 / versionCode 24025691.
- Build run 100.63: [Actions #52562392767](https://github.com/manufact-test/nomusic/actions/runs/52562392767), SUCCESS.
- APK: CELIKOM-10063-24025691.apk; 72 667 174 bytes.
- SHA-256: 582281edd93ba4bd261828925e7e03bf94d3bffe1755d5f120c05e9c31a2f5e1.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- 100.63 — UPDATE_EXISTING поверх 100.62. Это последняя переданная версия; подтверждения установки/приёмки 100.63 на HONOR 50 в этой задаче нет.

Следующая ожидаемая версия — **100.64 / versionCode 24025692**, только если повторная проверка ledger, builder и всех version guards подтвердит, что номер свободен. Это кандидат, не уже собранный пакет. Новый APK — только приватная owner-signed UPDATE_EXISTING поверх уже установленного приложения; first install запрещён.

## 3. Что уже сделано в исходниках

Изменения находятся в main. Сравнение с delivery-cleanup checkpoint 100.63 `38095acb16111f8d3bf43ca78c4798bca500d0a8` показывает итоговую разницу в трёх application/test-файлах:

1. `NativeCelikomWebPanel.java`
   - Добавлен process-level cache подтверждения A1-598, связанный с объектом текущей песни, Publisher Track ID и ownerEpoch.
   - Добавлены mark/clear/read helpers и listener для обновления панели.
   - При публикации current-song очищается устаревшее подтверждение при смене song/owner/status identity.
   - Нижняя подпись при APPROVED теперь может показывать ожидание до подтверждения аудиочтения; при наличии proof показывает разные подписи для playing/paused/buffering.

2. `ExitCallsiteWitness.java`
   - В существующем A1-598 пути очищается UI proof при новом переходе approval/source.
   - Если уже выбранный текущий Source имеет положительное чтение CELIKOM, proof передаётся UI.
   - После существующего same-song reprepare proof выставляется только при success; при failure очищается. Существующая проверка включает свежий CELIKOM Source/read и восстановление исходной позиции.

3. `tests/webpanel-current-song.test.mjs`
   - Добавлены статические проверки связки UI с A1-598 proof и ожидающего/рабочего текста.

Текущая история коммитов:
- `600c17925bc782ae5dd63988cd8ec87f3aa3351f`
- `90799d5149daaffe19ee80f4249f0d863c520a9e`
- `c5333747fcccbe535a131040c76f6bcc30c3d7cd`
- `8dfb17a3589e8696803566e5b7fec5efe09b6443`
- последний application-source HEAD `eeef7a2bd8873b384d565294a4c2d7935267f9ee`; docs-only handoff commits: `13e5e55186b8b7f100c4101ed50c5f62bdb1a950`, `b79fb0dded8fd0770a11233b3fedc6c9fbe9407b`

Первые промежуточные варианты были изменены последующими коммитами. Не cherry-pick-ать промежуточные варианты. Работать от актуального main HEAD и сначала изучить итоговый diff.

## 4. Что я НЕ доделал — обязательные пункты

### P0. Исправить текущую ошибку Android-компиляции

В `NativeCelikomWebPanel.java` осталась одна лишняя ссылка:

`ModeTransitionSourceReadWitness.setUiStatusListener(songState::refresh)`

В текущем `ModeTransitionSourceReadWitness` такого метода нет. Это подтверждено компилятором A1-563. Удалить именно оставшуюся устаревшую ссылку, если она больше не нужна текущей реализации A1-598 proof cache. Не добавлять обратно незавершённый промежуточный API и не переписывать witness-механизм ради этой ошибки.

### P0. Подтверждать только реальное PLAYING

Текущая версия `hasApprovedAudioReadProof` проверяет совпадение song object/Publisher ID/ownerEpoch, но не требует playbackStatus=PLAYING. Поэтому текущая реализация может показать «CELIKOM-аудио подключено · пауза» или «· загрузка» при PAUSED/BUFFERING, хотя владелец прямо указал, что это ещё не работа.

Исправить критерий: APPROVED + положительные CELIKOM bytes недостаточны; до первого PLAYING оставить ожидающий статус. PAUSED/BUFFERING сами по себе не подтверждают работу. Если положительное чтение произошло раньше, а PLAYING наступил позже, объединить эти два факта для одной и той же неизменной identity по существующим событиям состояния — без новых GET, polling или таймеров. После первого подтверждённого PLAYING результат можно удерживать только в рамках точной identity; при смене песни/revision/Publisher ID/owner/account/session proof обязательно инвалидировать.

### P0. Не блокировать кнопки сразу на APPROVED

В embedded JS `renderCurrentSong()` сейчас делает `approved = effectiveStatus === "approved"`, закрывает обе панели и блокирует верхние действия сразу после серверного APPROVED. Это прямо противоречит задаче.

Изменить UI gate так, чтобы обе кнопки открытия действий оставались доступными до фактического PLAYING. После подтверждения PLAYING обе должны блокироваться. При этом:
- не ослаблять submit/upload native/server gates;
- не разрешать Suggest POST или Upload только потому, что кнопка открытия осталась кликабельной;
- можно открыть соответствующую панель/показать ожидающее состояние, но фактические submit-действия должны проходить прежние проверки;
- не менять Start/Stop.

### P0. Синхронизировать Android notification shade

Текущий `NativeCelikomNotification` строит notification actions через `showActions()` и `NativeWindowSongPresence.allowsSuggest()`. В нём APPROVED входит в `positiveEvidence`, а `allowsSuggest()` разрешает действия только для verified NONE. Поэтому действия в шторке исчезают сразу после APPROVED, независимо от реального PLAYING.

Нужна узкая presentation-only логика для approved-but-not-yet-playing, использующая то же доказательство фактического PLAYING, что и основное окно. До PLAYING обе action-кнопки в шторке доступны; после PLAYING обе исчезают/блокируются. Сохранять точные session/owner/publisher identity checks и повторную проверку при открытии панели. Не менять `NativeWindowSongPresence` и его общий fail-closed predicate.

## 5. Обязательные regression tests

Добавить реальные regression-проверки для обеих поверхностей:

- APPROVED без CELIKOM Source/read proof → ожидающий статус, обе кнопки доступны.
- Source selected, но нет положительного CELIKOM read → ожидающий статус, кнопки доступны.
- Положительные CELIKOM bytes, но PAUSED → всё ещё ожидание, кнопки доступны.
- Положительные CELIKOM bytes, но BUFFERING → всё ещё ожидание, кнопки доступны.
- Положительные CELIKOM bytes + фактический PLAYING той же песни/Publisher ID/owner/account → рабочий статус, обе кнопки заблокированы и в основном окне, и в шторке.
- После подтверждения PLAYING последующая пауза не должна стирать уже подтверждённый факт для той же identity; при смене песни/revision/Publisher ID/owner/account/session старый proof не переиспользуется.
- A→B→A и поздние callbacks не переносят proof на другую песню.
- Нет дополнительных HTTP/GET, повторных suggest-presence, polling, retry loops или новых таймеров.
- Suggest POST, Upload, ID-B, rights и owner gates остаются прежними.

Текущего статического Node-теста недостаточно: он проверяет текст и наличие вызовов, но не доказывает перечисленные переходы состояния. Добавить тесты на фактическую decision logic и notification parity, не отключая существующие проверки.

## 6. Последний CI — точное состояние

По текущему HEAD `eeef7a2bd8873b384d565294a4c2d7935267f9ee`:

- [A1-506 #52605667443](https://github.com/manufact-test/nomusic/actions/runs/52605667443) — SUCCESS.
- [A1-601 prebuild #52605667354](https://github.com/manufact-test/nomusic/actions/runs/52605667354) — SUCCESS; job build-and-deliver был SKIPPED, потому что это обычный push без build marker. APK не собиралась.
- [A1-562 #52605667439](https://github.com/manufact-test/nomusic/actions/runs/52605667439) — SUCCESS.
- [A1-563 #52605667561](https://github.com/manufact-test/nomusic/actions/runs/52605667561) — FAILURE на шаге Compile Android diagnostic Java source only. Job ID 162782627318. Точная ошибка: `NativeCelikomWebPanel.java:323: cannot find symbol ModeTransitionSourceReadWitness.setUiStatusListener(...)`.

Предыдущие failed runs до последних test-only исправлений не считать текущим результатом. После исправления компиляции повторно прогнать A1-563 и весь обязательный набор source/JVM/JS/prebuild/GOLDEN checks. APK пока не существует.

## 7. Жёсткие границы — не трогать

Разрешён только узкий UI proof bridge и отображение/доступность кнопок для этой задачи.

**Не менять:**
- ID-A/ID-B, их resolver, identity, proof, selected MediaItem/Source, owner/session authorization, exact publisher matching;
- `NativeIdBCurrentSongIdentity`, `NativeTrackContributionPresence`, `NativeWindowSongPresence` и общий predicate `allowsSuggest`;
- аудиоядро: ExoPlayer/Media3, FileInfo, Cipher, DataSource, Renderer, MediaPeriod, decoder, PCM, cache, source selection, queue/preload, playback pipeline;
- Start/Stop, ручное управление режимом и поведение других песен;
- API/server/admin/auth/site, Windows и Chrome extension;
- Suggest POST/Upload logic, права на файл, dedup/receipt, status semantics;
- GOLDEN audio contracts, protected CI и version/rollback checks.

Не использовать IDA и не заниматься reverse engineering. Не добавлять polling, retry, timer, auto-GET, второй suggest-presence или новую сеть. Не удалять приложение/данные и не менять аккаунт ради тестов.

## 8. Сборка и передача одной APK

После исправлений и полного PASS подготовить **одну** приватную owner-signed APK, ориентир CELIKOM **100.64 / versionCode 24025692**, если версия свободна после повторной проверки.

- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Только UPDATE_EXISTING поверх уже установленного приложения.
- First install запрещён; не удалять приложение и данные.
- Только private owner delivery. Никаких Stable/OTA/Floki/Store/public releases.

Обязательный workflow: `.github/workflows/android-a1-497-owner-private.yml`. Сейчас он всё ещё жёстко настроен на 100.63 / 24025691. Перед сборкой проверить и согласованно обновить все version guards/metadata в workflow и builder для 100.64 / 24025692: workflow title/env, ожидаемое versionCode, APK filename, README/provenance/manifest и artifact name. Проверить также `a1_497_prebuild_gate.py`, version generator и release ledger. Не делать слепую глобальную замену исторических значений.

Следовать `CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`: source/JS/JVM/Android compile, full diff/prebuild, GOLDEN/ID-A/ID-B protected gates должны быть PASS. Для реального owner build использовать предусмотренный процедурой финальный commit marker `[build-only-a1-497]`; не обходить процесс произвольным workflow_dispatch. Не запускать параллельные/повторные сборки вслепую.

Из приватного Actions transport извлечь/передать владельцу **один обычный устанавливаемый APK-файл**, не ZIP/CMS. Перед передачей проверить реальный APK: package, versionCode/versionName, подпись, signer SHA-256, install mode, размер и SHA-256. В ответе дать прямую ссылку на сам APK и полный SHA-256.

## 9. Финальный отчёт владельцу

Сообщить только подтверждённое:
- точная причина и исправление;
- изменённые файлы;
- тесты и ссылки на успешные CI;
- версия, versionCode, package, signer;
- размер и SHA-256 реального APK;
- ссылка на один APK;
- явно указать, что физический HONOR 50 runtime ещё не проверен до получения диагностики после установки.

Не заявлять, что проблема решена на устройстве только на основании компиляции/CI. После передачи APK остановиться и ждать проверки владельца.
