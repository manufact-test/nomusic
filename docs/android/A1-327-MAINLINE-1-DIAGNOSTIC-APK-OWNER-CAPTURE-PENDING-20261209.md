> **Историческая передача, superseded 9 декабря 2026.** Диагностический TXT уже получен и разобран; актуальные результаты, исправление счётчиков и дальнейшие действия находятся в [A1-328](A1-328-MAINLINE-1-DIAGNOSTIC-CAPTURE-ANALYSIS-AND-CORRELATION-FIX-20261209.md) и [NEXT-CHAT.md](NEXT-CHAT.md). Не ждать повторно этот TXT.

# CELIKOM Android A1 — MAINLINE-1 diagnostic APK delivered; owner capture pending

Дата: 9 декабря 2026  
Статус продукта: **MAINLINE-1 — рабочая версия подтверждена владельцем на альбоме; новая диагностическая APK собрана, owner capture ожидается.**

## 1. Контекст: рабочий звук уже подтверждён

На одной существующей установке HONOR 50 / Android 13 владелец вручную проверил подборку примерно из 10–20 композиций. Подтверждены:
- «Как в 2010-м» — Восточный округ, Тотемы и Ямыч (текущий основной тестовый трек);
- «Ау» (тоже работает, но это не основной текущий тест);
- «Метамфетамир» и остальные песни подборки;
- пауза/возобновление, перемотки, возврат назад и переключение композиций;
- заметных лагов не наблюдалось.

Это уже выполненный owner-reported manual PASS. Не просить повторно проходить весь альбом. Следующая короткая сессия нужна только для проверки новой диагностики и отсутствия регрессии после установки диагностической APK.

## 2. База и checkpoints

Repository: \`manufact-test/nomusic\`  
Branch: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`

- Owner-accepted audio implementation checkpoint: \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`.
- Current diagnostic source/build HEAD: \`61019004506716e74469cb9c2e142c336b3461a3\`.
- Первая рабочая APK исторически называлась BETA120; её SHA-256 \`027deeeecadfec8fdc843741ff782cf5ffb0aac3862e166e38744c951536224c\` и подпись остаются неизменными. Не переименовывать исторический артефакт.
- Все предыдущие BETA — история экспериментов. Текущая продуктовая линия — MAINLINE-1.

## 3. Новая диагностическая APK — готова

<badge>CI SUCCESS</badge>

- Workflow: [48386479452 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48386479452).
- Оба job завершились успешно: \`jvm-issuer-proxy-contract\`, \`actual-2025-own-lspatch2-disposable-native-arm13\`.
- APK filename: \`CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk\`.
- Размер: 71,856,108 bytes.
- SHA-256: \`c6413b38abb86b946911bb9381e41c0bf162cf60399375968cec104fd1f75178\`.
- Source/build commit: \`61019004506716e74469cb9c2e142c336b3461a3\`.
- Existing signer SHA-256: \`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf\`, совпадает с установленным сертификатом.
- APK собрана в режиме \`UPDATE_EXISTING\`; fresh install не разрешался.
- Private draft release: [untagged-8025ade907f1600e9efe](https://github.com/manufact-test/nomusic/releases/tag/untagged-8025ade907f1600e9efe).
- [Прямая ссылка на APK](https://github.com/manufact-test/nomusic/releases/download/untagged-8025ade907f1600e9efe/CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk).

Release содержит также \`README-RU.txt\`, \`BUILD-PROVENANCE.json\` и \`SHA256SUMS.txt\`. Release остаётся private DRAFT, не опубликован.

**Важная граница CI:** сборка и проверки прошли, signer/provenance подтверждены, disposable ARM13 clone прошёл launch/lifecycle gates. В CI явно указано \`owner_phone_touched=false\`, \`audio_or_account_tested=false\`, \`acoustic_product_proven=false\`. То есть новая APK ещё не проверена владельцем на HONOR 50; именно для этого ожидается один короткий capture.

## 4. Что вошло в диагностические изменения

Основные изменённые/добавленные файлы:
- \`FileInfoPlaybackCorrelation.java\` — новая безопасная корреляция FileInfo/Cipher/Codec/AudioTrack.
- \`DiagnosticSessionBuffer.java\` — новый ограниченный in-memory буфер с сохранением начала и хвоста сессии.
- \`ExitCallsiteWitness.java\` — wiring корреляции, события playback controls и новый экспорт.
- \`NativeOwnerControlPlane.java\` — корреляционные события на prefetch/Resolve/cache границе.
- JVM тесты: \`FileInfoPlaybackCorrelationTest.java\`, \`DiagnosticSessionBufferTest.java\`.
- CI regression tests и owner README обновлены под MAINLINE-1.

### 4.1. Correlation

- Эфемерный ID поколения создаётся для точного TrackId; наружу в диагностике уходит случайный 16-символьный correlation token.
- Сырой TrackId не записывается; SHA-256 digest хранится только в памяти для сопоставления.
- Хранится не более 64 недавних записей.
- Наблюдаемые этапы включают Track generation, FileInfo/Resolve/grant/cache, DTO patch, Cipher marker init/pass-through, MediaCodec configure/start/flush и AudioTrack play/pause/flush/stop/release.
- MediaSession callback witness записывает PLAY, PAUSE, STOP, NEXT, PREVIOUS, SEEK, fast-forward/rewind, queue item и play-from-* события. Оригинальный callback выполняется как прежде; наблюдатель не подменяет управление.
- Object joins используют уникального недавнего кандидата. Если связь неоднозначна, сохраняется UNBOUND/AMBIGUOUS, а не угадывается.

### 4.2. Bounded diagnostic session

- Main playback process использует in-memory session buffer с cap 256 KiB.
- Удерживается начало до 32 KiB и последний хвост до 224 KiB.
- Если середина переполняет лимит, старые tail events удаляются, но в экспорт добавляется явный GAP с количеством потерянных bytes/events.
- Строка ограничена 4 KiB; экспорт добавляет session quality counters: prefix/tail sizes, dropped bytes/events, truncated events, total events/input bytes.
- В playback append нет файлового экспорта/ротации; файл создаётся только при явном экспорте диагностики.
- Pre-context buffer counters также выводятся в export summary. Passport process остаётся отдельной областью логирования; не считать автоматически все process logs одной сессией.

### 4.3. Что не менялось по смыслу

- Не меняли серверный signed grant contract и аккаунт владельца.
- Не меняли предназначение FileInfo DTO patch и Cipher marker-key passthrough.
- Не вводили альтернативную PCM/Renderer/SampleStream подмену.
- Не следует трактовать наличие новых диагностических hook-ов как доказательство новой акустической проверки. Только владелец подтвердит новую APK на телефоне.

## 5. Текущая короткая owner-проверка

Устройство: существующая установка HONOR 50 / Android 13, основной аккаунт.

**Основной трек: «Как в 2010-м» — Восточный округ, Тотемы и Ямыч.**  
«Ау» также рабочая, но не путать её с основным треком текущего capture.

1. Скачать APK по прямой ссылке выше.
2. Установить обновлением поверх существующей CELIKOM. Не uninstall, не clear data, не sign out, не ставить вторую Яндекс Музыку.
3. Запустить «Как в 2010-м», дать воспроизведению немного поработать.
4. Выполнить паузу → возобновление и одну перемотку.
5. Если удобно, один Next на соседний трек и обратно. Это необязательное действие; весь альбом не повторять.
6. Штатно экспортировать диагностику CELIKOM и прислать полный TXT.

### VPN / сеть

**Для текущей диагностической сессии VPN не требуется.** Не просить включать российский VPN и не менять специально мобильную сеть, VPN, регион или подключение. Эта сессия проверяет корреляцию аудио-цепочки и control events, а не сетевые сценарии.

VPN/reconnect, мобильный интернет, смена сети и другие сетевые условия — отдельный будущий этап после разбора текущего TXT и стабилизации диагностики.

## 6. Как анализировать TXT

Проверить:
- build marker \`MAINLINE_1_FILEINFO_CIPHER_CORRELATED_SESSION_20261209\`;
- \`MAINLINE_PLAYBACK_TRACE\`, \`MAINLINE_PLAYBACK_CORRELATION\`, \`MAINLINE_CORRELATION_QUALITY\`;
- \`MAINLINE_DIAGNOSTIC_SESSION\`, \`MAINLINE_DIAGNOSTIC_SESSION_GAP\`, \`MAINLINE_DIAGNOSTIC_SESSION_QUALITY\`;
- \`PLAYER_CONTROL\` с PLAY/PAUSE/SEEK/NEXT/PREVIOUS;
- связь по одному corr token: Track generation → Resolve/grant/cache → Response/DTO patch → Cipher → Codec → AudioTrack;
- dropped/unbound/ambiguous counters и различия main/Passport process.

Не считать UNBOUND/AMBIGUOUS доказательством отказа звука. Не связывать события только по близким timestamps, если correlation class пометила join неоднозначным. Не делать вывод, что трек не подменился, только по отсутствию одного наблюдателя: сопоставить с ручным подтверждением владельца.

Если звук на телефоне продолжает работать, а correlation join не получился, исправлять диагностику, а не менять рабочий FileInfo/Cipher path.

## 7. Что делать после диагностики

1. Подтвердить реальную цепочку и качество session export.
2. Составить карту кода: \`ACTIVE_REQUIRED / ACTIVE_SUPPORT / OBSERVABILITY / LEGACY_CANDIDATE / UNUSED_PROVEN\`.
3. Разобрать старые PCM, Native Renderer/SampleStream и Child→Factory→DataSource эксперименты по call sites, регистрациям, тестам и runtime evidence.
4. Удалять только доказанно неиспользуемое, маленькими отдельными партиями с JVM/ARM13 CI.
5. Не удалять код из-за нулевого счётчика; не делать массовый рефакторинг.
6. Owner smoke test нужен только если cleanup реально затрагивает рабочий playback path.
7. После аудио-стабилизации — вернуться к существующей админке CELIKOM, 3-дневному trial, entitlement, оплате и управлению доступом. Это не текущий шаг.

## 8. Инструкции следующему чату

Прочитать этот документ, затем NEXT-CHAT.md, A1-326 и A1-325. Владелец уже скачивает/тестирует APK и пришлёт TXT. **Не начинать новый эксперимент и не пересобирать APK заранее. Дождаться файла и сначала полностью разобрать его.**

Владелец разрешил сразу проводить аудит, расширять read-only диагностику и безопасно удалять доказанно ненужное. Не переспрашивать разрешение на каждый шаг. Но до диагностики не трогать рабочую аудио-архитектуру.
