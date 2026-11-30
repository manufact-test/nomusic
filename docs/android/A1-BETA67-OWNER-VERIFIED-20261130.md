# CELIKOM A1 BETA67 NAV87 — owner diagnostic APK verified, 30 Nov 2026

## Exact code, CI and private delivery
- **Exact Android build/source SHA:** `600eb0d182df7a1226a0111088152f0314b77f4d` on experiment branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Initial read-only Source-expired fix SHA `4351ed12ff1e40b64410df48c4239369961358cd`.
- **Full owner workflow:** [#46431725219](https://github.com/manufact-test/nomusic/actions/runs/46431725219) **completed SUCCESS**, JVM job `141892953819` SUCCESS, native publisher-first ARM13 job `141893111859` SUCCESS. Separate renderer JVM [#46431725158](https://github.com/manufact-test/nomusic/actions/runs/46431725158) SUCCESS. Separate clone differential [#46431725116](https://github.com/manufact-test/nomusic/actions/runs/46431725116) SUCCESS but NOT full product acceptance.
- **Owner signing:** `PERSISTENT_OWNER_SIGNER`, `owner_apk_signer_verified=true`, `owner_apk_install_mode=UPDATE_EXISTING`. Signing cert SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` exactly equals pinned installed BETA66 certificate. Publisher-first side-by-side Android13 no-suppression 75s test SUCCESS.
- **Private owner-only unpublished draft:** release ID `463446896`, tag `celikom-a1-owner-46431725219-1`, `draft=true`, assets four with verified GitHub digests. Nothing published to production.
- **APK:** `CELIKOM-A1-2010-BETA67-EXPIRED-SOURCE-HONOR50-20261130.apk`, 71,655,404 bytes, SHA256 `4a2f99b846387ce82f286fd4a20edc0a4413a987e23fb30cf812ab4a37352e17`. GitHub digest == CI sha256.
- [Exact private owner APK](https://github.com/manufact-test/nomusic/releases/download/untagged-c3e85c202eed1b9d93b8/CELIKOM-A1-2010-BETA67-EXPIRED-SOURCE-HONOR50-20261130.apk); [unpublished owner draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-c3e85c202eed1b9d93b8).

## Next owner action
Install in-place OVER BETA66 on Honor 50 without clearing app data. Enable CELIKOM, play «Как в 2010», seek forward/back, Next and return once. Export ONE private TXT. **Expect original Yandex audio**, not a CELIKOM substitution.

## Data expected
BETA66 had Source-qualified original factory, child, prepare, open and positive read for target session1. At second target setter, previous Source/Album WEAK_LOST, so BETA66 overly conservative `uniqueSourceEpoch` failed to attribute independent live current source events. BETA67 can count the single exact live Source despite GC-cleared previous ref and logs `SOURCE_JOIN_EXPIRED_PRIOR_PROBES`, `SOURCE_JOIN_LIVE_PRIOR_PROBES`, `SOURCE_CREATOR_CHILD_ORDER`. It still refuses multiple LIVE equal Source refs, does not fill missing Album at original child and does not infer a current renderer. New H89–H108 negative controls described in [BETA66 phone evidence](A1-BETA66-PHONE-RESULT-BETA67-EXPIRED-SOURCE-20261130.md).

Strict S01–S08 fail-closed stage logic unchanged. S02 and S08 remain unproven, source-first not connected, alternate seek not verified. No new player/decoder, PCM AudioTrack output, mid-track switch, byte substitution, URL/content capture or account bypass. Preserve all earlier owner APKs/drafts, main/stable/Windows/OTA/production/backend/archives. Owner raw TXT never committed.
