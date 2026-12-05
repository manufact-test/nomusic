# CELIKOM Android A1 — №244: BETA82 HONOR→BETA83 signed EOS / direct Lo96 — 05.12.2026

**Существующее продолжение №204, №229, №242, №243.** Не начинать с нуля, не возвращаться к #170 APK, новой подписи или HOST. Репозиторий `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

## HONOR BETA82 — полный TXT владельца

Файл владельца `CELIKOM-A1-Diagnostics-1796486161853.txt`, НЕ добавлять в git. TXT содержит старые ротации/события BETA81; фактический BETA82 main-process идентифицируется по `NAV_V82_Y2025_HOST_DIRECT_LO96_CURRENT_TARGET_STREAM_READONLY` и `A1_BETA82_HOST_DIRECT_LO96_CURRENT_TARGET_STREAM_READONLY_20261205`. Не смешивать с предшествующими событиями.

Новый main BETA82: `TARGET_2010=ONE_SESSION`; target `S01–S08=SAME_SELECTION`; `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`; `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`; `FIRST_OPEN_REOPEN_CONTRACT=PASS`. В тот же период `SLOT_B` и текущий `PeriodID` сошлись, `LIVE_PERIOD_DIRECT_LO96=MANY`. **Главное подтверждение:** `DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN=FEW`; `NON_EOS=NONE`, `DIFFERENT/UNAVAILABLE/NOT_SELECTED=NONE`, `NOT_ATTESTED=FEW`. `BUFFER_EOS_ACCESS=NO_HOOK`; `ENGINE_AUDIO_TYPE1_STATE2_BUFFER_NON_EOS=NONE`. Ранее лишь статический holder LR29[] forwarding, теперь есть фактический reference match direct Lo96 stream в выбранном target. Но **EOS неизвестен**, и аудиозамена не доказана.

В BETA82 `SOURCE_FIRST_BATCH_READ_ONLY=ONE`, `WARM_AT_PREPARE=PENDING`, `GRANT_ADMITTED/DECISION_ALTERNATE/DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`. Штатная музыка не означает ALT.

## Точная причина EOS UNKNOWN и решение BETA83

Прежний код пассивного `ExitCallsiteWitness.java` пытался читать `RF2.isEndOfStream()`; публичного метода такого имени в подписанной #120 нет, поэтому `NO_HOOK` и `UNKNOWN`.

На уже закреплённой пользовательской publisher-signed 2025.10.4 XAPK (без публикации binary и без изменения оригинала) новый **read-only signed DEX** аудит `android/native-yandex-hooklab/ci/buffer_eos_signed_shape.py` установил точную иерархию `RF2 → hX0 → Object` и публичный метод `hX0.catch(I)Z`. Проверка **точного CFG/регистров** подтверждает семантику `(flags & mask)==mask` (включая возвращение TRUE/FALSE), не приватные поля/байты. Никаких предположений о названии флага. EOS бит `4` как в Media3; вызывается только `hX0.catch(4)` **после** единственного неизменённого оригинального `b.g(...)` с результатом `-4`. Несовпадение класса/ABI/доступа: `UNKNOWN`, **никогда FALSE по умолчанию**. Само EOS FALSE не подтверждает альтернативное аудио.

Проверки signed method выполнялись в приватном CI [#47540144737](https://github.com/manufact-test/nomusic/actions/runs/47540144737), SUCCESS. `NativeRendererStreamEvidence.observeDirectLo96CurrentStream` теперь возвращает TRUE только для exact current target, same Lo96 source/holder LR29[] renderer stream, stable PeriodID/SLOT_B/select+attach и подтверждённого `NON_EOS`. Этот read-only результат подключён к уже существующему строгому `mode0StrictCurrentReadObserver`, который раньше требовал только Lup1 adapter. Старые UNKNOWN/EOS/other target/reattach/change guards сохраняются. Новые JVM регрессии [#47539798642](https://github.com/manufact-test/nomusic/actions/runs/47539798642) SUCCESS; BETA83 full JVM gates также пройдены в [#47540371663](https://github.com/manufact-test/nomusic/actions/runs/47540371663).

Базовый инженерный коммит EOS внедрения `d903d977fe0c4e880f060e061579c9b88303229a`; последующие коммиты исправили **только** устаревшие BETA82 build-marker assertions и правильное имя owner APK (`owner_phone_diagnostic_artifact.py`, две тестовые fixture-группы). Не путать инженерный SHA с финальным source commit APK: фиксировать последний по `BUILD-PROVENANCE.json` успешного private draft.

## Безопасность и приёмка

- **Единственная #120/HOST0 APK**, прежний постоянный owner signer, установка поверх BETA82. Никаких новых host/подписей, собственного PCM/player, патча source/decoder.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` СТРОГО сохранён. ALT не включать без доказанного current target + exact original selected decoder + safe pre-prepare atomic route. `WARM_AT_PREPARE=PENDING` остаётся отдельной незакрытой задачей, а не поводом снимать guard.
- Сохранить `main`, Windows, backend, OTA, stable, secrets и private TXT. Не утверждать готовый ALT по signed CI или non-EOS.
- BETA83 считается готовой для HONOR **только после** финального successful Android13/ARM64+ARMv7 + JVM + 75s publisher-first + permanent signer и размещения приватной owner-only APK в GitHub draft. Проверить workflow `android-a1-metrica-init-state-observer-arm13.yml` и provenance; ранний CI без финального draft НЕ подтверждает доставку.
- На HONOR BETA83 слушать обычный звук и целевой `Как в 2010-м` 20–30 секунд, затем выгрузить новый ПОЛНЫЙ TXT. Оценивать `BUFFER_EOS_ACCESS`, `DIRECT_LO96_TARGET_STREAM_* (6 вариантов)`, `S01–S08`, source, PeriodID, SLOT_B, and `WARM_AT_PREPARE`. Следующий шаг строго из №204 после TXT.

**Текущее решение:** предоставлять владельцу только проверенную приватную BETA83, без обещания слышимой альтернативы. После owner TXT — определить первый реально оставшийся разрыв, не начинать новые направления.

## Финальная приватная BETA83 — ПОДТВЕРЖДЕНО 05.12.2026

- **Release source commit (APK):** `ada854b515e4392cde4be83b138fc77063a99bfc`; это не последующий HEAD документации.
- **Финальный [CI #47540823162, attempt 2](https://github.com/manufact-test/nomusic/actions/runs/47540823162): SUCCESS**. JVM + signed Lo96/hX0 ABI + native Android13/ARM64+ARMv7 + 75s publisher-first + permanent owner signer. Attempt 1 прервался до запуска Android (`guest_exit_code=129` дважды), не является дефектом EOS/плеера; повтор только упавшего job прошёл успешно.
- **Приватный unpublished owner-only draft:** https://github.com/manufact-test/nomusic/releases/tag/untagged-ebb7dbdd0454a4b9d7b2 (id `470475184`; distribution-only `target_commitish=main` без изменения main).
- **Прямая owner APK:** https://github.com/manufact-test/nomusic/releases/download/untagged-ebb7dbdd0454a4b9d7b2/CELIKOM-A1-BETA83-HOST0-Y2025-HONOR50-20261205.apk
- Filename: `CELIKOM-A1-BETA83-HOST0-Y2025-HONOR50-20261205.apk`; `71,774,188` bytes; **SHA256 `d8ddceca935a31ac5002119213e9803d112b05246d636555a59c9fc651f7ea53`**. Сверено с GitHub draft asset digest и SHA256SUMS receipt.
- Приватный `BUILD-PROVENANCE.json` и `SHA256SUMS.txt` доступны в том же draft. `SOURCE_FIRST_BATCH_READ_ONLY=true`; нет реальной альтернативной музыки. Следующее действие: владелец ставит BETA83 поверх BETA82 без удаления, слушает «Как в 2010-м» 20–30 секунд, отправляет свежий BETA83 TXT. **Не продолжать правки до TXT**.

## BETA83 HONOR 50 owner TXT received and analyzed — 05.12.2026

Private owner file: `CELIKOM-A1-Diagnostics-1796502698133.txt` (do not commit TXT).

Active BETA83 main-process markers confirmed:
- `NAV_V83_Y2025_HOST_SIGNED_HX0_BUFFER_EOS_DIRECT_LO96_READONLY`
- `A1_BETA83_HOST_SIGNED_HX0_BUFFER_EOS_DIRECT_LO96_READONLY_20261205`

Target `Как в 2010-м`: `TARGET_2010=ONE_SESSION`; source batch S01–S06 = `SAME_SELECTION`; S02 descriptor, S07 DataSource open and S08 renderer = `MISSING`. `CURRENT_CREATOR_SOURCE_JOIN=NOT_ATTEMPTED`. `SOURCE_FIRST_BATCH_READ_ONLY=ONE`.

Owner grant and signed file are prepared: `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `SIGNED_MPEG_READY=ONE`, `WARM_AT_PREPARE=MPEG_READY`. No `GRANT_ADMITTED`, `DATASOURCE_ARMED`, `AUDIO_OPEN` or `AUDIO_READ`. Therefore the publisher-authorized file was ready, but the original selected player route never admitted it. No alternate audio was heard/proven.

BETA83 EOS getter was registered (`BUFFER_EOS_ACCESS=REGISTERED`), but all six `DIRECT_LO96_TARGET_STREAM_*` counters were NONE. Renderer summary: type=1/state=2 reads NONE; state-not-2 MANY. Thus BETA83 did not prove a started current-target Lo96 read.

### Signed Exo factory graph finding

Read-only signed DEX audit [#47567823789](https://github.com/manufact-test/nomusic/actions/runs/47567823789) SUCCESS:
- Exact `RetryingBalancingDataSource$b` wrapper implements original `CC2$a` Factory interface.
- It has exactly **one declared instance field** of that exact interface type (6 instance fields total).
- The nested product implements Yandex `CC2` DataSource contract and its static return type is a supertype of the pinned retrying source.
- This is static signed-shape evidence only; it does not prove a live object reference or playback.

BETA84 now checks the unique typed field by object identity instead of comparing wrapper and delegate as if they were the same object. It also resolves the exact publisher DataSource open/read/close implementations on the actual nested-factory product and adds read-only observation. No audio bytes are read, no arguments are changed, no alternate route is called, and `SOURCE_FIRST_BATCH_READ_ONLY=true` remains mandatory.

BETA84 JVM regression [#47569211848](https://github.com/manufact-test/nomusic/actions/runs/47569211848) SUCCESS. #170 read-only compile [#47569211863](https://github.com/manufact-test/nomusic/actions/runs/47569211863) SUCCESS. Full BETA84 Android13/ARM64+ARMv7 + permanent signer run [#47569211893](https://github.com/manufact-test/nomusic/actions/runs/47569211893) completed SUCCESS, including the no-suppression publisher-first test. Its owner-export steps were SKIPPED because the push commit did not include the explicit export marker. A new full export-enabled run [#47570483373](https://github.com/manufact-test/nomusic/actions/runs/47570483373) is now in progress; it must complete SUCCESS and create a private owner-only draft before APK delivery.


## BETA84 private owner-only draft — VERIFIED 05.12.2026

- Export-enabled full workflow [#47570483373](https://github.com/manufact-test/nomusic/actions/runs/47570483373), attempt 1: **SUCCESS**. JVM/issuer gates, native Android13 ARM64+ARMv7, publisher-first no-suppression 75s test, permanent signer, owner artifact and draft receipt all passed.
- Build source commit: `9aa38c9d1e6ed7488c7081e4bed9b51955e006fa` (README/export marker update only relative to the tested BETA84 source; app source unchanged).
- Private owner-only draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-09d206821894c59f7183 (release tag `celikom-a1-owner-47570483373-1`, release ID `470672751`, `draft=true`, distribution target `main`).
- APK: [CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-09d206821894c59f7183/CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk), 71,778,284 bytes, SHA256 `e3a8c189ddd92a842bcd8b529f477cdaca8fbfb48e10aaccf2d0aafbed296738`.
- Draft also contains `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`. Workflow verified the exact four assets, sizes and SHA256 digests against the local private bundle and provenance source commit.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; no ALT route, no audio replacement proven. Next action is owner installation over BETA83 and fresh full TXT while «Как в 2010-м» is actively playing. **Do not edit source or run experiments before BETA84 TXT.**
