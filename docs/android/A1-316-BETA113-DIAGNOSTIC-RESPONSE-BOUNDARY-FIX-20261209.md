> **SUPERSEDED FOR CURRENT EXECUTION (2026-12-09):** This report documents the BETA112 diagnostic and BETA113 implementation only. The current owner trial is BETA115; its source commit, verified APK, CI status and pending HONOR 50 diagnostic are recorded in [A1-318](A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md). Do not treat the BETA113/BETA112 APK or their old next-action sections as current.

# A1-316 — BETA112 diagnostic result and BETA113 response-boundary fallback

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA113 source commit: `6e84c9d65e28185cb002741801287ee87c8f84bb`  
Workflow run: `48290950005`

## 1. BETA112 phone diagnostic — exact failure

Input: owner-supplied `CELIKOM-A1-Diagnostics-1796813015895.txt`, 2436 lines.

Observed:
- `AUDIO_FCK_REQUEST;origin=FILE_INFO_API;error=TRACK_ID_RECORDED` — the FileInfo request-side witness ran.
- `AUDIO_FCK_RESPONSE_HOOK;origin=EXPORT_SUMMARY;error=REGISTERED` — constructor hook registration was present.
- `AUDIO_FCK_RESPONSE_OBSERVATIONS;origin=EXPORT_SUMMARY;error=NONE` — no FileInfo response was observed.
- `AUDIO_FCK_FILEINFO_REPLACEMENT;origin=EXPORT_SUMMARY;error=NONE` — no DTO replacement happened.
- `AUDIO_FCK_CIPHER_HOOK;origin=EXPORT_SUMMARY;error=REGISTERED` — Cipher hooks were registered.
- `AUDIO_FCK_CIPHER_MARKER_INIT;origin=EXPORT_SUMMARY;error=NONE`.
- `AUDIO_FCK_CIPHER_PASSTHROUGH;origin=EXPORT_SUMMARY;error=NONE`.
- `AUDIO_FCK_CIPHER_UNSUPPORTED;origin=EXPORT_SUMMARY;error=NONE`.
- Init/transform hooks had calls (6/12), but no marker-key initialization or pass-through was observed.

The owner/grant counters include approved MPEG, signed-audio and valid-range categories. They do not change the failure boundary: without a captured successful FileInfo Response and its DTO, no response rewrite could occur and the Cipher marker route could not start.

**Diagnosis:** BETA112 failed at the Retrofit response-delivery boundary. The constructor hook registered but did not observe the actual response. The Cipher path is not yet diagnosed as broken; it was not reached.

## 2. Competitor comparison

The source-level F_ckCensor behavior documented in A1-310 and the competitor dossier is:
1. Hook the three-argument `retrofit2.Response` constructor.
2. Inspect the raw OkHttp response URL for `file-info`.
3. Extract the TrackId from the request URL.
4. Find the replacement URL for that TrackId.
5. Mutate the already parsed DTO before the Retrofit caller receives the response (URL/codec/key/bitrate).
6. A separate marker-key Cipher path passes replacement MP3 bytes through.

The BETA112 constructor hook matched this high-level response-constructor boundary but the phone diagnostic proves that registration alone was insufficient on the current runtime. The fallback added in BETA113 is an independently authored runtime adaptation; no GPL source, binaries, obfuscated identifiers, magic-key constants or signing material are copied.

## 3. BETA113 implementation

Files:
- `ExitCallsiteWitness.java`
- `FckOkHttpCallContract.java`
- `FckOkHttpCallContractTest.java`
- `a1_metrica_witness_private_parser.py`
- `test_a1_metrica_witness_private_parser.py`
- `test_a1_issuer_proxy_contract.py`
- `device-host0-trial/README-RU.txt`
- Android A1 workflow and owner diagnostic artifact tests.

Changes:
- Kept the original Response constructor hook.
- Added a Retrofit `OkHttpCall.parseResponse` hook selected by exact ABI: one `okhttp3.Response` argument and `retrofit2.Response` return, including inherited declarations.
- Added a `Response.body()` getter hook as a second independent response-consumption boundary.
- Extracted raw URL through `raw.request().url()`, rather than depending only on `toString()`.
- Processed only `file-info` responses; preserved original response fallback when no eligible grant/DTO is available.
- Added diagnostic counters/statuses for parseResponse registration/calls, body getter registration/calls, response observations, FileInfo replacements and Cipher marker/pass-through.
- Added JVM contract regression for parseResponse ABI selection and parser regression for the new event fields.

The request-scoped grant cache, signed-grant checks and marker-key-only Cipher behavior remain as previously implemented. The old Child → Factory → DataSource replacement route remains disabled for this trial.

## 4. Verification

Workflow `48290950005` — **SUCCESS**:
- `jvm-issuer-proxy-contract` — success.
- `actual-2025-own-lspatch2-disposable-native-arm13` — success.
- Android module compile — success.
- Existing owner-signature / uploaded XAPK verification — success.
- Exact pinned 2025 DEX target checks — success.
- Android 13 ARM64 + ARMv7 guest boot — success.
- No-suppression publisher-first 75-second runtime gate — success.
- APK/provenance/SHA256 delivery checks — success.
- Temporary guest and signing material cleanup — success.

Evidence boundary: the run verdict is `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; the log explicitly reports `owner_handset_touched=false` and `acoustic_product_proven=false`. It did not test audible replacement on HONOR 50.

## 5. BETA113 owner APK

Draft release:  
https://github.com/manufact-test/nomusic/releases/tag/untagged-19c8717e0fd45379b326

APK:  
https://github.com/manufact-test/nomusic/releases/download/untagged-19c8717e0fd45379b326/CELIKOM-A1-BETA113-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk

Size: 71,843,820 bytes.  
SHA-256: `fb6e9f892e78c9ba33f2f38afd1379d1404a21df22968727c5ba02d323c47068`.

The draft contains the APK, `README-RU.txt`, `BUILD-PROVENANCE.json`, and `SHA256SUMS.txt`. The previous owner signature is retained. The draft is unpublished.

## 6. Required phone test

Update BETA113 over the same one existing CELIKOM/Yandex Music test installation on HONOR 50 using `UPDATE_EXISTING`. Do not uninstall, clear data, sign out, reauthorize, or install a second copy.

Play `Как в 2010-м` from the beginning and listen for 20–30 seconds. If the alternate CELIKOM audio is not audible, export one TXT diagnostic from that same installation and send it directly to the chat.

Only phone playback can prove the audible result. CI, hook registration, response observation or DTO mutation alone are not audio proof.
