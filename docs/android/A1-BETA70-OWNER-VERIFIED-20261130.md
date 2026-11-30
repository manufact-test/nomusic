# CELIKOM Android A1 — BETA70 NAV90 owner APK verification (30.11.2026)

## Exact source

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Android source commit: `2609d17637dc962eb01b5b049dfdc2d6f284e77d`
- Previous verified owner build: BETA69 NAV89, source `d9593d7f50957eef28f4d14bfaa9ad5e51276e27`
- BETA70 build marker: `A1_BETA70_NAV90_SOURCE_EPOCH_CREATOR_TUPLE_RENDERER_CHAIN_20261130`
- Diagnostic marker: `NAV_V70_SOURCE_EPOCH_CREATOR_TUPLE_RENDERER_CHAIN_READONLY`

## CI acceptance

- Full owner workflow [#46496351405](https://github.com/manufact-test/nomusic/actions/runs/46496351405): **SUCCESS**.
  - JVM job `142122191461`: SUCCESS; includes `BETA70_SOURCE_EPOCH_CREATOR_TUPLE_RENDERER_CHAIN_PASS`.
  - Native Android 13 ARM64/ARMv7 job `142122407012`: SUCCESS.
  - Native verdict: `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`.
- Independent NAV17 / exact renderer JVM workflow [#46496351599](https://github.com/manufact-test/nomusic/actions/runs/46496351599): **SUCCESS**, job `142122194418`.
- Supplemental clone-only differential ARM13 [#46496351698](https://github.com/manufact-test/nomusic/actions/runs/46496351698): SUCCESS; supplemental only, not product acceptance.

Native publisher-first facts:
- Original publisher's 16 splits installed before the clone.
- Original publisher launch accepted and stable for 75 seconds.
- Publisher remained installed after clone start.
- CELIKOM clone stable for 25/25 resumed observations.
- No fatal Metrica suppression; no uncaught exception observed.
- No audio or account test was performed.
- `stage_a=NO_GO`; `stage_b_current_player_album_edition_attested=false`.
- Owner phone was not touched by CI.

## Owner signer and delivery

- Owner signer provenance: `PERSISTENT_OWNER_SIGNER`.
- Signer verified: `true`.
- Installed certificate SHA256 and APK signer SHA256 both:
  `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Install mode: `UPDATE_EXISTING`.
- Fresh install authorization: `false`.
- APK: `CELIKOM-A1-2010-BETA70-NAV90-HONOR50-20261130.apk`.
- Size: **71,663,596 bytes**.
- SHA256: `009a3b50307ed6855cbf5c642440b4084fd18cff7fd0ede5bcff009d269a2b2b`.

Unpublished private draft:
- Release ID: `463857797`.
- Tag: `celikom-a1-owner-46496351405-1`.
- `draft=true`; target `main` is distribution metadata only, not an Android source change.
- [Open private owner-only draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-67d2832579b683a06fce).
- [Download BETA70 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-67d2832579b683a06fce/CELIKOM-A1-2010-BETA70-NAV90-HONOR50-20261130.apk).
- GitHub release asset digest equals the APK SHA256 above.
- The release contains exactly four verified assets: APK, README-RU.txt, BUILD-PROVENANCE.json and SHA256SUMS.txt.

A superseded intermediate draft was also created by run `46496159716` from source `10b25ab5...`. Preserve it, but **do not install it**: it predates the final strict S08 Factory Entry → Child → Return chronology guard. Use only the APK from run `46496351405` / source `2609d176...`.

## What this does — and does not — prove

BETA70 is a READ-ONLY diagnostic build. It adds no separate player and no audio output path. It does not activate PCM/AudioTrack playback, manual sound switching, mid-track replacement or source mutation.

The source packet now has strict tests for:
- Track+Source epoch attribution with GC-aware fail-closed behavior.
- Exact Track+Album+Source Creator tuple.
- Descriptor constructor Track/Album lineage and exact Descriptor identity across Child, Factory Entry, Factory Return and first successful Open.
- Factory Entry → Child → Return chronology.
- Nested Factory/DataSource birth joined to the exact first Open and positive original Read.
- S08 from the existing guarded renderer read with the exact current Track+Album+Source, PeriodID, SLOT_B and original Source.

**Still not proven:** source-first replacement, audio substitution, alternate seek, or the current Track/Album edition on the live Honor 50 session. `SOURCE_FIRST=NOT_CONNECTED`, alternate seek `NOT_VERIFIED`; Stage A remains NO_GO.

## Next Honor 50 test

1. Install the verified APK **over BETA69** with UPDATE_EXISTING. Do not uninstall CELIKOM, clear data or authorize a fresh install.
2. Open CELIKOM and original Yandex Music.
3. Play «Как в 2010», check forward/back seek, Next, and return to the reference track. Continue normal use; no special VPN timing is required.
4. Export one diagnostics TXT from CELIKOM and attach it here. Keep the raw TXT private; never upload it to GitHub.

Preserve all previous APKs and drafts. Do not change main/stable/Windows/OTA/backend/production/archives.
