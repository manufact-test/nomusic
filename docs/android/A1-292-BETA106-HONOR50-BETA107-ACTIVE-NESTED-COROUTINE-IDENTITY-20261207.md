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
- CI and private owner export: VERIFIED PASS. See the receipt below.
- Release remains private and draft-only. No public publication.

## Next acceptance target

After BETA107 is tested on HONOR 50, inspect whether the exact Mode0 birth now remains pinned after the Child returns. Then continue the existing approved chain toward exact publisher Timeline/Period, current live Renderer/stream, owner-approved source, and audible confirmation. An ALT download, DataSource open, or positive read is not proof of audible replacement.


## VERIFIED BETA107 PRIVATE OWNER APK — 2026-12-07

- Exact source/CI HEAD: `5de6aca7706fe5a1f349d28a1a4f0deb888c011a`.
- Main workflow [#47865653291](https://github.com/manufact-test/nomusic/actions/runs/47865653291), attempt 1: `completed/success`. JVM contract job PASS; native Android 13 ARM gate PASS; approved owner signing and private artifact delivery checked by gate. Separate JVM [#47864618829](https://github.com/manufact-test/nomusic/actions/runs/47864618829) PASS and Android #170 compile [#47864890480](https://github.com/manufact-test/nomusic/actions/runs/47864890480) PASS.
- Verified private unpublished GitHub DRAFT release ID `472590367`, `draft=true`, `published_at=null`: https://github.com/manufact-test/nomusic/releases/tag/untagged-e8b36413bdb4ced11295
- Exact APK asset: https://github.com/manufact-test/nomusic/releases/download/untagged-e8b36413bdb4ced11295/CELIKOM-A1-BETA107-HOST0-Y2025-HONOR50-20261207.apk
- APK size: `71811052` bytes; release asset SHA-256: `0198e7fe6bebfbb180775e9a783eb9229f65cfa39cff3af940216073ee1cc8d8`.
- Four DRAFT assets verified: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt. No public release.
- Install **UPDATE_EXISTING** over BETA106 on HONOR 50: do not uninstall or clear app data. Play the exact target track; send a new *private* diagnostic TXT and listening result. Do not upload phone TXT to GitHub.
- CI/ARM success validates build/run only. **Acoustic replacement remains unproven**; existing safety/admission guards and `SOURCE_FIRST_BATCH_READ_ONLY=true` must remain.
