# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально на 2026-12-09. Это основной handoff. Сначала прочитать его целиком.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Source recovery commit: `19b2089c6204bee0ecfb118195f157a044772455` (code tree identical to checkpoint `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`).  
Latest code checkpoint: `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb` (source tree restored exactly; later branch commits are documentation/recovery only).  
Last owner-tested APK: **BETA109**, private unpublished GitHub DRAFT.  
**BETA110 пока source-only; APK не экспортировалась.**

## 1. Результат телефонной проверки BETA109

Владелец проверил BETA109 на HONOR 50 / Android 13 с существующим основным аккаунтом. **Акустической подмены нет.** Диагностический TXT разобран; сам TXT в GitHub не загружать.

Подтверждено:
- CELIKOM owner resolve одобрен, подписанный MPEG подготовлен.
- Но `GRANT_ADMITTED=NONE`, `DATASOURCE_ARMED=NONE`, alternate output writes отсутствуют.
- Оригинальный first-open завершился штатным `ORIGINAL_OPEN_RETURNED`.
- `AUDIO_FCK_REQUEST` зарегистрировал три FileInfo API request ID; в TXT нет ни одного `AUDIO_FCK_RESPONSE` / response-join события.
- `AUDIO_TRACKID_BETA`: `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, `ISSUER_ASYNC_CREATOR_BOUND=NONE`, `EXACT_BETA_CREATOR=NONE`. Зафиксированные request ID не доказали связь с выбранным target source.
- `A1_SOURCE_BATCH` подтвердил одну и ту же selection identity на S01–S08, но `SOURCE_FIRST=NOT_CONNECTED`.
- First-open admission отклонён: `MODE0_FIRST_OPEN_SELECTED_CHILD_LATE_DATASOURCE_EXACT_FACTORY_NO_ISSUER_EDITION`; publisher period gate — `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`; UID relation — `UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF`.

Это не проблема загрузки CELIKOM-файла или декодирования. До допуска локального DataSource выполнение не доходит.

Важная оговорка: TXT начинается с `LOG_TRIMMED KEEP_LAST_32KB`; startup registration marker мог быть обрезан. Поэтому отсутствие response-событий доказывает отсутствие наблюдённого ответа, но само по себе не доказывает, что constructor hook не регистрировался.

## 2. Что исправлено в BETA110 source

В BETA109 Response witness прекращал поиск после первой успешной регистрации `retrofit2.Response` в одном ClassLoader. Это могло оставить реальный runtime Response-класс другого loader без hook.

BETA110 source теперь:
- проверяет app loader, FileInfoApi loader, Retrofit Call return loader, concrete handler loader, method return loader и requested proxy loader;
- не останавливает поиск после первой успешной регистрации;
- дедуплицирует по identity самого `Class<?>`, чтобы один и тот же родительский класс не hook-ался повторно;
- публикует host/registration state между callbacks через `volatile`;
- добавляет в явный diagnostic export устойчивый итоговый статус Response hook и категорию наблюдений, чтобы startup marker не терялся при ротации лога;
- сохраняет read-only поведение: Response/DTO/URL/codec/key/status/cache/SQL/Cipher не меняются.

Основной source commit: `b28c1ab3e27256594ca611dcb270f9ecf02e59dd`.  
Последующие commits обновили regression/build markers и export summary.  
Source recovery baseline: commit `19b2089c6204bee0ecfb118195f157a044772455`; the code tree remains at checkpoint `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`.

**Это исправление границы наблюдения, а не доказанная акустическая подмена.**



**Recovery / do-not-revive note:** промежуточные commits `8c2c1fa`–`a4c1a8b` пытались заменить отсутствующий оригинальный publisher-semantic receipt на source-pinned TrackId плюс CELIKOM owner grant. Это не создавало оригинальные semantic AlbumId/editionId/original duration и нарушало утверждённый fail-closed contract. Все их source changes отменены commit `19b2089c6204bee0ecfb118195f157a044772455`; текущий code tree восстановлен точно к `0a1dfc`. Не переносить и не возобновлять этот путь.

## 3. Оставшийся принципиальный блокер

`NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration` — единственная точка, которая может создать `certifiedPublisherSource`. В текущем live коде нет production caller, который передаёт туда полное оригинальное издательское доказательство TrackId + semantic AlbumId + editionId + original duration для той же Track/Album/Source/generation.

FileInfo response F_ckCensor даёт границу для TrackId и файловых полей, но не предоставляет недостающий semantic AlbumId/editionId/original duration. Поэтому BETA110 Response observer сам по себе не может создать publisher receipt и открыть текущий fail-closed admission.

Рабочая ветка F_ckCensor использует изменение FileInfo DTO/URL и Cipher pass-through. Это запрещено действующими правилами CELIKOM. Не переносить этот обход, не подделывать receipt/grant и не ослаблять identity gates.

До появления настоящего publisher-semantic producer нельзя заявлять, что текущая архитектура уже может выдать слышимую подмену. Не собирать и не отправлять очередную APK, которая лишь добавляет счётчики или регистрацию hook.

## 4. CI BETA110

На source recovery baseline `19b2089c6204bee0ecfb118195f157a044772455` (code checkpoint `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`):
- BETA110 Response-loader/JVM issuer-proxy contract — SUCCESS (run `48260021836`, JVM job `148151248172`).
- Native renderer observer JVM regressions — SUCCESS (run `48260021795`).
- Source-first Proxy original-fallback JVM — SUCCESS (run `48260021862`).
- Exact native identity models — SUCCESS (run `48260021826`).
- Signed-shape #120 source JVM — SUCCESS (run `48260021789`).
- #170 read-only module compile — SUCCESS (run `48260021758`).
- Exact Yandex #120 source-first ABI JVM — SUCCESS (run `48260021958`).
- ARM13 HOST0 / clone-alone differential — IN PROGRESS (runs `48260021836` and `48260021848`).
- x64 full private module compile — IN PROGRESS (run `48260021856`).
- Отдельный Media3 decoded-PCM lab — IN PROGRESS (run `48260021898`); это не product acceptance.
- Никакой BETA110 owner APK не экспортировался.

CI green не заменяет проверку звука на HONOR 50.

## 5. Следующая работа

1. Дождаться результата актуальных CI jobs.
2. Не повторять общий аудит и не менять Child → Factory → DataSource → original Renderer.
3. Искать только реальный producer оригинального Yandex publisher-semantic receipt, который может передать TrackId + AlbumId + editionId + original duration для точной текущей selection/generation.
4. Если такого producer в существующем потоке нет, сохранить gates и запросить у владельца отдельное решение о допустимом новом identity contract. Не подменять это молча данными CELIKOM grant.
5. Никаких новых Yandex ID, очистки данных, переустановки, выхода из аккаунта или повторной авторизации.
6. Критерий успеха прежний: альтернативный файл реально звучит в оригинальном плеере на HONOR 50.

## 6. Обязательные документы — читать в таком порядке

1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. `docs/android/A1-314-BETA109-HONOR50-DIAGNOSTIC-BETA110-RESPONSE-LOADER-CORRECTION-20261209.md`.
3. `docs/android/A1-313-HONOR50-BETA109-FCK-RESPONSE-PHONE-TRIAL-20261209.md` — актуальное состояние кода, CI, подписи, APK и точные ограничения.
4. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — обязательный порядок работы: фактический дефект → соответствующий узел конкурента → live CELIKOM → минимальная правка → регрессия → проверка.
5. `docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md` — историческая диагностика loader/Response. В начале файла стоит отметка, какие старые указания уже superseded.
6. `docs/android/A1-311-FCKCENSOR-RETROFIT-RESPONSE-API102-RUNTIME-WITNESS-20261208.md`.
7. `docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`.
8. `docs/android/A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md`.
9. `docs/android/CELIKOM-COMPETITOR-ANDROID-RESEARCH-DOSSIER-20261208.md`, особенно разделы 5–7.

Старые A1-310/311/312 — техническая история. Если их старые планы расходятся с A1-313 и этим NEXT-CHAT, действуют A1-313 и этот NEXT-CHAT.

## 7. Обязательные решения владельца и запреты

- Работать на HONOR 50 с существующим основным аккаунтом. Отдельный аккаунт уже пробовали — он для этого сценария не работает. **Не просить новый Yandex ID, disposable login, CI secrets или повторную авторизацию.**
- Не удалять CELIKOM, не сбрасывать её данные, не менять подпись, не трогать установленный оригинальный Яндекс Музыка.
- Сохранять текущую архитектуру #120/HOST0: Child → Factory → DataSource → original Renderer. Не начинать новую архитектуру.
- ChromaSync/F_ckCensor — постоянные технические ориентиры. Для каждого реального дефекта изучать точный соответствующий механизм конкурента до изменения кода.
- Не копировать GPL-код и не переносить чужой LSPatch wrapper/re-signing.
- Не добавлять Cipher pass-through, DRM/auth bypass, поддельный успешный ответ, фиктивный grant, cache/SQL rewrite или подмену server status.
- Не ослаблять Track/Album/MediaItem/Period/SLOT_B/Source/Generation identity, signed grant, sealed file, first-open, seek/Next, stale-generation и ORIGINAL fallback.
- Не выдавать hook registration, CI green или producer-side writes за рабочую подмену. Критерий результата — звук альтернативного файла в оригинальном Яндекс-плеере на телефоне.
- Не писать ежеминутные отчёты и не плодить документы вместо исправления. Владелец ждёт выполнения работы и конкретного результата.

## 8. Перед любыми изменениями

Перед любыми изменениями получить фактический live HEAD ветки и проверить, какие docs-only/recovery commits идут после последнего code checkpoint `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`. Source recovery baseline — `19b2089c6204bee0ecfb118195f157a044772455`; code tree совпадает с `0a1dfc`.

Сначала прочитать A1-314 и проверить актуальные CI jobs. Продолжать только с поиском настоящего producer оригинального Yandex publisher-semantic receipt. Не собирать owner APK, пока полный admission path не может дойти до original Renderer. Если producer отсутствует, сохранить fail-closed gates и запросить отдельное решение владельца до изменения identity contract.
