# CELIKOM Android A1 — #174 signed-exit caution and source-first listener recovery

**Date:** 2026-12-04  
**Working branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Exact production-code checkpoint:** `dff04c9435867d478867dd3bca2dab424b13ca40`.  
**Regression correction checkpoint:** `58d7731a1ee98e6c8e2a8711ccb2ba7958bd47d2`.  
**Release:** **NO-GO**. No working one-APK native Yandex host; no verified «Как в 2010-м» playback.

## Production code change (not diagnostic-only)

The dormant `NativeDeferredDataSourceFactory` was hardened. The first open pins one exact original or admitted local source; transfer listeners are now replayed to the same pinned source, with identity-based tracking of successful registrations. A failed transfer-listener callback is not silently treated as installed. After an early rejected registration, the next open retries only the missing listener without resolving a different track, reopening the publisher Factory, or registering already accepted callbacks twice. Reentrant registration of the same identity remains deduped.

Two distinct deterministic JVM regressions cover (a) a listener rejected *after* original first-open, followed by successful retry, and (b) a listener queued *before* first-open, rejected during replay, then successfully recovered on the second open with one original publisher source and no underlying open before registration succeeds.

- [Source-first JVM #47314136604](https://github.com/manufact-test/nomusic/actions/runs/47314136604): **SUCCESS**.
- [Two-level Proxy JVM #47314136521](https://github.com/manufact-test/nomusic/actions/runs/47314136521): **SUCCESS**.
- [Android read-only module compile #47313978101](https://github.com/manufact-test/nomusic/actions/runs/47313978101): **SUCCESS**, same product sources but source mutation remains disabled.
- These passes validate *source contracts and compilation*, **not** audio, runtime original selected Source or a release APK.

## Narrowed signed MAIN self-exit evidence

[Read-only signed original static audit #47313469895](https://github.com/manufact-test/nomusic/actions/runs/47313469895) **SUCCESS**. The DEX constructor analysis confirms exact mode `Lhi2.j(Object)→Lxx0(Context,2)`. The original `Lxx0.run` has a control-flow branch of kind `IF_LEZ` leading potentially to its `killProcess/System.exit` calls, but bounded exact CFG analysis of this branch returns `CONFLICTING_OR_UNKNOWN_GUARD`. The string-prefix result flows into a **different** branch and is not the directly identified kill-gating branch. The method is associated with process enumeration. Therefore earlier interpretation of a linear predecessor literal at offset 2 is **not** valid as a causal proof; neither signature detection nor an exact `Lxx0` exit path is demonstrated on the independently-signed failing runtime.

Controlled [ARM13 signed vs independently signed A/B #47296176928](https://github.com/manufact-test/nomusic/actions/runs/47296176928) remains the decisive product blocker: the untouched publisher-signed original remains resumed, while the otherwise original five splits with independent signing terminate their MAIN with `EXIT_SELF`, status zero; no Java crash, native signal, or OS permission denial was confirmed. The concrete integrity/exit check cannot be inferred. No signature bypass, credential/DRM modification or publisher APK patch is acceptable.

Attempted [passive Frida signed-original witness #47311565706](https://github.com/manufact-test/nomusic/actions/runs/47311565706) held original MAIN resumed, but Java bridge hook installation produced only bounded script errors, so **no runtime mode2/branch correlation** was measured. Later guest boots can be flaky. CI now runs the expensive passive observer only when its own observer inputs change, rather than on every static audit. Do not retry this experiment without a concrete new host-access hypothesis.

## Actual outstanding release gate

Exact native publisher-authorized compatible host/integration; same owner-selected Track/Album/edition+queue→Lal8/Factory→Kg8 DataSource→Ledj/Tuq SampleStream→active renderer/decoder with real local bytes; original fallback/Next/pause/seek/background/VPN and no mixing; real owner acoustic confirmation. None can be inferred from local JVM tests. Source-first production Proxy remains dormant. One APK must not be published until all 19 release gate criteria are genuinely completed. Do not edit `main`, backend, original publisher package or archived BETA48/NAV68/BETA74/BETA75.
