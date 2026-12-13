import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const javaPath = resolve(
  here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java"
);
const javaSource = readFileSync(javaPath, "utf8");
const literalMatch = javaSource.match(
  /private static final String NATIVE_JS = ("(?:\\.|[^"\\])*");/s
);
assert.ok(literalMatch, "Could not extract the actual embedded NATIVE_JS Java string");

const script = JSON.parse(literalMatch[1]);
const start = script.indexOf("function renderCurrentSong(data) {");
const end = script.indexOf("\nfunction accountView(screen) {", start);
assert.ok(start >= 0 && end > start, "Could not isolate the embedded renderCurrentSong function");
const rendererSource = script.slice(start, end);

const buildRenderer = new Function([
  "const elements = new Map();",
  "function q(selector) {",
  "  if (!elements.has(selector)) elements.set(selector, {",
  "    hidden: false, disabled: false, textContent: \"\", dataset: {}, style: {}, attributes: {},",
  "    setAttribute(name, value) { this.attributes[name] = String(value); }",
  "  });",
  "  return elements.get(selector);",
  "}",
  "function text(selector, value) { q(selector).textContent = value == null ? \"\" : String(value); }",
  "function show(selector, visible) { q(selector).hidden = !visible; }",
  "function note(selector, value) {",
  "  const el = q(selector); el.textContent = value == null ? \"\" : String(value); el.hidden = !value;",
  "}",
  "function maybeOpenNotificationUpload() {}",
  "function maybeOpenNotificationSuggest() {}",
  "let currentSongState = {",
  "  hasTrack: false, title: \"\", artist: \"\", duration: \"\", trackId: \"\",",
  "  publisherTrackIdOwnerEpoch: -1, revision: 0, ownerEpoch: 0, stateSequence: 0,",
  "  signed: false, versionStatus: \"unknown\", connectionStatus: \"original\",",
  "  playbackStatus: \"unknown\", connectionLabel: \"Отключено\", versionLabel: \"\",",
  "  canSuggest: false, canUpload: false",
  "};",
  "let signed = false, enabled = false, uploading = false, chosen = false;",
  rendererSource,
  "return { renderCurrentSong, q, get state() { return currentSongState; } };"
].join("\n"));

const ui = buildRenderer();
ui.q("[data-suggest-panel]").hidden = true;
ui.q("[data-upload-panel]").hidden = true;

const payload = (overrides = {}) => Object.assign({
  hasTrack: true,
  id: "media-session-A",
  title: "Песня A",
  artist: "Артист A",
  duration: "03:02",
  trackId: "111111111",
  publisherTrackIdOwnerEpoch: 5,
  revision: 1,
  ownerEpoch: 5,
  stateSequence: 1,
  signed: true,
  versionStatus: "none",
  versionLabel: "Версии нет",
  connectionStatus: "working",
  playbackStatus: "playing",
  connectionLabel: "Работает",
  canSuggest: true,
  canUpload: true
}, overrides);

const assertButtons = (suggestDisabled, uploadDisabled, version) => {
  const suggest = ui.q("[data-action=suggest]");
  const upload = ui.q("[data-action=add]");
  assert.equal(suggest.hidden, false, "suggest CTA must remain visible");
  assert.equal(upload.hidden, false, "upload CTA must remain visible");
  assert.equal(suggest.disabled, suggestDisabled, "suggest CTA state must match this song snapshot");
  assert.equal(upload.disabled, uploadDisabled, "upload CTA state must match this song snapshot");
  assert.equal(suggest.dataset.version, version);
  assert.equal(upload.dataset.version, version);
};

ui.renderCurrentSong(payload());
assert.equal(ui.q("[data-track]").textContent, "Песня A — Артист A");
assert.equal(ui.q("[data-track]").dataset.trackId, "111111111");
assertButtons(false, false, "none");

const songB = payload({
  id: "media-session-B",
  title: "Песня B",
  artist: "Артист B",
  trackId: "222222222",
  revision: 2,
  stateSequence: 2,
  versionStatus: "pending",
  versionLabel: "На проверке",
  canSuggest: false,
  canUpload: false
});
ui.renderCurrentSong(songB);
assert.equal(ui.q("[data-track]").textContent, "Песня B — Артист B");
assert.equal(ui.q("[data-track]").dataset.trackId, "222222222");
assertButtons(true, true, "pending");

// A late A callback must not roll B's title, ID or CTA state backwards.
ui.renderCurrentSong(payload({ title: "Поздняя песня A", stateSequence: 1, revision: 1 }));
assert.equal(ui.state.title, "Песня B");
assert.equal(ui.q("[data-track]").textContent, "Песня B — Артист B");
assert.equal(ui.q("[data-track]").dataset.trackId, "222222222");
assertButtons(true, true, "pending");

// A Publisher ID from another owner epoch is not an identity for this song.
ui.renderCurrentSong(payload({
  id: "media-session-B",
  title: "Песня B",
  artist: "Артист B",
  trackId: "999999999",
  publisherTrackIdOwnerEpoch: 4,
  revision: 2,
  stateSequence: 3,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
}));
assert.equal(ui.q("[data-track]").dataset.trackId, "");
assertButtons(true, true, "none");

// With exact identity and NONE, existing duration rules still distinguish the actions.
ui.renderCurrentSong(payload({
  id: "media-session-B",
  title: "Песня B",
  artist: "Артист B",
  trackId: "222222222",
  publisherTrackIdOwnerEpoch: 5,
  revision: 2,
  stateSequence: 4,
  duration: "",
  versionStatus: "none",
  canSuggest: true,
  canUpload: false
}));
assertButtons(false, true, "none");

let sequence = 5;
for (const status of ["approved", "pending", "checking", "unknown", "error"]) {
  ui.renderCurrentSong(payload({
    id: "media-session-B",
    title: "Песня B",
    artist: "Артист B",
    trackId: "222222222",
    publisherTrackIdOwnerEpoch: 5,
    revision: 2,
    stateSequence: sequence++,
    duration: "03:02",
    versionStatus: status,
    canSuggest: false,
    canUpload: false
  }));
  assertButtons(true, true, status);
}

// No current track is still a visible, disabled state, not a hidden pair of buttons.
ui.renderCurrentSong(payload({
  hasTrack: false,
  title: "",
  artist: "",
  trackId: "",
  publisherTrackIdOwnerEpoch: -1,
  revision: 0,
  stateSequence: sequence++,
  versionStatus: "unknown",
  canSuggest: false,
  canUpload: false
}));
assert.equal(ui.q("[data-track]").dataset.trackId, "");
assertButtons(true, true, "unknown");

// A new owner epoch invalidates the old Publisher ID; late old-owner payloads are ignored.
const newOwner = payload({
  id: "media-session-owner-2",
  title: "Песня нового владельца",
  artist: "Артист",
  trackId: "222222222",
  publisherTrackIdOwnerEpoch: 5,
  revision: 3,
  ownerEpoch: 6,
  stateSequence: 1,
  signed: false,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
});
ui.renderCurrentSong(newOwner);
assert.equal(ui.q("[data-track]").dataset.trackId, "");
assertButtons(true, true, "none");
ui.renderCurrentSong(payload({
  title: "Старая песня старого владельца",
  ownerEpoch: 5,
  stateSequence: 999,
  revision: 99
}));
assert.equal(ui.state.ownerEpoch, 6);
assert.equal(ui.state.title, "Песня нового владельца");
assertButtons(true, true, "none");

// Once the new owner has a freshly correlated ID, only the matching snapshot unlocks actions.
ui.renderCurrentSong(payload({
  id: "media-session-owner-2",
  title: "Песня нового владельца",
  artist: "Артист",
  trackId: "333333333",
  publisherTrackIdOwnerEpoch: 6,
  revision: 3,
  ownerEpoch: 6,
  stateSequence: 2,
  signed: true,
  versionStatus: "none",
  canSuggest: true,
  canUpload: true
}));
assert.equal(ui.q("[data-track]").dataset.trackId, "333333333");
assertButtons(false, false, "none");

// Same-owner stale sequence and stale revision payloads cannot replace the accepted state.
ui.renderCurrentSong(payload({
  title: "Поздняя последовательность",
  ownerEpoch: 6,
  stateSequence: 1,
  revision: 99
}));
ui.renderCurrentSong(payload({
  title: "Поздняя ревизия",
  ownerEpoch: 6,
  stateSequence: 2,
  revision: 2
}));
assert.equal(ui.state.title, "Песня нового владельца");
assert.equal(ui.state.revision, 3);
assert.equal(ui.q("[data-track]").dataset.trackId, "333333333");
assertButtons(false, false, "none");

console.log("PASS: embedded WebPanel renderCurrentSong atomic identity/status/CTA scenarios");
