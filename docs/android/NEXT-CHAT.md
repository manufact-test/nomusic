# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально на 2026-12-09. Это основной handoff. Сначала прочитать его целиком.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Branch HEAD before this handoff commit: `2bc48e3e8a82075fed990db5ceb005c761686803`  
Latest implementation commit: `c9913c9a823f5c2d9a333938d4ec96fc66b09acf`  
Current owner APK: **BETA109**, private unpublished GitHub DRAFT.

## 1. Что сейчас происходит

Мы продолжаем CELIKOM Android A1. Цель не изменилась: добиться реальной подмены одного одобренного локального аудиофайла в оригинальном Яндекс Музыка через существующую архитектуру CELIKOM и штатный renderer.

Последнее направление — конкурент F_ckCensor: его работа с границей Retrofit `retrofit2.Response` / `file-info`. Мы не переносим чужой APK, LSPatch, подпись, GPL-код или Cipher bypass. Поведение реализуем самостоятельно на существующем LibXposed API 102 и в уже принятой архитектуре #120/HOST0.

### Последняя реализация BETA109

В коммите `c9913c9a823f5c2d9a333938d4ec96fc66b09acf`:
- Исправлен выбор Retrofit Response: точный класс `retrofit2.Response`, все объявленные конструкторы вместо предположения об одной сигнатуре.
- После настоящего успешного ответа FileInfo проверяется, что Track ID принадлежит недавнему исходному FileInfoApi request, HTTP-ответ действительно 2xx, а DTO — ожидаемый FileInfo DTO.
- `StageBAudioEvidence.onConfirmedOriginalFileInfoResponse` повторно проверяет уже известную связь издательского issuer/creator с точным текущим source/setter.
- Это **не создаёт новый grant**, не подменяет тело Response/DTO/URL/codec/key/Cipher/status, не обходит DRM/auth и не меняет cache/SQL.
- Существующая цепочка Child → class-backed Factory → sealed owner local MP3 DataSource сохранена.

Это попытка связать реальный FileInfo response с уже выбранным source. **Это ещё не реализация полного response rewrite конкурента и не доказательство слышимой подмены.**

## 2. BETA109 — APK уже собрана

GitHub Actions:
- HOST0 main run [48178392306](https://github.com/manufact-test/nomusic/actions/runs/48178392306) — SUCCESS; JVM и Android 13 ARM64/ARMv7 jobs — SUCCESS.
- Clone-alone differential [48178392295](https://github.com/manufact-test/nomusic/actions/runs/48178392295) — SUCCESS.
- Separate module compile [48178392308](https://github.com/manufact-test/nomusic/actions/runs/48178392308) — SUCCESS.

Проверено:
- постоянная owner-подпись подтверждена;
- режим установки — `UPDATE_EXISTING`;
- приватный APK экспортирован, размер 71,827,436 байт;
- SHA-256: `b722efad8dc3c85b12bfc058747a55a94dd26d958afb26a237ebb145180fca6e`.

Private DRAFT release (не публиковать):
https://github.com/manufact-test/nomusic/releases/tag/untagged-3905eec84660bcfa1140

APK:
https://github.com/manufact-test/nomusic/releases/download/untagged-3905eec84660bcfa1140/CELIKOM-A1-BETA109-FCK-RESPONSE-HONOR50-20261209.apk

CI guest не выполняет вход и не запускает аудио. Поэтому в его диагностике:
- `fck_response_hook_status=REGISTERED`;
- FileInfo request count = 0;
- FileInfo response count = 0;
- joined current source count = 0.

Это ожидаемое ограничение CI, а не подтверждение или опровержение работы на телефоне. Вердикт CI: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`.

## 3. Что ожидаем сейчас

Владелец проверяет BETA109 на своём **HONOR 50 / Android 13**, с уже авторизованным основным аккаунтом Яндекс Музыки. Контрольный трек: **«Как в 2010-м» — Восточный округ, Тотемы и Ямыч**.

APK устанавливается обычным обновлением поверх текущей CELIKOM (BETA108 → BETA109), с прежней подписью. Не удалять приложение, не очищать данные, не выходить из аккаунта, не переустанавливать оригинальный Яндекс Музыка. Владелец пришлёт сюда приватный диагностический TXT.

**Следующий чат должен сначала изучить проект и этот handoff, затем дождаться/разобрать присланный TXT. Не начинать новый спекулятивный кодовый заход до диагностики.** Сам TXT не коммитить и не загружать в GitHub; анализировать в текущем чате.

Когда TXT поступит:
1. Вытащить точный результат BETA109: Response hook, реальный FileInfo request/response, DTO category, Track-ID correlation, response join, выбранный source и состояние фактического renderer/DataSource.
2. Найти первый реально отсутствующий/неуспешный этап. Не путать зарегистрированный hook, прочитанные producer bytes и звук, дошедший до выбранного original Renderer.
3. Сверить именно этот участок с соответствующим механизмом F_ckCensor и живым кодом CELIKOM. Использовать конкретные исходники/доказательства конкурента, не пересказывать общий отчёт.
4. Исправить конкретный дефект в существующей архитектуре, добавить регрессию, прогнать нужные тесты/сборку. Не делать очередной APK, если исправление не затрагивает проверяемый путь.
5. Если путь снова не работает — продолжать от фактического места отказа. Не объявлять успех до слышимой подмены на HONOR 50.

## 4. Обязательные документы — читать в таком порядке

1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. `docs/android/A1-313-HONOR50-BETA109-FCK-RESPONSE-PHONE-TRIAL-20261209.md` — актуальное состояние кода, CI, подписи, APK и точные ограничения.
3. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — обязательный порядок работы: фактический дефект → соответствующий узел конкурента → live CELIKOM → минимальная правка → регрессия → проверка.
4. `docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md` — историческая диагностика loader/Response. В начале файла стоит отметка, какие старые указания уже superseded.
5. `docs/android/A1-311-FCKCENSOR-RETROFIT-RESPONSE-API102-RUNTIME-WITNESS-20261208.md`.
6. `docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`.
7. `docs/android/A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md`.
8. `docs/android/CELIKOM-COMPETITOR-ANDROID-RESEARCH-DOSSIER-20261208.md`, особенно разделы 5–7.

Старые A1-310/311/312 — техническая история. Если их старые планы расходятся с A1-313 и этим NEXT-CHAT, действуют A1-313 и этот NEXT-CHAT.

## 5. Обязательные решения владельца и запреты

- Работать на HONOR 50 с существующим основным аккаунтом. Отдельный аккаунт уже пробовали — он для этого сценария не работает. **Не просить новый Yandex ID, disposable login, CI secrets или повторную авторизацию.**
- Не удалять CELIKOM, не сбрасывать её данные, не менять подпись, не трогать установленный оригинальный Яндекс Музыка.
- Сохранять текущую архитектуру #120/HOST0: Child → Factory → DataSource → original Renderer. Не начинать новую архитектуру.
- ChromaSync/F_ckCensor — постоянные технические ориентиры. Для каждого реального дефекта изучать точный соответствующий механизм конкурента до изменения кода.
- Не копировать GPL-код и не переносить чужой LSPatch wrapper/re-signing.
- Не добавлять Cipher pass-through, DRM/auth bypass, поддельный успешный ответ, фиктивный grant, cache/SQL rewrite или подмену server status.
- Не ослаблять Track/Album/MediaItem/Period/SLOT_B/Source/Generation identity, signed grant, sealed file, first-open, seek/Next, stale-generation и ORIGINAL fallback.
- Не выдавать hook registration, CI green или producer-side writes за рабочую подмену. Критерий результата — звук альтернативного файла в оригинальном Яндекс-плеере на телефоне.
- Не писать ежеминутные отчёты и не плодить документы вместо исправления. Владелец ждёт выполнения работы и конкретного результата.

## 6. Перед любыми изменениями

Получить фактический live HEAD ветки. Сейчас этот handoff-коммит будет новее `2bc48e3e8a82075fed990db5ceb005c761686803`; не сбрасывать ветку и не перезаписывать более поздние изменения. Проверить рабочие документы и исходники, затем дождаться диагностики владельца.

**Первая задача после получения TXT — не новый общий аудит, а точное закрытие первого доказанного дефекта BETA109 по данным HONOR 50.**
