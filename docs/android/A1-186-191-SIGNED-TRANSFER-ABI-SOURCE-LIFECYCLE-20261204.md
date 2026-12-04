# CELIKOM Android A1 — #186–191 exact signed transfer ABI and signed-file lifecycle

**Date:** 2026-12-04  
**Repo/branch:** `manufact-test/nomusic` / `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Entry HEAD:** `878b71d723a0147cc2e2d9b85d826f34d12fb1f2`  
**Source checkpoint:** `c8172c5ba08dae0ca62a049644daf91570be87c3`  
**User APK:** **NOT BUILT / NO-GO**, do not provide diagnostic or standalone module as full native Yandex Music.

## Code changes actually committed

1. `819c26fe`: local DataSource joins a newly added post-open transfer listener with its own start/end lifecycle; callback Stop does not dispatch start after closing stream. Synthetic local stream tests.
2. `42e2647c`: full verified signed file may be refreshed after a grant expires on unchanged native selected Track/Album/edition. New Selection generation prevents old decoder binding resurrection; renewed grant, digest and private cache must still pass.
3. `813f0d34`: dormant `NativeExactTransferListenerBridge` with explicit version-pinned native method mapping, `isNetwork=false` for local source and strictly typed exact `DataSource`/`DataSpec`/listener checks; tests initially use synthetic compatible callback classes only.
4. `5268c532`: transfer listener additions during init/start are initialized and started before outer selected local open commits; event order balanced, bounded reentrancy.
5. `144ab9fa` + test fix `9510676b`: crash orphan `source-*.part[.ready]` cleanup under exclusive OS-level `FileLock` on app-private source root, preventing multi-process cache deletion of current authorized bytes.
6. `a6429b4e`: production prepare/prepareDeferred no longer trusts arbitrary transfer callbacks (even custom non-singleton fake listener); requires a matching exact typed bridge. JVM synthetic publisher `cuv` fixture explicitly **DOES NOT MATCH REAL SIGNED cuv ABI**.

## Decisive **actual original publisher** evidence

`a1_170_transfer_listener_abi.py` audits the pinned publisher-signed 2026.10.3 #170gpr original in ephemeral CI, verifying all five original split signatures, all six DEX and expected immutable hashes. Abstract method declarations with `code_off=0` are explicitly included; the first audit iteration omitted them and was corrected. No APK/DEX, media, token, process log, or credentials exported.

[Signed audit #47323960307](https://github.com/manufact-test/nomusic/actions/runs/47323960307): **SUCCESS**, but explicitly `SIGNED_CONCRETE_TRANSFER_SOURCE_REQUIRED` (negative production evidence):
- `Lcuv;.c(Lm48;La58;Z)V`
- `Lcuv;.i(Lm48;La58;Z)V`
- `Lcuv;.y(Lm48;La58;Z)V`
- `Lcuv;.a(Lg73;La58;ZI)V`
- `Lg73` is an **abstract class** with `Lm48` as direct interface; `Lm48` is itself an **interface**. `Lkg8` implements `Lm48` without being a `Lg73`.
- Thus a dynamic `Proxy` implementing only `Lm48` CANNOT be passed to `cuv.a(Lg73;...)` and cannot legitimately claim to send original byte transfer events.
- Static ABI does **NOT** map c/i/y onto init/start/end. Runtime/independent verified original semantics required; do not infer them from alphabetical method order.

Remaining host blocker independently confirmed [ARM13 signed original vs lab signed #47296176928](https://github.com/manufact-test/nomusic/actions/runs/47296176928): original issuer-signed MAIN resumed/alive, independently signed same original payload self-exits `EXIT_SELF` status zero, exact causal vendor guard unproven. Do not bypass signing/DRM/auth/Play Protect. Neither source ABI nor host is GO, and selected Factory → period Kg8 → SampleStream → active renderer/decoder → PCM has no joined live evidence.

## CI — clean distinction

- [Full source-first JVM #47323843785](https://github.com/manufact-test/nomusic/actions/runs/47323843785) **SUCCESS**: 191 Proxy, 12 DataSpec, 230 identity and authorized asset fixtures. These tests have **synthetic compatible cuv**, not actual original g73.
- [Two-level Proxy JVM #47323843873](https://github.com/manufact-test/nomusic/actions/runs/47323843873) **SUCCESS**.
- [#170 Android module #47323843952](https://github.com/manufact-test/nomusic/actions/runs/47323843952) **SUCCESS**; [read-only observer #47323843903](https://github.com/manufact-test/nomusic/actions/runs/47323843903) **SUCCESS**. These assemble read-only CELIKOM standalone LibXposed modules, **not** authorized original main native Yandex app or audible release.
- The initial 3 signed ABI CI runs failed as fail-closed discoveries because the parser excluded abstract methods or expected `Lm48` for bytes; final signed original evidence is the precise negative fact above, not PASS of live source.

## Next legitimate engineering boundary

Get a publisher-authorized native host and an actual original-compatible class-based `Lg73` source/SDK, with independently verified c/i/y semantics. Only then can one test native selected queue/Track/Album/edition + signed grant → exact DataSource.open/read → selected period SampleStream → same decoder and PCM with Next/pause/seek. Until those external prerequisites exist **all 19 release gates are NO-GO**. No separate player, no fake APK, no signer spoof, no bypass.
