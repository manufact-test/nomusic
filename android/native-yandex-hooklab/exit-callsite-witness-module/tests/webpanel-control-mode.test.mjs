import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const java = readFileSync(resolve(here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java"), "utf8");
const literal = name => {
  const pattern = new RegExp('private static final String '+name+' = ("(?:\\\\.|[^"\\\\])*");', 's');
  const match = java.match(pattern);
  assert.ok(match, "Missing native literal "+name);
  return JSON.parse(match[1]);
};
const html = literal("ORIGINAL_HTML");
const script = literal("NATIVE_JS");

assert.match(html, /data-action="start"/);
assert.match(html, /data-action="stop"/);
assert.doesNotMatch(html, /data-action="restore"|Вернуть оригинал/);
assert.doesNotMatch(html, /data-stream-warning|Новые подмены отключены/);
assert.doesNotMatch(script, /\["start","stop","restore"\]/);
assert.doesNotMatch(java, /ui\.postDelayed\(this::snapshot,1300L\)/);

const modeStart = script.indexOf("function renderMode() {");
const modeEnd = script.indexOf("function renderCurrentSong(data) {", modeStart);
const snapshotStart = script.indexOf("function applySnapshot(x) {");
const snapshotEnd = script.indexOf("function openAccount()", snapshotStart);
assert.ok(modeStart >= 0 && modeEnd > modeStart && snapshotStart > modeEnd &&
  snapshotEnd > snapshotStart, "Actual panel mode functions required");
const build = new Function([
  "const elements=new Map();",
  "function q(selector){if(!elements.has(selector))elements.set(selector,{textContent:'',disabled:false,hidden:false,dataset:{},style:{}});return elements.get(selector);}",
  "function text(selector,value){q(selector).textContent=String(value??'');}",
  "function show(selector,value){q(selector).hidden=!value;}",
  "function notice(){}",
  "function accountView(){}",
  "function send(){}",
  "function renderCurrentSong(){}",
  "let signed=false,enabled=false,mode='STOPPED',modeSerial=0,authScreen='login',identity='';",
  "const currentSongState={};",
  "let referralsAvailable=false;",
  script.slice(modeStart,modeEnd),
  script.slice(snapshotStart,snapshotEnd),
  "return {applySnapshot,q,get mode(){return mode;},get serial(){return modeSerial;}};"
].join("\n"));
const ui=build();
const state=(mode,modeSerial,signed=true,enabled=mode==="ENABLED") =>
  ({mode,modeSerial,signed,enabled});

ui.applySnapshot(state("STARTING",10));
assert.equal(ui.mode,"STARTING");
assert.equal(ui.q("[data-status]").textContent,"Включаем…");
assert.equal(ui.q("[data-action=start]").disabled,true);
assert.equal(ui.q("[data-action=stop]").disabled,false);

ui.applySnapshot(state("ENABLED",11));
assert.equal(ui.mode,"ENABLED");
assert.equal(ui.q("[data-status]").textContent,"Режим включён");
assert.notEqual(ui.q("[data-status]").textContent,"Работает");

ui.applySnapshot(state("FAILED",12,true,true));
assert.equal(ui.mode,"FAILED");
assert.equal(ui.q("[data-status]").textContent,"Ошибка запуска");
assert.equal(ui.q("[data-action=start]").disabled,false,"Retry stays available");
assert.equal(ui.q("[data-action=stop]").disabled,false,"Enabled grants can always be revoked");
ui.applySnapshot(state("STOPPED",10));
assert.equal(ui.mode,"FAILED","Late snapshot cannot undo newest failed Start");
ui.applySnapshot(state("STOPPED",13));
assert.equal(ui.mode,"STOPPED");
assert.equal(ui.q("[data-status]").textContent,"Остановлено");
assert.equal(ui.q("[data-action=start]").disabled,false);
assert.equal(ui.q("[data-action=stop]").disabled,true);

ui.applySnapshot(state("ENABLED",11));
assert.equal(ui.mode,"STOPPED","Stop wins over old Start callback");
ui.applySnapshot(state("STARTING",14));
assert.equal(ui.mode,"STARTING","New explicit Start may follow Stop");
ui.applySnapshot(state("ENABLED",15));
assert.equal(ui.mode,"ENABLED");
ui.applySnapshot(state("STOPPED",16,false,false));
assert.equal(ui.q("[data-status]").textContent,"Войти");
assert.equal(ui.q("[data-action=start]").disabled,false);
assert.equal(ui.q("[data-action=stop]").disabled,true);
ui.applySnapshot(state("ARMED",17,true,true));
assert.equal(ui.q("[data-status]").textContent,"Доступ активен");
assert.equal(ui.q("[data-action=start]").disabled,true,
  "Already enabled grants must not expose a redundant reprepare button");
assert.equal(ui.q("[data-action=stop]").disabled,false);
assert.equal(ui.q("[data-status]").dataset.active,"false",
  "Unverified audio may not have an audible-success badge");

console.log("A1-406 mobile Start/Stop JS generation tests PASS");
