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
- Перед работой проверь фактический HEAD. SHA 1ecd95384fbbaabd31568c9fd3ff9540a8924948 был последним известным HEAD при подготовке текста; после него созданы этот handoff-файл и ссылка на него в NEXT-CHAT.md. Считать его историческим, live HEAD проверить обязательно.
- Последний source/analyzer/workflow checkpoint до текущих documentation-only commits: a290971a1414ddc66b377c951999e0c0a0b1c359.
- Runtime baseline: BETA74, commit 1fab69ed64c83f393879b4d0fb94bf1b0eb79604.
- BETA48 NAV68 — единственная архивная положительная акустическая версия; не трогать.
- Последний dedicated no-download CI #46904434382 — SUCCESS, 65 тестов.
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
10. docs/android/A1-OWNER-STANDING-AUTHORIZATION-20261202.md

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

## Текущая задача — ограниченный competitor-to-host crosswalk

**Не начинай с ещё одного широкого поиска классов Яндекса.** Сначала восстанови семантику трёх известных #120 Chain targets из сохранённого ChromaSync module audit:
- точный target descriptor;
- какой параметр/аргумент является MediaItem;
- какой параметр/аргумент является DataSource.Factory;
- argument indexes;
- что меняет Lc/mr до Chain.proceed(args);
- как Lc/rr.a разрешает binding оригинального Track к локальному файлу;
- как отдельный Lc/w9 player-path hook соотносится с тремя Chain targets.

Затем сопоставь эти роли с точными #170 методами по контракту, аргументам, call graph и моменту до source/decoder preparation. Используй сохранённые artifacts прежде нового signed acquisition.

Для каждого target выдай строгий статус:
- PROVEN_EQUIVALENT
- CANDIDATE_NEEDS_IDENTITY
- NO_EQUIVALENT_FOUND
- UNKNOWN_MISSING_EVIDENCE

Каждый вывод подкрепляй конкретным method/callsite/register/field/CFG witness. Не назначай Lnro.<init>, Lal8.c или Lga4.d hook только потому, что там найдена цепочка.

Итог bounded pass должен быть одним из трёх:
1. GO — exact #170 pre-prepare Factory argument interception point и selected Track/source identity доказаны; тогда адаптируй dormant Proxy и запускай JVM + Android 13 ARM13 gates.
2. NO-GO — зафиксируй конкретный недостающий contract/identity edge и останови эту ветку.
3. ALTERNATE EXACT TARGET — найди более точный #170 counterpart одной из ролей ChromaSync и докажи его.

Не присылай очередное «нашли ещё одну цепочку» без закрытия строки crosswalk. Работай крупным блоком и сообщай результат по делу.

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
