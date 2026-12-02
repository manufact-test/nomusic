# CELIKOM Android A1 — first message for the next chat (02.12.2026)

Продолжаем разработку **CELIKOM Android A1**. Это передача непосредственно от предыдущего чата. Не начинай исследование с нуля, не повторяй завершённые эксперименты и не теряй найденные рабочие версии.

## Repository

- GitHub: `manufact-test/nomusic`
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Last verified analyzer/source commit before documentation updates: `7a12f1451016471ba2097e1b96f39a2cf8659076`.
- Сначала проверь фактический HEAD ветки. Документационные изменения могли создать более новый commit поверх указанного source commit.

## Read first

1. `docs/android/NEXT-CHAT.md` — актуальная точка продолжения и ограничения.
2. `docs/android/A1-170GPR-LO4Y-CALLER-FACTORY-PLAYER-TRACE-20261202.md` — подробные результаты последнего подписанного DEX-аудита.
3. `docs/android/A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md` — архитектура ChromaSync и история source-first.
4. `docs/android/A1-170GPR-SEMANTIC-HOOK-CANDIDATE-MATRIX-20261201.md` — кандидаты и доказательства.
5. `docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md` — обязательные архитектурные запреты.
6. `docs/android/A1-OWNER-STANDING-AUTHORIZATION-20261202.md` — постоянное разрешение владельца на обычную техническую работу.
7. `docs/android/A1-BETA74-HONOR50-PHONE-RESULT-BETA75-HANDOFF-20261201.md` — актуальная телефонная контрольная точка.

## Latest signed audit — reuse it, do not start over

- CI: [#46851771485](https://github.com/manufact-test/nomusic/actions/runs/46851771485) — SUCCESS.
- Sanitized artifact: `#15589947437`.
- Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, ARM64.
- Five official signed splits verified; six DEX scanned; 230,533 defined method bodies inspected.
- Only sanitized JSON was retained. Publisher APK/XAPK/DEX binaries were deleted. No owner phone was touched and no CELIKOM runtime code changed.
- Не скачивай заново этот же источник без конкретной необходимости: сначала используй сохранённый артефакт и документы.

## What was newly established

В подписанном DEX найдены Yandex-extended ExoPlayer source setters:

- `R0(Lt9j;)`
- `S0(Lt9j;)`
- `V0(Lt9j;, long)`

Четыре concrete ExoPlayer implementations: `Lfxc`, `Lro7`, `Lwxc`, `Lyzt`.

Важная статическая цепочка:

`Lyzt.y(Lwzi;, J) → Lq9j.c(Lwzi;) → Lt9j → Lyzt.V0(Lt9j;, J)`

И аналогичный путь:

`Lyzt.U(Lwzi;) → Lq9j.c(Lwzi;) → Lt9j → Lyzt.S0(Lt9j;)`

`Lyzt.R0/S0/V0` оборачивают источник через `f1 → Lwxo`, затем делегируют в `Lfxc.R0/S0/V0`, которые вызывают `Lfxc.E1`. Метод `E1` и полная реализация `Lwxo` пока не исследованы. `Lwxo` наследуется от Yandex `Lt9j`; его нельзя считать доказанным Media3 MediaSource.

Также обнаружено:

- `M0() → Lwzi` — current-item accessor.
- `Lwzi` — модель Яндекса, не Media3 MediaItem.
- Не доказано, что тот же Java object, который возвращает `M0()`, передаётся в `Lyzt.y/U`.
- `Lt9j` имеет 19 descendants; `Lv38` — 40; `Le48` — 17 Factory implementors и 33 вызова `Le48.a() → Lm48`.
- Реальная Media3 MediaSource/DataSource adapter boundary и decoder prepare пока не доказаны.
- `Lo4y.c` имеет один прямой статический вызов из `Llky.invokeSuspend`, ordinal 361; его `Lwzi` приходит из `Lo4y.d(Ljgv;) → Lwzi`. Это ещё не доказательство выполнения ветки во время playback.
- Общий player-call collector переполнился: 1,601 вызов, 1,200 сохранено, 401 overflow. Следующий аудит должен собирать точечные методы, а не полагаться на неполную выборку.

## Immediate next task

Продолжи именно с последней найденной границы. Не возвращайся к старым экспериментам с PCM, AudioTrack, вторым плеером или поздней подменой.

1. Расширь read-only DEX audit и сохрани полные тела/вызовы для:
   - `Lq9j.c`
   - `Lyzt.y/U/f1/R0/S0/V0`
   - `Lfxc.E1/M1`
   - соответствующих делегаторов `Lro7`
   - полной иерархии и методов `Lwxo`.
2. Выясни, что именно `Lfxc.E1` передаёт внутреннему engine и где Yandex `Lt9j/Lwxo` превращается в фактический MediaSource/период.
3. Докажи идентичность одного и того же `Lwzi`: current-item `M0()` → setter `Lyzt.y/U` → `Lq9j.c`. Учитывай queue generation, Next/Previous и seek. Не подменяй object identity совпадением URI или названия.
4. Проследи тот же Factory/source object по цепочке `Le48 → Lm48 → Lha4 → Lv38` до реального DataSource open/read/close, включая Range и seek.
5. Сравни все пять `Lnro.<init>` caller routes: `Lal8.c`, `Lmro.c`, `Lo4y.a`, `Lo4y.b`, `Lo4y.c`. Не выбирай `Lo4y.c` только потому, что его путь уже подробно исследован.
6. Найди decoder-facing prepare/period boundary и докажи прохождение туда того же выбранного source.
7. Только после полной цепочки идентичности выбирай source-first hook и подключай ChromaSync Proxy. Затем consolidated JVM + Android 13 ARM13 gates и одна осмысленная private APK для Honor 50.

## Preservation / authorization

- BETA74 остаётся основной runtime baseline.
- BETA48 NAV68 — единственная подтверждённая акустическая подмена; архив не трогать.
- Standing owner authorization от 02.12.2026 уже разрешает подписанные загрузки, DEX-анализ, CI/workflows, Android code/tests, ChromaSync integration и private APK builds. Не спрашивай повторное разрешение на эти рутинные шаги.
- Не устанавливай APK на телефон сам, не переустанавливай приложение, не очищай данные, не трогай пользовательские данные, не публикуй APK, не меняй main/stable, production, Windows, OTA или backend.
- Никакого PCM/AudioTrack, второго плеера, собственного декодера, позднего mixing, ручной синхронизации seek/clock или ослабления Track/MediaItem/queue identity checks.
- Не объявляй задачу решённой по одному успешному CI или статической совместимости типов. Нужна полная цепочка до реального source/prepare и затем проверка на Honor 50.

Работай самостоятельно в рамках этого разрешения. Коротко сообщай фактический результат каждого этапа и сохраняй доказательства в документации.
