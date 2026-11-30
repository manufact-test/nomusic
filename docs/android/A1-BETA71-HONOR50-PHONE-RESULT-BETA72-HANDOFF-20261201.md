# CELIKOM Android A1 — BETA71 NAV91 Honor 50 result and BETA72 handoff (1 Dec 2026)

## Repository and build provenance

- Repository: `manufact-test/nomusic`.
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Exact Android source commit: `89832e9551c103b223fc59a0b4d473b577fe6cc3`.
- Build marker: `A1_BETA71_NAV91_TRACK_REUSE_ALBUM_BIRTH_BRIDGE_20261130`.
- Diagnostic marker: `NAV_V71_TRACK_REUSE_ALBUM_BIRTH_BRIDGE_READONLY`.
- Device reported by the project: HONOR 50, Android 13.
- Private phone export: `CELIKOM-A1-Diagnostics-1796073470357.txt`, 188,573 bytes. The raw TXT is a private conversation upload and MUST NOT be committed or attached to a public release.

This report is based on the private phone TXT and the exact source files at the Android source commit above. It records observations; it does not claim that the owner APK provenance/signature was verified.

## CI result — tests passed, owner APK was NOT exported

- Independent renderer/reference JVM workflow [#46509266545](https://github.com/manufact-test/nomusic/actions/runs/46509266545): SUCCESS, job `142167867036`.
- Full owner workflow [#46509404056](https://github.com/manufact-test/nomusic/actions/runs/46509404056):
  - JVM issuer-proxy contract, job `142168350390`: SUCCESS.
  - Android 13 ARM64/ARMv7 native publisher-first gate, job `142168528113`: SUCCESS.
- In the native job, the private build/audit and 75-second publisher-first test passed. The owner-phone instruction packaging step and unpublished owner APK draft-delivery step were SKIPPED.
- The workflow exposed no APK artifacts. No BETA71 owner draft receipt, persistent owner signer verification, install mode, or APK SHA was established.

**Conclusion:** BETA71 NAV91 source/tests are CI-green, but BETA71 is NOT a verified owner-installable APK. Do not invent or reuse an APK link. BETA70 remains the latest owner APK whose signer, SHA and private draft delivery were previously verified.

## Phone diagnostic result

The export contains two target sessions for the reference track «Как в 2010». Both are identified target sessions, not a single unambiguous epoch.

### Strict eight-stage chain

| Stage | Session 1 | Session 2 |
|---|---|---|
| S01 FileInfo | SAME_SELECTION | SAME_SELECTION |
| S02 Descriptor | MISSING | MISSING |
| S03 Factory | SAME_SELECTION | SAME_SELECTION |
| S04 Child MediaSource | SAME_SELECTION | SAME_SELECTION |
| S05 Player setter | SAME_SELECTION | SAME_SELECTION |
| S06 Period prepare | SAME_SELECTION | SAME_SELECTION |
| S07 DataSource open | SAME_SELECTION | SAME_SELECTION |
| S08 Renderer | MISSING | MISSING |

The strict S03–S07 identity observations are useful, but they do not prove that the selected alternate source reaches the active renderer. Source-qualified original Exo open and positive-read callbacks are MANY; these are not proof of alternate audio output or S08.

### Track reuse and setter epochs

- `TARGET_2010=MULTIPLE_SESSIONS`.
- `TARGET_TRACK_REF_REUSE=ALL_SAME_REFERENCE`: both successful target setter epochs reused the same Java Track reference.
- Session 2 records one previous successful epoch with the same Track but a different Source and a different Album (`PREVIOUS_SOURCE_OTHER_AT_SETTER=ONE`, `PREVIOUS_ALBUM_OTHER_AT_SETTER=ONE`).
- At export, session 1 Source and Album weak references were lost; session 2 Source and Album references were live. Therefore the global `TARGET_SOURCE_REF_REUSE` and `TARGET_ALBUM_REF_REUSE` summaries are `REFERENCE_UNAVAILABLE`, not evidence that the references were equal.
- The child-capture snapshot is more informative: one exact successful setter Source epoch, one other Source epoch, no expired Source at that capture, one target Source epoch and one live setter Album reference. The recorded Source join is `ONE_EXACT_SOURCE_EPOCH`; the relation between the child Album input and that setter Album is still `NOT_ATTESTED`.

### Exact selected-child birth evidence

The independent scoped-child snapshot reports:

- Constructor wrapper versus selected child wrapper: `DIFFERENT_REF`.
- Constructor wrapper was born with `NO_TRACK_SCOPE` / `NO_WRAPPER_SCOPE`; constructor creator category was `OTHER_CREATOR_SCOPE`; constructor birth Track was `NO_BIRTH_TRACK`.
- Selected child wrapper was born under `EXACT_CREATOR_SCOPE` and carries the `SAME_SELECTED_REFERENCE` Track.
- At that child birth the selected Track was already a Flow item, but its Track→Album association was absent: `FLOW_NO_ALBUM_13`.
- No later Flow witness was observed for that exact child birth.
- The source-qualified child reports `SOURCE_CHILD_LINK_ALBUM=UNAVAILABLE`, `SOURCE_CHILD_INPUT_ALBUM=WRAPPER_TOKEN_ONLY`, `SOURCE_CHILD_TRACK_ALBUM_BIRTH=UNATTESTED`.
- The Descriptor constructor was observed, but its wrapper differs from the selected child wrapper; the builder had not yet been observed at the child callback.
- The same Descriptor reference is observed at Child, Factory Entry/Return and first successful original Open; nested factory birth/open also report the same reference. This is valuable Descriptor continuity, but it does not fill the missing selected Track+Album proof by itself.

This explains why the BETA71 bridge did not promote S02: its exact creator-birth path requires an unconflicted Track+Album pair for the same selected wrapper. The selected child wrapper has no Album at birth, while the Descriptor constructor's wrapper is a different object and has no Track scope. Do not relax this rule or substitute a latest/global Album.

## Audio and seek outcome

The captured counters show:

- `GRANT_ADMITTED=NONE`.
- `DECISION_ALTERNATE=NONE`, `DATASOURCE_ARMED=NONE`, alternate `AUDIO_OPEN=NONE`, alternate `AUDIO_READ=NONE`.
- `CODEC_CONFIG_MPEG=NONE`; `CODEC_CONFIG_AAC=FEW`; `CODEC_AUDIO_START=MANY`; `PLATFORM_AUDIOTRACK_PLAY=MANY`.
- `SOURCE_FIRST=NOT_CONNECTED`.
- `SEEK=NOT_VERIFIED`.

The captured sessions therefore do not demonstrate alternate-source admission or playback. No successful CELIKOM substitution, alternate seek, or acoustic result is claimed.

## Evidence matrix — continue numbering after H124–H139

| H-ID | Check | Result | Meaning |
|---|---|---|---|
| H140 | Two target setter epochs share the same Track reference | PASS | Track reuse is confirmed |
| H141 | Selected child Source joins exactly one live successful setter Source epoch at capture | PASS | Source identity is distinguishable from the other epoch |
| H142 | Exact setter Album reference is live at child capture | PASS | The successful setter ledger still holds an Album reference |
| H143 | Selected child is in exact creator scope and carries the selected Track reference | PASS | Child Track identity is not the missing element |
| H144 | Descriptor constructor wrapper is the selected child wrapper and has Track scope | FAIL | Constructor wrapper is different and born without Track scope |
| H145 | Selected child Track→Album association exists at child birth | FAIL | `FLOW_NO_ALBUM_13` |
| H146 | Descriptor reference is continuous Child→Factory→first successful Open | PASS | Structural Descriptor continuity is observed |
| H147 | Strict S02 Track+Album+Descriptor proof | FAIL | S02 remains MISSING |
| H148 | Strict current guarded renderer chain S08 | FAIL | S08 remains MISSING; guarded renderer callbacks NONE |
| H149 | CELIKOM alternate admitted/opened/read in the captured sessions | FAIL | Grant admission and alternate source I/O are NONE |
| H150 | Alternate-source seek | UNKNOWN | Not verified; no claim |

H140–H150 are phone-evidence labels for this checkpoint, not new implementation features or proof of product acceptance.

## Primary BETA72 investigation — recover Album only from the exact successful setter tuple

The strongest unused clue is already present in the existing code:

1. `NativeSourceBatchTrace.pending(epoch, track, album, source)` stores weak references to the exact original Track + Album + Source tuple for a setter epoch.
2. `completed(epoch, true)` marks that exact setter epoch successful.
3. At the selected child callback, `sourceEpoch(track, null, source)` currently resolves through `uniqueSourceEpoch(track, source)` when the Track→Album link is unavailable.
4. `uniqueSourceEpoch` returns the uniquely matching successful Source epoch, but the current child report still compares the unavailable `linkAlbum` input and emits `UNAVAILABLE`; the setter frame's own Album is not surfaced as a separate exact observation.
5. The phone snapshot says that, at child capture, there was exactly ONE matching Source epoch, ONE other Source epoch, and ONE live Album reference. This is a concrete, bounded lead—not a reason to use the latest Track→Album mapping.

**BETA72 hypothesis (must be proven by tests before any stage promotion):** add a read-only exact-source-setter tuple observation that can expose the Album from the one successful, non-invalid setter frame only when the exact Track and original Player Source references uniquely select that frame and its Album reference is still live. Cross-check the selected child/MediaItem/source anchor, wrapper, owner/configuration and Descriptor identity. This must not call a global/latest Track→Album lookup.

Required fail-closed cases:

- zero matching successful setter epochs → no Album recovery;
- two live setter epochs with the same Track+Source → ambiguous, reject;
- exact Source match but Album weak reference lost → reject;
- duplicate exact Track+Album+Source setter tuples → reject;
- wrong Track, wrong Source, wrong Album, conflicted wrapper/anchor or Descriptor mismatch → reject;
- a different Source epoch for the same Track must never donate its Album;
- weak-lost prior epochs may be reported separately but must never be treated as live matches.

If the exact setter tuple cannot be uniquely established, keep S02 MISSING and use original Yandex playback. Do not infer Album from title, ID, latest setter, sibling wrapper or global counters.

### Required source audit before coding

Inspect the exact BETA71 source at `89832e9551c103b223fc59a0b4d473b577fe6cc3`, especially:

- `NativeSourceBatchTrace.pending/completed/uniqueSourceEpoch/uniqueTupleEpoch/sourceScopedChild`;
- `StageBAudioEvidence.noteExactChildContract/exactFlowCreatorBirthForLiveSource/onNativeTrackWrapperCreated/onNativeTrackAlbumConstructed/onNativeTrackFlowEmission`;
- the original `MediaItem` and child-coroutine anchors that bind exact owner/configuration/item/wrapper/source;
- the Descriptor constructor, builder, factory-entry/return and first-successful-open call sites.

Produce one broad matrix of independent read-only hypotheses and regression cases in one CI batch. Avoid another sequence of one-hypothesis APKs and do not add redundant hot-path hooks where existing callbacks suffice.

## Non-negotiable architecture and delivery rules

- One original Yandex player only. CELIKOM must replace the source in the native Yandex chain before prepare/decode; Yandex owns Play/Pause/Resume/Next/Previous/seek/queue/buffering.
- No second player, PCM/AudioTrack playback, mixer, late switch, manual clock or manual seek.
- BETA71 is evidence-only. Do not change source routing, grants, codecs, Range, playback or seek while resolving this identity gap.
- S08 remains a separate strict gate: exact current Track+Album+Source, original PeriodID/SLOT_B/source, successful original Open, positive original read and the already guarded renderer callback.
- No raw phone TXT, private URLs/tokens, or owner credentials in Git.
- Build only through GitHub Actions. Before asking the owner to install, verify the exact APK, persistent signer against the installed certificate, UPDATE_EXISTING mode, SHA256, and unpublished owner-only draft receipt. Do not publish the draft.
- Do not touch `main`, `stable`, Windows, OTA, backend, production or archives.

## Next action

Start from this report and the exact BETA71 source commit. First audit whether the exact successful setter frame can safely supply the missing Album for its uniquely matching Track+Source at the selected child callback. Add the read-only helper and broad fail-closed JVM regressions only if that audit supports it. Then run the full JVM + native ARM13 gates. If the owner export steps remain skipped, explicitly trigger the authorized owner export path and verify every signer/asset/draft condition before providing an APK link. Only after a verified package exists should the owner perform one controlled Honor 50 test and send one private TXT.
