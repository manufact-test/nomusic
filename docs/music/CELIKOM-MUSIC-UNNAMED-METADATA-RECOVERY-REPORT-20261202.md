# CELIKOM — unnamed MANUAL_RECOVERY metadata recovery, pass 1

Date: 2026-12-02  
Scope at start: 94 rows without artist/title.

## Recovery result
**22/94 rows recovered with HIGH confidence. 72 rows remain unresolved.**

All 22 matches are exact Yandex Track ID references in pinned source metadata:
- 17 from Diramix/FckCensorData README at commit 0b427533dca3352201c36b854583e323a5365318.
- 3 from kotzillac/FckCensorData README at commit 7789d954c802727e98ae72f1c4929dec590e0d01.
- 2 from gagayhhad-tech/ym-liberty-db README at commit d4d206511a858dfa814cef188da7686fa633a842.

The README label format is "title - artist", and each entry links directly to the same Yandex Track ID stored in MANUAL_RECOVERY. This provides high-confidence title/artist mapping without relying on title similarity.

### Two YM Liberty metadata matches with existing validated audio
- 27317249 — Гуф — Ballada. Hugging Face audio already validated, 207,713 ms, SHA-256 c27d1d836c3e5e0385a7f1d2222079c0fb41562e8d10a7a47414887ca48be6ca.
- 113714170 — Смоки Мо/ Гуф — Coco Chanel. Hugging Face audio already validated, 244,311 ms, SHA-256 8052eaf4826c74fac18b5bb68112caf097d173e4abbcea418e8d185f82bb0de3.

### Remaining 72
The following existing metadata sources were cross-referenced:
- gagayhhad-tech/ym-liberty-db README and reports.json (reports.json is only a list of IDs; no artist/title).
- FkCensorData README/list metadata from pinned Hazzz895, artikl95-source, Diramix, kotzillac, d1343243423234, seuyh and canonical fcensor-data source repositories.
- YMLiberty README tracks and normalized 1,508-ID index.
- Existing CELIKOM Hitmos/FkCensor metadata mapping and validated SoundCloud candidate list.
- Public search-engine queries by Yandex Track ID, Shahboz metadata pages, and direct Yandex track pages were attempted; no additional reliable metadata surfaced. Yandex public API/track pages remain blocked for the current region, and no bypass was attempted.
- Binary MP3 tag extraction from GitHub source files was not possible through the available read-only file route; no files were downloaded.

Remaining reason counts: {"community_report_without_audio_link":49,"candidate_metadata_missing; source audio link exists but artist/title could not be established automatically":22,"audio_file_exists_but_missing_storage_metadata_and_track_metadata":1}.

## State and restrictions
- Central MANUAL_RECOVERY updated: 22 artist/title pairs added; 72 rows remain blank.
- Original source_track_id and source URLs preserved.
- No guessed titles or fuzzy-only matches were promoted.
- No audio files moved, no AUDIO_READY changes, no imports, approvals, production DB writes or exceptions-ledger changes.
- IMPORTABLE remains 0.

## Files
- Recovery CSV: docs/music/CELIKOM-MUSIC-UNNAMED-METADATA-RECOVERY-20261202.csv
- Central MANUAL_RECOVERY: docs/music/CELIKOM-MUSIC-CATALOG-MANUAL-RECOVERY-20261201.csv

## Next step
Continue Phase 2 for the remaining 72 rows with additional independent metadata sources. Do not start audio consolidation or final-list generation until metadata recovery is complete.
