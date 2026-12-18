import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const here=dirname(fileURLToPath(import.meta.url));
const java=readFileSync(resolve(here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java"),"utf8");
const native=readFileSync(resolve(here,
  "../app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java"),"utf8");
const embedded=name=>{
  const m=java.match(new RegExp('private static final String '+name+' = ("(?:\\\\.|[^"\\\\])*");','s'));
  assert.ok(m,"Missing actual Java-embedded "+name);
  return JSON.parse(m[1]);
};
const html=embedded("ORIGINAL_HTML");
const script=embedded("NATIVE_JS");
assert.ok(html.indexOf('data-switch-note')>html.indexOf('data-action="stop"'));
assert.ok(html.indexOf('data-switch-note')<html.indexOf('data-action="add"'));
assert.match(html,/data-switch-note[^>]*role="status"[^>]*hidden/);
assert.match(native,/sameCustomerSongIdentity\(ownerStoppedCurrentSong,current\)/);
assert.match(native,/sameCustomerSongIdentity\(ownerDeferredStartSong,current\)/);
assert.match(java,/!java\.util\.Objects\.equals\(lastModeSongId,songId\)/);
assert.match(java,/publishModeState\(\);/);

const a=script.indexOf("function renderMode() {");
const b=script.indexOf("function renderCurrentSong(data) {",a);
const c=script.indexOf("function applySnapshot(x) {");
const d=script.indexOf("function openAccount()",c);
assert.ok(a>=0&&b>a&&c>b&&d>c);
const make=new Function([
  "const elements=new Map();",
  "function q(selector){if(!elements.has(selector))elements.set(selector,{textContent:'',disabled:false,hidden:true,dataset:{},style:{}});return elements.get(selector);}",
  "function text(selector,value){q(selector).textContent=String(value??'');}",
  "function show(selector,value){q(selector).hidden=!value;}",
  "function notice(){}",
  "function accountView(){}",
  "function send(){}",
  "function renderCurrentSong(){}",
  "let signed=false,enabled=false,mode='STOPPED',modeSerial=0,authScreen='login',identity='';",
  "const currentSongState={};",
  "let referralsAvailable=false;",
  script.slice(a,b),
  script.slice(c,d),
  "return {applySnapshot,q};",
].join("\n"));

const ui=make();
const snap=(mode,modeSerial,enabled=false)=>({signed:true,enabled,mode,modeSerial});
const note=()=>ui.q("[data-switch-note]");
ui.applySnapshot(snap("STOPPED_PENDING_NEXT",10));
assert.equal(note().hidden,false);
assert.equal(note().textContent,"Оригинальное звучание — со следующей композиции.");
assert.equal(ui.q("[data-status]").textContent,"Остановлено");
assert.equal(ui.q("[data-action=start]").disabled,false);
assert.equal(ui.q("[data-action=stop]").disabled,true);

// Metadata revision of SAME selected song keeps the note visible. The native
// adapter only changes mode after selected song ID change, never after revision.
ui.applySnapshot(snap("STOPPED_PENDING_NEXT",11));
assert.equal(note().hidden,false);
ui.applySnapshot(snap("STOPPED",10));
assert.equal(note().hidden,false,"An older mode callback cannot hide current note");

// Next song is observed by the native song-ID guard and emits STOPPED.
ui.applySnapshot(snap("STOPPED",12));
assert.equal(note().hidden,true);
assert.equal(note().textContent,"");

// New explicit Start may resume normal future-FileInfo patch.
ui.applySnapshot(snap("STARTING",13));
assert.equal(note().hidden,true);
ui.applySnapshot(snap("ARMED_NEXT_TRACK",14,true));
assert.equal(note().hidden,false);
assert.equal(note().textContent,"Подмена CELIKOM — со следующей композиции.");
assert.equal(ui.q("[data-status]").textContent,"Режим включён");
assert.equal(ui.q("[data-action=start]").disabled,true);
assert.equal(ui.q("[data-action=stop]").disabled,false);

// No stale warning after next song, login loss or a new explicit Stop.
ui.applySnapshot(snap("ARMED",15,true));
assert.equal(note().hidden,true);
ui.applySnapshot(snap("STOPPED_PENDING_NEXT",16));
assert.equal(note().hidden,false);
ui.applySnapshot({signed:false,enabled:false,mode:"STOPPED_PENDING_NEXT",modeSerial:17});
assert.equal(note().hidden,true);
console.log("A1-415 WebPanel next-song Stop/Start notice source JS scenarios PASS");
