import {access,readFile,writeFile,mkdtemp,rm,mkdir,cp} from 'node:fs/promises';
import {spawn} from 'node:child_process';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {pathToFileURL} from 'node:url';
let binary;
for(const p of [process.env.CELIKOM_BROWSER_BINARY,'/usr/bin/google-chrome','/usr/bin/google-chrome-stable','/usr/bin/chromium']){if(!p)continue;try{await access(p);binary=p;break}catch{}}
if(process.env.CELIKOM_BROWSER_BINARY&&binary!==process.env.CELIKOM_BROWSER_BINARY)throw Error('Requested browser binary unavailable');
if(!binary){if(process.env.REQUIRE_BROWSER_AUDIO==='1')throw Error('Chromium required');console.log('Upload recovery native check deferred to CI');process.exit(0);}
const directory=await mkdtemp(join(tmpdir(),'celikom-upload-recovery-'));
try{
 await cp('extension/dist/unpacked',join(directory,'runtime'),{recursive:true});
 const runtimeVersion=JSON.parse(await readFile(join(directory,'runtime/manifest.json'),'utf8')).version;
 const file=join(directory,'runtime/popup/popup.html');
 let html=await readFile(file,'utf8');
 html=html.replace('<script type="module" src="popup.js"></script>',`<script>
 const nativeTimeout=window.setTimeout.bind(window);
 window.setTimeout=(fn,ms,...args)=>nativeTimeout(fn,ms===30000||ms===60000?500:ms,...args);
 const state={enabled:false,phase:'STOPPED',bridge:{healthy:true},track:{id:'1944599',confidence:260,ambiguous:false,metadata:{title:'Папиросы',artist:'Зануда',durationMs:200820}}};
 let blockStart=false,blockVersion=false,finishStart,posts=0,versionReads=0;
 const access={allowed:true,source:'promo',reason:'promo_active',valid_until:null};
 window.chrome={runtime:{getURL:p=>new URL('../'+p,location.href).href,getManifest:()=>({version:'0.4.47'}),sendMessage:async m=>{
  if(m.type==='CELIKOM_STATUS_GET')return structuredClone(state);
  if(m.type==='CELIKOM_ENABLED_SET'){
   if(m.enabled&&blockStart)return new Promise(resolve=>finishStart=resolve);
   state.enabled=m.enabled;state.phase=m.enabled?'READY':'STOPPED';return structuredClone(state);
  }
  if(m.action==='track-status'){versionReads++;return blockVersion?new Promise(()=>{}):{ok:true,status:'none'};}
  if(m.action==='status')return {ok:true,available:true,signedIn:true,user:{email:'fixture@example.org'}};
  if(m.action==='entitlement'||m.action==='access-preview')return {ok:true,entitlement:access};
  if(m.action==='benefits')return {ok:true,referrals_available:false,rewards_available:true,rewards:{issuance_enabled:true,
   earned_contributions:15,earned_discount_percent:30,available_discount_percent:20,carried_discount_percent:10,
   combined_available_discount_percent:40,friend_rewards:{earned_discount_percent:50,available_discount_percent:20,carried_discount_percent:30}}};
  if(m.action==='contribution-access')return {ok:true,access_token:'a'.repeat(64)};
  return {ok:true,tickets:[]};
 }},storage:{local:{get:async()=>({}),set:async()=>{},remove:async()=>{}},session:{get:async()=>({}),set:async()=>{},remove:async()=>{}}}};
 window.fetch=async(url,options={})=>{if(options.method==='POST')posts++;return new Response(JSON.stringify(String(url).includes('/tracks/upload-status')?{status:'none'}:{baseUrl:'https://fixture.example',incident:{service:'yandex',active:false}}),{headers:{'content-type':'application/json'}});};
 </script><script type="module">
 (async()=>{try{
  await import('./popup.js');
  const wait=ms=>new Promise(resolve=>nativeTimeout(resolve,ms)),check=(v,m)=>{if(!v)throw Error(m)},q=s=>document.querySelector(s);
  const until=async(test,label)=>{for(let i=0;i<150;i++){if(test())return;await wait(20);}throw Error(label+' / '+q('[data-upload-status]').textContent+' / add='+q('[data-action=add]').textContent);};
  await wait(30);
  check(q('[data-auth-note]').hidden&&q('[data-auth-note]').textContent==='','ordinary account startup has no green welcome');
  document.body.dataset.recoveryStep='independent promo draft recovery';
  const {initPromoPanel}=await import('../auth/promo-popup.js');
  const promoMemory={},promoStorage={get:async k=>({[k]:promoMemory[k]}),set:async values=>Object.assign(promoMemory,values),remove:async k=>{delete promoMemory[k]}};
  const promoDocument=()=>{const doc=document.implementation.createHTMLDocument('Disposable promo form');doc.body.innerHTML='<details data-auth-panel><summary>Аккаунт</summary><div class="account-content"><details data-auth-promo-panel><summary>Промокод</summary><form><input maxlength="64"><button type="submit">Активировать</button></form><p data-promo-note></p></details></div></details>';return doc};
  let promoRequests=0;
  for(const partial of ['PARTIAL_CODE','']){
   const first=promoDocument(),root=first.querySelector('[data-auth-promo-panel]'),field=root.querySelector('input');
   const firstController=initPromoPanel(()=>{promoRequests++;throw Error('unexpected redemption')},{document:first,storage:promoStorage});firstController.signed(true);await firstController.ready;
   root.open=true;first.querySelector('[data-auth-panel]').open=true;field.dispatchEvent(new Event('focus'));field.value=partial;field.dispatchEvent(new Event('input'));
   const reopened=promoDocument(),next=initPromoPanel(()=>{promoRequests++;throw Error('unexpected redemption')},{document:reopened,storage:promoStorage});next.signed(true);await next.ready;
   check(reopened.querySelector('input').value===partial&&reopened.querySelector('[data-auth-promo-panel]').open&&reopened.querySelector('[data-auth-panel]').open,'partial/focused-empty promo restores real DOM independently');
   next.signed(false);check(!promoMemory['celikom-promo-work-v1'],'logout clears promo draft');
  }
  check(promoRequests===0,'restoration never redeems a promo');
  for(const action of ['account-close','promo-close','expired','completed']){
   let stamp=Date.now();const records={},store={get:async k=>({[k]:records[k]}),set:async values=>Object.assign(records,values),remove:async k=>{delete records[k]}};
   const first=promoDocument(),root=first.querySelector('[data-auth-promo-panel]'),parent=first.querySelector('[data-auth-panel]'),field=root.querySelector('input');
   const controller=initPromoPanel(async()=>({ok:true}),{document:first,storage:store,now:()=>stamp,window:new EventTarget()});controller.signed(true);await controller.ready;
   root.open=parent.open=true;field.value='KEEP_PARTIAL';field.dispatchEvent(new Event('input'));
   if(action==='account-close')parent.querySelector('summary').click();
   if(action==='promo-close')root.querySelector('summary').click();
   if(action==='expired')stamp+=45001;
   if(action==='completed'){root.querySelector('form').dispatchEvent(new Event('submit',{cancelable:true}));await wait(0);}
   const reopened=promoDocument(),again=initPromoPanel(()=>{throw Error('unexpected redeem')},{document:reopened,storage:store,now:()=>stamp,window:new EventTarget()});again.signed(true);await again.ready;
   check(!reopened.querySelector('[data-auth-panel]').open&&!reopened.querySelector('[data-auth-promo-panel]').open,'manual close/expiry/completion cannot reopen '+action);
   check(reopened.querySelector('input').value===(action==='completed'?'':'KEEP_PARTIAL'),'retain only unfinished text '+action);
  }

  document.body.dataset.recoveryStep='separate account bonus rows';
  await until(()=>!q('[data-benefits-friend-rewards]').hidden,'shared friend balance');
  const song=q('[data-benefits-rewards]'),friend=q('[data-benefits-friend-rewards]');
  check(song.textContent.split(String.fromCharCode(10)).length===4&&friend.textContent.split(String.fromCharCode(10)).length===3,'separate category rows');
  check(song.compareDocumentPosition(friend)&Node.DOCUMENT_POSITION_FOLLOWING,'friend balance follows songs');
  check(getComputedStyle(friend).whiteSpace==='pre-line'&&q('[data-benefits-total]').textContent.includes('40'),'row layout and combined bonus');
  check(!song.textContent.includes('Оплата пока недоступна'),'stale payment disclaimer removed');
  document.body.dataset.recoveryStep='picker cancel';
  q('[data-action=add]').click();await until(()=>!q('[data-upload-form]').hidden,'initial form');
  const input=q('[data-upload-file]');check(!q('[data-upload-form]').hidden,'initial form');input.dispatchEvent(new Event('cancel'));
  check(!input.disabled&&!q('[data-action=add]').disabled,'cancel keeps picker available');check(posts===0,'cancel sends no file');
  state.track.id='1944611';q('[data-action=add]').click();await until(()=>q('[data-upload-track]').value==='1944611'&&!q('[data-upload-form]').hidden,'another song');
  check(q('[data-upload-track]').value==='1944611'&&!q('[data-upload-form]').hidden,'another song opens after cancel');
  document.body.dataset.recoveryStep='pending Start/Stop';blockStart=true;
  q('[data-action=start]').click();await wait(10);check(!q('[data-action=stop]').disabled,'Stop available during Start');
  q('[data-action=stop]').click();await wait(10);finishStart({...structuredClone(state),enabled:true,phase:'READY'});await wait(10);
  check(!q('[data-action=start]').disabled&&q('[data-status]').textContent==='Остановлен','late Start cannot overwrite Stop');
  q('[data-action=start]').click();await until(()=>!q('[data-action=start]').disabled&&q('[data-access-status]').textContent.includes('Проверка не завершена'),'Start timeout');
  check(!q('[data-action=start]').disabled&&q('[data-access-status]').textContent.includes('Проверка не завершена'),'stalled Start timeout unlocks');
  blockStart=false;q('[data-action=start]').click();await until(()=>state.enabled&&q('[data-status]').textContent==='Включён · играет оригинал','fresh Start');check(state.enabled&&q('[data-status]').textContent==='Включён · играет оригинал','fresh Start works');
  state.phase='PREPARING';state.preparation={stage:'loading',elapsedMs:10001};
  await until(()=>q('[data-action=start]').disabled&&q('[data-action=start]').textContent==='Старт'&&q('[data-status]').textContent==='Загружаем аудио…','slow preparation preserves progress');
  state.phase='ERROR';state.preparation=null;state.replacementError='remote-stream-network';
  await until(()=>!q('[data-action=start]').disabled&&q('[data-action=start]').textContent==='Повторить','real failure exposes Retry');
  delete state.replacementError;
  q('[data-action=start]').click();await until(()=>state.phase==='READY'&&q('[data-status]').textContent==='Включён · играет оригинал','manual retry takes effect');
  q('[data-action=stop]').click();await wait(20);
  document.body.dataset.recoveryStep='version timeout';const beforeStall=versionReads;blockVersion=true;state.track.id='1944612';await until(()=>versionReads>beforeStall,'version request starts');
  await wait(600);check(q('[data-version-status]').textContent==='Версия песни CELIKOM ещё не загружена','stalled catalog request never replaces playback-source label');
  const beforeFresh=versionReads;blockVersion=false;state.track.id='1944613';await until(()=>versionReads>beforeFresh&&q('[data-version-status]').textContent==='Версия песни CELIKOM ещё не загружена','fresh version request resumes with source label preserved');
  check(posts===0,'no unintended POST');
  document.body.dataset.recoveryStep='native connection return';
  const storageListeners=new Set(),runtimeListeners=new Set(),hints=[],stored={enabled:true,testTrackId:''};
  const previousSend=chrome.runtime.sendMessage;
  chrome.runtime.getManifest=()=>({version:'${runtimeVersion}'});
  chrome.runtime.onMessage={addListener:fn=>runtimeListeners.add(fn),removeListener:fn=>runtimeListeners.delete(fn)};
  chrome.storage.onChanged={addListener:fn=>storageListeners.add(fn),removeListener:fn=>storageListeners.delete(fn)};
  chrome.storage.local.get=async()=>({...stored});
  chrome.runtime.sendMessage=async m=>{
   if(m.type==='CELIKOM_CONTEXT_PING')return {ok:true,version:'${runtimeVersion}'};
   if(m.type==='CELIKOM_RECOVERY_HINT'){hints.push(m.reason);return {ok:true,rechecking:true};}
   if(m.type==='CELIKOM_API_RESOLVE')return {ok:true,configured:true,asset:{found:false,retryAfterMs:60000}};
   if(m.type==='CELIKOM_API_EVENT')return {ok:true};
   return previousSend(m);
  };
  await import('../player/main-world-bundle.js');await import('../content/controller-bundle.js');
  const controller=window.__CELIKOM_CONTENT_CONTROLLER_V2__;
  await until(()=>controller?.bridge.isHealthy()&&hints.includes('document'),'content bridge startup');
  controller.engine.manualBypass={trackId:'1944599'};
  window.dispatchEvent(new Event('online'));await until(()=>hints.includes('online'),'online return hint');await wait(20);
  document.dispatchEvent(new Event('visibilitychange'));await until(()=>hints.includes('visible'),'visible return hint');
  check(controller.engine.manualBypass.trackId==='1944599','network return preserves Original bypass');
  stored.enabled=false;for(const fn of storageListeners)fn({enabled:{newValue:false}},'local');await wait(20);
  const stoppedHints=hints.length;window.dispatchEvent(new Event('online'));document.dispatchEvent(new Event('visibilitychange'));await wait(50);
  check(!controller.engine.enabled&&hints.length===stoppedHints,'native return cannot undo explicit Stop');
  document.body.dataset.recoveryStep='native original media causal diagnostics';
  const probe=new Audio();probe.src=new URL('../assets/test-audio.mp3',location.href).href;probe.load();
  await until(()=>probe.readyState>=2,'native probe ready');await probe.play();probe.pause();probe.load();
  await until(()=>controller.getDiagnostics().mediaCausality?.some(row=>row.event==='call:pause'),'causal chain exported');
  const causal=controller.getDiagnostics().mediaCausality;
  check(causal.some(row=>row.event==='call:play')&&causal.some(row=>row.event==='call:load'),'native play/load caller chain');
  check(causal.every(row=>!JSON.stringify(row).includes('test-audio.mp3')&&!JSON.stringify(row).includes('file:')),'no raw audio or script URL in causal chain');
  probe.pause();probe.removeAttribute('src');probe.load();
  controller.destroy();window.__CELIKOM_MAIN_BRIDGE_V1__.destroy();
  document.body.dataset.recoveryResult='pass';
 }catch(e){document.body.dataset.recoveryResult=e.message}})();
 </script>`);
 await writeFile(file,html);await mkdir('dist/layout-proof',{recursive:true});
 const browser=spawn(binary,['--headless=new','--allow-file-access-from-files','--no-sandbox','--disable-gpu','--autoplay-policy=no-user-gesture-required','--window-size=420,600','--remote-debugging-port=0','--user-data-dir='+join(directory,'profile'),pathToFileURL(file).href],{stdio:['ignore','ignore','pipe']});
 const exited=new Promise(resolve=>browser.once('exit',resolve));
 let socket;
 try{
  const pause=ms=>new Promise(r=>setTimeout(r,ms));let port;
  for(let i=0;i<100&&!port;i++){try{port=(await readFile(join(directory,'profile','DevToolsActivePort'),'utf8')).split('\n')[0];}catch{}if(!port)await pause(50);}
  if(!port)throw Error('Chrome debug port unavailable');
  const pages=await fetch('http://127.0.0.1:'+port+'/json/list').then(r=>r.json());const page=pages.find(x=>x.type==='page');if(!page)throw Error('Chrome page unavailable');
  socket=new WebSocket(page.webSocketDebuggerUrl);await new Promise((resolve,reject)=>{socket.onopen=resolve;socket.onerror=reject;});
  let id=0;const pending=new Map();socket.onmessage=event=>{const m=JSON.parse(event.data);if(pending.has(m.id)){const {resolve,reject}=pending.get(m.id);pending.delete(m.id);if(m.error)reject(Error(m.error.message));else resolve(m.result);}};
  const call=(method,params={})=>new Promise((resolve,reject)=>{const seq=++id;pending.set(seq,{resolve,reject});socket.send(JSON.stringify({id:seq,method,params}));});
  let state;
  for(let i=0;i<200;i++){
   const r=await call('Runtime.evaluate',{expression:'JSON.stringify({result:document.body?.dataset.recoveryResult,step:document.body?.dataset.recoveryStep})',returnByValue:true});
   state=JSON.parse(r.result.value||'{}');if(state.result)break;await pause(100);
  }
  if(state?.result!=='pass')throw Error('Upload recovery browser: '+(state?.result||'no result at '+state?.step));
  const shot=await call('Page.captureScreenshot',{format:'png'});await writeFile(join(process.cwd(),'dist/layout-proof/upload-recovery.png'),Buffer.from(shot.data,'base64'));
 }finally{socket?.close();browser.kill('SIGTERM');await Promise.race([exited,new Promise(resolve=>setTimeout(resolve,1500))]);}
 console.log('Native promo recovery PASS: short return, parent/promo manual collapse,45s expiry, completed activation, no repeated requests or passive welcome');
 console.log('Native original-media diagnostics PASS: actual audio play/pause/load exported through MAIN/ISOLATED without raw source URLs');
 console.log('Native popup recovery: cancelled picker, another song, pending Start/Stop, stale reply, deadline unlock, fresh retry and actual content online/visible return with Stop/Original preservation PASS');
}finally{await rm(directory,{recursive:true,force:true,maxRetries:5,retryDelay:100});}
