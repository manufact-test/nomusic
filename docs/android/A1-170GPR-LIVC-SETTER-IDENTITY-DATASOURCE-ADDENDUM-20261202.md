# CELIKOM Android A1 — 170gpr Livc source-setter, object-identity and DataSource addendum

Date: 2026-12-02  
Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
Current branch HEAD at checkpoint: 52a4143f7f52f8a95c8ad6f4332506da7e788b3a  
Evidence artifact: GitHub Actions artifact #15607792063, run #46887870068  
Artifact code checkpoint: f82806de9301d02e78405e58017486840fcd6196

## Scope and safety

This is a static-only continuation using the already downloaded signed Yandex Music #170gpr analysis artifact. No APK/split was downloaded again. No full DEX analysis was rerun. No Android runtime code, APK, device, or owner phone was changed. No hook was selected. ChromaSync Proxy remains inactive.

The evidence below distinguishes direct callsite/field-flow proof from candidate or unresolved joins. Do not upgrade a candidate into a proven runtime selection.

## 1. Direct Wzi → Factory → source setter path

The artifact's focused callsite list contains a direct path in **Livc.c**:

- At invoke ordinal 50, **Livc.c** calls **Lxkw.P(Uri)**. Its URI argument comes from a Uri.parse result at ordinal 48.
- At ordinal 135, **Livc.c** invokes **Lq9j.c(Wzi)**. The Wzi argument is a newly allocated Wzi object from allocation ordinal 124.
- At ordinal 139, **Livc.c** invokes **ExoPlayer.R0(Lt9j)**. The Lt9j argument origin is the exact method return from the Lq9j.c call at ordinal 135.
- The ExoPlayer receiver is returned by **Livc.d()** at ordinal 137.

This proves that the MediaSource-like object returned by the selected Lq9j Factory call is passed directly into the same ExoPlayer instance's source setter.

The possible receiver origins recorded for Lq9j.c at ordinal 135 are:
- androidx.media3.exoplayer.dash.DashMediaSource.Factory, allocation ordinal 85;
- androidx.media3.exoplayer.smoothstreaming.SsMediaSource.Factory, allocation ordinal 79;
- androidx.media3.exoplayer.hls.HlsMediaSource.Factory, allocation ordinal 73;
- androidx.media3.exoplayer.rtsp.RtspMediaSource.Factory, allocation ordinal 70;
- Lmro fallback, allocation ordinal 63;
- a zero/null constant origin.

These are possible branch origins, not proof of which Factory was selected for a particular URI. The selected branch in Livc.c remains to be resolved.

The Wzi passed into Lq9j.c is created at allocation ordinal 124 and constructed at ordinal 133. Its constructor receives a new Lizi, a Lozi object, a new Lnzi, and static Lg1j/Lrzi objects. The exact upstream selected-track object/ID that produced these values is not yet proven.

### URI classifier Lxkw.P

The callsite in Livc.c proves that Lxkw.P is used in this direct source-setter path. The retained method profile for Lxkw.P shows checks for:

- URI scheme strings rtsp and rtspt;
- last path segment and extension strings m3u8, isml, mpd, and ism;
- a path regex whose captured group is checked for format=mpd-time-csf and format=m3u8-aapl.

The method profile exposes integer constants 0, 1, 2, 3, and 4 and the relevant branch/switch structure. The separate Lm98.i chain already establishes the selector-to-factory mapping 0=DASH, 1=SmoothStreaming, 2=HLS, 3=RTSP, 4=fallback. However, the full return-register flow from each URI case through Lxkw.P and the branch table in Livc.c is not retained in this artifact. Therefore the exact URI-string → selector → selected Factory mapping in Livc.c is not yet formally closed. Treat the mapping above as a strong cross-check, not as a completed proof for every Livc.c branch.

The separate Lal8.c → Lxkw.Q(uri,mime) → Lm98.i path remains a distinct path. Do not merge it with Livc.c without a proven object/callsite join.

## 2. Source setter → Wlxo → Lwmi → Lavn identity chain

The source-setter side is now substantially joined.

1. Lyzt.R0 receives Lt9j, creates/uses Lwxo, and passes the wrapped source into Lfxc.R0. Lwxo.e() and Lwxo.s() delegate to the wrapped Lt9j methods.
2. Lfxc.R0 passes a singleton list containing that Lt9j into Lfxc.E1.
3. Lfxc.E1 calls Lfxc.k1 to turn the source list into Laaj entries.
4. For one input source, Lfxc.k1 creates Liaj and Lexc entries around the same Lwmi object:
   - Liaj.<init> creates Lwmi and stores it in its field.
   - Lexc.<init> receives that same Lwmi reference and copies its Lumi field.
   - Liaj.a() returns the Lwmi.Lumi field.
   - Lexc.a() returns the copied Lumi reference.
   Both Laaj entries therefore return the same Lumi object.
5. Lavn.<init> iterates the Laaj list, calls Laaj.a(), and stores the returned Lh5v objects in its H5v array. For the singleton-source path produced by k1, both entries point to the same Lumi instance.
6. Lfxc.E1 passes the newly created Lavn into Lfxc.x1. Lfxc.x1 calls Lvqm.i(Lh5v) with that Lavn. Lfxc.K1 stores the resulting Lvqm in the Lfxc state field.
7. Lfxc.W() reads the current Lvqm and returns its Lh5v field. Lfxc implements the Lc0n interface.
8. Ls93.M0() calls Lc0n.W() and then invokes Lh5v.m(...) on the returned object.
9. Lavn.m(...) chooses a child array slot through Lxkw.d(...) and dispatches Lh5v.m(...) to that child. Since both child slots in this singleton-source construction refer to the same Lumi, the slot choice does not change the Lumi object identity.
10. Lumi.m(...) delegates to the Lh5v object stored by its Lmyd superclass.

**Correction to the earlier hypothesis:** Lc0n.W() does not return Lvmi directly. It returns the top-level Lavn composite. The Lavn child is Lumi; Lvmi can be nested one level deeper as Lumi's delegate.

The prior handoff already established that the source setter and the Lc0n current-item path use the same player engine. This addendum joins the Lwmi/Lumi references into the current Lavn returned by that engine.

## 3. Important conditional branch inside Lwmi

Lwmi.<init> has two alternative paths for the delegate supplied to Lumi:

- If wrapped Lt9j.s() is non-null, Lumi wraps that returned Lh5v object.
- If wrapped Lt9j.s() is null, Lwmi calls Lt9j.e() to obtain Wzi, creates Lvmi from that Wzi, and passes Lvmi into Lumi.

Lumi.m() delegates to the exact Lh5v object passed into Lumi's constructor. Therefore the object-identity chain to the Lumi wrapper is proven, but the claim that its active delegate is specifically the Lvmi created from Wzi remains conditional on Lt9j.s() returning null for the actual selected source.

The current artifact does not prove the concrete selected MediaSource's s() result. Do not state that the Lvmi branch is active until this is resolved.

Also, the Wzi passed to Lq9j.c(Wzi) and the Wzi later returned by Lt9j.e() have not yet been proven to be the exact same object instance. The source object is the same through the setter and wrapper chain; the MediaSource's stored MediaItem identity still needs a direct join.

## 4. DataSource.Factory and byte-read boundary

The direct Livc.c path constructs the following Factory candidates:

- RTSP Factory uses a no-argument constructor.
- HLS, SmoothStreaming, and DASH Factory constructors receive a Le48 argument returned by Lndu.getValue().
- The Lmro fallback constructor also receives a Le48 argument returned by Lndu.getValue().

Livc.<init> has a concrete Lga4 constructor parameter. Lga4 is a Le48 implementor in the hierarchy census, and Lga4.a() returns an Lm48 DataSource object through its b()/d() path. That path constructs Lha4.

Lha4 is a descendant of the Yandex DataSource base Lv38 and implements the Lm48 DataSource abstraction. Lha4.read(...) delegates to Lv38.read(...) on its stored inner DataSource and returns the byte-read result. Thus Lha4.read is a proven Yandex DataSource byte-read boundary.

The retained artifact shows that Livc.c passes a Le48 value from Lndu.getValue() into the Media3 Factory constructors, and that Livc.<init> accepts Lga4. The constructor-body capture needed to prove that this exact lazy value is the exact Lga4 parameter is not present in the artifact. Treat Lga4 → Lha4 as the concrete DataSource candidate for the direct player path, with this lazy-provider identity join still open.

Do not confuse this with the separate Lal8/Lnro path. The presence of Lnro and its Le48 field/callsites does not prove Lnro is the active source for the Livc.c setter path.

## 5. Renderer/decoder boundary remains open

Lha4.read is the raw DataSource byte-read boundary. It is not, by itself, the decoder-facing boundary.

The existing artifact does not provide a joined call path through Media3 ExtractorInput/Extractor, SampleQueue/SampleStream, audio Renderer, and DecoderInputBuffer. No hook should be selected from the current evidence.

The next proof target is:

DataSource.read → ExtractorInput/Extractor → SampleQueue/SampleStream → audio Renderer → DecoderInputBuffer/decoder input.

Only a strict, identity-preserving path through this boundary can close the requested source-to-pre-decoder chain.

## 6. Current status and next tasks

### Proven
- Livc.c calls Lxkw.P(Uri).
- Livc.c passes the exact Lq9j.c(Wzi) return into ExoPlayer.R0(Lt9j).
- The possible Factory receiver classes in that callsite are identified.
- The source setter → Lwxo → Lfxc → Liaj/Lexc → Lavn → Lc0n.W chain is statically joined.
- Lc0n.W returns Lavn, whose selected child is the same Lumi instance created/stored through Lwmi.
- Lga4 is a Le48 implementor; Lga4.a() creates Lha4; Lha4.read delegates to its inner DataSource read.

### Still open
1. Exact URI/path case → Lxkw.P return integer → Factory branch mapping in Livc.c.
2. Exact Lndu.getValue() object identity with Livc's Lga4 constructor parameter.
3. Whether the Lwmi.G timeline callback runs for the selected source, what Lumi delegate it installs, and whether it enables the later Lwmi.g(Wzi) update path.
4. Whether Lt9j.e() returns the exact Wzi instance passed to Lq9j.c(Wzi).
5. DataSource.read → ExtractorInput/Extractor → SampleQueue/SampleStream → audio Renderer → DecoderInputBuffer.
6. The post-prepare current Timeline/Lumi delegate after the Lwmi.G callback, and the exact selected-track origin before Livc.c constructs Wzi.

### Work restrictions
- Do not download Yandex Music again or rerun a full DEX analysis.
- Do not build diagnostic APKs or touch Android runtime.
- Do not choose or implement a hook.
- Do not activate ChromaSync Proxy.
- Do not mark Lnro as active from its static constructor/factory path.
- Preserve BETA74 as runtime baseline and BETA48 NAV68 as the archived positive version.

Latest relevant CI evidence remains run #46904434382: SUCCESS, 65 tests passed.


## 7. Follow-up — Lt9j.s() and post-prepare timeline callback

A second pass over the same artifact closes the constructor's initial s() branch for the scanned source hierarchy:

- Lt9j.s() has a two-instruction default implementation that returns null.
- The complete census contains 19 descendants of Lt9j. No concrete leaf source class in that census overrides s().
- The wrapper implementations Lwgz.s() and Lwxo.s() delegate to the wrapped source's s(), so null propagates through those wrappers when their underlying source is one of the scanned concrete implementations.

Therefore, for the scanned Yandex source hierarchy, Lwmi.<init> takes the null branch: it calls Lt9j.e(), constructs Lvmi from the returned Wzi, and initially stores Lumi wrapping that Lvmi. This is now proven at construction time, not merely conditional.

Important qualification: this does not prove that Lvmi remains the active delegate after source preparation.

The callback path is present:

- Lwgz.H() registers the wrapper/source relationship through Lfj6.E(...).
- Lwgz.D(Object, Lt9j, Lh5v) forwards the incoming timeline to virtual G(Lh5v); on Lwmi this dispatches to Lwmi.G(Lh5v).
- Lwmi.G writes the same boolean field dab9 that Lwmi.g(Wzi) reads, and it writes the Lumi field at multiple points (ordinals 7, 29, and 77).
- Lwmi.g(Wzi) returns early while dab9 is false; if the flag is true, it creates a new Lvmi from its Wzi argument, wraps it in Lumi, updates the Wmi field, and forwards the Wzi to Lt9j.g(Wzi).

Thus the earlier statement that Lwmi.g(Wzi) is permanently inactive was incorrect: Lwmi.G is another writer of its gate field. The retained method summary does not preserve the exact register-to-field value mapping at G's final boolean writes, nor does it prove when the callback fires for the selected source. Do not assert that dab9 becomes true until this is traced.

The initial construction path is now closed (s() == null → e() → Lvmi → Lumi). The post-prepare path remains open because G can replace Lumi and can change the g(Wzi) gate. Factory-to-Source Wzi identity has since been closed for all four Media3 branches and the Lmro fallback; see section 8 below. The upstream Track → Wzi construction inside Livc.c remains a separate open join.


## 8. Factory adapters close exact Wzi identity for all branches

The focused method/callsite trace now identifies the concrete source created by each Factory adapter:

| Factory adapter | Concrete Source | Wzi preservation |
|---|---|---|
| DASH Factory c(Wzi) | Lp28 | c passes its Wzi parameter to Lp28.<init>; Lp28.e() returns the exact Wzi field written by that constructor |
| SmoothStreaming Factory c(Wzi) | Lllt | c passes its Wzi parameter to Lllt.<init>; Lllt.e() returns the exact Wzi field written by that constructor |
| HLS Factory c(Wzi) | Lf7f | c forwards the same Wzi parameter to HLS Factory f(Wzi); f creates Lf7f, whose constructor stores Wzi and whose e() returns that field. No alternative Wzi allocation/return occurs in f |
| RTSP Factory c(Wzi) | Lgpq | c passes its Wzi parameter to Lgpq.<init>; Lgpq.e() returns the exact Wzi field written by that constructor |
| Lmro fallback c(Wzi) | Lnro | c passes its Wzi parameter to Lnro.<init>; Lnro.e() returns the exact Wzi field written by that constructor |

For each source class, constructor and e() use the same field identity:
- Lp28: ff7c514c4fd4c8df39f9
- Lllt: 07fcd6be63c04d6f1786
- Lf7f: eeb6d1f2b954eb38b459
- Lgpq: 0b9282ca4632e43c944f
- Lnro: 4d7245fc565f0fb8a48d

The Lq9j.c(Wzi) call in Livc.c has these Factory implementations as its possible receiver origins. Its exact Lt9j return is then passed to ExoPlayer.R0. Combining the Factory adapter paths above with the proven Lt9j.s() == null default for the scanned source hierarchy gives:

Livc.c Wzi → selected Factory c(Wzi) → concrete Source storing that same Wzi → Source.e() returns that same Wzi → Lwmi constructs Lvmi from it → Lumi wraps Lvmi → Lavn stores the Lumi child → Lc0n.W() returns Lavn.

This closes exact Wzi identity from the Factory input through Source.e() into the initial Lvmi for DASH, SmoothStreaming, HLS, RTSP, and the fallback. It does not yet prove which upstream Track/metadata object supplied the Wzi constructed at Livc.c ordinal 124.

## 9. DataSource and MediaPeriod creation boundary

The Factory adapters also show how the selected source receives its DataSource.Factory:

- DASH c(Wzi) reads the DASH Factory's Le48 field and passes it to Lp28. Lp28 uses Le48.a() to create its DataSource.
- SmoothStreaming c(Wzi) reads the SmoothStreaming Factory's Le48 field and passes it to Lllt. Lllt uses Le48.a().
- HLS Factory construction receives Le48 and wraps it in Lt67. HLS Factory f(Wzi) passes Lt67 into Lf7f; Lf7f.w() reaches Le48.a() through Lt67.
- RTSP c(Wzi) passes a SocketFactory into Lgpq; this branch does not use Le48.
- Lmro fallback stores Le48 and passes it to Lnro; Lnro.o() calls Le48.a(), obtains Lm48, and constructs the period object.

The source-to-period creation calls are now identified:
- HLS Lf7f.o() → Lm02.o() → Lw6f; return type Lv1j.
- SmoothStreaming Lllt.o() → Lklt; return type Lv1j.
- DASH Lp28.o() → Lm02.o() → Ll28; return type Lv1j.
- RTSP Lgpq.o() → Lepq/Ldpq; return type Lv1j.
- Fallback Lnro.o() → Le48.a() → Lm48 → Lkro; return type Lv1j.

Lv1j is the MediaPeriod boundary returned by the source. Lha4.read() remains the proven Yandex DataSource byte-read boundary. The artifact does not join the MediaPeriod implementation to SampleStream, ExtractorInput/Extractor, audio Renderer, or DecoderInputBuffer. Do not call MediaPeriod creation the decoder boundary.

### Updated proof status

Proven:
- Wzi passed to each Factory adapter is preserved by the concrete Source and returned by Source.e().
- The initial Lwmi construction creates Lvmi from that exact Wzi for the scanned source implementations.
- Each Factory branch's concrete source and MediaPeriod creation path is identified.
- Le48 is passed through the DASH/Smooth/HLS/fallback source path; RTSP uses SocketFactory.
- The source setter receives the exact Lt9j object returned by the Factory call.

Still open:
1. Exact URI classifier return → Factory branch mapping inside Livc.c (the Lm98.i mapping is a strong cross-check, but the Livc.c branch table itself is not retained).
2. Exact identity of Lndu.getValue() with Livc's Lga4 constructor parameter.
3. Upstream selected Track/metadata → Wzi construction at Livc.c ordinal 124.
4. Post-prepare Lwmi.G callback behavior, the value/timing of its dab9 gate, and the later Lumi delegate.
5. DataSource/MediaPeriod → SampleStream → audio Renderer → DecoderInputBuffer/pre-decoder boundary.

## 10. Scope correction — direct Livc path versus injected Lal8 router

Sections 1–9 record the direct Livc/Factory/Source analysis and its separate DataSource/MediaPeriod evidence. Do not assume that the Livc/Lga4 path is the active route used by the current audio item.

The second saved artifact establishes the injected player route as Lyzt → Lal8 → Lxkw.Q → Lm98.i → inner Factory.c(Wzi), on the same Lfxc engine used by the M0/current-item and source-setter paths. Its active DataSource.Factory is Lkc6, whose selector-2 result is Llc6.

The Lga4 → Lha4 read/period proof belongs to the separate static Lnro branch. It is not evidence that the active Lal8 route uses Lga4 or that Lnro is the selected main source.

In the active Lal8.c path, the inner Factory call can receive either the setter Wzi parameter or a newly reconstructed Wzi returned by Lezi.a(). The retained artifact does not preserve the branch condition; exact setter-Wzi → Factory-Wzi identity remains open.

Use A1-170GPR-ACTIVE-LAL8-ROUTER-DATASOURCE-TRACE-20261202.md as the controlling checkpoint for the active router/DataSource path. Keep the two paths separate until a same-object join proves otherwise.
