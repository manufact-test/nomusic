# CELIKOM Android A1 — CI #26 retained-artifact identity and engine trace

Дата: 02.12.2026  
Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112

## Evidence and scope

- Source/analyzer commit: 3d1afb732d946af65e34bdf30645fd5786f7de9b.
- Branch HEAD before this documentation-only update: 232a58b6d479ddc3f512d23d2dfa8632b5fa2f6a.
- Workflow: CI #26 / run 46870699309 — SUCCESS.
- Sanitized artifact: 15598775487.
- This pass downloaded and inspected the retained sanitized artifact. It did not re-download the signed Yandex package and did not repeat CI #26.
- All findings below are static signed-DEX evidence. They do not prove a runtime branch was executed.
- BETA74 remains unchanged; BETA48 NAV68 archive remains untouched. No APK was built, no phone was touched, no runtime code was changed.

## 1. Lkc6.a packed-switch is resolved

The method has 27 instructions. The packed-switch is at code-unit PC 6; its fall-through begins at PC 9. The three return blocks each occupy 14 code units:

| Switch route | Target PC | First allocation / return site | Result |
|---|---:|---|---|
| key 0 | 37 | ordinal 18 / return 24 | Llc6 |
| key 1 | 23 | ordinal 11 / return 17 | Lyx6 |
| default | fall-through 9 | ordinal 4 / return 10 | Lkg8 |

The mapping is supported by the retained packed-switch payload, constructor callsites, type operations, return-object origins and Dalvik instruction widths; it is not inferred from return-site ordering alone.

The selector field token 9f238b23f401fd934de9 is written with integer value 2 by Lkc6.<init>(Context), and Lkc6.a reads that same field. The Lal8 constructor path calls Lkc6.<init>(Context), so this path selects the default branch and returns Lkg8.

## 2. The Lkc6 instance created by Lal8 is the exact Factory passed to Lnro

The object-identity chain is now proven:

1. Lal8.<init>(Context, Lai8) allocates Lkc6 at ordinal 0 and initializes that object with Lkc6.<init>(Context) at ordinal 1.
2. The same constructor then calls Lal8.<init>(Le48, Ly6d) at ordinal 2. The first argument origin is the exact NEW_INSTANCE allocation of Lkc6 at ordinal 0.
3. Lal8.<init>(Le48, Ly6d) writes its parameter 0 into field token 34b0edd5cc75db7adc6a.
4. Lal8.c reads that field and passes it as parameter 1 to Lnro.<init>.
5. Lnro.<init> stores parameter 1 into field token 2edd230a807c98aeb9d3.
6. Lkc6 is a direct Le48 implementor.

Therefore the Lkc6 object created in Lal8.<init> is the same Java object stored in Lal8 field 34b0... and later stored by Lnro as its Le48 Factory. This closes the earlier Lkc6-to-Lal8/ Lnro identity gap for this static route.

## 3. Continuous Factory-result → DataSource → open/read/close identity

The static Lnro route now has a continuous same-object chain:

1. Lnro.o reads its exact Factory field 2edd230a807c98aeb9d3 and invokes Le48.a() on it, receiving Lm48.
2. The Lm48 return from that call is passed as parameter 1 to the Lkro constructor.
3. Lkro.<init> stores parameter 1 into field token 1e726b9e10f1e6ed5e8c.
4. Lkro.D reads that exact field and passes it as parameter 2 to Lhro.<init>.
5. Lhro.<init> passes its parameter 2 unchanged to Lttt.<init>(Lm48).
6. Lttt.<init> stores parameter 0 into field token 056ba86940970650e899.
7. Lttt open (b) reads that field and invokes Lm48.b; Lttt.read reads the same field and invokes Lv38.read; Lttt.close reads the same field and invokes Lm48.close.

The Lm48 returned by the stored Lnro Factory is therefore the same object retained by Lkro, forwarded through Lhro, stored by Lttt, and used for open/read/close.

For this static Lal8 → Lnro branch:
- Factory object identity through Lnro is PROVEN.
- Selector 2 → Lkg8 wrapper is PROVEN.
- Factory-result-to-DataSource-I/O object identity is PROVEN.

This does not prove that the Lnro child is the active source in playback or that this is the current player-selected item.

## 4. MIME router, reflective factory providers and composite source

Lal8.c derives a MIME/router integer through Lxkw.Q(Uri, String), calls Lm98.i(int), then invokes Q9j.c(Wzi) on the returned inner factory to obtain Lt9j.

Lm98.i contains Media3 factory class constraints for RTSP, HLS, SmoothStreaming and DASH. It constructs Lxk8/Lwk8 wrappers:
- Lwk8 stores a Class object and a Le48 DataSource.Factory. Its get path calls Lal8.f(Class, Le48), which reflectively resolves a constructor taking Le48 and instantiates the result as a Q9j provider.
- Lxk8 stores a Class object and uses a no-argument reflective constructor path.
- The concrete Class object reaching Class.asSubclass has UNKNOWN_REGISTER_WRITE provenance in this artifact. The exact concrete adapter class and the runtime-selected MIME provider are therefore not established.

Lal8.c is also a composite-source builder:
- The inner Q9j.c(Wzi) return is written into the source array at index 0.
- An Lnro instance and an Lvus instance are also written into that array; their exact child indices are unresolved.
- Lgdj is constructed from the array.
- Lal8.c return-object origins include Lgdj, Lqc5 and the inner Q9j.c result, depending on branch.

Consequently Lnro is a proven child-source candidate in this static composition, not proof that Lnro is the selected/active child during playback. Do not equate the MIME factory class references with a concrete selected Media3 MediaSource adapter.

## 5. Yandex source reaches the engine input

The source-setter path is now traced through the previously unretained bodies:

1. Lyzt.y(Wzi, long) and Lyzt.U(Wzi) pass their exact method parameter Wzi unchanged into Q9j.c(Wzi).
2. The resulting Lt9j is passed through Lyzt.f1 and used to construct Lwxo.
3. Lwxo.<init> stores the exact Lt9j constructor parameter in field token 0d736aacc3bfeeeb899e.
4. The complete Lwxo method set delegates source operations to that stored Lt9j, including e() → Wzi, o() → Lv1j and s() → Lh5v. Lwxo is a Yandex Lt9j wrapper, not a proven Media3 MediaSource.
5. Lyzt.R0/S0/V0 pass the Lwxo source into Lfxc.R0/S0/V0.
6. Lfxc.R0/S0/V0 place the passed Lt9j in Collections.singletonList and call Lfxc.E1.
7. Lfxc.E1 consumes the list and updates internal Lh5v/Lvqm timeline state. This is the first confirmed engine-owned source-input representation in the retained path.
8. Lfxc.M1 is a Looper/thread-affinity guard which can throw IllegalStateException on a wrong thread; it is not a source adapter or hook boundary.
9. Lro7 delegates M0/R0/S0/U/V0/y to Lyzt; it is a player facade, not a separate source engine.

No concrete conversion from Yandex Lt9j/Lwxo to a Media3 MediaSource implementation was found in the retained DEX evidence.

## 6. Current-item M0 identity remains open

- Ls93.M0 obtains the current Lh5v timeline, resolves the current entry through Lh5v.m and returns its Wzi item.
- Lyzt.M0 delegates to Ls93.M0 using the same engine field token acf056fdb3d671acf2be. Lro7.M0 delegates through Lyzt.
- Lyzt.y/U accept a Wzi parameter and pass that exact parameter to Q9j.c. This setter-parameter-to-Q9j.c identity is proven.
- The artifact contains no same-caller or same-register witness joining the Wzi returned by M0 to the Wzi parameter later supplied to Lyzt.y/U. The retained metric m0_to_setter_identity_witnesses remains 0.

Do not claim selected Track/MediaItem identity. The Lnro constructor's Wzi argument in Lal8.c comes from Lwzi.d(Uri.toString()); that is a separate derived-value path and is not proof of reference identity with M0 or the top-level setter parameter.

## 7. Period creation and prepare

Ltmi.i reads its stored Lt9j, calls Lt9j.o(...) to create an Lv1j period, stores the returned period, and then calls Lv1j.k(...) on that period. Period creation before period prepare is PROVEN.

The Lnro → Lkro → Lhro → Lttt path identifies the DataSource loader and its open method. However, the strict decoder/renderer-facing prepare boundary is not established:
- Lv1j.k is a Yandex period-level prepare call, not proof of Media3 MediaSource.prepareSource or decoder preparation.
- Lhro.a performs DataSource open through Lttt.b; its invocation is not joined to an active playback callback in this artifact.
- No selected-source-to-renderer/decoder handoff was proven.

## 8. Updated proof status

| Proof question | Status |
|---|---|
| Lkc6 packed-switch key/default mapping | PROVEN |
| Lal8-created Lkc6 is the same object stored in Lal8 field 34b0 and passed to Lnro | PROVEN |
| Selector 2 on Lal8 path returns Lkg8 | PROVEN |
| Static Lnro Factory result is the same Lm48 used by Lttt open/read/close | PROVEN |
| Period creation precedes Lv1j.k prepare | PROVEN |
| Exact Wzi parameter from Lyzt.y/U reaches Q9j.c unchanged | PROVEN |
| Same Wzi object from current-item M0 reaches Lyzt.y/U | UNKNOWN |
| Active playback invocation / active composite child | UNKNOWN |
| Concrete selected Media3 factory/source adapter | UNKNOWN |
| Strict decoder/renderer-facing pre-decoder prepare boundary | UNKNOWN |
| Source-first hook callsite selected | NO |

Machine-readable fail-closed status for the next analyzer update:
- static_lal8_lkc6_lnro_factory_identity_proven=true
- static_lnro_factory_to_datasource_io_identity_proven=true
- static_period_create_before_prepare_proven=true
- setter_parameter_to_q9j_identity_proven=true
- selected_track_or_mediaitem_identity_proven=false
- active_playback_invocation_proven=false
- active_composite_child_proven=false
- concrete_selected_media3_adapter_found=false
- strict_pre_decoder_prepare_boundary_proven=false
- hook_callsite_selected=false

The broad flag selected_factory_to_datasource_identity_proven remains false because the active selected playback source has not been joined to this static Lnro path. The static Lnro sub-chain is proven; the runtime-selected path is not.

## 9. Next bounded work

1. Continue with the retained artifact only. Do not re-download the same signed package or repeat CI #26.
2. Resolve the concrete Class-object origins and provider selection feeding Lm98.i / Lwk8 / Lxk8, and determine whether any adapter class is actually selected by the MIME route.
3. Resolve which Lal8.c composite child is selected and whether Lnro.o is invoked on the active playback path.
4. Extend caller/value-flow analysis for the external call into Lyzt.y/U and join the exact Wzi reference from M0 to the setter input. Do not weaken identity checks.
5. Trace the period prepare callback through the renderer/decoder-facing boundary. Do not mistake Lv1j.k for proof of decoder prepare.
6. Only after selected source → Factory → DataSource → Period → strict pre-decoder prepare is continuous may a source-first hook be selected and the dormant ChromaSync Proxy be adapted.

No APK is needed at this stage.

## 4A. Media3 Factory classes are confirmed Q9j implementations

The artifact's Q9j implementor census includes these four concrete Media3 factory classes:
- androidx.media3.exoplayer.rtsp.RtspMediaSource.Factory
- androidx.media3.exoplayer.hls.HlsMediaSource.Factory
- androidx.media3.exoplayer.smoothstreaming.SsMediaSource.Factory
- androidx.media3.exoplayer.dash.DashMediaSource.Factory

The MIME router Lxkw.Q explicitly recognizes:
- application/x-rtsp
- application/dash+xml
- application/vnd.ms-sstr+xml
- application/x-mpegURL

It also calls the URI/path classifier Lxkw.P, whose retained constants include rtsp, rtspt, m3u8, isml, mpd, ism and format-specific query tokens.

The provider relationship is:
- Lwk8 and Lxk8 are Lf5u provider implementors.
- Lwk8.get uses the Class object plus Le48 and reflectively instantiates a Q9j implementation through Lal8.f(Class, Le48), using a constructor that accepts Le48.
- Lxk8.get reflectively instantiates its Class object through a no-argument constructor.
- The Q9j implementor census includes the four Media3 Factory classes above, and Lm98.i references those same class types before returning an inner Q9j provider.
- The top-level Q9j provider injected into Lyzt is Lal8; Lal8.c then resolves an inner MIME-specific Q9j provider through Lm98.i.

This confirms that the Media3 Factory classes participate in the Yandex Q9j factory contract and that Lwk8/Lxk8 are the reflective provider layer. It does not identify which MIME provider/class was selected for an actual playback item. The actual MediaSource instance or decoder-facing adapter created inside the selected factory's c(Wzi) implementation is not present in the retained method trace. Keep:
- media3_factory_q9j_implementors_found=true
- selected_media3_factory_adapter_proven=false
- media3_media_source_instance_proven=false

## 4B. Lgdj child selection is dynamic, not a fixed Lnro route

- Lgdj stores the Lt9j[] child-source array in field token 8539343c66a423b20096 and an Lh5v[] child-timeline array in token dc5305c26674600f22ed.
- Lgdj.a(Wzi) checks child sources by delegating a(Wzi) across the array.
- Lgdj.o resolves a child identifier from the period/timeline key, consults the child mapping and reads a Lt9j[] element at a dynamic index before delegating Lt9j.o(...).
- The Lgdj.o array index has unresolved/unknown register provenance. In Lal8.c the Lnro and Lvus array-write indexes are also unresolved; only the inner Q9j.c result is proven at index 0.

Therefore the active Lgdj child cannot be named from this artifact. Lnro is one constructed child, not a proven active child or a proven playback invocation.


## 10. Additional player source-setter callers and a negative M0 identity result

The complete direct-invoke caller census exposes several additional source-setter paths. They are static callsite evidence, not proof that any one callsite executed during the owner's playback session.

### Livc.c → Q9j.c(Wzi) → ExoPlayer.R0

- Livc.c creates a new Wzi object at allocation ordinal 124.
- It calls Q9j.c(Wzi) at ordinal 135. The receiver origin is branch-crossed across the four Media3 Factory Q9j candidates (RTSP/HLS/SmoothStreaming/DASH) plus Lmro; the exact branch/provider is unresolved.
- The Lt9j returned by Q9j.c is passed to the public ExoPlayer R0 setter at ordinal 139, using the player returned by Livc.d().
- This is a separate direct source-to-player setter route. Its Wzi is a new allocation in Livc.c, not a proven M0 return.

### Lro7.i1: M0 is called, but the Lelz source is built from another Wzi origin

This method is particularly useful as a negative identity check:

1. Lro7.i1 calls Ls93.M0 at ordinal 333 on engine field token acf056fdb3d671acf2be.
2. Later it calls static Lwzi.c(Uri) at ordinal 424. Its Uri argument comes from field token 658aa845300694ecdc14 on the Lglz object returned by Lw4y.A at ordinal 421.
3. The return from Lwzi.c(Uri), not the M0 result, is passed as parameter 3 to Lelz.<init> at ordinal 432.
4. The Lelz object allocated at ordinal 429 is passed to Lyzt.V0 at ordinal 442.

Thus this concrete caller uses the same engine for M0 and V0, but the Wzi used to construct the Lt9j source is independently obtained from Lwzi.c(Uri). It is not the M0 result register. This does not exclude other callers, but it does not supply the missing M0 → setter object-identity proof.

### Other setter callsites

- Lf41.F and Lfv.invoke pass the Lt9j result of Ly9j.A(Llaj) into public ExoPlayer V0/S0 setters. The Ly9j.A body was not retained in this artifact, so its source origin remains open.
- Leec.invokeSuspend passes an Lt9j read from field token 10b63c40205d5321b902 to Lyzt.V0; its reaching definition is unresolved.
- Lro7.i1 is a custom Lt9j construction path, while Livc.c is a Q9j factory path. These demonstrate multiple source-entry routes into the player API; do not assume all playback sources pass through one Q9j.c callsite.

Updated fail-closed interpretation:
- A source setter callsite and source object construction path are statically present.
- The exact Wzi from M0 is not joined to the Wzi used by these source paths.
- No callsite is promoted to an active playback invocation without runtime evidence.
