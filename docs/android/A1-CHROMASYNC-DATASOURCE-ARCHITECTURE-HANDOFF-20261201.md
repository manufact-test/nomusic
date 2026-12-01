# CELIKOM Android A1 — ChromaSync DataSource architecture handoff
Дата: 01.12.2026

## 1. Точка сохранения

Репозиторий: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Технический HEAD до документационных handoff-коммитов: `12a4f70f3138e155cfcd087e42e057814135f0ee`. Последующие коммиты этой передачи меняют только документацию; перед новыми правками всегда проверь фактический HEAD ветки.  
Последний подтверждённый CELIKOM Android source baseline: BETA74, `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.

**Главное направление работы изменено:** теперь основной исследовательский путь — восстановить и перенести в CELIKOM доказанную архитектуру ChromaSync, а не продолжать изобретать собственный аудиомеханизм или бесконечно исследовать Яндекс в отрыве от работающего конкурента.

Это исследование пока read-only/static. Реальная подмена аудио через перенесённую архитектуру в CELIKOM ещё не реализована и не доказана. Новая APK владельцу не выпускалась, телефон в этих CI не использовался, ChromaSync не устанавливался и не запускался.

После BETA74 в ветке есть изменения лабораторных аудитов и тестов. При сравнении BETA74 с текущим HEAD обнаружено изменение только read-only диагностического `NativeSourceBatchTrace` и его JVM-тестов в `exit-callsite-witness-module` для правильной вложенной Child → Factory chronology. **Рабочий CELIKOM audio-substitution runtime не был заменён на новую реализацию ChromaSync.** Не путать диагностическую правку с готовой подменой.

## 2. Сначала прочитать

1. Этот документ — текущая передача по ChromaSync.
2. `docs/android/NEXT-CHAT.md` — актуальная точка входа.
3. `docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md` — неизменные архитектурные ограничения.
4. `docs/android/A1-SIGNED-ALBUM-PROVENANCE-AND-S08-CHRONOLOGY-HANDOFF-20261201.md` — предыдущая линия Track/Album/S08. Её доказательства сохранить, но сейчас это не главный маршрут реализации.

## 3. Что именно исследовано

### Артефакты и provenance

- Конкурент: `ChromaSync-Clone-3.0.1.apk`, размер 102,572,843 bytes, SHA-256 `4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d`.
- Встроенный `assets/lspatch/origin.apk`: Yandex Music `2025.10.4 #120.1rur`, 6 DEX; SHA-256 origin APK `d54e58c6b7720a2d161758f41ce8d3c08d7d5cc6e9587b3976383ee2f829905b`.
- Отдельная подписанная сборка для сравнительного анализа: Yandex Music `2025.10.4 #120.1gpr`, XAPK 45,961,661 bytes, SHA-256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`, 16 split APK / 6 DEX; официальная подпись проверена.
- Целевая сборка текущего BETA74: Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`. Её точная подписанная сборка **ещё не прошла cross-reference аудит** — см. раздел 7.

### Восстановленная архитектура конкурента

Статический анализ DEX показывает не поздний PCM/audio sink injection, а подмену источника данных внутри штатной цепочки воспроизведения Яндекса.

Основные элементы, уже обнаруженные в DEX:

- `Lc/pr` — подготовка reflection по классам/методам через ClassLoader; в `Lc/pr.a` обнаружен вызов `java.lang.reflect.Proxy.newProxyInstance()`.
- `Lc/rr` — регистрация LibXposed перехватчиков; также проверка локального файла (существование, доступность для чтения, размер).
- `Lc/mr` — обработчик Xposed Chain: получает исходные аргументы штатного вызова, работает с `mediaItem` и `dataSourceFactory`, формирует изменённые аргументы и передаёт их через `Chain.proceed(args)`.
- `Lc/nr` — обработчик/обёртка Factory Proxy, который создаёт источник для локального файла.
- `Lc/or` — обработка файловых операций DataSource.
- `Lc/g1` — хранит локальный File и состояние RandomAccessFile.
- `Lc/w9` — локальный файл и `Uri.fromFile()`.

Подтверждённая конструкция двух уровней:

1. Штатный Yandex ExoPlayer получает подменённый `DataSource.Factory` через Xposed Chain.
2. Factory Proxy реализует интерфейс `CC2$a`.
3. При создании DataSource возвращается второй Proxy, реализующий `CC2`.
4. `CC2` — контракт DataSource; чтение `read(byte[], offset, length)` наследуется через `LvC2`.
5. Файловый обработчик использует `RandomAccessFile` для read/seek/length/close и проверок EOF/диапазона.

Важная точность по интерфейсам: `LOr2$a` — обнаруженная конкретная реализация Factory-интерфейса `CC2$a`; её `for()` возвращает `CC2`. Не путать интерфейс Factory, интерфейс DataSource и конкретную фабричную реализацию.

В DEX также найдена связка идентичности/материализации альтернативного файла:

- `Lc/tm`: `finalFile`, `partialFile`, `opaqueHandle`, operation ID.
- `Lc/qr`: реальный File, исходный Track, duration.
- `Lc/ly`: связь исходного и локального трека — `donorTrack`, `localId`, `modifiedTrack`, `queueItem` и другие поля.

Это показывает, что конкурент отдельно связывает исходный трек, локальную аудиозапись и очередь. Не сводить механизм к одной Proxy: важны обе Proxy-границы, file bridge и сохранение identity.

## 4. Что уже доказано сравнением RUR ↔ GPR

Последний зелёный полный dual-host cross-reference — [CI #50](https://github.com/manufact-test/nomusic/actions/runs/46702347448), commit `83195ee55a42b5c70fa88b96918d9ad6f705ed34`.

Проверялись встроенный Yandex `#120.1rur` из ChromaSync и подписанный Yandex `#120.1gpr`.

Результаты CI #50:

- Все 35/35 фиксированных классов-кандидатов присутствуют в обеих сборках.
- 6 DEX в каждой сборке; 4 DEX побайтово идентичны.
- 327 общих сигнатур методов; 0 методов только в одной из сборок.
- 304 общих candidate method bodies: 286 с одинаковым instruction body hash, 18 с различиями.
- Все 18 изменившихся методов успешно трассированы в обеих сборках: нет пропущенных или обрезанных трасс.
- Для всех 18 семантическая последовательность вызовов, обращений к полям, ветвлений/констант и ссылок на типы совпала.
- Профили классов, объявленные поля, access flags и field-reference sets совпали.
- Полный DataSource.Factory / DataSource контракт присутствует в обеих сборках.
- Три метода, на которые указывает анализ hook registration, найдены в обеих сборках:
  - `LOxa;->goto(LyEa;)Ljava/lang/Object;` — PASS_BYTE_IDENTICAL.
  - `LVN7;->if(LaC7;)LAA4$d;` — PASS_BYTE_IDENTICAL.
  - Child `LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;` — instruction bytes различаются, но полная bounded semantic trace совпадает: PASS_SEMANTICALLY_IDENTICAL.
- Итоговый статус: `STATIC_HOOK_AND_SOURCE_FACTORY_PATH_COMPATIBLE_ACROSS_RUR_GPR`.

Ограничение результата: это статическая совместимость проверенных точек в двух сборках #120. Это **не** runtime proof и **не** доказательство, что целевой BETA74 host #170gpr уже совместим.

CI #50 зафиксировал `read_only=true`, `runtime_playback_verified=false`.

## 5. CI история и текущая блокировка

- [CI #50 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46702347448): завершён полный статический ChromaSync ↔ Yandex #120.1gpr cross-reference.
- [CI #51 — FAILURE](https://github.com/manufact-test/nomusic/actions/runs/46702791268): остановился на получении точной целевой версии #170gpr.
- [CI #52 — FAILURE](https://github.com/manufact-test/nomusic/actions/runs/46703222298): та же блокировка при скачивании #170gpr.

Текущий скрипт `tools/android-native-gate1/audit_gpr_aptoide_once.py` запрашивает точный versionCode `24026531` через version-pinned Aptoide API. API вернул HTTP 404. Скрипт намеренно fail-closed и не подменяет требуемую версию другой сборкой.

Это проблема получения точного APK, а не отрицательный результат сравнения классов или методов. Но пока точный #170gpr APK не получен, совместимость с реальной целевой версией BETA74 не подтверждена.

## 6. Следующий порядок работы

1. Получить **именно** Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, из проверяемого источника. Не подменять его #120.1gpr, другой версией или APK с похожим именем.
2. До анализа проверить package/version/versionCode, криптографическую подпись официальным Yandex signer и целостность APK; сохранить SHA-256 и provenance в отчёте. Не ослаблять проверку подписи ради прохождения CI.
3. Повторить текущий workflow [ChromaSync static audit](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-chromasync-module-static-audit.yml). Проверить именно отдельный отчёт `#170gpr cross-reference`: классы, hook target signatures/semantics, Factory/DataSource contract и точные отличия.
4. Только после успешного статического сопоставления переносить найденную схему в существующий CELIKOM Native Hook Lab: перехват штатного Factory аргумента, Factory Proxy, DataSource Proxy, локальный file bridge. Сохранить штатный Yandex ExoPlayer и штатное управление плеером.
5. Проверить контракт чтения/перемотки/закрытия и lifecycle: open, read, seek, EOF/range, close, повторное создание источника, переключение трека, Next/Previous, pause/resume, cancel/release. Отдельно проверить точную identity связь исходного Track/MediaItem/queue item и локального файла.
6. Делать пакетную реализацию и regression suite, а не выпускать серию APK по одной гипотезе. Любой runtime тест — отдельный этап после статической совместимости и JVM guards.

## 7. Что пока НЕ доказано

- Что целевой Yandex #170gpr имеет те же точные hook points и DataSource contracts: CI #51/#52 не дошли до этого сравнения.
- Что Proxy Factory и Proxy DataSource успешно проходят весь runtime lifecycle в #170gpr.
- Что локальный файл реально принимается штатным Yandex ExoPlayer и декодируется вместо оригинала.
- Что seek/range/EOF/cancel/track switching работают без регрессий.
- Что CELIKOM уже перенёс или реализовал механизм конкурента.

Не объявлять работу завершённой до runtime доказательства на целевой сборке.

## 8. Неизменные ограничения

- Никакого отдельного плеера: остаёмся внутри штатной цепочки Yandex.
- Не использовать PCM injection, AudioTrack, эквалайзерный обход, late mixing или замену аудио после декодера.
- Не менять audio routing и не обходить source admission через grant/prepare/decode.
- Не ослаблять Track/MediaItem/queue identity checks; не использовать title/latest/global lookup вместо точной связи.
- Не менять `main`, `stable`, Windows, OTA, backend или production в рамках этого исследования.
- Не публиковать owner-only drafts; не трогать телефон и не запрашивать новую APK для статического этапа.
- Сохранить предыдущие Track/Album/S02/S08 исследования как доказательную историю. Они не удаляются, но ChromaSync DataSource architecture сейчас — главный маршрут.

## 9. Рабочие файлы

- `android/native-yandex-hooklab/ci/audit_chromasync_module.py` — read-only разбор модуля ChromaSync.
- `android/native-yandex-hooklab/ci/audit_chromasync_yandex_crossref.py` — сравнение встроенного Yandex и подписанного host APK.
- `android/native-yandex-hooklab/tests/test_chromasync_module_audit.py` — тесты module audit.
- `android/native-yandex-hooklab/tests/test_chromasync_yandex_crossref.py` — тесты dual-host cross-reference.
- `.github/workflows/android-a1-chromasync-module-static-audit.yml` — полный статический workflow.
- `tools/android-native-gate1/audit_gpr_aptoide_once.py` — текущий fail-closed источник точного #170gpr; сейчас блокируется HTTP 404 на pinned metadata endpoint.

Точка передачи: текущий HEAD `12a4f70f3138e155cfcd087e42e057814135f0ee`; последняя доказанная зелёная статическая совместимость — CI #50 для RUR ↔ #120.1gpr; ближайшая задача — получить и проверить точный #170gpr, затем перенести двухуровневый Proxy/DataSource механизм в CELIKOM.
