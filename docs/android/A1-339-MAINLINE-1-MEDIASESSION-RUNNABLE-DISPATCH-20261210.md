# CELIKOM Android A1 — MediaSession callback → Handler/Runnable dispatch follow-up

**Дата:** 10.12.2026  
**Репозиторий:** \`manufact-test/nomusic\`  
**Ветка:** \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`  
**Code/test checkpoint:** \`b2227e0f4f33956ad8e1699b5dcca3634783c10d\`  
**Previous A1-338 checkpoint:** \`f0c1b0fa5fae65e62a1b8434602680bff35a9b6f\`  
**Owner-accepted audio baseline:** \`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261\`  
**Архитектура:** MAINLINE-1 only.

## 1. Scope and safety

Это продолжение A1-338. За code range от A1-338 checkpoint до текущего checkpoint изменялись только:

- \`android/native-yandex-hooklab/ci/a1_signed_120_player_control_dispatch_audit.py\`;
- \`android/native-yandex-hooklab/ci/test_a1_signed_120_player_control_dispatch_audit.py\`.

Добавлены bounded callback-body census, вложенное interface/abstract implementor resolution, register-level receiver/argument provenance и privacy/regression tests. Production audio source, FileInfo/Cipher, decoder, AudioTrack, app data, signer, VPN и network не менялись.

## 2. CI result

[CI #48555390804 — PASS](https://github.com/manufact-test/nomusic/actions/runs/48555390804)

- \`signed-player-control-static-only\` — SUCCESS.
- \`actual-2025-own-lspatch2-disposable-native-arm13\` — SKIPPED.
- \`jvm-issuer-proxy-contract\` — SKIPPED.
- 25 synthetic tests PASS.
- Original signed Yandex #120: 16 verified signed splits, 6 DEX, 254,355 code bodies, 0 undecoded, 0 prototype-bound skips.
- \`owner_audio_modified=false\`.
- \`source_or_vendor_bytecode_exported=false\`.
- APK was not built/exported/installed; owner device was not touched.

## 3. Player-control facts retained

- Play/Resume: 9 direct Player API callsites.
- Pause: 12 direct Player API callsites.
- Direct Player API callsites for Seek/Next/Previous: 0.
- Platform \`MediaSession.setCallback\`: 4 registration callsites.
- Platform \`TransportControls\`: 2 callsites (Play 1, Pause 1).
- Media3 session/transport callsites: 0.
- Two generic Seek callsites resolve to Android \`MediaPlayer.seekTo(int)\`, an external Android API; this is not the Yandex ExoPlayer Player API.

The bounded cross-DEX callback-to-Player reachability result remains empty at depth 8. The report still has \`runtime_dispatch_proven=false\`, \`virtual_dispatch_resolved=false\`, \`cross_dex_calls_resolved=false\`, and \`current_player_receiver_identity_proven=false\`. This is a static bounded result, not proof of runtime execution or of the exact current Player receiver.

## 4. New finding: callbacks reach a concrete Handler/Runnable handoff

The newer register-level argument-flow report exposes a path that the earlier direct callback-body view did not show.

A common internal callback helper, fingerprint \`4AA76C4830AC\`, is reachable from all five callback groups:

- \`PLATFORM_MEDIA_SESSION_CALLBACK_PLAY_RESUME\`;
- \`PLATFORM_MEDIA_SESSION_CALLBACK_PAUSE\`;
- \`PLATFORM_MEDIA_SESSION_CALLBACK_SEEK\`;
- \`PLATFORM_MEDIA_SESSION_CALLBACK_NEXT\`;
- \`PLATFORM_MEDIA_SESSION_CALLBACK_PREVIOUS\`.

Within this helper:

1. A concrete object of class fingerprint \`4C1E4D651485\` is constructed (constructor/body fingerprint \`C6B3229AB118\`).
2. The same object is passed as the second argument to static helper \`F661F90F71AE\`.
3. The first argument to that helper is a field typed as Android Handler (type fingerprint \`C3793CE7E3EE\`).
4. The helper invokes an Android OS handoff method (target fingerprint \`E5D9542D37C3\`) with receiver \`ARG_0\` and argument \`ARG_1\`. Its resolved contract category is \`ANDROID_HANDLER_HANDOFF\`; the argument is typed \`JAVA_RUNNABLE\` and the return is boolean. This is the \`Handler.post(Runnable)\`-shaped handoff.
5. The same helper invokes the \`Runnable.run()\` interface target (fingerprint \`A4FFA9377135\`) on \`ARG_1\`.

**What is now proven statically:** MediaSession callback implementations reach a common internal helper that posts a concrete Runnable-shaped object to an Android Handler. The concrete object passed at the callsite has fingerprint \`4C1E4D651485\`.

**What is not yet proven:** the body of this exact Runnable's \`run()\` method and whether it eventually calls the active Yandex Player API on the current Player receiver. The broad Runnable interface index reports 1,248 package implementations; do not expand all of them. The next scanner step must constrain \`Runnable.run()\` resolution to the exact concrete receiver type \`4C1E4D651485\`.

This supersedes the earlier A1-338 statement that no Handler handoff was found in the callback path. The earlier statement described direct callback bodies; the deeper argument-flow trace now finds the Handler handoff several internal calls later.

## 5. Shared opaque interface \`B172064DDBF3\`

A second common node is reached from callback-specific internal methods across Play, Pause, Seek, Next and Previous:

- owner family: \`OTHER\`;
- owner kind: interface;
- prototype shape: no arguments, object return;
- resolved package implementors: exactly two, with no truncation in this specific target list.

Implementor fingerprints:

- \`7BF9B4B36655\`: two instance-field reads; returns an object or throws; no direct invokes.
- \`4F848F0FFCB5\`: reads an instance field typed \`PLATFORM_MEDIA_SESSION\`; passes it to helper \`C19AC1065022\` (one object argument, object return); passes the returned object to \`615C7B5627BB\`; returns an object.

This interface is still **UNCLASSIFIED**. Do not call it a queue, command dispatcher or player accessor until its concrete field and helper contracts are traced. The \`4F848F0FFCB5\` path is a promising next static target because it explicitly carries a Platform MediaSession-typed value.

## 6. Callback graph limits — distinguish the two analyses

The main bounded Player-action graph and the secondary body-summary census are not the same report.

### Main Player-action graph

- Depth bound: 8 edges.
- Callback-to-Player reachability: no result for the five callback groups.
- Global callback reachability/interface truncation maps for this Player-action graph are empty.

### Secondary callback-reachable body census

This broader census summarizes selected reachable method bodies and nested dispatch details:

| Callback | Reachable nodes | Bodies summarized | Summary cap | Graph truncated | Interface dispatch truncated |
|---|---:|---:|---|---|---|
| Next | 600 | 96 | Yes | No | Yes |
| Previous | 600 | 96 | Yes | No | Yes |
| Pause | 321 | 54 | No | No | Yes |
| Play/Resume | 321 | 54 | No | No | Yes |
| Seek | 319 | 52 | No | No | Yes |

- Missing summarized bodies: 0 in all five groups.
- Next/Previous hit the 96-body summary cap; their summaries are not a complete census of all 600 reachable nodes.
- Interface dispatch truncation is true in this secondary census for all five callback groups. Do not claim the entire nested callback graph is closed.
- The exact \`B172064DDBF3\` implementor list is nevertheless resolved to two bodies without truncation; the concrete Handler/Runnable callsite is also explicitly resolved in the emitted argument-flow record.

The correct conclusion is: a concrete Handler handoff and Runnable receiver are now statically identified, but the Runnable body and complete downstream Player route remain open.

## 7. Other common callback helper shape

The callback-specific internal methods also call \`4AA76C4830AC\` with four arguments whose origins are reported as \`LOCAL\`, \`NEW_INSTANCE\`, \`CALL_RESULT\`, \`LOCAL\`; their type families are \`UNKNOWN\`, \`OTHER\`, \`OTHER\`, \`UNKNOWN\`. The helper then:

- invokes a virtual method on an instance field;
- calls a static helper with a constant string and a call result;
- constructs another object through \`C6B3229AB118\`;
- calls \`F661F90F71AE\` with an Android Handler field and the concrete Runnable object.

These are static register-origin categories, not runtime object-identity proof. Keep vendor symbols private; the CI report exports fingerprints and fixed categories only.

## 8. Stage B and media identity remain separate open questions

### Stage B

- \`NO_CURRENT_SOURCE\` / \`ORIGINAL_SOURCE_JOIN\` is source-attribution diagnostics, not the DTO patch gate.
- The actual DTO patch requires an eligible FileInfo response, a valid signed grant for that response TrackId and a valid response body.
- In the owner TXT, Resolve returned \`NOT_FOUND\`, no grant was available and \`DTO_PATCH=0\`.
- Exact per-response failure reason in \`reconcileLateIssuerForSelectedSource\` is still not established. Do not force issuer identity or change the patch gate.

### DTO → Cipher → Codec → AudioTrack

- DTO patch → Cipher: unique recent candidate window 30 s.
- Cipher → Codec: unique recent Cipher candidate window 30 s.
- Codec → AudioTrack: unique recent Codec candidate window 30 s.
- Object identity is exact only after binding; ambiguity fails closed.
- \`CelikoCipherPassthrough.MARKER_KEY\` is a constant marker, not a unique per-DTO identity.
- Exact cross-stage object identity remains unproven. Do not change windows or marker key.

## 9. Next static steps — exact order

1. **Resolve the concrete Runnable first.** Trace class fingerprint \`4C1E4D651485\` to its exact \`run()\` method body. Constrain Runnable interface dispatch to this concrete type; do not enumerate all 1,248 package Runnable implementations.
2. Follow every call from that exact \`run()\` body and its nested callbacks. Determine whether it reaches Play/Pause/Seek/Next/Previous Player methods, and whether the receiver can be tied to the current Yandex Player rather than another player/session.
3. Trace the shared \`B172064DDBF3\` interface implementations, prioritizing \`4F848F0FFCB5\` → \`C19AC1065022\` → \`615C7B5627BB\`; establish the actual object contract without assigning a semantic label from names or guesses.
4. Trace the common helper \`4AA76C4830AC\` and the Handler helper \`F661F90F71AE\` sufficiently to connect callback arguments, the concrete Runnable and its receiver.
5. Separately finish the static DTO→Cipher→Codec→AudioTrack carrier map.
6. Separately determine whether Stage B failure attribution can be resolved statically; reason-coded runtime diagnostics only if static analysis cannot answer.
7. Only after the complete map: evidence-based cleanup, then the existing \`server/src/Admin/AdminPanel.php\`.

## 10. Hard constraints

- MAINLINE-1 is the only working architecture.
- SOURCE_FIRST remains READ_ONLY / NOT_CONNECTED; do not activate it.
- Do not enable PCM or alternate Exo.
- Do not change production audio, FileInfo, grant, DTO, Cipher, decoder or AudioTrack code without a concrete reproducible defect.
- Do not delete code based on guesses, zero counters or this static report. \`retire_proof=false\` remains for \`NativePcmProbe\`, \`NativeProductionFactoryProxyGate\`, and \`NativeSourceInstanceFence\`; do not physically remove them.
- No APK while the next questions can be answered statically. If runtime evidence becomes essential, prepare one comprehensive read-only diagnostic APK, not a series of small builds.
- Do not change VPN, network, app data, installation, signer or account state. Do not publish.
- Do not repeat the accepted owner album pass (10–20 songs including «Ау» and «Метамфетамир»).

**Current conclusion:** the previously opaque callback path now has a concrete Handler/Runnable handoff. The exact Runnable implementation is the next critical node; Player API dispatch and current Player receiver identity are still unproven.
