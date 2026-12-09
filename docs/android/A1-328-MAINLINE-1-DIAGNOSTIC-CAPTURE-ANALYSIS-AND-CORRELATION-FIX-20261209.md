> **Исторический анализ первого capture.** Его результаты относятся к `CELIKOM-A1-Diagnostics-1796846002273.txt`. Второй capture `CELIKOM-A1-Diagnostics-1796848891683.txt` разобран в [A1-329](A1-329-MAINLINE-1-SECOND-DIAGNOSTIC-CAPTURE-AND-BROAD-AUDIT-PLAN-20261209.md) и показывает неоднозначность Cipher correlation при нескольких DTO patch в 30-секундном окне. Для актуального состояния и следующего порядка работ использовать A1-329 и NEXT-CHAT.md.

# CELIKOM Android A1 — MAINLINE-1 diagnostic capture analysis and correlation fix

Дата: 9 декабря 2026  
Статус: **рабочий альбом подтверждён владельцем; диагностический TXT разобран; исправление счётчиков закоммичено; ARM13 CI успешно завершён; диагностическая APK выложена в неопубликованный draft release.**

## 1. Подтверждённое владельцем поведение

Устройство: HONOR 50 / Android 13, одна существующая установка и основной аккаунт.

Владелец сообщил, что подборка примерно из 10–20 песен работает: «Как в 2010-м», «Ау», «Метамфетамир» и остальные проверенные песни. Пауза/возобновление, перемотки, возврат назад и переключение композиций работают. Полный альбом повторно не тестировать.

**Основной тестовый трек для коротких диагностических проверок — «Как в 2010-м» (Восточный округ — Тотемы и Ямыч).** «Ау» тоже работает, но это не основной текущий трек.

### Отдельное отложенное наблюдение: обновление

Владелец один раз заметил такой сценарий:
- обновление скачалось и показало готовность / «Открыть»;
- после нажатия «Открыть» он запустил Яндекс Музыку и слушал песни;
- примерно через минуту приложение принудительно закрылось с сообщением, что для обновления Яндекс Музыка должна быть закрыта, хотя загрузка уже завершилась.

Это пока **одно наблюдение, не подтверждённый повторяющийся дефект**. Обновлятор сейчас не менять. На следующей APK владелец повторит тот же сценарий. Если проблема воспроизведётся второй раз — отдельно разбирать отложенный запуск/проверку установки. Если не повторится — оставить как единичный случай.

## 2. Полученный диагностический файл

Файл: `CELIKOM-A1-Diagnostics-1796846002273.txt`  
Полный объём: 2741 строка.

Маркер сборки: `MAINLINE_1_FILEINFO_CIPHER_CORRELATED_SESSION_20261209`.

Качество экспорта:
- main session: 955 событий;
- prefix: 32,735 bytes;
- tail: 59,934 bytes;
- total input: 92,669 bytes;
- session cap: 262,144 bytes;
- dropped bytes/events: 0;
- truncated events: 0;
- export write failures: 0;
- pre-context buffered: 117, missing: 0, pending: 0, filtered: 0.

Экспорт начала и конца сессии целый, середина не терялась. Passport process counters в конце отдельно помечены как `COUNTERS_NOT_OBSERVED`; не объединять их с main-process сессией без основания.

## 3. Что доказано по рабочей FileInfo/Cipher-цепочке

В сессии видно 7 поколений треков:
- 4 поколения получили Resolve `NOT_FOUND`, итоговый grant недоступен, DTO patch не применён;
- 3 поколения дошли до `DTO_PATCH APPLIED`;
- 2 из этих 3 имеют полную корреляцию до реального `AudioTrack.play()`;
- третье дошло до Cipher passthrough, но Codec/AudioTrack в этой корреляции не зафиксированы. Это неполная трасса, а не доказательство сбоя воспроизведения.

Две полные цепочки показывают последовательность:

`Track generation → Resolve APPROVED → signed grant validation → audio Range validation → FileInfoGrantCache → Response grant revalidation → DTO_PATCH APPLIED → CIPHER_MARKER_INIT → CIPHER_PASSTHROUGH → MediaCodec MPEG configure/start → AudioTrack.play`.

После запуска также записаны AudioTrack pause/flush/stop. Успешная цепочка подтверждена не только наличием хуков, но и фактическим запуском штатного аудиовыхода.

Четыре `NOT_FOUND` нельзя трактовать как четыре поломки: это отсутствие grant для соответствующих TrackId. Диагностика не содержит названий песен, поэтому сопоставить эти поколения с конкретными композициями нельзя. Ручной PASS владельца по всему альбому остаётся главным подтверждением пользовательского результата.

### Response boundary

- Retrofit Response constructor hook зарегистрирован и реально наблюдает ответы.
- Встречаются `BODY_CLASS_QU8` и `BODY_CLASS_MUSICBACKENDRESPONSE`, HTTP 2xx и FileInfo shape.
- `parseResponse` hook не зарегистрирован: `NO_MATCHING_METHOD`.
- Response body getter hook также не зарегистрирован: `NO_MATCHING_METHOD`.
- Несмотря на это, рабочие поколения получают grant, DTO patch и проходят Cipher/Codec/AudioTrack.

Вывод: наблюдаемая рабочая ветка использует Response constructor + request/TrackId context + grant cache/wait. Не нужно насильно искать или внедрять отсутствующий parseResponse/body getter hook ради самой подмены.

### Original source join

Для двух успешных поколений `ORIGINAL_SOURCE_JOIN` отмечен как `NOT_JOINED`, но FileInfo/Cipher-подмена всё равно дошла до AudioTrack. Этот join относится к старой source-first/Child→Factory ветке и не является обязательным условием подтверждённого MAINLINE-1 пути.

### UNBOUND и AAC

В логе есть обычные AAC Codec/AudioTrack события без недавнего CELIKOM Cipher. Они не относятся к альтернативному MPEG-потоку и сами по себе не означают ошибку подмены. Нельзя считать все UNBOUND-события неудачными воспроизведениями.

## 4. Почему старый UNBOUND-счётчик был неверно интерпретируем

В исходной диагностике:
`MAINLINE_CORRELATION_QUALITY;origin=COUNTERS;error=UNBOUND_7789_AMBIGUOUS_0_EVICTED_0`.

Это не 7789 неудачных воспроизведений. Старый счётчик смешивал:
- события без correlation ID;
- неудачные попытки связать Codec/AudioTrack/Cipher;
- повторные Cipher passthrough вызовы для объектов, которые не получили корреляцию.

Кроме того, счётчики не были явно ограничены одной диагностической сессией. Поэтому значение 7789 нельзя использовать как процент ошибок или число сломанных треков.

## 5. Исправление диагностики

Коммит: `1d5c645bb5ef68a93aef0a5d2bb014613862cb48`  
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

Изменения только в read-only диагностике:
- добавлен явный старт correlation session;
- статистика поколения теперь ограничена текущей сессией;
- разделены `UNBOUND_TRACE_EVENTS`, `UNBOUND_BINDING_ATTEMPTS`, `UNBOUND_CIPHER_INSTANCES`, `UNBOUND_CIPHER_PASSTHROUGH_CALLS`, `AMBIGUOUS`, `EVICTED`;
- повторные Cipher вызовы считаются отдельно от количества уникальных unbound Cipher objects;
- при сбросе session counters сохраняются активные object mappings, необходимые для Cipher→Codec→AudioTrack;
- добавлен `CALLBACK_METHODS TOTAL_x_NEW_y`, чтобы видеть, сколько MediaSession callback методов реально удалось установить.

Это не меняет grant, DTO patch, Cipher passthrough, decoder routing или AudioTrack. Аудиомеханизм не переписывался.

JVM tests: **PASS**, включая `FileInfoPlaybackCorrelationTest`, `DiagnosticSessionBufferTest` и pre-context diagnostic regression tests.

ARM13 workflow: [48395202497](https://github.com/manufact-test/nomusic/actions/runs/48395202497) — **SUCCESS**. Отдельно важно: 75-секундный verdict в CI — `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`, `host0_verified_same_runtime_playback=false`. Это подтверждает read-only native/Metrica launch/stability, но **не** акустическую подмену и не работу нового APK на HONOR 50. Новый APK собран как draft release, не опубликован:
- [Draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-f2d0acea51520e45efcd)
- [Скачать CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-f2d0acea51520e45efcd/CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk)
- SHA-256: `1926821f639e41758d5503fc006e03d5ab9bceaac8ce97e2c05deaad4ebafded`
- Размер: 71,856,108 bytes.

Сборка основана на аудиобазе MAINLINE-1 и добавляет только read-only диагностику. CI не доказывает акустический результат новой APK; его нужно коротко подтвердить на телефоне.

## 6. Карта архитектуры

| Класс | Статус | Решение |
|---|---|---|
| Owner signed Resolve / grant validation / Range | ACTIVE_REQUIRED | Не менять |
| FileInfoGrantCache / pending wait / response revalidation | ACTIVE_REQUIRED | Не менять без дефекта |
| Retrofit Response constructor / FileInfo DTO patch | ACTIVE_REQUIRED | Рабочая граница подтверждена |
| Cipher marker-key passthrough | ACTIVE_REQUIRED | Рабочая граница подтверждена |
| Штатный MediaCodec / AudioTrack | ACTIVE_REQUIRED | Оставить |
| FileInfoPlaybackCorrelation / DiagnosticSessionBuffer | OBSERVABILITY | Оставить, счётчики исправлены |
| MediaSession callback witness | OBSERVABILITY | Проверить новый callback count |
| NativePcmAlternateDecoder / PCM trial | LEGACY_CANDIDATE | В текущей сессии IDLE, output writes = 0; не удалять без call-site audit |
| NativeRendererStreamEvidence / Stage B | LEGACY_CANDIDATE | Наблюдатели ещё генерируют события; альтернативный renderer route не доказан |
| NativeEarlySourceLifecycleBridge / Child→Factory→DataSource | LEGACY_CANDIDATE | Source-first не подключён к успешной MAINLINE-1 цепочке; аудитировать отдельно |
| Native 170GPR observer | LEGACY_CANDIDATE | Hook attach есть, target/metadata/playback state нет, counters 0 |

**UNUSED_PROVEN: пока нет.** Массовое удаление старых модулей запрещено. Следующий этап — небольшие партии после точного call-site/test audit. Ноль runtime-событий сам по себе не доказывает мёртвый код.

## 7. Следующая проверка владельца после готовности APK

1. Установить APK только обновлением поверх существующей CELIKOM. Не удалять приложение, не очищать данные, не выходить из аккаунта, не создавать вторую копию Яндекс Музыки.
2. Повторить ровно тот же сценарий с обновлением: скачать → увидеть готовность/«Открыть» → открыть Яндекс Музыку → послушать около минуты. Отметить, появляется ли снова требование закрыть приложение для обновления.
3. Коротко проверить «Как в 2010-м»: воспроизведение → пауза → возобновление → одна перемотка. По желанию один Next и возврат назад.
4. Экспортировать один полный TXT и прислать его.

Не проходить альбом заново. Не добавлять новых сетевых сценариев (смена VPN, мобильная сеть, reconnect): сохранить ту же конфигурацию сети, на которой владелец уже подтвердил рабочий альбом. В автоматически собранном `README-RU.txt` draft release есть отдельное требование «VPN РФ включён»; оно расходится с прежним планом отложить сетевые проверки. Не менять сетевые условия молча — перед тестом ориентироваться на фактическую конфигурацию успешного альбомного PASS и отдельно согласовать это расхождение.

## 8. Правила продолжения

- MAINLINE-1 — единственная рабочая база.
- Не возвращаться к BETA и не строить новую архитектуру.
- Не менять рабочую FileInfo/Cipher цепочку без конкретного воспроизводимого дефекта.
- Не разбирать updater до повторного подтверждения проблемы.
- Не считать отсутствие correlation или обычный AAC путь доказательством отказа подмены.
- CI и APK provenance уже проверены: workflow SUCCESS, draft release создан, SHA-256 зафиксирован. Передать владельцу ссылку на APK; не утверждать, что акустическая проверка уже пройдена.
- После нового TXT сверить session counters и callback hook count; затем продолжить небольшую безопасную очистку legacy-кода.
