// Session storage is memory-only and is not exposed to content scripts. Drafts
// never enter local/sync storage, diagnostics or server messages.
export function createSessionDraft(storage, key, now = Date.now) {
  const ttl = 12 * 60 * 60 * 1000;
  return {
    async read() {
      try {
        const record = (await storage?.get(key))?.[key];
        if (record && Number.isFinite(record.at) && record.at <= now() && now() - record.at < ttl)
          return record.value;
        await storage?.remove(key);
      } catch (_) {}
      return null;
    },
    write(value) {
      try { return Promise.resolve(storage?.set({ [key]: { at: now(), value } })).catch(() => {}); }
      catch (_) { return Promise.resolve(); }
    },
    clear() {
      try { return Promise.resolve(storage?.remove(key)).catch(() => {}); }
      catch (_) { return Promise.resolve(); }
    }
  };
}
