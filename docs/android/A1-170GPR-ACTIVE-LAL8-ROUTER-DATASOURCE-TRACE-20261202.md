# CELIKOM Android A1 — Lal8 router, composite source and DataSource trace (2026-12-02)

## Evidence and scope

This report reconciles the already-retained signed #170gpr artifacts:
- CI #26 artifact #15598775487 — post-artifact identity/engine trace.
- CI #29 artifact #15607792063 — source/renderer boundary trace.

No publisher package was re-downloaded and no full DEX scan was repeated. This is static evidence only. No APK/runtime/device changes were made.

## 1. Player delegate and injected router

- Lyzt uses the same Lfxc engine for current-item M0() and the source-setter paths.
- The provider injected into Lyzt resolves to the top-level Yandex Q9j router Lal8.
- Lyzt.y(Wzi, long) / Lyzt.U(Wzi) pass their exact method-parameter Wzi unchanged into Q9j.c(Wzi). The returned Lt9j is wrapped by Lwxo and passed to the Lfxc source setter (R0/S0/V0 → E1).

This proves the static injected router and source-setter path. It does not prove a particular M0() Wzi is the setter parameter, nor that any static callsite executed in the owner's playback session.

## 2. URI/MIME → inner Factory lookup

Lal8.c(Wzi) performs:

Wzi URI + MIME → Lxkw.Q(uri, mime) → Lm98.i(selector) → inner Q9j provider → Q9j.c(Wzi) → Lt9j.

Lxkw.Q computes the URI selector with Lxkw.P(uri) when a URI exists; recognized MIME values override it. If MIME is absent/unrecognized, the URI selector is retained; if neither yields a known type, selector 4 is used.

| Selector | Factory family |
|---:|---|
| 0 | DASH |
| 1 | SmoothStreaming |
| 2 | HLS |
| 3 | RTSP |
| 4 | fallback |

URI classifier cases:
- rtsp / rtspt → 3
- mpd and format=mpd-time-csf → 0
- isml / ism → 1
- m3u8 and format=m3u8-aapl → 2
- otherwise → 4

The MIME route recognizes the corresponding Media3 MIME strings. Lm98.i constructs reflective Lwk8 / Lxk8 provider wrappers and returns an inner Q9j provider. The provider census includes Media3 DASH/HLS/SmoothStreaming/RTSP Factory types, but the concrete Class-object origin and the actually selected provider remain unresolved. No concrete Media3 MediaSource adapter instance is proven.

Important identity distinction:
- Lwk8 receives a Le48 value from Lm98 field token 5423109c3371e7874873.
- The Lkc6 created and stored by Lal8 is a different field token, 34b0edd5cc75db7adc6a.
- The retained evidence does not join those two Le48 object references. Do not claim that the Lkc6 passed to the Lnro/Lvus composite children is also the DataSource.Factory supplied to the MIME-selected Media3 Factory.

## 3. Lal8 composite source and child selection

Lal8.c builds a composite source:
- The inner Q9j.c(Wzi) result is written into the child-source array at index 0.
- A separately constructed Lnro child is also written into the array; its index provenance is unresolved.
- A separately constructed Lvus child is also written into the array; its index provenance is unresolved.
- Lgdj receives this source array. Lnc5 and Lqc5 are additional wrapping/composition objects on the returned path.

Lgdj stores child sources in Lt9j[] and child timelines in Lh5v[]. Its registration method D(...) stores a child timeline at the index obtained from a runtime mapping. Lgdj.o(...) resolves a child identifier from the period/timeline key, obtains a dynamic child index, and dispatches to that child source.

The array slot for the inner Factory result is proven (0); the Lnro and Lvus slots and the selected runtime child are not. Lnro is a real composite child candidate, not proof of the active child or a playback invocation.

## 4. Lal8-stored Le48 / Lkc6 → Lnro and Lvus

The constructor/field identity is proven:

1. Lal8(Context, Lai8) allocates Lkc6 and calls Lkc6(Context).
2. It passes that exact Lkc6 object into the delegating Lal8(Le48, Ly6d) constructor.
3. Lal8 stores the same object in its Le48 field token 34b0edd5cc75db7adc6a.
4. Lal8.c reads that field and passes it unchanged to both Lnro.<init> and Lvus.<init>.

Lkc6.a() switch mapping is:
- key 0 → Llc6
- key 1 → Lyx6
- default → Lkg8

Lkc6(Context) writes selector 2, so this Lal8-stored Factory returns Lkg8, not Llc6.

### Lkg8 behavior

- Lkg8 is constructed with the Lm48 returned by the wrapped Le48.a().
- Its open method b(La58) performs URI/scheme-dependent routing and may replace its internal Lm48 delegate through d(Lm48).
- Its read([BII) delegates through Lv38.read(...) using the stored delegate field.
- Its close() delegates to the stored Lm48 field.
- The exact scheme branch and concrete inner delegate for a particular runtime URI are not established by this static trace.

Do not describe this selector-2 path as Llc6, cache-only, or as a proven network fallback.

## 5. Static Lnro Factory → DataSource I/O → period chain

For the Lnro composite child, the same-object chain is proven:

1. Lnro stores the exact Le48 Factory passed by Lal8.c.
2. Lnro.o(...) reads that stored Factory and invokes Le48.a(), obtaining Lm48.
3. That exact Lm48 return is passed to Lkro.<init> and stored there.
4. Lkro.D() passes the same Lm48 through Lhro into Lttt.<init>.
5. Lttt stores that exact Lm48; its open, read and close methods use the same stored field.
6. Ltmi.i(...) calls Lt9j.o(...) to create the Lv1j period and then invokes Lv1j.k(...) on that period.

Thus the static Lal8 → Lnro child → Lkc6.a() → Lkg8 → Lkro/Lhro/Lttt open/read/close → period creation/prepare branch is joined by object/field identity.

This is not proof that Lnro is the active Lgdj child for the current track. The active child mapping/index and runtime invocation remain unknown.

The separate Lo4y.c(...) → Lnro / Lga4 → Lha4 path is a different static provenance route. Do not merge it with Lal8's Lkc6 → Lkg8 chain.

## 6. Period prepare is not the decoder boundary

Ltmi.i proves that a Lv1j period is created before Lv1j.k is invoked. This is a Yandex period-level prepare call, not proof of Media3 MediaSource.prepareSource, SampleStream creation, audio renderer handoff, or decoder input.

The retained artifacts do not establish a continuous selected-child path through:
active Lgdj child → selected Source → active DataSource open/read → MediaPeriod → SampleStream/Extractor → audio Renderer → DecoderInputBuffer.

No strict pre-decoder boundary is proven. Do not select a hook.

## 7. Current-item identity and timeline callback

- Lyzt.M0() delegates to Ls93.M0() on the same Lfxc engine used by the source setters.
- Lyzt.y/U pass their exact Wzi parameter unchanged into Q9j.c.
- No same-caller/same-register witness joins the Wzi returned by M0() to the Wzi later passed to Lyzt.y/U; the retained identity witness count is zero.
- Lro7.i1 is a useful negative result: it calls M0(), but later constructs its Lelz source from an independent Lwzi.c(Uri) result, not the M0() result.
- Lwmi.G(Lh5v) can replace the Lumi delegate and writes the gate read by Lwmi.g(Wzi). The exact gate value, callback timing and post-prepare delegate remain unresolved.

## 8. Fail-closed proof status and next tasks

**Proven**
- Lyzt / Lfxc current-item and source-setter paths share the same engine.
- Lal8 is the provider-resolved top-level Q9j router injected into Lyzt.
- URI/MIME selector → Lm98.i → reflective inner-provider lookup → Q9j.c(Wzi) is statically connected.
- The inner Factory result is written to composite child array index 0.
- Lal8 stores one exact Lkc6 in field 34b0... and passes it to Lnro and Lvus.
- Lkc6 selector 2 returns Lkg8.
- The static Lnro branch has exact Factory → Lm48 → Lkro → Lhro → Lttt open/read/close identity and period-create-before-prepare ordering.

**Still open**
1. Exact current M0() Wzi → setter Wzi identity.
2. Concrete Class origin / actual MIME-selected inner Q9j provider and Media3 Source adapter.
3. Lm98 field 5423... Le48 identity versus Lal8's Lkc6 field 34b0...
4. Exact Lnro / Lvus child indices and which child Lgdj.o selects for the current playback period.
5. Active playback invocation and selected-child-to-DataSource open/read join.
6. MediaPeriod → SampleStream/Extractor → audio Renderer → DecoderInputBuffer boundary.
7. Lwmi.G gate value and post-prepare Lumi delegate.

No APK build, diagnostic install, runtime modification, full DEX rescan or hook selection. Keep BETA74 as runtime baseline, preserve BETA48 NAV68, and keep ChromaSync Proxy dormant.
