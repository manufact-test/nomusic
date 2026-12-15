# CELIKOM Android A1-405 — разбор диагностики владельца на HONOR 50

**Актуальность:** раздел 14 ниже описывает более позднюю combined owner diagnostic 1797261450254 и имеет преимущество для текущей работы. Разделы 1–13 относятся к более ранним диагностическим этапам.

Дата: 14.12.2026  
Статус: диагностический прогон выполнен; причина ложного сообщения об ошибке подтверждена исходным кодом; задержка привязки точного идентификатора измерена; исправление ещё не внесено; A1-405 NOT ACCEPTED.

## 1. Репозиторий и контрольные точки

- Репозиторий: manufact-test/nomusic.
- Рабочая ветка: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- Последний проверенный HEAD до этого документационного обновления: 20200b3ac684e038c3643d88edeca48e45ae8a33.
- Исходный код диагностической сборки: 1bc3b0a98cda6605593ce429b9496f0970a74243.
- Коммит диагностической трассировки: ddc35febdd2ec9c767dca37304200efa3f4c54b6.
- Исправление A1-404: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.
- Исходный коммит APK A1-404: 18b398f991f1c45063c3a344f60556b51e70ed81.
- Замороженная аудиобаза: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN / НЕ МЕНЯТЬ.
- Пакет: pro.celikom.yandex.nativeclonelab.
- Сертификат владельца SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Установка: только UPDATE_EXISTING поверх установленной CELIKOM.

## 2. Что сообщил владелец

1. «Моя волна» в целом работает правильно.
2. При очень быстром переключении собственных песен одна из последних песен иногда получает сообщение «Не удалось проверить… Повторите». При этом не всегда понятно, какая именно песня сейчас играет.
3. Иногда сообщение само сменяется на состояние «Версия песни CELIKOM ещё не загружена», иногда остаётся висеть. Медленное переключение на следующую песню обычно восстанавливает ситуацию.
4. При переходе «Моя волна» → первая собственная песня кнопки оставались заблокированными правильно, но статус сначала не мог определить песню. Через 2–3 секунды появлялось «Версия песни CELIKOM доступна для подмены».
5. При переключении между собственными песнями обычно всё хорошо.
6. После паузы и длительного ожидания переход к следующей песне иногда обновляет статус через 2–3 секунды, иногда состояние зависает неопределённым.
7. Кнопки в целом работают правильно. Один неправильный случай владелец заметил при быстром переключении. По наблюдению владельца, при неизвестном статусе кнопки обычно остаются заблокированными.

Это пользовательские наблюдения. Не считать каждый сценарий доказанным только по тексту диагностики: в текущей трассе нет названий песен, явной метки «Моя волна» и фактических значений обеих кнопок.

## 3. Полученный диагностический файл

- Имя: CELIKOM-A1-Diagnostics-1797248553951.txt.
- Размер: 411 288 байт.
- Строк: 2 928.
- SHA-256: 3a9dd1b1f86f9b58294c6052c7877acb7c634c6ea845251625085aca46528067.
- Файл полностью прочитан. Сам поток событий внутри файла сохранён не полностью: см. ограничение буфера ниже.
- Сырой диагностический TXT не добавлять в публичный репозиторий. Его хеш и результаты анализа сохранены здесь.

## 4. Основные счётчики

| Событие / этап | Результат |
|---|---:|
| CUSTOMER_CURRENT_SONG | 106: 95 EXACT_TRACK_ID, 10 UNKNOWN, 1 OBSERVER_READY |
| CUSTOMER_VERSION_STATUS | 11: 7 NONE, 4 APPROVED |
| PRESENCE_DECISION / SKIPPED | 20: 15 NO_EXACT_PUBLISHER_TRACK_ID, 5 NO_CURRENT_SNAPSHOT |
| PRESENCE_DECISION / CACHE_HIT | 14 |
| FILEINFO_CAPTURE | 8, все PREFETCH_UNPROVEN |
| FILEINFO_BIND / BOUND | 6, все CLAIM_CURRENT |
| FILEINFO_BIND / NO_MATCH | 97, все NO_UNIQUE_CANDIDATE |
| PRESENCE_REQUEST / STARTED | 12 |
| PRESENCE_CALLBACK / APPLIED | 11 |
| PRESENCE_CALLBACK / STALE_DROP | 2 |
| HTTP / COMPLETED | 13 |
| WEB_PAYLOAD | 28 |
| WEB_EVAL_CALLBACK / COMPLETED | 28 |

Важно: CUSTOMER_CURRENT_SONG с IDENTITY/EXACT_TRACK_ID не доказывает, что точный Publisher Track ID уже привязан к текущей ревизии. Это разные уровни идентичности. Отсутствие Publisher ID прямо видно по publisher_digest=NONE и причине NO_EXACT_PUBLISHER_TRACK_ID.

## 5. Где возникает задержка

Для нескольких ревизий трасса показывает промежуток между первым отказом начать проверку из-за отсутствующего Publisher Track ID и первой успешной привязкой:

| Ревизия | Задержка до первой привязки |
|---|---:|
| 17 | 1,552 мс |
| 18 | 371 мс |
| 19 | 440 мс |
| 20 | 5,198 мс |
| 21 | 237 мс |
| 22 | привязка в сохранённом фрагменте не появилась |
| 23 | 3,597 мс |

Это время между событиями трассы, а не точное время от физического начала воспроизведения. Тем не менее оно локализует ожидание: сначала нет точного Publisher Track ID, после его появления запускается проверка.

После запуска запроса сетевой путь быстрый:

- HTTP COMPLETED: 68–114 мс, медиана 81 мс.
- Ожидание рабочего потока: 0–4 мс.
- AUTH: 13 READY; отдельного долгого обновления авторизации в сохранённой трассе нет.
- MAIN_CALLBACK: задержка доставки 0–14 мс.
- WEB_UI_DISPATCH: 0–11 мс.
- WEB_EVAL_CALLBACK: 2–20 мс.
- MEDIASESSION_SNAPSHOT: публикация 0–93 мс, медиана 13 мс.

В выгрузке нет HTTP FAILED, PRESENCE_CALLBACK FAILED или CUSTOMER_VERSION_STATUS/PRESENCE_FAILURE. Поэтому сообщение «Повторите проверку» нельзя считать доказательством реальной ошибки сервера или сети. Трасса показывает, что проверка часто вообще не стартует до появления точного идентификатора.

## 6. Подтверждённый дефект отображения

В исходном коде найдена конкретная причина ложной надписи.

### 6.1. Путь отсутствующего идентификатора

В ExitCallsiteWitness.refreshCustomerSongStatus():

1. Если currentPublisherTrackIdForRevision() возвращает null, записывается PRESENCE_DECISION / SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID.
2. Текущий запрос инвалидируется.
3. Состояние версии устанавливается в unknown.
4. Функция завершается без сетевого запроса и без настоящей ошибки API.

### 6.2. Ошибочная подпись

В NativeCurrentSong.State.versionLabel():

- checking и реальные versionFailure имеют отдельные подписи;
- но если пользователь вошёл, статус unknown, versionFailure пустой и точного Publisher ID нет, выполнение доходит до общего запасного текста: «Не удалось проверить версию песни CELIKOM. Повторите проверку».

Таким образом, отсутствие идентификатора отображается как ошибка проверки. Это подтверждённый дефект, совпадающий с наблюдением владельца.

### 6.3. Кнопки

NativeCurrentSong.State.hasPublisherIdentity() проверяет наличие Publisher ID именно для текущей ревизии и ownerEpoch.

canSuggest() требует одновременно:
- точную Publisher identity;
- допустимую песню;
- активный вход;
- отсутствие выполняющейся проверки;
- статус none.

canUpload() дополнительно требует допустимую длительность.

Следовательно, при отсутствующем идентификаторе кнопки должны оставаться закрытыми. Не ослаблять эти условия ради исправления подписи или скорости.

## 7. Почему идентификатор появляется поздно

В ExitCallsiteWitness.rememberFileInfoRequestTrackId() запрос FileInfo сохраняется с prefetchProven=false. Это сделано намеренно: текущая точка перехвата не доказывает, что запрос является предварительной загрузкой следующей песни.

В NativeCurrentSong.PublisherFileInfoRevisionCorrelation:

- claimForNextMetadata() требует явное prefetchProven=true и дополнительно проверяет предыдущий Publisher ID, последовательности callback и текущую ревизию;
- claimForCurrentMetadata() допускает привязку только к точной текущей последовательности метаданных/ревизии либо к тому же уже известному Publisher ID.

В диагностике все 8 захватов FileInfo имеют PREFETCH_UNPROVEN; 6 запросов позднее привязались через CLAIM_CURRENT. Это согласуется с ожиданием до следующего точного текущего запроса.

Нельзя исправлять это глобальным включением prefetchProven=true, сравнением только по времени, порядку callback, названию или исполнителю. Следующий чат должен изучить фактическую точку вызова originalFileInfoApi и найти доказуемый признак предварительного запроса, если он существует. Если такого признака нет, сохранить строгую привязку и устранить ложное сообщение ожидания; не подменять доказательство догадкой.

## 8. Быстрое переключение и устаревшие ответы

Два ответа были отброшены с причиной REQUEST_SEQUENCE_CHANGED. Это ожидаемая защита от применения ответа старой песни к новой. В сохранённой трассе нет доказательства, что эти ответы перезаписали текущую песню.

Но для отдельных ревизий после отказа NO_EXACT_PUBLISHER_TRACK_ID новая проверка не стартовала до поздней привязки; для ревизии 22 в сохранённом фрагменте привязка не показана. Это согласуется с зависанием неизвестного статуса, но из-за потери части событий нельзя объявлять конкретную ревизию доказанным пользовательским зависанием.

Сценарий «пауза → долго ждать → следующая песня» отдельно не размечен в трассе. Текущая трасса не содержит playbackStatus и не позволяет точно сопоставить этот сценарий с ревизией.

## 9. Ограничение качества самой диагностики

В файле есть MAINLINE_DIAGNOSTIC_SESSION_GAP и MAINLINE_DIAGNOSTIC_SESSION_QUALITY:

- PREFIX_BYTES: 32 598.
- TAIL_BYTES: 229 081.
- TOTAL_INPUT_BYTES: 830 371.
- SESSION_CAP_BYTES: 262 144.
- TAIL_DROPPED_BYTES: 568 692.
- TAIL_DROPPED_EVENTS: 2 458.
- TRUNCATED_EVENTS: 0.
- TOTAL_EVENTS: 3 775.

Файл выгружен целиком, но внутренний буфер сохранил только ограниченные начало и конец потока. Нельзя называть эту сессию полностью сохранённой. В диагностической трассировке слишком много повторных MEDIASESSION_SNAPSHOT и FILEINFO_BIND/NO_MATCH.

Следующий чат должен сократить повторяющиеся события без потери значимых переходов: например, фиксировать первый отказ на ревизию и дальнейшие изменения результата, а не писать одинаковый NO_MATCH на каждом повторном callback. Не увеличивать лимит буфера автоматически. Сначала добиться нулевых потерь на реалистичном прогоне с 12+ переходами.

## 10. Вывод

Подтверждено:
1. Надпись «Повторите проверку» может появляться без ошибки API — из-за отсутствующего точного Publisher Track ID.
2. Главная измеренная задержка находится до запуска запроса, на этапе получения и привязки Publisher Track ID к текущей ревизии.
3. Сетевой запрос после привязки выполняется быстро.
4. Два устаревших ответа корректно отброшены.
5. Условия fail-closed для кнопок существуют и не должны ослабляться.
6. Диагностический буфер потерял 2 458 событий, поэтому полная последовательность 12+ переходов не доказана.

Не подтверждено:
- что сервер или сеть являются источником задержки;
- что устаревшие ответы изменяют состояние новой песни;
- что конкретный аудиопуть или MAINLINE-1 неисправен;
- что пауза сама по себе ломает определение песни;
- что все кнопки корректны во всех быстрых переходах: фактические булевы значения CTA в текущем файле не записаны.

## 11. Точное задание следующему чату

1. Проверить живой HEAD ветки и убедиться, что он является потомком 20200b3ac684e038c3643d88edeca48e45ae8a33. Кодовая база диагностической сборки — 1bc3b0a98cda6605593ce429b9496f0970a74243. Не начинать повторный аудит с нуля.
2. Исправить подпись состояния: отсутствие точного Publisher ID должно отображаться как ожидание определения песни, а не как ошибка сервера. Использовать отдельное состояние или безопасную проверку hasPublisherIdentity(). Реальные versionFailure должны по-прежнему показывать настоящие сообщения об ошибках.
3. Не менять canSuggest()/canUpload() и прочие условия fail-closed.
4. Изучить реальную точку вызова originalFileInfoApi. Найти точное доказательство предварительного запроса следующей песни, если оно существует. Не ослаблять claimForNextMetadata() и claimForCurrentMetadata() без такого доказательства.
5. Обеспечить, чтобы после появления точного Publisher ID проверка запускалась для самой последней текущей ревизии, а старые ответы не могли изменить её состояние.
6. Устранить зависание неизвестного статуса при быстром A→B→A и после паузы, не добавляя опрос по таймеру, второй источник песни или новый наблюдатель.
7. Сократить повторные диагностические события. Сохранить хеширование идентификаторов, SystemClock.elapsedRealtime(), ограниченный объём и отсутствие персональных данных. На тесте 12+ переходов — ноль потерянных событий.
8. Добавить и прогнать Java, Node, Python и статические регрессионные проверки.
9. После последнего изменения повторить полный набор: NativeCurrentSong, PublisherFileInfoRevisionCorrelation, фактический встроенный WebPanel, A1-392/A1-393/A1-396/A1-397, проверки экспорта и упаковки, полный x64 compile, парный ARM13 25/25 и отдельный ARM13 25/25.
10. Собрать одну подписанную APK для владельца: тот же пакет и сертификат, UPDATE_EXISTING, ровно один APK, проверенные ABI, происхождение исходников и SHA-256; скачать APK обратно и повторить проверку хеша. Создать только закрытый неопубликованный Draft.
11. Передать владельцу точную инструкцию проверки на HONOR 50. Не объявлять задачу принятой до реального PASS владельца.

## 12. Запреты

Не менять MAINLINE-1 и замороженную аудиобазу; Cipher, декодер, AudioTrack, источник/рендерер звука и объединение источников; Start/Stop/Restore; Passport/AccountManager и отдельную P0 системного окна; Firebase/NAV17; системные разрешения; сервер и оплату; идентичность пакета и подписи; посторонний интерфейс.

Не добавлять опрос по таймеру, новый наблюдатель, новый серверный запрос/адрес, разрешения, эвристики по времени/названию/исполнителю или второй источник текущей песни.

## 13. Состояние при передаче

Диагностическая APK A1-405 уже проверена владельцем. Исправление отображения и задержки ещё не реализовано. Финальной APK A1-405 нет. Приёмка OPEN / NOT ACCEPTED.


---

## 14. Новая диагностика после combined APK — 14.12.2026

### 12.1. Вложения и provenance

Получены:
- CELIKOM-A1-Diagnostics-1797261450254(1).txt;
- CELIKOM-A1-Diagnostics-1797261450254 (2).txt;
- photo_2026-12-14_18-22-44.jpg.

Два TXT — побайтовые дубликаты, SHA-256 совпадает:
`7a246d9f3c06a37c166001eef9dcacf6b6ee555f46c3b08a44940619ffa5b306`.

Размер 428,692 bytes, 3,314 строк. Сырой TXT не коммитить.

В файле есть:
- DIAGNOSTIC_BUILD = MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210;
- APP_INSTALL_WINDOW = INSTALLED_WITHIN_5_MIN.

Но нет проверяемой записи exact A1-405 source commit/versionCode. Контекст владельца указывает, что диагностика передана после combined APK, однако сам файл не доказывает provenance конкретной APK. Не утверждать обратное.

Скриншот показывает CELIKOM panel в режиме «Моя волна», нейтральный статус «Определяем песню для проверки версии CELIKOM…» и визуально выключенные CTA. Название трека/альбома и внутренние boolean CTA не видны.

### 12.2. Счётчики song-status

В файле:
- CUSTOMER_CURRENT_SONG: 271 — 260 EXACT_TRACK_ID, 10 UNKNOWN, 1 OBSERVER_READY. Эти события не означают, что Publisher Track ID уже привязан.
- CUSTOMER_VERSION_STATUS: 6 — 5 NONE, 1 APPROVED.
- CELIKOM_SONG_STATUS_TRACE: 376.
- MEDIASESSION_SNAPSHOT: 50 PUBLISHED.
- FILEINFO_CAPTURE: 13 CAPTURED, все PREFETCH_UNPROVEN / prefetch_proven=0.
- FILEINFO_BIND: 13 BOUND / CLAIM_CURRENT.
- FILEINFO_BIND: 40 NO_MATCH / NO_UNIQUE_CANDIDATE.
- PRESENCE_DECISION: 31 SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID; 5 SKIPPED / NO_CURRENT_SNAPSHOT; 2 CACHE_HIT / VERIFIED_15S_CACHE.
- PRESENCE_REQUEST: 18 STARTED.
- HTTP: 18 COMPLETED, 0–2 ms worker wait, AUTH READY 0–1 ms.
- HTTP duration: 69–156 ms, median 94 ms.
- MAIN_CALLBACK: 0–19 ms.
- PRESENCE_CALLBACK: 6 APPLIED, 12 STALE_DROP, все 12 с REQUEST_SEQUENCE_CHANGED.
- WEB_UI_DISPATCH: 0–8 ms.
- WEB_EVAL_CALLBACK: 1–16 ms.

В сохранённой трассе нет HTTP FAILED. Это не подтверждает, что вся сессия не имела ошибок: сессия неполная.

### 12.3. Последняя сохранённая revision

Последняя последовательность показывает:
- revision 49 имела Publisher digest;
- для неё один presence response был APPLIED, после чего были cache hits;
- ещё один запрос для revision 49 был завершён, но STALE_DROP / REQUEST_SEQUENCE_CHANGED после смены состояния;
- затем появилась revision 50 без Publisher digest;
- FILEINFO_BIND для revision 50 завершился NO_MATCH / NO_UNIQUE_CANDIDATE;
- PRESENCE_DECISION для revision 50 — SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID;
- WebPanel payload и JavaScript evaluation для revision 50 завершились за 2–3 ms.

Это указывает на отсутствие exact Publisher ID для последней сохранённой revision, а не на задержку WebView. Нельзя считать revision 49 и 50 одним и тем же треком: в TXT нет названий или ручных маркеров сценария.

### 12.4. Повторные запросы и stale responses

18 запросов дали 18 HTTP COMPLETED; 12 ответов были отброшены как устаревшие. Примеры повторных запросов на одной revision: 35, 37, 38 и 49. На части revision один ответ применён, другой устарел; в более позднем отрезке несколько последовательных revision имеют только stale drop.

Это не повод удалять request-sequence guard. Следующий этап должен выяснить:
1. почему создаются повторные presence requests на одной revision;
2. меняется ли request sequence без изменения Publisher identity;
3. после stale drop всегда ли существует новый request для самой последней revision;
4. если нового запроса нет, это вызвано отсутствующим Publisher ID или дефектом повторного запуска.

### 12.5. Album / My Wave source probes

В файле нет надёжного разделения событий album и My Wave. Скриншот относится только к My Wave.

A1_SOURCE_PROBE:
- TARGET_TRACK_REF_REUSE = UNDER_TWO_SUCCESSFUL_EPOCHS;
- TARGET_SOURCE_REF_REUSE = UNDER_TWO_SUCCESSFUL_EPOCHS;
- TARGET_ALBUM_REF_REUSE = UNDER_TWO_SUCCESSFUL_EPOCHS;
- CREATOR_TUPLE_UNRESOLVED;
- RENDERER_TUPLE_UNRESOLVED;
- CURRENT_CREATOR_SOURCE_JOIN = NOT_ATTEMPTED.

A1_SOURCE_BATCH:
- TARGET_2010 = NO_EXACT_TARGET_ID;
- CAPACITY = HISTORY_EVICTED;
- SOURCE_FIRST = NOT_CONNECTED;
- SEEK = NOT_VERIFIED.

AUDIO_STAGE_B_STATUS:
- CELIKOM_REPLACEMENT = NOT_CONNECTED.

Эти события не доказывают точную связь album reference → текущий track → Publisher Track ID. Не использовать album ID как track ID. AUDIO_STAGE_B и PCM события относятся к отдельному аудиоконтру, не к UI presence status.

### 12.6. Потери диагностического буфера

MAINLINE_DIAGNOSTIC_SESSION_QUALITY:
- TOTAL_INPUT_BYTES = 937,567;
- SESSION_CAP_BYTES = 262,144;
- PREFIX_BYTES = 32,754;
- TAIL_BYTES = 229,339;
- TAIL_DROPPED_BYTES = 675,474;
- TAIL_DROPPED_EVENTS = 3,305;
- TOTAL_EVENTS = 4,872;
- TRUNCATED_EVENTS = 0.

Дополнительно:
- LOG_TRIMMED = KEEP_LAST_32KB;
- DIAGNOSTIC_TRIM_BYTES = LAST_ROTATION_32830;
- DIAGNOSTIC_FILE_SNAPSHOT_BYTES = RETAINED_47796 / unread 0;
- DIAGNOSTIC_EXPORT_QUALITY = COUNTERS_NOT_OBSERVED.

Файл нельзя считать полной сессией. Не увеличивать буфер автоматически; сначала сократить повторные/шумные диагностические события без потери целевых song-status transitions. Не добавлять I/O в audio hot path.

### 12.7. Вывод

Подтверждено:
1. Для последней сохранённой revision 50 точный Publisher ID отсутствовал; проверка версии была пропущена штатно.
2. UI payload и JS evaluation завершались быстро.
3. HTTP requests, которые стартовали, все завершились; HTTP latency не является главным измеренным блокером.
4. 12 ответов отброшены как устаревшие; это безопасное поведение, которое нельзя убирать без доказательства.
5. Точный next-song prefetch в 13 FileInfo captures не доказан.
6. Album reference reuse не подтверждён двумя успешными эпохами.
7. Сессия потеряла 3,305 событий; сравнение album vs My Wave по этому файлу невозможно.

Не подтверждено:
- что revision 49 → 50 — один и тот же трек;
- что album source является причиной статуса;
- что сеть, auth или WebView тормозят отображение;
- что stale-drop сам по себе ошибочен;
- что текущий файл относится к конкретному build commit;
- что владелец выполнил отдельный полноценный album-only и My Wave-only прогон.


## 15. Последующий source-level вывод о повторных запросах — 14.12.2026

Найден конкретный воспроизводимый по коду путь к лишним HTTP-запросам. При `beginVersionStatus()` внутренний статус `none/pending/approved` сохраняется, пока `versionStatusRefreshing=true`; старый `refreshCustomerSongStatus()` считал запрос in-flight только если `versionStatus=="checking"`. Поэтому повторный вызов для той же revision/Publisher ID мог создать новый requestSequence, а более старый HTTP callback был правильно отброшен `REQUEST_SEQUENCE_CHANGED`.

Fix commit: `e240dec52d8faa91f814de5f1867c2864708efaa`. In-flight guard теперь использует `versionStatusRefreshing`; исходные identity и stale guards оставлены. Java regression и Python source contract: CI #49334708633 SUCCESS. Owner combined build: run #49334940174, source `90477d2f2942eb0aab2238f88ce3eefbc4e86cbc` (результат проверить отдельно).

Важно: причина **некоторых потенциальных дублирующих запросов** доказана кодом, но нельзя по неполному owner TXT утверждать, что она объясняет все 12 stale drops. Непривязанный ранний Publisher ID при `prefetchProven=false` остаётся отдельной нерешённой проблемой. Нет безопасной доказанной эвристики для альбома/«Моей волны». Объём буфера не увеличен, raw IDs не сохранялись.

## ТРЕТИЙ HONOR50 owner TXT — P0, 14.12.2026 (приоритет перед старым выводом)

Owner TXT `CELIKOM-A1-Diagnostics-1797270527092.txt` SHA256 `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`, 304972 bytes, 2464 lines. 16 MediaSession revisions; four original FileInfo captures and four successful binds (rev2/4/8/10); last six rev11–16 have **zero** FileInfo capture, bind or presence HTTP. On rev16 `OWNER_EXPORT_SNAPSHOT=WAITING`, publisher ID absent after 11569 ms. Rev4 bound only after 9003 ms. Seven HTTP calls completed; three callbacks APPLIED, four correctly STALE_DROP. Repeated MediaSession digest with different Publisher IDs (rev2/8): do not alias these namespaces. Owner reports 4–5 own songs in My Wave stuck successively, while other songs found their status. No owner acceptance; exact per-song name not in TXT. No runtime patch in this documentation handoff. **Full primary evidence:** `docs/android/A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md`; **implementation spec** `docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md`; **ready first message** `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-POST-1797270527092-20261214.md`. Work same already combined branch, new source proof first; no re-merge, no early status without certified exact Publisher Track ID; frozen audio and account P0 untouched.


## 21. Новая owner runtime-регрессия после combined APK — 15.12.2026

**Статус: P0 / REGRESSION CONFIRMED / NOT ACCEPTED.** Владелец сообщил, что после последней combined APK не находится ни одна песня, My Wave не работает, а в «Наших песнях» исчезла подмена оригинального аудио.

Источник: owner TXT «Вставленный текст(20261215-074234).txt». Доступная выгрузка bounded prefix/tail; raw TXT не коммитить. В самом TXT нет проверяемых A1-405 source commit/versionCode/APK SHA, поэтому не считать его самостоятельным доказательством build provenance.

### Runtime counters

- MEDIAITEM_SESSION_PRODUCER / OBSERVER_READY: hook зарегистрирован, но это не доказывает фактическую передачу MediaItem.
- FILEINFO_CAPTURE / CAPTURED: 5.
- FILEINFO_REQUEST / TRACK_ID_CAPTURED: 5.
- FILEINFO_MEDIAITEM_FRAME / NO_EXACT_CALL_FRAME: 5 из 5.
- FILEINFO_BIND / NO_MATCH / NO_UNIQUE_CURRENT_REVISION_CANDIDATE: 38.
- FILEINFO_BIND / PENDING / STRICT_JOIN_UNAVAILABLE: 4.
- FILEINFO_BIND / PENDING / STRICT_JOIN_STALE: 36.
- PRESENCE_DECISION / SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID: 7; ещё 2 пропуска NO_CURRENT_SNAPSHOT.
- Последний OWNER_EXPORT_SNAPSHOT: revision 4, WAITING, NO_EXACT_PUBLISHER_TRACK_ID, duration 18459 ms.
- AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD: 5; export summary — NOT_REGISTERED.
- AUDIO_FCK_RESPONSE_TRACK / REQUEST_TRACKID_UNSEEN: 10.
- AUDIO_FCK_RESPONSE_JOIN / RESPONSE_NOT_ELIGIBLE: 10.
- AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE / ORIGINAL_NON_OF6_RETURN: 8.
- AUDIO_CHROMA120_MODE0_STAGED_COUPLING / DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING observed.
- В агрегатах есть OWNER_RESOLVE_APPROVED, OWNER_SIGNED_GRANT_VALID и OWNER_AUDIO_RANGE_VALID со значением FEW. Не объявлять backend/grant pipeline полностью мёртвым; эти счётчики не доказывают, что конкретный current source прошёл identity join и был подменён.

### Source-level root cause A — producer frame живёт только в ThreadLocal

В runtime commit 7b4d37a3a23fc06133042afe3b44106c7ace2680 ExitCallsiteWitness.java хранит mediaItemProducerCallStack в ThreadLocal<ArrayDeque<MediaItemProducerCallFrame>>. installMediaItemSessionProducerWitness() помещает frame только вокруг chain.proceed() и удаляет его в finally. Позднее rememberFileInfoRequestTrackId() пытается получить frame через currentMediaItemProducerCallFrame(). После возврата producer method или на другом потоке frame уже недоступен. Все пять реальных FileInfo requests получили NO_EXACT_CALL_FRAME.

Это означает, что source предполагал синхронное producer → FileInfo call-stack продолжение, которого реальный async runtime не предоставляет. ThreadLocal не является persistent cross-thread identity handoff. Не удалять exact witness gate; исправить передачу identity через доказанный source-level async edge.

### Source-level root cause B — exact Call → Response hook не находит runtime method

После сохранения exact Call instance matchingParseResponseMethodsForInstance() не находит parseResponse method. В результате exact Request не прикрепляется к Response; все десять наблюдавшихся response events получают REQUEST_TRACKID_UNSEEN / RESPONSE_NOT_ELIGIBLE. Найти фактический concrete Call/delegate/Response boundary и сохранить Request → Call → Response identity; не сопоставлять по URL, ID, времени или порядку.

### Audio replacement

В TXT есть ORIGINAL_NON_OF6_RETURN и DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING. Это согласуется с жалобой владельца, но не доказывает, что только один blocker объясняет всю подмену. Следующий чат обязан разделить producer identity, FileInfo response association и Stage B current-source selection, затем проверить реальную audible replacement на HONOR 50.

### Test gap

PublisherFileInfoRevisionJoinTest вручную прикрепляет MediaItem через attachMediaItemWitness() к synthetic Request. Он тестирует join при наличии witness, но не реальную async передачу после producer return. Нужен integration regression test: producer returns/ThreadLocal clears → delayed FileInfo invocation, в том числе с другого executor/thread → exact identity handoff или fail-closed. Отдельно проверить exact Call → Response association и method-not-found.

### Решение

Последняя combined APK — подтверждённая runtime-регрессия, не candidate for acceptance. Не просить владельца повторно ставить её или делать новый diagnostic-only APK. Исправить две exact identity chains и Stage B, пройти полный CI, получить новое явное разрешение на одну следующую combined APK и только затем провести owner retest на единственном HONOR 50.