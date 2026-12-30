> **ИСТОРИЧЕСКИЙ ДОКУМЕНТ — исходные runtime findings ID-B сохраняются, release-инструкции устарели.** Для текущего состояния и следующего задания использовать A1-559. Не выполнять старые инструкции об OTA/Stable/owner approval из этого документа: текущий ID-B цикл использует прямую выдачу приватного APK владельцу. Исходные запреты ID-A/audio/admin и критерии fail-closed остаются обязательными.

---

# CELIKOM A1-512 — corrected 100.13 published; HONOR 50 OTA and ID-B runtime acceptance next

> **Статус на 23.12.2026:** этот документ сохраняет исходный handoff A1-512. HONOR 50 уже обновлён до 100.13; новая диагностика и актуальное задание находятся в [A1-513](CELIKOM-A1-513-10013-MEDIAITEM-WITNESS-GAP-AND-NEXT-IDB-DIAGNOSTIC-HANDOFF-20261223.md). Не использовать прежний пункт «OTA 100.13 pending» как текущее состояние. Исходные запреты и критерии завершения ниже остаются обязательными.

**Дата:** 23.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** исключительно `main`  
**Public Stable:** CELIKOM 100.13 / versionCode `24025641`  
**HONOR 50:** пока CELIKOM 100.12 / versionCode `24025640`; in-app OTA to 100.13 is pending.  
**Статус:** corrected A1-512 implementation is built, independently verified, approved, published through Floki root, publicly verified and maintenance-cleaned. **ID-B is NOT yet accepted as complete.** Admin remains off-limits.

## 100.13 exact release chain — 23.12.2026

- Corrected product source commit: `d8cb7829bfdd4d66fbe9e68d3ef3f18a9feeea1e`; release/marker commit: `77abdefe0839a0ab53e1c996956705ce16a2e8eb`.
- Owner-signed build [51413756255](https://github.com/manufact-test/nomusic/actions/runs/51413756255) — **SUCCESS**; CELIKOM 100.13 / versionCode `24025641`; APK SHA-256 `829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2`; size **72 552 486 bytes**; package `pro.celikom.yandex.nativeclonelab`; persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`.
- Exact independent APK verification [51415086871](https://github.com/manufact-test/nomusic/actions/runs/51415086871) — **SUCCESS**.
- Isolated Floki CI stage [51415940968](https://github.com/manufact-test/nomusic/actions/runs/51415940968) — **SUCCESS**, `A1_497_PRIVATE_SPOOL_READY`.
- Protected owner approval [51416253923](https://github.com/manufact-test/nomusic/actions/runs/51416253923) — **SUCCESS**; reviewer `manufact-test`, environment `android-stable-production`; exact owner-approved SHA was recorded in `main`.
- Root publication [51420487882](https://github.com/manufact-test/nomusic/actions/runs/51420487882) — **SUCCESS**. Root downloaded the exact pinned build and verification artifacts from GitHub Actions, verified archive digests and provenance, imported the APK into the root-side spool, created and reverified the owner-only HTTPS receipt, independently checked the actual GitHub deployment approval, and published the immutable APK, generic APK and stable manifest.
- Idempotent root confirmation [51420595515](https://github.com/manufact-test/nomusic/actions/runs/51420595515) — **SUCCESS**, `A1_497_STABLE_ALREADY_ACCEPTED`; exact same APK/SHA, no rebuild or replacement.
- Maintenance cleanup [51421445703](https://github.com/manufact-test/nomusic/actions/runs/51421445703) — **SUCCESS**. The maintenance request is restored to safe no-op in commit `cb801e3c65173f9294a8d6f640643abd46abcd1b`, marker `A1_512_10013_ROOT_PUBLICATION_COMPLETE_NO_PENDING_OPERATION`. No pending root operation; root timer is active.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025641-829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.

## Important Floki spool distinction

The runner labelled `celikom-ci-smoke-only` is isolated. Its `/home/runner/celikom-a1-497-spool` is **not** mounted on the Floki root host and must never be treated as the root spool. The successful 100.13 root payload therefore downloaded the exact pinned GitHub Actions artifacts directly to a temporary root directory using the short-lived read token, verified the artifact IDs/names/archive digests/run identities, and copied only the APK, unpublished manifest and build provenance into the root-side spool `/srv/celikom/ci-runner/runner/celikom-a1-497-spool` with its existing non-root UID and restrictive modes. The installed root consumer then performed its normal signature, provenance, private HTTPS receipt, owner approval and public publication checks. Do not assume a shared filesystem or revive the disabled legacy `receive-a1-apk` workflow.

## A1-512 implementation checkpoint

**A1-512 read-only ID-B diagnostic implementation is in `main`.** It deliberately does not backfill or mutate the existing setter frame and does not change `StageBAudioEvidence`, `NativeSourceBatchTrace`, ID-A, Player/audio, FileInfo strict join, admin, API or UI.

- A FileInfo ID is retained only from the existing `ORIGINAL_FILEINFO_API` callback.
- ID-B is taken from the public creator key on the exact current Period → Source → Track → Wrapper → Album chain, and the same Source must be proven to own the current MediaItem through object-reference equality and matching setter epoch. The FileInfo API ID is recorded separately as corroboration (exact match, mismatch or unavailable); it does not gate an otherwise exact Track/MediaItem ID-B proof.
- The resulting ID-B proof is stored in a separate bounded A1-512 journal. The actual setter ID remains independently reported as present or unavailable; no ID is written into the setter.
- Title, artist and album are read from the exact linked MediaItem. The unrelated global customer-song snapshot is retained only as a separate observation.
- The diagnostic export contains a bounded critical archive of FileInfo candidates, exact ID-B joins and current Period join events, with explicit event and drop counts.
- Source-only checks [51412353031](https://github.com/manufact-test/nomusic/actions/runs/51412353031), owner prebuild/protected checks [51412353202](https://github.com/manufact-test/nomusic/actions/runs/51412353202), Android diagnostic compile/JVM/protected diff [51412352947](https://github.com/manufact-test/nomusic/actions/runs/51412352947) — all **SUCCESS**.
- Superseded private build [51409757252](https://github.com/manufact-test/nomusic/actions/runs/51409757252), source `5086cc4798750afd276fb85679320a9138c3310f`, artifact `17695107293`, is rejected because it required FileInfo equality. Never use it.

## Next required action — real HONOR 50 OTA and fresh runtime evidence

1. On the existing HONOR 50, open CELIKOM → **Обновления** → **Проверить обновления** → **Скачать и установить**.
2. Do not install an APK manually, uninstall CELIKOM or clear data.
3. After the update, confirm the app reports versionCode `24025641` and send a fresh diagnostic TXT.
4. Continue using My Wave normally; do not provide a fixed song list or ask the owner to recall track names. Analyse the fresh TXT for exact ID-B joins, title/artist/album from the same MediaItem, setter availability and archive/drop counts.
5. ID-B remains unaccepted until the runtime evidence proves it on HONOR 50. Do not touch admin/API/UI. Once ID-B is fully proven, stop and report the completed result; wait for the owner's separate admin instruction.

---


## 1. Обязательное чтение

Перед любыми изменениями полностью прочитать:

1. `README.md`
2. `docs/android/NEXT-CHAT.md`
3. Этот документ A1-512.
4. `docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md` — исходные определения ID-A / ID-B и жёсткие запреты. Разделы с исходными определениями не перефразировать и не ослаблять.
5. `docs/android/CELIKOM-A1-511-CURRENT-PERIOD-TRACK-ID-READONLY-DIAGNOSTIC-HANDOFF-20261223.md` — устройство A1-511 и результаты предыдущего цикла.
6. `docs/android/CELIKOM-A1-510-TRACK-ID-DIAGNOSTIC-CORRELATION-AND-HANDOFF-20261223.md` — прежняя ошибка сопоставления ID и названия.
7. `docs/android/CELIKOM-A1-509-10011-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md`
8. `docs/android/CELIKOM-A1-506-1007-UI-REGRESSION-AND-PUBLIC-TRACK-ID-HANDOFF-20261222.md`
9. `docs/android/CELIKOM-A1-505-1006-FILEINFO-MEDIAITEM-STRICT-JOIN-AND-OTA-HANDOFF-20261222.md`
10. `docs/android/CELIKOM-A1-502-POST-1004-ID-REGRESSION-AND-UI-BATCH-HANDOFF-20261222.md`
11. `docs/android/CELIKOM-A1-501-UI-TAP-HIGHLIGHT-AND-YANDEX-TRACK-ID-GUARD-HANDOFF-20261222.md`
12. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`
13. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`
14. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`

Работать только в `main`. Не начинать с предположений и не просить владельца повторять уже сделанные проверки.

## 2. Исходная задача и неизменяемые границы

Полные определения ID-A / ID-B и запреты содержатся в A1-508. Они обязательны и остаются без изменений.

**ID-A — существующий основной механизм.**

Он уже работает и отвечает за:
- определение песни;
- проверку наличия версии CELIKOM;
- результаты «найдено» / «не найдено»;
- общие статусы «есть» / «нет»;
- отображение, доступность, открытие и закрытие кнопок.

**ID-A нельзя менять вообще.** Ни источник, ни проверки, ни обработку, ни существующую логику.

**ID-B — дополнительный публичный Yandex Track ID.**

Он нужен исключительно для:
- правильной идентификации песни в административной системе;
- зелёной отметки внутри «Предложить песню», если песня уже предложена;
- зелёной отметки внутри «Загрузить версию», если песня уже загружена.

ID-B не определяет песню, не проверяет наличие версии CELIKOM, не меняет общие статусы и не управляет доступностью кнопок. Это отдельный вспомогательный идентификатор, не замена ID-A.

### Запрещено на всём протяжении A1-512 и следующих диагностических циклов

- Переделывать или переподключать ID-A.
- Менять определение песни, проверки наличия версии и общие статусы.
- Менять условия появления, доступности, открытия или закрытия кнопок.
- Объединять ID-A и ID-B или использовать ID-B в старых проверках.
- Переписывать Android-патч, аудио, Player, подмену, MediaSession или My Wave.
- Ослаблять существующие проверки привязки ID к текущей песне.
- Менять FileInfo strict join, его revision/session/prefetch guards или сетевую цепочку.
- Менять API, backend, административную систему, UI кнопок или две зелёные отметки до отдельного последнего этапа.
- Использовать snapshot title, artist, album, время, порядок callback, соседнюю песню или prefetch как самостоятельное доказательство ID.
- Подставлять ID-A, внутренний короткий MediaSession ID или ID соседнего трека вместо отсутствующего ID-B.
- Собирать или публиковать функциональные изменения вне согласованной цепочки.
- Создавать самовольные ветки. Продуктовый код и документация — только `main`.

Если ID-B отсутствует или не подтверждён, его нельзя угадывать или показывать как подтверждённый. ID-A продолжает работать как раньше.

## 3. Текущее состояние устройства и полученная диагностика

100.12 / versionCode `24025640` установлена на HONOR 50 через штатное OTA. Фактический `version_code=24025640` присутствует в полученной диагностике.

Файл:
`CELIKOM-A1-Diagnostics-1798023091581.txt`

Новый диагностический marker:
`A1_511_CURRENT_PERIOD_SOURCE_CREATOR_ID_20261223`

Важное ограничение самого файла:
- начало сессии содержит `MAINLINE_DIAGNOSTIC_SESSION;origin=START;error=BOUNDED_PREFIX_AND_TAIL`;
- это bounded prefix/tail, а не гарантированно полный непрерывный журнал;
- нельзя объявлять, что все переходы My Wave попали в TXT, и нельзя считать число видимых строк числом всех песен сессии.

### Видимые события A1-511

В TXT найдено 14 строк `A1_CURRENT_PERIOD_TRACK_ID_JOIN`, с диагностическими seq 2–15:
- 13 строк имеют `EXACT_CURRENT_PERIOD_CREATOR_ID`;
- одна строка имеет `SOURCE_SETTER_ID_UNAVAILABLE`;
- 13 успешных строк — не 13 разных песен;
- две пары строк повторяют одну и ту же связку Period / Source / Track / Wrapper / Album;
- после удаления этих двух повторов остаётся 11 уникальных object-lineage tuples, но это **не доказательство 11 уникальных песен**.

Нельзя объявлять ID-B полностью готовым по этим цифрам.

### Два доказанных расхождения snapshot metadata

1. Seq 2 и seq 3 имеют один и тот же candidate `38436691` и одинаковые `period_token`, `source_token`, `track_token`, `wrapper_token`, `album_token`. При этом revision/snapshot меняются с 3/54 на 4/58, а snapshot title меняется с «На моей луне» на «Все будет».
2. Seq 4 и seq 5 имеют один и тот же candidate `124387571` и одинаковые object tokens. При этом revision/snapshot меняются с 4/58 на 5/63, а snapshot title меняется с «Все будет» на «А её улыбка».

Эти строки нельзя трактовать как доказательство, что один Track object является двумя разными песнями. Они доказывают, что title из текущего диагностического события не привязан к тому же самому Track object, что и candidate ID.

### Единственный явный отказ setter ID

Seq 13:
- `outcome=SOURCE_SETTER_ID_UNAVAILABLE`;
- `candidate=NONE`;
- `creator_key=23162188`;
- `setter_id=NONE`;
- `creator_scope=14`;
- `setter_epoch=14`;
- `setter_album_kind=REAL_ALBUM`;
- `revision=14`;
- snapshot title — «Предубеждение и гордость».

Важная точность: код `NativeSourceBatchTrace.inspectSuccessfulSetterForSourceReadOnly(...)` возвращает `SOURCE_SETTER_ID_UNAVAILABLE` уже после того, как нашёл один успешный frame с совпадающими Track + Source, а также совпавшими Wrapper и Album. Отказ происходит на проверке `selected.identified` / `selected.originalPublisherId`. То есть это не просто «setter не найден». Нужно выяснить, почему ID не был прикреплён к уже найденному точному frame epoch 14.

### Пропуски, которые обязательно проверить

- В видимых join events отсутствует seq 1.
- Среди видимых snapshot revisions есть переход с 8 сразу на 10; revision 9 не имеет видимого join event.
- Из-за bounded prefix/tail нельзя заранее утверждать, что эти пропуски реально отсутствовали в полном журнале. Нужно проверить экспорт/обрезку, emission, deduplication и реальные callbacks.
- Проверить, соответствует ли каждый реальный переход выбранного Period/SLOT_B отдельному join event или имеет объяснимый fail-closed outcome.
- Разобрать повторные строки, чтобы не считать их разными песнями.

## 4. Ключевая конкретная ошибка текущей диагностики

Проверен текущий код:

`ExitCallsiteWitness.emitCurrentPeriodSourceTrackIdJoin(...)`:
- получает ID и object references из `StageBAudioEvidence.CurrentPeriodSourceTrackId identity`;
- но title, artist, album и revision получает из отдельного глобального `CURRENT_CUSTOMER_SONG.snapshot()`;
- эти metadata не извлекаются из `identity.track` и не доказывают, что относятся к тому же Track object, который дал candidate.

Поэтому нынешний event смешивает:
1. exact ID lineage выбранного Period Source;
2. отдельное текущее snapshot observation.

Их нельзя считать одной записью о конкретной песне.

Следующий этап должен установить, как получить title/artist/album именно от того же объекта, которому принадлежит candidate:
- исследовать точный `identity.track`, creator birth и wrapper;
- исследовать существующие exact links `OriginalMediaSourceItemLink`, `exactCurrentSourceIdentity(...)`, `MediaItemProducerCallFrame` и соответствующий MediaItem;
- если metadata доступна только через MediaItem, доказать его привязку к тому же самому Source/Track через существующие object references;
- не соединять объекты по title, времени, порядку, revision без точного identity proof;
- не ослаблять и не переписывать `FILEINFO_STRICT_CURRENT_JOIN`.

Не предполагать заранее, что правильный источник уже найден. Сначала исследовать фактические поля/методы и связи в текущем коде.

## 5. Исходники и точные участки для расследования

Обязательно изучить:

- `ExitCallsiteWitness.java`
  - `emitCurrentPeriodSourceTrackIdJoin(...)`;
  - существующие `publicTrackIdDiagnosticField/Label(...)`;
  - producer call frames и экспорт диагностических событий.
- `StageBAudioEvidence.java`
  - `inspectCurrentPeriodSourceTrackId(source)`;
  - `NativeTrackSourceLink`;
  - `WrapperBirth`;
  - `OriginalMediaSourceItemLink`;
  - `exactCurrentSourceIdentity(...)`;
  - `uniqueOriginalMediaSourceItemLink(...)`;
  - issuer/creator reconciliation и связанные callbacks.
- `NativeSourceBatchTrace.java`
  - `inspectSuccessfulSetterForSourceReadOnly(...)`;
  - `identified(epoch, exactPublisherId)`;
  - создание и изменение Frame;
  - привязку `originalPublisherId`, `identified`, `idOrigin`, `successful`, `invalid`.
- `NativeRendererStreamEvidence.java`
  - `CurrentPeriodSourceProbe`;
  - `exactCurrentSourceRead`;
  - уже существующие передачи period/source в observer.
- Связанные FileInfo, MediaItem и Track Creator механизмы.

Особенно проверить:
- `TCA_CREATOR_CONSTRUCTOR_KEY`;
- `FILEINFO_API_ARGUMENT`;
- `FILEINFO_RESPONSE_URL`;
- `ORIGINAL_TRACK_SOURCE_CREATOR_ID`;
- `FILEINFO_STRICT_CURRENT_JOIN`.

Также проверить связанные тесты:
- `NativeSourceBatchTraceTest.java`;
- `NativeRamilTrackOnlyLineageTest.java`;
- все тесты/контракты A1-511 и существующие ID-A regression tests.

### Конкретные вопросы расследования

1. Почему для seq 13 / setter epoch 14 точный successful frame существует, но `identified/originalPublisherId` в нём отсутствует, хотя creator key известен?
2. Где и когда вызывается привязка issuer ID к setter epoch? Почему она не сработала для scope 14?
3. Можно ли связать точный Track object с его собственными title/artist/album через уже существующий объект или exact MediaItem link?
4. Почему не виден seq 1 и что произошло с revision 9? Это реальный пропуск observer или ограничение экспорта/дедупликации?
5. Не пропускает ли существующий callback некоторые переходы My Wave / SLOT_B? Проверить без изменения условий выбора/воспроизведения.
6. Можно ли получать полную пару «ID-B + metadata той же песни» через уже существующие точные связи без нового hook?
7. Если требуется дополнительное наблюдение, можно ли добавить его в уже существующий callback и не трогать Player, Source, audio, ID-A или FileInfo strict join?

## 6. Что делать следующему чату — последовательное ДЗ

### Шаг 1. Зафиксировать baseline и перепроверить результат 100.12

- Убедиться, что product source соответствует опубликованной 100.12.
- Не менять ID-A и перечисленные запрещённые участки.
- Повторно разобрать TXT целиком, учитывая bounded prefix/tail.
- Свести по времени все видимые join events, snapshot revisions/IDs, owner_epoch, setter_epoch и object tokens.
- Отделить уникальные object tuples от повторных диагностических строк.
- Не делать выводов о названиях песен из snapshot fields.

### Шаг 2. Найти точную привязку metadata к candidate ID

- Проследить от current Period/SLOT_B → Source → NativeTrackSourceLink → Track/Wrapper/creator → setter frame.
- Исследовать metadata именно этого Track object или exact MediaItem, если его принадлежность Source доказана по ссылкам.
- Проверить, можно ли получить публичный ID и metadata той же песни без нового hook.
- Если exact metadata отсутствует, найти минимальное read-only наблюдение на уже существующей точке.
- Никаких title-based, time-based, order-based или соседних fallback.

### Шаг 3. Разобрать missing setter ID и покрытие переходов

- Найти все места, где вызывается `NativeSourceBatchTrace.identified(...)` и кто передаёт точный ID.
- Проследить issuer async callback, setter epoch 14 и creator scope 14.
- Установить причину, почему ID не оказался в найденном successful frame.
- Проверить seq 1, revision 9, bounded log writer, deduplication и event cap.
- Если event emission не покрывает все current Period/SLOT_B reads, добавить диагностический outcome/counter, позволяющий видеть каждый такой callback и точную причину отсутствия candidate.
- Не ослаблять fail-closed: неизвестный ID остаётся NONE с reason code.

### Шаг 4. Подготовить и реализовать только необходимую read-only диагностику

Владелец прямо поручил продолжать итеративно: анализировать, добавлять недостающую диагностику, собирать, публиковать через штатный owner approval + FlokiNET, проверять на HONOR 50 и повторять до полного результата ID-B.

Поэтому не останавливать работу повторным вопросом «можно ли продолжать диагностику». Разрешён именно этот следующий диагностический цикл в пределах указанных ограничений.

До изменений в чате кратко зафиксировать:
- конкретную найденную причину/нехватку;
- точный существующий callback/метод, где будет read-only наблюдение;
- поля, которые будут записываться;
- как object-reference проверка докажет связь ID и metadata с текущим Track;
- почему это не меняет ID-A, Player, Source, audio, playback, FileInfo strict join и UI.

Затем внести только необходимую диагностическую правку. Предпочитать существующие callback/объекты; не добавлять новый hook, если задача решается на текущем наблюдении. Не менять логику приложения ради удобства диагностики.

### Шаг 5. Проверки перед коммитом

- Добавить/обновить JVM tests и source contracts для новых reason codes, dedup/coverage и exact metadata lineage.
- Проверить fail-closed при пропавших/конфликтных ссылках.
- Проверить отсутствие связи по title/time/order/neighbor/prefetch.
- Сверить diff: только ID-B read-only diagnostic files, относящиеся тесты и документы.
- Отдельно доказать, что не менялись ID-A, song detection, general statuses, button conditions, audio/player/patch, FileInfo strict join, API/admin/UI, Windows и Update Center.
- Все продуктовые изменения и документация — только `main`.

### Шаг 6. Выпустить диагностическую версию

- Версия должна иметь Android versionCode строго больше последнего Public Stable `24025640`.
- Не выбирать номер или выпускать версию по догадке: сверить актуальные version pins, ledger и workflow contracts.
- Выполнить штатные source-only checks, owner-signed build, exact APK verification и isolated Floki CI stage.
- После проверки подготовить protected promotion request и выдать владельцу конкретный GitHub run.
- Единственное действие владельца — **Review deployments → Approve and deploy**.
- Не просить владельца нажимать Run workflow, редактировать selectors/JSON, SSH, загружать APK или выполнять технические действия.
- После owner approval выполнить root publication через FlokiNET, HTTPS verification immutable APK + generic APK + stable manifest, восстановить root timer, вернуть maintenance script в безопасный no-op и проверить cleanup SUCCESS.
- Полностью следовать `CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`. Не обходить этапы и не считать CI artifact публичной публикацией.

### Шаг 7. Проверить на HONOR 50 и повторять цикл

- Владелец устанавливает новую версию только через CELIKOM → Обновления → Проверить обновления → Скачать и установить.
- Не выдавать APK для ручной установки; не просить uninstall или очистку данных.
- Владелец слушает свою «Мою волну» как обычно и присылает свежий полный TXT.
- **Не выдавать фиксированный список песен.** Владелец уже объяснил, что предыдущие песни были из его My Wave и он не обязан их помнить или повторять.
- Не просить владельца открывать ссылки для каждого ID, вручную собирать таблицу или вспоминать названия.
- Анализировать все полученные current Period/SLOT_B события, exact object tokens, creator/setter IDs, metadata lineage, revisions, timestamps, owner_epoch, setter_epoch, missing/duplicate events и причины отказов.
- Если покрытие или сопоставление неполное — снова исследовать, исправлять только ID-B read-only diagnostic, выпускать следующую версию тем же способом и повторять.
- Не объявлять работу готовой из-за нескольких успешных строк, совпадения числовых ID, компиляции, тестов или публикации.

## 7. Критерий полного завершения ID-B до админки

Работа считается готовой к обсуждению админки только когда на HONOR 50 доказано всё перечисленное:

1. Каждый наблюдаемый переход выбранного current Period/SLOT_B source в проверочной сессии учтён: либо точный ID-B, либо явный и объяснённый fail-closed reason. Нет необъяснимых пропусков.
2. Для каждой успешной записи ID-B доказана одна и та же цепочка object references: текущий Period → выбранный Source → оригинальный Track/creator → успешный setter frame.
3. Публичный ID и title/artist/album относятся к одному и тому же Track object/точно связанному MediaItem, а не к соседнему глобальному snapshot.
4. Prefetch следующего трека, задержанные callbacks, смена песни, My Wave и повторные события не переносят ID между песнями.
5. Setter ID для scope 14 либо корректно находится, либо точно объяснено, почему для конкретного типа записи он недоступен и как обеспечивается полнота без fallback. Для ожидаемых текущих песен не остаётся необъяснимых пропусков.
6. Результат повторяем на реальном HONOR 50 после штатного OTA.
7. ID-A и всё существующее поведение не менялись; все source/JVM/regression checks PASS.

**До выполнения всех критериев ID-B не подключать к админке.**

## 8. Обязательная остановка перед административным этапом

Когда все критерии раздела 7 выполнены:
- остановить любые изменения;
- не открывать admin/API/backend/UI файлы;
- не менять административную передачу и внутренние зелёные отметки;
- подготовить владельцу доклад: что найдено, как доказано, какие тесты и runtime diagnostics подтверждают полноту, какие файлы затрагивались и чем доказана неприкосновенность ID-A;
- прямо сообщить: **«ID-B полностью готов. Теперь можно отдельно обсуждать административную интеграцию»**;
- дождаться отдельного задания владельца о том, как именно подключать ID-B к админке.

Владелец отдельно определит точные изменения административной цепочки. Никаких самостоятельных решений или предварительных правок админки до этого сообщения и нового задания.

## 9. Процедура релиза и ответственность

Полная проверенная процедура находится в `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`.

- Только `main` для product source, тестов, selectors и документации.
- `feature/android-main-update-center-20261220` — исключительно защищённая ветка для owner approval; не вести там разработку.
- Android versionCode строго больше последнего опубликованного `24025640`.
- Подписывать существующим постоянным owner signer, `UPDATE_EXISTING`.
- Вся техническая цепочка — работа ассистента.
- Единственное действие владельца — **Review deployments → Approve and deploy**.
- После одобрения ассистент выполняет Floki root publication, публичную HTTPS-проверку, cleanup/no-op и обновляет документы.
- Владелец устанавливает Stable только штатным in-app OTA.

Ни один этап не считается завершённым без фактического подтверждения его результата.

## 10. Что запрещено считать задачей этого этапа

- Исправление определения песни или подмены.
- Диагностика/переделка audio decoder, codec, Player, ExoPlayer или аудиопотока.
- Любые изменения ID-A, общих статусов и доступности кнопок.
- Административная интеграция.
- UI-изменения.
- Поиск/проверка новых ручных списков песен владельцем.

В частности, отдельный legacy event `A1_481_FORENSIC_SUMMARY` с `UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN` не является задачей A1-512 и не даёт основания утверждать, что работающая подмена сломана. Не расследовать и не менять аудио на основании этого маркера.

**Текущее состояние:** 100.12 на HONOR 50 подтверждена; диагностика получена; текущий ID-B путь перспективен, но полнота покрытия и точное соответствие ID ↔ metadata ещё не доказаны. Следующая работа — только продолжение ID-B до полного подтверждения. Админка остаётся закрытой до отдельного решения владельца.
