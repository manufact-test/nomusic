# CELIKOM — FkCensorData Yandex album tracklist recovery

**Status: BLOCKED (source pass closed under the one-new-route rule)**

- Source repository: `fcensor-data/FkCensorData`
- Pinned README snapshot: `552238465cbd51f39e95c6b8745cf1719c51c230`
- README: https://github.com/fcensor-data/FkCensorData/blob/552238465cbd51f39e95c6b8745cf1719c51c230/README.md
- Mapping rows: **81** across **70** queries.
- Album references: **63** rows pointing to **18 unique Yandex Album IDs**.
- Exact title + artist matches: **64** (63 album references + 1 direct Track ID candidate).
- Artist-token-overlap candidate: **1**.
- Title-only rows: **16** (18 distinct candidate Track IDs because some queries have multiple candidates).

## Retrieval result

| Check | Result |
|---|---:|
| Unique albums attempted | 18 |
| Album tracklists retrieved | 0 |
| Album failures saved | 18 |
| Album mapping rows reviewed | 63 |
| Candidate Track IDs reviewed | 18 |
| Candidate Track IDs independently verified | 0 |
| Candidate Track ID failures saved | 18 |

The new route was tested read-only:

1. `GET /albums/{album_id}/with-tracks` on both `api.music.yandex.ru` and `api.music.yandex.net`: **HTTP 451** for all 18 albums. The API response body was `{"name":"Unavailable For Legal Reasons","message":""}`.
2. Public album pages on `music.yandex.ru` and `music.yandex.com`: **HTTP 200**, but the rendered page says **«Яндекс Музыка недоступна в вашем регионе»**. The Next.js RSC payload contains `preloadedAlbum: $undefined`, so no album tracks are present to parse.
3. Candidate track metadata via `POST /tracks` on both API hosts: **HTTP 451**. No metadata was returned for any of the 18 candidate Track IDs.
4. No Yandex OAuth token was configured in this run.

This is an access restriction, **not evidence that the albums or songs do not exist**. No Track ID has been marked verified.

## Candidate IDs that remain unverified

- Direct exact candidate: `97277430` — Scally Milano, «Гнида».
- Artist-token-overlap candidate: `149446018` — «Сонный паралич».
- All 16 title-only mapping rows / 18 candidate IDs are listed in `CELIKOM-MUSIC-FKCENSORDATA-TRACK-ID-VERIFICATION-20261201.csv`.

## Durable files

- `CELIKOM-MUSIC-FKCENSORDATA-ALBUM-TRACKLISTS-20261201.json` — complete structured attempt log and all 63 mappings.
- `CELIKOM-MUSIC-FKCENSORDATA-ALBUM-TRACKLISTS-20261201.csv` — header-only; no track rows were returned.
- `CELIKOM-MUSIC-FKCENSORDATA-ALBUM-FAILURES-20261201.csv` — one failure row per unique Album ID, with every URL and HTTP status.
- `CELIKOM-MUSIC-FKCENSORDATA-ALBUM-MAPPING-RESULTS-20261201.csv` — all 63 mapping rows retained as blocked/unverified.
- `CELIKOM-MUSIC-FKCENSORDATA-TRACK-ID-VERIFICATION-20261201.csv` — all 18 candidate IDs retained as unverified.
- `CELIKOM-MUSIC-FKCENSORDATA-TRACK-ID-FAILURES-20261201.csv` — all candidate metadata failures.
- `CELIKOM-MUSIC-FKCENSORDATA-ALBUM-RECOVERY-SUMMARY-20261201.json` — exact counters.
- `CELIKOM-MUSIC-FKCENSORDATA-RAW-ARTIFACT-RECEIPT-20261201.json` — artifact ID, URL, size and SHA-256.
- `CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv` — updated for all 71 mapped source IDs; no unverified ID was promoted to confirmed.

## Safety and scope

- Production database: untouched.
- Imports, approvals, request writes, tombstones and ledger writes: none.
- Previously completed 101-position and 230-position scans: not repeated.
- Hitmos.fm, HitMoz, SoundCloud and YouTube: not started.

## Closure and next queue item

Source #1 is **closed as BLOCKED** after the new Yandex album-tracklist route and page fallback both failed. Do not repeat the same API/page requests without a materially new access route.

The next queue item is **#4 Hitmos.fm** (items #2 and #3 are already closed). No work on Hitmos.fm has started in this pass.
