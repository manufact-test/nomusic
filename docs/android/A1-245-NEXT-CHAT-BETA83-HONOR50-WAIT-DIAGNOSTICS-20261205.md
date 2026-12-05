# CELIKOM Android A1 — №245: BETA83, HONOR 50, WAIT OWNER TXT — 05.12.2026

> **СТОП в следующем чате до BETA83 TXT владельца.** Ознакомиться с документами, не анализировать/менять код, не запускать CI, не собирать новую APK, не создавать коммиты и эксперименты до получения полной BETA83 диагностики.

## Контрольная точка

- Репозиторий: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, не main.
- План: [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md); [№229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md); [№243](A1-243-NEXT-CHAT-BETA82-HONOR50-WAIT-OWNER-DIAGNOSTICS-20261205.md); **[№244](A1-244-BETA83-SIGNED-HX0-EOS-DIRECT-LO96-NEXT-20261205.md)** — свежая техническая передача.
- BETA82 main owner TXT: `CELIKOM-A1-Diagnostics-1796486161853.txt`. Есть BETA81 старые события, не смешивать. BETA82 доказал target S01–S08, live direct Lo96 exact stream reference при `EOS_UNKNOWN=FEW`, но НЕ доказал non-EOS и ALT.
- BETA83: `NAV_V83_Y2025_HOST_SIGNED_HX0_BUFFER_EOS_DIRECT_LO96_READONLY` / `A1_BETA83_HOST_SIGNED_HX0_BUFFER_EOS_DIRECT_LO96_READONLY_20261205`. Read-only signed `RF2→hX0.catch(4)` EOS getter + direct Lo96 strict non-EOS observer; никаких audio-байтов или новой source admission. `SOURCE_FIRST_BATCH_READ_ONLY=true`.
- Финальную APK и SHA брать **строго** из успешного CI `CELIKOM A1 BETA83 HOST0 signed hX0 EOS + exact direct Lo96 stream` и `BUILD-PROVENANCE.json` owner-only GitHub draft; не выдумывать ссылки/имена/hash без receipt. Статический подписанный EOS proof CI [#47540144737](https://github.com/manufact-test/nomusic/actions/runs/47540144737) SUCCESS, не означает владельческую приёмку.
- **Ни ALT, ни PCM-подмена, ни decoded MP3 не подтверждены.** `WARM_AT_PREPARE=PENDING`.

## До BETA83 TXT

Владелец устанавливает BETA83 на HONOR 50 поверх BETA82 без удаления и данных, слушает 20–30 секунд target, экспортирует свежий файл. Ассистент в новом чате **только читает** №245/244/204/229 и ждёт TXT. Не проверять HEAD и не запускать процессы заранее.

## Только после BETA83 TXT

1. Читай файл целиком; выделяй только BETA83 main-process (проверить оба build-marker) и целевой target, не смешивать BETA81/82.
2. Проверить `TARGET_2010`, S01–S08, `CURRENT_CREATOR_SOURCE_JOIN`, exact original selected Track/Album/Source, current PeriodID+SLOT_B, original first open/reopen.
3. Проверить `BUFFER_EOS_ACCESS=REGISTERED` либо `NO_HOOK`, потом все `DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN/NON_EOS/DIFFERENT/UNAVAILABLE/NOT_SELECTED/NOT_ATTESTED`. `NON_EOS` возможен только при проверенном флаге FALSE, не выводить его из `-4`.
4. Сопоставить строго с `WARM_AT_PREPARE`, `SOURCE_FIRST`, `DATASOURCE_ARMED`, `AUDIO_OPEN/READ`. Эталон ALT — только слышимый правильный звук на HONOR в оригинальном decoder, подтверждённый владельцем.
5. Определить **первый оставшийся разрыв** по уже утверждённому №204. Только затем продолжать работу в текущей ветке со всеми fail-closed guards. Не трогать #170/host/signatures/main/backend/Windows/OTA/stable, не ставить второй player/PCM.

**Эта передача предназначена следующему чату. Не выполнять дальнейших работ до BETA83 TXT.**
