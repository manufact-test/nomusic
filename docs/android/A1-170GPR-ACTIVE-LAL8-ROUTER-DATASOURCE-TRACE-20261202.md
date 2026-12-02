# CELIKOM Android A1 — active Lal8 router and DataSource trace (2026-12-02)

## Evidence source and scope

This note uses the already-saved analysis artifact celikom-a1-yandex-170gpr-source-factory-period.zip; the signed Yandex Music #170gpr package was not downloaded again and the full DEX scan was not repeated.

This is static evidence. No APK was built, no Android runtime was changed, and no owner device was touched.

## 1. Active player delegate and router

The focused provenance trace establishes:

- The player delegate Lyzt holds the same Lfxc engine used by the current-item (M0()) path and the source-setter path.
- Lyzt receives its Lq9j router through the provider chain; the provider resolves to Lal8.
- Lyzt.U(Wzi) / the related Lyzt.y(Wzi, long) path calls Lq9j.c(Wzi) and passes the resulting source to the Lfxc player engine.
- Therefore Lal8 is not merely an isolated class candidate: it is the Q9j router injected into the traced player delegate.

Here, active means provider-resolved and injected into the traced player delegate; it does **not** mean that a particular Factory branch has been invoked for the current runtime audio track. This proves the router and engine connection, not the current item's Wzi identity.

## 2. URI/MIME → Factory selection

The active router method Lal8.c(Wzi) performs:

Wzi URI + MIME → Lxkw.Q(uri, mime) → Lm98.i(selector) → selected inner Lq9j Factory → Factory.c(Wzi) → Source.

Lxkw.Q computes Lxkw.P(uri) as the URI-based selector when a URI is present, then recognized MIME strings override that selector. If MIME is absent or unrecognized, the URI selector is retained; if neither yields a known type, selector 4 is used. The URI classifier handles RTSP schemes, path extensions and the special format= query values.

The selector map is:

| Selector | Factory |
|---:|---|
| 0 | DASH |
| 1 | SmoothStreaming |
| 2 | HLS |
| 3 | RTSP |
| 4 | fallback |

URI classification includes:
- rtsp / rtspt → RTSP
- mpd and format=mpd-time-csf → DASH
- isml / ism → SmoothStreaming
- m3u8 and format=m3u8-aapl → HLS
- otherwise → fallback

The MIME route uses the corresponding Media3 MIME types for DASH, SmoothStreaming, HLS and RTSP. The direct Lal8.c → Lxkw.Q → Lm98.i chain is now established; do not repeat the URI-selector investigation from scratch.

## 3. Wzi identity qualification inside Lal8.c

Lyzt.U(Wzi) passes its Wzi parameter into Lal8.c(Wzi). Inside Lal8.c:

- Wzi.a() returns a Lezi metadata object.
- Lezi.a() constructs a **new Wzi** from the metadata stored in Lezi.
- The argument at the inner Lq9j.c(Wzi) call has two recorded possible origins: the original Lal8.c method parameter, or the new Wzi returned by Lezi.a().

The branch condition deciding between those two origins is not retained in the artifact. Thus the exact identity from the setter's Wzi parameter to the inner Factory's Wzi argument is still open; a metadata-equivalent reconstruction is possible.

Once a Wzi reaches one of the concrete Factory adapters, the earlier addendum proves that the concrete Source stores that Wzi and Source.e() returns the same field. This does not close the preceding setter-parameter-versus-reconstructed-Wzi choice.

The saved provenance report explicitly leaves selected_current_track_identity_proven = false. Keep that status.

## 4. Active DataSource.Factory injection

The active router's DataSource.Factory is Lkc6, not the Lga4 instance from the separate Livc path.

The constructor chain is:

1. Lal8(Context, Lai8) creates Lkc6(Context).
2. It passes that same Lkc6 object as the Le48 argument to the other Lal8 constructor.
3. That constructor passes the same Le48 value to Lm98.
4. Lm98 stores it in its factory field; Lm98.i(selector) uses the stored factory while resolving the inner Factory.

Lkc6 implements Le48. The Lkc6(Context) constructor sets its selector field to 2. For selector 2, Lkc6.a() returns Llc6.

### Llc6 read behavior

- Llc6 checks/opens its local cached file path and stores a FileInputStream when a cached file is available.
- Llc6.read() reads from that FileInputStream when present.
- Otherwise it delegates through Lv38.read() to its Lm48 delegate.
- The Lya4.a() path supplies Lza4; the retained Lza4 open/read summaries construct Lq1g and show no successful byte-read implementation.

The static structure therefore looks cache-only (or cache-first with a throwing placeholder upstream) in this Lkc6 selector-2 configuration. Do not describe it as a normal network fallback without further evidence.

Llc6.read() is the currently identified byte-read boundary for this active DataSource.Factory configuration. It is a pre-extractor/source boundary, not a proven renderer/decoder hook.

## 5. Keep the Lnro/Lha4 path separate

There are multiple source objects in Lal8.c; they must not be conflated:

- The selected inner Factory result is produced by Lq9j.c(Wzi) at ordinal 92.
- Lal8.c separately constructs an Lnro at ordinal 212 using a Wzi returned by Lwzi.d(String) and the router's Le48 field.
- The selected Factory result is separately passed into Lnc5 and/or the Lgdj source composition. Lgdj accepts an array of sources; its exact array element order is not retained.
- The Lnro allocation is therefore not evidence that Lnro is the selected main Factory source. Its exact role in the composite is not fully resolved.

The separate Lo4y.c(...) → Lnro path and the Lnro → Lkro → MediaPeriod open/read/close proof are static branch evidence only. They do **not** prove that Lnro is the source used for the current audio playback.

The Lga4 → Lha4 DataSource wrapper proof belongs to that separate path. Do not use it as evidence for the active Lal8 → Lkc6 → Llc6 DataSource path.

## 6. MediaPeriod and pre-decoder boundary

The concrete source classes return Lv1j MediaPeriod objects. The source-to-period candidates identified in the companion addendum are:

- HLS Lf7f.o() → Lw6f
- SmoothStreaming Lllt.o() → Lklt
- DASH Lp28.o() → Ll28
- RTSP Lgpq.o() → Lepq / Ldpq
- fallback Lnro.o() → Lkro

The separate Lnro analysis proves Lkro implements Lv1j, and joins that static Lnro branch through createPeriod, MediaPeriod.prepare, and the same DataSource open/read/close path. This remains a **static Lnro branch proof**, not an active-playback proof.

For the active Lal8 route, the artifact does not yet join the selected Factory branch and Llc6.read() to a specific MediaPeriod prepare call. It also does not reach SampleStream, ExtractorInput / Extractor, audio Renderer, or DecoderInputBuffer.

Do not call the MediaPeriod creation point the decoder boundary, and do not select a hook yet.

## 7. Timeline callback and update gate

The callback path remains:

- Loxc.handleMessage calls Loxc.w0(...) before Loxc.j(...) in the traced handler path.
- Loxc.w0 calls Lwmi.g(Wzi) on existing source wrappers.
- Loxc.j creates Lw1j; Lw1j.<init> calls Lwmi.I(...).
- Lwmi.I registers the source relationship through Lfj6.E(...).
- Lwgz.D(Object, Lt9j, Lh5v) forwards a timeline to virtual G(Lh5v); on Lwmi, this dispatches to Lwmi.G.
- Lwmi.G writes the same gate field dab9 read by Lwmi.g(Wzi) and writes/replaces the Lumi field.

This proves the callback/update structure exists. The exact boolean value written by G, callback timing for the selected source, and post-prepare active Lumi delegate remain open. The earlier conclusion that Lwmi.g(Wzi) is permanently inactive was incorrect.

## 8. Current status and next proof targets

**Proven**
- Lyzt uses the same Lfxc engine for current-item and source-setter paths.
- Lal8 is the injected Q9j router.
- URI/MIME selector → Lm98.i → inner Factory selection is connected.
- Active router DataSource.Factory injection is Lkc6; selector 2 returns Llc6.
- Llc6.read() is the active DataSource byte-read boundary identified in this static route.
- The concrete Factory-to-Source Wzi preservation is proven once the Wzi has entered a Factory adapter.

**Still open**
1. Join the exact current Wzi from M0() to the Wzi parameter received by Lyzt.U, and determine whether Lal8.c forwards it or uses the Lezi.a() reconstruction.
2. Establish which URI/MIME Factory branch is used for the actual audio track; do not infer it from the static Lnro path.
3. Join the selected Source's createPeriod and MediaPeriod.prepare to the active Lkc6 → Llc6.read() path.
4. Trace MediaPeriod → SampleStream → Extractor/Renderer → DecoderInputBuffer to identify a strict pre-decoder boundary.
5. Resolve Lwmi.G's boolean write value and post-prepare Lumi delegate.

No APK build, diagnostic install, device action, or full DEX rescan is authorized or needed for this checkpoint.
