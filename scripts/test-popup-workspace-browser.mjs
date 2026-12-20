import {access,readFile,writeFile,mkdtemp,rm,cp} from 'node:fs/promises';
import {spawn} from 'node:child_process';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
let binary=process.env.CELIKOM_BROWSER_BINARY;
if(!binary)throw Error('Explicit Chrome for Testing binary required for installed workspace regression');
await access(binary);
const directory=await mkdtemp(join(tmpdir(),'celikom-workspace-')),runtime=join(directory,'runtime');
let browser;const sockets=[];let currentStep='setup';
const pause=ms=>new Promise(r=>setTimeout(r,ms));
function check(value,label){if(!value)throw Error('Workspace: '+label)}
async function until(test,label){for(let i=0;i<100;i++){const value=await test();if(value)return value;await pause(100)}throw Error('Workspace timeout: '+label)}
async function connect(url){
 const socket=new WebSocket(url);sockets.push(socket);
 await new Promise((resolve,reject)=>{const timer=setTimeout(()=>reject(Error('Workspace connect timeout')),5000);socket.onopen=()=>{clearTimeout(timer);resolve()};socket.onerror=()=>{clearTimeout(timer);reject(Error('Workspace connect failed'))};});
 let id=0;const pending=new Map();
 socket.onmessage=event=>{const m=JSON.parse(event.data),p=pending.get(m.id);if(!p)return;pending.delete(m.id);clearTimeout(p.timer);if(m.error)p.reject(Error(m.error.message));else p.resolve(m.result)};
 return (method,params={})=>new Promise((resolve,reject)=>{const seq=++id,timer=setTimeout(()=>{pending.delete(seq);reject(Error('Workspace RPC timeout '+method+' at '+currentStep))},10000);pending.set(seq,{resolve,reject,timer});socket.send(JSON.stringify({id:seq,method,params}));});
}
async function evaluate(call,expression){currentStep=expression.slice(0,160);const r=await call('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true,userGesture:true});if(r.exceptionDetails)throw Error('Workspace evaluation: '+r.exceptionDetails.text+' '+(r.exceptionDetails.exception?.description||''));return r.result.value}
try{
 await cp('extension/dist/unpacked',runtime,{recursive:true});
 const manifest=JSON.parse(await readFile(join(runtime,'manifest.json'),'utf8'));
 // A fresh disposable extension/profile: no real account, Yandex tab or network.
 manifest.background.service_worker='background/workspace-fixture.js';manifest.content_scripts=[];manifest.host_permissions=[];manifest.web_accessible_resources=[];
 await writeFile(join(runtime,'manifest.json'),JSON.stringify(manifest));
 await writeFile(join(runtime,'fixture-away.html'),'<!doctype html><title>Copy code fixture</title><p>Another window for copying text.</p>');
 await writeFile(join(runtime,'fixture-harness.html'),'<!doctype html><title>Workspace fixture</title><script type="module" src="fixture-harness.js"></script>');
 await writeFile(join(runtime,'fixture-harness.js'),"import {createPopupWorkspace} from './background/popup-workspace.js';let workspace=createPopupWorkspace(chrome);const host=await chrome.windows.getCurrent();globalThis.fixtureOpen=()=>workspace.open({windowId:host.id});globalThis.fixtureRestart=()=>{workspace=createPopupWorkspace(chrome)};");
 await writeFile(join(runtime,'fixture-network.js'),`window.fixturePosts=0;window.fetch=async(url,options={})=>{if(options.method==='POST'){window.fixturePosts++;throw Error('Unexpected fixture POST')}return new Response(JSON.stringify(String(url).includes('config.json')?{baseUrl:'https://fixture.example'}:String(url).includes('upload-status')?{status:'none'}:{incident:{service:'yandex',active:false}}),{headers:{'content-type':'application/json'}})};`);
 let html=await readFile(join(runtime,'popup/popup.html'),'utf8');html=html.replace('<script type="module" src="popup.js"></script>','<script src="../fixture-network.js"></script><script type="module" src="popup.js"></script>');
 await writeFile(join(runtime,'popup/popup.html'),html);
 await writeFile(join(runtime,'background/workspace-fixture.js'),`import {createPopupWorkspace} from './popup-workspace.js';
 let workspace=createPopupWorkspace(chrome),signed=false;globalThis.fixtureCalls={register:0,verify:0};
 globalThis.fixtureOpen=()=>workspace.open();globalThis.fixtureRestart=()=>{workspace=createPopupWorkspace(chrome)};
 chrome.action.onClicked.addListener(tab=>{void workspace.open(tab)});
 const state={enabled:false,phase:'STOPPED',bridge:{healthy:true},track:{id:'1944599',confidence:260,metadata:{title:'Fixture song',artist:'Fixture',durationMs:180000}}};
 const entitlement={allowed:true,source:'promo',reason:'promo_active',valid_until:null};
 chrome.runtime.onMessage.addListener((m,s,reply)=>{
  if(m.type==='fixture-stats')reply(globalThis.fixtureCalls);
  else if(m.type==='CELIKOM_STATUS_GET')reply(state);
  else if(m.type==='CELIKOM_ADD_TRACK_OPENED')reply({ok:true});
  else if(m.type==='CELIKOM_AUTH'){
   if(m.action==='status')reply({ok:true,available:true,signedIn:signed,user:signed?{email:'fixture@example.invalid'}:undefined});
   else if(m.action==='referral-settings')reply({ok:true,enabled:true});
   else if(m.action==='register'){globalThis.fixtureCalls.register++;reply({ok:true,verification_required:true,email:m.email})}
   else if(m.action==='verify-email'){globalThis.fixtureCalls.verify++;signed=true;reply({ok:true,user:{email:'fixture@example.invalid'}})}
   else if(['entitlement','access-preview'].includes(m.action))reply({ok:true,entitlement});
   else if(m.action==='track-status')reply({ok:true,status:'none'});
   else if(m.action==='benefits')reply({ok:true,referrals_available:false,rewards_available:false});
   else if(m.action==='contribution-access')reply({ok:true,access_token:'a'.repeat(64)});
   else reply({ok:true,tickets:[]});
  }else reply({ok:true});return false;
 });`);
 browser=spawn(binary,['--headless=new','--no-sandbox','--disable-gpu','--disable-background-timer-throttling','--disable-backgrounding-occluded-windows','--disable-renderer-backgrounding','--remote-debugging-port=0','--user-data-dir='+join(directory,'profile'),'--disable-extensions-except='+runtime,'--load-extension='+runtime,'about:blank'],{stdio:['ignore','ignore','pipe']});browser.stderr.resume();
 const port=await until(async()=>{try{return (await readFile(join(directory,'profile','DevToolsActivePort'),'utf8')).split('\n')[0]}catch{return null}},'debug port');
 const targets=()=>fetch('http://127.0.0.1:'+port+'/json/list').then(r=>r.json());
 const worker=await until(async()=> (await targets()).find(t=>t.type==='service_worker'&&t.url.endsWith('/background/workspace-fixture.js')),'installed extension worker');
 const extensionOrigin=new URL(worker.url).origin==='null'?worker.url.slice(0,worker.url.indexOf('/background/')):new URL(worker.url).origin;
 // Exercise the real extension APIs from an owned extension page. A worker
 // target can be advertised before its module's evaluation context is ready.
 const harness=await until(async()=> (await targets()).find(t=>t.type==='page'),'harness target');
 const workerCall=await connect(harness.webSocketDebuggerUrl);
 await workerCall('Page.navigate',{url:extensionOrigin+'/fixture-harness.html'});
 await until(()=>evaluate(workerCall,"typeof globalThis.fixtureOpen==='function'"),'extension harness initialized');
 const open=()=>evaluate(workerCall,'globalThis.fixtureOpen()');
 const first=await evaluate(workerCall,'chrome.windows.getCurrent().then(w=>w.id)');await open();console.log('Workspace native: opened browser side panel');
 async function page(){const t=await until(async()=> (await targets()).find(t=>t.url===extensionOrigin+'/popup/popup.html'),'workspace page');return connect(t.webSocketDebuggerUrl)}
 let ui=await page();
 await until(()=>evaluate(ui,`document.querySelector('[data-auth-panel]')?.dataset.authScreen==='login'`),'auth ready');console.log('Workspace native: account ready');
 await evaluate(ui,`document.querySelector('[data-auth-panel]').open=true;document.querySelector('[data-auth-mode]').click();document.querySelector('[data-auth-email]').value='fixture@example.invalid';document.querySelector('[data-auth-password]').value='workspace-private-password';document.querySelector('[data-auth-referral]').value='A'.repeat(32);window.fixtureMarker='same-document';true`);
 await until(()=>evaluate(ui,`!document.querySelector('[data-auth-referral-field]').hidden`),'referral field');
 check(await evaluate(ui,`(()=>{const t=document.querySelector('[data-auth-referral-field] span').getBoundingClientRect(),i=document.querySelector('[data-auth-referral]').getBoundingClientRect();return i.top>=t.bottom+6})()`),'referral label above input');
 const away=await evaluate(workerCall,`chrome.windows.create({url:chrome.runtime.getURL('fixture-away.html'),type:'normal',focused:true}).then(w=>w.id)`);
 await evaluate(workerCall,`chrome.windows.update(${first},{focused:true})`);await evaluate(workerCall,'globalThis.fixtureRestart()');await open();
 check(await evaluate(ui,`window.fixtureMarker==='same-document'&&document.querySelector('[data-auth-panel]').dataset.authScreen==='register'&&document.querySelector('[data-auth-password]').value==='workspace-private-password'&&document.querySelector('[data-auth-referral]').value==='A'.repeat(32)`),'registration retains step, password and referral while copying elsewhere');console.log('Workspace native: registration retained after focus switch');
 check(await evaluate(workerCall,"chrome.runtime.sendMessage({type:'fixture-stats'}).then(c=>c.register===0)"),'focus restoration never submits registration');
 await evaluate(ui,`document.querySelector('[data-auth-form]').requestSubmit();true`);
 await until(()=>evaluate(ui,`document.querySelector('[data-auth-panel]').dataset.authScreen==='verify'`),'verification step');
 await ui('Page.reload');ui=await page();
 await until(()=>evaluate(ui,`document.querySelector('[data-auth-panel]').dataset.authScreen==='verify'`),'pending verification after explicit close');
 check(await evaluate(ui,`(()=>{const n=document.querySelector('[data-auth-note]');return n.textContent.includes(String.fromCharCode(10)+'Для'+String.fromCharCode(160)+'повторной')&&n.textContent.includes('с'+String.fromCharCode(160)+'паролем')&&getComputedStyle(n).whiteSpace==='pre-line'})()`),'verification new line and Russian typography');console.log('Workspace native: verification typography and referral geometry pass');
 check(await evaluate(workerCall,`Promise.all([chrome.storage.local.get(null),chrome.storage.session.get(null)]).then(s=>!JSON.stringify(s).includes('workspace-private-password'))`),'password never persisted');
 await evaluate(ui,`document.querySelector('[data-auth-code]').value='123456';document.querySelector('[data-auth-verify-form]').requestSubmit();true`);
 await until(()=>evaluate(ui,`document.querySelector('[data-auth-panel]').dataset.authScreen==='signed'`),'signed screen');
 await evaluate(ui,`document.querySelector('[data-auth-promo-panel]').open=true;document.querySelector('[data-auth-promo-panel] input').value='FIXTURE-CODE';document.querySelector('[data-support-panel]').open=true;document.querySelector('[data-support-description]').value='Unfinished support text';document.querySelector('[data-support-description]').dispatchEvent(new Event('input',{bubbles:true}));document.querySelector('[data-action=add]').click();true`);
 await until(()=>evaluate(ui,`!document.querySelector('[data-upload-form]').hidden`),'upload form');
 const documentNode=await ui('DOM.getDocument');const fileInput=await ui('DOM.querySelector',{nodeId:documentNode.root.nodeId,selector:'[data-upload-file]'});
 await ui('DOM.setFileInputFiles',{nodeId:fileInput.nodeId,files:[join(runtime,'assets/test-audio.mp3')]});
 await evaluate(ui,`document.querySelector('[data-action=suggest]').click();window.fixtureMarker='forms-and-file';true`);
 await until(()=>evaluate(ui,`!document.querySelector('[data-suggest-panel]').hidden`),'suggestion form');
 await evaluate(workerCall,`chrome.windows.update(${away},{focused:true})`);await evaluate(workerCall,`chrome.windows.update(${first},{focused:true})`);await open();
 check(await evaluate(ui,`window.fixtureMarker==='forms-and-file'&&document.querySelector('[data-upload-file]').files.length===1&&document.querySelector('[data-auth-promo-panel] input').value==='FIXTURE-CODE'&&document.querySelector('[data-support-description]').value==='Unfinished support text'&&!document.querySelector('[data-suggest-panel]').hidden`),'upload file, promo, support and suggestion survive leaving the window');
 check(await evaluate(workerCall,`chrome.windows.getAll({populate:true,windowTypes:['popup']}).then(ws=>ws.filter(w=>w.tabs?.some(t=>t.url===chrome.runtime.getURL('popup/popup.html'))).length===0)`),'no detached extension window exists');
 check(await evaluate(ui,`!document.querySelector('[data-upload-rights]').checked&&window.fixturePosts===0`),'focus never grants rights or sends a form');
 check(await evaluate(workerCall,"chrome.runtime.sendMessage({type:'fixture-stats'}).then(c=>c.register===1&&c.verify===1)"),'requests are never repeated on focus');
 await evaluate(workerCall,`chrome.windows.remove(${away});true`);
 console.log('Installed Chrome side panel PASS: no detached window, worker restart, retained registration/password/referral/file/promo/support/suggestion, label geometry, code-note typography and no duplicate submissions');
}finally{
 for(const socket of sockets)socket.close();
 if(browser){const exited=new Promise(r=>browser.once('exit',r));browser.kill('SIGTERM');await Promise.race([exited,pause(1500)]);if(browser.exitCode===null)browser.kill('SIGKILL');}
 await rm(directory,{recursive:true,force:true,maxRetries:5,retryDelay:100});
}
