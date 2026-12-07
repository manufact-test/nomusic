# A1-292 — BETA106 HONOR 50 failure → BETA107 active nested coroutine identity

Date: 2026-12-07  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## BETA106 diagnostic result

Owner report: **не работает**.

The diagnostic contains a useful exact sequence:

- At line 746, `AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE=EXACT_SUCCESSFUL_SETTER_ALBUM`.
- After the original Child returns, Mode0 birth reports `MODE0_BIRTH_MEDIAITEM_NOT_PINNED` and `CHILD_MEDIAITEM_IDENTITY_MISSING` (lines 757–758).
- The ALT DataSource had open/read activity, but the live Renderer did not prove that it consumed that source. `SOURCE_FIRST` remained disconnected; acoustic replacement was not proven.

The pre-return success followed by post-return identity loss is consistent with the check looking only at the top coroutine frame while a nested same-source resume frame is active. BETA106 retained weak child tuples per coroutine, but `hasExactOriginalChildMediaItem` inspected only the top frame.

## BETA107 change

The lookup now searches every currently active nested coroutine resume frame, while preserving these gates:

1. The top frame must exist, be valid, and carry the exact same source. A null or foreign top frame masks outer frames.
2. The exact weak tuple must match by Java identity: MediaItem + wrapper + descriptor + source.
3. Exactly one active tuple is accepted. Duplicate active captures and cross-source/wrapper/descriptor conflicts are rejected.
4. Re-entrant pushes of the same coroutine object are counted once.
5. No new hooks were added. No changes to #120/HOST0, source admission, issuer grants, queue/edition, DataSource routing, codec, PCM or AudioTrack. `SOURCE_FIRST_BATCH_READ_ONLY=true` remains.

JVM regressions cover both a unique outer-frame tuple visible under a nested same-source frame and duplicate active captures remaining rejected.

## Build and owner test

- Source marker: `NAV_V107_Y2025_CHILD_IDENTITY_ACTIVE_NESTED_COROUTINE_READONLY`.
- Private APK name: `CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk`.
- Install over BETA106 with `UPDATE_EXISTING`; do not uninstall or clear app data.
- CI and private owner export status: pending at source commit time.
- Release remains private and draft-only. No public publication.

## Next acceptance target

After BETA107 is tested on HONOR 50, inspect whether the exact Mode0 birth now remains pinned after the Child returns. Then continue the existing approved chain toward exact publisher Timeline/Period, current live Renderer/stream, owner-approved source, and audible confirmation. An ALT download, DataSource open, or positive read is not proof of audible replacement.
