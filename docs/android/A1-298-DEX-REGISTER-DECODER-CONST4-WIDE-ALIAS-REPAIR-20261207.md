# A1-298 — DEX register decoder repair for AlbumId/TrackId provenance CFG

> **Latest status update 2026-12-07 / A1-299:** current branch HEAD before this docs-only update is `b02795cf23bf60bc6d109d449c56045dd2379638`; it includes further class-hierarchy and casted-receiver CFG work after the earlier `093c629` decoder fixture. Run [#47910510049](https://github.com/manufact-test/nomusic/actions/runs/47910510049) succeeded on an earlier intermediate SHA and traced 99 upstream callsites, but did not prove semantic AlbumId. The two later runs [#47911572202](https://github.com/manufact-test/nomusic/actions/runs/47911572202) and [#47911628502](https://github.com/manufact-test/nomusic/actions/runs/47911628502) failed in the synthetic verifier stage; latest #47911628502 failed `direct_diag[origin_categories] == [ALBUM_ID_FIELD_FROM_ALBUM]` before any signed-original download/scan. This is a test/verifier mismatch, not evidence that publisher AlbumId is absent.
>
> **Execution decision:** do not keep widening the AlbumId CFG because each scan discovers more upstream callsites. Allow one bounded repair of the immediate synthetic expectation, then stop unless it yields a concrete publisher-origin producer. ChromaSync's queue/file identity bridge cannot supply publisher AlbumId/editionId. For the actual systemic playback blocker, compare the live #120 mode-0 Child/Factory hook with the competitor's equivalent as required by [A1-299](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).


Date: 2026-12-07. Continuation of A1-297/A1-296; same branch and #120 architecture. Static verifier correction only. No APK, no runtime source routing, no issuer value inference.

## Concrete defect found

The generic repository audit helper `audit.written_register()` treats DEX opcode `const/4` (format 11n) as if the entire high byte of its first code unit were a destination register. In 11n, the high byte is split into **vA destination nibble + independent literal nibble**. Example `0xb312` means write v3 with literal -5; the old helper reports v0xb3. That can produce `CFG_WRITE_REGISTER_INVALID` when vA+literal is outside the method register window, and in the Track alias walker it can fail to kill the real overwritten register. The prior signed run's aggregate nine invalids did not print opcode identities, so it is not yet proven all nine came from this one defect.

## Changes

1. `a1_albumid_cfg_formal_provenance.py`: exact 11n destination decoder; exact byte/nibble destination shapes retained for 22c/12x/23x/21c/22b; 0xfe/0xff method-handle/type destinations included. An impossible destination diagnostic now contains only its numeric opcode (`CFG_WRITE_REGISTER_INVALID_OPCODE_XX`) to distinguish any remaining decoder gaps without exposing vendor data.
2. `a1_private_album_semantic_accessor_candidates.py`: all three backward provenance scans now use the same corrected exact DEX destination decoder rather than the generic helper.
3. `a1_trackid_cfg_track_alias.py`: the Track formal must-alias CFG now uses exact DEX destinations too. This matters because the previous const/4 bug could leave a stale Track alias alive. Its wide-write set is corrected to the actual long/double destinations, including `aget-wide`, `iget-wide`, `sget-wide`, long/double conversion, arithmetic and 2addr operations. It no longer marks single-width operations or object move/16 as wide.
4. Synthetic tests:
   - `test_a1_albumid_cfg_formal_provenance.py`: const/4 literal nibble must not be interpreted as a register; writing the actual Album formal invalidates subsequent Album-field provenance.
   - `test_a1_trackid_cfg_track_alias.py`: const/4 literal nibble kills the exact Track formal alias; `aget-wide` overwrites both vA and vA+1 and must kill an alias in the upper half.
   - Existing branch-join, skipped-field, try/catch, wrong-type, switch and pre-existing fail-closed cases remain.

## Verification state (do not overclaim)

- Latest code/test commit: `093c6296515e28fd841dd5e739e269610d5031a0`. Later commits are documentation synchronization only; fetch the branch ref before the next code edit. Workflow label/trigger file was updated in `dad0a3b399a7314f748e801f377789a1652b583b`.
- Signed-gate run [#47902189343](https://github.com/manufact-test/nomusic/actions/runs/47902189343) completed **SUCCESS** on code SHA `adda7410ab72e13a8c08a36c35bdc1c71cc9e37d`; all job steps passed, including synthetic DEX CFG regression, pinned signed-original scan, and secure private-XAPK deletion. The prior `CFG_WRITE_REGISTER_INVALID=9` is gone. The AlbumId CFG now reports `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED=9`, `CFG_UNSUPPORTED_BOUNDARY=1`: the decoder no longer fails on invalid destination registers, but it still cannot establish AlbumId provenance. Output also retains `same_original_selected_track_album_edition_proven=false`, no Album/edition semantic candidate, and `audio_replacement_connected=false`. The run predates the final receiver-v3 fixture normalization in code/test SHA `093c6296515e28fd841dd5e739e269610d5031a0`; obtain a run on that SHA or later. Runs #47900883231 and #47900764434 remain queued on older SHAs; #47900687282 and #47900679242 ended `startup_failure` before jobs.
- The previous signed original audit [#47897099127](https://github.com/manufact-test/nomusic/actions/runs/47897099127) SUCCESS is **pre-fix evidence only**; its histogram `CFG_WRITE_REGISTER_INVALID=9` is unresolved. The nine invalid callsites have not been attributed to exact opcodes yet; do not state that const/4 explains all nine.
- Earlier push-triggered runs [#47900346451](https://github.com/manufact-test/nomusic/actions/runs/47900346451) and [#47900360967](https://github.com/manufact-test/nomusic/actions/runs/47900360967) remain queued on older SHAs; #47900274060 ended `startup_failure`. None validates the final decoder or receiver-v3 tests.

## Next decision

First obtain a completed signed audit on code/test SHA `093c6296515e28fd841dd5e739e269610d5031a0` or later and inspect the finite `annotated_album_id_cfg_must_origin_not_current_selected` histogram. If invalid opcodes remain, fix only those exact DEX formats and add a synthetic regression. If a positive original Album formal/Track formal path emerges, it is still **not** selected-source proof: intersect it with the independently proven exact current source+Track+Album setter epoch, original PeriodID and SLOT_B. EditionId remains separately unproven. Do not generate BETA109 until production issuer proof, owner-signed file-store materialization and the real deferred Factory/Child hook are all connected. Preserve original-only fallback and `SOURCE_FIRST_BATCH_READ_ONLY=true`.

## Final follow-up on exact opcode shapes and test fixtures

- Added nibble-destination forms `int-to-short (0x8f)` and `rem-double/2addr (0xcf)` with synthetic assertions.
- Corrected Track alias fixtures to encode the actual `iget-object` receiver v3 and pass receiver v3 to the proof. The tests now target the overwritten formal itself, not unrelated default v0. The `aget-wide` and `rem-double/2addr` fixtures both exercise upper-half invalidation.
- Latest code/test commit is `093c6296515e28fd841dd5e739e269610d5031a0`; subsequent branch commits only synchronize documentation/workflow metadata; fetch the branch ref before the next edit. Run [#47902189343](https://github.com/manufact-test/nomusic/actions/runs/47902189343) passed on `adda7410ab72e13a8c08a36c35bdc1c71cc9e37d`, but it predates the final receiver-v3 fixture normalization; run the signed gate on `093c6296515e28fd841dd5e739e269610d5031a0` or later.
