# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Это единственная текущая точка входа. Старые handoff — история, не новые указания.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Code/test checkpoint: `3bcc7415d320727f15cc588cf06c78c6109b5ed3`

## 1. Зафиксированное решение владельца

**Всё согласовано. Повторно спрашивать разрешение на реализацию и проверку F_ckCensor-style FileInfo Response + marker-key Cipher не нужно.**

Текущая цель — самостоятельно воспроизвести поведение F_ckCensor в CELIKOM и проверить реальную подмену на HONOR 50.

Активная цепочка:

**реальный FileInfo request TrackId → отдельный CELIKOM signed MP3 grant для этого TrackId → успешный Retrofit FileInfo Response → структурная замена URL/codec/key/bitrate в DTO → marker-key-only Cipher pass-through → штатный Yandex player/decoder.**

Старый Child → Factory → DataSource source-first путь заморожен и не является условием BETA112. Не возвращаться к нему и не требовать его publisher-semantic receipt для этой проверки.

Реализация самостоятельная. Не копировать GPL исходники F_ckCensor, бинарники, обфусцированные идентификаторы/дескрипторы или ключи подписи. Отдельная правовая оценка готового продукта будет после технического подтверждения и не блокирует этот эксперимент.

## 2. Что уже реализовано

В BETA112 source уже есть:
- перехват реального FileInfo API request и точного TrackId;
- Retrofit Response constructor hook и корреляция с исходным request;
- структурное распознавание FileInfo DTO;
- URL/codec/marker-key/bitrate rewrite;
- точный CELIKOM signed MP3 grant;
- marker-key-only Cipher pass-through;
- оригинальный Yandex player/decoder, без второго плеера;
- original-response fallback.

**Дополнительно закрыт главный известный дефект prefetch:**

Создан `FileInfoGrantCache.java` — отдельное request-scoped хранилище:
- независимые cache/pending entries по каждому TrackId;
- повторный запрос того же TrackId объединяется с уже выполняющимся;
- другой TrackId не отменяет и не вытесняет первый;
- completion-token не даёт старому ответу перезаписать новый запрос;
- owner epoch/session и TTL проверяются;
- устаревший epoch не может удалить более новую запись;
- Stop/Start очищает grants и освобождает ожидающих;
- лимиты: 64 готовых grants и 32 pending entries.

FileInfo prefetch работает в отдельном пуле из трёх потоков. Обновление access token синхронизировано, чтобы параллельные resolve не конфликтовали при refresh.

Новая cache-логика подключена к FileInfo request, response lookup/fallback и publisher prefetch callback. BETA112 больше не использует единый глобальный `latestPrefetch` для разных TrackId.

Основные файлы:
- `FileInfoGrantCache.java`
- `NativeOwnerControlPlane.java`
- `ExitCallsiteWitness.java`
- `NativeFileInfoReplacementPolicy.java`
- `CelikoFileInfoResponsePatcher.java`
- `CelikoCipherPassthrough.java`

## 3. Что уже проверено

Workflow run **48277334846**, source/test checkpoint `3bcc7415d320727f15cc588cf06c78c6109b5ed3`.

Подтверждено:
- `test_a1_issuer_proxy_contract.py` — SUCCESS, все 6 тестов прошли;
- новый Java `FileInfoGrantCacheTest` прошёл внутри JVM suite;
- Android module compile — SUCCESS;
- owner signer / private research prerequisites — SUCCESS;
- pre-context/renderer-related JVM regressions — SUCCESS.

Новая cache-регрессия проверяет:
1. два разных TrackId одновременно имеют независимые pending/grant;
2. дубликат того же TrackId не создаёт второй запрос;
3. stale completion после clear/restart не публикуется;
4. старый owner epoch не читает и не удаляет grant нового epoch;
5. TTL истекает корректно;
6. clear освобождает ожидающих и очищает cache.

**На момент последней проверки ARM13/native job ещё выполнялся:** шаг 17 из 27 — подготовка exact Push targets/read-only observer. Дальше остаются signer/DEX gates, boot Android 13 ARM64+ARMv7 и native 75-second gate.

Отдельный BETA112 export preflight пока SKIPPED, потому что этот run был проверочным, без owner-export trigger. APK в этом run не создавался. Акустической проверки новой BETA112 ещё нет.

## 4. Следующее действие — без вопросов владельцу

1. Дождаться завершения текущего ARM13/native job `148210700640` в run `48277334846`.
2. Если все обязательные gates PASS, запустить уже разрешённый owner-only export trigger `[export-beta-audio]`.
3. Убедиться, что BETA112 preflight реально выполнился, APK собран существующей подписью и создан private unpublished DRAFT с APK, README-RU, BUILD-PROVENANCE и SHA256SUMS.
4. Передать APK для UPDATE_EXISTING на HONOR 50.

Повторного согласования owner-only APK и теста не требуется. Не делать uninstall, wipe, logout, reauthorization или замену оригинальной Яндекс Музыки.

## 5. Проверка на HONOR 50

- HONOR 50 / Android 13, существующая CELIKOM и Yandex account.
- Установить APK через UPDATE_EXISTING.
- Проверить «Как в 2010-м».
- Проверить обычный оригинальный трек и Next.
- Принять результат только если альтернативный звук реально слышен в оригинальном Yandex player и не переносится ошибочно на другой TrackId.

Если подмена не сработает — взять первый фактически сломанный участок из phone diagnostic и сравнить именно его с F_ckCensor. Не менять архитектуру по догадке и не начинать новый широкий аудит.

## 6. Что считать завершением

Техническое подтверждение — слышимая альтернативная песня в оригинальном Yandex player на HONOR 50. CI и module compile не являются акустическим доказательством.

После этого отдельно решаем, что оставить, улучшить или переработать. До реального результата архитектуру не переписывать.

## 7. Что читать следующему чату

Только сначала:
1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`.
3. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`.

A1-303, A1-310–A1-314 и прежние source-first handoffs — архив доказательств, не текущие инструкции. Они не могут отменять решение владельца по BETA112.


## 8. BETA112 owner APK exported — 2026-12-09

Export workflow run: `48279908885` — SUCCESS. Source commit: `4605bcf527cdbc141530ae1061151578cff25bcc`.

Confirmed gates:
- BETA112 FileInfo + Cipher preflight — PASS;
- JVM issuer/proxy contract — PASS;
- Android module private compile — PASS;
- signer and private XAPK/DEX prerequisites — PASS;
- native ARM64 + ARMv7 Android 13 guest boot — PASS;
- no-suppression native ARM13 publisher-first side-by-side 75s gate — PASS;
- private owner-only Draft release creation and asset/provenance validation — PASS;
- cleanup of private XAPK, signing keys, generated private targets and native guest — PASS.

Private draft release: [CELIKOM A1 BETA112 HONOR50](https://github.com/manufact-test/nomusic/releases/tag/untagged-392c8f5a13437febd18a)

Assets:
- `CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk` — 71,839,724 bytes; GitHub SHA-256 `ae310174bea4f78eb48121f68e99479236b1e647a4ce682c449111e9531f9475`.
- `README-RU.txt`.
- `BUILD-PROVENANCE.json` — source commit/branch and non-acoustic gate recorded.
- `SHA256SUMS.txt`.

**Important:** this is a private unpublished Draft Release, not a public release. CI proves build, packaging and native clone launch only. `acoustic_replacement_proven=false`; no phone was touched by CI and audible replacement is still UNPROVEN.

### Owner phone acceptance — next action
1. On HONOR 50 / Android 13, install the APK from the draft release using UPDATE_EXISTING over the current CELIKOM.
2. Do not uninstall, clear app data, logout, reauthorize or modify the original Yandex Music app.
3. Start `Как в 2010-м` from the beginning and listen for 20–30 seconds.
4. Report whether original or alternate audio is heard. If no replacement, export one private TXT diagnostic and send it directly; do not upload it to GitHub.

The next chat must start from this exact state and wait for the owner’s phone result. Do not claim acoustic success based on CI.
