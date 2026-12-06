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
