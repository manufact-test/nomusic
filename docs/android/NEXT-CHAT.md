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

## Следующий этап

1. BETA48 — неизменяемый положительный контроль. Начать с сравнения её фактического кода с BETA49–51. Не терять подтверждённую точку подключения и не менять несколько переменных одновременно.
2. Проверить на собственном проигрывателе/разрешённом интерфейсе фактическое PCM-содержимое, корректность декодирования альтернативного файла и жизненный цикл буфера; отдельно проверить гипотезу restore-after-write. Не считать гипотезу доказанной. Не ослаблять авторизацию, подписи, grant или identity; не обходить защиту стороннего приложения.
3. Только по результатам проверки выбирать одну обоснованную правку в рабочей ветке, с регрессией положительного контроля. Не добавлять новых sink heuristics или возвращаться к прежним безрезультатным Media3 исследованиям без новых фактов. Не считать счётчики/CI доказательством звука.
4. Новый APK не собран. При обоснованной новой версии — обязательные JVM/ARM13/подпись, прямая ссылка на APK, затем проверка владельцем. Архив BETA48 неизменен.
