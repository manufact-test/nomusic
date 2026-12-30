# Extension 0.4.102 — owner-authorized recovery and retained evidence

16 December 2026. The owner explicitly authorized all three extension changes and
an owner-only replacement package. This supersedes the earlier 14 December pause.
The current report concerns turning CELIKOM on and switching songs, or audible
underruns during ordinary playback; do not describe it as a pause-only defect.

## Evidence and limits

Read `CELIKOM-EXTENSION-101-AUDIO-STALL-AUDIT-20261216.md`,
`CELIKOM-SHARED-BACKEND-CHANGE-AUDIT-20261216.md` and
`CELIKOM-EXTERNAL-AUDIO-AND-METADATA-AUDIT-20261216.md` for owner exports, the
shared-infrastructure timeline and external transfer checks. The reason that
latency changed on the owner's route that evening remains unproven. The Nginx
package update is a candidate, not an established regression. Android metadata
formatting retries are Android client code. No rollback or server tuning here.

The 0.4.101 exports show successful numeric-ID resolution, first-range buffering
of about 1.59 seconds and later audio underruns/catch-up seeks. They do not prove
a process crash. Separately, source review found two permanent recovery holes:
a pending worker liveness message could suppress all subsequent verification,
and a timed-out bridge snapshot request could leave a track blocked indefinitely.

## Changes

1. Device-local playback journal survives page loss and worker/browser restart.
   Keep 96 recent checkpoints and a separate 24 interruption checkpoints for at
   most seven days. Record document UUID/tab, numeric track ID, lifecycle/state,
   safe reason enums, media clocks/readiness and range/partial-byte progress.
   Worker pulses and a missing controller are recorded independently of page
   diagnostics. Export it as `playbackJournal` only through existing privileged
   full diagnostics, even if the current controller is absent. Ordinary UI and
   support status omit it. No URL, title/artist, token, server body, raw exception
   or audio is persisted; unknown reasons become `other`. Storage failures do
   not block playback, Stop or fail-open. A hard context death can only retain
   checkpoints delivered before that death, not a guaranteed final crash cause.
2. Worker verification has a 2.5-second bound. Timed-out late replies grant no
   heartbeat; verified replies reconnect the existing bridge. MAIN's safety
   lease is unchanged. Bridge-request timeouts enter the bounded retry path.
   A failed current connection can request a throttled recheck during playback
   and on song change, without opening the popup or pressing Start. Retry hints
   do not repeatedly cancel an in-flight entitlement check. Stop, manual Original,
   real denial/logout, signed expiry and exact song/media binding remain intact.
3. MSE activation waits for at least four seconds of contiguous audio ahead of
   the projected master position, or the remaining tail. A fully downloaded,
   validated file also satisfies transfer reserve; decoder alignment still runs.
   Reserve waiting is bounded/cancellable; original remains available through
   existing bounded intro/fail-open rules. During range transfer, inspect actual
   reader progress. Four seconds without body progress aborts only that request;
   retry the same signed range at most twice, preserving decoder/appended bytes.
   The existing 15-second range budget and range/MIME/ETag/size checks remain.
   Partial bytes are never appended or counted as committed bytes. An active
   underrun lasting a second releases original and enters automatic fresh retry,
   instead of repeatedly seeking a starved decoder. Explicit user seeks remain.

## Verification

- 553 extension tests pass; build, manifest and security checks pass locally.
- Five selected regressions fail against the 0.4.101 runtime and pass here:
  hanging liveness, timed-out snapshot recovery, forward reserve, partial-body
  idle retry and underrun recovery. Additional checks cover cancellation, track
  skip, tail, retained/restricted export, bounded storage and Stop/Original.
- Existing auth/denial/expiry/POST non-replay and upload/metadata tests pass.
- No Android, Windows, server/auth, production configuration or Store changes.
- Work does not provide an accepted real Yandex listening run. Automated tests
  establish these recovery behaviors, not acceptance of the owner's VPN route.
- Owner delivery identity and independent package verification are recorded below.

## Verified private owner delivery

- Source: `3399130600eb2c69ba27963b7211828249ec57ab`.
- Standard isolated Floki extension build `49899271535`, job `153781306038`:
  SUCCESS; 553 tests, build, manifest, security, checksum/private spool and the
  actual Chromium decoded-media regression all passed. No Chrome repair was made.
- Independent trusted spool verification: `49899532809` / `153782298964`,
  SUCCESS before approval.
- Owner-channel approval: `6367a877490be0f2b3cf8f14651c314dcf15296f`.
- Trusted delivery: `49899709164` / `153782938139`, SUCCESS. Receipt is
  `owner-only / https_verified=true`; versioned/latest anonymous 401 and
  authorized 200 downloads checked with full size and SHA. Work independently
  also observed anonymous 401 for the versioned URL.
- ZIP: 2,515,404 bytes; SHA256
  `8129a89a6ac52b8fadcf29c3470bb9b101963d44e9043042cae9098ef80041ee`.
- Owner download:
  https://celikom.com/downloads/extension/celikom-extension-0.4.102.zip
- Separate generic CI `49899269774` failed at container initialization, before
  application checks. It is not a successful repository-wide test run; the
  complete extension artifact checks above passed independently.
- `public_stable` remains null. No Store submission or customer promotion.
- Replace files in the existing unpacked-extension folder, reload the installed
  extension, then reload Yandex once. Preserve the installation/local session.
  Owner real listening and VPN-route acceptance remain pending.
