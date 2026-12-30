// One bounded, unsubmitted selection. Never shares the offscreen upload spool.
const database = "celikom-popup-selection-v1";
async function record(mode, action) {
  const db = await new Promise((resolve, reject) => {
    const request = indexedDB.open(database, 1);
    request.onupgradeneeded = () => request.result.createObjectStore("selection");
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(new Error("draft_unavailable"));
  });
  try {
    return await new Promise((resolve, reject) => {
      const tx = db.transaction("selection", mode), request = action(tx.objectStore("selection"));
      let value;
      request.onsuccess = () => { value = request.result; };
      tx.oncomplete = () => resolve(value);
      tx.onerror = tx.onabort = () => reject(new Error("draft_unavailable"));
    });
  } finally { db.close(); }
}
export const popupFileDraft = {
  async write(id, file) {
    if (!(file instanceof File) || file.size < 1024 || file.size > 31457280) return;
    await record("readwrite", store => store.put({ id, file, at: Date.now() }, "current"));
  },
  async read(id) {
    const saved = await record("readonly", store => store.get("current"));
    if (saved?.id === id && saved.file instanceof File && Date.now() - saved.at < 1800000) return saved.file;
    return null;
  },
  async clear() { await record("readwrite", store => store.clear()); }
};
