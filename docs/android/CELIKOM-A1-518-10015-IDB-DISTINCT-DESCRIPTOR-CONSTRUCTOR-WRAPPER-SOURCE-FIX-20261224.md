# CELIKOM A1-518 — ID-B: отличающийся Wrapper конструктора Descriptor (24.12.2026)

## Статус

**Только исходники и тесты в `main`. APK/OTA не запускать, версию не повышать, публикацию не выполнять.** Владелец прямо потребовал после подготовки остановиться. Public Stable остаётся **100.15 / 24025643**. Подтверждение точности ID-B на HONOR 50 **не получено** — следующий runtime-тест возможен только после отдельного разрешения на выпуск.

## Факты из HONOR 50 100.15

- Диагностика `CELIKOM-A1-Diagnostics-1798100975625.txt`: версия `24025643` подтверждена.
- 146 уникальных `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`; ни одного `idb_complete=YES`; 22 `A1_513_IDB_CHILD_CALL_PROOF` завершились `A1513_IDB_CHILD_WRAPPER_REFERENCE_NOT_EXACT`.
- 20 точных поздних `PREPARED_PERIOD_STORED` с DataSource при выбранном Period; 1 `SELECTED_READ_IDENTITY_INCOMPLETE`.
- Отдельные `A1_SOURCE_PROBE` свидетельства прямо показывают `CTOR_WRAPPER_REF=DIFFERENT_REF` и отсутствие Track/Wrapper scope в конструкторе QAa. При этом у выбранного Child свой creator scope, точный Track и один Source/Setter epoch. Это **разные объекты**, не надо объявлять их равными.

## Исправление A1-518

- `NativeSourceBatchTrace.java`: отдельный метод только для ID-B проверяет неизменённый тот же экземпляр Descriptor, отсутствие конфликта его конструктора, живую ссылку на Wrapper конструктора и сохранение любого реально наблюдавшегося Track/Album этого конструктора. При отсутствии Track/Album в конструкторе требуется независимый `EXACT_FLOW_CREATOR_BIRTH` выбранного Child.
- Разные Wrapper трактуются как **distinct**, но только с точным Child Descriptor и единственным Source-qualified Child в успешной исторической генерации Setter. До Factory это лишь `A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR`; никакого ID-B или разрешения аудио этот статус не даёт.
- `StageBAudioEvidence.java`: принимает отдельное **предварительное** ID-B-only свидетельство о Child, без влияния на signed-original аудиопроцедуру. В момент выбранного Period полный ID-B resolver по-прежнему требует уникальный оригинальный Child, `derivedItem == selectedMediaItem`, точные Parent/Source/Track/Album, тот же Descriptor на входе/выходе Factory, точный nested Factory и открытый DataSource, тот же Period/Epoch, публичный ID и issuer evidence.
- `NativeSourceBatchTraceTest.java`: позитивный сценарий с другим Wrapper конструктора **только после** полной Factory/DataSource/Period-цепочки; отрицательные — чужой Descriptor/Source/DataSource/nested Factory, повторный Child, несовпадение Track конструктора, отсутствующий Flow, соседний prefetch. Старый audio bridge остаётся fail-closed.
- **Не трогали:** ID-A, общие статусы и CTA-кнопки, Player/аудио/MediaSession/My Wave, FileInfo strict join/сеть, админку и API, Windows, релизные selectors/versionCode.

## Проверки и следующий шаг

- Source-only/JVM/golden аудиотесты: [run 51547655686](https://github.com/manufact-test/nomusic/actions/runs/51547655686) — SUCCESS.
- Независимая компиляция Android по pinned XAPK, полные JVM-регрессии и проверка защиты ID-A/status/admin/audio: [run 51547655795](https://github.com/manufact-test/nomusic/actions/runs/51547655795) — **SUCCESS**. Приватные сгенерированные цели удалены в штатном cleanup; APK не собирался.
- Это **исправление конкретного ложного требования Wrapper equality**, но ещё не доказательство end-to-end ID-B. Ожидаемые дальнейшие барьеры обязаны оставаться fail-closed и стать видны только в новой диагностике, если владелец позднее разрешит новый signed OTA.
- Маленькая типографическая правка `к\u00a0установке` выполнена в 100.15 (реальный U+00A0 в `NativeOwnerUpdateCenter.java`), повторно делать не нужно.
- **После source checks и документации — остановиться. Никакого выпуска без отдельного разрешения.**

