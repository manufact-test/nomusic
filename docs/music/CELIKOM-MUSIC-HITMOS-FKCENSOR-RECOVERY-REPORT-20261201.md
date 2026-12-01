# CELIKOM — Hitmos.fm named MANUAL_RECOVERY closeout

Status: CLOSED for 22 named MANUAL_RECOVERY rows (17 unique artist/title queries). The 94 rows without artist/title were not sent as blind searches.

Five previously validated Hitmos MP3s from corrected 101-pass run 46694760770 were reused, not repeated. They cover ten source rows, with two possible target Yandex IDs per track still requiring manual mapping.

New Hitmos-only passes:
- Pass 1: 12 queries, 52 search phrases, 52 raw HTML pages, 971 deduplicated result rows, five exact MP3s validated.
- Pass 2: seven queries, 49 phrases, 49 raw pages, 729 deduplicated result rows, one review-only MP3.
- Total: 101 phrases, 101 raw pages, 1,700 deduplicated results, zero search errors.

Five new exact MP3s:
- Kai Angel, 9mice — щ; Hitmos ID 12274329; 146.469 s; SHA-256 79e881cdb343ab1fc2c143544889403c3765ed4e11b1fa8f9e23b73f24c27df8.
- Zavet — 1; ID 11876503; 204.042 s; SHA-256 0fc5eebf8b8433a9e25f45543ad6d97bb5bd15eeb86b0b280013f35f280ac247.
- Иван Дорн — Синими, Жёлтыми, Красными (Apolo Monkeys Version); ID 10197064; 213.267 s; SHA-256 a0bb9f258d949fa6ff6efb68478c24e631de926b33eb6ac433c9d218be4d470b.
- CUPSIZE — ты уебалась головой; ID 16968405; 145.711 s; SHA-256 1a49a069f3e8a691d6948f0d1dd861b307fc6bcc3e49bbcac4057cac9568bc9b.
- WOKAWÓNA — Он гениален; ID 14134791; 107.755 s; SHA-256 fe3c874b72098af0be5b1a0d923852b8563975c6fce64e0d0cfbe7ffb88f33e6.
All five are 320 kbps MP3s and passed file-size, decoder, duration and SHA-256 checks. No production import was made.

Review-only candidate: source 144713884 expects 9mice — imya2; Hitmos ID 12274348 is 9mice — Imya. Valid MP3, but title mismatch; not promoted.

Six unresolved queries, all preserved in the failure CSV:
- Серега Пират — TEAM SPIRIT (11 phrases, 147 results).
- Иван Дорн — Стыцамэн (SkyOffice Remix) (11, 168); base track and other remixes are not the requested remix.
- Валентин Стрыкало — 3 (10, 133).
- DJ NARODNII — Ты моя... (13, 264); title-only results by unrelated artists were rejected.
- GUF — Три нити (10, 196).
- кис-кис — Подруга (13, 124).

Durable files: ALL-RESULTS (1,700 rows), CANDIDATES (11 audio candidates), DOWNLOADS (11 validated files), FAILURES (six unresolved queries), RECOVERY-SUMMARY, RAW-ARTIFACT-RECEIPTS and updated MANUAL_RECOVERY.

Raw artifacts:
- Pass 1: https://github.com/manufact-test/nomusic/actions/runs/46730649572/artifacts/15532927867 (64 files, 51,257,255 bytes, SHA-256 aacf8009808634172059ff2164220df027c8e527344b9c1eba0e149d27c6fb8d; 14-day retention).
- Pass 2: https://github.com/manufact-test/nomusic/actions/runs/46731399172/artifacts/15531723662 (57 files, 20,994,829 bytes, SHA-256 3bfb6395f99a3d90fb86d17532fc4be2a5f802b8fdc0942864c997e7ef63f314; 14-day retention).
- Previously validated 101-pass audio: https://github.com/manufact-test/nomusic/actions/runs/46694760770/artifacts/15514322382.

All 22 named rows were merged into MANUAL_RECOVERY. The 94 unnamed rows remain for metadata recovery. Previously completed 101/230 scans were not repeated. HitMoz, SoundCloud, YouTube and Yandex API were not started. Production DB, AUDIO_READY, IMPORTABLE, approvals and ledgers were not changed.

Source #4 Hitmos.fm is CLOSED. Next queue item is #5 HitMoz; do not start SoundCloud or YouTube until HitMoz is closed.
