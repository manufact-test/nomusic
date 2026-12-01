# CELIKOM Android A1 — ChromaSync DataSource architecture handoff
Дата обновления: 01.12.2026, вечер
Repository: `manufact-test/nomusic`
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 1. Точка сохранения

- Source/audit code commit: `e38d614cdb683104e15e9299a1ed5a49f0d200c2` (five-caller focus + fail-closed classifier). Test correction commit: `49f2a7b2d1441cdcac0a0dcbfd94115284c50cc3`. This document update is documentation-only.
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

### Reuse the already verified binary; do not download again

CI #59 compared the exact signed #170gpr ARM64 base APK against the previously signed ARMv7 base APK. All six DEX entry names and all six DEX byte hashes matched. The prior detailed ARMv7 static source/caller reports therefore apply to the ARM64 target. No new #170 download is needed for this continuation.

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
3. **Primary Factory argument candidate:** `Lnro.<init>` has a `Le48` parameter at explicit parameter index 1. In `Lo4y.c`, a wrapper-field value may flow to constructor argument word 2. This flow crosses a conditional branch; the audit does not prove the actual runtime call or cross-method object identity.
4. **Secondary lifecycle candidate:** `Locv.i0` has a separate may-flow to `Lero.<init>` argument word 2. Keep it separate from the `Lo4y/Lnro` path.

### Role mapping and status

| ChromaSync role | #170gpr candidate | Status |
|---|---|---|
| Registration / target preparation | No direct host equivalent; `Lcq7.i0/Lcq7.A` are factory setup only | Host registration analogue not found |
| Chain handler replacing Factory arg | `Lnro.<init>`, possible value flow from `Lo4y.c` | Candidate only; branch-crossing may-flow |
| Child / player source construction | `Lo4y.c → Lnro.<init>`; secondary `Locv.i0 → Lero.<init>` | Candidate source-construction paths only |
| Factory → DataSource | `Lga4.d → Le48.a → Lha4.<init>` | Local register flow confirmed |

The new `classify_semantic_hook_candidates` helper in `audit_native_source_real_callers.py` emits this bounded matrix. Its sanitized fixture and negative tests prevent a may-flow from being promoted to a hook proof. [Test-only CI #46728312356](https://github.com/manufact-test/nomusic/actions/runs/46728312356) passed: 13 source-caller tests total (5 new candidate-classification tests) and 8 Factory/DataSource register-flow tests. That workflow did not download publisher binaries or touch the phone.

### Still not proven

- `Lwzi` is the selected current Track/MediaItem/queue item.
- `Lnro` is the active player source rather than a secondary/unused path.
- The Factory argument is the same instance whose DataSource is later opened.
- The candidate runs before decoder preparation.
- The full hook argument → Factory → DataSource → selected item → decoder chain.
- Runtime source replacement.

### Next bounded investigation

Continue from `Lo4y.c → Lnro.<init>`: inspect callers above `Lo4y.c`, resolve `Lnro/Le93` and `Lwzi` semantics, and scan every method that accepts `Le48` or constructs a source from it. Keep the Proxy dormant. Do not trigger the existing module static-audit workflow or the signed analyzer's `run()` path for this step, because those paths download #170gpr again. Reuse the existing CI #59 parity result and prior signed reports.


**Точка передачи:** source/audit code commit `5396a168a9bf13898accaaf169b2d3ba49ca6a0e`; CI #59, Proxy JVM CI #2 and test-only semantic hook CI #46728312356 are green. The signed six-DEX census found five direct callers of `Lnro.<init>`: `Lal8.c`, `Lmro.c`, `Lo4y.a`, `Lo4y.b`, `Lo4y.c`. Only `Lo4y.c` has a retained may-flow profile; the other four bodies were not retained. The analyzer now targets all five and refuses to select a callsite while the census is incomplete. Current-track identity and pre-decoder binding remain unproven. Continue from this candidate mapping; do not redownload #170gpr.


## 13. Caller-census correction — five direct Lnro constructor callers

The prior signed six-DEX census (run #42819113120) found five direct callers of `Lnro.<init>`: `Lal8.c`, `Lmro.c`, `Lo4y.a`, `Lo4y.b`, and `Lo4y.c`. Only the last one appears in the retained focused method-body report. Its projected Factory field may reach constructor argument word 2 across a branch; this is not runtime identity or an actual-call proof.

The no-download analyzer update now includes all five caller methods in its focus set, computes wrapper-field projections and input-register windows for all five, records whether each method body was actually profiled, requires the signed direct-caller census to match the profiled method set, and never selects a callsite from may-flow alone.

The unit tests cover the incomplete real fixture, a complete synthetic five-caller profile, and a census-count mismatch. Download-free CI [#46732542844](https://github.com/manufact-test/nomusic/actions/runs/46732542844) passed: 16 caller-candidate tests + 8 Factory/DataSource tests. **No #170gpr binary was downloaded again.** The old run retained no APK/DEX artifact, so the four missing method bodies remain unavailable without an explicit new signed-binary analysis. Do not start that re-fetch without owner approval. Keep BETA74 and the dormant Proxy unchanged.
