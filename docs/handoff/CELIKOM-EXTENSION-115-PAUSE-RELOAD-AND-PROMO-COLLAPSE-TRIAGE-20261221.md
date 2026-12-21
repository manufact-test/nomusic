Superseded checkpoint: owner authorized the combined update and private0.4.116 was delivered. Read CELIKOM-EXTENSION-116-CAUSAL-DIAGNOSTICS-AND-PROMO-CLOSE-20261221.md. Manual-collapse correction and causal diagnostics implemented; original pause initiator still unknown. Instructions below describe the earlier collection/investigation phase.

# Extension0.4.115 — queued investigation, 21 December2026

Owner is collecting tasks for ONE later update. Investigate/report now; do not
change playback/UI implementation or issue another ZIP until collected work is
authorized together. Current private owner remains0.4.115, NOT owner-accepted.
Keep original toolbar action dropdown. No sidebar or separate OS window.

## A. Original Yandex audio interrupted after a long pause

Owner correction: this is an ORIGINAL-ONLY song, not a failed CELIKOM substitution.
NO_REPLACEMENT is expected for this song and is NOT the incident to fix.

Diagnostic115 chronology (Europe/Moscow):
-20Dec23:44:27: native pause; position subsequently101s.
-21Dec00:21:12.786: native play; playing confirmed00:21:12.819.
-00:21:13.168/.180: before-method:load / method:load, native resource reinitialized.
-00:21:20.760: paused=true, readyState0, evidence awaiting-track-refresh, no track ID.
-00:21:21.156: loadstart; metadata/seek restore same track and101s.
-00:21:21.445/.512: play/playing again. Log cannot identify whether this second
  play was automatic or another owner action. Do not claim automatic recovery.

Bridge healthy, controller present, enabled=true, no active original guard/handoff,
no replacement instance throughout this incident. Same document session retained;
no evidence of tab navigation/discard at the interruption. Worker-start rows alone
are not proof of extension crashes. CELIKOM API HTTP200 does not characterize
Yandex CDN health; native stream HTTP/error and buffered ranges are not in the file.

Source inspection: prototype load wrapper invokes the saved native method only
in response to an outside call, not on a timer. Application load() calls are for
owned replacement audio. Mid-song play at101s fails intro hold criteria (<=0.25s).
Guard release with no active lease does not write original properties.
40 existing MAIN intro/adapter tests passed in this investigation, including
mid-song original resume/no prepared replacement; no new failing playback
reproduction or proven root caller was obtained. Do NOT label this a fixed bug,
prove Yandex culpability, or blame VPN/expired URL as a fact.

Proximate mechanism confirmed: explicit load algorithm resets native media and
paused state even when earlier ready. Relevant primary specification:
https://html.spec.whatwg.org/multipage/media.html#media-element-load-algorithm
The file does not establish that the complete song had been downloaded/cached.

Missing evidence: caller/classification of native load, source/resource change
before load, native buffer/error/network state tied to the last play intent.
Next combined build should record bounded sanitized causal breadcrumbs (no raw
signed URLs/query parameters, emails, auth/OTP values) to distinguish Yandex code,
CELIKOM and other page/extension callers. Recovery, if justified, must respect
same-track identity and newer user Pause/seek/track changes. Do not promise to
remove the eight-second interruption merely by changing status text. Current
evidence supports the reload mechanism, not the initiator/underlying reason.

## B. Explicit account collapse ignored by promo recovery — CONFIRMED OUR BUG

Code115 promo saves code/open/accountOpen on input focus/input and promo's own
toggle. It does NOT listen to parent account collapse. Saved accountOpen=true
survives owner closing the account; next controller assigns account.open=true.
Reproduced against BUILT115 promo module with synthetic session store: type a
partial code, collapse parent account, recreate controller -> parent and promo
reopen. Zero network/redemption calls. No production modification.

Owner's required behavior:
- Explicit manual collapse wins immediately; automatic restoration cannot reopen
  a deliberately closed account/promo or let another generic draft writer do so.
- Short absence during genuinely unfinished input can restore the working form.
- Use45seconds as navigation recovery window (owner proposed30–45s). After a
  longer absence return to the main preview; any retained unfinished text must
  not force navigation open. Opening/closing empty sections is not unfinished work.
- Successful activation/completed work retires pending recovery; feedback may be
  briefly visible, but completed promo must not resurrect on later popup opens.
- Test parent collapse, promo collapse, focus/input, success and error paths,
  short/long absence, and delayed read/toggle/write races. Existing tests missed
  parent-account collapse, so do not equate old pass counts with this behavior.
- Keep neutral green welcome only for actual interactive sign-in, never passive
  account startup (115 correction retained).

No implementation/version bump/deployment in this investigation. Owner will add
more tasks, then all agreed corrections should be implemented/released together.
