# CELIKOM A1 BETA64 NAV84 — verified private owner diagnostic build (2026-11-30)

## Inputs and reason for the new build
- BETA63 phone TXT `CELIKOM-A1-Diagnostics-1796038597832.txt` was analyzed locally; private SHA256 `c59b071cf2c7fb8f91d57cca00a64b99ddd0c53f11c224f82c24911d57d188be`, 176158 bytes. It was **not uploaded to GitHub**.
- Exact target ID `132465315` returned THREE successful setter epochs sharing one Track reference in the observer; `AMBIGUOUS_EPOCH` correctly blocked attribution of constructor details to a particular epoch. SOURCE_FIRST still NOT_CONNECTED, S02/S08 MISSING and SEEK NOT_VERIFIED. See [BETA63 finding](A1-BETA63-PHONE-EPOCH-REUSE-20261130.md).
- BETA64 code adds a reference reuse census over independent attested target setter epochs (`TARGET_TRACK_REF_REUSE`, `TARGET_SOURCE_REF_REUSE`, `TARGET_ALBUM_REF_REUSE`) and a bounded read-only last-six scoped original child/descriptor snapshot, explicitly named `UNATTRIBUTED_SCOPED_CHILD`. No new player, audio hooks, source swap, admission, decoder or seek change; existing fail-closed stage logic is untouched.

## Verified CI and private delivery
- **Exact Android build/source SHA:** `e1948b4fda6b4a77bbc759ac8beafcc944c161ca`. Earlier candidate `0360cf7` had a local variable collision; `765c815` fixed it; `6825528` aligned one-vs-few counter. This final source was rechecked.
- [GitHub Actions owner run #46411887671](https://github.com/manufact-test/nomusic/actions/runs/46411887671): **completed SUCCESS**, JVM contract SUCCESS, native ARM13 job `141824812971` SUCCESS. Unmodified publisher first, original and CELIKOM co-installed; tested 75-second clone main process. NAV17 separate observer gate passed on same code before owner export.
- Persistent owner signer `PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`, mode `UPDATE_EXISTING`. Signing certificate fingerprint `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` matches pinned installed certificate.
- Private **unpublished** draft release ID `463305301`, tag `celikom-a1-owner-46411887671-1`, target `main` for *distribution metadata only*; four uploaded assets and their digests accepted. Do **not** publish or treat it as source branch.
- Verified owner APK name `CELIKOM-A1-2010-BETA64-AMBIGUOUS-EPOCH-SCOPED-CHILD-HONOR50-20261130.apk`, size **71,655,404 bytes**, SHA256 `fe0df2514795809bbf9487616787cf7e7bf0f05d634eb7c4fa30ab11b0a26f8e` (CI exported artifact and GitHub asset digest agree).
- [Exact private owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-56fd50932d516e88e2b3/CELIKOM-A1-2010-BETA64-AMBIGUOUS-EPOCH-SCOPED-CHILD-HONOR50-20261130.apk); [draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-56fd50932d516e88e2b3).

## Next owner action
Install in-place over BETA63 on Honor 50, **do not remove app or clear data**, launch CELIKOM and play «Как в 2010» (Татем, Ямыч Восточный Округ), seek forward/back, Next and return once, export one TXT. Expect original music, not our substitution: alternate audio and native seek replacement are not proven. Inspect `TARGET_*_REF_REUSE` and `UNATTRIBUTED_SCOPED_CHILD` from the exact BETA64 TXT, then decide the next source-first experiment. Do not assign independent scoped data to an epoch or promote S02/S08. Preserve previous BETA56–63 APKs/drafts, Windows/main/stable/OTA/backend/archives.
