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

## Финальная приватная BETA83 — ПОДТВЕРЖДЕНО 05.12.2026

- **Release source commit (APK):** `ada854b515e4392cde4be83b138fc77063a99bfc`; это не последующий HEAD документации.
- **Финальный [CI #47540823162, attempt 2](https://github.com/manufact-test/nomusic/actions/runs/47540823162): SUCCESS**. JVM + signed Lo96/hX0 ABI + native Android13/ARM64+ARMv7 + 75s publisher-first + permanent owner signer. Attempt 1 прервался до запуска Android (`guest_exit_code=129` дважды), не является дефектом EOS/плеера; повтор только упавшего job прошёл успешно.
- **Приватный unpublished owner-only draft:** https://github.com/manufact-test/nomusic/releases/tag/untagged-ebb7dbdd0454a4b9d7b2 (id `470475184`; distribution-only `target_commitish=main` без изменения main).
- **Прямая owner APK:** https://github.com/manufact-test/nomusic/releases/download/untagged-ebb7dbdd0454a4b9d7b2/CELIKOM-A1-BETA83-HOST0-Y2025-HONOR50-20261205.apk
- Filename: `CELIKOM-A1-BETA83-HOST0-Y2025-HONOR50-20261205.apk`; `71,774,188` bytes; **SHA256 `d8ddceca935a31ac5002119213e9803d112b05246d636555a59c9fc651f7ea53`**. Сверено с GitHub draft asset digest и SHA256SUMS receipt.
- Приватный `BUILD-PROVENANCE.json` и `SHA256SUMS.txt` доступны в том же draft. `SOURCE_FIRST_BATCH_READ_ONLY=true`; нет реальной альтернативной музыки. Следующее действие: владелец ставит BETA83 поверх BETA82 без удаления, слушает «Как в 2010-м» 20–30 секунд, отправляет свежий BETA83 TXT. **Не продолжать правки до TXT**.

## Статус ожидания BETA83 закрыт — 05.12.2026

BETA83 TXT получен: `CELIKOM-A1-Diagnostics-1796502698133.txt`. Анализ завершён; следующий шаг перенесён в **№246 — BETA84 nested DataSource observer**. Старое указание «ждать BETA83 TXT» больше не актуально. Следующий чат обязан ознакомиться с №246 и ждать BETA84 TXT владельца; не начинать работу с нуля и не менять #204, #120, HOST0 или подпись.
