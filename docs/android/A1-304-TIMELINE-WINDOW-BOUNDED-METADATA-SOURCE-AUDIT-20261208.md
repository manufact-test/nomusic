# A1-304 — exact current Timeline Window bounded metadata-source audit

Date: 2026-12-08. Repository: \`manufact-test/nomusic\`.
Branch: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`.
Code HEAD at audit handoff: \`e3f131cf5d5a63169db8ddcb1ab2d28cea8f1730\`.
This is a direct continuation of A1-303 under the mandatory A1-299 competitor-led defect protocol. No product architecture or playback code was changed.

## 1. Why this bounded pass exists

A1-303 closed the ChromaSync comparison for the missing publisher-semantic receipt: ChromaSync has the queue/file-selection role, but \`NO_EQUIVALENT_FOUND\` for a Yandex publisher-certified AlbumId/editionId/original-duration receipt. It also recorded bounded negative evidence for the known Track/Album duration roles, exact request context and FileInfo/DownloadInfo DTOs.

The next narrow, already evidenced boundary was the original player's current Timeline Window. The live observer already resolves the current PeriodID → Timeline Period → Window → MediaItem. This audit asks only whether the exact signed Window object/population path exposes explicit publisher identity or duration metadata that can be joined to that same current source. It is not a general DEX scan.

## 2. Added private audit

Files:
- \`android/native-yandex-hooklab/ci/a1_private_timeline_window_metadata_source.py\`
- \`android/native-yandex-hooklab/ci/test_a1_private_timeline_window_metadata_source.py\`
- \`.github/workflows/android-a1-timeline-window-metadata-audit.yml\`

Exact target:
- Timeline owner: \`Tva\`
- Window object: \`Tva$d\`
- Exact Window population method: \`Tva.final(int, Tva$d, long): Tva$d\`

The audit is bounded to:
- the exact Window class and its direct superclass;
- Window's declared fields and at most one hop into its directly held object types;
- explicit signed serialization annotations and explicitly named semantic fields;
- exact allowlisted direct getters for AlbumId, editionId, TrackId and duration;
- literal Bundle keys for those semantics, read/write only;
- direct field writes in the exact Window population method and its direct Window helper methods;
- direct Track/Album model-call edges from those exact methods.

It does not recursively traverse arbitrary object graphs, infer semantics from numeric types, or treat a Window/MediaItem field as a publisher certificate by itself. The sanitized output contains counts/categories/verdict only; raw obfuscated names, values, identifiers, URLs, media and APK bytes are not exported. The exact already-pinned publisher-signed original XAPK is downloaded only into ephemeral CI storage, checked by its existing size/SHA-256 and 16-split signer gate, then removed.

## 3. Audit corrections before signed execution

Two narrow corrections were made before relying on the result:

1. The initial combined exact-target-count error hid which target was duplicated/missing. The guard now reports signed DEX count, Window class-definition count and exact population-method count separately.
2. Review found that the first getter filter admitted numeric duration types but accidentally excluded String-returning AlbumId/editionId/TrackId getters, despite those names being allowlisted. The filter now accepts the existing publisher ID types plus the explicit duration types. A regression test asserts that String identity and numeric duration return types are accepted while boolean is rejected.

Synthetic scope tests passed in the dedicated workflow before it reached publisher-input download.

## 4. CI status at handoff

Dedicated workflow: [#48044985634](https://github.com/manufact-test/nomusic/actions/runs/48044985634), code/workflow HEAD \`e3f131cf5d5a63169db8ddcb1ab2d28cea8f1730\`.

At the time this document was written:
- checkout and Python setup: SUCCESS;
- scanner compile and all five synthetic contract tests: SUCCESS;
- publisher signature tools installation: IN PROGRESS;
- private signed-XAPK download/verification and actual Timeline Window scan: NOT YET RUN.

Earlier dedicated run [#48044877661](https://github.com/manufact-test/nomusic/actions/runs/48044877661) failed before the signed scan because the workflow token expression had an accidental literal backslash, producing HTTP 401. The workflow was corrected to use the real \`\${{ github.token }}\` expression and least-privilege \`contents: read\`; #48044985634 is the corrected run. Do not treat the earlier 401 as a source-audit result.

Separate older issuer CFG workflow [#48044689635](https://github.com/manufact-test/nomusic/actions/runs/48044689635) failed in its pre-existing synthetic AlbumId CFG regression at \`test_a1_albumid_cfg_formal_provenance.py:118\` (\`direct_diag["origin_categories"]\` assertion). That failure is unrelated to the new isolated Timeline Window audit. Keep the two workflows/results distinct; do not claim the broader issuer CFG gate is green.

## 5. Product state — unchanged

This is source research only:
- no APK or runtime playback code changed;
- no owner handset test was run;
- no BETA109 was created or exported;
- \`SOURCE_FIRST_BATCH_READ_ONLY=true\` remains unchanged;
- the valid publisher receipt producer is still missing until independently proven;
- no actual sealed owner MP3, selected DataSource bytes, original Renderer consumption or audible replacement has been demonstrated.

Last owner-device fact remains BETA108 / HONOR 50 audible FAIL: original track played, \`SOURCE_FIRST=NOT_CONNECTED\`, \`S08_RENDERER=MISSING\`. Do not ask for another listening test yet.

## 6. Next action

1. First inspect the final result of [#48044985634](https://github.com/manufact-test/nomusic/actions/runs/48044985634), especially the exact sanitized \`A1_PRIVATE_TIMELINE_WINDOW_METADATA\` output.
2. If the Window path exposes explicit semantic candidates, make only the next exact source-join check: establish whether the same publisher-origin value belongs to the exact original Track/Album/Source/setter generation and the current Period/Window. A candidate is not a receipt.
3. If the bounded Window path has no explicit semantic AlbumId/editionId/duration source, close this exact Window scope as a bounded negative result and continue only if a concrete, already-evidenced original publisher API/callsite remains. No general DEX census, no title/URI/grant/queue inference, no repeated ChromaSync sweep.
4. Keep A1-299's one-or-two-attempt competitor-led rule for any new systemic defect. The ChromaSync publisher-receipt comparison is already closed as \`NO_EQUIVALENT_FOUND\`.

## 7. Required invariants

- One original Yandex #120/HOST0 player and the existing class-backed Child → Factory → DataSource path.
- Preserve owner signer and \`UPDATE_EXISTING\`.
- Keep \`SOURCE_FIRST_BATCH_READ_ONLY=true\` until the real publisher receipt, sealed current-selection file and selected original Renderer chain are proven.
- No second player/decoder, PCM/AudioTrack, auth/DRM/signature/Play Protect bypass, uninstall or data wipe.
- No BETA109, owner APK, listening request or public release until the complete live chain is proven.
- Do not touch Windows, \`main\`, backend, payment or Chrome Store.

**Current verdict at handoff:** Timeline Window audit code and synthetic tests are committed; corrected signed CI run #48044985634 is pending. Product remains NO-GO / ORIGINAL fallback.
