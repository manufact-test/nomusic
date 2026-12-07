> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

# CELIKOM Android A1 №266 — BETA90: точная Child→Descriptor→Factory→DataSource цепочка; NONZERO first-open ещё не разрешён

**Дата:** 06.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Кодовый checkpoint до handoff-коммита:** `ac4440e6d14943336feccad68ba4d127045819d0`  
**Предыдущая реальная диагностика:** BETA89, `CELIKOM-A1-Diagnostics-1796566490186.txt` (1936 строк), разобрана в [№265](A1-265-BETA89-HONOR50-REAL-FAIL-CURRENT-SOURCE-FIRSTOPEN-20261206.md).

## 1. Что известно по телефону

BETA89 на HONOR 50 **не подменила звук**. Владелец подтвердил «не работает».

- Разрешение корректно: `OWNER_RESOLVE_APPROVED=ONE`, `GRANT_ADMITTED=ONE`, `DECISION_ALTERNATE=ONE`, `SIGNED_AUDIO_READY=ONE`.
- Альтернативный источник не открылся: `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`; штатный Exo продолжал воспроизводить оригинал.
- S01–S07 совпали, но `S08_RENDERER=MISSING`, `SESSION_1_CURRENT_CREATOR=MISSING`.
- Самый важный blocker первого открытия: `SESSION_1_ORIGINAL_FIRST_POSITION=NONZERO`, `SESSION_1_ORIGINAL_REQUEST_LENGTH=POSITIVE`. Это реальный первый UC2, не предположение.
- BETA89 отклоняла его через whole-start gate. Нельзя считать исходный byte offset оригинального MP3 подходящим offset для другого MP3 CELIKOM.

Полные исходные значения и оговорки — в №265. Не переносить на BETA89 положительные наблюдения BETA88 и не объявлять ранние rolling-log factory events тем же самым first-open callback без общей корреляции.

## 2. Что изменено в BETA90

На кодовом HEAD `ac4440e6` добавлена более строгая доказательная цепочка, а не отключение защиты:

1. `NativeSourceBatchTrace.classifyMode0PreOpenChildFactorySourceChain(...)` проверяет в одном актуальном setter generation точные object references: исходный Child, Descriptor, outer Factory, nested Factory и DataSource; уникальность Child/Factory callbacks; creator birth; setter Album bridge; Descriptor constructor; nested Factory birth; prepared Period epoch.
2. `StageBAudioEvidence` использует этот путь как узкий fallback, когда Child Factory не совпадает с прямой ссылкой на active nested Factory. Fallback принимается только при доказанной цепочке конкретного source/DataSource.
3. Проверка текущего Timeline item может использовать точный исторический creator birth, если поздняя Track→Album Flow-связь отсутствует. При конфликтующем Album, другом Child или другой source цепочке остаётся отказ.
4. Renderer observer получил перегрузку с точным DataSource текущего original prepare; прежний двухаргументный интерфейс сохранён.
5. В диагностике добавлены отдельные причины первого-open отказа: `AUDIO_EXO_FIRST_OPEN_SPEC_GATE`, `AUDIO_EXO_FIRST_OPEN_CURRENT_SOURCE_GATE`, `AUDIO_EXO_FIRST_OPEN_ARM_GATE`.
6. Маркер сборки: `NAV_V90_Y2025_ONE_OWNER_2010_EXACT_CHILD_FACTORY_SOURCE_CHAIN_EXO_TRIAL` / `A1_BETA90_2010_OWNER_EXACT_CHILD_FACTORY_SOURCE_CHAIN_NATIVE_EXO_TRIAL_20261206`.

Регрессионный сценарий добавлен в `test_a1_stage_b_audio_evidence.py`: точная descriptor/factory/source цепочка, отсутствующий поздний Album Flow, отказ при конфликтующем Album и при чужом Timeline Child.

## 3. Критически важное ограничение — BETA90 пока не решает NONZERO position

**BETA90 не снимает `wholeStartSpec` и не доказывает logical media time zero.** Первый-open gate по-прежнему требует:

- `uriOffset == 0`;
- `position == 0`;
- допустимую полную длину запроса (finite positive либо `-1`), подтверждённую `NativeExoAlternateByteRoute.wholeStartSpec(...)`.

Следовательно, при факте BETA89 `position=NONZERO` BETA90 всё ещё должна fail-closed отклонить ALT, даже если новая Child→Factory→DataSource цепочка окажется точной. Новые gate-события должны показать, что именно остановило допуск. **Это диагностическое усиление, а не готовое исправление аудиоподмены.**

Следующий инженер обязан отдельно доказать по publisher source/period metadata, означает ли этот NONZERO byte position логическое начало медиадорожки. Никаких догадок, арифметического переноса offset с одного MP3 на другой или ослабления guard «для проверки». Если доказательства нет — отказ оставить.

## 4. CI / APK на момент checkpoint

Результаты для кодового HEAD `ac4440e6`:

- [BETA90 HOST0 workflow #47667015578](https://github.com/manufact-test/nomusic/actions/runs/47667015578): JVM job `jvm-issuer-proxy-contract` — **SUCCESS**; native ARM13 job на момент фиксации — **IN_PROGRESS**.
- [Clone-alone differential #47667015616](https://github.com/manufact-test/nomusic/actions/runs/47667015616): native ARM13 — **IN_PROGRESS**.
- [#170 read-only module compile #47667015591](https://github.com/manufact-test/nomusic/actions/runs/47667015591): **SUCCESS**; `owner-update` — **SKIPPED**.
- [Native renderer observer JVM #47667015552](https://github.com/manufact-test/nomusic/actions/runs/47667015552): **FAILURE** на устаревшей статической проверке, ожидавшей маркеры BETA88 (`NAV_V88...` / `A1_BETA88...`) вместо актуального BETA90. Сама проверка Stage B Python suite в этом run завершилась `Ran 6 tests ... OK`; падение произошло на следующем статическом marker assertion. Ожидаемые маркеры обновляются в handoff-коммите до BETA90; проверить новый run.

**BETA90 APK не экспортирована и владельцу не выдавалась.** В workflow export — отдельный opt-in; этот push не содержал `[export-beta-audio]`, а `workflow_dispatch.export_diagnostic_apk` не запускался. Никакой новой подписи или публичного релиза не создавалось. Не выдавать BETA90 как готовую для установки, пока не проверены актуальные ARM13 и persistent owner signer gates и не решено, имеет ли смысл телефонная диагностика при NONZERO gate.

## 5. Неизменные ограничения

- Утверждённый план [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md) не менять.
- #120 / HOST0, архитектуру, owner signer и рабочую ветку не менять.
- Не искать новые подписи, не делать публичный release, не обходить DRM/подпись.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` и защита всех посторонних треков остаются.
- Не подменять publisher AlbumId/editionId owner-каталогом и не выдавать синтетические тесты за звук на HONOR 50.
- Следующий этап — продолжение текущей задачи по реальным first-open/source metadata, не новый план и не исследование ChromaSync с нуля.

**Следующая передача:** [№267 — первое сообщение следующему чату](A1-267-NEXT-CHAT-BETA90-CONTINUE-20261206.md).
