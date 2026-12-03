/** W76: bounded retry of an approved *current* Yandex track after transient
 * local-bridge failure; never changes player/queue on a different track.
 * Existing Yandex reloadEntity(QUALITY_CHANGE) preserves pause/position.
 */
const TRACK = /^[1-9][0-9]{0,23}$/;
export function createTransientSourceRecovery({
  prime, reload, currentTrackId, active, onEvent = () => {},
  ready = () => true, now = Date.now, waitBudgetMs = 8000,
  delays = [650, 2400], confirmationDelayMs = 150,
  timer = setTimeout, clearTimer = clearTimeout
}) {
  if (typeof ready !== "function" || typeof now !== "function" ||
      !Number.isInteger(waitBudgetMs) || waitBudgetMs < 20 || waitBudgetMs > 12000 ||
      typeof prime !== "function" || typeof reload !== "function" ||
      typeof currentTrackId !== "function" || typeof active !== "function" ||
      !Array.isArray(delays) || delays.length < 1 || delays.length > 3 ||
      delays.some(x => !Number.isInteger(x) || x < 0 || x > 12000) ||
      !Number.isInteger(confirmationDelayMs) || confirmationDelayMs < 0 ||
      confirmationDelayMs > 1000)
    throw new TypeError("W76_BAD_RECOVERY_CONTRACT");
  let epoch = 0;
  let paused = false;
  const pending = new Map();
  const emit = (code, id) => { try { onEvent(code, id); } catch {} };
  function current(id, job) {
    return pending.get(id) === job && job.epoch === epoch && active() &&
      currentTrackId() === id;
  }
  function finish(id, job) {
    if (pending.get(id) === job) pending.delete(id);
  }
  function canRun(id) { try { return ready(id) === true; } catch { return false; } }
  function waitReady(id, job) {
    if (!job.readyDeadline) {
      job.readyDeadline = now() + waitBudgetMs;
      emit("SOURCE_RECOVERY_WAIT_READY", id);
    }
    if (now() >= job.readyDeadline) {
      emit("SOURCE_RECOVERY_WAIT_EXHAUSTED", id); finish(id, job); return;
    }
    job.phase = "waiting-ready";
    job.timer = timer(() => {
      job.timer = null;
      if (paused) { job.phase = "paused"; return; }
      if (!current(id, job)) { finish(id, job); return; }
      if (canRun(id)) { job.readyDeadline = null; attempt(id, job); }
      else waitReady(id, job);
    }, Math.min(100, Math.max(0, job.readyDeadline - now())));
  }
  function attempt(id, job) {
    if (paused) { job.phase = "paused"; return; }
    if (!canRun(id)) { waitReady(id, job); return; }
    if (job.attempt >= delays.length) {
      emit("SOURCE_RECOVERY_EXHAUSTED", id); finish(id, job); return;
    }
    const delay = delays[job.attempt++];
    job.phase = "waiting";
    job.timer = timer(async () => {
      job.timer = null;
      if (paused) {
        job.attempt = Math.max(0, job.attempt - 1);
        job.phase = "paused";
        return;
      }
      if (!current(id, job)) {
        emit("SOURCE_RECOVERY_NO_LONGER_CURRENT", id);
        finish(id, job);
        return;
      }
      if (!canRun(id)) { job.attempt = Math.max(0, job.attempt - 1); waitReady(id, job); return; }
      job.phase = "prime";
      emit("SOURCE_RECOVERY_RETRY", id);
      let result = false;
      try { result = await prime(id); } catch {}
      if (!current(id, job)) { finish(id, job); return; }
      if (paused) {
        job.attempt = Math.max(0, job.attempt - 1);
        job.phase = "paused";
        return;
      }
      if (result === "already-restored") {
        finish(id, job);
        emit("SOURCE_RECOVERY_ALREADY_RESTORED", id);
        return;
      }
      if (result === "original") {
        finish(id, job);
        emit("SOURCE_RECOVERY_ORIGINAL", id);
        return;
      }
      if (result === true) {
        emit("SOURCE_RECOVERY_GRANTED", id);
        // Give Yandex's own retry a short chance to surface a fresh, playing
        // decoder URL. CDP confirmation can cancel this window before the
        // player is explicitly reloaded, avoiding a redundant 403→206 pop.
        job.phase = "confirm";
        job.timer = timer(async () => {
          job.timer = null;
          if (paused) {
            job.attempt = Math.max(0, job.attempt - 1);
            job.phase = "paused";
            return;
          }
          if (!current(id, job)) {
            emit("SOURCE_RECOVERY_NO_LONGER_CURRENT", id);
            finish(id, job);
            return;
          }
          if (!canRun(id)) { job.attempt = Math.max(0, job.attempt - 1); waitReady(id, job); return; }
          job.phase = "reload";
          let reloadResult = false;
          try { reloadResult = await reload(id); } catch {}
          if (!current(id, job)) { finish(id, job); return; }
          if (reloadResult === "already-restored") {
            emit("SOURCE_RECOVERY_ALREADY_RESTORED", id);
            finish(id, job);
            return;
          }
          if (reloadResult === true || reloadResult === "coalesced") {
            emit("SOURCE_RECOVERY_RELOAD_OK", id);
            finish(id, job);
            return;
          }
          emit("SOURCE_RECOVERY_RELOAD_FAILED", id);
          attempt(id, job);
        }, confirmationDelayMs);
        return;
      }
      attempt(id, job);
    }, delay);
  }
  function schedule(id, reason = "source") {
    if (typeof id !== "string" || !TRACK.test(id) ||
        !active()) return false;
    const existing = pending.get(id);
    if (existing) {
      // A newer hard source failure must survive natural completion of an
      // older lookup; keep a single worker but upgrade its cause.
      if (reason !== "lookup") existing.reason = reason;
      return false;
    }
    if (pending.size >= 6) return false;
    const job = {epoch, timer:null, attempt:0, reason, readyDeadline:null};
    pending.set(id, job);
    emit("SOURCE_RECOVERY_SCHEDULED", id);
    attempt(id, job);
    return true;
  }
  function completeLookup(id) {
    const job = pending.get(id);
    if (!job || job.reason !== "lookup" || job.phase === "reload") return false;
    if (job.timer !== null) clearTimer(job.timer);
    finish(id, job);
    emit("SOURCE_RECOVERY_LOOKUP_COMPLETED", id);
    return true;
  }
  // W99/W103: a strong CURRENT decoder kUrl + playing witness proves Yandex
  // has already chosen a fresh CELIKOM stream. Cancel a waiting/prime or
  // post-prime confirmation window, but never interrupt a reload already started.
  function confirmedCurrentSource(id) {
    const job = pending.get(id);
    if (!job || job.phase === "reload" || !current(id,job)) return false;
    if (job.timer !== null) clearTimer(job.timer);
    job.timer = null;
    finish(id,job);
    emit("SOURCE_RECOVERY_DECODER_ALREADY_PLAYING",id);
    return true;
  }
  // A route revalidation can satisfy a retry before its own reload phase.
  // Never cancel a reload already in flight; both paths share one reload gate.
  function cancelTrack(id) {
    const job = pending.get(id);
    if (!job || job.phase === "reload") return false;
    if (job.timer !== null) clearTimer(job.timer);
    job.timer = null;
    finish(id, job);
    emit("SOURCE_RECOVERY_ALREADY_RESTORED", id);
    return true;
  }
  function setPaused(value) {
    const next = value === true;
    if (paused === next) return;
    paused = next;
    if (paused) {
      for (const job of pending.values()) {
        if (job.timer !== null) {
          if (job.phase === "waiting" || job.phase === "confirm")
            job.attempt = Math.max(0, job.attempt - 1);
          clearTimer(job.timer);
        }
        job.timer = null;
        if (job.phase === "waiting" || job.phase === "confirm" || job.phase === "waiting-ready")
          job.phase = "paused";
      }
      return;
    }
    for (const [id, job] of pending)
      if (job.phase === "paused") attempt(id, job);
  }
  function cancelObsolete(id) {
    if (typeof id !== "string" || !TRACK.test(id)) return;
    for (const [other, job] of pending) {
      if (other === id) continue;
      if (job.timer !== null) clearTimer(job.timer);
      finish(other, job);
      emit("SOURCE_RECOVERY_NO_LONGER_CURRENT", other);
    }
  }
  function cancel() {
    epoch++;
    for (const job of pending.values()) if (job.timer !== null) clearTimer(job.timer);
    pending.clear();
  }
  return Object.freeze({schedule, cancel, cancelObsolete, confirmedCurrentSource, cancelTrack, completeLookup, setPaused,
    hasPending: id => pending.has(id),
    get pendingCount() {return pending.size;}});
}
