# CELIKOM Android A1 — current source + queue-owner reference witness (2026-12-03)

## Scope and status

This is **step 1 of the first real APK trial plan**: add **read-only, exact signed #170gpr runtime witnesses** for setter→source-router and queue-owner→player-engine object identity. It is not the selected active DataSource, Track→Queue→File identity, or an audio replacement.

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Retained **publisher-signed sanitized DEX traces** only: artifacts #15654275911, #15645969107, #15607792063. No new publisher download, no six-DEX census.
- Old BETA74 baseline and BETA48 NAV68 acoustic archive untouched.
- ChromaSync Clone 3.0.1 still the reference; current implementation is independent. No Play Protect, signature, DRM, auth or API bypass.

## Exact signed-source evidence (do not repeat this census)

1. `Lyzt.U(Lwzi;)V` and `Lyzt.y(Lwzi;J)V` feed the same Wzi parameter into `Lal8.c(Lwzi;)Lt9j;` synchronously; `Lyzt.M0()Lwzi;` returns current timeline item's Wzi. An entry Wzi can be reconstructed inside `Lal8.c`, so an unconditional same-object assertion would be wrong.
2. `Lzaj.f(Lc0n;Lz4j;)V` accesses `Lz4j.Lglf` and calls `Lc0n.J0(Ljava/util/List;)V` at PC18, then `Lc0n.U(Wzi)` at PC34 or `Lc0n.y(Wzi,J)` at PC62 using Wzi from indexed `List.get`.
3. **New key class hierarchy evidence:** in the saved class-relations report, `Lfxc` is a **concrete subclass of `Ls93`**, which implements `Lc0n`. `Lyzt.M0` reads its **concrete `Lfxc` field**. Therefore the exact runtime `Lc0n` first argument to `Lzaj.f` can be compared by Java reference identity with the concrete engine field used by the current-player wrapper. This does **not** make the queue list item or current audio child known.

## Actual code committed

- `NativeCurrentSourceIdentityWitness.java`: one-thread nesting observation; tracks a bounded recent setter generation. A returned `Lal8.c` source is counted as a unique setter/router candidate only if original setter succeeded, exactly one router return occurred, and the router Wzi was the *exact same object*. Nested, thrown, asynchronous, reordered or ambiguous calls fail closed. `M0` is compared by `==`, never `equals`. Queue owner method's first argument is compared to the exact observed current `Lfxc` engine by `==`. All state is weakly held outside the current call; no IDs, URLs or content recorded.
- `HookSpec.java`: exact reflection contract for four signed descriptors; separately resolves the exact `Lzaj.f` descriptor plus a **uniquely typed** `Lyzt.Lfxc` instance field. Any missing/duplicate/changed signature or wrong hierarchy fails closed.
- `NativeHookEntry.java`: installs exact **observer** interceptors only after verifying official package and version; delegates immediately to original `chain.proceed`; never changes arguments, return values, player sources, DataSource, Files, or timeline. Logs **counts only**; may encounter missing LibXposed or host ClassLoader and never claim success from absence.
- `NativeCurrentSourceIdentityWitnessTest.java`: own JVM fixture for exact descriptors, hierarchy/field, current Wzi reference, equal-but-distinct Wzi, failed setter, duplicate router, nested setter, off-thread router, replaced epoch, wrong player, unbound/wrong/same queue engine. No vendor app or audio.
- `NativeProxyDataSourceFactory.java`: existing dormant source-first Proxy previously gained optional exact original Factory fallback for unavailable/stale/rejected binding. No runtime caller was activated. The independent JVM test proves safe fallback, real file DataSpec positioning, seek/read and non-retry.
- JVM workflow: `.github/workflows/android-a1-source-first-proxy-fallback-jvm.yml`, including `HookSpec` + pure JVM identity witness + Proxy. Verified successful on #46986970157 (new queue field test) and earlier #46986218007.
- Android module compile workflow: `.github/workflows/android-a1-170gpr-current-source-observer-apk-smoke.yml`. It builds **CELIKOM's own LibXposed read-only module**, not a Yandex player and not an audio trial. The earliest attempt #46986334627 failed during Gradle dependency resolution (Maven Central HTTP **429**), **not due to Java compile**, and was corrected to use an ephemeral official Google-hosted Maven Central mirror. Check the latest run/conclusion before calling Android build SUCCESS.

## Remaining first-audible-APK gates

1. **Run real active-source identity observation** in a compatible test host. Current JVM tests are only synthetic; they do not prove the host actually called the hook. Do not equate exact queue-owner engine with selected queue-element/Track.
2. Prove the same selected playback epoch's **Wzi list element → Lfxc/Lyzt setter → Lal8 router → selected `Lavn` timeline child → selected `Ledj.a` MediaPeriod/SampleStream child**. The first hook of M0 can show reference equality *if seen*, but not on its own establish active audio.
3. Independently link the actual Track/queue-item/local-file **as a unique and current exact binding**, not title/artist, and route the correct selected `Le48/Lm48` or other factory to the first real open/read. Respect DataSpec seek/open/read/close and no double player.
4. Only then **activate** the dormant Proxy in an isolated test build with original factory fallback; test normal play/Next/pause/seek and confirm an audible substitution. Until then, a compiled observer module **is not a usable CELIKOM audio trial**.

No real selected `Ledj` source/decoder proof, no authorized Proxy/HookSpec replacement activation, no audible replacement APK, and no reason to disturb the BETA48 reference.

## Guardrails

Source-first, one Yandex player, no PCM mixer, no second audio engine. No arbitrary retries after pause/VPN, no forced restarts. Keep the original route alive when a binding is absent; never install a speculative Proxy on a queue prefetch child. No source/title/URL telemetry or private song data in CI.


## Verified Android module build (2026-12-03)

- **CI #46987154469 SUCCESS**, checkpoint `634961db36f56b3b805ba2657ede9a396e1d516d`; all steps passed, including Android Gradle `:app:assembleDebug`, module no-mutation policy assertions and artifact upload.
- Artifact ID **#15662926471**, name `celikom-a1-170gpr-readonly-source-observer-module-not-playback-test`, contains 117,902-byte `app-debug.apk`; inspected separately. SHA256: `4104b8a6983f5bdbf0b40a72e3edbb5f7666953e73bdb541c68aee009331f0cb`.
- APK contains `classes.dex`, `classes2.dex` and LibXposed `META-INF/xposed/{java_init.list,module.prop,scope.list}`. Scope is `ru.yandex.music` and initializer is `pro.celikom.yandex.nativehooklab.NativeHookEntry`.
- **This is NOT the first usable audio-test APK.** It is a read-only LibXposed module with no launcher; it cannot attach to the unpatched official Yandex app by simply installing it, and does not contain Yandex or any audio replacement activation. Do **not** ask the owner to install it as if it were the replacement player. This build proves Android packaging/compilation only, not a functional hook on the target, queue selection, decoder path or audible replacement.
- Historical #46986334627 Gradle failure was external Maven HTTP 429; the ephemeral Google-hosted mirror fixed dependency retrieval in #46987154469. The app repo's committed `settings.gradle.kts` was not changed; mirror injection was CI-runner-only.


## New static selected-child and Factory-path proof (2026-12-03)

See [A1-170-STATIC-LEDJ-FACTORY-CHILD-CHAIN-20261203.md](A1-170-STATIC-LEDJ-FACTORY-CHILD-CHAIN-20261203.md).

- `Lal8.c` child-array slot 0 is the exact `Q9j.c(Wzi)` return; `Lnro` and `Lvus` are sibling sources in the same array, passed into `Lgdj`.
- `Lgdj.o` preserves source index `i` into the same-index `Lv1j` period array. `Ledj.a` maps exact `SampleStream` object identity to child index `i` through its `IdentityHashMap` and builds a separate active-child-period array.
- Three candidate Factory paths are identified but deliberately not merged: inner content-type-selected `Lwk8.Le48 → Lal8.f → Q9j.c`, outer `Lal8.Le48 → Lnro.o → Lm48`, and outer `Lal8.Le48 → Lvus.o → Luus.q → Lm48`.
- Offline retained-report workflow **#47059394377 SUCCESS**, artifact **#15696812557**. The report proves the seven core source-index/period-index/SampleStream-index edges. It does not claim runtime-selected child, actual active Factory, first DataSource open/read, Track/Queue/File identity or decoder boundary.
- The module-only Android build #46987154469 remains a compile/package pass, not an installable audio-trial path. No new runtime hooks were activated and Proxy remains dormant.
