# Extension 0.4.105 — early preparation relay, without new delays

17 December 2026. Owner authorized fixing the remaining startup handoff and
explicitly rejected adding longer/artificial startup delays. Extension only;
no Android/Windows/server/auth/configuration/customer/Store changes.

## Evidence and narrow cause

Private export `Вставленный текст(20261217-083144).txt`, extension 0.4.104,
ends enabled/REPLACEMENT_ACTIVE without current access/replacement errors or
recorded API failures. Many starts retain the original guard until activation.
The last start of 125724528 still exposes original before replacement:

- 08:31:31.103 UTC: authorized preparation starts during native seeking/readiness 1,
  before native admission. Asset is known and replacement loading begins.
- 08:31:31.132: MAIN admits the native intro; its guard is present later.
- 08:31:31.541: generic intro timeout releases original, although replacement
  is already preparing. At 31.765 replacement finally activates.

The preparing GUARD_ENGAGE was previously attempted only once after resolve.
If resolve preceded native admission, that attempt was skipped and never relayed
when the admission appeared. MAIN therefore lacked positive preparation state
and used the unresolved 400-ms fallback. This is separate from the stale
fresh-resource deadline corrected in 0.4.104. Do not mask ordinary track changes
by weakening track/source ownership checks.

The first 38436680 activation also shows a small decoder seek after activation.
A held paused beginning at 0.1 seconds was excluded from pre-guard intro alignment;
the first synchronization could reposition the newly audible decoder instead.

## Correction

- Relay an already validated positive preparation when the native admission
  appears. Share an in-flight local bridge request and deduplicate by admission
  token; repeated snapshots cannot repeatedly reserve it. Activation waits for
  that same local relay rather than racing a second request. No second resolve,
  media download, POST or new network authority is introduced.
- Preserve obsolete token scoping on late replies and Stop/Original/denial.
  Disposed or superseded operations cannot acquire a guard for another song.
- Include paused positions 0–0.25 seconds in existing pre-guard intro alignment.
  Position/decode replacement while muted, then start with the native timeline;
  avoid a small corrective seek after sound begins.

**No new timer, sleep, delay constant, timeout increase or buffering threshold
change.** MAIN, decoder and synchronizer implementation files are unchanged from
0.4.104; existing bounded intro/fail-open rules still apply. Physical download/
decoding may take time; this release does not promise zero startup latency on
an arbitrarily slow route. The aim is prompt readiness-driven handoff without
briefly playing original and then switching recordings.

## Validation / delivery

567 extension tests PASS, build/manifest/security PASS locally. Three targeted
regressions fail on 0.4.104 and pass here. The packaged MAIN/isolated integration
reproduces preparation before native admission, verifies original stays held
past the unresolved fallback only under confirmed preparation, and checks
replacement is positioned before playback. Stop/Original/denial, rapid skips,
old deadlines and stream recovery remain covered. Private release identity and
trusted HTTPS receipt follow below. Actual owner listening remains pending.

## Verified private owner delivery

- Exact source `233c9611f95055417536daa4eb3d8b6d404e6f8e`.
- Floki build `50012472505`, job `154165267354`: SUCCESS; 567 tests,
  build/manifest/security, checksum/origin/private spool and actual Chromium
  decoded-media regression passed. No Chrome/runner repair was made.
- Three selected regressions fail on 0.4.104; all pass in this candidate.
- Independent trusted private-spool verification `50012697381`, job
  `154166034621`: SUCCESS before owner approval.
- Owner-channel approval `010edc691e0884371496149083bc075a87a19861`.
- Trusted delivery `50012928637`, job `154166807484`: SUCCESS.
  Receipt `owner-only / https_verified=true`; versioned/latest anonymous 401
  and authorized 200 downloads verified with full bytes/SHA256. Independent
  Work request also observed versioned anonymous 401.
- Receipt time: 17 December 2026 08:43:52 UTC / 11:43:52 Moscow.
- ZIP 2,516,785 bytes; SHA256
  `ec81d9084506e4f128aafb3168efe55ca730b1e11b0d7c79ade6edce1c9b0163`.
- Owner download:
  https://celikom.com/downloads/extension/celikom-extension-0.4.105.zip
- Private owner candidate only; `public_stable` remains null. No customer/Store
  submission. Actual owner listening on the reported Yandex/VPN route is pending.
- Replace files in the existing unpacked-extension folder, reload extension
  and Yandex tab once; preserve the installation/local session.

## Owner checkpoint — keep 0.4.105, 17 December 2026

Owner supplied `Вставленный текст(20261217-090241).txt` and reported that playback
now seems good and can probably stay as it is. Reviewed the private scratch copy;
no raw export is committed. This is a limited positive owner listening report,
not an unconditional long-duration/VPN acceptance or customer/Store approval.

Current document: 0.4.105 enabled/REPLACEMENT_ACTIVE, no startup/replacement/access
suspension or recorded API failures. Three activations: 132465315 → 125724528 →
132465315, preparation 780/610/613 ms. Available pre-activation timeline/context
samples show no running unguarded original during any of those starts. Decoder
positioning occurs while muted/paused before playing. Four explicit user seeks
to 59, 128, 29 and 76 seconds each produce one recorded seek correction, without
the earlier extra completion seek or a permanent recovery block. The two
guard-lost releases accompany the actual changes to the other track; they do not
establish a crash. Current decoder is ready, playing and fully buffered.

**Stop point:** keep existing owner package 0.4.105 and observe ordinary listening.
No runtime edits, timer adjustments, new build or promotion are warranted by this
snapshot. Resume changes only for a new concrete owner request/evidence. Preserve
the private delivery/public_stable=null boundary; no publication is implied.
