# CELIKOM Android A1 — NEXT CHAT (30.11.2026)

**Repo:** `manufact-test/nomusic`. **Working branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Current BETA56 source:** `ef004727e9f0f41c1cf4841ac63c76c1229356b1`. **Never touch Windows, main, stable, OTA, or BETA48 archive.** Только signed owner builds на рабочей ветке; не публиковать draft release.

## Acoustic history (Honor 50)

- **BETA48 NAV68 — immutable audible positive control:** архив `archive/android-a1-beta48-nav68-acoustic-positive-20261129`, commit `33393707d7272c3c0065be87a17e3240716010a1`. В «Ау» владелец слышал короткий 700мс 1000Гц писк. Это **не** доказательство полноценной замены.
- BETA49–53 — **альтернативная музыка не слышна**. BETA54 — писк слышен (первый запуск спустя ~3с, затем с первой секунды), после — оригинал. BETA54 доказала путь PCM к динамику, не замену песни.
- **BETA55 NAV75 (установлена у владельца, FAIL):** писк в начале слышен; далее в тестовых 11 сек нет узнаваемого вокала, проверить «Ау» невозможно из-за длинного вступления. Попытка перемотки сломана: при переходе в середину вместо нужного места звук сдвигается примерно на полсекунды. **Не считать это работающей подменой.**
- BETA55 TXT: `CELIKOM-A1-Diagnostics-1795985862827.txt` (в пользовательских вложениях; не коммитить). `NAV_V55_OWNER_PCM_EXTENDED_CONTRAST`; `STAGE=PCM_DIRECT_DONE`, `SIGNED_PCM_ENERGY=HIGH`, `ACCEPTED_PCM_CONTRAST=LARGE`, `ACCEPTED_PCM_RELATIVE_LEVEL=QUIETER`, `ACCEPTED_BYTES=2117568` (12 с 44100Hz/2ch/16bit), `WRITE_ATTEMPTS=1727`, `PARTIAL_WRITES=255`, `ZERO_WRITES=958`, `FAILED_WRITES=0`, `TRANSITION=FADED_TO_ORIGINAL`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`. Принятие PCM и различие с оригиналом **не доказывают слышимый alternate**. До BETA56 encoded Exo DataSource также подменялся MP3 с иной длиной/offset: вероятная причина неправильного seek (гипотеза, не доказано).
- BETA55 signed artifact: [APK](https://github.com/manufact-test/nomusic/releases/download/untagged-f9827c812370998d8674/CELIKOM-A1-RAMIL-AU-BETA55-HONOR50-20261129.apk), ARM CI `46307908557` SUCCESS. Архив BETA48 не трогать.

## User-approved new test reference

**«Как в 2010» — Татем, Ямыч Восточный Округ**, вокал с начала. Yandex publisher track candidate `132465315` (проверять на точном issuer track ID, не использовать название как authorization). CELIKOM server **должен** возвращать именно для него существующую approved/entitled signed audio replacement; если mapping нет, клиент обязан оставить оригинал без писка. Не пытаться брать alternate аудио другого трека «Ау» и подставлять в новый ID. Пользователь также требует рабочую перемотку в финальном продукте.

## BETA56 NAV76: code pushed, signed APK not yet confirmed

- Commit `ef004727e9f0f41c1cf4841ac63c76c1229356b1`. Добавлен exact allowlist `132465315` при сохранении старых ID. `NativeOwnerControlPlane` prewarm signed PCM for `audiblePcmTrial`; `NativePcmAlternateDecoder` признаёт новый ID только с существующим verified signed grant; сохраняет 700мс 1000Гц контроль и 12с clip, `LARGE/QUIETER` diagnostics.
- Для нового ID `NativeEarlySourceLifecycleBridge` выбирает **PCM-only / original Exo** вместо переписывания encoded Exo DataSource байт; intent — не нарушать byte offsets и seek исходного плеера. При активном `AudioTrack.flush/stop/release` незаконченная PCM-вставка отзывается, а позиция оригинала сохраняется. Это **тест**, не доказанная полноценная синхронизация alternate с seek: в 12с по-прежнему тестовый фрагмент, затем намеренный оригинал.
- CI: [owner ARM13 #46309981926](https://github.com/manufact-test/nomusic/actions/runs/46309981926) — в момент передачи работы **выполнялся** (jvm-issuer-proxy-contract SUCCESS, actual-2025 ARM job in progress); [JVM renderer #46309981915](https://github.com/manufact-test/nomusic/actions/runs/46309981915) SUCCESS; [own Android PCM #46309981906](https://github.com/manufact-test/nomusic/actions/runs/46309981906) SUCCESS. **Проверить заново статус ARM13, логи и owner release. На момент этой записи BETA56 APK НЕ подтверждена и ссылку выдумывать нельзя.**
- Важный риск: проверено только точное совпадение ID в коде; CELIKOM catalog mapping на `132465315` и реально выдаваемая подписанная альтернатива **ещё не подтверждены**. Если mapping отсутствует, BETA56 штатно проиграет оригинал. Не объявлять тест успешным без подтверждения каталога + проверки владельца.

## Next executor: concrete sequence

1. **Finish BETA56 CI**, inspect failures if any. If SUCCESS, fetch owner draft release and verified `CELIKOM-A1-...BETA56...apk` link & SHA256 from release/CI; user requires direct APK link, not workflow page. Do not expose key or publish draft. Keep BETA48 archive untouched.
2. **Confirm exact server-side authorized catalog mapping** for `service=yandex&track_id=132465315`: approved/entitled replacement, signed MP3, no raw token/log leak; if absent, *do not* ship misleading «работающую» подмену. Prepare eligible test only when actual authorized source exists.
3. On Honor50 ask 3 outcomes: **(а)** beep at start, **(б)** clearly different voiced intro from first seconds, **(в)** seek halfway goes to correct clock/time and sound. If any fail, get TXT and use `PCM_ONLY_ORIGINAL_EXO`, `SIGNED_PCM_ENERGY`, `ACCEPTED_PCM_CONTRAST`, `SINK_LIFECYCLE`, plus `AUDIO_TRACKID_BETA` diagnostics. Avoid false conclusion from accepted write count alone.
4. After confirmed intro + seek, solve production requirements separately: full-track coverage, seek-aligned source offset, early ready/start, correct original fallback. No broad refactors, no guesses, no work in main/Windows.

**Communication:** user asks no repetitive status reports, no fake success; complete actual task, give APK link only after signed artifact verified. Concise Russian.
