# CELIKOM Android A1 — second MAINLINE-1 diagnostic capture and broad audit plan

Дата: 9 декабря 2026  
Статус: **MAINLINE-1 остаётся рабочей аудиобазой. Второй owner capture разобран. Перед очисткой требуется единая полная инвентаризация и один комплексный диагностический проход.**

## 1. Текущие неизменяемые ориентиры

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Owner-accepted audio checkpoint: \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`
- Diagnostic APK build commit: \`1d5c645bb5ef68a93aef0a5d2bb014613862cb48\`
- Branch HEAD перед этим документационным обновлением: \`bf4480e622e32c47132f794eaa6e1f4007dd1a22\`; последующие изменения в рамках handoff — только документация.
- Diagnostic APK SHA-256: \`1926821f639e41758d5503fc006e03d5ab9bceaac8ce97e2c05deaad4ebafded\`
- Diagnostic build marker: \`MAINLINE_1_FILEINFO_CIPHER_CORRELATED_SESSION_20261209\`
- Device: HONOR 50 / Android 13.
- Основной трек для коротких диагностических проверок: **«Как в 2010-м» — Восточный округ — Тотемы и Ямыч**.
- Владелец ранее подтвердил рабочую подборку примерно из 10–20 песен, включая «Как в 2010-м», «Ау», «Метамфетамир», а также pause/resume, seek и переключения. Полный альбом повторно не тестировать.

Никаких изменений рабочей FileInfo/Cipher-аудиоархитектуры в этом handoff не делалось.

## 2. Новый диагностический файл

Файл: \`CELIKOM-A1-Diagnostics-1796848891683.txt\`  
Объём: 2,953 строки.

Качество экспорта:
- main diagnostic session: 869 событий;
- prefix: 32,716 bytes;
- tail: 49,774 bytes;
- total input: 82,490 bytes;
- session cap: 262,144 bytes;
- dropped bytes: 0;
- dropped events: 0;
- truncated events: 0;
- export write failures: 0;
- pre-context buffered: 117;
- context missing/pending/filtered: 0.

Экспорт полный. Passport process counters отдельно обозначены как \`COUNTERS_NOT_OBSERVED\`; не объединять их с main-process данными без отдельного основания.

Это capture той же диагностической сборки, что и предыдущий файл \`1796846002273\`; новая APK только ради повторного чтения этого файла не требуется.

## 3. FileInfo / Grant Cache / DTO — что подтверждено

В сессии зафиксировано 6 поколений треков:
- 3 поколения дошли до \`DTO_PATCH APPLIED\`;
- 3 поколения не получили подмену из-за недоступного Resolve/grant;
- для успешных поколений видны grant validation, Range validation, cache complete/hit/wait, повторная проверка grant и успешный DTO patch;
- timeout, grant parse reject, signed-grant reject, range reject и cache complete reject не являются проблемой этой сессии.

Три успешных DTO patch произошли в следующих elapsed-time точках:
- \`1089799957\`;
- \`1089818725\`;
- \`1089822551\`.

Три \`NOT_FOUND\` поколения нельзя автоматически считать дефектом воспроизведения: для них не был выдан grant. Владелец не сообщал, что эти конкретные поколения соответствовали неработающим песням; имена песен в диагностике отсутствуют.

### Response boundary

- Retrofit Response constructor hook зарегистрирован и реально наблюдает ответы.
- \`parseResponse\` и ResponseBody getter hooks не нашли подходящий метод.
- При этом три DTO patch успешно применены.

Следовательно, отсутствие body getter / parseResponse hooks не блокирует рабочую FileInfo/Cipher ветку. Не добавлять эти hooks повторно только ради ненужного статуса REGISTERED.

### Original source join

\`ORIGINAL_SOURCE_JOIN NOT_JOINED\` встречается и у успешных patch. В текущем MAINLINE-1 FileInfo/Cipher пути этот join не является обязательным условием применения grant и DTO patch. Он относится к старой source-first/Child→Factory ветке.

## 4. Главная проблема capture — неоднозначная Cipher-корреляция

Итоговые счётчики:
- \`UNBOUND_TRACE_EVENTS_63\`;
- \`UNBOUND_BINDING_ATTEMPTS_73\`;
- \`UNBOUND_CIPHER_INSTANCES_3\`;
- \`UNBOUND_CIPHER_PASSTHROUGH_CALLS_14514\`;
- \`AMBIGUOUS_3\`;
- \`EVICTED_0\`.

Все три \`CIPHER_MARKER_INIT\` получили статус \`AMBIGUOUS_PATCHED_TRACKS\`.

Причина подтверждена исходным кодом \`FileInfoPlaybackCorrelation\`:
- \`STAGE_WINDOW_MS = 30_000\`;
- \`bindCipher()\` использует \`uniqueCandidate()\`;
- если в 30-секундном окне есть более одного недавнего DTO patch, код намеренно отказывается угадывать и возвращает \`AMBIGUOUS_PATCHED_TRACKS\`.

В этом capture три успешных patch перекрывали друг друга по 30-секундным окнам. Поэтому:
- три Cipher-объекта остались без track correlation;
- 14,514 passthrough calls — повторные вызовы для этих трёх объектов, а не 14,514 ошибок и не 14,514 разных Cipher;
- последующие Codec configure/start и AudioTrack play тоже не смогли получить точный track correlation: \`MPEG_NO_RECENT_CIPHER\`, \`CODEC_NOT_CORRELATED\`, \`NO_RECENT_CODEC\`.

Глобальные Codec и AudioTrack события при этом присутствуют. Но эта сессия не доказывает, какой именно AudioTrack относится к каждой из трёх подмен.

Предыдущий capture \`1796846002273\` показывал две полные цепочки до AudioTrack и третью цепочку до Cipher. Новый capture не отменяет этот результат: он показывает ограничение временной эвристики при нескольких быстрых DTO patch.

**Запрещено исправлять это простым увеличением окна или выбором последнего patch.** Это может привязать Cipher к неправильной песне. Следующая диагностика должна получить точную связь DTO patch → Cipher init, сохраняя fail-closed поведение при отсутствии доказательства.

## 5. Playback controls — отдельный пробел телеметрии

- MediaSession setCallback hook зарегистрирован.
- Установлено 13 callback methods.
- Повторная проверка дала 0 новых методов.
- В этом TXT нет фактических callback invocation событий для pause/resume/seek/next.
- Также нет полноценной последовательности AudioTrack pause/flush/stop, связанной с конкретным поколением.

Это не опровергает ранее подтверждённое владельцем управление воспроизведением. Это означает, что текущий capture не зафиксировал сами действия управления. Следующий общий диагностический проход должен различать регистрацию callback и реальный вызов callback, а также связывать control action с текущим playback generation.

## 6. Старые PCM / Native Renderer / Stage B / Child→Factory

Текущая диагностическая сборка явно содержит \`SOURCE_FIRST_BATCH_READ_ONLY = true\`. Старый альтернативный Native Exo/PCM route намеренно не используется как рабочая подмена; текущий тест проверяет FileInfo/Cipher путь.

### PCM

\`AUDIO_OWNER_PCM_TRIAL\`:
- stage: IDLE;
- output writes: NONE;
- accepted bytes: 0;
- write attempts: 0;
- partial/zero/failed writes: 0;
- completed: FALSE.

В этой сессии PCM-подмена не запускалась.

### Native Renderer

- Original engine/stream reads наблюдаются.
- \`LIVE_RENDERER_ALT_SOURCE_NO_ROUTE_CURRENT_PERIOD\`: MANY.
- \`LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD\`: NONE.
- B99 alternate read probes: NONE.
- Следовательно, реального альтернативного чтения в текущем renderer не подтверждено.

### Stage B / Exo / Child→Factory

- Original Exo factory/open/read события наблюдаются; положительные чтения есть, IO failures нет.
- First-open candidates иногда принимаются, но \`FIRST_OPEN_DEFERRED_ARM_ACCEPTED = NONE\`.
- \`LIVE_PERIOD_SOURCE_COMMITTED_PLAYER_SOURCE_MISSING = MANY\`.
- В source-batch для целевого «Как в 2010-м» наблюдается цепочка S01–S07, но S08 renderer отсутствует.
- \`SOURCE_FIRST NOT_CONNECTED\`, \`SEEK NOT_VERIFIED\`.
- В первом open исходный open вернулся; текущий selected source/renderer не был attested.

Итого: старые source-first/Child→Factory наблюдатели видят реальные части оригинальной цепочки, но не доказывают, что альтернативный источник стал текущим источником renderer. Не считать эти события доказательством активной подмены.

### Native 170GPR

- Hook attach: YES.
- Target: NO.
- Metadata: NO.
- Playback state: NO.
- Setter/router/factory/reader/owner counters: 0.

Это сильный legacy-кандидат, но нулевые runtime-счётчики сами по себе ещё не дают права удалять весь код.

## 7. Другие подсистемы

- Master token decrypt: 106 событий, все \`NO_EXCEPTION\`.
- Account registry: 147 возвратов; owner/publisher account присутствует.
- Own resolver route: 10 hook registrations, 10 applied, 32 late-already-cached.
- Push legacy init и provider calls входили и возвращались.
- Metrica API: 110 событий.
- Metrica exceptions: 9 общих \`EXC_OTHER\` (8 MUSIC_APP, 1 METRICA_SDK); безопасного class/stack fingerprint в текущем TXT нет.
- Previous process exits: 4, все \`USER_REQUESTED\`; crash exit в этой сессии не подтверждён.

Metrica exceptions не являются текущим аудиодефектом. Если их включать в следующий аудит, добавить только безопасную классификацию типа исключения/места, без сырых stack trace, URL, токенов или приватных данных.

## 8. Первичная карта кода и кандидатов

В runtime package \`pro.celikom.a1exitwitness\` найдено 29 Java-классов; под \`android/native-yandex-hooklab/tests\` — 133 Java/Python test/support files.

| Узел | Текущая оценка | Решение |
|---|---|---|
| Owner signed Resolve / grant validation / FileInfoGrantCache | ACTIVE_REQUIRED | Не менять |
| Response constructor / DTO patcher | ACTIVE_REQUIRED | Не менять |
| Cipher marker-key passthrough | ACTIVE_REQUIRED | Не менять |
| MediaCodec / AudioTrack штатного плеера | ACTIVE_REQUIRED | Не менять |
| FileInfoPlaybackCorrelation / DiagnosticSessionBuffer | OBSERVABILITY | Исправить точность correlation, сохранить fail-closed |
| NativeOwnerControlPlane | ACTIVE_REQUIRED + legacy support | Не удалять целиком: внутри и FileInfo path, и старый source-first код |
| NativeTrackIdBetaPolicy | ACTIVE_SUPPORT / OBSERVABILITY | Общая зависимость нескольких путей; не удалять целиком |
| NativeRendererStreamEvidence / StageBAudioEvidence / NativeSourceBatchTrace | OBSERVABILITY / LEGACY_CANDIDATE | Аудировать единым кластером |
| NativeEarlySourceLifecycleBridge / Native120LiveChildFactory120 / Native120Mode0Ir8ChildBridge / NativeExoAlternateByteRoute | LEGACY_CANDIDATE | Аудировать зависимости, call sites и тесты совместно |
| NativePcmAlternateDecoder / NativePcmAlternateMixer | LEGACY_CANDIDATE | Текущая сборка не выводит PCM; есть runtime references и lifecycle observers |
| Native 170GPR | LEGACY_CANDIDATE | Attach есть, target и runtime activity нет |
| NativePcmProbe | HIGH-CONFIDENCE ORPHAN CANDIDATE | В runtime package нет production call site; в репозитории есть класс и отдельный тест. Перед удалением проверить reflective references и удалить класс/тест одной операцией |

**UNUSED_PROVEN пока не присваивать крупным кластерам.** Нужны статические call-site/dependency checks, проверка регистрации hooks, поиск reflection/dynamic loading, тестовая матрица и runtime evidence. Ноль счётчика не равен доказательству ненужности.

## 9. Новый согласованный порядок работы

Владелец уточнил процесс: **сначала изучить и диагностировать всё, потом одной APK проверить весь пакет, и только после доказательств удалять.** Никаких случайных удалений и бесконечных APK с поправкой одного счётчика.

### Этап A — полный статический аудит до изменений

1. Проверить текущий branch HEAD и git diff от owner-accepted audio checkpoint.
2. Построить карту всех 29 runtime classes и связанных модулей: callers, constructors, hook registration, reflective/dynamic loading, shared dependencies.
3. Сопоставить все 133 test/support files с runtime-классами и CI workflows.
4. Для каждого узла определить ACTIVE_REQUIRED / ACTIVE_SUPPORT / OBSERVABILITY / LEGACY_CANDIDATE / UNUSED_PROVEN.
5. Отдельно разобрать shared dependencies: NativeOwnerControlPlane, NativeTrackIdBetaPolicy, FileInfo/Cipher path и старый source-first cluster.
6. Ничего не удалять на этом этапе.

### Этап B — один комплексный диагностический пакет

Сначала использовать уже существующие счётчики и hooks; не дублировать то, что текущий TXT уже доказал.

В одну read-only diagnostic APK включить только недостающие доказательства:
- точную DTO patch → Cipher init привязку без временного выбора последнего трека;
- Codec configure/start → AudioTrack play correlation;
- фактические вызовы MediaSession/player control callbacks и pause/resume/seek/next;
- consolidated status для каждого legacy-кластера: registration, entry/callsite, gate decision, active/idle, actual read/write;
- безопасный fingerprint для не классифицированных Metrica exceptions, если это не вмешивается в playback;
- полный bounded export и явные export-quality counters.

Никаких изменений рабочего grant, DTO patch, Cipher passthrough, decoder routing или AudioTrack output ради диагностики. Не менять сетевые условия и не добавлять VPN/reconnect/mobile-network сценарии в этот capture.

### Этап C — один owner capture

- Не просить повторно проходить весь альбом.
- Одна короткая сессия на существующей установке с основным треком «Как в 2010-м»: play, pause/resume, одна перемотка; один Next/Previous при необходимости.
- Экспортировать один полный TXT.
- Вторая APK допустима только если первая оставит одну конкретную неоднозначность, которую нельзя закрыть из имеющихся данных.

### Этап D — доказательная очистка

После полного source/test/runtime сопоставления:
- удалить только узлы со статусом UNUSED_PROVEN;
- связанные тесты и диагностические counters удалять вместе с соответствующим кластером;
- не вырезать shared dependencies, пока не отделены текущий FileInfo/Cipher path и legacy source-first path;
- после каждой логической группы запускать JVM/static/ARM13 CI;
- если изменение затронуло рабочую цепочку playback — один короткий owner smoke test, не полный альбом.

### Этап E — чистый MAINLINE-1

Сохранить одну рабочую архитектуру FileInfo/Cipher. Не возвращаться к старым BETA и не создавать новую альтернативную архитектуру. После очистки убрать устаревшие BETA-комментарии и оставить только полезную диагностику.

## 10. Команда следующему чату

Прочитать этот документ, затем NEXT-CHAT.md, A1-328, A1-326 и исторический A1-327.

Начать с полного статического source/dependency/test audit, не с новой APK и не с удаления. Текущий TXT \`1796848891683\` уже разобран: главная недостающая связь — точная correlation DTO patch → Cipher при нескольких быстрых patch. Не расширять 30s окно и не выбирать последний patch. Составить полную карту узлов и единую матрицу кандидатов на очистку. Затем подготовить одну комплексную read-only diagnostic APK, максимум две, и один короткий owner capture. Только после доказательств удалять UNUSED_PROVEN.

**Главная цель: сохранить подтверждённый MAINLINE-1 звук, одним проходом закрыть диагностические пробелы, затем безопасно убрать доказанный мусор.**
