// One extension-owned window retains every form, file and in-flight action when
// focus moves to music/mail/another app. Only the toolbar action opens it.
export function createPopupWorkspace(api) {
  const url = api.runtime.getURL("popup/popup.html");
  let opening = null;
  async function openWindow() {
    const windows = await api.windows.getAll({ populate: true, windowTypes: ["popup"] });
    const existing = windows.find(window => window.tabs?.some(tab => tab.url === url || tab.pendingUrl === url));
    if (existing) {
      try {
        await api.windows.update(existing.id, { focused: true,
          ...(existing.state === "minimized" ? { state: "normal" } : {}) });
        return existing.id;
      } catch (_) { /* Closed between discovery and focus; create a fresh window. */ }
    }
    const window = await api.windows.create({ url, type: "popup", width: 340, height: 680, focused: true });
    if (!Number.isInteger(window?.id)) throw new Error("workspace_unavailable");
    return window.id;
  }
  return { open() {
    if (!opening) opening = openWindow().finally(() => { opening = null; });
    return opening;
  } };
}
