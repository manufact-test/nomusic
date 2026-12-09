# Первое сообщение для следующего чата — CELIKOM Android A1 / BETA119

Скопировать целиком:

---

Продолжаем разработку **CELIKOM Android A1**. Это прямое продолжение предыдущего чата. Не начинай с нуля.

**GitHub:** manufact-test/nomusic  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Последний кодовый checkpoint / BETA119 build source:** `743a5c1132b2f3bdfbd5a7f837398456eaf733c6`  
Ветка может содержать более поздние документальные коммиты. Перед любой будущей работой с кодом получи фактический live HEAD. Ничего не сбрасывай и не откатывай.

### Обязательно прочитать

1. `docs/android/NEXT-CHAT.md`
2. `docs/android/A1-322-BETA119-HONOR50-OWNER-TRIAL-NEXT-DIAGNOSTIC-20261209.md`
3. `docs/android/A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md`
4. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`
5. `docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md`
6. `docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`
7. `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`

### Текущее состояние

BETA119 собрана и доставлена для проверки на HONOR 50 (Android 13). Новая диагностика BETA119 ещё не передана в этот чат. **Сейчас ничего не меняй и не собирай. Изучи документы, зафиксируй контекст и жди, пока я пришлю TXT диагностики.**

BETA119 APK:
[Скачать CELIKOM A1 BETA119](https://github.com/manufact-test/nomusic/releases/download/untagged-ef5d37a66e9c303d908b/CELIKOM-A1-BETA119-FCK-FILEINFO-PREFETCH-REPLAY-HONOR50-20261209.apk)

SHA-256: `004ffac51e73254d1921b4991e8f1974369815c7bb85e9b633f7b35b0ce8f5`

CI run [48349007647, attempt 2](https://github.com/manufact-test/nomusic/actions/runs/48349007647) завершился SUCCESS. JVM и ARM13 jobs прошли, включая запуск Android 13 и publisher-first 75-second CI gate. Это подтверждает сборку и CI-проверки, **но не доказывает подмену звука на телефоне**.

Draft Release [BETA119](https://github.com/manufact-test/nomusic/releases/tag/untagged-ef5d37a66e9c303d908b) создан только для передачи APK. Не публиковать его.

### Что изменено в BETA119

BETA119 исправляет конкретный временной разрыв: original TCA creator мог появиться до привязки owner-prefetch callback или до активации CELIKOM.

- Точные непротиворечивые creator keys сохраняются в существующем bounded weak wrapper-birth ledger.
- После ответа owner activation со статусом `enabled` запускается `STAGE_B_AUDIO.prefetchRecentCreatorKeys()`.
- Повторно отправляются максимум 8 недавних ключей, только если они созданы внутри exact TCA creator-owner scope, не конфликтуют, wrapper ещё жив и возраст не превышает 120 секунд.
- Используется существующий authenticated FileInfo grant prefetch и FileInfoGrantCache.
- Добавлены privacy-safe маркеры для creator replay, request prefetch, CELIKOM resolve, grant/Range validation, cache completion и response cache/pending outcomes.

Это не доказывает, что grant уже доступен на Response boundary, что DTO переписан или что Cipher marker-key path сработал. Акустический результат BETA119 пока не известен.

### Предыдущая диагностика BETA117

Диагностика `CELIKOM-A1-Diagnostics-1796828422019.txt` уже получена и полностью разобрана в A1-320. **Не проси меня отправлять её повторно.** Она показала реальный FileInfo request/Response, HTTP 2xx, совпадение TrackId и обнаруженный FileInfo DTO, но response-time FileInfoGrantCache вернул `OWNER_GRANT / PENDING_OR_UNAVAILABLE`. DTO patch не состоялся; до Cipher marker-key path дело не дошло.

Изменение BETA117, названное creator-prefetch fix, было семантически нейтральным. Не повторяй его.

### Что делать после получения новой диагностики BETA119

До получения TXT — только изучить и понять документы. Не менять код, не запускать новую попытку, не собирать APK и не просить меня что-либо повторить.

Когда я пришлю BETA119 TXT:
1. Прочитай его полностью.
2. Найди первый реально отказавший участок по новым маркерам:
   - direct creator prefetch / callback missing;
   - replay after owner activation, replayed count / empty replay;
   - request-side prefetch: started / pending join / cache hit / rejected;
   - CELIKOM resolve: approved / not found / rejected / error;
   - grant parse, signed-grant и Range validation;
   - FileInfoGrantCache completion accepted/rejected;
   - Response boundary: cache hit, pending, wait completed/timeout/interrupted, no pending, main-thread no-wait или cache miss;
   - фактический DTO patch.
3. Раздели подтверждённые факты и гипотезы. Не делай случайных изменений.
4. Если конкретная причина видна в нашем коде — минимально исправь её и добавь регрессию. Если причина неясна после одной-двух целевых попыток — сравни именно этот механизм с F_ckCensor по A1-310/A1-312 и самостоятельно перенеси только недостающий узел.
5. Только после реального DTO patch переходи к Cipher marker-key passthrough. Успех подтверждается только слышимой альтернативной музыкой на HONOR 50.

### Обязательные правила

- Продолжать с live HEAD, ничего не сбрасывать и не откатывать.
- Не начинать проект заново.
- Не просить повторное разрешение на уже согласованный эксперимент.
- Не просить второй аккаунт и не создавать вторую установку Яндекс Музыки.
- Единственная тестовая установка — HONOR 50, UPDATE_EXISTING.
- Не удалять приложение, не очищать данные, не выходить из аккаунта и не переавторизовываться.
- Не публиковать GitHub Draft Release.
- Не объявлять работу готовой по зелёному CI или факту сборки. Нужен реальный звук.
- Не возвращать старый Child → Factory → DataSource маршрут.
- Не копировать GPL-код, бинарники, обфусцированные идентификаторы или подписи конкурента.
- Не придумывать новую архитектуру и не делать случайные изменения ради очередной APK.
- Не обходить авторизацию, не синтезировать HTTP success и не менять SQLite/cache/SQL без отдельного доказанного дефекта и узкой регрессии.
- Не записывать в диагностику raw TrackId, URL, токены, данные аккаунта или аудиобайты.

**Сейчас твоя задача — ознакомиться с документами, не начинать разработку и ждать от меня новую диагностику BETA119.**

---
