# CELIKOM Android A1 — MAINLINE-1 / NEXT CHAT

**Актуально: 9 декабря 2026. MAINLINE-1 работает на HONOR 50; новая диагностическая APK собрана и выдана владельцу. Сейчас ждём один короткий TXT capture.**

Не начинай с нуля. Не пересобирай APK до анализа диагностики, которую владелец пришлёт в этот чат.

## Прочитать обязательно

1. [A1-327 — MAINLINE-1 diagnostic APK delivered / owner capture pending](A1-327-MAINLINE-1-DIAGNOSTIC-APK-OWNER-CAPTURE-PENDING-20261209.md) — главный актуальный handoff.
2. [A1-326 — подтверждение альбома, архитектура и план диагностики/очистки](A1-326-OWNER-ALBUM-PASS-DIAGNOSTICS-AND-CODE-CLEANUP-HANDOFF-20261209.md) — исходный контекст, теперь дополнен и superseded по текущему статусу.
3. [A1-325 — первая рабочая версия MAINLINE-1](A1-325-FIRST-WORKING-VERSION-ACCEPTANCE-AND-STABILIZATION-PLAN-20261209.md).
4. [Инструкция владельцу](../../android/native-yandex-hooklab/device-host0-trial/README-RU.txt).

## Репозиторий и состояние

- Repository: \`manufact-test/nomusic\`
- Working branch: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`
- Current source/build HEAD: \`61019004506716e74469cb9c2e142c336b3461a3\`
- Принятая владельцем рабочая аудио-база: \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`.
- Первоначальная рабочая APK исторически называлась BETA120; её исходный SHA и подпись не менять: \`027deeeecadfec8fdc843741ff782cf5ffb0aac3862e166e38744c951536224c\`.
- Все прежние BETA — история экспериментов. Текущая линия — только MAINLINE-1.

## Новая диагностическая APK уже собрана

- CI: [48386479452 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48386479452)
- APK: \`CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk\`
- Размер: 71,856,108 bytes.
- SHA-256: \`c6413b38abb86b946911bb9381e41c0bf162cf60399375968cec104fd1f75178\`.
- Source/build commit: \`61019004506716e74469cb9c2e142c336b3461a3\`.
- Сертификат подписи совпадает с установленным: \`048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf\`.
- Private draft release: [MAINLINE-1 diagnostic APK](https://github.com/manufact-test/nomusic/releases/tag/untagged-8025ade907f1600e9efe).
- [Прямая загрузка APK](https://github.com/manufact-test/nomusic/releases/download/untagged-8025ade907f1600e9efe/CELIKOM-A1-MAINLINE-1-DIAGNOSTIC-HONOR50-20261209.apk).

Release остаётся DRAFT/private, не опубликован. CI прошёл JVM и ARM13 gates. Это подтверждает сборку, подпись, упаковку и тестовый запуск в disposable ARM13 environment, но **не** является акустическим тестом новой APK на телефоне владельца. В CI явно зафиксировано \`owner_phone_touched=false\`, \`audio_or_account_tested=false\`.

## Что делает диагностическая сборка

- Добавлен \`FileInfoPlaybackCorrelation\`: эфемерный correlation ID на поколение трека, ограниченный набор последних связей, SHA-256 digest TrackId только в памяти; raw TrackId не записывается в trace.
- Связь наблюдается по цепочке FileInfo/DTO patch → Cipher marker init/pass-through → MediaCodec configure/start/flush → AudioTrack play/pause/flush/stop/release.
- Добавлен read-only MediaSession callback witness для PLAY/PAUSE/STOP/NEXT/PREVIOUS/SEEK и других transport callbacks. Событие фиксируется до исходного callback; оригинальный callback выполняется без изменения.
- Неоднозначные object joins остаются UNBOUND/AMBIGUOUS; нельзя насильно связывать их по времени или угадывать соответствие.
- Добавлен \`DiagnosticSessionBuffer\`: до 256 KiB в памяти, первые 32 KiB + последние 224 KiB, явная запись о потерянной средней части и quality counters. Файловый экспорт выполняется отдельно по команде пользователя.
- Новая диагностика не должна менять FileInfo/Cipher grant-контракт, DTO replacement, аудиобайты, decoder routing или AudioTrack. Не переписывать рабочий механизм.
- Main playback process использует новый session buffer. Pre-context counters остаются в export summary; отдельный Passport process не следует автоматически считать частью той же main-process сессии.

Ключевые маркеры для анализа TXT:
- \`MAINLINE_1_FILEINFO_CIPHER_CORRELATED_SESSION_20261209\`
- \`MAINLINE_PLAYBACK_TRACE\`
- \`MAINLINE_PLAYBACK_CORRELATION\`
- \`MAINLINE_CORRELATION_QUALITY\`
- \`MAINLINE_DIAGNOSTIC_SESSION\`
- \`MAINLINE_DIAGNOSTIC_SESSION_GAP\`
- \`MAINLINE_DIAGNOSTIC_SESSION_QUALITY\`
- \`PLAYER_CONTROL\`

## Что владелец должен сделать сейчас

Устройство: одна существующая установка HONOR 50 / Android 13, основной аккаунт.

**Основной тестовый трек — «Как в 2010-м» (Восточный округ — Тотемы и Ямыч).** «Ау» тоже подтверждена владельцем как рабочая, но не путать её с текущим основным тестовым треком.

1. Скачать APK по прямой ссылке выше.
2. Установить только обновлением поверх существующей CELIKOM. Не удалять приложение, не очищать данные, не выходить из аккаунта, не создавать вторую установку Яндекс Музыки.
3. Запустить основной тестовый трек «Как в 2010-м», дать ему немного проиграть.
4. Сделать паузу → возобновление и одну перемотку. Если удобно — один переход Next на соседний трек и обратно; это не обязательный повтор всего альбома.
5. Экспортировать диагностику штатной кнопкой CELIKOM и прислать полный TXT в чат.

**VPN не требуется для этой диагностической сессии.** Не переключать специально VPN, мобильный интернет, сети или региональные условия. Сетевые/VPN/reconnect сценарии — отдельный будущий этап после проверки аудиотрассы. Не просить владельца проходить весь альбом заново: ручной PASS 10–20 песен уже подтверждён.

## Что делать следующему чату после получения TXT

1. Сначала подтвердить build marker, целостность session export, начало/конец и quality/gap counters.
2. Построить реальную последовательность по corr ID: Track generation → Resolve/grant/cache → FileInfo Response/DTO patch → Cipher → Codec → AudioTrack.
3. Проверить PLAYER_CONTROL события и соответствие pause/resume/seek/next/previous поколениям аудио. Не делать выводов по одной временной близости.
4. Отдельно разобрать UNBOUND/AMBIGUOUS и pre-context/Passport process counters; отсутствие корреляции не означает отсутствие звука.
5. Сопоставить трассу с уже подтверждённым владельцем рабочим поведением. Если звук работает, а конкретный join неоднозначен — улучшать наблюдатель, не менять playback.
6. После отчёта составить классификацию узлов: ACTIVE_REQUIRED / ACTIVE_SUPPORT / OBSERVABILITY / LEGACY_CANDIDATE / UNUSED_PROVEN.
7. Только затем удалять доказанно неиспользуемое небольшими партиями с CI. Не удалять PCM/Renderer/SampleStream/Child→Factory→DataSource по нулевым счётчикам.
8. Не выпускать новую APK до анализа текущей диагностики, если только TXT не выявит конкретную регрессию/дефект, требующий исправления.

## Неприкосновенные правила

- MAINLINE-1 — единственная рабочая база.
- Не возвращаться к BETA и не начинать новую архитектуру.
- Не переписывать рабочие FileInfo/Cipher/Grant/DTO узлы без конкретного воспроизводимого дефекта.
- Не менять аккаунт, авторизацию, серверный grant-контракт и данные приложения.
- Не просить повторить уже пройденный альбом.
- Не требовать VPN на текущем шаге.
- Не объявлять новую диагностическую APK акустически подтверждённой до короткого owner capture.
- Владелец уже разрешил аудит, read-only диагностику и доказанную очистку; не запрашивать согласование каждого безопасного шага заново.

**Текущий статус: APK выдана, владелец скачивает/тестирует. Следующий чат должен прочитать документы и ждать TXT, не начинать новый эксперимент.**
