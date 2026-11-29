# Own Media3 signal laboratory

Standalone application `pro.celikom.media3lab`, Media3 1.5.1, no permissions, no vendor app or network. Two 24-second mono AAC fixtures are generated locally (440 Hz and 1000 Hz). The test observes decoded 16-bit PCM through a transparent AudioProcessor before AudioTrack, not microphone/speaker output. A real AAC decoder initialization and input format are required.

Run with JDK 17, Gradle 8.11.1, Android SDK 35, ffmpeg and an Android 13 x86_64 emulator:
```sh
bash generate-fixtures.sh
gradle :app:testDebugUnitTest :app:connectedDebugAndroidTest
```

Tests: overlapping loader calls with a barrier in two sessions; overlapping active/prepared periods in the same playlist; replay of each source timeline callback; A/B period switches inside one session while the other continues B; source-local create/release balance; cancellation of a blocked loader and playback of a fresh source in the same session. Three rounds and four switches per round. Each acoustic assertion requires fresh 100 ms PCM windows (at least six correctly classified, no wrong/mixed windows after the initial tolerance). The unit classifier rejects silence, quiet signal and mixtures. No external app, owner APK, or release claim. This tests Media3 only; it is not evidence of substitution in another application.

Additional regression: a queued B period returns every byte of a known AAC packet (offset and size independently supplied by ffprobe), then blocks while active A continues producing 440 Hz PCM. Removing it cancels that load, and a replacement A with the same media ID produces clean 440 Hz. A fresh B (same ID and URI as cancelled B) must produce 1000 Hz. The test records the real cancellation event and deliberately delivers it twice to a test-only identity guard after fresh B is active. The packet coverage proves data-source reads, not sample consumption by the inactive decoder. This models late app-level delivery; it does not claim Media3 emitted the event twice.

Production transport regression: the androidTest build copies the exact A1 transport and structural grant classes from the current checkout (not the hook or app) and exercises them with synthetic local cursors and fake fixture grants. While an old Media3 loader is blocked in open, a newer independently validated source decodes 1000 Hz instead of its original 440 Hz. The stale completion must fail without falling back; the new decoder remains correct. No network or external app is involved.
