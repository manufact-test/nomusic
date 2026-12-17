# CELIKOM Android — NEXT CHAT / CURRENT CHECKPOINT (17.12.2026)

**ACTIVE: A1-408, signed private APK 24025568 built, waiting for analysis of owner diagnostic already attached to NEXT chat. P0 real Start/Stop audio acceptance is NOT established.**

**Start HERE:**
1. [Current comprehensive handoff after signed 24025568 and new owner diagnostic](A1-408-24025568-OWNER-DIAGNOSTIC-NEXT-CHAT-HANDOFF-20261217.md) — **primary source of truth**, exact task sequence and technical checkpoints.
2. [Ready-to-send first next-chat message](A1-408-FIRST-MESSAGE-FOR-NEXT-CHAT-20261217.md) — concise instructions to start by reading the new TXT.
3. [A1-408 cumulative source/CI/status](A1-408-IMPLEMENTATION-STATUS-20261217.md) — previous attempts and fresh-source implementation, many historical sections retained for context.
4. [A1-408 original technical specification](A1-408-START-STOP-SOURCE-SWITCH-HANDOFF-SPEC-20261217.md) — **historical 24025567 failure and original requirements**, not a command to fork a new branch.
5. [A1-408 single-pass HONOR 50 acoustic checklist](A1-408-HONOR50-ONE-PASS-TEST-20261217.txt).

## Exact state — do not re-start the investigation from zero

- Repo: `manufact-test/nomusic`.
- **Continue existing** `experiment/android-a1-408-start-stop-audio-20261217` (forked from accepted A1-407 `ecfd55ba...`). NEVER create another A1-408 branch, reset to A1-407 or edit main.
- Signed private test build [GitHub Actions #50094062774](https://github.com/manufact-test/nomusic/actions/runs/50094062774) **SUCCESS**, code SHA `ea71b4def5a35711b99a92587e32a0579e187df7`; later work is docs-only unless GitHub HEAD says otherwise.
- APK **`CELIKOM-A1-408-LIVE-SOURCE-SWITCH-HONOR50-20261217.apk`**, versionCode **24025568**, SHA-256 `0b0aef1efe8c03a7acf9df5237180d097152a9c477c2a8eacafc33ab5e60e9cc`. Private artifact `17134473504` expires **31.12.2026**. Signer fixed to original persistent clone certificate `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Only **UPDATE_EXISTING** over earlier installed 24025567; no install/uninstall/clear-data or publication performed by assistant.
- New code: `ExitCallsiteWitness.java` and `NativePublisherFreshSourceReplay.java` re-enter original signed Yandex `cA9.extends` to create a fresh `LiLb` MediaSource, and override one `A14.e(Sl6,J)` on the **same current ExoPlayer** with current position. `NativeRendererStreamEvidence.java` demands a genuinely new current Source, unchanged player+engine and positive original/CELIKOM audio read. Button-only future FileInfo grant mode, revision-churn and repeated Start races also fixed in source. Old same-Source reprepare is **history**, no longer active button solution.
- Signed XAPK audit [#50092110182](https://github.com/manufact-test/nomusic/actions/runs/50092110182), status/UI [#50093112837](https://github.com/manufact-test/nomusic/actions/runs/50093112837), renderer [#50093112808](https://github.com/manufact-test/nomusic/actions/runs/50093112808), source-only Android compile [#50093112836](https://github.com/manufact-test/nomusic/actions/runs/50093112836) and private APK package/signature CI PASS. This proves neither on-device sound nor seamless no-pause/no-seek switching.

## IMMEDIATE next chat duty

**The user has already uploaded the next diagnostic INTO THE NEXT CHAT.** Analyze that exact attachment **before any changes**. First identify build/version and start/stop events; verify fresh signed source creation, actual selected new Source/Period, original vs CELIKOM positive reads, timing/position, player identity, source generation, grant/FileInfo and callbacks. Do not equate old 24025567 TXT `CELIKOM-A1-Diagnostics-1797517396501.txt` with current 24025568 evidence. If actual failure is found, make a **minimal isolated source fix** in current A1-408 branch, run CI regression/Android compile and, only then, consider one new private signed UPDATE_EXISTING build with versionCode greater than the build the owner actually installed. The user expects a working audio switch **on the currently playing track and exactly the same timestamp**, not a later-track toggle or changed UI.

**Preserve owner-approved P1**: one panel via C/notification, no overlays or jumping layout, actions «Загрузить» / «Предложить», working normal CELIKOM, My Wave, account/passport, status/availability; no orange warning, no Restore button, no second player, pause/stop/seek, uninstall or token reset. Do not touch server, Chrome, web, main or publish.

**P0 remains OPEN until owner audibly confirms**: CELIKOM playing → **Stop: real original on same current timestamp** → **Start: CELIKOM again on same current timestamp**, repeat reliably without stutter, silence, restart or skip. CI can confirm only implementation structure and compilation.
