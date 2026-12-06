# CELIKOM Android A1 — BETA90 prepare-position / first-open evidence

Date: 2026-12-06

## Purpose

BETA89 on HONOR 50 reached the exact current Child → Descriptor → Factory → DataSource path, but the first UC2 open was rejected because its byte position was classified as NONZERO. The previous diagnostic only exported the category, not the actual number.

BETA90 now captures the two values needed to understand that mismatch without changing source selection:

- The real second argument of the signed original concrete `MediaPeriod.prepare(Callback, long)`, recorded as `positionUs` in microseconds.
- The real first-open UC2 `uriOffset`, `position`, and `length`.

The prepare position is retained only for the exact original setter generation, Track, Album, Source, and same Period object. A duplicate or ambiguous prepare revokes that position evidence. It is diagnostic-only and cannot authorize ALT.

## New diagnostic events

- `AUDIO_ORIGINAL_PREPARE_POSITION` — retained prepare-position evidence or its fail-closed reason.
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_PREPARE_POSITION` — the prepare position correlated to the exact first-open period.
- `AUDIO_CHROMA120_MODE0_FIRST_OPEN_UC2_RANGE` — the exact first-open UC2 byte-range tuple.

The owner should start `Как в 2010-м` from 0:00, avoid resuming a saved mid-track position, and export the complete TXT even if the original audio remains audible.

## Guards deliberately unchanged

- `wholeStartSpec` still requires `uriOffset == 0`, `position == 0`, and a valid positive or unset length.
- No nonzero publisher byte offset is reused for the distinct CELIKOM MP3.
- The full alternate file must fit the permitted first-open range; no truncation.
- Original and ALT bytes are never mixed in one DataSource.
- `SOURCE_FIRST_BATCH_READ_ONLY` remains enabled.
- #120, HOST0, architecture, and roadmap №204 are unchanged.
- No new signing key is introduced.

This is not proof of audible substitution. It is a bounded diagnostic step to establish whether the publisher requested media time zero while supplying a nonzero byte position, or whether the period itself began at a nonzero time. Only after the actual values are available should the next source/period metadata or SeekMap mapping be selected.

## Preflight CI on the code revision

The position-capture code revision passed:

- Native renderer observer JVM regressions — run `47670120672`.
- Android #170 read-only module compile — run `47670120655`.
- Clone-alone differential ARM13 — run `47670120730`.
- HOST0 publisher-first native ARM13 + persistent existing owner-signer gate — run `47670120716`.

The final owner-only export commit repeats the required gates. The APK is not considered ready until that run completes successfully and creates the private draft release.

## Next decision

Use the owner TXT to compare the exact `positionUs` and UC2 byte range from the same first-open period. If `positionUs == 0` but UC2 `position != 0`, inspect the exact publisher Timeline/Period and extractor SeekMap path before permitting any mapping. If the prepare position is nonzero, keep the current fail-closed behavior until a time-to-ALT-byte mapping is proven.


## Final BETA90 owner-only diagnostic artifact

The final export run completed successfully on source commit `ffc3f7fb98ac2a8d933d464c8879375cead72ac4`.

- Workflow: [47671746822](https://github.com/manufact-test/nomusic/actions/runs/47671746822) — SUCCESS.
- JVM issuer/proxy contract — SUCCESS.
- Native ARM13 publisher-first side-by-side 75-second test — SUCCESS.
- Persistent existing owner signer — verified; install mode is `UPDATE_EXISTING`, and the installed certificate matches the APK signer.
- Private draft release: [CELIKOM A1 BETA90 owner-only trial](https://github.com/manufact-test/nomusic/releases/tag/untagged-6d2403c273a28421af31).
- APK: [CELIKOM-A1-BETA90-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-6d2403c273a28421/CELIKOM-A1-BETA90-HOST0-Y2025-HONOR50-20261206.apk).
- Size: 71,794,668 bytes.
- SHA-256: `f9db91957d0d1543e9154e5b0c0aca2bbe1c3214b70f3e1ee45a03396c48197a`.
- The release is a private draft delivery envelope, not a public release. The APK source is the workflow commit above; the release tag targets `main` only as draft distribution metadata.

The native verdict is explicitly `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. The report also says `host0_task_1_completed=false`, `host0_verified_same_runtime_playback=false`, `stage_b_current_player_album_edition_attested=false`, and `acoustic_product_proven=false`. The owner phone was not touched by CI. This APK is ready for the owner diagnostic trial; audio substitution is NOT proven.

Install it over the currently installed CELIKOM A1/BETA89 without uninstalling or clearing app data. Start `Как в 2010-м` from 0:00 and do not seek or resume from a saved mid-track position. Listen for the alternate audio, but export the complete TXT even if the original track remains audible. The three new position/range events listed above are the required evidence for the next mapping decision.


## Real BETA90 HONOR 50 result (after the preceding export)

BETA90 did **not** produce alternate audio. The attached owner TXT shows:

- Owner grant and `DECISION_ALTERNATE` were admitted.
- First UC2 was `uriOffset=0`, `position=0`, `length=33706`; `AUDIO_EXO_FIRST_OPEN_SPEC_GATE=WHOLE_START`.
- No `DATASOURCE_ARMED`, `AUDIO_OPEN` or `AUDIO_READ`; deferred arm was never entered.
- First-open current-source gate failed with `CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED`; the factory link reason was `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY`.
- The same source-batch probe nevertheless reports S01–S08 `SAME_SELECTION`, exact same Descriptor reference at Child and the unique Factory entry/return, exact nested Factory/DataSource birth/open, exact Album setter bridge and matching Period epoch. The separate Descriptor Builder-return observer alone was not attested.
- The first UC2 finite publisher length is only 33,706 bytes. Even after the source-chain gate is corrected, the old route would reject a larger complete CELIKOM MP3 rather than truncate it.

This corrected the earlier assumption that BETA90 was still failing on a NONZERO first-open byte position: the real BETA90 first-open was at byte zero. The remaining blockers were the missing Builder-return witness despite a direct same-reference Child→Factory chain, and the unrelated finite publisher length.

The next controlled change is documented in [№269](A1-269-BETA91-DIRECT-CHILD-FACTORY-FULL-RESOURCE-TRIAL-20261206.md). №204, #120/HOST0, the owner signer, first-open zero-offset requirement, and all-track read-only behavior remain unchanged.
