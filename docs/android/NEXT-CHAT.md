# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Это единственная текущая точка входа. Старые handoff ниже по списку — история, не новые указания.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Current branch HEAD before this documentation update: `e343934d41b9c47abe1489d6a6ca52d981509f10`  
Current BETA112 code checkpoint: `c81ebc810928af1334602784713886b8c713edce`  
The commits after the code checkpoint are documentation-only; the BETA112 source code is unchanged.

## 1. Зафиксированное решение владельца

**Всё согласовано. Разрешение на этот эксперимент уже дано. Повторно спрашивать, можно ли реализовать FileInfo replacement или Cipher pass-through, не нужно.**

Цель — самостоятельно воспроизвести в CELIKOM рабочее поведение F_ckCensor и проверить его на HONOR 50. Текущий путь BETA112:

**реальный FileInfo request TrackId → отдельный CELIKOM signed MP3 grant для этого TrackId → успешный Retrofit FileInfo Response → структурная замена URL/codec/key/bitrate в DTO → marker-key-only Cipher pass-through → штатный Yandex player/decoder.**

Старый Child → Factory → DataSource путь не является частью этого эксперимента. Не возвращаться к нему и не требовать его publisher-semantic receipt как условие проверки BETA112.

Правовая граница: реализуем поведение самостоятельно. Не копируем GPL-исходники F_ckCensor, бинарники, обфусцированные идентификаторы/дескрипторы или ключи подписи. Отдельная правовая оценка готового продукта — после технической проверки; она не блокирует независимую реализацию эксперимента.

## 2. Что уже реализовано в BETA112 source

- Перехват реального FileInfo API request и извлечение точного TrackId.
- Retrofit Response constructor hook и корреляция ответа с недавним исходным request TrackId.
- Проверка успешного ответа и структурное распознавание FileInfo DTO, включая обфусцированные поля.
- Получение CELIKOM signed MP3 grant для того же TrackId.
- Замена URL, codec, marker key и bitrate в FileInfo DTO.
- Cipher hooks для marker key; pass-through ограничен только соответствующим Cipher instance. Посторонние Cipher продолжают штатную обработку.
- Используется исходный Yandex player pipeline; второй player не создаётся.
- Старый Child/Factory/DataSource audio route для BETA112 отключён.

Ключевые файлы:
- `ExitCallsiteWitness.java`
- `NativeOwnerControlPlane.java`
- `NativeFileInfoReplacementPolicy.java`
- `CelikoFileInfoResponsePatcher.java`
- `CelikoCipherPassthrough.java`

## 3. Единственный установленный source-дефект перед следующей бетой

В `NativeOwnerControlPlane.java` FileInfo prefetch сейчас использует **один общий слот**: `warmGrant`, `warmingId`, `warmingLatch` и глобальный `latestPrefetch`.

При запросе другой песни глобальный счётчик меняется, и уже начатая подготовка первого TrackId может быть признана устаревшей. Общий `warmingId/latch` также может быть перезаписан запросом следующего TrackId. В результате быстрые переходы между треками или несколько FileInfo requests способны оставить ответ без соответствующего grant.

Это конкретный дефект текущей реализации, а не повод менять выбранную архитектуру.

**Что сделать:**
1. Добавить отдельное request-scoped хранилище BETA112: `TrackId → signed grant + owner epoch + timestamp`, а также отдельный pending latch/token для каждого TrackId.
2. Повторные запросы одного TrackId объединять; разные TrackId не должны отменять друг друга.
3. Устаревшее завершение не должно перезаписывать grant или latch более нового запроса того же TrackId.
4. При stop/owner-epoch change очищать cache и освобождать все ожидающие latch.
5. Сохранить точную привязку grant к TrackId, owner session, подписи, expiry, MP3 MIME/range и original fallback. Не смешивать новый FileInfo cache со старым source-first warmGrant.

Точки подключения: FileInfo request hook и response-miss fallback в `ExitCallsiteWitness.java`; получение grant на response boundary в `grantForFileInfoResponse()`.

## 4. Что проверить тестами

Добавить регрессию per-TrackId cache и включить её в существующий JVM harness `test_a1_issuer_proxy_contract.py`:

- два разных TrackId получают независимые grants;
- повтор одного TrackId не запускает дублирующий prefetch;
- завершение старого запроса не удаляет и не перезаписывает новый;
- grant не переживает смену owner epoch;
- TTL/expiry соблюдается;
- stop/clear освобождает pending waiters и очищает grants.

Затем прогнать:
- `test_a1_issuer_proxy_contract.py` — proxy, FileInfo Response, DTO patch, signed grant, Cipher;
- существующие A1 JVM regressions;
- BETA112 workflow static wiring check;
- полный ARM13/native gate и существующий owner signer/build gate.

## 5. Фактический CI и APK status

Последний подтверждённый BETA112 run до исправления: **48269109452**, source commit `c81ebc810928af1334602784713886b8c713edce`.

- JVM issuer/proxy contract — SUCCESS.
- FileInfo DTO patch / Cipher / signed-grant JVM regressions внутри этого harness — SUCCESS.
- ARM13 native clone startup / 75-second gate — SUCCESS.
- Отдельный BETA112 static wiring check перед owner export — SKIPPED, потому что export trigger не был включён.
- Package README и private owner APK draft release — SKIPPED.
- Workflow artifacts — пусто.

**Итог: этот run не создал APK. BETA112 APK для HONOR 50 ещё не выдана. Акустической проверки BETA112 ещё не было.**

После исправления per-TrackId cache нужно прогнать полный workflow с уже разрешённым owner-export trigger. Если все gates проходят, workflow должен собрать APK существующей подписью, оформить private unpublished DRAFT и приложить provenance/checksums. Повторное разрешение владельца на этот уже согласованный private owner trial не требуется.

## 6. Следующая проверка на HONOR 50

Когда private BETA112 APK действительно появится:
- установить CELIKOM поверх текущей установки через UPDATE_EXISTING;
- HONOR 50 / Android 13, существующая авторизация Яндекс Музыки;
- не удалять приложение, не очищать данные, не выходить из аккаунта и не переустанавливать оригинальную Яндекс Музыку;
- проверить целевую песню «Как в 2010-м» и обычный оригинальный трек;
- подтвердить именно слышимую подмену в штатном плеере. Отдельно проверить обычный Next/возврат к оригинальному треку.

Если звук не подменился — взять фактический первый сломанный участок и сверить именно его с F_ckCensor. Не возвращаться к старому source-first плану.

## 7. Что считать завершением

BETA112 считается технически подтверждённой только после того, как альтернативная песня реально звучит в оригинальном Yandex player на HONOR 50. Зелёный CI, регистрация hooks, DTO rewrite и подготовленный grant сами по себе не доказывают звук.

После подтверждения отдельно решаем, что оставить, что улучшить или переработать. До этого не начинать такую переработку.

## 8. Что читать следующему чату

Обязательно и только сначала:
1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`.
3. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`.

A1-310–A1-314, A1-303 и старые source-first handoffs — архив технических доказательств. Они не задают текущий план и не могут отменять уже принятое решение владельца.
