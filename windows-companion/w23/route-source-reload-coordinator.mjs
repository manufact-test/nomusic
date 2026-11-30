const TRACK = /^[1-9][0-9]{0,23}$/;
const MAX_COMPLETED_TRACKS = 64;

function readEpoch(epoch) {
  try {
    const value = epoch();
    return Number.isSafeInteger(value) && value >= 0 ? value : null;
  } catch {
    return null;
  }
}

/**
 * Coalesces only route revalidation and transient/deferred recovery.
 * The underlying operation remains Yandex's existing QUALITY_CHANGE reload;
 * no queue, playback position, pause state or player controls are touched.
 */
export function createRouteSourceReloadCoordinator({
  currentTrackId, reload, epoch = () => 0, onRestored = () => {}
}) {
  if (typeof currentTrackId !== "function" || typeof reload !== "function" ||
      typeof epoch !== "function" || typeof onRestored !== "function")
    throw new TypeError("W201_BAD_ROUTE_RELOAD_CONTRACT");

  let activeEpoch = readEpoch(epoch);
  const completed = new Set();
  const pending = new Map();

  function syncEpoch() {
    const next = readEpoch(epoch);
    if (next === null) return null;
    if (next !== activeEpoch) {
      activeEpoch = next;
      completed.clear();
      // Old promises cannot be cancelled, but cannot leak results into a new route.
      pending.clear();
    }
    return next;
  }

  function isCurrent(id) {
    try { return currentTrackId() === id; }
    catch { return false; }
  }

  function notifyRestored(id) {
    try { onRestored(id); } catch { /* diagnostic cleanup is best effort */ }
  }

  function request(id) {
    const requestEpoch = syncEpoch();
    if (requestEpoch === null || typeof id !== "string" ||
        !TRACK.test(id) || !isCurrent(id))
      return Promise.resolve(false);

    const key = `${requestEpoch}:${id}`;
    if (completed.has(key)) {
      notifyRestored(id);
      return Promise.resolve("already-restored");
    }

    const existing = pending.get(key);
    if (existing)
      return existing.then(ok => ok ? "coalesced" : false);

    let task;
    task = Promise.resolve().then(async () => {
      if (syncEpoch() !== requestEpoch || !isCurrent(id)) return false;
      let reloaded = false;
      try { reloaded = await reload(id) === true; } catch {}
      if (!reloaded || syncEpoch() !== requestEpoch || !isCurrent(id))
        return false;
      if (completed.size >= MAX_COMPLETED_TRACKS) {
        const oldest = completed.values().next().value;
        if (oldest !== undefined) completed.delete(oldest);
      }
      completed.add(key);
      notifyRestored(id);
      return true;
    }).finally(() => {
      if (pending.get(key) === task) pending.delete(key);
    });

    pending.set(key, task);
    return task;
  }

  function wasRestored(id) {
    const currentEpoch = syncEpoch();
    return currentEpoch !== null && typeof id === "string" &&
      TRACK.test(id) && completed.has(`${currentEpoch}:${id}`);
  }

  function invalidate(id) {
    const currentEpoch = syncEpoch();
    if (currentEpoch === null || typeof id !== "string" || !TRACK.test(id))
      return false;
    return completed.delete(`${currentEpoch}:${id}`);
  }

  return Object.freeze({request, wasRestored, invalidate});
}
