> **Приоритет 10.12.2026:** этот файл описывает отдельное legacy/source-first исследование и его доказательства. Он не описывает текущий активный MAINLINE-1 FileInfo/Cipher путь и не разрешает включать SOURCE_FIRST. Для порядка работ и правил использовать [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). SOURCE_FIRST остаётся READ_ONLY/NOT_CONNECTED до отдельного полного доказательства.
> **Текущая передача работы:** сквозная карта FileInfo/Cipher, Player controls и diagnostic/export path обновлена в [A1-337](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md); актуальная точка и следующие действия — в [NEXT-CHAT.md](NEXT-CHAT.md). Этот файл сохраняет исторические доказательства; его старые next-step/HEAD инструкции не переопределяют A1-337 и главный регламент.

## LATEST PRIORITY UPDATE — POST-CI26 RETAINED ARTIFACT IDENTITY / ENGINE TRACE (02.12.2026)

The latest evidence-only continuation is documented in [A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md](A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md). It reuses sanitized artifact #15598775487; it does not re-download the signed package or repeat CI #26.

### Newly proven

- Lkc6.a packed-switch is resolved: key 0 → Llc6; key 1 → Lyx6; default → Lkg8. The Lal8 constructor path writes selector 2 and therefore selects Lkg8.
- The exact Lkc6 object created in Lal8.<init> is passed into the delegating Lal8 constructor, stored in field token 34b0edd5cc75db7adc6a, and passed to Lnro.<init>. The same Factory is stored by Lnro in field token 2edd230a807c98aeb9d3.
- Lnro.o's Lm48 result is the same object passed into Lkro, stored in Lkro, forwarded through Lhro into Lttt, stored in Lttt, and used by the same Lttt field for open/read/close. This proves the static Lal8 → Lnro Factory-to-DataSource-I/O chain.
- The Q9j implementor census includes Media3 RTSP/HLS/SmoothStreaming/DASH Factory classes. Lwk8/Lxk8 are reflective Lf5u providers; Lal8 is the top-level Q9j provider injected into Lyzt, while Lm98.i resolves the inner MIME-specific provider.
- Lyzt.y/U passes its exact Wzi parameter into Q9j.c; the returned Lt9j is wrapped in Lwxo and reaches Lfxc.R0/S0/V0 → E1. E1 builds internal Lh5v/Lvqm timeline state. Lfxc.M1 is a Looper/thread-affinity guard.
- Lgdj is a composite source with inner Q9j result, Lnro and Lvus children. Lgdj.o dispatches by dynamic child key/index; the active child is not identified.
- Additional setter routes exist: Livc.c constructs a new Wzi, calls Q9j.c and passes Lt9j to ExoPlayer.R0; Lro7.i1 passes Lelz to Lyzt.V0.

### Still unproven — do not promote

- The exact Wzi returned by current-item M0 and passed to Lyzt.y/U is not joined. In Lro7.i1, M0 is called, but the later Lelz source Wzi comes from Lwzi.c(Uri), not the M0 result.
- No active playback invocation or active Lgdj child is proven.
- The concrete MIME-selected Media3 Factory adapter and the MediaSource instance it creates are not identified.
- Ltmi.i creates an Lv1j period and then invokes Lv1j.k. This is period-level prepare, not proof of the strict decoder/renderer-facing prepare boundary.
- The static Lnro Factory-to-DataSource chain is proven, but it is not joined to the active player-selected source.

### Current decision

SOURCE_FIRST remains NOT_CONNECTED. No hook selected. ChromaSync Proxy remains dormant. Do not build an APK yet. BETA74 remains unchanged and BETA48 NAV68 remains preserved. No owner phone, runtime, production, main/stable, Windows, OTA or backend changes.

### Next bounded investigation

1. Resolve the concrete MIME-selected inner Q9j provider in Lm98.i / Lwk8 / Lxk8.
2. Join the dynamic Lgdj child index to the Lnro/Lvus array slots and establish whether Lnro.o is invoked on the active playback path.
3. Continue the external caller/value-flow audit for M0 → setter; preserve the negative Lro7.i1 result and do not infer identity.
4. Trace period prepare through the actual renderer/decoder-facing boundary.
5. Select a source-first hook only after one continuous selected-source → Factory → DataSource → Period → strict pre-decoder prepare chain is proven.

## HISTORICAL PRIORITY UPDATE — INITIAL SIGNED #170gpr CI #26 SOURCE/FACTORY/PERIOD EVIDENCE (superseded by retained-artifact analysis)

CI [#26 / run #46870699309](https://github.com/manufact-test/nomusic/actions/runs/46870699309) succeeded; sanitized artifact `#15598775487`; analyzer commit `3d1afb732d946af65e34bdf30645fd5786f7de9b`. Full evidence is in [A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md](A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md).

New static evidence now reaches further than the previous source-setter-only checkpoint:
- MIME router: `Lal8.c → Lm98.i → Lq9j.c(Wzi) → Lt9j`, with Media3 RTSP/HLS/SmoothStreaming/DASH factory references.
- DataSource wrappers: `Lkc6.a()` delegates to `Le48.a() → Lm48` and creates `Lkg8/Lyx6/Llc6` wrappers; exact branch mapping and identity to the selected `Lnro` Factory remain unresolved.
- Period/DataSource: `Lnro.o → Le48.a → Lm48 → Lkro → Lhro → Lttt`; `Ltmi.i` creates a period then prepares it; `Lttt` uses one `Lm48` field for open/read/close.
- Current-item `M0()` and source setters share the same engine delegate, but the same `Wzi` object is not joined.

This is still static source/period evidence, not proof of live selected playback. Strict proof flags remain false for selected Track/MediaItem identity, active playback, selected Factory/DataSource identity, concrete selected Media3 adapter, pre-decoder prepare, and hook selection. Keep source-first implementation NOT_CONNECTED and ChromaSync Proxy dormant until the complete same-object chain is proven. BETA74 unchanged; no APK built; owner phone untouched.

Immediate continuation: use artifact `#15598775487`; resolve `Lkc6` switch targets and its identity relative to `Lal8`'s stored `Le48`; trace `Lm98.i → Lwk8/Lxk8`; prove exact `Wzi` identity from `M0()` to setter; inspect `Lfxc.E1/M1` and `Lwxo`; then close the selected-source-to-pre-decoder chain. Do not revive PCM/AudioTrack, second-player or late-mixing approaches.

---

## PRIORITY UPDATE — CHROMASYNC DATASOURCE ARCHITECTURE (01.12.2026, latest signed register audit)

Основной исследовательский маршрут CELIKOM A1 — перенос архитектуры ChromaSync: LibXposed Chain → Factory Proxy → DataSource Proxy → локальный File/RandomAccessFile внутри штатной цепочки Yandex ExoPlayer.

Подписанный ARM64 Yandex #170gpr static cross-reference и точная карта всех пяти вызовов Lnro.<init> уже выполнены в owner-approved CI #46741896923. Новый важный результат: в Lo4y.a обнаружен method-local CFG may-flow результата Lcq7.D в Factory-аргумент Lnro.<init>; отдельный branch-crossing may-flow остаётся в Lo4y.c. Все пять Factory-регистров зафиксированы. Это сильнее прежнего анализа, но ещё НЕ доказывает активный Track/MediaItem, runtime call, pre-decoder prepare или фактическую подмену.

Подробная точка сохранения, доказательства, ограничения и следующий ограниченный шаг: [A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md](A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md).

Никакого отдельного плеера или поздней PCM-подмены. Proxy остаётся dormant; BETA74 — неизменённая рабочая база. До доказательства непрерывной identity-цепочки и pre-decoder boundary APK не собирать. Track/Album/S02/S08 evidence ниже сохраняется как supporting research, но не должен уводить следующий чат от ChromaSync Factory/DataSource пути.

---

## АКТУАЛЬНАЯ ИССЛЕДОВАТЕЛЬСКАЯ ТОЧКА — 01.12.2026

Текущая доказательная задача после BETA74: не пытаться получить Album из Track с FLOW_NO_ALBUM_13 и не путать Wrapper token с настоящим Album. Проверить независимый provenance по подписанному пути Child MediaItem → Factory → Descriptor → original Source.

Подписанный DEX census доказал, что точный Child method напрямую вызывает точную Factory один раз. Поэтому правильный порядок наблюдений — CHILD_ENTRY → FACTORY_ENTRY → FACTORY_RETURN → CHILD_RETURN; S08 chronology исправлена, остальные strict identity gates не ослаблены. В том же census в методах самого Track model не найдено других Album-field writers; это DEX-вывод для закреплённой версии Yandex, не утверждение о любых возможных внешних/reflective runtime-механизмах.

**Метод работы владельца:** широкая пакетная доказательная атака. Сначала сформировать матрицу 8–20 независимых проверяемых гипотез по Track/Album/edition, Descriptor lifecycle, Child/Factory/MediaItem/Source, DataSpec/Range/seek, active Period/Renderer и Next/Previous/repeat/cancel. Проверять read-only signed DEX + существующими bounded hooks + JVM regressions одним пакетом. Для каждого пункта — PASS/FAIL/UNKNOWN и точный reference join. Не делать серию APK по одной случайной строке и не повторять старые гипотезы без новой улики.

Расширенный аудит: [A1-SIGNED-ALBUM-PROVENANCE-AND-S08-CHRONOLOGY-HANDOFF-20261201.md](A1-SIGNED-ALBUM-PROVENANCE-AND-S08-CHRONOLOGY-HANDOFF-20261201.md). Текущий source baseline — BETA74 commit 1fab69ed64c83f393879b4d0fb94bf1b0eb79604; audit-only commits не меняют runtime. SOURCE_FIRST остаётся NOT_CONNECTED, S02/S08 не продвигаются, seek не доказан.

Запрещены второй player, PCM/AudioTrack, эквалайзерный обход, late audio mixing, audio routing mutation, grant/prepare/decode workaround, title/latest/global identity lookup. Не менять main/stable, Windows, OTA, backend, production и архив BETA48. Не публиковать owner drafts и не загружать приватные phone TXT в Git.

---

## BETA73 NAV93 private owner APK delivery (01.12.2026)

BETA73 NAV93 completed both JVM and native Android 13 ARM13 gates in [workflow #46604712886](https://github.com/manufact-test/nomusic/actions/runs/46604712886). The private owner-only draft release is [464465520](https://github.com/manufact-test/nomusic/releases/tag/untagged-67c0a612cdb33e779016), `draft=true`, `prerelease=false`; its APK is [CELIKOM-A1-2010-BETA73-NAV93-HONOR50-20261201.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-67c0a612cdb33e779016/CELIKOM-A1-2010-BETA73-NAV93-HONOR50-20261201.apk), 71,667,692 bytes, SHA256 `7e7e436e9fb9e8d45da6f700888cb919acc42329fc6f321230d81ecce9b2d1d9`. Persistent signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` matches the installed owner app certificate. Install mode is UPDATE_EXISTING only; fresh install is not authorized.

The native diagnostic verdict is `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. Original publisher was stable for 75 seconds; the isolated clone had 25/25 stable observations. No fatal suppression was observed. This does not prove audio replacement: Stage A remains NO_GO, SOURCE_FIRST remains NOT_CONNECTED, S02/S08 are not promoted, and PCM/AudioTrack/audio routing remain prohibited. The owner handset was not touched during CI. BETA72 draft release 464042823 remains preserved and unpublished.

Next phone check: update existing BETA72 installation only; do not clear app data or fresh-install. Play “Как в 2010” for about 20 seconds, expect original Yandex playback, export one private diagnostic TXT and review the exact Child/Setter Album bridge. Do not promote S02/S08 without phone evidence.

---

## BETA72 NAV92 phone result and BETA73 NAV93 integration update (01.12.2026)

BETA72 owner workflow #46529075377 passed both JVM and native Android13 ARM13 gates; its owner-only draft release 464042823 remains unpublished and preserved. The private Honor 50 TXT (186,820 bytes; SHA256 d543a49bbc661faeeab04dd1e968c51f7f48fae8de2d85140612a8cd3b403903) contains three target sessions. Each has S01 and S03–S07 SAME_SELECTION, S02/S08 MISSING, one source-qualified Child callback, child Album UNAVAILABLE/WRAPPER_TOKEN_ONLY and child Track/Album birth UNATTESTED. Descriptor is same-ref Child→Factory→first Open, but constructor wrapper differs. At capture there is one exact Track+Source setter epoch, one other Source epoch and one live setter Album. The setter Album bridge field is MISSING in all three sessions.

**BETA72 integration cause:** `sourceSetterAlbumBridge` was called only from the fallback selected-setter descriptor path. A successful direct Child Descriptor path returned `childDescriptorLinked=true` and skipped that fallback, so the Album bridge was not invoked. The fallback also passed the setter Album where the Child's Album-or-wrapper token was expected; an albumless creator returns the wrapper token, so that comparison could not pass. The fallback anchor additionally checked only that an item reference was live, not that it was the exact callback item.

**BETA73 correction:** run the read-only bridge after either direct or fallback descriptor binding; keep `childCreator[2]` separate from the selected setter's real Album; validate exact owner/configuration/MediaItem/source/wrapper/Track/Descriptor; compare both setter Wrapper and Album references against the independent source trace; accept only one successful, identified target Track+Source epoch. Duplicate, weak-lost, mismatched and non-target cases fail closed. Exact item identity is required.

This remains evidence-only. The bridge does not promote S02 or S08, does not admit a grant, and does not change Yandex audio routing, prepare/decode, codec, Range or seek. SOURCE_FIRST remains NOT_CONNECTED and SEEK remains NOT_VERIFIED until separate evidence and owner-phone verification. Raw phone TXT is private and not committed. Preserve all prior owner drafts; do not touch main/stable, Windows, OTA, backend, production or archives.

Full phone findings and H151–H159 matrix: `A1-BETA72-HONOR50-PHONE-RESULT-BETA73-HANDOFF-20261201.md`.

After adding the missing target publisher-ID observations, the trace/JVM suite and Stage-B static checks pass. The next run reached the new StageBAudioEvidence integration fixture and exposed a test-only session-label assumption: each fixture creates its own NativeSourceBatchTrace, so its first export is `SESSION_1` even when its internal epoch number is 2. The direct-path assertions now check `SESSION_1`; production code is unchanged by this correction. Rerun both JVM and ARM13 gates. No APK has been issued.
# CELIKOM Android A1 — НЕИЗМЕННОЕ ПРАВИЛО АРХИТЕКТУРЫ (30.11.2026)

## BETA71 NAV91 update — exact creator-birth bridge, read-only (30.11.2026)

BETA71 addresses the BETA70 S02 gap where the original Descriptor constructor has no Track/Album references in its constructor context, while an exact selected tCa creator birth may retain the original Track+Album pair. The pair is usable only under a strict read-only join: same unconflicted wrapper birth, same live creator Track, same live creator Album, same wrapper's original Player Source, and exactly one successful Track+Album+Source setter epoch. A duplicate exact setter tuple, weak-lost competing Album, wrong Source, wrong Album, duplicate wrapper or conflicted birth fails closed.

The source-qualified Child callback records this creator-birth proof explicitly. S02 may use it only when **both** constructor Track and Album references are absent; partial, lost, conflicting or mismatched constructor references are not replaced by the alternate proof. The same Descriptor reference is still required at Child, Factory Entry, Factory Return and first successful original Open. S08 still requires the complete S02 chain, exact current Track+Album+Source, original PeriodID/SLOT_B/Source, successful Open, positive original read and the already guarded renderer callback.

This is evidence-only. It does not select an edition, admit a grant, replace a MediaSource, alter codec/Range/seek, or authorize audio substitution. No second player, PCM/AudioTrack, manual switching or mid-track replacement. Current source-first remains NOT_CONNECTED and alternate seek remains NOT_VERIFIED. See `A1-BETA71-NAV91-SOURCE-FIRST-TRACK-ALBUM-BIRTH-BRIDGE-20261130.md`. Full owner workflow [#46509404056](https://github.com/manufact-test/nomusic/actions/runs/46509404056) now has both JVM job `142168350390` and native ARM13 job `142168528113` **SUCCESS**; independent renderer JVM [#46509266545](https://github.com/manufact-test/nomusic/actions/runs/46509266545) also **SUCCESS**. However owner-phone instruction packaging and unpublished owner APK draft-delivery steps were SKIPPED, with no APK artifact, signer/SHA verification or draft receipt. **BETA71 is not a verified owner-installable APK; BETA70 remains the latest verified owner APK.** Android runtime/source code remains at `89832e9551c103b223fc59a0b4d473b577fe6cc3`; subsequent branch commits update documentation and add one comment to the CI workflow only.

### BETA71 Honor 50 result (1 Dec 2026)

Private phone TXT `CELIKOM-A1-Diagnostics-1796073470357.txt` (188,573 bytes) is reviewed but NOT committed. It contains two target setter sessions. Both have S01/S03/S04/S05/S06/S07 SAME_SELECTION, while S02 and S08 remain MISSING. Both sessions reuse the same Track Java reference, while the successful setter epochs have different Source and Album references. At selected-child capture, the exact Source join is ONE, another Source epoch for the same Track is also observed, and the setter Album weak reference is live.

The key scoped-child result is `CTOR_WRAPPER_REF=DIFFERENT_REF`, constructor birth `NO_TRACK_SCOPE/OTHER_CREATOR_SCOPE`, selected child birth `EXACT_CREATOR_SCOPE/SAME_SELECTED_REFERENCE`, but child birth is `FLOW_NO_ALBUM_13`. The child callback therefore has no Track→Album link and receives only `WRAPPER_TOKEN_ONLY`; no later Flow witness is present. Descriptor identity is continuous Child→Factory→first successful Open, but this does not independently supply the missing selected Track+Album pair. Alternate grant admission and alternate source I/O are NONE; source-first remains NOT_CONNECTED and seek remains NOT_VERIFIED.

Detailed evidence and matrix H140–H150: `A1-BETA71-HONOR50-PHONE-RESULT-BETA72-HANDOFF-20261201.md`.

### BETA72 investigation target — exact successful setter Album, never global/latest Track→Album

The phone export contains a promising read-only lead. `NativeSourceBatchTrace.pending(epoch, track, album, source)` already stores the exact original setter tuple; `completed(epoch, true)` marks the setter successful. At the selected child callback, `sourceEpoch(track, null, source)` can resolve a unique successful Source epoch through `uniqueSourceEpoch`, but `sourceScopedChild` still reports the unavailable child `linkAlbum` as UNAVAILABLE and does not separately expose the Album held by that exact setter frame.

Audit whether a new read-only helper can return the Album **only** from the one successful, non-invalid setter frame uniquely selected by the exact Track and original Player Source references, while the Album reference remains live. Cross-check the selected child/MediaItem/source anchor, wrapper, owner/configuration and Descriptor identity. Do not call a global/latest Track→Album lookup and do not infer from title or ID. Duplicate live Track+Source epochs, weak-lost Album, wrong Track/Source, conflicting wrapper/anchor or Descriptor mismatch must fail closed. If the exact tuple cannot be established, S02 stays MISSING and original Yandex playback remains untouched. S08 remains an independent strict renderer gate.


---

**СТАТУС: РЕШЕНИЕ ВЛАДЕЛЬЦА. ЧИТАТЬ ПЕРЕД ЛЮБЫМ КОДОМ, АУДИОТЕСТОМ ИЛИ ПЛАНОМ. Нельзя переопределять предположениями следующего чата.**

## ОБЯЗАТЕЛЬНЫЙ МЕТОД ИССЛЕДОВАНИЯ: ШИРОКИЙ ПАКЕТ, НЕ ПОШТУЧНЫЕ ПРОБЫ (уточнение владельца 30.11.2026)

**Это правило совместно с запретом второго плеера важнее старых формулировок ниже «одна узкая гипотеза», «без scattershot».** Выражения относятся только к количеству *вмешательств в звук*, а не к количеству независимых проверок/гипотез. Запрещено снова устраивать серию из 10 APK по одному подозрению, возвращаться к отвергнутой версии без новой улики и терять номера/результаты экспериментов.

**Цель неизменна:** сверху подключаем CELIKOM к НАТИВНОЙ цепочке Яндекса на этапе выбора медиаресурса, **заменяем штатному Яндекс-плееру исходный источник на разрешённый CELIKOM источник до prepare/декодирования**, передавая ему совместимый MediaItem/descriptor/codec/duration/Range+seek. Штатный единственный ExoPlayer Яндекса сам обслуживает Play, Pause, Resume, Next, Previous, очередь, буферизацию и перемотку, как на Windows по смыслу source substitution. **НЕТ и НЕ БУДЕТ** второго проигрывателя, собственного декодера/аудиовывода, двух часов, PCM/AudioTrack-подмешивания или ручной синхронизации/seek. **CELIKOM не воспроизводит музыку параллельно Яндексу; он даёт Яндексу правильный источник**. Не путать успешный акустический контроль BETA56 с верным методом.

**«Из всех стволов» = исследовать ВСЕ правдоподобные ответвления ОДНОГО направления одновременно, но не изменять всё наугад.**
- На основе уже доказанной original 2025 цепи `FileInfo/Track → QAa descriptor → Exo factory → child MediaSource → Player setter → MediaPeriod.prepare → DataSpec open → renderer` заранее выписать 8–20 *разных, взаимодополняющих и потенциально опровергаемых* гипотез; исполнить в ОДНОМ CI/DEX проходе и ОДНОЙ read-only телефонной APK, без 8–20 переустановок. Проанализировать ВСЕ поля QAa и фактические переходы, а не только очередное понравившееся поле.
- Параллельные группы: A) exact issuer/Track/Album/edition+epoch; B) жизненный цикл полей QAa и их создателей; C) фабрики source/child/Of6/MediaItem и выбранный формат; D) byte/DataSpec/range/seek и перевод временной позиции в байты выбранного файла; E) current MediaPeriod/renderer и false positive prefetch; F) next/repeat/seek/отмена. Каждая проверка сообщает `PASS/FAIL/UNKNOWN`, причину, точную связь с original selected source и номер гипотезы.
- Максимально использовать **уже существующие read-only хуки и подписанный DEX audit**, а не создавать сотни новых горячих хуков `read/write`. Идентификаторы объектов сверять по ссылке, не по title/последнему треку; события ограниченные, слабые ссылки, никаких приватных URL/токенов/аудиоданных в TXT.
- **Только когда набор доказательств позволяет** реализовать полноценную замену исходного MediaSource/descriptor с совместимым codec/seek, переключать ОДИН именованный source-first кандидат за один play. Множество кандидатов можно собрать в одну APK как взаимоисключающие режимы (по явному выбору/отдельным воспроизведениям), без одновременного изменения одного source. Невалидная кандидатура не активируется. При отсутствии полной валидности — оригинал на весь play.
- Вывод одним пакетом: матрица `H-ID | проверяемая точка | условие | источник свидетельства | PASS/FAIL/UNKNOWN | следующий шаг`, версия, Git commit, CI run и при необходимости один TXT с Honor 50. Сохранять матрицу **между чатами**, никогда не возвращаться к H01–H03 без доказательства изменения причин.
- **Не выдавать за результат** зелёный unit test, успешную сборку или звук BETA56: нужен штатный Яндекс player + правильный alternate с самого начала + штатный Seek/Next на Honor 50.

**Решение владельца:** широкая *доказательная* атака целиком по source-first ветке, отсев ложных направлений ПО РЕЗУЛЬТАТАМ, а не многонедельный метод «одна случайная строчка — одна APK». Слишком много отдельных вмешательств в звук исказят результат; слишком мало диагностик — опять ходьба по кругу. Оба перекоса запрещены.

## Цель: только ОДИН штатный плеер Яндекс.Музыки

CELIKOM должен выбрать разрешённую альтернативную запись **до создания/подготовки активного источника проигрывания**, передавать её **как полноценный источник того же самого штатного плеера Яндекса** с собственным форматом, длиной, схемой Range/seek, подтверждённым trackId+album/edition+generation. Затем сам Яндекс обеспечивает Play/Pause/Next/Previous/seek, буферизацию и позицию. Никакого параллельного своего MediaPlayer или внешних часов.

**ЗАПРЕЩЁННЫЙ ПУТЬ:** запуск исходной песни и поздний запуск/подмешивание альтернативы в AudioTrack/PCM; смешивание, мьют/AudioEffect/DynamicsProcessing, ручные часы, собственный seek, подстройка по MediaSession, полносекундный PCM-перехват и наращивание его до полной песни. Запрещено считать такой подход конечной архитектурой, даже если на слух слышна подмена. Никаких «покидаем звук в несколько точек и посмотрим, где заработает». Для эксперимента требуется конкретная доказанная точка и проверяемый критерий.

**При неподготовленной альтернативе:** для текущего проигрывания выбрать оригинал **целиком**; в фоне при необходимости прогреть легитимный signed alternate для следующего проигрывания. Не переключать оригинал→альтернатива через 3 с. Любая замена только с отдельным одобренным, действительным подписанным CELIKOM grant, в рамках текущих прав; не менять account, оригинал Yandex, backend/БД и не логировать ключи/URL.

**Запрет на сломанную source-подмену:** нельзя просто заменить MP3-байты под существующим AAC/MP3-дескриптором и считать, что byte offset оригинала подходит к альтернативе. Эксперименты BETA31/32 и BETA55 показали риски несовпадения codec и byte-range. Для каждого открытия/seek player должен использовать **позиции, длину и формат выбранного альтернативного источника**, либо такой штатный контракт, который доказанно преобразует seek во временную позицию правильного файла. Не допускать alias original-byte-offset→alternate-byte-offset без явной корректной модели.

## Решение владельца: ПАКЕТНАЯ ДИАГНОСТИКА вместо цикла из одиночных APK (30.11.2026)

**Разрешено и предпочтительно:** в ОДНОЙ owner APK собирать несколько (ориентир 6–10) **проверяемых, независимых, read-only** наблюдений на последовательных границах *одной* уже установленной native source-chain. Они НЕ являются 6–10 одновременными подменами аудио. Каждое наблюдение фиксирует, дошёл ли ТОТ ЖЕ текущий selected source до своей границы и если нет — точную категорию отказа. Собирать один TXT после нормального пользовательского воспроизведения/Next/seek; не заставлять владельца устанавливать очередной APK на каждую гипотезу.

**Первый согласованный пакет наблюдений (сохранять метки неизменными):**
`S01_FILEINFO` (issuer trackId / codec request), `S02_DESCRIPTOR` (создание original LQAa), `S03_FACTORY` (тот же LQAa в Exo c.for), `S04_CHILD_SOURCE` (LlLb.if / original MediaSource), `S05_PLAYER_SETTER` (тот же original LiLb принят штатным ExoPlayer), `S06_PERIOD_PREPARE` (точный selected period до prepare), `S07_DATASOURCE_OPEN` (exact first-open UC2 и provenance позиции), `S08_RENDERER` (тот же активный period/source в renderer). Не добавлять новых runtime hooks для границы, пока не проверены уже существующие hooks и точные подписанные вызовы. Для каждой метки: `SEEN / SAME_SELECTION / AMBIGUOUS / MISSING / ERROR` плюс ограниченная категория причины, отдельный selection epoch; НЕ логировать URL, токены, содержимое файлов, аудио или приватные идентификаторы.

**Варианты вмешательства:** в одном воспроизведении максимум **ОДИН** upstream source-first candidate; каждый кандидат — отдельный именованный режим, остальные только наблюдают. Старые PCM, эквалайзер, MediaPlayer, одновременная подмена в нескольких хуках и смена варианта посреди трека запрещены. Недоказанные кандидаты остаются выключенными; если невозможно установить корректный codec/duration/Range до prepare — только original, без новых акустических APK «для удачи».

**Память экспериментов:** к каждому пакету прилагать короткую постоянную таблицу `ID гипотезы → точка → проверяемое условие → CI/phone результат → статус KEEP/REJECT/UNKNOWN → причина`, привязанную к коммиту и версии APK. После провала не переоткрывать отвергнутый метод без нового доказательства причины. Отделять `CI статическая проверка`, `read-only телефон`, `реальная слышимая подмена`, `штатный seek`. Протокол сохранять в NEXT-CHAT, а не в череде конфликтующих отчётов.

**Ограничение масштаба:** буквально тысяча вмешивающихся хуков испортит timing и не позволит установить причину. Пакет наблюдений — да; массовое хаотичное вмешательство в звук — нет. Число проверок определяет стоимость на hot path: никаких тяжёлых операций или файлового логирования на `read/write`. Первый batch строить на уже существующей цепочке, reuse существующих counters/weak refs.

## Что сохранено и что не готово

- **BETA56 NAV76 — положительный акустический контроль**: владелец услышал именно альтернативную песню в Яндекс.Музыке на Honor 50. Исходный BETA56 APK и commit `ef004727e9f0f41c1cf4841ac63c76c1229356b1` сохранить. Его PCM AudioTrack путь — **диагностический контур**, НЕ база будущего full-track/seek решения.
- Баги BETA56: первый холодный старт ~3 с играет оригинал, затем альтернативная песня начинает с 0; повтор после Next в кэше с начала; seek подмены не работает. `PCM_ONLY_ORIGINAL_EXO=ONE`, `START_POSITION=FIRST_PCM_READY_WRITE`. Прямое продолжение PCM/AudioTrack отклонено владельцем 30.11.2026.
- Source-first эксперименты ранее уже существовали; **не начинать DEX с нуля**, сперва перечитать их прямые ограничения в коде и отчётах: `NativeEarlySourceLifecycleBridge`, `NativeExoAlternateByteRoute`, `NativeIssuerCodecPreference`; `ANDROID-A1-NAV45-SIGNED-FILEINFO-TRACKID-API-ORIGIN-20261119.md`, `CELIKOM-A1-BETA32-MP3-CODEC-ALIGNMENT-2026-11-28.md`, `ANDROID-NATIVE-SIGNED-DATASPEC-OPEN-SOURCE-EVIDENCE-2026-11-10.md`.
- Подтверждённый alternate внутри Yandex **не означает**, что полная source-first замена уже технически доказана. Не обещать исправленный seek до физического теста.

## ОДНА следующая инженерная задача, без scattershot

1. **Аудит конкретного текущего source-first контракта, а не новых аудиохуков.** На основе уже найденного оригинального FileInfoApi `@Query("trackId")`, original source setter, Exo MediaSource/factory/period/DataSource open определить и доказать точное место до `prepare`, где для *того же* track+album/edition+generation выбираются **и источник, и его декодируемый формат/длительность/Range**. Показать точную цепь до live player, исключить prefetch и siblings. Разобрать, почему старый `NativeExoAlternateByteRoute` давал неправильный seek и какой слой передаёт original bytes offsets.
2. **Пакетная диагностика границ в одной APK, без изменения звука**; после доказательства каждой нужной связи — ровно один изолированный source-first candidate ДО первого frame. Формат и Range принадлежат именно alternate; Next и seek идут через оригинальный штатный Player. Если ни один кандидат не доказан — **STOP/NO-GO**, без поздней PCM-костылизации.
3. **После кода и JVM/ARM13 gate** только одна новая owner signed APK с прямой verified ссылкой; владелец проверяет cold first play, cached repeat, seek в середину и Next. CI не считается акустической победой.

**Без хаотических экспериментов:** каждый новый hook/patch обязан иметь гипотезу, место в source-chain, guard выбранного current track, доказательство правильного формата/смещений, оригинальный fail-open и отрицательный тест. Нет доказательства — нет акустического APK/«успеха».

**Ограничения ветки:** `manufact-test/nomusic`, только `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Нельзя менять Windows/main/stable/OTA/production или архив `archive/android-a1-beta48-nav68-acoustic-positive-20261129`. Private diagnostics TXT не коммитить. Draft owner release не публиковать. Не отключать Play Protect.

## Когда считать готовым

В том же штатном Yandex UI альтернативная песня играет с нулевой секунды без 3с оригинала и без двойного старта; позиция и звук корректны при seek вперёд/назад, Pause/Resume/Next, на холодном и повторном запуске. Только реальная проверка владельцем на Honor 50 закрывает задачу. Если alternate не готов — весь текущий запуск оригинальный, без внезапного переключения.


## BETA69 NAV89 Honor 50 result → BETA70 NAV90 checkpoint (30.11.2026)

Latest private BETA69 TXT and sanitized evidence are recorded in [A1-BETA69-PHONE-RESULT-BETA70-SOURCE-EPOCH-RENDERER-20261130.md](A1-BETA69-PHONE-RESULT-BETA70-SOURCE-EPOCH-RENDERER-20261130.md). Two successful setter epochs reuse the same Track but had different Source and Album references at setter time. The earlier Source/Album weak refs were lost by export; the later refs remained live. Each epoch has source-qualified Factory/Child/Prepare/Open/positive-read evidence and exact Descriptor continuity across Child→Factory→first successful Open. Existing factory callback is after the child callback; entry-before-proceed has not yet been observed. Child/Factory/Open Album links remain unavailable. S02 is SAME_SELECTION only for session 1 and MISSING for session 2. S08 is MISSING for both. Source-first remains NOT_CONNECTED and seek NOT_VERIFIED.

## BETA70 NAV90 — CURRENT IMPLEMENTATION STATUS (30.11.2026)

**BETA70 NAV90 is implemented and owner-APK verified as a READ-ONLY diagnostic package. It is not a source-first audio replacement.** Exact source commit: `2609d17637dc962eb01b5b049dfdc2d6f284e77d`.

Implemented in the experimental branch:
- Track+Source epoch attribution with GC-aware fail-closed behavior; exact Track+Album+Source Creator tuple.
- Descriptor constructor Track/Album lineage and exact Descriptor identity across Child, Factory Entry, Factory Return and first successful Open.
- Factory Entry → Child → Return chronology, with nonmatching orders rejected for S08.
- Nested Factory/DataSource birth joined to the exact first Open and positive original Read.
- S08 only from the existing guarded renderer read when the exact current Track+Album+Source, current PeriodID, SLOT_B, original Source, positive Read and complete construction chain all match.
- Negative regressions for different Album, expired competing Album, repeated tuple, wrong constructor Album, wrong Descriptor, missing positive Read and wrong Factory chronology.

Verification:
- Full owner workflow [#46496351405](https://github.com/manufact-test/nomusic/actions/runs/46496351405) SUCCESS: JVM and Android 13 ARM64/ARMv7 publisher-first 75s.
- Independent NAV17/renderer JVM [#46496351599](https://github.com/manufact-test/nomusic/actions/runs/46496351599) SUCCESS.
- Supplemental clone-only ARM13 [#46496351698](https://github.com/manufact-test/nomusic/actions/runs/46496351698) SUCCESS; supplemental only.
- Persistent owner signer matches the installed certificate; UPDATE_EXISTING only; private owner-only draft and SHA256 verified. Receipt: [A1-BETA70-OWNER-VERIFIED-20261130.md](A1-BETA70-OWNER-VERIFIED-20261130.md).

**Hard boundary remains unchanged:** `SOURCE_FIRST=NOT_CONNECTED`, alternate seek `NOT_VERIFIED`, no audio substitution proof. Stage A remains NO_GO and current Track/Album edition is not attested by native launch CI. No second player, PCM/AudioTrack output, manual switching, mid-track replacement or vendor audio mutation. The Honor 50 owner test is still required; install over BETA69 without clearing data and return one private diagnostic TXT.


## BETA74 NAV94 — derived Child MediaItem identity (01.12.2026)

The BETA73 Honor 50 diagnostic showed `CHILD_MEDIAITEM=DERIVED_CHILD_ITEM`, while the original Source anchor retained the parent MediaItem. The old Album bridge incorrectly compared the anchor's parent item with the derived Child callback item and returned before joining the successful Setter Album tuple.

BETA74 pins the exact Child callback MediaItem, Wrapper and Descriptor in the active original coroutine capture using weak references. Direct Child Descriptor binding and the fallback selected-Setter path both record that exact identity tuple; the subsequent Album bridge must match the same object references in the same active Source coroutine. The unique Source anchor still must be live and must match the exact owner/configuration. A second/different Child item, conflicting scope, lost weak reference, wrong Wrapper/Track/Source/Descriptor, or ambiguous anchor fails closed. The real Album still comes only from the exact successful Player Setter tuple and one successful target Track+Source epoch.

This is READ-ONLY evidence only. It does not connect SOURCE_FIRST, alter playback, route audio, issue grants, prepare/decode, or promote S02/S08. No separate player, PCM or AudioTrack output path is permitted. Full JVM + native ARM13 CI passed in [run #46613527809](https://github.com/manufact-test/nomusic/actions/runs/46613527809), with verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. The owner APK export remains a private draft only.


## BETA74 NAV94 private owner APK delivery verified (01.12.2026)

The BETA74 export workflow [#46616813744](https://github.com/manufact-test/nomusic/actions/runs/46616813744) completed SUCCESS. Both jobs passed: JVM issuer/proxy contract and native Android 13 ARM13. Native verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; publisher stable for 75 seconds, isolated clone 25/25 stable observations, no fatal Metrica suppression. This is a native launch/diagnostic gate only, not proof of audio replacement. Owner phone was not touched; no account or audio test was performed.

Private owner-only draft release [464547390](https://github.com/manufact-test/nomusic/releases/tag/untagged-f2992942a72da569422b) is `draft=true`, `prerelease=false`, tag `celikom-a1-owner-46616813744-1`. It is a delivery envelope on main only; the Android source remains on the A1 experiment branch. Do not publish.

APK [CELIKOM-A1-2010-BETA74-NAV94-HONOR50-20261201.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-f2992942a72da569422b/CELIKOM-A1-2010-BETA74-NAV94-HONOR50-20261201.apk) is 71,667,692 bytes. GitHub release asset digest and build log both confirm SHA256 `e4ba176e4aa5efcfd28a8d24be7a918b816beb273a1e749448fac5238caefa7f`. Persistent owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` matches the installed Honor 50 app certificate. Install mode is `UPDATE_EXISTING` only; fresh install is not authorized.

The source fix pins the exact derived Child MediaItem, Wrapper and Descriptor within the active original coroutine capture and uses the same tuple for direct/fallback descriptor binding and the read-only Album bridge. BETA73's false reference-equality assumption between parent Source MediaItem and derived Child MediaItem is removed. A different Child item remains fail-closed.

BETA72 draft `464042823` and BETA73 draft `464465520` remain unchanged and unpublished. `SOURCE_FIRST=NOT_CONNECTED`; `stage_b_current_player_album_edition_attested=false`; S02/S08 remain fail-closed. Next phone step: UPDATE_EXISTING over BETA73, test “Как в 2010” for about 20 seconds, then export one private diagnostic TXT. Do not treat the native gate as acoustic success.
