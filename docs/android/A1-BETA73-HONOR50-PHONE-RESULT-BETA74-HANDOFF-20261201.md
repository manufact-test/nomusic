# CELIKOM Android A1 — BETA73 Honor 50 result / BETA74 NAV94 handoff

## BETA73 phone diagnostic

One target session for “Как в 2010” was captured. S01 and S03–S07 were observed; S02 Descriptor and S08 Renderer were absent. The Child/Setter Album bridge was missing. Child input Album was only a wrapper token, and the Source child link Album was unavailable. The Setter Album reference was live and joined to one exact successful source epoch, but the Album relation was not attested.

The key observation is `CHILD_MEDIAITEM=DERIVED_CHILD_ITEM`: the original Source anchor and the Child callback did not carry the same MediaItem object. The BETA73 bridge compared them as if they had to be reference-identical. Its positive JVM fixtures used a single shared MediaItem object and therefore missed this real case.

The session did not prove SOURCE_FIRST or audio replacement. `SOURCE_FIRST=NOT_CONNECTED`; the owner PCM trial remained IDLE with no output writes. S02/S08 were not promoted.

## BETA74 NAV94 fix

- The active original Child coroutine now weakly pins the exact derived Child MediaItem, Wrapper and Descriptor.
- Both direct Child Descriptor binding and the fallback selected-Setter path record that same identity tuple.
- The Album bridge validates the exact Child tuple against the active coroutine, while retaining a separate live unique Source anchor and exact owner/configuration checks.
- A different Child MediaItem is rejected with `CHILD_MEDIAITEM_IDENTITY_MISMATCH`; bridge early exits now return explicit read-only reason codes.
- The real Album remains sourced only from the exact successful Player Setter tuple, joined to one successful target Track+Source epoch.
- No audio path, PCM, AudioTrack, separate player, grants, prepare/decode, or playback routing was added. S02/S08 remain fail-closed.

Tests cover direct and fallback paths with distinct parent and Child MediaItem objects, and explicitly reject a wrong Child reference.

## CI and delivery

- Source fix: `6dca9c84c72770d5dda45ddac0d3e46f77fed973`
- Direct/fallback derived-child tests: `0aad99ec47c746638f0d8d8dbdbd2b3f80032133`
- Static guard test: `d220e98163fbeff2ce8fabd79797efde8d4f1e25`
- Full pre-export CI: [#46613527809](https://github.com/manufact-test/nomusic/actions/runs/46613527809) — JVM PASS, native Android 13 ARM13 PASS, verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`. Publisher stable 75s, clone 25/25 stable, no fatal Metrica suppression. Owner phone untouched.

The private owner-only BETA74 draft is ready: [release 464547390](https://github.com/manufact-test/nomusic/releases/tag/untagged-f2992942a72da569422b). APK [CELIKOM-A1-2010-BETA74-NAV94-HONOR50-20261201.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-f2992942a72da569422b/CELIKOM-A1-2010-BETA74-NAV94-HONOR50-20261201.apk), 71,667,692 bytes, SHA256 `e4ba176e4aa5efcfd28a8d24be7a918b816beb273a1e749448fac5238caefa7f`. Persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` matches the installed Honor 50 certificate. Install mode is UPDATE_EXISTING only; fresh install is not authorized. Export workflow [#46616813744](https://github.com/manufact-test/nomusic/actions/runs/46616813744) completed SUCCESS.

Preserve BETA72 draft `464042823` and BETA73 draft `464465520`. Do not publish. No source merge to main.

## Next Honor 50 action

Install BETA74 using UPDATE_EXISTING over BETA73 only. Do not uninstall or clear app data. Play “Как в 2010” for about 20 seconds, expect original Yandex playback, export one private diagnostic TXT, and inspect `SESSION_1_SOURCE_CHILD_SETTER_ALBUM_BRIDGE` plus `AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE`. Do not promote S02/S08 without independent evidence.
