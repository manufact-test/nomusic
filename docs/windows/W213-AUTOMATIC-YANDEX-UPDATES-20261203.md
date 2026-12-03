# W213 — automatic Yandex compatibility and unified update section

## Final signed owner candidate — ready for owner testing

- Fresh signed owner run: **47148298539 — SUCCESS**; source
  `8a637aed348c5f6e4a1819d8296ab4c1672bdf56` (main at build time).
- Version **0.24.87 / sequence 34**. No prior owner artifact reused. Build,
  signing and packaging ran fresh; production promotion/publication jobs skipped.
- Installer: `CELIKOM-Windows-0.24.87.exe`, **85187947 bytes**.
- Installer SHA-256: `3eabc4f38f5d4691bdd935d3cc53c6de8635106ae7a1d71c42158823ab27a763`.
- Transfer artifact: **15747128045**; outer artifact SHA-256
  `3db9bd4327f3d9eec2c2914b1648b95f2cdebbb93a44b6023f856b5fe436cf5b`.
- Inner transfer ZIP SHA-256: `0ec90bbe6fe1d7c5ddc49d9d204b789261daa8bf82fd0d7d58a8b7399afb2089`.
- Stable artifact: **15747188055**. Actual artifact expiry:
  transfer 2026-12-17T16:17:11Z; stable 2026-12-17T16:17:15Z.
- Signed manifest expiry: `2026-12-10T16:15:19.927Z`.
- Independently downloaded final transfer and checked exact six-file layout,
  both P-256 manifest/latest signatures, immutable/latest byte identity, pinned
  public-key fingerprint, signed package size/hash and installer PE metadata.
  FileVersion=0.24.87.0, ProductVersion=0.24.87, Company/Product=CELIKOM.
- Production pin SHA-256: `46b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95`.
- Manifest SHA-256: `4c4bdeaa989133e161627554b9f02b549d8c6dbd3a9d527f0bba0a97bc1bc4b8`.
- All required CI on the FINAL source passed: **47148298597** general CI;
  **47148298650** Windows integration (both Windows and Linux package jobs);
  **47148298537** Windows x64; **47148298599** exact Yandex 5.129/W188.
- Candidate catalog growth regression is fixed; full W24 suite accepts the
  eighth verified build while preserving immutable historic pins.
- Automatic Yandex 5.130.1 publication already passed in **47146414400**;
  public client feed contains exact version 5.130.1.r22391770 and hashes.
- GitHub workflow state checked ACTIVE with the configured five-minute cron.
  A fresh scheduled invocation at that cadence has not independently been
  observed during this session; GitHub scheduling remains best effort. The
  end-to-end live automatic pipeline was observed on its push trigger.
- CELIKOM customer-stable stays **0.24.86 / sequence 33**. Owner acceptance and
  real audible replacement on the owner's updated Yandex remain PENDING.
- Owner checks: ordinary manual upgrade over 0.24.86; two nested accordions;
  Yandex has only statuses, no action buttons; Start and actual music on 5.130.1;
  export diagnostics. W212 real download/resume/safe-install acceptance is still
  distinct from manual installation and CI; do not mark it proven by this EXE.


Date: 2026-12-03. Owner authorized implementation and a fresh owner-only Windows
0.24.87 / sequence 34 installer, including W212. Customer stable must remain
0.24.86 / sequence 33 until real owner acceptance and protected promotion.

## User interface

The existing «Обновление» section now contains two matching nested accordions:
«CELIKOM» retains its W212 check/download/retry/safe-install controls;
«Яндекс Музыка» contains informational status and stage progress only.
There is no Yandex check/download/retry button and no approval request.
The ordinary unsupported-build message directs the user to this section.

Yandex states come from a bounded informational JSON feed on the dedicated
`windows-yandex-status` branch, not from assumptions or a cosmetic timer.
Display distinguishes discovery, downloading the official vendor package into
an isolated checking environment, checking, publication, receiving a catalog pin,
ready/connected, worker delay and network failure. No invented ETA or percentage.
A stale worker timestamp is reported as a delay after 15 minutes. A different
installed version cannot inherit progress. An informational `ready` response
cannot authorize installation: exact trusted catalog pins remain authoritative.

## Automatic processing

- Scheduled discovery: every five minutes (GitHub cron is best effort, not a
  guaranteed wall-clock deadline). Workflow also starts on relevant main pushes.
- Client catalog/status refresh: five-minute cadence, checked by the existing
  background pulse; no dependence on opening the accordion. Requests, including
  body reads, have bounded timeouts. Existing supported pins survive outages.
- New builds are downloaded only from the official Yandex origin, signatures,
  publisher, exact EXE/ASAR version and hashes are checked.
- Native image staging, actual install/module identity/exact restore run in a
  temporary sandbox. Proposed candidate pins are injected only into the test
  harness through an internal API; product code has no environment trust bypass.
- Compare the actual vendor hook API with independently hash-pinned official
  5.129.0: module 7123 export VE, real state getter/reloadEntity, high-level
  getFileInfo/getFileInfoBatchRequest/getMediaSource. Normalize minifier binding
  names while retaining public property names, operators, control flow, literals
  and exact import-module witnesses. An unrelated UI change is not a rejection.
- Run the unchanged CELIKOM live-provider hook against real extracted vendor
  method descriptors and the real bounded state getter in a VM. Verify actual
  single/batch ID adaptation, discovery and descriptor restoration. No account,
  installer, vendor constructor or network is executed by this method smoke.
- The full JavaScript/dependency fingerprint is retained as additional evidence,
  not as an all-or-nothing approval gate. Requiring equality of the whole app
  incorrectly rejects harmless vendor minifier/UI changes.
- These are technical compatibility tests, not audible proof. An arbitrary
  future player redesign is never claimed automatically repaired.
- On passing all gates, append the exact pin automatically. No human release
  approval and no waiting developer checklist. No old pins removed/replaced.
- The catalog commit is a child of the exact source tested. A concurrent main
  change rejects publication rather than approving a different module build.
- On failure publish an explicit reason and retry state. Progress publication
  uses a separate branch; periodic status writes do not pollute main or trigger
  CELIKOM signed builds. Only small verification reports are archived.

## Initial observations and validation

- Initial code commit: 29bcc657e5bfda12b331bdfc4c5234a632795df9.
- First live discovery run 47141544131 found official Yandex **5.130.1**.
- Its official package signature/native image/install/restore checks passed;
  the first new JS comparison parser failed on ES module syntax. This was an
  implementation failure, not proof of actual incompatibility. Subsequent
  parser fixes are being validated against the real approved 5.129.0 ASAR.
- Windows integration 47141544268: all Windows and Linux package steps passed.
- Windows x64 47141544331: success.
- W188 47141544365: existing signature/image/restore/audit steps passed; the new
  self-comparison step exposed the same parser issue and requires a fresh run.
- Final code CI, current vendor result, signed installer provenance and owner
  acceptance must be recorded before claiming completion.

## Scope

Audio renderer/decoder, native source mapping, queue, prefetch, Next/Seek,
W210/W211 and backend authorization are unchanged. W212 safe install remains
in force: no forced Yandex close/restart, no production installer promotion.
The auto compatibility feed and CELIKOM customer-stable feed are separate.

## Final gate implementation

- API-normalized vendor hook contract for both official 5.129.0 and 5.130.1:
  `fc5e1b4b73992a64e012b7d0b4676e3cebbac3dd75c79770c671fe9f67fd4992`.
- Both real archives passed the unchanged product-hook method smoke locally.
- Official 5.130.1 is `5.130.1.r22391770`; signed original EXE hash is
  `a37c87759c18c923bf6a85876e510da4906f2fb6f5384667ec861e509ce8b5b0`.
- Initial whole-JavaScript comparison rejection is superseded by the explicit
  hook API check. It was not evidence that 5.130.1 playback was broken.
- 15 focused gate/publication tests pass locally, including rejecting changed
  imports/entity fields/getters, ambiguous contracts, malformed archives,
  changed candidate hashes, stale source publication and immutable-pin conflicts.
- Publication tests use file URLs for Windows child-process mock imports.
- Source implementation: ae68ed3511cab55478aa761117e32b1fc5478a67.
- Windows test-loader follow-up: 019d67622b85936255594549c0aa3795b8ff8db8.
- Live automatic publication, final owner build and real owner audio test are
  still pending at this checkpoint; append observed results below.

## Live automatic publication — verified

- Run 47146414400 completed SUCCESS from source
  019d67622b85936255594549c0aa3795b8ff8db8, without manual approval.
- It passed all 54 gate/product regression tests, signed vendor/reference checks,
  native install/restore, real extracted hook contract/method smoke, 592 Companion
  contracts and GUI compilation, then published the exact pin automatically.
- Catalog commit: 33e3650da699c20bcc97516a777b335cbdd3253a.
- Public raw v2 client feed independently returned the exact 5.130.1.r22391770
  EXE/ASAR hashes; status branch reports `ready`. No old pin was removed.
- Yandex EXE SHA-256:
  a37c87759c18c923bf6a85876e510da4906f2fb6f5384667ec861e509ce8b5b0.
- Yandex ASAR SHA-256:
  5d8d31ef89d05be0b3c05eb48c435c867db517a47988448b1632527882e3dade.
- Existing 0.24.86 clients can receive this catalog too (their old refresh
  interval remains up to 15 minutes). New 0.24.87 clients check every 5 minutes.
- Verified W213 source CI: Windows integration 47145996633, Windows x64
  47145996699, W188 47145997128; all SUCCESS. General CI / Windows integration
  on test-loader follow-up: 47146414233 / 47146414471; both SUCCESS.
- CELIKOM public stable verified unchanged at 0.24.86 / sequence 33.
- A cosmetic status refinement says «Модуль установлен», not a claim of live
  audio connection based solely on installed native files.
- The release-preparation commit reserializes the unchanged owner identity
  0.24.87/34 to request a NEW push-triggered owner-only signing build. It does
  not reuse or publish the old artifact. Final artifact provenance follows.

## Final catalog growth regression check

The owner build request on 8848da4452a11e9bd73780e5a6ac387c71238660 exposed an old
W24 test requiring exactly seven catalog entries. Automatic publication correctly
added the eighth entry; the product parser accepts it, but that test rejected it.
The final test fix accepts the bounded append-only catalog while retaining exact
immutable historic pin assertions. Candidate runs now exercise the proposed feed
through the ENTIRE parser test suite before publication, not just the final real
vendor sandbox. No runtime/native/audio behavior changes. A new owner-build
request uses the same planned 0.24.87/34 identity to include this final checkpoint.
Do not deliver the intermediate 47147482357 artifact; deliver the fresh final run.
