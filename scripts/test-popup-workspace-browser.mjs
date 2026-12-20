// Real DOM is destroyed/recreated; synthetic chrome.storage.session adapter
// survives that document lifecycle. No real account, mail or network is used.
import {access,readFile,writeFile,mkdtemp,rm,cp} from 'node:fs/promises';
import {spawn} from 'node:child_process';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {pathToFileURL} from 'node:url';
const binary=process.env.CELIKOM_BROWSER_BINARY;if(!binary)throw Error('Explicit Chrome binary required');await access(binary);
const dir=await mkdtemp(join(tmpdir(),'celikom-popup-draft-')),runtime=join(dir,'runtime');let browser,socket;
const pause=ms=>new Promise(r=>setTimeout(r,ms));
function check(value,label){if(!value)throw Error('Popup draft: '+label)}
try{
 await cp('extension/dist/unpacked',runtime,{recursive:true});
 const file=join(runtime,'popup/popup.html'),url=pathToFileURL(file).href;
 let html=await readFile(file,'utf8');
 const mock=`
 const read=k=>JSON.parse(sessionStorage.getItem('fixture:'+k)||'null'),write=(k,v)=>sessionStorage.setItem('fixture:'+k,JSON.stringify(v));
 const storage={get:async k=>({[k]:read(k)}),set:async values=>{for(const [k,v]of Object.entries(values))write(k,v)},remove:async k=>sessionStorage.removeItem('fixture:'+k)};
 window.chrome={storage:{local:storage,session:storage},runtime:{getURL:p=>new URL('../'+p,location.href).href,getManifest:()=>({version:'0.4.114',permissions:['offscreen']}),sendMessage:async m=>{
  if(m.type==='CELIKOM_STATUS_GET')return {enabled:false,phase:'STOPPED',bridge:{healthy:true},track:{id:'1944599',confidence:260,metadata:{title:'Fixture',artist:'Fixture',durationMs:180000}}};
  if(m.action==='status')return {ok:true,available:true,signedIn:read('signed')===true,user:{email:'fixture@example.invalid'}};
  if(m.action==='referral-settings')return {ok:true,enabled:true};
  if(m.action==='register'){write('registers',(read('registers')||0)+1);return {ok:true,verification_required:true,email:m.email}}
  if(m.action==='verify-email'){write('signed',true);return {ok:true,user:{email:'fixture@example.invalid'}}}
  if(['entitlement','access-preview'].includes(m.action))return {ok:true,entitlement:{allowed:true,source:'promo',reason:'promo_active',valid_until:null}};
  if(m.action==='track-status')return {ok:true,status:'none'};
  if(m.action==='benefits')return {ok:true,referrals_available:false,rewards_available:false};
  return {ok:true};
 }}};
 window.fetch=async(url,options={})=>{if(options.method==='POST')throw Error('Unexpected POST');return new Response(JSON.stringify(String(url).includes('config.json')?{baseUrl:'https://fixture.example'}:String(url).includes('upload-status')?{status:'none'}:{incident:{service:'yandex',active:false}}),{headers:{'content-type':'application/json'}})};
 `;
 html=html.replace('<script type="module" src="popup.js"></script>','<script>'+mock+'</script><script type="module" src="popup.js"></script>');await writeFile(file,html);
 browser=spawn(binary,['--headless=new','--no-sandbox','--disable-gpu','--allow-file-access-from-files','--remote-debugging-port=0','--user-data-dir='+join(dir,'profile'),url],{stdio:['ignore','ignore','pipe']});browser.stderr.resume();
 let port;for(let i=0;i<100&&!port;i++){try{port=(await readFile(join(dir,'profile/DevToolsActivePort'),'utf8')).split('\n')[0]}catch{}if(!port)await pause(50)}check(port,'debug port');
 const targets=await fetch('http://127.0.0.1:'+port+'/json/list').then(r=>r.json());const target=targets.find(t=>t.type==='page');check(target,'page');
 socket=new WebSocket(target.webSocketDebuggerUrl);await new Promise((resolve,reject)=>{socket.onopen=resolve;socket.onerror=reject});
 let step='initial document';let id=0;const pending=new Map();socket.onmessage=event=>{const m=JSON.parse(event.data),p=pending.get(m.id);if(!p)return;pending.delete(m.id);clearTimeout(p.timer);m.error?p.reject(Error(m.error.message)):p.resolve(m.result)};
 const call=(method,params={})=>new Promise((resolve,reject)=>{const seq=++id,timer=setTimeout(()=>reject(Error('CDP timeout '+method+' at '+step)),10000);pending.set(seq,{resolve,reject,timer});socket.send(JSON.stringify({id:seq,method,params}))});
 const evaluate=async expression=>{step=expression.slice(0,120);const r=await call('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:false});if(r.exceptionDetails)throw Error(r.exceptionDetails.exception?.description||r.exceptionDetails.text);return r.result.value};
 const until=async(expression,label)=>{for(let i=0;i<100;i++){if(await evaluate(expression))return;await pause(50)}throw Error('Popup draft timeout '+label)};
 const reopen=async()=>{await call('Page.navigate',{url:'about:blank'});await call('Page.navigate',{url});await until(`!!document.querySelector('[data-auth-panel]')?.dataset.authScreen`,'reopened document')};
 await until(`document.querySelector('[data-auth-panel]')?.dataset.authScreen==='login'`,'login');
 await evaluate(`document.querySelector('[data-auth-panel]').open=true;document.querySelector('[data-auth-mode]').click();for(const [name,value]of Object.entries({email:'fixture@example.invalid',password:'synthetic-password-123',referral:'AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA'})){const n=document.querySelector('[data-auth-'+name+']');n.value=value;n.dispatchEvent(new Event('input',{bubbles:true}))}true`);
 await until(`JSON.parse(sessionStorage.getItem('fixture:celikom-auth-work-v1')||'null')?.value?.fields?.password==='synthetic-password-123'`,'registration saved');
 await reopen();await until(`document.querySelector('[data-auth-panel]')?.dataset.authScreen==='register'`,'registration restored');
 check(await evaluate(`document.querySelector('[data-auth-password]').value==='synthetic-password-123'&&document.querySelector('[data-auth-referral]').value==='A'.repeat(32)&&document.querySelector('[data-auth-panel]').open&&JSON.parse(sessionStorage.getItem('fixture:registers')||'0')===0`),'password/referral/step restored without submit');
 await evaluate(`document.querySelector('[data-auth-form]').requestSubmit();true`);await until(`document.querySelector('[data-auth-panel]').dataset.authScreen==='verify'`,'verify');
 await evaluate(`const n=document.querySelector('[data-auth-code]');n.value='123456';n.dispatchEvent(new Event('input',{bubbles:true}));true`);
 await reopen();await until(`document.querySelector('[data-auth-panel]').dataset.authScreen==='verify'&&document.querySelector('[data-auth-code]').value==='123456'`,'verification restored');
 check(await evaluate(`JSON.parse(sessionStorage.getItem('fixture:registers'))===1`),'reopen never resends registration/code');
 await evaluate(`document.querySelector('[data-auth-verify-form]').requestSubmit();true`);await until(`document.querySelector('[data-auth-panel]').dataset.authScreen==='signed'`,'signed');
 check(await evaluate(`!document.querySelector('[data-auth-note]').textContent.includes('пробн')&&!sessionStorage.getItem('fixture:celikom-auth-work-v1')`),'universal welcome and completed auth secret cleanup');
 await evaluate(`document.querySelector('[data-auth-panel]').open=true;document.querySelector('[data-auth-promo-panel]').open=true;const p=document.querySelector('[data-auth-promo-panel] input');p.value='UNFINISHED-CODE';p.dispatchEvent(new Event('input',{bubbles:true}));document.querySelector('[data-support-panel]').open=true;const s=document.querySelector('[data-support-description]');s.value='Unfinished support text';s.dispatchEvent(new Event('input',{bubbles:true}));document.querySelector('[data-action=add]').click();true`);
 await until(`!document.querySelector('[data-upload-form]').hidden`,'upload form');
 const doc=await call('DOM.getDocument'),input=await call('DOM.querySelector',{nodeId:doc.root.nodeId,selector:'[data-upload-file]'});
 await call('DOM.setFileInputFiles',{nodeId:input.nodeId,files:[join(runtime,'assets/test-audio.mp3')]});
 await until(`!!JSON.parse(sessionStorage.getItem('fixture:celikom-popup-work-v1')||'null')?.value?.upload?.fileId`,'selected file saved');
 await reopen();await until(`document.querySelector('[data-upload-file]').files.length===1`,'file restored');
 check(await evaluate(`document.querySelector('[data-auth-promo-panel] input').value==='UNFINISHED-CODE'&&document.querySelector('[data-support-description]').value==='Unfinished support text'&&document.querySelector('[data-auth-promo-panel]').open&&document.querySelector('[data-support-panel]').open&&!document.querySelector('[data-upload-panel]').hidden&&!document.querySelector('[data-upload-rights]').checked`),'promo/support/file retain user work without granting rights');
 await evaluate(`for(const selector of ['[data-auth-promo-panel] input','[data-support-description]']){const n=document.querySelector(selector);n.value='';n.dispatchEvent(new Event('input',{bubbles:true}))}const f=document.querySelector('[data-upload-file]');f.value='';f.dispatchEvent(new Event('change',{bubbles:true}));true`);
 await until(`!sessionStorage.getItem('fixture:celikom-popup-work-v1')`,'empty draft cleared');
 await reopen();await until(`document.querySelector('[data-auth-panel]').dataset.authScreen==='signed'`,'empty signed screen');
 check(await evaluate(`!document.querySelector('[data-auth-promo-panel]').open&&!document.querySelector('[data-support-panel]').open`),'empty sections do not force restoration');
 console.log('Native popup edited-work recovery PASS: destroyed/recreated document, registration/password/referral/code, promo/support/file, no repeated submissions and no empty-section restoration');
}finally{
 socket?.close();if(browser){const exited=new Promise(r=>browser.once('exit',r));browser.kill('SIGTERM');await Promise.race([exited,pause(1500)]);if(browser.exitCode===null)browser.kill('SIGKILL')}
 await rm(dir,{recursive:true,force:true,maxRetries:5,retryDelay:100});
}
