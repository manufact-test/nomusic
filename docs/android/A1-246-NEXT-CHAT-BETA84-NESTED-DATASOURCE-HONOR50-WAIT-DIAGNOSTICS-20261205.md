# CELIKOM Android A1 — №246: BETA84 nested DataSource observer — WAIT HONOR 50 TXT — 05.12.2026

> **До получения свежего BETA84 TXT от владельца — только ознакомиться с документацией.** Не менять исходники, не делать коммиты, не запускать новые CI/сборки и не проводить эксперименты до получения файла.



> **Обновление 06.12.2026:** как техническая история BETA84 этот документ сохранён. Инструкция для следующего чата перенесена в более свежий [№247 — ждать BETA84 HONOR 50 TXT](A1-247-NEXT-CHAT-BETA84-HONOR50-WAIT-OWNER-DIAGNOSTICS-20261206.md). Важное уточнение владельца: **следующую диагностику он отправит именно в следующем чате**, не в предыдущем/текущем. Следующий чат до получения TXT только читает документацию и ждёт; после получения TXT начинает анализ и работу по №204.

## Контрольная точка

- Репозиторий: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Source commit BETA84 owner APK: `9aa38c9d1e6ed7488c7081e4bed9b51955e006fa`.
- Главный план №204 не менять. Сохранять #120, текущую архитектуру, HOST0, прежнюю постоянную подпись.
- Техническая передача №244; BETA83 wait handoff №245 закрыт после получения TXT; этот №246 — актуальная передача.

## BETA83 owner result

TXT: `CELIKOM-A1-Diagnostics-1796502698133.txt` (private; не добавлять в git). Оба BETA83 main-process маркера подтверждены.

- `TARGET_2010=ONE_SESSION`; S01–S06 = SAME_SELECTION.
- S02 descriptor, S07 DataSource open, S08 renderer = MISSING.
- `CURRENT_CREATOR_SOURCE_JOIN=NOT_ATTEMPTED`.
- Сервер: `OWNER_RESOLVE_APPROVED=ONE`, `OWNER_SIGNED_GRANT_VALID=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, `SIGNED_MPEG_READY=ONE`, `WARM_AT_PREPARE=MPEG_READY`.
- No `GRANT_ADMITTED`, `DATASOURCE_ARMED`, `AUDIO_OPEN/READ`. Никакой подмены не было.
- `BUFFER_EOS_ACCESS=REGISTERED`, но direct Lo96 target stream counts all NONE; renderer type1/state2 NONE, state-not-2 MANY.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` сохраняется.

## Что изменено для BETA84

1. Signed DEX audit [#47567823789](https://github.com/manufact-test/nomusic/actions/runs/47567823789) доказал, что `RetryingBalancingDataSource$b` — Factory-обёртка, реализующая `CC2$a`, с ровно одним declared instance field точного типа `CC2$a`. Это field, а не сам wrapper, сравнивается по точной object identity с исходной Child Factory.
2. `NativeExoFactoryProductWitness.resolveDataSourceMethods` разрешает open/read/close только по уникальным сигнатурам publisher `CC2` DataSource interface и фактическому class hierarchy точного объекта, возвращённого nested Factory.
3. `ExitCallsiteWitness.installExactNestedSourceReadOnlyObserver` устанавливает hooks только после exact outer→nested factory binding. Если объект уже покрыт pinned RetryingBalancingDataSource hook — повторно не хукается. Иначе hooks вызывают оригинальные open/read/close ровно по одному разу, не читают содержимое буфера и не используют ALT route.
4. Factory relation классифицируется как `MODE0_CHILD_FACTORY_IS_UNIQUE_ACTIVE_NESTED_FACTORY_FIELD`, только если unique typed field содержит exact original Child Factory object.
5. `SOURCE_FIRST_BATCH_READ_ONLY=true` остаётся обязательным. Никакой grant admission, DataSource arm или audio substitution в BETA84 не включается.

## CI / release gates

- Signed factory graph [#47567823789](https://github.com/manufact-test/nomusic/actions/runs/47567823789) SUCCESS.
- JVM regressions [#47569211848](https://github.com/manufact-test/nomusic/actions/runs/47569211848) SUCCESS.
- #170 read-only compile [#47569211863](https://github.com/manufact-test/nomusic/actions/runs/47569211863) SUCCESS.
- Full BETA84 Android13/ARM64+ARMv7 + publisher-first + permanent signer [#47569211893](https://github.com/manufact-test/nomusic/actions/runs/47569211893) SUCCESS (first pass; export intentionally skipped). Export-enabled full run [#47570483373](https://github.com/manufact-test/nomusic/actions/runs/47570483373) SUCCESS; private draft receipt and four asset SHA256s verified. Owner APK is ready:
- [Direct BETA84 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-09d206821894c59f7183/CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk)
- SHA256: `e3a8c189ddd92a842bcd8b529f477cdaca8fbfb48e10aaccf2d0aafbed296738`
- Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-09d206821894c59f7183; release tag `celikom-a1-owner-47570483373-1`, id `470672751`, unpublished, target main.
- Build source SHA: `9aa38c9d1e6ed7488c7081e4bed9b51955e006fa`.


## После успешного приватного выпуска

Владелец устанавливает BETA84 поверх BETA83 без удаления данных. Включает «Как в 2010-м», оставляет воспроизведение реально активным 20–30 секунд и экспортирует полный TXT **до паузы/остановки**. Это важно: BETA83 не зарегистрировала renderer type1/state2 reads.

По TXT проверить:
- build markers BETA84 и только BETA84 main process;
- `AUDIO_EXO_NESTED_SOURCE_READONLY_HOOK` — REGISTERED / ALREADY_COVERED / CONTRACT_UNAVAILABLE;
- `MODE0_FACTORY_SOURCE_LINK` — direct same ref или unique typed nested field;
- S01–S08, особенно S02/S07/S08;
- `DIRECT_LO96_TARGET_STREAM_NON_EOS/EOS_UNKNOWN/DIFFERENT/UNAVAILABLE/NOT_SELECTED/NOT_ATTESTED`;
- `CURRENT_CREATOR_SOURCE_JOIN`, exact Track/Album/Source, PeriodID/SLOT_B;
- `WARM_AT_PREPARE`, grant, DataSource armed, AUDIO_OPEN/READ.

**Не считать** hook registration, factory field match или source read доказательством звучащей подмены. Цель остаётся одна: слышимая альтернативная «Как в 2010-м» через исходный Yandex decoder, без второго player, PCM и новой подписи.

До BETA84 TXT никаких дальнейших исправлений и экспериментов.


## BETA84 private owner-only draft — VERIFIED 05.12.2026

- Export-enabled full workflow [#47570483373](https://github.com/manufact-test/nomusic/actions/runs/47570483373), attempt 1: **SUCCESS**. JVM/issuer gates, native Android13 ARM64+ARMv7, publisher-first no-suppression 75s test, permanent signer, owner artifact and draft receipt all passed.
- Build source commit: `9aa38c9d1e6ed7488c7081e4bed9b51955e006fa` (README/export marker update only relative to the tested BETA84 source; app source unchanged).
- Private owner-only draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-09d206821894c59f7183 (release tag `celikom-a1-owner-47570483373-1`, release ID `470672751`, `draft=true`, distribution target `main`).
- APK: [CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-09d206821894c59f7183/CELIKOM-A1-BETA84-HOST0-Y2025-HONOR50-20261205.apk), 71,778,284 bytes, SHA256 `e3a8c189ddd92a842bcd8b529f477cdaca8fbfb48e10aaccf2d0aafbed296738`.
- Draft also contains `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`. Workflow verified the exact four assets, sizes and SHA256 digests against the local private bundle and provenance source commit.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; no ALT route, no audio replacement proven. Next action is owner installation over BETA83 and fresh full TXT while «Как в 2010-м» is actively playing. **Do not edit source or run experiments before BETA84 TXT.**
