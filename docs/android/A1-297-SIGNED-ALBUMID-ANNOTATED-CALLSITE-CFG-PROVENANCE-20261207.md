# A1-297 — Original signed #120 AlbumId annotated callsites: direct owner and branch must-origin audit

Date: 2026-12-07. Continuation of A1-296/A1-295 and unchanged A1-204, same Android A1 branch. **STATIC SIGNED ISSUER ONLY, NO AUDIO ROUTING OR PHONE APK.**

## Original constraint

The source-first production coordinator still receives NULL Selected/LiveSelection and returns the original Child. The exact owner-selected native source requires a separate original issuer semantic TrackId+AlbumId+editionId plus current PeriodID/SLOT_B and signed owner file. Existing signed scans (A1-218/220/221/222) did not establish the needed AlbumId/edition from current original Track/Album: `Album.if():String` is a direct String field getter but has **zero** direct original source role callsites and **zero** direct contributions to signed annotated API `@albumId`. Do not repeat an unconstrained sweep or reinterpret an obfuscated getter as publisher semantics.

## Narrow new evidence

The already-signed `a1_private_album_semantic_accessor_candidates.py` audit previously classified exactly **10** signed original `@albumId` API argument callsites: **9** `BRANCH_PATH_UNPROVEN`, **1** `OTHER_OBJECT_FIELD`.

- The new `other_annotated_album_id_field_role()` classifies only the Java class role of that **one direct `OTHER_OBJECT_FIELD` origin**, rather than exporting field or owner names. The verified historical issuer audit [#47895436581](https://github.com/manufact-test/nomusic/actions/runs/47895436581) SUCCESS returned `direct_other_field_origin_roles_not_selected: {OTHER_OWNER_NOT_SOURCE_BOUND: 1}`. It is **not** from a proved current original Track/Album/child/source model. The nine branch paths remain unproven by the previous linear scan. No albumId or edition selected source may be claimed from this result.
- New `ci/a1_albumid_cfg_formal_provenance.py`: a bounded **must-origin CFG** for exactly those annotated API argument callsites. It carries an original formal Track/Album reference through DEX Java object moves and direct typed Track→Album→ID field reads, only if EVERY reachable branch agrees. Unhandled register writes, conflicts at joins, method try/catch, unsupported control flow and ambiguous model formals all fail closed; no raw vendor field names, original bytecode, IDs, strings, APKs or media leave private CI. The output is a finite provenance histogram `annotated_album_id_cfg_must_origin_not_current_selected`. **Even a positive typed formal route would not certify that the formal Track is the playing selected source or that editionID is independently proven.**
- Synthetic tests `test_a1_albumid_other_field_role.py` and `test_a1_albumid_cfg_formal_provenance.py` cover direct original Model/source-role field, register alias, track→album field, branch path skipping the field (MUST fail), wrong type and try/catch rejection. Both are run before any private issuer XAPK download/inspection by the existing signed annotation workflow.

## Provenance and next decision

- Direct-owner audit code `4f83cd459d4c4dd11455eb5a797cc1b1ce02c32a`, fix `09caa802c20573c3b7e56f132a53380815369feb`; approved pinned original run [#47895436581](https://github.com/manufact-test/nomusic/actions/runs/47895436581) SUCCESS with original signed 16-split XAPK verification and secure deletion.
- Branch-aware audit source `5cd8a4a33b20e94e3d366940e85279f3ce08f5cf`, synthetic tests `5a30ab0f54909472dcc580771afd2f8302b755c3`, report integration `ade4b1f26466cd0a651594d19f498248a21db118`, workflow trigger `c8ff22b198e7f9eee340975dae06e7abdcb2121e`, test import correction `48b5f4fbb4b5676586e88a11e8006b70542f3550`.
- **Branch CFG signed-original CI final result to be inspected before treating the histogram as evidence:** [run #47896398326](https://github.com/manufact-test/nomusic/actions/runs/47896398326). No claim that it proved an AlbumId, edition or live selection.
- Continue ONLY if the signed result identifies a concrete original formal Track/Album callsite to join with the already proven current source. If not, record NO-GO and do not guess, spoof issuer IDs, disable SOURCE_FIRST_READ_ONLY or generate another known-noop BETA109. Existing `main`, Windows, backend, Chrome Store, #120/HOST0 and owner signing unchanged; no user diagnostic TXT committed.

## CI findings and decoder-accuracy follow-up

- Signed original [#47896398326](https://github.com/manufact-test/nomusic/actions/runs/47896398326) **SUCCESS**, but its first CFG histogram contained `CFG_WRITE_REGISTER_INVALID` from our generic disassembler destination helper; this is **a tooling limitation, not evidence that the publisher's source chain is invalid**. Do not equate `CI SUCCESS` with selected AlbumId.
- The branch verifier was tightened for Dalvik array destination shapes and eight-bit writer registers (only own audit code): commits `6b4f5c9206dde1d2646142799714627cc85ea556`, `8ea9896006530fbbef95cca7d5751c706bfabe95` and companion synthetic regression `c17aedbbea639fc58941805ea9a95a7546dbc893`. Updated signed-original run [#47897099127](https://github.com/manufact-test/nomusic/actions/runs/47897099127) must be checked for final histogram and conclusion. No audio/hook code changed.

## Final signed-original status — NO semantic selection proof

The newest SHA-pinned original #120 audit [#47897099127](https://github.com/manufact-test/nomusic/actions/runs/47897099127) completed **SUCCESS**, including synthetic CFG tests and secure original archive cleanup. Its source-provenance histogram is still `CFG_UNSUPPORTED_BOUNDARY=1, CFG_WRITE_REGISTER_INVALID=9`. This is a conservative **tooling/trace-unresolved** result, not a publisher-code defect and not a proof of absent album IDs. It must not be used to mint `CertifiedPublisherSource` or to choose alternate audio. The only direct `OTHER_OBJECT_FIELD` origin was independently `OTHER_OWNER_NOT_SOURCE_BOUND=1`, with no current selected producer.

Thus the real blocker remains: **no independently attested publisher semantic AlbumId/editionId and selected source/queue join**. The previously added strict queue/current proof succeeds as a synthetic JVM contract only when its input is independently certified. It cannot create missing issuer metadata. Preserve strict ORIGINAL fallback and private-export blocker. No BETA109, no acoustic success claim.

## A1-298 verifier repair follow-up

A concrete decoder defect was found in the repository's generic DEX destination helper: `const/4` (11n) packs a destination nibble and an independent literal nibble into the high byte. The generic helper treated that whole byte as a register. This can explain invalid-register CFG outcomes and, in the Track must-alias walk, can leave the true overwritten register un-killed. It is not yet proven that this explains all nine previous invalid callsites because the old output did not retain opcode categories.

The bounded AlbumId/TrackId verifiers now use a local exact destination decoder; Track alias analysis also has a corrected long/double wide-writer set. Synthetic regressions cover const/4 with nonzero literal nibble and a wide array read overwriting the upper half of a Track alias. See [A1-298](A1-298-DEX-REGISTER-DECODER-CONST4-WIDE-ALIAS-REPAIR-20261207.md). New signed audit runs [#47900346451](https://github.com/manufact-test/nomusic/actions/runs/47900346451) and [#47900360967](https://github.com/manufact-test/nomusic/actions/runs/47900360967) were queued for earlier fixes; they were not complete at last inspection and do not include the final wide-alias regression. Do not call the old histogram resolved until the latest branch HEAD has a completed signed run.
