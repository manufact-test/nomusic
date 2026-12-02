# First message for the next CELIKOM Android A1 chat

Продолжаем разработку **CELIKOM Android A1**. Это прямая передача текущей работы. Не начинай исследование с нуля, не повторяй завершённые проверки и не теряй доказательства.

## Главный ориентир — ChromaSync Clone 3.0.1

**ChromaSync Clone 3.0.1 — основной рабочий конкурент и архитектурный образец проекта.** Наша задача не изобретать собственную схему аудиоподмены, а восстановить механизм ChromaSync и независимо реализовать его допустимый эквивалент в CELIKOM.

В ChromaSync уже восстановлена следующая схема:
1. Lc/pr и Lc/rr готовят отражённые host targets и регистрируют три LibXposed Chain interceptor-а Lc/mr плюс отдельный Lc/w9 player-path interceptor.
2. Lc/mr получает аргументы штатного host-вызова, работает с mediaItem и dataSourceFactory, разрешает binding через Lc/rr.a, заменяет Factory argument и вызывает Chain.proceed(args).
3. Lc/pr.a создаёт dynamic Proxy.
4. Lc/nr реализует Factory Proxy и создаёт DataSource Proxy.
5. Lc/or реализует DataSource/file operations через RandomAccessFile с DataSpec position/length, read, EOF, seek и close.
6. Отдельные Lc/tm, Lc/qr и Lc/ly связывают оригинальный Track, локальный/donor Track, файл и queue item.

Три известных Chain targets в host-версии #120:
- LVN7.if(LaC7;)LAA4$d;
- LOxa.goto(LyEa;)Ljava/lang/Object;
- LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8.

Это descriptors старого host #120, не копировать их в #170. Нужен semantic crosswalk по аргументам, ролям и времени вызова.

Не своди весь механизм к одному Factory Proxy и не представляй Yandex reverse engineering как самостоятельную цель. Каждое новое исследование должно закрывать конкретную роль ChromaSync или точно названный identity gap.

## Репозиторий и baseline

- GitHub: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Перед работой обязательно проверь фактический HEAD. Последний известный code/analyzer/test checkpoint до documentation-only handoff commits: `0ac248b4d4847c115547e97db7f726594e9c3a56`. После него добавлены документационные commits; SHA из этого сообщения не считать live HEAD.
- Runtime baseline: BETA74, commit `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- BETA48 NAV68 — единственная архивная положительная акустическая версия; не трогать.
- Dedicated no-download CI #46904434382 — SUCCESS, 65 tests. Новые focused ChromaSync tests — 6/6 прошли в двух signed-source runs, но эти workflow runs красные на финальном validator assertion; см. новый addendum.
- ChromaSync Proxy scaffold уже есть, но он намеренно dormant. Proxy JVM CI #46720036619 — SUCCESS, 22 assertions.
- Standing owner authorization в A1-OWNER-STANDING-AUTHORIZATION-20261202.md разрешает обычные signed-source downloads, DEX analysis, CI, code/tests и private APK builds. Не спрашивай повторное разрешение.

## Обязательно прочитай в таком порядке

1. docs/android/NEXT-CHAT.md
2. docs/android/A1-CHROMASYNC-REFERENCE-LED-EXECUTION-PLAN-20261202.md
3. docs/android/A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md
4. docs/android/ANDROID-A1-CHROMASYNC-APK-OFFLINE-COMPARISON-20261111.md
5. docs/android/ANDROID-A1-UPLOADED-CHROMASYNC-RESEARCH-AND-TESTS-20261111.md
6. docs/android/A1-170GPR-ACTIVE-LAL8-ROUTER-DATASOURCE-TRACE-20261202.md
7. docs/android/A1-170GPR-CI29-SOURCE-RENDERER-BOUNDARY-TRACE-20261202.md
8. docs/android/A1-170GPR-SEMANTIC-HOOK-CANDIDATE-MATRIX-20261201.md
9. docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md
10. docs/android/A1-170GPR-CHROMASYNC-IDENTITY-EDGE-TRACE-20261202.md
11. docs/android/A1-OWNER-STANDING-AUTHORIZATION-20261202.md

## Последний проход — bounded ChromaSync identity-edge trace (02.12.2026)

- Added `audit_native_170gpr_chromasync_identity_edges_arm64.py`, its focused unit tests and a dedicated workflow.
- Two runs (#46941196635 and #46941711672) successfully verified the pinned publisher-signed package (5 ARM64 splits), parsed all 6 DEX files and completed the selected trace: 112 methods, 2,198 instructions, 13 timeline implementors. All six focused tests passed.
- Registered workflow run #46942407530 also ran the focused job; its broad Lo4y job was correctly skipped for the special trigger.
- All three workflow runs are **FAILURE only at the final validator**: it assumed `Lgdj.D` must write a field of exact type `[Lh5v;` with role `INSTANCE_WRITE`. The actual emitted trace did not satisfy that hard-coded assumption. Do not mark the CI green or assume the analyzer failed.
- Those reports were not retained because upload was success-only. Follow-up edits now remove the brittle assertion, print sanitized `Lgdj.D/Lgdj.o/Lal8.c` field/array shape, and attempt artifact upload even on failure. The DEX field opcode range was completed through `0x6D` and a test was added. **These follow-up edits still need CI confirmation.**
- The next chat must inspect the sanitized JSON artifact from the next focused run even if its validator is still red; the follow-up workflow is configured to upload it on failure. No run is recorded yet for the post-failure validator/opcode/test edits. Do not redownload #170gpr. Details: `A1-170GPR-CHROMASYNC-IDENTITY-EDGE-TRACE-20261202.md`.

## Что уже доказано на #170gpr — не повторять с нуля

- Yandex Music 2026.10.3 #170gpr, versionCode 24026531, все пять ARM64 splits и шесть DEX уже проверены. CI #29 artifact #15607792063 и CI #26 artifact #15598775487 сохранены. Не скачивай пакет снова и не повторяй broad six-DEX scan только ради восстановления этих данных.
- Lyzt и Lfxc: M0/current-item и source-setter используют один player engine. Но exact Wzi от M0() к setter не соединён по object identity.
- Lyzt.y/U передают Wzi parameter в Q9j.c(Wzi), а полученный source идёт в player setter.
- Lal8 — provider-resolved Q9j router, injected в Lyzt. Lal8.c → Lxkw.Q(uri,mime) → Lm98.i(selector) уже исследованы. URI/MIME selector mapping закрыт; не повторять.
- В Lal8.c inner Q9j Factory result помещается в Lgdj child array slot 0. Отдельно создаются Lnro и Lvus. Lgdj.a/g(Wzi) пересылают Wzi calls в slot 0, но Lgdj.o() выбирает dynamic child index для period creation. Активный playback child пока неизвестен.
- Lal8 сохраняет собственный Lkc6; selector 2 возвращает Lkg8, не Llc6. Static Lnro child path прослежен по same-object identity через Lkg8 → Lkro → Lhro → Lttt open/read/close и period ordering. Это не доказывает, что Lnro выбран для текущего воспроизведения.
- Lga4.d → Le48.a → Lha4 — отдельная локальная Factory/DataSource ветка, связанная с кандидатом Lo4y.c. Не смешивать её с Lal8 Lkc6 → Lkg8.
- Lnro — Yandex custom Lt9j abstraction. Direct Media3 MediaSource adapter и точная pre-decoder boundary не доказаны.
- Lwmi.G может заменить Lumi delegate и пишет gate, который читает Lwmi.g(Wzi); post-prepare delegate пока открыт. Не исследуй это без связи с выбранной ролью ChromaSync.

## Текущая задача — закрыть точную identity edge

Не повторяй уже закрытый ChromaSync crosswalk, URI/MIME selector, broad six-DEX scan, Lkg8/Lnro static branch или competitor launch checks.

1. Сначала проверь live HEAD и последние Actions runs. Последние follow-up commits могут ещё не иметь CI результата.
2. Если новый focused run уже есть, забери его sanitized JSON artifact даже при красном conclusion. Новый workflow настроен на upload отчёта при failure. Не скачивай #170gpr повторно.
3. Разбери фактические instruction traces `Lgdj.D`, `Lgdj.o`, `Lal8.c`: поля, типы, write roles, array access, registers и branch/index flow. Исправляй validator под реальное доказательство, а не навязывай ожидаемую раскладку поля.
4. Закрой только эти identity gaps: current-item `M0()` Wzi → setter Wzi; setter Wzi → exact inner Factory input (тот же объект или reconstruction через `Lezi.a()`); dynamic child index в `Lgdj.o()` → actual child; выбранный child → exact Factory/DataSource, который получает первый active open/read.
5. Сохрани отдельный ChromaSync queue/file binding в crosswalk. Если эквивалент в #170 не доказан, честно зафиксируй UNKNOWN/NO-GO.
6. Не активируй Proxy, не выбирай HookSpec и не собирай APK, пока не доказаны selected Track/source identity и active pre-decoder boundary.

Каждый вывод подкрепляй method/callsite/register/field/CFG witness. Не делай новые широкие проходы ради количества цепочек.

## После доказательства hook target

- Адаптировать уже существующий NativeProxyDataSourceFactory под реальные #170 interfaces.
- Сохранить строгий Track/MediaItem/Album/edition/queue-generation binding.
- Соблюдать DataSpec range, EOF, seek, close и TransferListener lifecycle.
- Если alternate не готов или binding stale, весь playback остаётся на original source; не переключать посреди трека.
- JVM + focused ARM13 gates.
- После зелёных gates — одна осмысленная private APK для владельца, а не серия диагностических APK.

## Неизменные ограничения

- Один штатный Yandex player и один decoder.
- Никакого WebView, второго player, собственного decoder, PCM/AudioTrack, late mixing, ручных часов/seek.
- Не ослаблять Track/MediaItem/queue/Album/edition/generation identity.
- Не копировать чужой APK, proprietary module code, signer или sigBypassLevel=2.
- Никакого signature spoofing, Passport/DRM/auth evasion или отключения Play Protect.
- Не трогать официальный установленный Yandex на Honor 50, пользовательские данные, BETA74, BETA48 NAV68, Windows, extension, backend, OTA, main/stable или production.
- Не делать uninstall/fresh install, не очищать app data и не публиковать APK.
- ChromaSync Proxy остаётся dormant до доказательства exact #170 hook и binding identity.
- Не проси владельца повторно разрешать обычный анализ/CI/download/build: standing authorization уже оформлено.

**Главная цель неизменна: независимо воспроизвести source-first replacement механизм ChromaSync Clone 3.0.1 внутри единственного нативного Yandex player в CELIKOM.**
