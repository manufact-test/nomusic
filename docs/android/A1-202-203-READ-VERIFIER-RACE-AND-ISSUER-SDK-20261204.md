# CELIKOM Android A1 — #202–203 read verifier race, official native SDK feasibility

Date: 2026-12-04
Repo: `manufact-test/nomusic`
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Verified production-source commit: [`82884f6d85fa8d0790792267c18258de597d22d4`](https://github.com/manufact-test/nomusic/commit/82884f6d85fa8d0790792267c18258de597d22d4)

## Code changes, verified

- `NativeProxyDataSourceFactory.DataSourceHandler.readOnce`: `binding.isCurrent()` is a foreign owner callback. Even if it returns true, it may synchronously Stop/reopen this same DataSource; before the fix, the stale read could decrement the NEW source's remaining bytes or return old bytes to the old decoder. Added pure identity fences immediately after intermediate and final verification, checking exact `RandomAccessFile`, completed handle, active original DataSpec and open state.
- `NativeProxyDataSourceFactoryTest`: deterministic owner reentrant seek during the second and third read-verifier checks. Old reads fail, fresh selected source returns exact `gh`, EOF remains exact; publisher Factory never used.
- [Source-first JVM #47341554819](https://github.com/manufact-test/nomusic/actions/runs/47341554819), [two-level Proxy JVM #47341554568](https://github.com/manufact-test/nomusic/actions/runs/47341554568), [Android #170 module compilation #47341555015](https://github.com/manufact-test/nomusic/actions/runs/47341555015), [observer module #47341554586](https://github.com/manufact-test/nomusic/actions/runs/47341554586) all **SUCCESS**. They compile and unit-test CELIKOM; not a running original signed Yandex client, real selected decoder or audio proof.

## Alternative native authorized integration — verified feasibility boundary

**New externally verified route candidate, NOT a workaround or an authorized implementation:**
- Yandex engineers publicly described a genuine *Yandex Music SDK* used to embed music into Yandex superapps: [Yandex Education developer talk](https://education.yandex.ru/knowledge/ustroistvo-android-music-sdk-ili-kak-mi-vstroili-muziku-v-superapp-prilozhenie).
- Yandex explicitly names the external **MTS Music** integration and SDK/API work for partners: [Yandex jobs — music integration projects](https://yandex.ru/jobs/vacancies/menedzher-integratsionnih-proektov-v-muziku-17745).
- An official Yandex Music legal page lists a partner mailbox, **partner@music.yandex.ru**: [music partner licence offer](https://yandex.ru/legal/partners_oferta_music/ru/). This address is a general music partner contact; no evidence it issues SDK/source override permissions. DO NOT send mail without owner approval.

This **does not** provide access to the private SDK, permission to alter the original Yandex Music native UI, or an SDK extension permitting third-party audio source replacement. Prior authorization would have to cover the **specific same-decoder/local-track replacement**, distribution rights, original UI/product behavior, account login/DRM and a stable issuer-provided source/decoder attachment boundary. A separately implemented player, WebView or independent two-output-stream product does not meet the owner's locked requirement.

Under the owner's guardrails, the independently signed publisher app self-exits and no verified issuer-authorized native host/loader exists. Therefore arbitrary additional byte-source regressions are not a path to a functional APK. **19 required release tasks remain NO-GO, specifically active integration #12 and #15–19. No owner APK can be truthfully supplied.**

No modification to main/backend/Windows/OTA/stable, publisher original, archive BETA48/BETA75 or signature/auth/DRM/Play Protect. Only this experiment branch.
