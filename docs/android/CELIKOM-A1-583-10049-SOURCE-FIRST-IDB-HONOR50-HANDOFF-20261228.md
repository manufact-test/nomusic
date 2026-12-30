> **RUNTIME FAILED / A1-583 100.49:** 28.12.2026 HONOR 50 действительно показал нестабильность ID-B и бесконечный `Проверяем статус…`, хотя старый source-only CI был зелёным. Доказанная причина: status-only join никогда не получал обязательный `publisherTrackId`; 53 GET пропущены. **100.49 не считать исправленной.** См. [A1-584 / 100.50 corrective handoff](CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md), новый APK только приватный; runtime 100.50 пока PENDING.

# CELIKOM — A1-583 / Android 100.49 / 24025677 — ПРИВАТНАЯ APK ГОТОВА, HONOR 50 RUNTIME PENDING

Дата: 28.12.2026. Репозиторий `manufact-test/nomusic`, ветка `main`.

**Основное ТЗ:** [A1-583 / полный forensic анализ и техническое задание](CELIKOM-A1-583-10048-RUNTIME-FORENSICS-AND-IDB-STABILITY-TZ-20261228.md). Этот документ — итог реализации, проверок и сборки, не замена полному ТЗ.

## Подтверждённая сборка
- Приватная owner-signed CELIKOM **100.49 / versionCode `24025677`**, только **UPDATE_EXISTING поверх установленной 100.48 / 24025676** на HONOR 50; не удалять приложение и не очищать данные.
- **Точный source APK commit:** `192d40521347fd55d9a5c38e8c907ca3fd6f8abd`. [Owner-only Actions 52256950465 — ОБА JOB SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256950465). Приватный artifact ID **18035200719**, имя `celikom-a1-497-24025677-update-center-owner-test-private`; в нём ровно один APK.
- APK внутри artifact: `CELIKOM-A1-497-24025677-UPDATE-CENTER-OWNER-CANDIDATE.apk`. Владельцу выдан отдельно один прямой APK `CELIKOM-A1-583-10049-UPDATE_EXISTING.apk`, **72 646 694 байта**, **SHA-256 `ca098e95987b4516dfaabb812d7e7656ddb7bdbed84b325cc682ca475e0a4cf2`**. SHA совпал с `SHA256SUMS.txt` и `BUILD-PROVENANCE.json` после извлечения реального файла.
- Package `pro.celikom.yandex.nativeclonelab`; сертификат owner SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, самостоятельно извлечён из signing blocks APK v2 и v3, **совпадает с установленной 100.48**. `first_install_authorized=false`, `product_release=false`, `install_mode=UPDATE_EXISTING`.
- **Public Stable по-прежнему 100.31 / 24025659; OTA, Floki, сайт, API, backend, админка, Windows, Chrome не тронуты.**
- **HONOR 50 runtime / VPN / звук НЕ ПРОВЕРЕНЫ** (`native_runtime_tested=false`, `audio_tested=false`). CI и подпись подтверждают целостность APK, но не стабильность ID-B на реальном устройстве.

## Причина ошибки 100.48
TXT `CELIKOM-A1-Diagnostics-1798444287129.txt`: 84 `NO_EXACT_IDB_PROOF`, 84 `GET=SKIPPED/CURRENT_IDB_NULL`. Событие exact ID-B следующей песни приходит до перехода текущей MediaSession: «Бикса» при «Силиконе», «ВАТА» при «Биксе». Старый status-only latch фиксировал неверную ревизию, а `observe(null)` мог стереть ранее проверенный статус.

## Изменения 100.49 — только статусный read-only ID-B
1. `NativeIdBStatusReadLatch.java` — exact original Source/selected MediaItem/producer/setter/owner proof записывается **до** MediaSession, не привязывая следующую песню к старой revision. Держатся максимум три source generation; самостоятельный publisher-ID текущей MediaSession должен совпасть по точному ID и owner/revision с уже доказанным Source. Без этого **GET не отправлять**, никаких title/artist, MediaSession ID, fuzzy match или догадок. При смене настоящего Source, account, owner или конфликте fail-closed. Добавлена privacy-safe история 30 переходов `A1_583_IDB_SOURCE_TRANSITIONS` без сырых ID.
2. `ExitCallsiteWitness.java` — узкий A1-583 статусный capture → delayed Session join, повторное подтверждение live Source перед GET, Source continuity **только для сохранения ранее проверенного статуса**, не для новых POST/Upload. Запрещённый поздний MediaItem recapture не используется.
3. `NativeTrackContributionPresence.java` — проверенные `none/pending/reviewed` не сбрасываются на кратком сетевом сбое и подтверждённом том же Source; при настоящей смене трека/аккаунта старый статус не переходит; stale response и потерянные GET callbacks ограждены generation/sequence, проверка ограничена 20-секундным timeout.
4. `NativeCelikomBackgroundPresence.java` — event-driven wake при новом exact Source, ограниченные retries 1/2/4/8 с и существующий 15-секундный poll, `STATUS_RETAINED_TEMPORARY_GAP`, раздельные GET START/RESPONSE/STALE_DROP. HTTP 429/offline не превращаются в серверный NONE, а malformed payload не принимается.

**Не изменяли:** ID-A, `NativeCurrentSong`, `NativeWindowSongPresence`, ID-A action gates, Golden audio, ExoPlayer/Source/DataSource/PCM/FileInfo, original audio replacement, защищённые правила A1-512/A1-513/A1-562/A1-571 для POST/Upload, server/API и опубликованные приложения.

## Пройденные проверки
- [A1-563 source-only/JVM/JS/Android protected scope — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52255957227).
- [A1-562 independent source/JVM/Golden-scope — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256669224).
- [Owner APK 52256950465 — validate-private-target-generators SUCCESS; build-and-deliver SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52256950465), включая упаковку, signer, update-only и проверки `SHA256SUMS`.
- Новый JVM regression coverage: первая песня и Source→Session race; A→B→C→A; publisher/source/MediaItem/setter/account/owner conflicts; сохранение verified PENDING/REVIEWED при transient gap и HTTP failure; late/stale GET; lost callback timeout; 30-event bounded diagnostic ring; отличие transport failure от malformed server response.

## Следующий этап на HONOR 50 — только приватный runtime
1. **Установить 100.49 поверх 100.48**, не удаляя приложение и не очищая данные.
2. **Без VPN:** первая песня сразу после входа; «Нахуй» (Зануда), «Бикса», «ВАТА», «Не мани меня небо»; несколько циклов A→B→A и быстрых пропусков. Статус `none/pending/reviewed` должен соответствовать своей песне, при неизвестном точном ID-B — безопасная недоступность, не чужая заявка. Проверить пауза/возврат, звук и Suggest/Upload без неправильного POST.
3. **С VPN:** повторить A→B→A и переключения; включить/отключить VPN во время воспроизведения и GET. Не должно быть перекрёстного статуса, двойной заявки, падения/исчезновения звука.
4. **Смена аккаунта:** статус предыдущего аккаунта не должен оставаться видимым; проверить возврат и поздние HTTP responses.
5. Сохранить **полный TXT** диагностики и при необходимости скриншоты. Искать `A1_583_SOURCE_PROOF_CAPTURED`, `A1_583_IDB_SOURCE_TRANSITIONS`, `SESSION_JOIN_PENDING/CONFIRMED`, `JOIN_REJECTED`, `STATUS_RETAINED_TEMPORARY_GAP`, `IDB_PRESENCE_GET` и результаты сервера. Это определит, остались ли реальные проблемы после 100.49.

**НЕ объявлять ID-B или аудио runtime PASS до нового HONOR 50 TXT.** Не публиковать Stable/OTA без отдельного подтверждения владельца. Старую 100.48 не удалять и сохранить rollback evidence.
