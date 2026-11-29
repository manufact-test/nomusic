# CELIKOM A1 — source-first широкая матрица, 30.11.2026 (BETA57)

**Ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. **Контрольная APK:** BETA57 NAV77, исходники `6ab157f1f5d0869db2e9b4bc953be26f50253754`, GitHub Actions `46314922377` SUCCESS. **Honor 50 TXT получен 30.11.2026:** итог в [CELIKOM-A1-BETA57-NAV77-PHONE-BATCH-RESULT-20261130.md](CELIKOM-A1-BETA57-NAV77-PHONE-BATCH-RESULT-20261130.md). Никакие звуковые результаты не приписывать CI.

## Подтверждённое по коду и предыдущим независимым проверкам

- BETA57 имеет восемь существующих read-only точек `S01_FILEINFO`, `S02_DESCRIPTOR`, `S03_FACTORY`, `S04_CHILD_SOURCE`, `S05_PLAYER_SETTER`, `S06_PERIOD_PREPARE`, `S07_DATASOURCE_OPEN`, `S08_RENDERER`. `NativeSourceBatchTrace` хранит только weak Java identities, ограниченные history/epoch и экспортирует `UNVERIFIED_SESSION` при отсутствии exact issuer ID. Не превращать `SEEN` в доказательство той же session; `SAME_SELECTION` **не доказывает alternate decoder input**.
- Подписанный original 2025 DEX: `LQAa` имеет 6 полей; точная фабрика `c.for` читает 2, `LlLb.if` читает 3; один **общий точный field-ref**. Старый `UC2.else` — позиция исходного файла, **не** универсальный seek для alternate. `NativeIssuerCodecPreference` намеренно возвращает false после BETA32/BETA33.
- BETA56 — подтверждённая акустика, но поздняя PCM-подмена и сломанный seek; категорически не развивать. Никакого второго плеера или новых hot-path hooks.

## 16 независимых проверок одного source-first направления

`PASS_STATIC` = только подписанная структура/сигнатура/текущий Java код, **не тест на телефоне**. `UNKNOWN` = нет полного доказательства, не разрешено включать подмену. `FAIL_STATIC` = конкретная проверка не сошлась.

| ID | Проверка | Источник / критерий | До нового CI |
| --- | --- | --- | --- |
| H05 | Все 6 объявленных полей QAa | Signed DEX class data, полный перечень типов без значений | PASS_STATIC (ранний DEX audit) |
| H06 | Записи в QAa в original builder/constructor | Exact method field read/write, без предположений по именам | UNKNOWN |
| H07 | 2 exact QAa field-ref в Exo factory | Signed `download2/exo/c.for` | PASS_STATIC |
| H08 | 3 exact QAa field-ref в child factory | Signed `LlLb.if` | PASS_STATIC |
| H09 | Один и тот же field-ref на обоих этапах | Пересечение точных field tuple, не только типов | PASS_STATIC |
| H10 | Of6 на границе child | Сигнатура метода `LlLb.if(... LOf6 ...)` | PASS_STATIC, только структура |
| H11 | QAa constructor/producer покрывает все metadata alternate | Сопоставление writers и читаемых полей QAa | UNKNOWN |
| H12 | Codec/extractor выбран под alternate | Signed native factory + реальный decoder config | UNKNOWN |
| H13 | Duration/timestamp seek-index принадлежат alternate | Metadata и seek-map `MediaSource/MediaPeriod` | UNKNOWN |
| H14 | Range первого open относится к alternate | Scoped DataSource + правильный DataSpec выбранного ресурса | UNKNOWN |
| H15 | Точный original UC2 byte-position | Signed `a1_private_uc2_dataspec_position_contract.py` | PASS_STATIC |
| H16 | Alternate не наследует original byte-offset | Полный новый source/seek contract | UNKNOWN; старый путь H03 REJECT |
| H17 | Issuer track+album/edition+epoch тождественны setter | BETA57 S01/S05 + creator/issuer | UNKNOWN: constructor fallback, issuer @Query target не наблюдался |
| H18 | Prepare относится к selected period, не prefetch | BETA57 S05/S06 + period identity | UNKNOWN: S06 same original source, active/current ещё не доказан |
| H19 | Renderer текущего периода использует selected source | BETA57 S07/S08 + active current-period | UNKNOWN: S08=MISSING, strict current read не подтвержден |
| H20 | Нативные seek/Next/repeat корректны | Один stock Yandex Player на Honor 50, затем source-first candidate | UNKNOWN |

**Новая CI-проверка:** `android/native-yandex-hooklab/ci/a1_source_first_wide_lineage.py` через ту же pinned signed 2025 XAPK, второй беззвуковой scoped анализ QAa/Of6/UC2, единый JSON с метками H05–H20. Выводит анонимизированные слоты QAa и направления reads/writes; не выводит строки, field names, URL, токены, аудио или сырые байты. Фактический результат CI появится после push; до SUCCESS статусы таблицы выше отражают *старые* подтверждения и честные UNKNOWN.

**Запреты на повтор:** H01 late PCM (BETA56) REJECT, H02 запрос только MP3 codec (BETA32/BETA33) REJECT, H03 замена MP3-байтов под original `UC2.else` (BETA55) REJECT. H04 полный descriptor/source-first остаётся UNKNOWN/NO-GO до доказательства полей, codec, duration, Range, seek и active Period. Бета57 — оригинальный звук, не source-first замена.

**Дальше:** TXT разобран: S01/S03/S04/S05/S06/S07 SAME_SELECTION, S02/S08 MISSING; S01 базируется на original constructor fallback, не на attested Retrofit issuer @Query. Сопоставить с результатом подписанного широкого CI. Пока `source_first_ready_to_ship=false` — **не делать** новую акустическую APK.
