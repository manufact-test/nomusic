# CELIKOM Android A1 — первое сообщение для следующего чата (02.12.2026, CI #26)

Продолжаем разработку **CELIKOM Android A1**. Это прямая передача от предыдущего чата. Не начинай исследование с нуля, не повторяй завершённые эксперименты и не теряй найденные рабочие версии.

## Репозиторий и baseline

- GitHub: `manufact-test/nomusic`
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Последний analyzer/source commit перед этим documentation commit: `3d1afb732d946af65e34bdf30645fd5786f7de9b`
- Runtime baseline: BETA74 `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`
- BETA48 NAV68 — единственная подтверждённая акустическая подмена; архив не трогать.

Сначала проверь фактический HEAD ветки. Документационный коммит может быть новее analyzer commit.

## Обязательно прочитай

1. `docs/android/NEXT-CHAT.md`
2. `docs/android/A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md`
3. `docs/android/A1-170GPR-LO4Y-CALLER-FACTORY-PLAYER-TRACE-20261202.md`
4. `docs/android/A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md`
5. `docs/android/A1-170GPR-SEMANTIC-HOOK-CANDIDATE-MATRIX-20261201.md`
6. `docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md`
7. `docs/android/A1-OWNER-STANDING-AUTHORIZATION-20261202.md`

## Последний успешный проход — CI #26

- Workflow: [#46870699309](https://github.com/manufact-test/nomusic/actions/runs/46870699309) — **SUCCESS**.
- Sanitized artifact: `#15598775487`, `celikom-a1-yandex-170gpr-source-adapter-boundary`.
- Analyzer/source commit: `3d1afb732d946af65e34bdf30645fd5786f7de9b`.
- Пять официальных ARM64 splits и шесть DEX проверены; 230,533 method bodies просканированы.
- Сохранён только sanitized JSON. Publisher APK/XAPK/DEX удалены.
- CELIKOM runtime не менялся, APK не собирался, телефон владельца не затрагивался.
- Повторно скачивать тот же пакет и повторять CI #26 не нужно. Сначала используй artifact #15598775487.

## Что нового доказано

1. **MIME → MediaSource factory route:** `Lal8.c(Wzi) → Lxkw.Q(Uri,String) → Lm98.i(int) → Lq9j.c(Wzi) → Lt9j`. В `Lm98.i` обнаружены ссылки на Media3 RTSP/HLS/SmoothStreaming/DASH factories и wrappers `Lxk8/Lwk8`. Это статическая цепочка, а не доказательство активной ветки во время playback.
2. **DataSource factory wrappers:** `Lkc6.a()` вызывает delegate `Le48.a() → Lm48` и создаёт один из трёх wrappers: `Lkg8`, `Lyx6`, `Llc6`. Packed-switch keys 0/1/default уже декодирован. Точное соответствие ключей wrappers и identity с Factory, переданным в `Lnro`, пока не доказаны.
3. **Lnro → Period → DataSource:** `Lnro.o` читает сохранённое поле `Le48` (token `2edd230a807c98aeb9d3`), получает `Lm48` через `Le48.a()` и передаёт его в `Lkro`. `Ltmi.i` создаёт period, затем вызывает prepare.
4. **Open/read/close:** `Lkro.D → Lhro → Lttt`; `Lttt` использует один `Lm48` field для open (`Lm48.b`), read (`Lv38.read`) и close (`Lm48.close`). CI доказал этот статический путь.
5. **Player delegate:** current-item `M0()` и source setter используют один engine delegate. Но точная identity одного Java `Wzi` от `M0()` до setter пока не доказана.

## Что всё ещё НЕ доказано

- тот же selected `Wzi` object от `M0()` до `Lyzt.y/U` и `Lq9j.c`;
- что исследованный `Lal8/Lnro` путь действительно активен во время playback;
- что `Lkc6` — тот же DataSource Factory, что поле `Le48`, переданное из `Lal8` в `Lnro`;
- identity выбранного Factory/DataSource через реальный playback;
- concrete selected Media3 adapter;
- strict pre-decoder prepare boundary;
- точка для source-first hook.

Proof flags: `selected_track_or_mediaitem_identity_proven=false`, `active_playback_invocation_proven=false`, `factory_to_datasource_identity_proven=false`, `media3_source_adapter_found=false`, `pre_decoder_prepare_boundary_proven=false`, `hook_callsite_selected=false`.

**Не выбирай hook и не подключай Proxy по одному статическому совпадению.**

## Следующая конкретная работа

1. Открой artifact #15598775487 и разреши packed-switch `Lkc6.a()`: свяжи targets 0/1/default с конкретными `Lkg8/Lyx6/Llc6` constructors. Затем проверь, является ли `Lkc6`, созданный в `Lal8.<init>`, тем же объектом, что stored `Le48` field token `34b0edd5cc75db7adc6a`, который `Lal8.c` передаёт в `Lnro.<init>`. Не предполагай, что они одинаковы.
2. Проследи `Lm98.i → Lwk8/Lxk8` до реального Media3 factory/source и установи, где именно Yandex `Lt9j/Lwxo` превращается в фактический engine input.
3. Докажи same-object `Wzi` от current-item `M0()` через `Lyzt.y/U` и `Lq9j.c`. Теперь same engine delegate доказан, но object identity — нет.
4. Исследуй `Lfxc.E1/M1`, полный `Lwxo` и `Lro7` delegators.
5. Заверши непрерывную цепочку selected source → Factory → DataSource → Period → strict pre-decoder prepare. Только после этого выбирай source-first hook и подключай dormant ChromaSync Proxy.

## Разрешение и ограничения

- Standing owner authorization от 02.12.2026 уже разрешает обычные signed-source downloads, DEX analysis, CI/workflows, Android code/tests и private APK builds. Не спрашивай повторное разрешение на рутинные шаги.
- BETA74 не менять без необходимости; BETA48 NAV68 архив сохранить.
- Не устанавливать APK самостоятельно, не переустанавливать приложение, не очищать данные, не трогать пользовательские данные, не публиковать APK, не менять main/stable, production, Windows, OTA или backend.
- Запрещены PCM/AudioTrack, второй player, собственный decoder, late mixing, ручная синхронизация seek/clock и ослабление Track/MediaItem/queue identity checks.
- APK пока не нужен: сначала докажи всю цепочку. Не делай серию бессмысленных диагностических APK.

Работай самостоятельно в рамках standing authorization. Коротко сообщай фактический результат каждого этапа и сохраняй доказательства в документации.
