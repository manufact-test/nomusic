# CELIKOM — Amplitone named backlog source check

Date: 2026-12-02  
Scope: 22 named MANUAL_RECOVERY rows / 17 unique artist-title queries.  
Source: https://amplitone.ru/

## What the source is
The public landing page describes an artist-direct purchase store. It advertises one-time purchases and downloads in FLAC, WAV or MP3, without a subscription. This makes it a legitimate retail/download catalogue, not a free archive.

## Scan result
- 17 unique named artist/title queries checked with Amplitone-domain indexed search.
- No exact indexed result surfaced for the named backlog.
- The Amplitone homepage is indexed and describes the service, but direct page opening through the available browser route failed.
- A direct HTTP download attempt to the public homepage also failed. No alternate undocumented API or access-control bypass was attempted.
- Because the site itself could not be opened, this is **BLOCKED for the current route**, not proof that the songs are absent.
- 0 audio files, 0 audio URLs, 0 validated downloads. No purchase made.

## Decision
Close this attempt as BLOCKED for the current 22-row scope. Reopen only if a normal accessible site/browser route becomes available. Do not scrape or reverse engineer hidden endpoints. No AUDIO_READY or IMPORTABLE changes.

## Files
- Result CSV: docs/music/CELIKOM-MUSIC-AMPLITONE-NAMED-BACKLOG-SCAN-20261202.csv
- Central MANUAL_RECOVERY has Amplitone fields for all 22 named rows.
