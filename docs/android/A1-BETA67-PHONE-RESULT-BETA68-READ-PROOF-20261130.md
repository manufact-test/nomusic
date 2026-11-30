# CELIKOM A1 — BETA67 NAV87 Honor 50 diagnosis → BETA68 NAV88 (2026-11-30)

## Input and confirmed outcome
Private owner TXT `CELIKOM-A1-Diagnostics-1796047958567.txt`: 159369 bytes, SHA256 `4a954463c95757f54a2bbfec0b3d90945d83586487faa1a376863067b37ff485`. The raw TXT MUST NOT be committed or published.

Two exact successful selected target setter epochs share Track. Session1 Source and Album WEAK_LOST at export, Session2 LIVE; second setter saw previous Source/Album WEAK_LOST. BETA67 successfully restores second-session source-qualified S03 Exo factory ONE, S04 original child ONE, S06 exact period prepare ONE and S07 original open MANY despite expired previous Source. Both sessions show exact original period epoch/source match ONE. S1 positive source read MANY, S2 NONE. Global original EXO_READ_POSITIVE MANY with EXO_IO_FAILURE NONE; the old probe's process-wide 16-read cap may hide second-session source reads, so NONE is not proof of no bytes. Both source-qualified creator Source+Album SAME_REF, but CHILD_BEFORE_CREATOR; child Album link UNAVAILABLE, input WRAPPER_TOKEN_ONLY and builder ledger NOT_ATTESTED. Constructor wrapper DIFFERENT_REF, birth NO_TRACK_SCOPE_11, selected child FLOW_NO_ALBUM_13, global builder NO_WRAPPER_SCOPE FEW. Strict S02 MISSING, S03–S07 AMBIGUOUS (reused Track), S08 MISSING. Renderer structural only; current MediaItem source differs at same callback; cannot promote. SOURCE_FIRST NOT_CONNECTED; SEEK NOT_VERIFIED; GRANT_ADMITTED NONE; original AAC.

## BETA68 hypothesis matrix (all read-only)
| H | Exact check | CI/phone status |
|---|---|---|
| H109 | Original successful DataSource OPEN stores finite weak DS/Track/Source one-shot | CI candidate |
| H110 | First positive READ same DS after successful open independent of legacy 16-event cap | CI candidate |
| H111 | Repeat read does not double count first-read callback | JVM test |
| H112 | Re-open, failure and close invalidate stale pending read | JVM test/CI |
| H113 | Weak ref lost, 16-slot capacity eviction or identity conflict separately counted | CI candidate |
| H114 | Old global expensive 256-scan budget not widened; independent pending observer only when armed | Source review |
| H115 | Exact source-selected child captures Descriptor constructor state AT child | JVM test |
| H116 | Constructor wrapper compared to child wrapper by ==, never by publisher metadata | JVM test |
| H117 | Builder-seen state AT child; late builder cannot backfill S02 | JVM test |
| H118 | Child Album link unproven, wrapper-only child input not album equality | JVM test |
| H119 | Later same-source creator Album relation separate from child birth | JVM test |
| H120 | Strict reused-Track S03–S07 stay ambiguous despite source-qualified events | JVM regression |
| H121 | Renderer S08 remains MISSING absent actual selected current period/source/read proof | NO-GO |
| H122 | Signed MPEG and Range readiness do not prove alternate codec/duration/range/seek | NO-GO |
| H123 | No second player, PCM, mid-track switch, audio mutations, URL/bytes/tokens or production changes | Source review |

One combined diagnostic packet; original playback unmodified; no source-first grant, alternate seek or renderer promotion. User test ONLY after verified exact JVM, publisher-first ARM13 75s, persistent installed-owner signature, private draft + asset SHA. Install over BETA67 on Honor 50 without clearing data, enable CELIKOM, play «Как в 2010», seek forward/back, Next and return once, export one private TXT. Expect original AAC. Preserve all earlier drafts/main/stable/Windows/OTA/backend/archives.

## BETA68 verified owner delivery after CI
Full JVM and native publisher-first Android 13 75s owner CI [#46438360187](https://github.com/manufact-test/nomusic/actions/runs/46438360187) SUCCESS on exact source `7ffef5f0d6bbdf06c8d60a3008fa1ecccd8d9d1b`; separate NAV17 [#46438540609](https://github.com/manufact-test/nomusic/actions/runs/46438540609) SUCCESS. Pinned installed owner signer matches; mode UPDATE_EXISTING. Unpublished owner draft `463494363`; four verified assets; [exact APK](https://github.com/manufact-test/nomusic/releases/download/untagged-264a4ff1b03886841c4d/CELIKOM-A1-2010-BETA68-READ-PROOF-DESCRIPTOR-BIRTH-HONOR50-20261130.apk) 71,655,404 bytes SHA256 `19ce580901695e8d0031463ec8ba7ed79de78b4703f5639b632b0fcfbff4ddfa`. [Full delivery receipt](A1-BETA68-OWNER-VERIFIED-20261130.md). **Still no phone proof for BETA68, no actual source-first replacement and no verified alternate seek.**
