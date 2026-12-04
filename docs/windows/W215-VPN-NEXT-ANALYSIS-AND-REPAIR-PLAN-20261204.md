# W215 — VPN + Next: repair implementation and release checks

**2026-12-04: implementation and full release explicitly authorized.** Candidate
0.24.89/sequence36, direct main. Prior analysis-only instructions below are
historical. Public .88 and backend reporting are already live; no backend change
is needed for this repair. Owner audio acceptance remains pending.

## Final candidate checkpoint — private build revision2

First signed owner47215569715 from8bc4573d passed independent SHA/P256/PE and
source-asset verification, but is **SUPERSEDED; do not promote it**. Follow-up
8739ceab fixes only a test-local C# variable collision;302c2a6b fixes only the
5.130.1 CI harness loading of the already-reviewed catalog. Production trust
and source selection are unchanged by those two commits. Actual5.130.1 signed
install/byte-exact restore and hook smoke passed after the harness correction.

Final revision2 also keeps the first recovery-readiness deadline across brief
ready→Loading transitions; otherwise repeated flapping could restart the wait.
A deterministic virtual-clock regression covers this with no prime/reload call.
Final signed candidate must be freshly built from this source, then verified;
all required CI must pass before protected ordinary OTA dispatch. Never promote
an earlier private candidate simply because it has the same version/sequence.

## Implementation checkpoint

- Production adapter reads the already-selected VE identity through Loading;
  it never selects another Loading instance. Prefetch has its own exact ID,
  shares same-ID lookup, and cannot globally cancel another track. Stale actual
  Next completions cannot map the former selected song. Stop/logout/origin
  invalidates the entire context as before.
- Short local resolve calls share a bounded4500ms foreground selection window,
  retrying transient failures with bounded backoff. Prefetched noncurrent batch
  items retain a short lookup window so a missing prefetch cannot hold current
  selection4500ms. Authoritative no-version returns immediately. Bridge network
  suspension keeps the SAME pending native source request, with no grants until
  fresh enable. No W211 keep-enabled restoration. Queue time counts in the
  renderer absolute deadline delivered to the main-process relay.
- A genuine vendor metadata error during that transient route transaction may
  retry the original vendor method once with identical args, inside remaining
  budget. Preserve native errors outside route recovery and after retry failure;
  no synthetic metadata/DRM or invented pause-producing rejection.
- Natural single/batch completion cancels only older lookup recovery, including
  Loading and already-promoted/priming jobs. Stronger expired/source-left causes
  upgrade the same worker and survive mapping-only evidence. A native pending
  selection suppresses competing route/startup/catchup/unfetched refreshes.
- Recovery waits for the selected player to become ready without consuming its
  prime/reload attempt budget. Waiting is independently bounded8000ms; exhaustion
  is diagnosed and surfaces a failed recovery rather than an endless spinner.
- Local native acceptance: **227/227 PASS**, full w22/w23/w60 suites. Tests include
  A+prefetch B; A→B→A; out-of-order results; mixed single/batch same-ID dedup;
  VPN+Next playing/paused; Stop/logout in suspension; genuine no-version;
  vendor metadata retry/failure/Stop/timeout; Loading stale cleanup; promoted
  lookup cleanup; strong403/source-left preservation; bounded unready recovery.
- Added exact official5.130.1 signed-download/image/install/byte-exact-restore and
  hook-contract gate, preserving5.129.0 gate. No catalog publication change.

Release is NOT declared ready by these local tests. Require all final-source CI,
new signed owner build, independent artifact verification and protected ordinary
OTA publication. Actual VPN/audio needs owner-PC confirmation after installation.

---

# W215 — VPN + Next: analysis and repair plan, no new product build

Owner requested analysis of current diagnostics AND past fixes before deciding
what to implement. Runtime/authorization/updater/version surfaces unchanged.
Baseline remains published0.24.88/seq35, source24f0bb3. Public promotion47198392947
and HTTPS verification SUCCESS; canonical approval commit42de40709. Owner
confirms previous total playback-control failure no longer occurs, but VPN/Next
still causes delays and intermittently missed/late replacement. Playback not
accepted as fully fixed. Do not request the already-completed .88 approval again.

## Evidence

Owner file `Вставленный текст(20261203-212907).txt`, generated2026-12-03T21:28:42Z,
Librarylibfile_c7d1be958e1481918de05c1ebba4693d. FileSHA256
6068342d0e668b47cdf4cbaa51b0fa5646bf0a7b71f76d8c0e1b1b76f6a75f16. .88.0, Yandex5.130.1.r22391770,
module0.24.32 matches, nativeACTIVE, bridge enabled, signed in. RollbackHealthy,
.87/34→.88/35,0 attempts. Analyze first984 lines separately; line985 starts a
seven-day persistent history. Renderer diagnostics are asynchronously drained:
log intervals are not precise decoder/audible-start timings.

Current session:17 route-change events,1 local HTTP timeout,4 resolve network
failures,5 SOURCE_UNKNOWN,4 deferred candidates,2 promotions,1 recovery reloadOK,
2 reload failures,1 exhausted recovery,1 entitlement network suspension/recovery.
No observed decoder error/native403/CORS error/event-loop stall. Mapping/206 are
not audible proof. No evidence that this is a broken installer or failed module.

- Track40371622: host resolve21:25:53.313, local timeout54.317/cancel54.320,
  transient/deferred54.859, SOURCE_UNKNOWN55.781, later approved56.295 and
  mapped56.714. Code: host foreground deadline1000ms vs adapter1250ms; original
  Yandex file-info executes in parallel and is returned when grant is transient.
  This is a path to original-first/late replacement; exact audible identity is
  the owner's observation, not proved by the network resource alone.
- Track132465315: transient/UNKNOWN21:28:24.492 and26.340; later approved31.175,
  SOURCE_MAPPED31.911; deferred promoted32.820, reload requested32.821,
  FAST_PAUSE32.845, reloadOK33.743. An older failed lookup still causes an explicit
  CELIKOM reload after a later natural successful mapping of that track.
- Track78608850: network suspension21:28:05.685, bridge restored08.888;
  route/deferred recovery09.680; two reload attempts deferred10.611/13.390 and
  budget exhausted13.391; natural mapping follows15.237. Code collapses loading/
  temporarily-not-playable into false reload failure; attempts can be spent
  while native file-info/state is still catching up. Do not infer Loading was
  recorded in this trace: that branch is supported by code, not exported state.

## What the actual source/history says

Comparing current w22/w23/w60 runtime to exact .77 commit5252e315 shows ONLY the
seven-line W210 renderer change; adapter/host/player observer remain .77.

| Past change | Useful finding / reason not to copy the entire old patch |
|---|---|
| W152/W227, W164 | Same-track source hold;8s burst/3s quiet period. Preserve existing decoder; changing these timers does not clean stale recovery or isolate file-info requests. |
| W201/.77 | Coalesced route/deferred reloads. Coordinator remembers explicit reloads, not every natural mapping, so natural-success→stale-reload remains possible. |
| W202/.78 | Correctly found shared revision/prefetch cancellation. Also introduced current-only gates which blocked valid prefetch. Reuse the isolation principle only. |
| W203/.79 | Broad Loading VE observer/provider rebind risked wrong player/song. Do not broaden player selection or copy those observer changes. |
| W205/.80 | Distinguished selected identity and prefetch, but was part of the later rejected chain. No blanket restoration. |
| W206/.81 | Removed stale exact-ID lookup recovery on single/batch success. This cleanup was removed by exact-.77 restore. Cancel only recovery caused by that old lookup; do not cancel independent fresh403/source-left repair based on mapping alone. |
| W207/.82, W208/.83 | Startup/late-attach optimizations are not the current VPN fix. Do not change startup windows or select a different VE to solve this incident. |
| .85, a0c490a60 | Restored EXACT .77, removing both rejected changes and useful isolated fixes. This is why a previously found race is present again. |
| W210/.86, a7bc6c570 | Partial cleanup: only SOURCE_MAPPED, only while status-gated currentTrackId equals ID, only candidate list. Misses Loading, batch success and already promoted recovery. |
| W211/.87→rollback .88 | .88 intentionally restores network disable/resume. Fresh trace shows a suspension. Do not silently restore rejected W211 keep-enabled behavior or call it the whole fix. |

## Three deterministic current-code reproductions — RUN and reproduced

`node docs/windows/repros/w215-vpn-next-repro.mjs`
Requires existing w23 esbuild dependencies. Builds unchanged source to ignored
dist, uses actual bundled renderer with existing VM fixture, no real player or
network credentials. These are KNOWN-BAD repro assertions, NOT passing acceptance.

1. Mapping while selected player is Loading: W210 currentTrackId is empty,
   candidate survives; after Playing it is promoted, QUALITY_CHANGE occurs once.
2. Candidate promoted before natural mapping: W210 deletes candidate only;
   already-scheduled W76 job survives and issues QUALITY_CHANGE once.
3. Foreground A still resolving; single prefetch B arrives: adapter trackChanged
   aborts ALL pending jobs, A returns its official source despite its later valid
   A grant, B maps. This race is reproduced in code; zero RESOLVE_ABORTED in the
   new trace means it is NOT proven to be the cause of one particular owner episode.

## Proposed implementation — do together after authorization

1. **Exact-ID request isolation.** Separate lookup lifetime from the adapter's
   global current pointer. Single/batch prefetch B cannot abort or replace A's
   request/result. Same-ID work coalesces. Stop/logout/origin/session invalidation
   still cancels all relevant work. Preserve selected VE/provider/queue semantics;
   never add current-only prefetch gates or broad Loading-instance capture.
2. **One source-selection transaction through a transient route change.**
   UNKNOWN/network failure must not be encoded as authoritative no replacement.
   Coordinate end-to-end deadlines including relay queue, localhost, server and
   genuine native file-info; do not just extend every timeout. Preserve the
   original native metadata/DRM contract. For a selected pending request, prefer
   fresh authorized replacement in that SAME request over returning original and
   forcing a later reload. Return original normally after authoritative no-version
   or explicit Stop; distinguish transient network-suspended from Stop/deny.
   .88 bridge may stay suspended: hold only bounded pending source selection,
   never issue offline grants/enable bridge locally. Verify Yandex's real pending/
   retryable-error semantics before choosing bounded-exhaustion behavior; inventing
   a rejected promise that leaves the player paused is not acceptable.
3. **Per-request recovery lifecycle.** A newer natural single/batch mapping (or
   authoritative no-version) supersedes recovery caused by the older lookup for
   that exact ID/context, independent of temporary Loading. Clear waiting,
   priming and confirmation stages before reload starts; recheck completion
   immediately before committing reload. An already-running reload is not
   interrupted and cannot spawn a duplicate. Preserve independent new403/
   source-left recovery with reason/context generation; mapping is not decoder
   freshness proof. Temporary native-not-ready/route-not-ready is a bounded wait,
   not a spent failed reload attempt. Next/Stop/account change retire old jobs.

Add bounded phase diagnostics: operation ID, context epoch, fixed failure/cancel
reason, classified current/prefetch, selected source outcome and recover reason.
Do not export URLs, credentials, official crypto or raw player objects. This
must expose whether waiting is IPC/server/native metadata or obsolete recovery.

## Acceptance gates BEFORE another installer

- Turn both renderer repros into expected-correct tests: natural mapping causes
  ZERO stale QUALITY_CHANGE even while Loading or after candidate promotion.
- A/B single+batch overlaps, A→B→A rapid Next, delayed/out-of-order replies and
  same-ID dedup: each file-info gets ONLY its exact song; prefetch remains usable.
- VPN before/at/after Next; cold/warm grants; success just across the old1s cutoff;
  repeated route notifications; late official file-info; real offline exhaustion.
  No false catalog miss, original-first then gratuitous switch, duplicate reload,
  retry budget consumed just because native state is temporarily not ready.
- Genuine original tracks still start normally; true Pause stays paused, Seek and
  queue position unchanged; Stop/logout/expiry/401/403 remain fail-closed; old
  context replies cannot paint or enable a new account/track. Preserve fresh403
  and source-left repair; no forced Play/Pause/Seek or decoder architecture change.
- Pin native tests to BOTH official5.129 and current5.130.1, including real
  extracted method contract/native image install+restore; a5.129-only fake fixture
  is insufficient for the current owner's player. Existing W98/x64/general CI.
- Inspect source diff against current .88; no wholesale W202–W208 restoration.
  Only after fixtures pass: next monotonic version/sequence (currently .89/36),
  fresh signed artifact verification, normal protected OTA, owner sound/diagnostic
  test. No build/version bump/publication in this analysis-only step.

A physical VPN outage can require short waiting. The achievable contract is
correct source selection and no avoidable extra reload/original-first fallback,
not a promise of zero latency without a working route/server authorization.

## Owner correction and scratch verification — not a finished repair

Owner explicitly challenged reintroducing request isolation from rejected .78–.80.
Do not treat item1 as an approved/chosen implementation or rename the old patch.
Exact2ed177c8 diff confirms isolation ALSO added `currentAllows`/`syncCurrentTrack`
restrictions; d5b023f5 subsequently removed those restrictions while retaining
per-track work. This does not establish that isolation itself was harmless in
all previous owner incidents. Any proposed request model must face old conflict
cases before it is selected; no blanket resurrection/exoneration.

A scratch-only esbuild override of CURRENT renderer was tested independently:
consume exact-ID deferred candidate on SOURCE_MAPPED irrespective of temporary
Loading; cancel its already-promoted job with cancelTrack before reload begins.
Both new repro variants then issued ZERO QUALITY_CHANGE, and all38 existing
renderer-relay tests passed. No product file, request isolation, player observer,
version or installer was changed. This supports a narrow redundant-reload repair,
not full VPN resolution. Before promotion, add explicit reason/generation tests
for concurrent real403/source-left repair; old mapping must not cancel newer
independent recovery. Network-wait/native error semantics remain unresolved.
Do not report all symptoms fixed or ask owner to retest the same known-bad path.

## FINAL signed candidate and required CI — VERIFIED

- Source e49e5e596ccb738654a78d4e2581964439768f38; owner47284742886 SUCCESS.
- Final-source general47284742906, integration47284742836, x6447284742871,
  exact5.129.0 47284742852 and exact5.130.1 47284742782 all SUCCESS.
- 227/227 local native JS;599 Companion;39 independent Supervisor contracts.
- Final transfer15816467895 (84,715,462 bytes), outerSHA256
  7c5128fa9f9a6939e5e61c26fe88fdeb6e88887071d8ddb457138ae56a8ea481.
- Inner transferSHA256
  563f5df9090115583c8cf479458e98329f995033b85cbd4ded99cec21804910e.
- Installer85,194,825 bytes; SHA256
  e6af71ecf88e6817b63a2239003d062eaec4646d7175fb85fefe4e2014743735.
- ManifestSHA256
  e5051998555c3bd8668493c843f92ac39af71285425365941c6a57856fa386ec.
- Both P256 signatures/latest/immutable verified against the existing production
  keySHA25646b36bb222154316f2229c35cf65e6c953e0b6524dfb0aad8de05949dc143a95.
- PE referenced version resource: Company/ProductCELIKOM,FileVersion0.24.89.0,
  ProductVersion0.24.89. Manifest expires2026-12-11T06:52:57.772Z.
- Rebuilt final-source hostSHA256
  e894a42e5e234091fd0ee979b6d0952ed9aa4218d76c2deb9a24a00bc825a9d0;
  rendererSHA256f88ffc585d8ca2eaaeb5ae8257f75bf2aaee8f87640a4f22c6182b6bf1909dc9.
  Both equal the signed manifest. No runtime edits after final source.

Proceed with existing protected production flow reusing ONLY47284742886; no
compile or re-sign. Owner-PC sound/VPN/ordinary .88→.89 acceptance remains pending.

## Exact protected publication requested — WAITING

Dispatcher47285506665 SUCCESS from965afb0c030e32160917ae066f866862ec64e59c.
Publication https://github.com/manufact-test/nomusic/actions/runs/47285525442
prepare SUCCESS: EXACT owner47284742886 reused, no compile or re-sign; release
and transfer bytes re-verified. Stage144881500431 WAITING for existing
windows-stable-production review. No automatic protected-approval operation is
available in the connected GitHub tools. Do not bypass the gate or redispatch.
Public .88/35 remains current until approval and public HTTPS verification finish.
After owner approval observe the exact run, canonical .89/36 record and actual
owner-PC OTA/audio result. Never claim public .89 or repaired sound prematurely.

## 2026-12-04 — public OTA and first owner listening check POSITIVE

Release47285525442 all jobs SUCCESS (protected stage/public HTTPS included).
Canonical6955cae1b records .89/36 with the exact final installer SHA. The previous
approval-waiting checkpoint is superseded; never ask for that approval again.

Owner file `Вставленный текст(20261204-080040).txt`,
Librarylibfile_5241582cebb081919dfcf1aa11b1c153; SHA256
b7801af0ba8f55a611721f8ff229b4ffd9d9fe5118d76059666709b6ef5235df.
2036 lines; first1035 are fresh diagnostics, line1036 starts persistent seven-day
history. Generated2026-12-04T08:00:36.803Z; App0.24.89.0, Yandex5.130.1.r22391770,
module0.24.32 Matches=true, NativeACTIVE/bridge started/enabled/signed in.
SupervisorHealthy, .88/35→.89/36,0 rollback attempts and expected session retained.

Owner: yesterday's failures were not heard; simultaneous VPN+Next now waits then
starts our version immediately, no audible source jumps; next song worked too.
He will continue normal listening. Record as first positive check, not all-case
acceptance or proof of zero possible delays.

Fresh-window observations:
-14 route-change and14 settled events (not necessarily14 physical VPN clicks),
  11 renderer route pause/resume cycles;1 entitlement network suspension/recovery.
-32 SOURCE_MAPPED +9 SOURCE_BATCH_MAPPED. No SOURCE_DEFERRED_PROMOTED and no
  SOURCE_RECOVERY_* scheduled/reload-failed/reload-ok/exhausted events. The old
  natural-mapping→stale recovery reload chain is absent from this window.
-4 resolver network failures,1 local timeout/error,7 selection retry events.
  2 selection-exhausted/UNKNOWN/deferred-waiting warnings, associated with
  batch requests for42601865 and106040459. Subsequent natural single calls map
  those same IDs at07:56:59.577Z and07:58:22.316Z; no delayed recovery reload.
  These warnings must not be hidden or equated to an audible failed song.
-2 native metadata errors/retries for132465315 at07:58:18.610Z and07:58:37.182Z;
  subsequent mapping at07:58:21.397Z and07:58:39.974Z. Genuine native method retry
  ran in the real session and recovered; no synthetic metadata was needed.
-2 ENGINE_FAST_PAUSE markers: startup07:55:42.488Z and track transition
  07:57:05.276Z, followed by engine starts. Not evidence of a stuck manual UI
  pause or of a new source-recovery reload. Do not claim no pause events exist.
-17 PLAYER_NET_FAILED events can include canceled old/prefetched streams on
  Next; fixed diagnostics do not establish the failure cause for every stream.
-No observed decoder/403/CORS/query-mismatch/source-left/event-loop-stall events.
  Current decoder URL witness absent. Mapping/206/engine-start cannot alone
  certify audible replacement or exact original-first timing; async diagnostics
  also cannot measure precise audible wait duration. User listening is separate.

Decision: retain current .89; no new code/build/release for this review. Monitor
future owner-provided diagnostics and concrete audible regressions before
proposing further changes. Update route/prefetch warnings only if they correlate
with a user-visible failure; do not restart the old speculative repair cycle.
