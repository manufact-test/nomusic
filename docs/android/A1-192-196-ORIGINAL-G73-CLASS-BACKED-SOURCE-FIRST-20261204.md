# CELIKOM Android A1 — #192–196 signed original g73 subclass and strict first-DataSpec source choice

**Date:** 2026-12-04  
**Repo/branch:** `manufact-test/nomusic` / `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Entry HEAD:** `f8a31ceabb1393ad64a8fc9ce4ac5be9dc21f400`  
**Source checkpoint:** `2103128e313486ee4b9900933e4667bb43a5c9c0`  
**User APK status:** **NO-GO** — no issuer-authorized Yandex app host and no live selected decoder/PCM proof.

## What was concretely implemented

The previous source-first chain relied on Java dynamic Proxy implementing `Lm48`, but signed original `Lcuv.a(Lg73,La58,Z,I)` byte-event source **requires a concrete abstract-class descendant of original `Lg73`**. Static scans of the intact publisher-signed 2026.10.3 #170gpr five-split / six-DEX original yielded:

- `g73`: `public abstract class`, `public g73(boolean)`.
- `public final g73.d(int)`, `g73.f()`, `g73.g(a58)`, `g73.h(a58)`, `g73.p(cuv)`.
- Exact original signed callsites: `g73.d→cuv.a(g73,a58,boolean,int)`, `f→cuv.i(m48,a58,boolean)`, `g→cuv.c(m48,a58,boolean)`, `h→cuv.y(m48,a58,boolean)`.
- No publisher classes are emitted by our audit; no listener semantics or decoder PCM inferred from a static signature.

New **dormant and excluded** `android/native-yandex-hooklab/authorized-integration/src/CelikomLocalG73DataSource170.java` is an actual Java `extends g73` class (against synthetic ABI-only class stubs for tests). It uses the original base class's own final event dispatch, so the original `cuv.a` byte callback receives an actual `g73` instance, not a misleading `m48` Proxy. A validated `NativeProxyDataSourceFactory` local byte engine handles exact file/range/current selection with no separate player and NO additional fake transfer event emitter. Stop/Next/seek/reentrant callbacks fail closed.

Staged `CelikomOriginalG73Factory170` implements the issuer's `e48.a()→m48` contract. It constructs one local signed class-backed source only if the approved binding is current and complete; otherwise returns the original publisher DataSource constructed exactly once. Publisher Factory exceptions propagate without duplicate native source creation.

New `NativeDeferredDataSourceFactory.createWithVerifiedSourceSelector` defers this **one** choice to the FIRST original `DataSource.open(DataSpec)`, not Factory.a(). It tests the exact original DataSpec range before selecting local; valid original publisher-only URI-relative offsets or too-long fixed byte requests select the entire untouched original publisher source. Once selected, the source never upgrades or mixes with other bytes. Malformed coordinates fail closed.

New `NativeProductionFactoryProxyGate.prepareOriginalG73Deferred` is a **non-mutating helper only**, requiring original current player+queue+Factory/child proof, a signed local grant, exact original g73/cuv/m48/a58 ABI in the same original ClassLoader, and the staged class-backed factory. If any requirement missing it returns the very same original publisher Factory. The current Android app **does not package** these staged `authorized-integration` classes. Even if an authorized host existed, exact selected period→renderer/decoder/PCM would still need runtime proof before any playback activation.

## CI — exact evidence boundaries

- [Read-only signed exact g73 class + method ABI #47325104467](https://github.com/manufact-test/nomusic/actions/runs/47325104467) **SUCCESS**.
- [Signed g73→cuv exact static calls #47324869450](https://github.com/manufact-test/nomusic/actions/runs/47324869450) **SUCCESS**.
- [Class-backed g73 + exact original fallback/deferred selection #47326796731](https://github.com/manufact-test/nomusic/actions/runs/47326796731) **SUCCESS**, 64 synthetic local/source/first-open/Stop/Next/seek/DataSpec assertions, **not an issuer APK**.
- [Full source-first JVM #47326460043](https://github.com/manufact-test/nomusic/actions/runs/47326460043) **SUCCESS**; [two-level JVM #47326459810](https://github.com/manufact-test/nomusic/actions/runs/47326459810) **SUCCESS**; [read-only Android module #47326460039](https://github.com/manufact-test/nomusic/actions/runs/47326460039) **SUCCESS**.
- First isolated concrete source compile #47325493785 failed on a malformed Java test lambda, resolved at `09d271d1`; subsequent full suite **SUCCESS**. No unresolved synthetic test failures.

## What remains impossible to claim

A single independently signed clone of untouched publisher five splits does NOT stay alive: controlled ARM13 A/B shows lab-signed same package `EXIT_SELF status=0`, publisher-signed original remains resumed. The exact vendor cause is not proven. The authorized launcher/signing/classloader route required to stage our g73 classes *inside the actual publisher host* is **not available**. No permission to bypass signature/auth/DRM/Play Protect. There is also no live joined link from real owner-selected Yandex Track/Album/edition+grant through concrete g73 source to selected Gdj/Lkro/Kg8/Tuq and the same renderer/decoder/PCM, nor an owner's audible «Как в 2010-м» confirmation.

Thus **19-gate release remains NO-GO**, no installable one-APK native Yandex product exists. Never label the synthetic ABI tests, standalone module compilation, or static original code audit as live playback; do not hand users diagnostic APKs. Main/backend/Windows/stable/OTA/publisher original/archived BETA untouched. The only route to product GO begins with verifiable publisher-authorized native host and legitimate original ClassLoader embedding, followed by selected decoder/audio end-to-end testing.
