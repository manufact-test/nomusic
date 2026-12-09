# Первое сообщение для следующего чата — CELIKOM Android A1 / BETA117

Скопировать целиком:

---

Продолжаем разработку **CELIKOM Android A1**. Это прямое продолжение предыдущего чата. Не начинай с нуля.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** experiment/android-a1-metrica-init-state-observer-arm13-20261112  
**Последний кодовый checkpoint BETA117:** 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c  
**Предыдущий branch tip перед обновлением handoff-документов:** 88d8c20f10458e8d1e48af5569386ee45162ddde. После него идут только документальные handoff-коммиты. Сначала получи фактический live HEAD; ничего не сбрасывай и не откатывай.

### Обязательно прочитать

1. docs/android/NEXT-CHAT.md
2. docs/android/A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md
3. docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md
4. docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md
5. docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md
6. android/native-yandex-hooklab/device-host0-trial/README-RU.txt
7. A1-319 BETA116 report — только история предыдущего этапа.

### Что уже произошло

BETA117 собрана и проверена. Владелец установил её поверх единственной существующей установки на HONOR 50 (Android 13). Подмены звука нет.

Диагностика CELIKOM-A1-Diagnostics-1796828422019.txt уже получена и разобрана. Не проси владельца повторно отправлять тот же TXT. Полный разбор находится в A1-320.

**Важное исправление предыдущей работы:** изменение BETA117, названное creator-prefetch timing fix, оказалось семантически нейтральным. NativeFileInfoReplacementPolicy.allowsTrackId() уже вызывал NativeGrantContract.isExactTrackId(). В BETA117 обёртку заменили прямым вызовом. Это не изменило поведение. Не записывай это как исправленный дефект и не повторяй такую правку.

### Что показала диагностика

- Реальный FileInfo request перехвачен.
- Retrofit Response constructor hook зарегистрирован и реально наблюдает ответы.
- HTTP 2xx определяется.
- TrackId ответа совпадает с реальным FileInfo request.
- FileInfo DTO обнаруживается.
- Но grantForFileInfoResponse() не находит готовый grant в FileInfoGrantCache: OWNER_GRANT / PENDING_OR_UNAVAILABLE.
- DTO не переписан.
- Cipher hook зарегистрирован, но marker-key init и passthrough не происходили: до Cipher дело ещё не дошло.
- NO_CURRENT_SOURCE в диагностике не является текущей причиной отказа DTO patch: код продолжает к grant lookup, если сам Response eligible.

Не трать время на повторную настройку Response constructor hook, HTTP status fallback или Cipher. Эти узлы ещё не доказаны полностью, но текущая первая точка отказа — готовность grant в response-time cache.

### Твоя задача сейчас

Работай именно с цепочкой:

**original TCA creator → creator prefetch → реальный FileInfo request → CELIKOM resolve → FileInfoGrantCache → Retrofit Response → DTO patch.**

Проверь живой код и существующие тесты:

- StageBAudioEvidence.java — creator-side prefetch.
- ExitCallsiteWitness.java — request-side prefetch и response processing.
- NativeOwnerControlPlane.java — resolve, валидация и response-time grant lookup.
- FileInfoGrantCache.java — pending/cache completion, owner epoch и TTL.

Нужно установить, почему grant не оказывается доступен для того же TrackId к моменту обработки ответа. Раздели причины: prefetch не стартовал; creator key не совпал с request key; запрос ещё выполнялся; ожидание истекло; resolve/grant/Range validation отказали; cache completion или owner epoch не сохранили результат.

Если причина конкретная и видна в коде — исправляй её минимально и добавляй регрессию. Если причина неясна, добавь только минимальные privacy-safe события для различения этих состояний. Не записывай в диагностику реальные TrackId, URL, токены или данные аккаунта.

Если одна-две целевые попытки не закрывают вопрос, сверь именно этот механизм prefetch/response timing с F_ckCensor по A1-310 и A1-312 и перенеси недостающий узел в нашей самостоятельной реализации. Не придумывай новую архитектуру.

После получения grant на response boundary проверь фактическую замену DTO. Только если DTO реально переписан, переходи к проверке Cipher marker-key passthrough. Затем собирай следующую APK.

### Правила, которые нельзя нарушать

- Продолжать с live HEAD, не сбрасывать ветку и не удалять существующие изменения.
- Не начинать проект заново.
- Не просить повторное разрешение на уже согласованный FileInfo Response + Cipher эксперимент.
- Не просить второй аккаунт и не создавать вторую установку Яндекс Музыки.
- Единственная тестовая установка — HONOR 50, UPDATE_EXISTING.
- Не удалять приложение, не очищать данные, не выходить из аккаунта и не переавторизовываться.
- Не публиковать GitHub Draft Release.
- Не объявлять работу готовой по зелёному CI или факту сборки. Нужен реальный звук.
- Не возвращать старый Child → Factory → DataSource маршрут в этот изолированный эксперимент.
- Не копировать GPL-код, бинарники, обфусцированные идентификаторы или подписи конкурента.
- Не делать случайные изменения ради очередной версии APK.

Сначала изучи документы и текущий код, затем продолжай работу с указанной точки. Не жди новую диагностику: последняя уже разобрана и записана в A1-320.

---