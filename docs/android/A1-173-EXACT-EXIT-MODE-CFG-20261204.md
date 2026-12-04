# CELIKOM Android A1 — #173 exact exit mode register/CFG proof, 04.12.2026

> **АКТУАЛЬНО #174 / 04.12.2026 — source-first listener recovery TESTED, native APK still NO-GO.** Commit [`58d7731a`](https://github.com/manufact-test/nomusic/commit/58d7731a1ee98e6c8e2a8711ccb2ba7958bd47d2) завершает атомарную/retryable регистрацию transfer listener у одного уже выбранного `NativeDeferredDataSourceFactory`: не теряются callbacks, если оригинальный DataSource отказал в `p(listener)` до первого `open` или после него, при повторе не создаётся новый publisher Factory и нет double-register. Синтетические source-first JVM [#47314136604](https://github.com/manufact-test/nomusic/actions/runs/47314136604) **SUCCESS**, two-level JVM [#47314136521](https://github.com/manufact-test/nomusic/actions/runs/47314136521) **SUCCESS**; Android read-only module compile [#47313978101](https://github.com/manufact-test/nomusic/actions/runs/47313978101) **SUCCESS** для идентичного production source. Пассивный signed static #170 [#47313469895](https://github.com/manufact-test/nomusic/actions/runs/47313469895) **SUCCESS**, но **точное значение branch guard на пути `Lxx0.run→killProcess` НЕ доказано** (`CONFLICTING_OR_UNKNOWN_GUARD`), поэтому гипотеза о связи с независимо подписанным `EXIT_SELF` НЕ является root cause. Ранее `Lhi2.j` mode=2 доказан лишь статически. Без publisher-authorized native host остаются неподтверждёнными real selected Factory→decoder→PCM и аудиоподмена «Как в 2010-м». **Не выдавать APK**. [Подробности #174](A1-174-SIGNED-EXIT-AND-DEFERRED-LISTENER-20261204.md). 


**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Static code:** `f22bd83fd3b55939cce0fe4c4d56b0a84b08847e`, `ed14ae345250d10c34b7d4e76df09912430b75ef`, `f2f77d895e1c5049666e0e27d1c6b46d5753a127`.  
**Read-only signed CI:** [#47300530720](https://github.com/manufact-test/nomusic/actions/runs/47300530720), **SUCCESS**.  
**Product release:** **NO-GO**, no new owner APK, no observed decoder playback.

## Exact signed Xx0 constructor modes — new evidence

On pinned untouched publisher-signed Yandex Music 2026.10.3 #170gpr six DEX, `android/native-yandex-hooklab/ci/a1_exit_arg_dataflow.py` now decodes actual Dalvik `invoke-direct` argument registers and performs forward exact-constant analysis through verified ordinary CFG edges **and parsed DEX exception/try-catch handler edges**. At a join, conflicting or unknown mode values remain `NOT_PROVEN`; exception entry invalidates all constants. It does not expose third-party bytecode, strings, APKs, sessions or accounts.

`audit_native_exit_schedule_by0.py` now attaches `exact_case` to each `Lxx0;.<init>(Landroid/content/Context;I)V` constructor callsite rather than confusing a nearby constant with a constructor argument.

| Signed caller | Former nearby-constant status | Verified exact constructor int | Confidence |
| --- | --- | --- | --- |
| `Lby0.a()V` | `NOT_PROVEN` | **1** | exact CFG argument |
| `Lby0.p(Context)V` | 0 nearby only | **0** | exact CFG argument incl. exceptional paths |
| `Lhi2.j(Object)Object` | 2 nearby only | **2** | exact CFG argument incl. exceptional paths |

All three have `exact_argument_dataflow=true`, `runtime_execution_proven=false`. In #173 the new parser has **19 passing synthetic regression tests**, covering conflicting/same branch merges, move chains, register clobbering and wide writes, exact invoke forms, catch-handler agreement/conflict and malformed catch targets. Original static audit test suites also pass (4+5+4).

## Combined meaning with #171/#172

Earlier ARM13 independent-signer versus publisher-signed A/B [#47296176928](https://github.com/manufact-test/nomusic/actions/runs/47296176928) confirmed independent copy MAIN exits itself with `REASON_EXIT_SELF`, `status=0`, while publisher-signed control retains resumed MAIN 75 seconds.

Previous read-only signed audit [#47298919423](https://github.com/manufact-test/nomusic/actions/runs/47298919423) found `Lxx0.run()V` invokes both `Process.killProcess` and `System.exit`, with mode 0 and 1 switch cases not reaching termination and switch default statically able to reach it, guarded by process-list/package-prefix logic. `Lhi2.j` schedules a mode=2 runnable. The exact mode=2 argument is **now proven statically**, not just guessed from a nearby `const`.

**Still unproven:** mode=2 actually executes on the failing independent-signature app, the default path guard is satisfied, the exact callsite produces the observed `EXIT_SELF(0)`, or that certificate/Source Stamp triggers it. A static reachable path is not a runtime cause. Do not patch `Lxx0`, spoof publisher signatures, bypass DRM/auth, or declare startup solved. An acceptable runtime correlation requires a non-mutating, authorized observer or publisher cooperation.

## Product route and release gates

The #170 source-first chain `NativeProductionFactoryProxyGate.prepareDeferred` → `NativeDeferredDataSourceFactory` → `NativeProxyDataSourceFactory` → approved local file remains dormant, with existing JVM and module compile PASS only. There is still no permissible independently-signed host that retains the normal publisher player. Official Yandex Android Music SDK is documented for use inside Yandex apps; a public third-party artifact/authorized embedding contract for this exact player is not confirmed.

To release **one** full CELIKOM APK with the **original** Yandex player and authorized «Как в 2010-м» playback, first obtain a truly permitted compatible issuer-integrated host/signing route or establish another independently verified lawful native host. Then verify **real** selected Track/Album/edition+queue→Factory/Kg8→SampleStream→decoder→local bytes and Next/pause/seek/background/VPN/no mixing; the owner finally verifies actual sound.

Main branch, backend, publisher app, device and BETA archives unchanged. No APK released.
