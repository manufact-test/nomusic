# W213 — automatic Yandex compatibility and unified update section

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
- Compare the playback dependency contract with independently hash-pinned
  official 5.129.0. If dependencies are dynamic/unresolved, conservatively
  require equality of all canonical JavaScript. Changed/unprovable behavior is
  never automatically trusted. This does not claim audible proof or the ability
  to automatically repair an arbitrary future Yandex player redesign.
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
