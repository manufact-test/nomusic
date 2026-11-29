# CELIKOM Android A1 — NEXT CHAT (30.11.2026)

> ## 🔴 ОБЯЗАТЕЛЬНЫЙ АРХИТЕКТУРНЫЙ ЗАПРЕТ — ЧИТАТЬ ПЕРВЫМ
>
> **ОДИН штатный плеер Яндекса; CELIKOM выбирает полноценный разрешённый альтернативный источник ДО подготовки/старта декодера.** Яндекс сам выполняет воспроизведение, Pause/Next и Seek. **НЕЛЬЗЯ** дорабатывать позднюю PCM/AudioTrack-подмену до full-track, писать свой seek, запускать второй плеер/эквалайзер, смешивать или синхронизировать потоки, «кидать звук по разным хукам». Сначала одно доказанное место выбора source + codec/Range/позиция и одна проверка. Если alternate не готов вовремя — оригинал на **весь** текущий play без прыжка через 3с. Это решение владельца от 30.11.2026, НЕ менять в следующих чатах.
>
> **Подробный обязательный контракт:** [A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md](A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md). **Никакого отдельного плеера. Никакого PCM-костыля вместо штатного source-first.**

**Repo:** `manufact-test/nomusic`; только ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Не трогать Windows/main/stable/OTA/production, не публиковать owner draft, не трогать BETA48 archive.

## 30.11 — source-first: подписанный original Descriptor → Exo Factory → Progressive child, READ-ONLY

- В исходном, оригинально подписанном Yandex 2025.10.4 XAPK (SHA256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`) выполнен узкий точный DEX-аудит: `download2/o.while(...):LQAa` (строитель descriptor), `download2/exo/c.for(...LQAa...):LOr2$a` (Exo factory), `LlLb.if(...LQAa;LOf6...):LIr8` (progressive child). Используется существующее доказательство `LcA9 → LiLb → ExoPlayer`, повторный общий DEX-поиск запрещён.
- CI [#46313280680](https://github.com/manufact-test/nomusic/actions/runs/46313280680) и [#46313389088](https://github.com/manufact-test/nomusic/actions/runs/46313389088) SUCCESS, настоящие signer/hash, 6 DEX и исходные методы; 3 parser unit tests PASS. `LQAa` содержит 6 полей; исходная внешняя фабрика читает 2 поля descriptor, progressive child читает 3 поля. Дескриптор **не является одним URL**. Типовое совпадение полей не доказывает совпадение точного field ref; дополнительная проверка в CI [#46313471611](https://github.com/manufact-test/nomusic/actions/runs/46313471611).
- Код: `android/native-yandex-hooklab/ci/a1_source_first_descriptor_proof.py`; тест и отдельный `android-a1-source-first-descriptor-proof.yml`. Только read-only signed audit: НЕ runtime patch, НЕ owner APK, НЕ работающее seek. **Звуковые hooks, источник BETA56, backend, signer, main, Windows не изменены.**
- Доказанный блокер для следующего production изменения: прежний `RetryingBalancingDataSource.if(LUC2;)`/ `NativeExoAlternateByteRoute.openIfApproved` использует `UC2.else` — байтовую позицию **оригинального** источника. Нельзя автоматически применять её к другому MP3. Одновременно `NativeIssuerCodecPreference` после BETA32 намеренно всегда возвращает false — подмена одного query codecs MP3 провалилась на телефоне. Нужен **новый полноценный descriptor/media source**, выбранный upstream для того же publisher Track/Album/edition+generation, с форматом и seek/Range от альтернативного файла. До доказательства точной конструкции этот проект — `NO_GO_SOURCE_FIRST_RUNTIME`, без «давайте подключим PCM».
- Следующее **одно** исследование: точные поля `LQAa`, которые потребляют `c.for` и `LlLb.if`, и их связь с native `Of6` MediaItem и codec/seek metadata. Затем только узкая actual source-first подмена **до** prepare. Поздний PCM никогда не развивать до full-track.

## Фактически достигнуто

- **BETA56 NAV76 (`ef004727e9f0f41c1cf4841ac63c76c1229356b1`)** — первая реальная **слышимая** альтернативная песня в штатной Яндекс.Музыке на Honor 50, лично подтверждена владельцем. Путь звука до штатного AudioTrack доказан; полная source-first подмена **не** доказана.
- **Ошибки:** холодный старт ~3 с оригинал, затем писк и alternate начинает заново с 0. Повтор после Next уже с первой секунды (вероятно кэш, не доказано). Перемотка подмены не работает.
- BETA56 намеренно использует `PCM_ONLY_ORIGINAL_EXO`: Exo original encoded bytes остаются неизменными, alternate только 12-секундный PCM в AudioTrack после загрузки. Лог `START_POSITION=FIRST_PCM_READY_WRITE`. Именно это **нельзя расширять** до полнотрекового решения.
- Приватный TXT `CELIKOM-A1-Diagnostics-1795987338923.txt`, НЕ коммитить. `OWNER_RESOLVE_APPROVED=ONE`, `SIGNED_AUDIO_READY=ONE`, `SIGNED_MPEG_READY=ONE`, `PCM_ONLY_ORIGINAL_EXO=ONE`, `ACCEPTED_PCM_CONTRAST=LARGE`, `FAILED_WRITES=0`. Успех звука установил владелец, а не только счётчики.
- Тест: «Как в 2010» — Татем, Ямыч Восточный Округ, кандидат Yandex ID `132465315`; exact issuer ID+current source+album/edition/selection generation обязательны. Другие песни/версии по названию не подставлять. Подписанный grant разрешён на устройстве; не путать с глобальной серверной маппинг-гарантией.
- BETA56 signed APK (CI JVM+ARM13 SUCCESS, run `46309981926`): https://github.com/manufact-test/nomusic/releases/download/untagged-4c8faac1cc2091afddfc/CELIKOM-A1-RAMIL-AU-BETA56-HONOR50-20261129.apk . SHA256 `7ef65e17c218d20673dbb077ef8c0cefc65fb76cc5c9af70ad674375b984f96a`. Непубликованный draft, владелец может установить как UPDATE_EXISTING. Это контрольная версия, **не** окончательная подмена.
- BETA48 NAV68 архив `archive/android-a1-beta48-nav68-acoustic-positive-20261129` неизменен: писк 700мс 1000Hz, но не полноценная музыка. BETA49–53 не слышны, BETA54 только писк, BETA55 писк/перемотка FAIL. Сохранять историю; **не начинать звуковую диагностику с нуля**.

## СЛЕДУЮЩАЯ РАБОТА — только source-first, без scattershot

1. **Разобрать уже существующую ветку** `FileInfoApi @Query(trackId) → original source setter → Exo source factory/MediaSource/period → DataSource.open/renderer.prepare`, а не придумывать новые точечные AudioTrack-подмешивания. Уже есть `NativeEarlySourceLifecycleBridge`, `NativeExoAlternateByteRoute`, `NativeIssuerCodecPreference` и документированные DEX/phone наблюдения. См. архитектурное правило.
2. Установить **одну конкретную точку**, где ДО первого play можно заменить одновременно **источник+codec+длительность+Range/seek semantics** для той же track/edition/generation. Старый `NativeExoAlternateByteRoute` подменял encoded MP3 bytes, но при исходном AAC/другом битрейте старые byte offsets не соответствуют alternate; BETA31/32 codec mismatch, BETA55 seek FAIL. Нельзя просто включить это назад. Утверждение «этот источник выбран текущим decoder» требует проверяемого доказательства, не только удачного `open/read`.
3. **Узкая гипотеза + проверка** в JVM и штатной ARM13 среде: оригинальный проигрыватель сам открывает и перематывает **целый** alternate; при поздней готовности играет только оригинал на весь запуск. Если не подтверждено — остановка с точным блокером и NO-GO, не подсунуть PCM «чтоб услышать».
4. После прохода gate собрать одну подписанную owner APK с подтверждёнными подписью, SHA, прямой ссылкой. Только владелец на Honor 50 подтверждает холодный старт, повтор, seek и Next. **Не объявлять фикс до проверки.**

**Не делать:** второй/свой плеер, эквалайзер/DSP, PCM-замена вместо source-first, ручная синхронизация/seek, попытки «все выходы сразу», хаотичные хуки, массовые диагностические APK, публикация draft, смешивание оригинальных и альтернативных байт при seek, изменение бэкенда и чужих веток.

**Коммуникация:** кратко по-русски — что сделано, что доказано, что сломано, следующий конкретный шаг. Не выдавать отчёты за работу. Прямая APK ссылка только когда файл реально проверен.
