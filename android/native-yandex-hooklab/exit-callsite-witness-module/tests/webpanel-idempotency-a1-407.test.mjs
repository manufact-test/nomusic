import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { resolve, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const here=dirname(fileURLToPath(import.meta.url));
const java=readFileSync(resolve(here,
  "../app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java"),"utf8");
const literal=java.match(/private static final String NATIVE_JS = ("(?:\\.|[^"\\])*");/s);
assert.ok(literal,"Actual Java-embedded JS must be extracted");
const script=JSON.parse(literal[1]);
const helpers=script.slice(script.indexOf("const q="),script.indexOf("let signed="));
const render=script.slice(script.indexOf("function renderMode() {"),
  script.indexOf("function openAccount()"));
assert.ok(helpers.includes("const text=")&&render.includes("function renderCurrentSong"));

const build=new Function(`
 let writes=0;
 const tracked=new Map();
 function element(selector){
   let el=tracked.get(selector);if(el)return el;
   const obj={attributes:{}, getAttribute(name){return this.attributes[name]??null;},
      setAttribute(name,value){if(this.attributes[name]!==String(value)){writes++;
       this.attributes[name]=String(value);}}};
   for(const [key,initial] of [["textContent",""],["hidden",false],["disabled",false]]){
     let val=initial;Object.defineProperty(obj,key,{get(){return val;},
       set(v){writes++;val=v;},configurable:true});
   }
   for(const key of ["dataset","style"]){
     const values={};obj[key]=new Proxy(values,{set(target,prop,value){
       writes++;target[prop]=value;return true;}});
   }
   tracked.set(selector,obj);return obj;
 }
 const document={querySelector:element,querySelectorAll:()=>[]};
 const window={Celikom:{post(){}}};
 ${helpers}
 let signed=true, enabled=true, mode="STOPPED",modeSerial=0,authScreen="signed",
     identity="", chosen=false,uploading=false,referralsAvailable=false;
 let currentSongState={hasTrack:false,id:"",trackId:"",revision:0,ownerEpoch:0,stateSequence:0,
   signed:false,versionStatus:"unknown",connectionStatus:"original",
   playbackStatus:"unknown",connectionLabel:"Отключено",versionLabel:"",
   canSuggest:false,canUpload:false};
 function maybeOpenNotificationUpload(){}
 function maybeOpenNotificationSuggest(){}
 ${render}
 return {renderCurrentSong,applySnapshot,element,writes:()=>writes,
   get state(){return currentSongState;}};
`);
const ui=build();
ui.element("[data-upload-panel]").hidden=true;
ui.element("[data-suggest-panel]").hidden=true;
const base={hasTrack:true,id:"session-1",trackId:"12345",revision:3,ownerEpoch:4,
 stateSequence:1,signed:true,title:"Наша песня",artist:"Исполнитель",duration:"03:10",
 versionStatus:"none",versionStatusRefreshing:false,versionLabel:"Версия ещё не загружена",
 connectionStatus:"working",playbackStatus:"playing",connectionLabel:"Работает",
 canSuggest:true,canUpload:true};
ui.renderCurrentSong(base);
assert.equal(ui.element("[data-action=add]").disabled,false);
const before=ui.writes();
ui.renderCurrentSong({...base,stateSequence:2});
assert.equal(ui.writes(),before,"Same song rendering twice must do zero DOM writes");
assert.equal(ui.state.stateSequence,2,"Fresh sequence is retained even without rendering");

const trackBefore=ui.element("[data-track]").textContent;
ui.applySnapshot({signed:true,enabled:true,mode:"ARMED",modeSerial:5});
assert.equal(ui.element("[data-track]").textContent,trackBefore,
  "Mode update must preserve current-song display");
assert.equal(ui.element("[data-status]").textContent,"Доступ активен");
assert.equal(ui.element("[data-status]").dataset.active,"false",
  "Unverified audio must not present an active replacement badge");
assert.equal(ui.element("[data-action=start]").disabled,true,
  "An already enabled control must not reprepare an open original source");

ui.renderCurrentSong({...base,stateSequence:3,versionStatus:"checking",
 versionStatusRefreshing:true,canSuggest:false,canUpload:false});
assert.equal(ui.element("[data-action=add]").hidden,false);
assert.equal(ui.element("[data-action=suggest]").hidden,false);
assert.equal(ui.element("[data-action=add]").disabled,true);
assert.equal(ui.element("[data-action=suggest]").disabled,true);
ui.renderCurrentSong({...base,id:"session-2",revision:4,stateSequence:4,
 versionStatus:"unknown",canSuggest:false,canUpload:false});
assert.equal(ui.element("[data-track]").textContent,trackBefore);
assert.equal(ui.element("[data-action=add]").disabled,true);
ui.applySnapshot({signed:true,enabled:false,mode:"STOPPED_STREAM_UNVERIFIED",modeSerial:6});
assert.doesNotMatch(java,/data-stream-warning|\.stream-warning|Новые подмены отключены/,
  "Stop must not inject an orange warning banner into the customer panel");
assert.equal(ui.element("[data-status]").textContent,"Остановлено");
console.log("A1-407 live embedded JS idempotent-UI and safe-checking checks PASS");
