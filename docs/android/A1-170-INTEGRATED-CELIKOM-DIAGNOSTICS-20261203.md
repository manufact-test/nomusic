# CELIKOM Android — integrated Yandex queue diagnostics (2026-12-03)

## Decision

The owner rejected the separate side-by-side APK `CELIKOM — проверка трека`. It is not part of the owner workflow and must not be installed or requested.

Collect the same evidence through the existing CELIKOM Android installation and its existing diagnostic-copy/export action. Do not add a second app, launcher, diagnostic screen or permission.

## Existing connection reused

The current CELIKOM app source is `android/native-companion`, package `pro.celikom.nativeprobe`. Its `ProbeService` already creates a read-only Android `MediaBrowser` connection to:

`ru.yandex.music/com.yandex.music.shared.media.session.session.Media3LibraryService`

The existing `legacyController` is already used to cross-check current title, artist, duration, playback state and position. The new capture extends that same controller; it does not create another connection.

## Captured in the existing diagnostic journal

New event: `yandex_public_queue_identity`.

It records, when exposed by the public service:

- Framework current title, artist and duration.
- Framework `METADATA_KEY_MEDIA_ID` as a candidate.
- `PlaybackState.activeQueueItemId`.
- Whether the matching active `QueueItem` was found; its `queueId` and `MediaDescription.mediaId`.
- Numeric identity candidates from a small explicit allowlist of queue-description extras.
- A public Yandex URL's album/track ID candidates, parsed only from HTTPS `music.yandex.ru` or `music.yandex.com` URLs matching `/album/{id}/track/{id}`.
- The simultaneous Media3 title, artist, duration and mediaId candidate for comparison.

The active queue item is selected only by matching `activeQueueItemId`. The implementation never substitutes the first queue row when the active ID is unknown.

Raw URLs, query strings, fragments, the rest of the queue, arbitrary extras and audio bytes are not written to diagnostics. URL parsing is strict and returns only numeric album/track candidates.

New event: `yandex_public_media_service` records connected, controller-unavailable, connection-failed or connection-suspended status. If the public service does not expose a queue, the report records `queue_unavailable` or `active_item_not_found`; it does not trigger repeated owner-side tests.

## Safety and identity rules

- This is read-only observation. No play, pause, seek, queue mutation or volume command is sent.
- No new Android permission is added.
- No official Yandex package, signature, authorization, Play Protect or DRM state is modified.
- All IDs remain candidates. A Media ID, queue item ID, queue Media ID or public URL ID is not automatically a CELIKOM `trackId`.
- A local-file binding still requires the exact `trackId + albumId + edition` tuple and the matching local file.
- Historical IDs `78608850` and `48592121` remain unverified for «Как в 2010-м» and must not be reused as its binding.
- The A1 source-first Factory Proxy remains dormant. This diagnostic update does not prove or activate audio substitution.

## Existing-app update

- Package remains `pro.celikom.nativeprobe`.
- Current source release identity: 0.3.85 / versionCode 86.
- Integrated diagnostic candidate: 0.3.86 / versionCode 87.
- Original signing certificate is retained.
- The candidate is built as an update to the existing CELIKOM app, not as a side-by-side app.
- **CI #47085318400 — SUCCESS**; artifact **#15707299380** (`CELIKOM-Android-0.3.86-integrated-queue-diagnostics`).
- APK: `CELIKOM-Android-0.3.86-INTEGRATED-QUEUE-DIAGNOSTICS-SIGNED.apk`; SHA-256 `025cd5483142d6401b7c1ab1bd22f1487a51d169b11cec6ba57afaabd5289e0b`.
- Signing certificate SHA-256 remains `67fe81c56fac1c1d145344b69a0e3faf9005cf6607f4e26ca27d5926c3eefc4f`.
- The dedicated CI job is test-only: it did not publish an APK, change the stable manifest or touch the stable update channel.
- Physical phone verification and acoustic substitution are still false until the owner installs and tests the build.

## Owner test after CI succeeds

1. Install the signed 0.3.86 update over the existing CELIKOM app. Do not uninstall the existing app first.
2. Use the normal Yandex Music playback workflow and play **«Как в 2010-м» — Тотемы и Ямыч, «Восточный округ»**.
3. Use the existing CELIKOM diagnostic-copy/export control as usual and send that report.
4. Do not install or open the separate sessionProbe APK and do not run unrelated tests.

The report will be checked against the exact CELIKOM Music Library record and local file. If the public service is unavailable, that is the result; no extra owner-side probe is requested.
