# CELIKOM Android A1 — ChromaSync DataSource architecture handoff

> **CURRENT EXECUTION RULE 2026-12-07 — A1-299:** ChromaSync remains the permanent competitor/reference for defect-by-defect implementation. Do not follow historical lower sections as a reason to continue independent #170/DEX exploration when a concrete equivalent competitor role exists. For systemic Child/Factory/DataSource/queue/first-open failures, compare the corresponding ChromaSync role after at most 1–2 meaningful own-side attempts (or immediately for architectural defects), reproduce in a focused fixture, then adapt behavior to exact #120 ABI. Broad sweeps remain prohibited. The precise current handoff and bounded next task are in [NEXT-CHAT.md](NEXT-CHAT.md) and [A1-299](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).
> The detailed reverse-engineering evidence below remains valid historical reference. Use it as an active comparison source, not restart it from zero and not treat it as a permanently closed topic.


> **АКТУАЛЬНЫЙ ПРИОРИТЕТ 04.12.2026 — #120 INTEGRATION, #170 ТОЛЬКО REFERENCE.** [План №204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md), [первое сообщение №205](A1-205-NEXT-CHAT-START-120-20261204.md) **заменяют все ниже расположенные “next steps #170” в этом историческом документе**. Использовать восстановленные ChromaSync Chain mode 0/1/2, собственные #170 identity/read/fallback regressions и точный verified #120.1gpr ABI. **Встроенный competitor origin.apk — отдельно подписанный сторонний clone**, а не издательский оригинал. BETA75 legacy host SIG level2 означает только ранее наблюдавшийся запуск, не готовую production архитектуру/аудио. Не переносить классы #170 напрямую в #120; не публиковать APK без HOST-0/19 proof gates.
Дата обновления: 02.12.2026  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Latest signed-source update — CI #29 source/renderer boundary trace (02.12.2026)

Exact ChromaSync module semantics and the #120 → #170 role crosswalk are closed in [A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md). Decision: NO-GO for activation/APK until selected Wzi identity and active child/Factory/DataSource are joined.

Full evidence: [A1-170GPR-CI29-SOURCE-RENDERER-BOUNDARY-TRACE-20261202.md](A1-170GPR-CI29-SOURCE-RENDERER-BOUNDARY-TRACE-20261202.md). Current continuation: [NEXT-CHAT.md](NEXT-CHAT.md).

- CI [#46887870068](https://github.com/manufact-test/nomusic/actions/runs/46887870068) completed with a final summary-validator failure (`KeyError: 'dynamic_owners'`). Analyzer compile/tests, signed split verification, six-DEX scan, artifact upload and ephemeral binary cleanup succeeded. Sanitized artifact #15607792063 is retained; no package re-download is needed to continue.
- All five ARM64 splits verified, all six DEX scanned, 230,533 method bodies; direct-invoke census complete. Focused report: 2,027 methods / 11,100 callsites, zero focused overflow.
- New exact static caller: `Llky.invokeSuspend` calls `Lo4y.c(Lxfs;, Ljgv;, Lwzi;)Lnro;` at ordinal 361. The Wzi argument is returned by `Lo4y.d(Ljgv;)` at ordinal 359, with no branch between producer and call. `Ljgv`'s `Lw010` field write/read joins by opaque field token, but the coroutine's runtime dispatch and selected-current-Track identity remain UNKNOWN.
- `Lwmi` is traced as a Yandex `Lt9j` source wrapper. Its constructor reads source methods `r/s/e`, stores `Lumi` timeline and `Lvmi` Wzi-related state; wrapper methods delegate to the wrapped source. Do not claim a complete same-object `Lwmi → Lumi → Lexc/Lavn → M0` chain without a new field/value identity witness.
- Top-level Yandex Q9j router injection into `Lyzt` and the `Lal8` inner factory lookup → source call are statically proven. The concrete MIME-selected provider/class-object origin is still unresolved.
- The scanned publisher DEX do not define Media3 `MediaSource`, `MediaSource.Factory`, `DataSource` or `DataSource.Factory` contracts. Named DASH/HLS/RTSP/SmoothStreaming factory references are not proof of an instantiated/selected adapter. `media3_source_adapter_found=false`.
- Current-item M0 and source setters share the same engine delegate, but no same-object Wzi witness joins M0 to setter. `selected_track_or_mediaitem_identity_proven=false`.
- The static `Lnro` branch retains local Factory/period/DataSource proof, but is not joined to the active selected composite child. Strict pre-decoder/renderer boundary remains false. No hook selected; Proxy dormant; BETA74 and BETA48 NAV68 untouched.
- Next: reuse artifact #15607792063; fix only the missing `dynamic_owners` summary field with a schema test; continue the `Llky → Lo4y.d → Lo4y.c` source origin and exact M0/setter identity. Do not re-download #170gpr or build an APK prematurely.

---

## Previous continuation update — CI #26 initial interpretation (superseded by retained-artifact analysis)

Latest evidence: [CI #26 / run #46870699309](https://github.com/manufact-test/nomusic/actions/runs/46870699309) — **SUCCESS**, sanitized artifact `#15598775487`, analyzer commit `3d1afb732d946af65e34bdf30645fd5786f7de9b`. Full report: [A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md](A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md).

- Five official ARM64 splits and six DEX verified; 230,533 method bodies scanned. Only sanitized JSON retained; signed publisher binaries deleted. Runtime BETA74 unchanged; no APK built; owner phone untouched.
- New static MIME route: `Lal8.c(Wzi) → Lxkw.Q(Uri,String) → Lm98.i(int) → Lq9j.c(Wzi) → Lt9j`. `Lm98.i` references Media3 RTSP/HLS/SmoothStreaming/DASH factories via `Lxk8/Lwk8` wrappers. This proves the static route, not live branch selection or a selected Media3 adapter.
- `Lkc6.a()` delegates to `Le48.a() → Lm48` and creates one of three `Lm48` wrappers: `Lkg8`, `Lyx6`, `Llc6`. The packed switch is decoded (keys 0/1 plus default), but exact key-to-wrapper mapping and the identity join to the `Le48` stored by `Lal8` remain open.
- `Lal8.c` passes its stored `Le48` field (token `34b0edd5cc75db7adc6a`) to `Lnro.<init>`; its `Wzi` argument traces to `Lwzi.d(String)`. Do not equate this with the separate `Q9j.c(Wzi)` input or current-item `M0()`.
- Strongest DataSource path: `Lnro.o` reads its constructor-stored Factory field (token `2edd230a807c98aeb9d3`), calls `Le48.a() → Lm48`, and passes the result into `Lkro`. `Ltmi.i` creates the period and then calls `Lv1j.k` prepare.
- `Lkro.D → Lhro → Lttt` retains one `Lm48` field; `Lttt` uses that same field for open (`Lm48.b`), read (`Lv38.read`) and close (`Lm48.close`). CI proof flags establish the Lnro-branch factory-to-DataSource open/read/close and period-prepare ordering.
- New player join: current-item `M0()` and source setters share the same engine delegate. But no same-object `Wzi` witness from `M0()` to setter exists; selected-item identity remains UNKNOWN.
- Strict flags remain false for active playback invocation, selected Track/MediaItem identity, selected Factory/DataSource identity, concrete selected Media3 adapter, strict pre-decoder prepare and hook selection. ChromaSync Proxy remains dormant.

**Next:** use artifact #15598775487; resolve `Lkc6` switch mapping and its identity relative to `Lal8`'s stored `Le48`; trace `Lm98.i → Lwk8/Lxk8`; prove exact `Wzi` identity from `M0` to setter; inspect `Lfxc.E1/M1` and `Lwxo`; finish the selected-source-to-pre-decoder chain. Do not select a hook before identity is complete.

---

## Previous continuation update — CI #25 (superseded by CI #26)

Latest evidence supersedes any older statement below that no player-side source setter was found. The new bounded signed audit is [CI #46851771485](https://github.com/manufact-test/nomusic/actions/runs/46851771485), sanitized artifact `#15589947437`; analyzer/source commit `7a12f1451016471ba2097e1b96f39a2cf8659076`. Five official ARM64 splits and six DEX were verified; 230,533 method bodies were scanned. Only sanitized JSON was retained; binary inputs were deleted, the owner phone was untouched, and CELIKOM runtime was unchanged.

### Newly established static setter route

- The Yandex-extended `androidx.media3.exoplayer.ExoPlayer` interface has `R0(Lt9j;)`, `S0(Lt9j;)`, and `V0(Lt9j;, long)`; four concrete implementations were found (`Lfxc`, `Lro7`, `Lwxc`, `Lyzt`).
- `Lyzt.y(Lwzi;, J)` converts `Lwzi` through `Lq9j.c(Lwzi;) → Lt9j` and calls `V0`; `Lyzt.U(Lwzi;)` converts through the same function and calls `S0`.
- `Lyzt.R0/S0/V0` create a Yandex wrapper `Lwxo` through `f1` and delegate to `Lfxc.R0/S0/V0`, which call `Lfxc.E1`. The `E1/M1` bodies are the immediate next target.
- `Lwxo` extends Yandex `Lt9j`; it is not yet proven to be the actual Media3 `MediaSource`.

### What remains unproven

- The exact `Lwzi` returned by current-item `M0()` has not been joined by object identity to the `Lwzi` passed to `Lyzt.y/U`. `Lwzi` is not a Media3 `MediaItem`.
- The signed DEX census found 19 descendants of `Lt9j`, 40 of `Lv38`, and 17 implementors of `Le48`; 33 `Le48.a() → Lm48` calls were observed. This does not establish the same selected Factory/source through first DataSource open/read.
- No direct Media3 `MediaSource` or `DataSource` hierarchy/callsite was established in the packaged DEX. The actual adapter and decoder-facing prepare boundary remain UNKNOWN.
- The broad player-call collector overflowed (1,601 total, 1,200 retained, 401 overflow); its sample is not exhaustive. Next audit must filter for exact setter/current-item methods.
- `Lo4y.c` remains only a static candidate: one direct caller in `Llky.invokeSuspend` at ordinal 361, with its `Lwzi` argument returned by `Lo4y.d`. Runtime execution and selected queue identity are not proven.

**Current decision:** a Yandex-source-to-player-setter method path is now PROVEN statically; active selected-item identity, MediaSource adapter, DataSource open/read identity, decoder prepare, and hook selection remain UNKNOWN. Keep Proxy dormant and BETA74 unchanged.

**Next focused work:** retain `Lq9j.c`, `Lyzt.y/U/f1/R0/S0/V0`, `Lfxc.E1/M1`, `Lwxo`, and all `Lro7` delegators; join `M0()` to the exact setter `Lwzi`; then trace the same Factory/source through `Le48 → Lm48 → Lha4 → Lv38` to first open/read and decoder prepare. Compare all five `Lnro.<init>` callers. Do not select a hook before this chain is complete.

See the detailed evidence matrix in [A1-170GPR-LO4Y-CALLER-FACTORY-PLAYER-TRACE-20261202.md](A1-170GPR-LO4Y-CALLER-FACTORY-PLAYER-TRACE-20261202.md).

---

## 1. Точка сохранения

- Original exact signed ARM64 register audit: CI `#46741896923`, artifact `#15538811922`. Latest signed audits: bounded type/ingress CI `#46833517104` and wrapper-field join CI `#46836625121`, artifact `#15582701564`. The exact Factory field written by the returned wrapper constructor is now joined to the exact field read by `Lo4y.c`; see section 21. No Android runtime or owner APK was changed.
- BETA74 owner/runtime baseline: `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- Текущая работа — read-only анализ подписанного Yandex #170gpr и отдельный dormant JVM Proxy scaffold.
- Никакой новый APK не выпускался, CELIKOM audio runtime не подключался, ChromaSync не устанавливался и не запускался, владелец телефон не тестировал.

**Главное направление:** восстановить и перенести принцип реально найденной у ChromaSync архитектуры — подмену штатного Factory/DataSource внутри штатной цепочки Yandex. Не возвращаться к самостоятельным поздним PCM/AudioTrack экспериментам.

## 2. Сначала прочитать

1. Этот документ.
2. `docs/android/NEXT-CHAT.md`.
3. `docs/android/A1-SOURCE-FIRST-ARCHITECTURE-RULE-20261130.md` — неизменные ограничения source-first.
4. `docs/android/A1-SIGNED-ALBUM-PROVENANCE-AND-S08-CHRONOLOGY-HANDOFF-20261201.md` — прежняя линия Track/Album/S08; сохранить как supporting evidence, но не путать с текущей главной задачей.

## 3. Что найдено в ChromaSync

Артефакты:
- `ChromaSync-Clone-3.0.1.apk`, 102,572,843 bytes, SHA-256 `4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d`.
- Встроенный `assets/lspatch/origin.apk`: Yandex Music `2025.10.4 #120.1rur`, 6 DEX; SHA-256 `d54e58c6b7720a2d161758f41ce8d3c08d7d5cc6e9587b3976383ee2f829905b`.
- Ранее отдельно проверенный signed Yandex `2025.10.4 #120.1gpr`, XAPK SHA-256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`, 6 DEX.

Восстановленная схема:
1. ChromaSync регистрирует LibXposed interceptors.
2. В обработчике Xposed Chain получает аргументы штатного вызова и заменяет `DataSource.Factory` через `Chain.proceed(args)`.
3. Первый dynamic Proxy реализует Factory interface.
4. При вызове Factory создаётся второй Proxy, реализующий DataSource interface.
5. Второй Proxy читает локальный файл через `RandomAccessFile`, учитывая DataSpec position/length, read, EOF, seek и close.
6. Вне самих Proxy есть file bridge и связь исходного Track/локального трека/очереди. Не сводить весь механизм к одному Factory Proxy.

Известные классы embedded #120:
- `Lc/pr` — reflection preparation / `Proxy.newProxyInstance()`.
- `Lc/rr` — LibXposed hook registration и local-file checks.
- `Lc/mr` — Xposed Chain handler, изменяет аргументы и вызывает `proceed(args)`.
- `Lc/nr` — Factory Proxy handler.
- `Lc/or` — DataSource/file operations.
- `Lc/g1` — локальный File и RandomAccessFile state.
- `Lc/w9` — local file / `Uri.fromFile()`.
- Factory interface `LCC2$a;`, DataSource interface `LCC2;`, inherited Reader `LvC2;`.

Отдельная identity/materialization линия embedded #120:
- `Lc/tm`: finalFile, partialFile, opaqueHandle, operation ID.
- `Lc/qr`: real File, original Track, duration.
- `Lc/ly`: donorTrack/localId/modifiedTrack/queueItem и связи оригинального и локального трека.

## 4. Исторический результат #120 RUR ↔ GPR

[CI #50](https://github.com/manufact-test/nomusic/actions/runs/46702347448) SUCCESS для embedded `#120.1rur` ↔ signed `#120.1gpr`:
- 35/35 candidate classes present.
- 327 common method signatures.
- 304 common candidate method bodies; 286 byte-identical, 18 changed.
- All 18 changed bodies fully traced; semantic call/field/branch/type traces matched.
- All three old hook targets found: two byte-identical, Child semantically identical.
- DataSource.Factory/DataSource contract present.
- Result: `STATIC_HOOK_AND_SOURCE_FACTORY_PATH_COMPATIBLE_ACROSS_RUR_GPR`.

Это относится только к старому #120. Оно **не переносится автоматически** на BETA74 host #170gpr.

## 5. Точный target #170gpr — CI #59

[CI #59](https://github.com/manufact-test/nomusic/actions/runs/46721380472) SUCCESS означает, что read-only audit завершился корректно. Это **не** означает, что ChromaSync совместим с #170gpr.

Подписанная цель:
- Yandex Music `2026.10.3 #170gpr`.
- versionCode `24026531`, package `ru.yandex.music`.
- 6 DEX, 30,377,222 bytes.
- Официальная подпись проверена.
- APK SHA-256: `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`.

Cross-reference:
- Найдены только 3 из 35 фиксированных ChromaSync candidate classes; 32 отсутствуют.
- Все три прежние ChromaSync hook target signatures отсутствуют в #170gpr:
  - `LOxa;->goto(LyEa;)Ljava/lang/Object;` — `UNKNOWN_SIGNATURE_MISSING`.
  - `LVN7;->if(LaC7;)LAA4$d;` — `UNKNOWN_SIGNATURE_MISSING`.
  - `LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;` — `UNKNOWN_SIGNATURE_MISSING`.
- Common hook target signature count = 0.
- Fixed descriptor/class contract comparison = false.
- Overall `transferability_status=STATIC_COMPATIBILITY_NOT_ESTABLISHED`.
- `read_only=true`; `runtime_playback_verified=false`.

**Вывод:** не подставлять старые обфусцированные имена в новый Yandex. Надо заново найти функциональные аналоги hook points в #170 по структуре вызовов, аргументам и call/data flow.

## 6. Что совпадает по функциональным ролям в #170gpr

Отдельный role-based audit обнаружил полноценный Factory/DataSource API shape. Это не exact descriptor equality, а соответствие ролей:

| Роль | ChromaSync #120 | Yandex #170gpr |
|---|---|---|
| Factory interface | `LCC2$a;` | `Le48;` |
| DataSource interface | `LCC2;` | `Lm48;` |
| inherited Reader | `LvC2;` | `Lv38;` |
| Factory create | `for()LCC2;` | `a()Lm48;` |
| DataSource open | `if(LUC2;)J` | `b(La58;)J` |
| read | `read([BII)I` | `read([BII)I` |
| close | `close()V` | `close()V` |
| URI | `new()Landroid/net/Uri;` | `getUri()` |
| TransferListener | `else(LVJa;)V` | `p(Lcuv;)V` |

Target #170:
- Factory interface `Le48;`, implementation `Lga4;`.
- DataSource interface `Lm48;`, concrete implementation `Lha4;`.
- Reader ancestor `Lv38;`.
- DataSpec type `La58;`.

Все 15 role checks в CI #59 прошли: Factory/DataSource/Reader interface flags and inheritance, create return type, open/read/close, URI, TransferListener and concrete implementor.

**Критически важно:** `publisher_source_role_audit.datasource_contract.role_equivalent=true` — это только совпадение API roles. Оно НЕ отменяет `publisher_target.data_source_factory_contract_matches=false` в fixed cross-version descriptor check. Оно НЕ доказывает, что ChromaSync умеет внедриться в #170gpr, что source выбран для текущего Track или что decoder использует этот DataSource.

## 7. Дополнительная signed local-flow проверка

В #170gpr подтверждены две локальные связи:
- `Lcq7.A → Lcq7.i0` result попадает в primary `Le48` field объекта `Lga4`: один same-basic-block register witness.
- В `Lga4.d` вызов primary Factory `Le48.a()` возвращает `Lm48`, который передаётся как constructor argument в `Lha4`: один same-basic-block argument witness.

Также подтверждено, что `Lga4` — Factory implementation, а `Lha4` — concrete DataSource implementation.

Не доказано:
- `factory_wrapper_constructor_handoffs=[]`: прямой constructor handoff `Lga4` внутри `Lcq7.i0` не найден. Не считать, что способ создания/передачи wrapper уже восстановлен.
- Cross-method/heap/coroutine identity исходного Factory object.
- Связь этого Factory с выбранным текущим Track/MediaItem/queue item.
- Подмена Factory до decoder/player prepare.
- Фактическое чтение альтернативного файла штатным Yandex.

Следовательно, локальные register witnesses — это ограниченные статические факты, а не доказательство end-to-end source selection.

## 8. Dormant two-level Proxy scaffold в CELIKOM

Добавлены:
- `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/NativeProxyDataSourceFactory.java`.
- `android/native-yandex-hooklab/tests/src/NativeProxyDataSourceFactoryTest.java`.
- `.github/workflows/android-native-yandex-proxy-source-jvm.yml`.

[Proxy JVM CI #2](https://github.com/manufact-test/nomusic/actions/runs/46720036619) SUCCESS, **22 assertions PASS**.

Синтетически проверено:
- Factory Proxy возвращает новый DataSource Proxy.
- DataSpec position/length, ограниченный read, EOF, seek/open position.
- close и повторный close.
- stale binding блокируется при создании источника/open/read.
- URI, response headers, TransferListener lifecycle/events.

Это Java 17 synthetic JVM contract test. Не Android instrumentation, не реальный Yandex #170gpr, не proof of hook injection. Scaffold использует injected adapters `DataSpecRangeReader`, `UriFactory`, `TransferListenerBridge` и identity `BindingResolver`.

**Proxy намеренно не подключён к `NativeHookEntry`, `HookSpec` или Yandex runtime.** Не подключать, пока не найдены реальные hook targets и строгая identity цепочка.

## 9. Следующий порядок работы

1. Не повторять поиск exact #170 APK — она получена и verified. Не возвращаться к старым #120 obfuscated names.
2. Найти в signed #170gpr функциональные аналоги трёх ChromaSync hook roles: registration/target preparation, Chain handler that replaces the Factory argument, Child/player preparation callsite. Сначала построить широкую bounded method fingerprint/callsite matrix по всем DEX.
3. Идентифицировать метод, который принимает штатный Factory argument и до prepare передаёт изменённый аргумент дальше. Требовать точную роль параметра/аргумента и цепочку вызовов, не только присутствие `Proxy.newProxyInstance`.
4. Проследить выбранный current Track/MediaItem/queue item → разрешённый file binding → Factory Proxy → DataSource Proxy → DataSpec open/read. Keep evidence tiers separate: API role, local register flow, cross-method identity, pre-prepare binding, runtime.
5. После доказательства hook target и identity адаптировать dormant Proxy под реальные #170 interfaces и DataSpec; расширить JVM tests и добавить Android 13 instrumentation. Пока всё остаётся dormant.
6. Только после всех static/JVM/Android gates планировать один owner APK и один осмысленный Honor 50 test. Сейчас APK и телефон не нужны.

## 10. Архитектурные запреты и границы

- Один штатный Yandex player. CELIKOM выбирает полноценный разрешённый source **до** decoder preparation.
- Никакого второго player, PCM/AudioTrack, equalizer/DSP, late mixing, post-decoder replacement или ручной синхронизации.
- Не применять original DataSpec byte offsets к alternate file без отдельной доказанной range map.
- Не ослаблять Track/MediaItem/queue identity, issuer/grant или Album/edition/generation checks. Не использовать title/latest/global lookup.
- Если alternate не готов, original source играет целиком на этот playback; никаких прыжков между original/alternate через несколько секунд.
- Не менять `main`, `stable`, Windows, OTA, backend, production или owner BETA74 drafts.
- Сохранять BETA48 acoustic-positive archive и всю предыдущую BETA историю.
- Raw owner TXT и third-party APK bytes не коммитить.

## 11. Рабочие файлы

- `android/native-yandex-hooklab/ci/audit_chromasync_module.py` — ChromaSync module audit.
- `android/native-yandex-hooklab/ci/audit_chromasync_yandex_crossref.py` — dual-host / #170 cross-reference and role mapping.
- `android/native-yandex-hooklab/audit_native_obfuscated_datasource_shape.py` — signed #170 DataSource interface shape.
- `android/native-yandex-hooklab/audit_native_source_factory_register_handoff.py` — signed local factory/source register flow.
- `android/native-yandex-hooklab/tests/test_chromasync_yandex_crossref.py` — cross-reference and role-equivalence tests.
- `android/native-yandex-hooklab/tests/test_native_source_factory_register_handoff.py` — local register-flow tests.
- `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/NativeProxyDataSourceFactory.java` — dormant two-level Proxy scaffold.
- `android/native-yandex-hooklab/tests/src/NativeProxyDataSourceFactoryTest.java` — synthetic Proxy contract tests.
- `.github/workflows/android-a1-chromasync-module-static-audit.yml` — signed static audit CI.
- `.github/workflows/android-native-yandex-proxy-source-jvm.yml` — isolated Proxy JVM CI.
- `android/native-yandex-hooklab/audit_native_source_real_callers.py` — bounded caller analysis and semantic hook-candidate matrix.
- `android/native-yandex-hooklab/tests/test_native_source_real_callers.py` — caller and candidate-classification tests.
- `android/native-yandex-hooklab/tests/fixtures/yandex_170gpr_semantic_hook_candidate_fixture.json` — sanitized signed-#170 metadata fixture; no APK/DEX bytes.
- `docs/android/A1-170GPR-SEMANTIC-HOOK-CANDIDATE-MATRIX-20261201.md` — current candidate mapping and proof limits.
- `.github/workflows/android-a1-source-hook-candidate-tests.yml` — no-download unit-test CI.



## 12. Semantic hook-candidate mapping after exact #170 ABI parity

### Exact binary reuse and one-time re-fetch

CI #59 compared the signed #170gpr ARM64 base APK against the previously signed ARMv7 base APK; all six DEX entry names and hashes matched. The one-time exact ARM64 re-fetch in CI #46734993813 then verified the same base APK SHA-256 and all five official split signatures. The XAPK/APK/DEX bytes were deleted after profiling; only the sanitized report artifact was retained. At the time of this historical checkpoint, no repeat download had yet been authorized. This restriction is superseded by the standing owner authorization dated 02.12.2026.

### ChromaSync's three relevant module-side roles

The existing module audit gives a more precise sequence:

- `Lc/pr;-><init>`: reflective target preparation.
- `Lc/rr;->b`: registers three `Lc/mr` Chain interceptors and one separate `Lc/w9` player-path interceptor.
- `Lc/mr;->b`: Chain handler; reads arguments, recognizes `dataSourceFactory` and `mediaItem`, and calls `Chain.proceed(args)` with the replacement.
- `Lc/pr;->a`: dynamic Proxy creation.
- `Lc/nr`: Factory Proxy handler.
- `Lc/or`: DataSource/file operations backed by `RandomAccessFile`.

The registration/target-preparation code is in the ChromaSync module, not in the Yandex host. Do not invent a Yandex-side Xposed-registration equivalent.

### Host-side #170 candidates

1. **Factory construction:** `Lcq7.i0` calls `Lcq7.A`; the exact signed audit confirms the primary `Le48` field store on `Lga4` within one basic block.
2. **Factory → DataSource:** `Lga4.d` calls `Le48.a()`; the returned `Lm48` reaches `Lha4.<init>` in one same-basic-block argument witness.
3. **Primary `Lnro.<init>` candidate:** the constructor accepts `Le48` at explicit parameter index 1 and has five direct callers. All five method bodies were profiled in exact signed ARM64 CI #46734993813.
4. **`Lo4y.c` route:** `Lcq7.i0` returns a wrapper whose projected field may flow to `Lnro.<init>` argument word 2 across a conditional branch. Actual call and object identity remain unproven.
5. **Alternate `Lo4y.a` route:** calls `Lcq7.D` (return type `Lkq7;`). `Lcq7.D` itself calls `Luiq.<init>` with a signature accepting `Le48` at explicit parameter index 2 and calls `Lcq7.A` twice. This is a separate builder-shaped route, not a proven handoff into `Lnro`.
6. **Alternate `Lo4y.b` route:** calls `Luiq.<init>`, whose signature accepts `Le48` at explicit parameter index 2. The actual register supplied and any relation to the `Lnro` constructor argument are unproven.
7. **Other direct callers:** `Lal8.c` and `Lmro.c` are direct `Lnro.<init>` callers but have no observed `Lcq7.i0` wrapper-field projection in the retained focused profiles.
8. **Secondary lifecycle candidate:** `Locv.i0 → Lero.<init>` has a separate may-flow to `Lero.<init>` argument word 2. Keep it separate from the `Lo4y/Lnro` path.

### Role mapping and status

| ChromaSync role | #170gpr candidate | Status |
|---|---|---|
| Registration / target preparation | No direct host equivalent; `Lcq7.i0/Lcq7.A` are factory setup only | Host registration analogue not found |
| Chain handler replacing Factory arg | `Lnro.<init>`; five direct callers, with `Lo4y.c` i0 may-flow and alternate `Lo4y.a/b` Factory-shaped calls | Candidate paths only; no callsite selected |
| Child / player source construction | `Lo4y.a/b/c → Lnro.<init>`; secondary `Locv.i0 → Lero.<init>` | All five direct callers profiled; Track/argument identity unproven |
| Factory → DataSource | `Lga4.d → Le48.a → Lha4.<init>` | Local register flow confirmed |

The classifier now reports the `Lo4y.a → Lcq7.D` and `Lo4y.b → Luiq.<init>` paths separately. A constructor signature accepting `Le48` is not proof that the same object reaches `Lnro.<init>`.

### Still not proven

- `Lwzi` is the selected current Track/MediaItem/queue item.
- `Lnro` is the active player source rather than a secondary/unused path.
- The exact `Le48` argument register and its origin at each direct `Lnro.<init>` callsite, especially the alternate `Lo4y.a/b` routes.
- The Factory argument is the same instance whose DataSource is later opened.
- The candidate runs before decoder preparation.
- The full hook argument → Factory → DataSource → selected item → decoder chain.
- Runtime source replacement.

### Next bounded investigation

1. The analyzer now captures direct `Lnro.<init>` invoke-register coordinates for each caller, plus the alternate `Lo4y.a/b` callsite windows. Download-free CI #46739788641 passes. Populate these coordinates from the signed target as needed; the standing owner authorization dated 02.12.2026 covers repeat signed-source acquisition.
2. Trace the exact `Le48` value and its origin through `Lo4y.a → Lcq7.D`, `Lo4y.b → Luiq.<init>`, and `Lo4y.c → Lcq7.i0`; keep the paths distinct until identity is proven.
3. Resolve `Lal8.c` and `Lmro.c` as direct callers with no observed `i0` wrapper-field projection.
4. Prove the selected Track/MediaItem/queue identity and actual pre-decoder prepare boundary.
5. Keep Proxy dormant. The original one-time workflow was consumed. This does not restrict later downloads: the standing owner authorization dated 02.12.2026 permits repeat signed-source acquisition.


**Точка передачи:** latest source/audit update includes the exact ARM64 one-time acquisition workflow and alternate Factory-path classifier; always check the live branch HEAD. CI #46734993813 verified the signed target and profiled all five direct `Lnro.<init>` callers. `Lo4y.c` has the branch-crossing `Lcq7.i0` wrapper-field may-flow; `Lo4y.a/b` expose separate Factory-shaped paths (`Lcq7.D` and `Luiq.<init>`). Exact callsite argument registers, current Track identity and pre-decoder binding remain unproven. Sanitized report artifact #15536305411 is attached to CI #46734993813. The original one-time workflow is historical. Repeat downloads are covered by the standing owner authorization dated 02.12.2026.


## 13. Previous caller-census correction (historical; superseded)

The earlier no-download update enumerated the five direct `Lnro.<init>` callers and expanded the analyzer focus, but the retained report still lacked four method bodies. That checkpoint is superseded by the exact signed ARM64 profile in section 14 below. Do not treat the old incomplete-profile status as current.


## 14. Exact signed ARM64 five-caller profile — CI #46734993813

The one-time exact ARM64 acquisition verified Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, base APK SHA-256 `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`, XAPK SHA-256 `90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3`, and all five split signatures against official signer SHA-256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`.

All five direct callers of `Lnro.<init>` were profiled:
- `Lal8.c(Lwzi;)Lt9j;`
- `Lmro.c(Lwzi;)Lt9j;`
- `Lo4y.a(Lxfs;,Ljgv;,Lwzi;,Lbgs;)Lnro;`
- `Lo4y.b(Lxfs;,Ljgv;,Lwzi;,Lbgs;)Lnro;`
- `Lo4y.c(Lxfs;,Ljgv;,Lwzi;)Lnro;`

Findings:
- `Lo4y.c` retains the branch-crossing `Lcq7.i0` wrapper-field may-flow to `Lnro.<init>` argument word 2. Actual runtime call, Factory object identity and selected Track remain unproven.
- `Lo4y.a` calls `Lcq7.D` (return type `Lkq7;`). `Lcq7.D` has a separate `Luiq.<init>` call whose signature accepts `Le48` at explicit parameter index 2 and calls `Lcq7.A` twice. This is a separate builder-shaped route, not a proven `Lnro` Factory handoff.
- `Lo4y.b` calls `Luiq.<init>` whose signature accepts `Le48` at explicit parameter index 2. The actual register passed at that call and its relation to `Lnro.<init>` are not proven.
- `Lal8.c` and `Lmro.c` are direct callers but have no observed `Lcq7.i0` wrapper-field projection in the retained profile.

The full sanitized JSON report is artifact `celikom-a1-yandex-170gpr-arm64-five-caller-audit` (ID `15536305411`) attached to [workflow run #46734993813](https://github.com/manufact-test/nomusic/actions/runs/46734993813), retained until 31.12.2026. No third-party APK/XAPK/DEX bytes were uploaded or committed; this public repository retains only sanitized structural metadata. The downloaded package was deleted after analysis.

**Next exact task:** use the corrected analyzer on the exact signed #170gpr source to capture all five `Lnro.<init>` argument-register coordinates and trace `Le48` origins through `Lo4y.a → Lcq7.D`, `Lo4y.b → Luiq.<init>`, and `Lo4y.c → Lcq7.i0`. The original one-time workflow is historical. Repeat downloads are covered by the standing owner authorization dated 02.12.2026. No hook selection, Proxy wiring, APK build or phone test is authorized by this static result.


## 15. Exact constructor register capture correction (01.12.2026)

A review of the one-time signed report [#15536305411](https://github.com/manufact-test/nomusic/actions/runs/46734993813) found that the five direct caller bodies were profiled but their `Lnro.<init>` invoke-register coordinates were not retained. The earlier analyzer only retained method summaries and selected bounded may-flow events; its `PRODUCERS` set omitted `Lnro.<init>`, `Lcq7.D` and `Luiq.<init>`.

The analyzer was corrected at `c070a712b4203db1b37bccd55644f831a4e37ed7` to capture exact invoke argument-register coordinates for the five direct `Lnro.<init>` callers, plus the alternate `Lo4y.a → Lcq7.D` and `Lo4y.b → Luiq.<init>` paths. The `Lo4y.c` wrapper-field may-flow now carries its sink register and invoke ordinal. The classifier reports missing register coverage and remains fail-closed; register coordinates alone do not prove the same Factory object, selected Track, runtime call, or pre-decoder binding.

Download-free CI [#46739788641](https://github.com/manufact-test/nomusic/actions/runs/46739788641) passed (19 semantic-candidate + 8 Factory/DataSource tests). No APK download, Android runtime change, owner phone test or Proxy wiring occurred.

The exact signed ARM64 #170gpr acquisition in CI #46734993813 is historical and its one-time workflow is disabled. A new signed acquisition may be run under the standing owner authorization dated 02.12.2026; no per-run approval is required. At this checkpoint no hook was selected, source-first remained NOT_CONNECTED, and BETA74 remained the baseline.

## 16. Owner-approved exact signed ARM64 Factory register audit — CI #46741896923

The owner approved one additional fetch of the same pinned Yandex Music 2026.10.3 #170gpr ARM64 package. CI [#46741896923](https://github.com/manufact-test/nomusic/actions/runs/46741896923) completed SUCCESS:
- VersionCode 24026531, package ru.yandex.music, ABI arm64-v8a.
- All five publisher-signed splits verified against official signer SHA-256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`.
- Base APK SHA-256 exactly `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`.
- Only sanitized JSON artifact [#15538811922](https://github.com/manufact-test/nomusic/actions/runs/46741896923) was retained. Original XAPK/APK/DEX bytes were deleted; no publisher binaries were uploaded or committed. Owner phone and CELIKOM runtime were untouched.

### 16.1 Exact Factory argument registers at all five Lnro constructor callsites

| Direct caller | Invoke ordinal | Lnro Factory argument word | Register |
|---|---:|---:|---:|
| Lal8.c | 212 | 2 | v13 |
| Lmro.c | 12 | 2 | v3 |
| Lo4y.a | 101 | 2 | v5 |
| Lo4y.b | 153 | 2 | v5 |
| Lo4y.c | 51 | 2 | v2 |

All five direct caller bodies are profiled and all five constructor Factory-slot registers are captured. This is exact callsite-coordinate evidence only; it does not select an active caller.

### 16.2 New Lo4y.a producer-return route

The corrected report's bounded producer-result CFG analysis reports that the return of `Lcq7.D` may-flow into `Lnro.<init>` argument word 2 inside `Lo4y.a`:
- `Lcq7.D` call ordinal 12 uses argument registers `[v11,v12,v0,v14]`; the returned object is placed in v14.
- A later move in the same method copies v14 to v5.
- `Lnro.<init>` call ordinal 101 uses `[v3,v4,v5,v6,v7,v8,v9,v10]`; the Factory argument is v5.
- The CFG may-flow report includes the `Lnro.<init>` argument-word-2 event and a separate `Leyc.a` argument event; bounded search was not truncated.

This upgrades `Lo4y.a → Lcq7.D` from a signature-shaped route to a concrete method-local register may-flow candidate. `Lcq7.D` returns `Lkq7;`; its complete type/identity relation to `Le48;` and the same Factory object across method boundaries are not independently proven. The report does not prove a runtime call, selected Track, active source, or decoder use.

### 16.3 Other routes and their limits

- `Lo4y.c`: `Lcq7.i0` wrapper-field projection may-flows to `Lnro.<init>` argument word 2 / register v2 at ordinal 51, crossing a conditional branch.
- `Lo4y.b`: `Luiq.<init>` receives a `Le48;` argument at word 3 / register v7 at ordinal 62. The later `Lnro.<init>` Factory slot is v5; no register flow from v7 to v5 is proven.
- Inside `Lcq7.D`, a separate `Luiq.<init>` call at ordinal 114 receives its `Le48;` argument in v13. Do not conflate this with `Lo4y.b`.
- `Lal8.c` and `Lmro.c` have exact Factory-slot registers v13 and v3, but their origins remain unknown.

The analyzer source now surfaces producer-return CFG may-flow separately from wrapper-field projection (`d5ae707b1e15f62f7ffc97921274ad3fbcf4a169`). Download-free CI [#46743675471](https://github.com/manufact-test/nomusic/actions/runs/46743675471) passed 20 semantic-candidate tests + 8 Factory/DataSource tests.

### 16.4 Current decision and next bounded work

- Status remains `MAY_FLOW_CANDIDATES_REQUIRE_IDENTITY_PROOF`.
- No hook callsite is selected. No active Track/MediaItem identity, pre-decoder prepare boundary, or continuous hook → Factory → DataSource → selected-source chain is proven.
- The two-level Proxy remains dormant. No APK was built and no owner phone test is requested from this result.
- BETA74 remains the runtime baseline. No Android runtime, main/stable, Windows, OTA, backend or production changes.
- The one-time signed workflow remains disabled as a historical pipeline. This is not a restriction: repeat #170gpr fetches are covered by the standing owner authorization dated 02.12.2026.

Next bounded task: trace the `Lo4y.a → Lcq7.D` return into the `Le48;` Factory contract and correlate the `Lo4y.a` `Lwzi;` input to the exact selected Track/MediaItem. Resolve `Lo4y.b`, `Lo4y.c`, `Lal8.c` and `Lmro.c` as distinct alternatives. Then establish whether `Lnro` is the active source-construction path and locate the actual pre-decoder boundary. Only after the continuous identity chain is proven should the dormant Proxy be adapted and one meaningful owner APK prepared.

## 17. Точка сохранения и следующее продолжение (02.12.2026)

### Актуальная контрольная точка

- Branch HEAD перед этим документационным сохранением: `1ad831311e4b11aab43ab0d660e0bb4e0600e0b4`. Проверять live HEAD перед любыми дальнейшими действиями.
- Последний source/analyzer commit: `d5ae707b1e15f62f7ffc97921274ad3fbcf4a169`.
- Последний тестовый commit: `c7bc694fe914f77f1097f372593de29f0f5cd769`.
- Последующие изменения — документация и отключение одноразового workflow; Android runtime/source BETA74 не менялся.
- Текущий runtime/owner baseline: BETA74 NAV94, source `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`, Honor 50 / Android 13.
- Результат BETA74 телефона: [A1-BETA74-HONOR50-PHONE-RESULT-BETA75-HANDOFF-20261201.md](A1-BETA74-HONOR50-PHONE-RESULT-BETA75-HANDOFF-20261201.md). В двух целевых сессиях S01 и S03–S07 = SAME_SELECTION; S02 и S08 = MISSING; SOURCE_FIRST=NOT_CONNECTED. Setter Album оказался Wrapper token, а не настоящим Album. Этот результат уже разобран — не повторять тот же тест и не просить новую APK ради повторения.

### Подписанный #170gpr: что теперь действительно доказано

Owner-approved CI [#46741896923](https://github.com/manufact-test/nomusic/actions/runs/46741896923) успешно проверил точный Yandex Music 2026.10.3 #170gpr ARM64. Все пять signed splits прошли проверку официальной подписи; SHA-256 base APK совпал с закреплённым значением. Сохранён только обезличенный JSON artifact [#15538811922](https://github.com/manufact-test/nomusic/actions/runs/46741896923). Исходные XAPK/APK/DEX удалены, в репозиторий не добавлялись.

Точные Factory-регистры в прямых вызовах `Lnro.<init>`:

| Caller | Invoke ordinal | Factory argument word | Register |
|---|---:|---:|---:|
| `Lal8.c` | 212 | 2 | v13 |
| `Lmro.c` | 12 | 2 | v3 |
| `Lo4y.a` | 101 | 2 | v5 |
| `Lo4y.b` | 153 | 2 | v5 |
| `Lo4y.c` | 51 | 2 | v2 |

Новый наиболее сильный статический кандидат:
- В `Lo4y.a` вызов `Lcq7.D` имеет ordinal 12; его результат попадает в v14.
- Внутри того же метода результат переносится из v14 в v5.
- `Lnro.<init>` вызывается на ordinal 101, и его Factory argument word 2 — v5.
- Bounded method-local CFG analysis фиксирует may-flow результата `Lcq7.D` в Factory-слот конструктора; поиск не был усечён.
- При этом `Lcq7.D` возвращает `Lkq7;`. Полное отношение `Lkq7;` к контракту `Le48;` ещё не установлено. Это не доказательство одного и того же Factory object между методами, активного runtime-вызова, выбранного Track/MediaItem или использования до decoder prepare.

Остальные кандидаты не смешивать:
- `Lo4y.c`: branch-crossing wrapper-field may-flow через `Lcq7.i0` в Factory slot v2.
- `Lo4y.b`: `Luiq.<init>` получает `Le48;` в v7, но передачи этого значения в последующий Factory slot v5 не доказано.
- `Lal8.c` и `Lmro.c`: регистры v13 и v3 зафиксированы, происхождение неизвестно.
- Внутренний вызов `Luiq.<init>` из `Lcq7.D` с `Le48;` в v13 — отдельный путь, не путать с вызовом из `Lo4y.b`.

Download-free CI [#46743675471](https://github.com/manufact-test/nomusic/actions/runs/46743675471) прошёл: 20 semantic-candidate tests + 8 Factory/DataSource tests. Одноразовый workflow повторного получения #170gpr отключён как исторический конвейер. Это не ограничение на дальнейшую работу: повторные скачивания покрыты постоянным разрешением владельца от 02.12.2026.

### Следующая конкретная задача

Не начинать новый широкий поиск и не переписывать анализатор ради очередной общей матрицы. Использовать сохранённый signed report и существующие source-first материалы.

1. Проверить точный типовой контракт `Lkq7;` ↔ `Le48;`: интерфейсы/наследование/реализация и реальные вызовы. Не считать их совместимыми только из-за may-flow в регистре.
2. Проследить вход `Lwzi;` в `Lo4y.a` до уже существующих доказательств выбранного Track/MediaItem/Descriptor/selection epoch. Требуется тот же конкретный объект и текущая selection/source epoch, а не совпадение по названию или ID.
3. Установить, является ли `Lo4y.a` реальным путём создания активного `Lnro` для выбранного источника. Отдельно оценить `Lo4y.b`, `Lo4y.c`, `Lal8.c`, `Lmro.c`; ни один не выбирать по одному лишь наличию регистра.
4. Проследить один и тот же Factory object дальше к `Lga4.d → Lha4` / DataSource и установить точную границу до decoder prepare. Если непрерывную цепочку доказать нельзя — зафиксировать конкретный разрыв как UNKNOWN/NO-GO.
5. Только после доказанной цепочки hook → selected Track/MediaItem → Factory → DataSource → pre-prepare boundary разрешается адаптация dormant Proxy и полный JVM + Android 13 ARM13 gate. После успешных gates — одна осмысленная owner APK, не серия диагностических APK.

### Жёсткие ограничения

- Не включать старый одноразовый workflow; при необходимости создать новый многоразовый workflow. Повторное получение #170gpr разрешено постоянным разрешением владельца от 02.12.2026.
- Не выбирать hook и не подключать Proxy по одному method-local may-flow.
- Не менять BETA74, не собирать APK на текущем статическом результате, не трогать Honor 50.
- Не использовать второй player, PCM/AudioTrack, позднюю подмену, ручную синхронизацию или обход seek.
- Не ослаблять Track/MediaItem/Descriptor/source identity и S02/S08.
- BETA74 остаётся owner/runtime baseline; приватный phone TXT не коммитить.
- Не трогать main/stable, Windows, OTA, backend, production и архив BETA48.


## 18. Bounded follow-up from retained signed artifact #15538811922 (02.12.2026)

### 18.1 Evidence handling

- Rechecked the live branch before this documentation-only follow-up: `c162756d2958c904e7e554caad055d21878baa77`.
- Inspected only the already-retained sanitized CI artifact `#15538811922` from run `#46741896923`. Its uploaded ZIP SHA-256 is `2f842890158b35ff4a6ab8a187f0d5952770d8f263a6a2594ff8c5b5627efd89`.
- No Yandex APK/XAPK/DEX was fetched again. The one-shot workflow remains disabled. No runtime source, BETA74, Proxy, APK or phone state was changed.
- The raw method profiles in the artifact contain the `Lo4y.a → Lcq7.D` producer-result CFG may-flow. The artifact's embedded semantic matrix predates the follow-up classifier update and lists only the wrapper-field route; use the raw profile together with analyzer update `d5ae707b1e15f62f7ffc97921274ad3fbcf4a169` and download-free CI `#46743675471`, which tests producer-return may-flow separately.

### 18.2 `Lo4y.a → Lcq7.D → Lnro.<init>`: real local may-flow, unresolved type and selection

- `Lo4y.a` directly invokes `Lcq7.D` at ordinal 12 with registers `[v11,v12,v0,v14]`; the result is placed in `v14`. The bounded CFG records a path moving that object to `v5` (ordinal 20), and the `Lnro.<init>` call at ordinal 101 uses `[v3,v4,v5,v6,v7,v8,v9,v10]`. The constructor's Factory slot is argument word 2 / register `v5`.
- Therefore the `Lcq7.D` result has a method-local CFG may-flow into the `Lnro.<init>` Factory slot. The search was not truncated. This is stronger than a signature-only candidate, but it does not prove a runtime call, cross-method identity, selected Track, or active source.
- `Lcq7.D` returns `Lkq7;`. The retained report does **not** contain the `Lkq7` class definition or its direct parents/interfaces. It does show `Luiq` implementing `Le48`, plus a `Luiq.<init>` call inside `Lcq7.D` that accepts a `Le48` argument. Those facts do not establish that the returned `Lkq7` itself implements or extends `Le48`.
- A separate real consumer, `Lxq7.<init>(Lwzi;,Lkq7;)`, reads a `Ldl8;` field from its `Lkq7` argument and invokes `Ldl8.a()`; `Ldl8` implements `Le48` and its `a()` returns `Lm48;` via `Luiq.a()`. This proves that this `Lxq7` path consumes a Factory implementation held by `Lkq7`; it does **not** prove that `Lkq7` itself is a `Le48`, that this is the same `Lkq7` instance passed by `Lo4y.a`, or that it reaches `Lga4.d/Lha4`.
- The `Lwzi;` input to `Lo4y.a` remains untraced to the constructor's first `Lwzi;` argument and to the exact selected Track/MediaItem/Descriptor/selection epoch. The retained `Lo4y.a` profile has no method-entry parameter-register map or structural ingress witness. Matching descriptors alone are not object identity.

**Verdict:** `Lo4y.a` is a valid high-priority local Factory-slot candidate; `Lkq7 ↔ Le48` is still **UNKNOWN**, and its selected-item and runtime identity are not proven. Do not select it as a hook yet.

### 18.3 Separate `Lo4y.c → Lcq7.i0 → Lga4` candidate and its local DataSource chain

- Inside `Lcq7.i0`, `Lcq7.A` returns a `Luiq` object into `v5` (ordinal 29). A new `Lga4` is created in `v6` (ordinals 31–32); two fields declared `Le48;` are stored on that same `Lga4` receiver (ordinals 38–39). The method then passes the same register `v6` as argument word 2 to a wrapper constructor (ordinal 43).
- `Lo4y.c` calls `Lcq7.i0` at ordinal 2, reads a field from the returned wrapper, casts it to `Lga4` and moves it to `v2` on one conditional path. The `Lnro.<init>` call at ordinal 51 uses `v2` as its Factory slot. The retained wrapper-field analysis reports a branch-crossing may-flow with cast type `Lga4;`.
- The same method window also shows a separate branch reading another wrapper field and casting it to `Le48;`. The branch actually selected at runtime is not known.
- `Lga4` implements `Le48`. Its `b()` and `c()` methods call `Le48.a()`, then call `Lga4.d()` on the same `Lga4` receiver. `Lga4.d()` calls an inner `Le48.a()`; the returned `Lm48;` reaches `Lha4.<init>` at constructor argument word 3. `Lha4` open/read/close behavior is profiled. This is a concrete **local** Factory-to-DataSource chain.
- The missing join is the wrapper constructor's parameter-to-field assignment: its class/field identity is redacted in the retained artifact. Thus the `Lga4` passed into the wrapper constructor is not proven to be the exact `Lga4` later read by `Lo4y.c`; nor is the runtime-selected object proven to be the receiver that reaches `Lga4.b/c/d` after `Lnro` construction.

**Verdict:** `Lo4y.c` is the strongest structural candidate for the `Lga4 → Lha4` route, but the wrapper-field identity join, active caller, selected item and runtime DataSource use remain **UNKNOWN**.

### 18.4 Candidate separation and stop point

| Candidate | Factory evidence | DataSource evidence | Still missing |
|---|---|---|---|
| `Lo4y.a` | `Lcq7.D` result `Lkq7` may-flows to `Lnro` Factory slot `v5` | Separate `Lkq7 → Ldl8 → Lm48` consumer path in `Lxq7`; no `Lha4` join | `Lkq7` hierarchy/contract, exact `Lwzi` identity, active call |
| `Lo4y.c` | Wrapper field cast to `Lga4` may-flows to `Lnro` Factory slot `v2` across a branch | `Lga4.b/c → Lga4.d → Lha4` local chain | Wrapper arg-to-field identity, active call, selected item |
| `Lo4y.b` | `Luiq.<init>` receives `Le48` in `v7`; no flow to later `Lnro` slot `v5` | No same-object DataSource join | Factory identity and active call |
| `Lal8.c`, `Lmro.c` | Exact constructor Factory-slot registers `v13` and `v3` only | No origin/DataSource join | Factory origin and active call |

No candidate is selected. The retained artifact does not prove that `Lnro` is the active source for the selected item, does not identify a host hook-registration/Chain replacement callsite, and does not establish a pre-decoder `prepare` boundary. BETA74 S01/S03–S07 phone observations cannot be joined to these obfuscated constructor paths without the missing object identity evidence; S02/S08 remain as documented.

**Next permitted work:** continue only with existing retained evidence and bounded source analysis. If the required `Lkq7` hierarchy, wrapper constructor field join, selected `Lwzi` identity or pre-decoder boundary cannot be recovered from existing material, record the gap and stop. No new signed-target acquisition, Proxy activation or APK is authorized by this result.


## 19. Bounded type/ingress analyzer gates prepared, download-free CI (02.12.2026)

- Live head at the beginning of this continuation: `f322dfe9747ebf21934d84941e7b27473b32f6a8`. All subsequent commits in this continuation modify only signed-source **audit tooling**, synthetic unit tests, a download-free CI workflow and this documentation. BETA74 NAV94 Android runtime remains `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- Added `exact_type_assignability(rel, child, expected)` to `android/native-yandex-hooklab/audit_native_source_real_callers.py`. It evaluates actual transitive DEX superclass/interface relationships for `Lkq7 → Le48`, `Lga4 → Le48` and `Ldl8 → Le48`. Missing class/interface definitions or unresolved parent classes remain UNKNOWN; a complete incompatible hierarchy is reported NOT_ASSIGNABLE. This is emitted under `factory_type_contracts` **only when exact DEX analysis is executed**.
- Added a bounded `trace_lo4y_wzi_argument_to_lnro` pass for `Lo4y.a` and `Lo4y.c`. It derives the `Lwzi` parameter register from the DEX code_item registers/ins_size and traces method-local object-register aliases into the first explicit `Lwzi` constructor argument of `Lnro.<init>`. The output is explicitly `METHOD_LOCAL_CFG_MAY_FLOW` or `NO_METHOD_LOCAL_FLOW_OBSERVED`, **not** proof of selected Track/MediaItem, a specific queue/selection epoch, active runtime caller or pre-decoder use. Wrong parameter layout, register reassignment and missing hierarchy fail closed.
- Download-free workflow [android-a1-170gpr-factory-type-contract-unit.yml](../../.github/workflows/android-a1-170gpr-factory-type-contract-unit.yml) runs only Python compile and synthetic tests; it does not fetch Yandex or build APK. CI [#46759955554](https://github.com/manufact-test/nomusic/actions/runs/46759955554) SUCCESS 23 tests; CI [#46760161881](https://github.com/manufact-test/nomusic/actions/runs/46760161881) SUCCESS 26 tests, including the three `Lwzi` alias/negative tests. No publisher-signed source audit was executed by either workflow.
- Retained old artifacts `#15538811922` and `#15536305411` lack the `Lkq7` definition/interfaces, full `Lo4y.a/c` entry-register/callee-flow metadata and the wrapper constructor field-identity join. They cannot retroactively populate these new checks. **Exact signed-target proof remains UNKNOWN.** No new hook selected; `SOURCE_FIRST=NOT_CONNECTED`; Proxy dormant; no phone APK and no owner phone test.
- Next **bounded** signed check: run the analyzers against the pinned signed version as needed; capture the three contracts plus `Lwzi → Lnro` local flows and wrapper-constructor field assignment. Verify active `Lnro` selected-item/epoch and pre-prepare chain separately; static local results must not promote runtime claims. The historical one-shot workflows stay disabled; create a new repeatable workflow when needed. Standing owner authorization covers signed downloads and CI reruns without per-run approval.


## 20. First approved bounded signed gap audit — exact #170gpr results (02.12.2026)

### 20.1 Acquisition and integrity

- Owner explicitly approved one bounded repeat acquisition after the retained reports proved insufficient. New isolated workflow [#46833517104](https://github.com/manufact-test/nomusic/actions/runs/46833517104) completed **SUCCESS** at analyzer commit `c1a3b6661cf2d4be67c7f80f3763aa992a031de0`.
- Exact Yandex Music `ru.yandex.music` 2026.10.3 `#170gpr`, versionCode `24026531`, ARM64: all five publisher-signed splits verified against official signer SHA-256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`. Base APK SHA-256 remains `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`; XAPK SHA-256 `90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3`.
- Only sanitized JSON artifact [`#15581795313`](https://github.com/manufact-test/nomusic/actions/runs/46833517104) retained (25,504 bytes; archive digest `sha256:99c3ccb597960924b73a46099b7e1f8a5a92910f6c573f561b7f30a2cbb8438d`). Artifact contains one JSON file only. APK/XAPK/DEX inputs were ephemeral and deleted; cleanup assertion passed.
- New workflow `android-a1-170gpr-bounded-gap-audit.yml` is now marked **CONSUMED; DISABLED**. The previously consumed one-shot workflows remain disabled. The one-shot workflow is historical; the standing owner authorization dated 02.12.2026 permits future repeat downloads without per-run approval.

### 20.2 Exact type compatibility is now proven

The new signed DEX hierarchy gate returned:

| Child type | Expected contract | Exact signed DEX result |
|---|---|---|
| `Lkq7;` | `Le48;` Factory | `ASSIGNABLE_BY_DEX_HIERARCHY` |
| `Lga4;` | `Le48;` Factory | `ASSIGNABLE_BY_DEX_HIERARCHY` |
| `Ldl8;` | `Le48;` Factory | `ASSIGNABLE_BY_DEX_HIERARCHY` |

This closes the earlier `Lkq7 ↔ Le48` uncertainty. `Lkq7` is compatible with the constructor's `Le48` Factory contract. It does **not** by itself prove selected-track identity or runtime use.

### 20.3 Separate `Lo4y.a` path

- `Lo4y.a` signature parameters are `[Lxfs;, Ljgv;, Lwzi;, Lbgs;]`; the `Lwzi` entry register is `v13`.
- `Lcq7.D` returns `Lkq7;`; its result has a bounded CFG may-flow to `Lnro.<init>` Factory argument word 2 / register `v5` (producer invoke ordinal 12, move-result ordinal 13, move to Factory register ordinal 20, constructor ordinal 101).
- Exact hierarchy now proves `Lkq7` assignable to `Le48`.
- The new local alias trace did **not** find `Lo4y.a`'s `Lwzi` parameter flowing directly to the first `Lnro` constructor argument. This is a bounded negative result, not proof that no transformed/interprocedural route exists.
- Verdict: valid Factory-slot candidate with compatible type; selected Track/MediaItem input and active invocation remain UNKNOWN.

### 20.4 Stronger paired input/Factory candidate: `Lo4y.c`

- `Lo4y.c` signature parameters are `[Lxfs;, Ljgv;, Lwzi;]`; the `Lwzi` entry register is `v10`.
- The `Lwzi` object has a bounded method-local CFG may-flow into the first explicit `Lnro.<init>` argument at invoke ordinal 51; a conditional branch is crossed.
- At ordinal 2, `Lo4y.c` calls `Lcq7.i0` with registers `[v8,v9,v0]`; the result is in `v8`. A field is read from that returned wrapper, cast to `Lga4;`, and its value has a branch-crossing may-flow into the same `Lnro.<init>` Factory argument word 2 / register `v2` at ordinal 51.
- The projected field has opaque identity token `7af6e64709b40e91beab`, declared as a generic Object field and cast to `Lga4;`. The token is safe to compare across methods but does not reveal the private field name.
- Therefore `Lo4y.c` is currently the strongest **structural** candidate: both the `Lwzi` input and the `Lga4` Factory projection reach the same `Lnro.<init>` callsite. Runtime invocation, selected queue/selection epoch and active source are still NOT proven.

### 20.5 Producer-side wrapper construction and the remaining field join (historical snapshot; superseded by section 21)

The bounded safe-operand window for `Lcq7.i0` shows:

1. `Lcq7.A` result is placed in `v5` (ordinal 29).
2. A concrete `Lga4` is created in `v6` (ordinal 31); its constructor is called at 32.
3. Its internal fields are populated at 33, 35, 38 and 39; `Lga4.h` is called with `v6` at ordinal 40.
4. `v6` is moved to `v2` at ordinal 41.
5. A wrapper object is created in `v4` at ordinal 42; its constructor receives registers `[v4,v1,v2]` at ordinal 43.
6. The wrapper receiver `v4` is returned at ordinal 44.

This is evidence that the `Lga4` object is passed into the constructor of the object returned by `Lcq7.i0`. The current sanitized report does **not** include the wrapper constructor body, so it does not yet prove that the `Lga4` parameter is stored into the exact field later read by `Lo4y.c`.

The earlier handoff analyzer stopped at an unrelated conditional branch before the `Lga4` allocation and therefore missed this constructor handoff. This was an analyzer limitation, not evidence that the handoff does not exist.

### 20.6 DataSource and pre-decoder status

- `Lga4` and `Ldl8` both satisfy `Le48`; `Lga4.b/c → Lga4.d → Le48.a() → Lha4.<init>` remains a confirmed local Factory-to-DataSource chain. The returned `Lm48;` reaches `Lha4` constructor argument word 3; `Lha4.<init>` has `Lga4.d` as its sole direct caller in the captured census.
- The separate `Lxq7.<init>(Lwzi;,Lkq7;)` consumer reads a `Ldl8` field from `Lkq7` and calls `Ldl8.a()`; it is not joined to the `Lo4y.c` object and has no captured direct constructor caller.
- `Lnro`'s direct superclass is `Le93;`; transitive MediaSource assignability and the actual `setMediaSource → prepare` boundary remain UNKNOWN.
- Proof limits from the signed report remain false: `hook_callsite_selected`, `selected_track_or_mediaitem_identity_proven`, `runtime_source_selection_proven`, `pre_decoder_prepare_binding_proven`, `decoder_prepare_boundary_proven`, and `continuous_hook_to_decoder_chain_proven`.

### 20.7 Corrected follow-up analyzer — status at the time of the first signed gap audit (superseded by section 21)

After inspecting the report, the bounded analyzer was corrected to continue past branches that occur **before** the Factory object exists, then track the `Lga4` object into the wrapper constructor. It now:
- captures a stable opaque constructor identity token and verifies that the constructor receiver is the wrapper object returned by `Lcq7.i0`;
- locates that exact constructor across the signed DEX set;
- derives the Factory parameter register from `registers_size/ins_size` and traces it to `iput-object` on constructor `this` across a bounded CFG;
- compares the resulting field token with the `Lo4y.c` projected-field token, without claiming runtime activity.

Download-free CI [#46834613515](https://github.com/manufact-test/nomusic/actions/runs/46834613515) and [#46834832609](https://github.com/manufact-test/nomusic/actions/runs/46834832609) both completed **SUCCESS**: 28 real-caller tests + 16 Factory/DataSource tests each. The tests include branch-before-allocation, constructor receiver/return identity, parameter-to-`this` field store, register overwrite and mismatched-field rejection. These are synthetic unit tests; the corrected pass has **not** yet been executed against signed #170gpr.

### 20.8 Decision at the time of the first signed gap audit (superseded by section 21)

The constructor-field join described as pending here was completed in CI #46836625121. The current decision and next bounded work are recorded in section 21.5: `Lo4y.c` remains the strongest structural candidate, but active playback invocation, selected Track/MediaItem identity, exact Factory-to-DataSource identity and the pre-decoder prepare boundary remain unproven. The one-shot acquisition is complete. Further signed-source downloads and analyses are covered by the standing owner authorization dated 02.12.2026; do not ask for per-run approval.

## 21. Signed wrapper Factory-field join — CI #46836625121 (02.12.2026)

### 21.1 Acquisition, signature and retention

**Standing authorization:** the owner has permanently authorized repeat signed-source downloads, DEX extraction/analysis, CI reruns and implementation work without per-run approval. See [A1-OWNER-STANDING-AUTHORIZATION-20261202.md](A1-OWNER-STANDING-AUTHORIZATION-20261202.md). Old one-shot workflows remain disabled only as historical pipeline records; create a new repeatable workflow when needed. Do not ask the owner again for routine technical work.

- The owner-approved additional acquisition ran once in [CI #46836625121](https://github.com/manufact-test/nomusic/actions/runs/46836625121), **SUCCESS**.
- Exact Yandex Music 2026.10.3 #170gpr, package ru.yandex.music, versionCode 24026531, ABI arm64-v8a. All five splits were independently verified against official signer SHA-256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`; base APK SHA-256 `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`; XAPK SHA-256 `90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3`.
- Download-free preflight passed **28 real-caller tests + 16 Factory/DataSource tests** before acquisition.
- Only sanitized JSON artifact [#15582701564](https://github.com/manufact-test/nomusic/actions/runs/46836625121) retained (25,836 bytes; ZIP digest `sha256:378acd9abab31005f81fd530bbcd7ca53f501fa379e29e6ed74d4cf317949cbb`). No APK/XAPK/DEX binaries were uploaded; temporary inputs were deleted and cleanup assertion passed.
- The one-shot workflow `android-a1-170gpr-wrapper-field-join-once.yml` is now **CONSUMED; DISABLED**. This was the last separately approved signed-source acquisition. Further #170gpr downloads are covered by the standing owner authorization dated 02.12.2026; do not ask again.

### 21.2 Exact producer-side Factory → returned wrapper proof

The corrected signed analyzer found one constructor handoff inside `Lcq7.i0`:

1. The concrete `Lga4` Factory is in register `v2` at the wrapper-constructor callsite (invoke ordinal 43, constructor argument word 2 / explicit parameter word 1).
2. The wrapper constructor receiver is `v4`; the same receiver is returned by `Lcq7.i0` at return-object ordinal 44.
3. The exact wrapper constructor is identified by opaque token `a27e854095ba3424ecbf`. Its Factory parameter is declared as generic `java-object`, not `Le48`; the concrete `Lga4` value is nevertheless the exact value passed in the argument register.
4. In that constructor, Factory parameter register `v2` is stored by `iput-object` onto constructor `this` register `v0`.
5. The field is represented only by opaque identity token `7af6e64709b40e91beab`; its declared type is generic `java-object`. No private field name is emitted.

Result: `WRAPPER_THIS_FIELD_STORE_CONFIRMED`; one returned-wrapper constructor handoff and one exact Factory parameter-to-`this` field store.

### 21.3 Exact consumer-side join in `Lo4y.c`

- `Lo4y.c` invokes `Lcq7.i0` at ordinal 2 with registers `[v8,v9,v0]`; the returned wrapper is placed in `v8`.
- At ordinal 4, `Lo4y.c` reads the field from that returned wrapper object. The field identity token is exactly `7af6e64709b40e91beab`, matching the constructor-side store.
- The field is cast to `Lga4`. Its value has a bounded method-local CFG may-flow to `Lnro.<init>` Factory argument word 2 / register `v2` at invoke ordinal 51; a conditional branch is crossed.
- The `Lwzi` input parameter enters `Lo4y.c` in register `v10` and has a separate bounded method-local CFG may-flow to the first `Lnro.<init>` argument at the same ordinal 51.

**SAME_RETURNED_WRAPPER_FIELD_SLOT_JOINED**

The machine-readable result is `same_field_slot_join_proven=true`, `matched_field_token_count=1`, `producer_returned_wrapper_store_count=1`, `consumer_factory_slot_projection_count=1`.

### 21.4 What this proves — and what it does not

**Now proven statically:** the `Lga4` Factory argument passed into the constructor of the wrapper returned by `Lcq7.i0` is stored in the exact field that `Lo4y.c` reads from the returned wrapper, casts to `Lga4`, and may-flows to the Factory slot of the same `Lnro.<init>` callsite that receives the `Lwzi` argument.

**Still not proven:** that `Lo4y.c` is actually invoked in the active Yandex playback path; that `Lwzi` is the currently selected Track/MediaItem/Descriptor/queue epoch; that the exact Factory object is the one subsequently opened through `Lga4.d → Lha4`; or that `Lnro` reaches the actual `MediaSource → setMediaSource → prepare` boundary before decoder preparation. The report deliberately keeps `same_runtime_wrapper_instance_proven=false`, `active_track_or_runtime_call_proven=false`, `selected_track_or_mediaitem_identity_proven=false`, and all pre-decoder/hook-selection flags false.

This is a strong interprocedural static construction/field-slot/dataflow chain, not a runtime or active-track proof. Do not promote it to a selected hook yet.

### 21.5 Current candidate and next bounded work

- `Lo4y.c` is now the strongest paired structural candidate: both `Lwzi` input and the joined `Lga4` Factory field reach the same `Lnro.<init>` callsite.
- Keep `Lo4y.a → Lcq7.D → Lkq7` separate; it remains another Factory-slot may-flow candidate with type compatibility, but no direct local `Lwzi` ingress to the first `Lnro` argument was observed.
- Next source question: who invokes `Lo4y.c`, through which direct/interface/method-handle/coroutine path, and how its `Lwzi` argument is derived from the active selected item? Then join the `Lnro` Factory to `Lga4.d → Lha4` and resolve the first actual `MediaSource`/prepare boundary.
- The signed source was deleted after this approved run. Caller-census/prepare analysis can be designed and unit-tested using retained evidence, but running it against #170gpr requires a **new separate owner approval**.
- No hook selected, no Proxy activation, no APK, no BETA74 change and no Honor 50 retest. `SOURCE_FIRST=NOT_CONNECTED`; Proxy remains dormant.

### 21.6 Caller census and URI origin — CI #46845783246 / #46847307089 (2026-12-02)

- The direct Lo4y.c caller is in Llky.invokeSuspend. The same coroutine contains Lo4y.b, Lo4y.c, and Lo4y.a branches; all five known Lnro.<init> callers remain in scope (Lal8.c, Lmro.c, Lo4y.a/b/c).
- Lk77.w has 963 direct callers and is a generic coroutine-context helper, not a track repository. Seven relevant callsites are in Llky.invokeSuspend; the callable argument is a Function2 lambda.
- Lw4y.z(Uri) produces Lglz. The URI is nested in Lozi within a Lwzi object. The relevant Llky field store/read and the field used by the lambda constructor are joined by exact field-identity token. This is a URI-bearing Yandex model, but current selected queue Track/MediaItem identity remains UNKNOWN.

### 21.7 Exact Factory field use and custom source abstractions — CI #46846714713 / #46847307089

- Lnro.<init> stores the Le48 Factory parameter in an instance field. The exact field token 2edd230a807c98aeb9d3 is read by Lnro.o.
- Lnro.o invokes Le48.a on that exact field value and receives Lm48. This proves object identity from constructor storage to Factory use.
- Lga4 implements Le48; Lga4.d calls Le48.a and constructs Lha4. Lha4 extends Lm48, which extends Lv38.
- Lnro extends Le93, which extends Lt9j. These are Yandex-side abstractions; direct Media3 MediaSource and DataSource assignability was not established.
- Lgyi.T0 invokes Android MediaController.TransportControls.prepare (plus play/prepare-from-URI/search/mediaId). This is not ExoPlayer decoder preparation. The scan did not prove a relevant setMediaSource → prepare path.

**Decision:** Factory-to-custom-source use is proven, but the Media3 adapter/player boundary and selected-current-item identity remain unresolved. Do not choose a hook or activate Proxy yet.

**Authorization correction:** the earlier statement in §21.5 that another signed-source acquisition requires separate owner approval is superseded by A1-OWNER-STANDING-AUTHORIZATION-20261202.md. The owner has standing authorization for repeat signed-source downloads, CI/workflows, Android code/tests, ChromaSync integration, and private APK builds. No per-run approval is required. Existing safety limits remain: no user-data deletion, phone reinstall, public APK, or production change.

## 22. Owner reaffirmation — ChromaSync is the primary reference; mapping must drive the work (02.12.2026)

The owner explicitly corrected the direction of the previous chat: ChromaSync Clone 3.0.1 is the working competitor/reference, and CELIKOM is being built by recovering and independently reproducing that mechanism. The Yandex #170 investigation is not an independent greenfield research project. This north star is mandatory for every continuation chat.

### ChromaSync mechanism — do not lose the whole system

The already recovered competitor mechanism has five linked parts:

1. Module reflection/registration: Lc/pr and Lc/rr.
2. Three Chain interceptors using Lc/mr, plus separate Lc/w9 player-path interceptor.
3. Three mode-specific Chain behaviors (exact argument/return semantics): mode 2 LVN7.if reads args[0] and returns EXO_PLAYER for a matched binding; mode 1 LOxa.goto replaces args[0] with qr.b and calls Chain.proceed(args); mode 0 LlLb.if reads args[0]/args[2], creates a Factory Proxy and returns a rebuilt LIr8 child/source object. The Factory branch does not call Chain.proceed(args).
4. Two-level dynamic Proxy: Lc/pr.a creates proxies; Lc/nr handles Factory and creates DataSource Proxy; Lc/or implements DataSource/file operations backed by RandomAccessFile and DataSpec range semantics.
5. Separate identity/materialization bridge: Lc/tm, Lc/qr and Lc/ly connect original Track, donor/local Track, queue item, file and operation state.

The three exact reflected host methods in the embedded #120 host are:
- LVN7.if(LaC7;)LAA4$d;
- LOxa.goto(LyEa;)Ljava/lang/Object;
- LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8.

These are version-specific #120 descriptors. Do not copy them into the #170 HookSpec. Map the roles and argument contracts to #170.

### #170 mapping status — preserve the distinctions

- Lyzt and Lfxc: same player engine is used for M0/current-item and source-setter paths; exact M0 Wzi → setter Wzi identity remains unproven.
- Lal8: provider-resolved Q9j router injected into Lyzt; URI/MIME → Lm98.i selector path is already statically established. Do not repeat this work.
- Lal8.c: inner Q9j Factory result is stored in Lgdj child array slot 0; Lnro and Lvus are separate children. Lgdj.a/g(Wzi) forward to slot 0, but Lgdj.o() chooses a dynamic child index for period creation. The active playback child is unknown.
- Lal8's stored Lkc6 selector 2 returns Lkg8 (not Llc6). The static Lnro child branch is joined through Lkg8 → Lkro → Lhro → Lttt open/read/close and period ordering. This does not prove that Lnro is the child selected for current playback.
- Lga4.d → Le48.a → Lha4 is a separate local Factory/DataSource candidate, especially related to Lo4y.c. Do not merge it with Lal8's Lkc6 → Lkg8 route.
- Lnro is a Yandex custom Lt9j abstraction. Its Media3 MediaSource adapter / exact Chain-equivalent hook is not proven.
- The current exact #170 pre-prepare hook argument and selected Track/source binding are not proven. No hook is selected; the two-level CELIKOM Proxy remains dormant.

### Completed bounded deliverable — exact ChromaSync → #170 crosswalk

The exact three-target semantics, argument positions, mode mapping, separate identity bridge and #170 role table are now recorded in [A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md).

**Decision: NO-GO for Proxy activation and owner APK.** The strongest #170 candidate is Lyzt.y/U → Lal8.c(Wzi) → the selected inner Q9j.c(Wzi). It is not yet a safe hook because M0 Wzi → setter Wzi same-object identity is unproven, Lgdj.o()'s active child/Factory is unresolved, and the strict active pre-decoder chain is not joined.

Do not repeat broad Yandex research or completed Lal8/Lkg8/Lnro/Lga4 selector and I/O passes. The next bounded work is only:
1. prove exact current-item M0 Wzi → Lyzt setter Wzi object identity;
2. resolve Lgdj.o()'s dynamic selected child and join its exact Factory to the DataSource instance used for first open/read;
3. only after those pass, adapt the dormant Proxy to the exact #170 Le48/Lm48/La58 contract, run JVM + Android 13 ARM13 gates, and prepare one private owner APK.

Until GO: no runtime code change, no Proxy activation, no APK, BETA74 unchanged and BETA48 NAV68 preserved.

### Evidence and safety wording

The owner treats ChromaSync as the working competitor. Our stored Android 13 CI proves stable native launch for measured windows; those CI runs did not themselves prove audible replacement, login or every playback control. Keep that evidence distinction without demoting the competitor as the primary reference. Do not spend the next phase re-testing competitor launch.

Do not copy the competitor APK, proprietary module code, signer or sigBypassLevel=2. No signature spoofing, Passport/DRM/auth evasion or Play Protect weakening. Keep one native Yandex player and source-first replacement. Preserve BETA74, archived positive BETA48 NAV68, official Yandex installation, owner data and production boundaries.
