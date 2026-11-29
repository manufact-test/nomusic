# CELIKOM Android A1 — NEXT CHAT (29.11.2026)

Только `manufact-test/nomusic`, рабочая ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Windows/main/stable/OTA не менять.

## Неприкосновенная контрольная точка BETA48 NAV68

- Единственный подтверждённый владельцем на Honor 50 акустический успех: 700 мс, 1000 Гц слышно на «Ау», не слышно на контрольных других треках. Это подтверждает доступность PCM-выхода, НЕ полноценную замену песни.
- Исходный commit `33393707d7272c3c0065be87a17e3240716010a1`; сохранён отдельной веткой `archive/android-a1-beta48-nav68-acoustic-positive-20261129`. Архив не менять, не удалять, не force-push.
- [Подписанный APK BETA48](https://github.com/manufact-test/nomusic/releases/download/untagged-f588313bacf09c2eca76/CELIKOM-A1-RAMIL-AU-BETA48-HONOR50-20261129.apk), SHA256 `168d2fe767b45d0c3d68b0f9d84c827d8b972a3b2d9161e1bcfc616d7b25a642`, 71618540 bytes; private draft 462519258; CI #46287103336. APK и draft не удалять/не публиковать.
- В BETA48 `NativePcmProbe` изменял PCM16 caller buffer до AudioTrack.write, не восстанавливал после вызова. BETA49 заменила это на signed MP3 decoder/mixer; BETA50–51 добавили восстановление, crossfade, счётчики принятых байтов и дополнительные sink gates. Это наблюдаемые различия, а не доказанная причина отказа.

## Последний тест: BETA51 NAV71 — FAIL

Владелец не слышит подмены, один краткий лаг при перемотке. TXT `CELIKOM-A1-Diagnostics-1795979529822.txt` (не коммитить). Маркер BETA51 точный.
- Signed grant admitted/MPEG ready, `LIVE_PERIOD_EXACT=NONE`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`.
- `PCM_DONE`, `FADED_TO_ORIGINAL`, `CLIP_FINISHED=TRUE`, accepted 649152 bytes (~3.68 s), head window 158728 frames (~3.60 s), offset 14144 frames, 3 sinks, selected S1, last S2_STOP, position UNKNOWN. Это snapshot последнего поколения; не доказательство слышимости, идентичности текущего трека или момента seek.
- Source `7a07e29998fd306683c4ba3317533a8c84ad6b8b`; [CI #46297633660](https://github.com/manufact-test/nomusic/actions/runs/46297633660) SUCCESS, renderer JVM #46297629028 SUCCESS; [APK BETA51](https://github.com/manufact-test/nomusic/releases/download/untagged-99c24aeeb64dfde448a1/CELIKOM-A1-RAMIL-AU-BETA51-HONOR50-20261129.apk), SHA256 `d2212047433319a7f3cf30f6d43aed5ef0a3226ca81c45ac5f79e31f579193aa`; phone FAIL.
- BETA49: ~3 с треск, затем оригинал. BETA50: оригинал без треска; `OTHER_SINK_BLOCKED/REVOKED`, 197696 accepted bytes. Обе FAIL. Подробности и артефакты сохранены в предыдущей редакции документа (commit `a12df9e14dbc0f41678641f429bb4c9c5ec40cac`).

## 29.11 — сравнительная проверка, без изменения механизма

- GitHub compare: архив BETA48 на 33393707; рабочая ветка на 64 коммита впереди до этой записи. Прочитаны реальные BETA48/BETA50/BETA51 ExitCallsiteWitness, BETA48 NativePcmProbe, BETA51 decoder/mixer и bridge. Точный SHA BETA49 пока не найден; сведения о ней остаются историей теста.
- BETA48 перезаписывает PCM перед write, не восстанавливает. BETA50/51 используют новый PCM, fade, restore и выбор sink. BETA51 также проверяет текущее поколение grant; эту проверку не откатывать.
- Локальная изолированная Java-проверка перенесённых методов BETA51 mixer (не Android/не полный проект): собственный 440 Гц PCM, собственный MP3 1000 Гц, декодированный FFmpeg в PCM16 stereo 44.1 kHz. Синхронно копирующий приёмник получил 1000 Гц (RMS 1945.2, как у декодированного файла); full/partial aligned, direct/heap byte-identical; исходный caller buffer восстановлен. Искусственный deferred-read после finish получил 440 Гц. Это показывает условность гипотезы restore, НЕ доказывает deferred-read на Honor. Android AudioTrack contract: enqueue/copy before return (https://developer.android.com/reference/android/media/AudioTrack#write(java.nio.ByteBuffer,int,int)).
- Android MediaCodec и фактический подписанный альтернативный файл не проверены: нет устройства/Android runtime и разрешённого файла в текущей среде. Не выдавать FFmpeg fixture за проверку Android-декодера. Изменений исполняемого кода, новых APK/CI нет.

## 29.11 — реальный Android-тест вместо новых sink-гипотез

- Добавлен отдельный [owned PCM Android CI](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-owned-pcm-android.yml), исходный тест `android/native-yandex-hooklab/owned-pcm-test/OwnPcmInstrumentation.java`, workflow commit `9f8bd97c54d490532a7f18e126e34750347073b7`. Только рабочая ветка, без сторонних APK, сети к сервису, grant/ключей, без публикации. Реальные текущие MediaCodec decoder/mixer и собственный AudioTrack, синтетические 440/1000 Гц; проверяются содержимое PCM, restore, accepted bytes и head. FFmpeg-контроль fixture локально: 44100 Hz stereo, 5 s, амплитуда 1000 Hz 2808.75, 440 Hz 0.003. Это только контроль fixture, не Android-результат.
- Статус push CI через доступный GitHub интерфейс не подтверждён. Не считать тест выполненным; искать `OWN_PCM_ANDROID_PASS` и фактические частоты в логах. Эмулятор не доказывает слышимость на Honor 50. Production PCM и авторизация не изменены; BETA52 не выпущена.

## Следующий этап

1. BETA48 — неизменяемый положительный контроль. При необходимости повторно установить существующий подписанный APK, проверить тот же сигнал и контрольный трек; не пересобирать архив.
2. Проверить результат нового owned Android CI; затем Android MediaCodec с фактическим разрешённым альтернативным файлом (формат, содержимое, не только PCM_READY). Не добавлять новых sink heuristics, не менять grant/identity/подписи, не обходить защиту стороннего приложения.
3. Только при подтверждённом отличии выбрать одну обоснованную правку рабочей ветки. Не считать JVM или принятые байты доказательством звука; обязательны JVM/ARM13/подпись и тест владельца для новой версии. Windows/main/stable/OTA и архив BETA48 не трогать.
