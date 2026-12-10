const KEY = "celikom_access_journal_v1";
const states = new Set(["refresh_started", "refresh_ok", "refresh_failed", "read_retry", "denied", "unavailable", "recovered", "disabled"]);
const reasons = new Set(["access_rejected", "session_rotated", "invalid_session", "account_disabled", "email_unverified", "access_denied", "auth_network_error", "auth_timeout", "auth_route_blocked", "auth_unavailable", "server_denied", "grant_expired", "service_incident", "verified_access"]);
export function createAccessJournal(storage) {
  let pending = Promise.resolve();
  async function read() {
    try {
      const rows = (await storage?.get(KEY))?.[KEY];
      return Array.isArray(rows) ? rows.filter(row => row && states.has(row.state) && reasons.has(row.reason)
        && Number.isFinite(row.at) && row.at > Date.now() - 7 * 86400000 && row.at <= Date.now())
        .slice(-32).map(({at, state, reason}) => ({at, state, reason})) : [];
    } catch { return []; }
  }
  function record(state, reason) {
    if (!storage || !states.has(state) || !reasons.has(reason)) return Promise.resolve();
    pending = pending.catch(() => {}).then(async () => {
      const rows = await read();
      await storage.set({[KEY]: [...rows, {at: Date.now(), state, reason}].slice(-32)});
    }).catch(() => {});
    return pending;
  }
  return {record, snapshot: async () => { await pending; return read(); }};
}
