# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Актуально: 2026-11-29.

## Состояние

**BETA44 NAV64 — NO_GO** на Honor 50, владелец подтвердил отсутствие подмены. BETA45 NAV65 в сборке, результат не подтверждён. BETA43 также NO_GO.
Диагностика: `CELIKOM-A1-Diagnostics-1795954686117.txt`, маркер `A1_TRACKID_BETA43_NAV63_TRANSPORT_PERIOD_ORDERED_DIAGNOSTIC_20261129` (стр. 544 по нумерации строк TXT).

Сборка: `d57bb34fa81c503bdf0ddfc5d8769f2561b512a0`.
CI: [owner export #46259525218](https://github.com/manufact-test/nomusic/actions/runs/46259525218), [JVM #46259525194](https://github.com/manufact-test/nomusic/actions/runs/46259525194), [ARM differential #46259525250](https://github.com/manufact-test/nomusic/actions/runs/46259525250) — SUCCESS. ARM gate проверяет запуск, не звук.
[Приватный draft BETA43](https://github.com/manufact-test/nomusic/releases/tag/untagged-822ce6ebb9682dde5637), SHA-256 APK `0bd470ece30f0c097d126bd8a52231c69800ca9683def2d675d31ba83d9e06ec`.

## Новые факты BETA43

- Ordered trace (строки 618–662): DROPPED_EVENTS=0; ранние AAC config/play и 13 LIVE_PERIOD_NO_READ_WITNESS (до единственного arm).
- SEQ 29–40: PREFETCH_STARTED → setter → grant → EXACT_PREPARE → DECISION_ALTERNATE → DATASOURCE_ARMED → AUDIO_OPEN.
- SEQ 41–30811: 30 771 положительный AUDIO_READ (вызовы, не байты и не PCM); SEQ 30812 ALT_CLOSE; 30813–30819 новый setter/grant/prepare/decision; 30820–30825 AAC config/start/AudioTrack play. Второго arm/open нет.
- ALT_OPEN_FAILURE=NONE, ALT_READ_FAILURE=NONE, OWNER_AUDIO_RANGE_REJECTED=NONE; общий EXO_IO_FAILURE=ONE без атрибуции к альтернативе.
- FIRST_OPEN_PLAYER_SOURCE_BINDING_MATCH=ONE, FIRST_OPEN_COMMITTED_LINK_SAVED=ONE; LIVE_PERIOD_SOURCE_COMMITTED_LINK_MATCH=NONE, COMMITTED_PLAYER_SOURCE_MISSING=MANY. LOOKUP_RESOLVED=FEW, но LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD=NONE.
- Все 13 наблюдений admission period относятся к периоду ДО arm. После arm нет ни одного события LIVE_PERIOD_* в ordered trace. Поэтому NONE в EXACT/OTHER не доказывает несовпадение или потерю слабых ссылок после закрытия. Общий renderer STATE2=MANY, BUFFER_EOS_ACCESS=NO_HOOK; NON_EOS=NONE.
- CODEC_CONFIG_MPEG=NONE, CODEC_CONFIG_AAC=FEW; CELIKOM_REPLACEMENT=NOT_CONNECTED.
- Вывод: подтверждён разрыв наблюдаемой последовательности между чтением и воспроизведением; ни предварительная загрузка, ни конкретная причина NO_GO пока не доказаны. Не смешивать события разных поколений: ordered trace глобальный, без привязки к одному потоку и времени.

## Что уже проверено (не повторять)

- BETA40–42: descriptor/factory/first-open guard, точный Player Source; слышимой подмены нет.
- Гонка открытия/отмены транспорта исправлена в `113136a34d4f1b5c5767046eeb23c037561e3203`; строгий HTTP suffix/EOF — `874ee133f1bcf2efb284f952c4ca7eb47f78a6b9`. RED/GREEN: [#46252794737](https://github.com/manufact-test/nomusic/actions/runs/46252794737), [#46252901627](https://github.com/manufact-test/nomusic/actions/runs/46252901627), [#46254158458](https://github.com/manufact-test/nomusic/actions/runs/46254158458), [#46254232575](https://github.com/manufact-test/nomusic/actions/runs/46254232575).
- Собственный `android/media3-signal-lab/`: [#46251741669](https://github.com/manufact-test/nomusic/actions/runs/46251741669) 368/368 PCM, read-ahead не равен текущему звуку; [#46254232573](https://github.com/manufact-test/nomusic/actions/runs/46254232573) 48/48 PCM транспорта; [#46254758188](https://github.com/manufact-test/nomusic/actions/runs/46254758188) 9/9 соответствий reading/playing period. Все SUCCESS, собственные AAC, Android 13 x86_64. Не доказательство работы стороннего приложения.
- Read-only admission witness (`cd65fe4b00402758af64942286bda4057f148ab9`, `a0ac514381979598e785c7a254466d93bb6b5005)) и bounded ordered trace включены в BETA43; проверки доступа не менялись.

## Проверка после BETA43

- В `NativeTrackIdBetaPolicy` все шесть LIVE_PERIOD входят в ordered trace; DROPPED_EVENTS=0. Но `NativeRendererStreamEvidence` вызывает observer только после eligible renderer read, совпадения selected stream/current period и повторной проверки holder/period. Отсутствие событий — отсутствие доказанного наблюдения, а не доказательство отсутствия playback. Экспорт — снимок in-memory clone MAIN, без сквозной идентичности потока.
- Host-only PCM контрпример: `python3 android/media3-signal-lab/host_trace_ambiguity.py` (Python 3 + ffmpeg). 4/4 PASS: 393 положительных чтения, 25 109 байт, одинаковая проекция trace read/close/setter/AAC, но фактический декодированный PCM 440 либо 1000 Гц; явный EOF также не виден в этой проекции. Синтетические собственные AAC, не Android playback. Commit `3621ff63d2851e8872e8dbf62adedcfc465fff4b`.
- Найден конкретный дефект покрытия BETA43: `shouldSampleRead()` разрешает максимум 8 вызовов на attach и 256 за жизнь наблюдателя; счётчики не сбрасываются на arm, причины отказа не экспортируются. `ExitCallsiteWitness` вызывает renderer observer только при sampled=true. Поэтому поздние периоды могут остаться невидимыми даже при DROPPED_EVENTS=0. Исчерпание именно в BETA43 не доказано; исходный TXT повторно прочитан, 13 событий до arm подтверждены.
- Собственный Android 13 тест `completedReadAheadThenPlayOrDiscard` — [CI #46263784489 SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/46263784489), commit `eb42a12dd748cf91dc76e333390a1cc70edb8307`. В обоих сценариях B: 294 219 байт, open=1, close=1, EOF=0, активный A=440 Гц. При выборе B получен PCM 1000 Гц без повторных open/read; при удалении B и выборе нового A — PCM 440 Гц. Reading/playing period подтверждены 4/4. Следовательно, завершённое чтение и close без EOF не доказывают ни воспроизведение, ни отмену; новый decoder может получить ранее буферизованные данные. Только собственный Media3, не доказательство подмены на Honor.
- BETA44 NAV64 (`fb73e8a39686e2c7d61bb46b22cf38afa0e08274`): по запросу владельца добавлен независимый ограниченный резерв read-only наблюдений (8 на фазу, 128 за жизнь, только после arm), причины пропуска и явный ALT_EOF. Базовый путь и admission/grant/route не менялись. [Сборка с приватным export #46265360553](https://github.com/manufact-test/nomusic/actions/runs/46265360553), [JVM #46265360600](https://github.com/manufact-test/nomusic/actions/runs/46265360600), [ARM #46265360623](https://github.com/manufact-test/nomusic/actions/runs/46265360623). Все три CI SUCCESS; APK передан владельцу. SHA-256 `ad73d4ec1a346e9086f570bcfb6984fc348849c6f4c311898c841567e2392741`.

## Результат BETA44

- `CELIKOM-A1-Diagnostics-1795958214717.txt`, маркер BETA44 NAV64 (стр. 674). Ordered trace 761–828, DROPPED_EVENTS=0. Однократный arm/open, 30 771 положительный read, close, ALT_EOF=NONE; нового arm/open нет. Ошибок открытия, чтения и общего EXO_IO_FAILURE нет.
- BASE_READ_ATTACH_LIMITED=MANY, BASE_READ_SESSION_LIMITED=NONE; резерв отработал: 5 окон, 12 NOT_SAMPLE, 8 STARTED witness, 12 PERIOD_UNVERIFIED. В 8 наблюдениях (SEQ 30831–30846, после AAC start и AudioTrack play) классификация LIVE_PERIOD_OTHER_SOURCE_OTHER, ни одного EXACT. Это впервые подтверждает несовпадение наблюдавшихся объектов периода и источника с историей допуска; не доказывает, что это тот же логический трек или что PCM альтернативы никогда не воспроизводился. EOS буфера неизвестен.
- Не повторять исправления лимита/HTTP или расширять доступ на основании этого результата. Следующий исследовательский вопрос: жизненный цикл выбранного логического элемента при пересоздании периода/источника на собственном плеере либо через разрешённый API, с проверкой реального PCM. Причина пересоздания/выбора в стороннем приложении не установлена.

## BETA45 NAV65

- `22976e770340e08c609d8017ec8109a0ff6df4b3`: ожидание grant привязано к исходному поколению setter/lifecycle; добавлен тест смены поколения и признаки PREPARE_WAIT_SUPERSEDED / DEFERRED_PENDING_AT_EXPORT. Допуск и выбор источника не ослаблены; связь гонки с NO_GO не доказана.
- CI: [owner export #46267385234](https://github.com/manufact-test/nomusic/actions/runs/46267385234), [JVM #46267385121](https://github.com/manufact-test/nomusic/actions/runs/46267385121), [ARM #46267385128](https://github.com/manufact-test/nomusic/actions/runs/46267385128). Проверить результаты и provenance перед передачей APK.

## Следующий этап

1. Только на собственном Media3 или документированно разрешённой интеграции: проверить сквозную связь загрузки, выбранного периода и PCM, различая EOF, отмену и закрытие; отдельно учитывать непройденные условия наблюдения. Не считать host-контрпример или прежние PCM-тесты доказательством работы стороннего приложения.
2. Для стороннего runtime необходим доступ к легитимному playback API/разрешённой интеграции. Не повторять NAV55–64, codec override или транспортные исправления без новых данных; не обходить защиту и не ослаблять авторизацию, подпись, identity/grant.
3. Не выпускать APK ради счётчиков. Windows, main, stable/OTA не трогать. История прежних этапов — в Git.
