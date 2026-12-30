# Track contribution state — API contract v2

29 November 2026 original API v2 contract; updated client-status note on 26 December 2026. Extension 0.4.100 uses this API. Android A1-563 has prepared, **unreleased** source-only display integration by exact proven ID-B; Windows code is unchanged. No server/API/DB contract change in A1-563/A1-564.

`GET /api/v1/tracks/version-status?service=yandex&track_id=ID` and the existing
`upload-status` alias return the same global state. Authentication requirements
are unchanged. Responses are `Cache-Control: no-store` and contain no account,
filename, file hash or private media URL.

| Field | Meaning |
| --- | --- |
| `status` | Existing audio status: `none`, `pending`, `approved`. Unchanged for old clients. |
| `request_status` | Proposal: `none`, `pending`, `reviewed`; rejected history is exposed as `none`. |
| `state` | Combined display state: `none`, `requested`, `pending`, `approved`, `reviewed`. |
| `can_suggest` | True only when audio and proposal are both `none`. |
| `can_upload` | True when audio is `none`, including an existing/closed proposal. |

These flags describe song-state eligibility only. Existing account/access, rights
declaration and upload limits remain mandatory.

Audio `approved` takes priority, then audio `pending`. Otherwise proposal
`pending` becomes display state `requested`; the other proposal states retain
their names. Existing pending proposals take priority over closed legacy rows.
Proposal state never changes the actual playback source: until approved audio
is playing, display the original/replacement playback indicator independently.

| Display state | Suggested text | Suggest | Upload |
| --- | --- | --- | --- |
| `none` | Версия песни CELIKOM ещё не загружена | Yes | Yes |
| `requested` | Песня предложена · ожидает загрузки версии | No | Yes |
| `pending` | Версия песни CELIKOM на проверке | No | No |
| `approved` | Версия песни CELIKOM доступна для подмены | No | No |
| `reviewed` | Предложение рассмотрено · версия ещё не загружена | No | Yes |
| Rejected attempt | Same initial display as `none`; history stays in admin | Yes | Yes |

`POST /api/v1/track-requests` retains its existing HTTP 202 and top-level
`status` (proposal status) / `request_id`. It additionally returns `duplicate`
and `track_state` (the complete GET contract). Repeating a proposal from the
same or another account returns the existing global proposal without creating
another pending row. Reviewed proposals remain closed. Rejected attempts reset
to the initial public state and may be proposed again. Resubmission reopens an
existing same-account row (refreshing the current attempt date/metadata) or
creates a new-account row; the latest-review summary is updated on each decision and full decision history
remains in the append-only audit log. The per-song lock
still prevents multiple open attempts. Requests for actual
pending/approved audio retain existing HTTP 409 codes `track_pending` /
`track_already_approved`. Per-song advisory locking serializes concurrent
proposal creation; no schema migration or deletion of historical rows.

Client implementation requirements:

1. Use the full response for the badge and both forms. A proposal is not a file
   upload and must not disable uploading one's own audio.
2. Refresh on opening a form and before submission. Unknown/read failure is
   an error, never absence or permission to submit.
3. On POST success apply `track_state` immediately, update the badge and hide
   repeat submission. Reopen/restart must re-read server state.
4. After audio upload refresh GET immediately. Pending becomes approved only
   after moderation; continue polling while the current song is shown.
5. Fence late responses by current song and account generation; invalidate
   older reads on a successful write. Never apply a prior song's result.
6. Keep playback status separate, e.g. «Играет оригинал» together with
   «Версия на проверке». Do not claim that pending audio is already playing.

Admin queues retain old rows/reviews. Proposals are grouped by song; counters
count distinct songs. Once audio is uploaded/approved, queue progress becomes
`uploaded`/`fulfilled` even if an older proposal was reviewed/rejected.
