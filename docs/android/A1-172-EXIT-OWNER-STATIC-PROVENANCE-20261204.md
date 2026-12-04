# CELIKOM Android A1 — #172 static provenance of MAIN self-exit owner

> **АКТУАЛЬНО #173 / 04.12.2026 — ТОЧНЫЕ ARGUMENT MODE В SIGNED ORIGINAL ПОДТВЕРЖДЕНЫ, APK ВСЁ ЕЩЁ NO-GO.** Новый `a1_exit_arg_dataflow.py` построил консервативный реальный DEX CFG (включая исключения/try-catch), доказал значения фактически переданных последних аргументов `Lxx0(Context,int)` на **всех обычных и исключительных путях** в подписанном оригинале: `Lby0.a(): mode=1`, `Lby0.p(Context): mode=0`, `Lhi2.j(Object): mode=2`. Источник: [read-only signed audit #47300530720](https://github.com/manufact-test/nomusic/actions/runs/47300530720) **SUCCESS**, 19 дополнительных parser fixture tests + 13 прежних audit tests PASS. Код `f22bd83`→`f2f77d8`, приватный bounded artifact, publisher APK не изменён. В отличие от прежнего «рядом лежит константа» это **доказанная статическая передача аргумента**, но **НЕ доказанный runtime запуск ветки**. Конструктор mode2 вызывается из `Lhi2.j`, а `Lxx0.run` может достигать `killProcess/System.exit` только по соответствующему default пути при дополнительных условиях. Нельзя называть это установленной причиной `EXIT_SELF` независимо подписанного MAIN: runtime связь между mode2, guard, подписью и самоотключением ещё отсутствует. Без разрешённого издательского host/signing рабочей APK и аудиоподмены «Как в 2010-м» нет. [A1-173-EXACT-EXIT-MODE-CFG-20261204.md](A1-173-EXACT-EXIT-MODE-CFG-20261204.md). Не возвращать sigBypass/auth/DRM обходы и не запускать те же A/B повторно без новой разрешённой причинной гипотезы.


**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Previous verified state:** `539e57293577835eedfc4d6695241f0e214856ae`  
**Audit run:** [#47298919423](https://github.com/manufact-test/nomusic/actions/runs/47298919423) — **SUCCESS**  
**Sanitized evidence artifact:** `CELIKOM-A1-171-EXIT-PROVENANCE`, artifact ID `15823329102`, 24-hour retention.  
**Product release:** **NO-GO**. No working owner APK, no actual audio replacement proof.

## What was newly established

The audit is read-only and ran against untouched publisher-signed Yandex Music 2026.10.3 #170gpr (six DEX files; complete scan; zero undecoded methods). It neither modified the publisher package nor produced an installable clone.

1. Static inventory found two process-termination callsites inside `Lxx0.run()V`: `android.os.Process.killProcess` and `java.lang.System.exit`.
2. The same method queries `ActivityManager.getRunningAppProcesses()`, reads `Context.getPackageName()`, and performs a prefix comparison before the termination block.
3. Its bounded control-flow graph shows one switch guarding the kill block: cases 0 and 1 cannot reach it; the default branch can. The method is the same `Lxx0.run()V` previously independently observed as a runtime exit owner (`STATIC_RUN_B`) in the earlier pass-through witness.
4. Scheduler provenance shows three constructor callsites for `Lxx0(Context, int)`: `Lby0.a()` (mode not proven), `Lby0.p(Context)` (nearby constant 0 only), and `Lhi2.j(Object)` (nearby constant 2 only). `Lhi2.j` schedules the runnable through `Handler.post`.
5. Separately, `Lck7.uncaughtException(Thread, Throwable)` contains `System.exit` calls. However the ARM13 run reported no AndroidRuntime FATAL or native signal, so this is not presently the leading explanation.

## What this does NOT prove

The current scheduler parser only reports a nearby constant at each constructor callsite; it explicitly does not prove Dalvik register argument dataflow. It does not prove that the `2` at `Lhi2.j` is the actual constructor's mode argument, that the coroutine executes on the failing launch, or that switch default was selected on that run. Static CFG reachability is not runtime branch evidence.

Therefore the hypothesis `Lhi2.j` → mode 2 → switch default → `killProcess/System.exit` is a **strong candidate**, not an established root cause. The package-name prefix check is an observed predicate, but its exact runtime value/result is not known. Do not claim that a signing check, Source Stamp, package mismatch, or this guard has been proven causal.

## Next technical step

Build a bounded read-only DEX dataflow audit for the exact `Lxx0(Context,int)` constructor callsites:

- decode each `invoke-direct` register list exactly;
- trace the actual second constructor argument register backwards through constants, moves, wide/narrow register writes and basic-block predecessors;
- preserve branch/merge uncertainty (report UNKNOWN rather than choosing a nearby constant);
- produce only callsite owner, exact mode value or UNKNOWN, and bounded CFG evidence; no literals, strings, APKs or private data;
- add synthetic fixtures for direct const, move chains, register clobber, branch merges, and unknown opcodes;
- run it only against the pinned publisher-signed DEX in ephemeral CI.

If the mode-2 constructor argument is proven, the next lawful step is a pass-through-only runtime witness on a disposable Android 13 guest that correlates the exact runnable invocation and branch/mode with a fresh `ApplicationExitInfo` record. Do not suppress or alter the exit behavior. No bypass or APK release.

## Preserved boundaries

`main`, backend, publisher-signed original, owner phone, and archived BETA48/NAV68/BETA74/BETA75 remain untouched. Existing #170 Factory→deferred DataSource→verified local asset architecture remains dormant. Its JVM and module compile PASS do not prove a live decoder or audio. Do not activate `NativeProductionFactoryProxyGate` or produce an owner APK until the lawful host gate and real selected decoder/audio chain both pass.
