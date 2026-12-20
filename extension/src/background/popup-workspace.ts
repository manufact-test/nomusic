// Open the browser-owned side panel directly inside the toolbar user gesture.
// No tabs or OS windows are created, focused, or searched.
export function createPopupWorkspace(api) {
  return { open(tab) {
    if (!Number.isInteger(tab?.windowId)) return Promise.reject(new Error("panel_window_unavailable"));
    return api.sidePanel.open({ windowId: tab.windowId });
  } };
}
