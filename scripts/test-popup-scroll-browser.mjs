import {access,readFile,writeFile,mkdtemp,rm,mkdir} from 'node:fs/promises';
import {spawn} from 'node:child_process';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {pathToFileURL} from 'node:url';
let binary;
for(const p of [process.env.CELIKOM_BROWSER_BINARY,'/usr/bin/google-chrome','/usr/bin/google-chrome-stable','/usr/bin/chromium']){if(!p)continue;try{await access(p);binary=p;break}catch{}}
if(!binary){if(process.env.REQUIRE_BROWSER_AUDIO==='1')throw Error('Chromium required');console.log('Popup scroll browser deferred to CI');process.exit(0);}
const directory=await mkdtemp(join(tmpdir(),'celikom-scroll-'));
try{
 const base=new URL('../extension/dist/unpacked/',import.meta.url);
 const css=await readFile(new URL('popup/popup.css',base),'utf8');
 const script=(await readFile(new URL('popup/scroll-spacing.js',base),'utf8')).replace(/^export /gm,'');
 let html=(await readFile(new URL('popup/popup.html',base),'utf8')).replace('<link rel="stylesheet" href="popup.css">',`<style>${css} body{width:292px}</style>`).replace('<script type="module" src="popup.js"></script>','');
 html=html.replace('</body>',`<script>${script}\n(async()=>{try{
 const resizeErrors=[];window.addEventListener('error',event=>{if(/ResizeObserver loop/.test(event.message))resizeErrors.push(event.message)});
 const check=(value,message)=>{if(!value)throw Error(message)};
 const settle=()=>new Promise(r=>setTimeout(r,250));
 const panel=document.querySelector('.account-panel'),area=document.querySelector('.account-content');
 panel.open=true;initScrollSpacing();
 const forms=[...document.querySelectorAll('.account-form')],signed=document.querySelector('[data-auth-signed]');
 for(const screen of ['login','register','verify','recovery','signed']){
  panel.dataset.authScreen=screen;forms.forEach(f=>f.hidden=true);signed.hidden=screen!=='signed';
  if(screen!=='signed'){
   const selectors={login:'[data-auth-form]',register:'[data-auth-form]',verify:'[data-auth-verify-form]',recovery:'[data-auth-recovery-form]'};
   const form=document.querySelector(selectors[screen])||forms[0];form.hidden=false;
   // Force a real inner scrollbar in each auth screen without changing its controls.
   const filler=document.createElement('p');filler.textContent='Проверка длинного сообщения. '.repeat(50);form.append(filler);
   await settle();check(area.dataset.scrollOverflow==='true','auth overflow '+screen);
   check(parseFloat(getComputedStyle(area).paddingRight)===10,'auth scrollbar gap '+screen);filler.remove();
  }else{
   const promo=document.querySelector('[data-auth-promo-panel]'),benefits=document.querySelector('[data-benefits-panel]');
   promo.hidden=false;benefits.hidden=false;promo.open=false;benefits.open=false;
   await settle();check(area.dataset.scrollOverflow==='false','short signed content no overflow');check(getComputedStyle(area).paddingRight==='0px','normal gap without scrollbar');
   promo.open=true;benefits.open=true;
   const note=document.querySelector('[data-promo-note]');note.textContent='Длинное сообщение о промокоде. '.repeat(35);
   await settle();check(area.dataset.scrollOverflow==='true','signed overflow');
   const scrollEdge=area.getBoundingClientRect().left+area.clientWidth;
   for(const selector of ['[data-auth-promo-panel] input','[data-auth-logout]']){const right=document.querySelector(selector).getBoundingClientRect().right;check(scrollEdge-right>=9,'control gap '+selector);}
   note.textContent='';promo.open=false;benefits.open=false;await settle();check(area.dataset.scrollOverflow==='false','gap removed when collapsed');
  }
  check(document.documentElement.scrollWidth<=innerWidth,'no horizontal overflow '+screen);
 }
 // Exercise reflow while account subpanels expand and collapse. These must
 // settle without errors, not merely leave the final padding looking correct.
 for(const width of [260,292,270,292]){
  document.body.style.width=width+'px';
  const promo=document.querySelector('[data-auth-promo-panel]'),benefits=document.querySelector('[data-benefits-panel]');
  promo.open=!promo.open;benefits.open=!benefits.open;await settle();
  check(document.documentElement.scrollWidth<=innerWidth,'no horizontal overflow after reflow '+width);
 }
 check(parseFloat(getComputedStyle(document.querySelector('main')).paddingRight)===16,'outer scrollbar keeps popup padding');
 document.querySelector('[data-auth-identity]').textContent='admin@example.invalid';document.querySelector('[data-auth-promo-panel]').open=true;document.querySelector('[data-promo-note]').textContent='Сообщение о промокоде. '.repeat(12);await settle();check(resizeErrors.length===0,'ResizeObserver loop errors: '+resizeErrors.length);document.body.dataset.scrollResult='pass';
 }catch(e){document.body.dataset.scrollResult=e.message}})();</script></body>`);
 const file=join(directory,'popup.html');await writeFile(file,html);
 await mkdir('dist/layout-proof',{recursive:true});
 // Use ordinary rendered frames: virtual-time timers can outrun animation
 // frames and read the previous layout, especially after hiding a long form.
 const browser=spawn(binary,['--headless=new','--no-sandbox','--disable-gpu','--window-size=340,600','--remote-debugging-port=0','--user-data-dir='+join(directory,'profile'),pathToFileURL(file).href],{stdio:['ignore','ignore','pipe']});
 browser.stderr.resume();
 const exited=new Promise(resolve=>browser.once('exit',resolve));
 let socket;
 try{
  const pause=ms=>new Promise(r=>setTimeout(r,ms));let port;
  for(let i=0;i<100&&!port;i++){try{port=(await readFile(join(directory,'profile','DevToolsActivePort'),'utf8')).split('\n')[0];}catch{}if(!port)await pause(50);}
  if(!port)throw Error('Popup scroll Chrome debug port unavailable');
  const pages=await fetch('http://127.0.0.1:'+port+'/json/list').then(r=>r.json()),page=pages.find(p=>p.type==='page');
  if(!page)throw Error('Popup scroll Chrome page unavailable');
  socket=new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((resolve,reject)=>{const timer=setTimeout(()=>reject(Error('Popup scroll Chrome connection timeout')),5000);socket.onopen=()=>{clearTimeout(timer);resolve()};socket.onerror=()=>{clearTimeout(timer);reject(Error('Popup scroll Chrome connection failed'))};});
  let id=0;const pending=new Map();
  socket.onmessage=event=>{const m=JSON.parse(event.data),entry=pending.get(m.id);if(!entry)return;pending.delete(m.id);clearTimeout(entry.timer);if(m.error)entry.reject(Error(m.error.message));else entry.resolve(m.result);};
  const call=(method,params={})=>new Promise((resolve,reject)=>{const seq=++id,timer=setTimeout(()=>{pending.delete(seq);reject(Error('Popup scroll Chrome RPC timeout: '+method))},5000);pending.set(seq,{resolve,reject,timer});socket.send(JSON.stringify({id:seq,method,params}));});
  let result;
  for(let i=0;i<200;i++){
   const r=await call('Runtime.evaluate',{expression:'document.body?.dataset.scrollResult',returnByValue:true});result=r.result.value;if(result)break;await pause(100);
  }
  if(result!=='pass')throw Error('Popup scroll spacing: '+(result||'no rendered result'));
  const shot=await call('Page.captureScreenshot',{format:'png'});await writeFile(join(process.cwd(),'dist/layout-proof/popup-scroll.png'),Buffer.from(shot.data,'base64'));
 }finally{socket?.close();browser.kill('SIGTERM');await Promise.race([exited,new Promise(r=>setTimeout(r,1500))]);if(browser.exitCode===null)browser.kill('SIGKILL');}
 console.log('Popup scrollbar spacing, repeated reflow and no ResizeObserver loop errors PASS');
}finally{await rm(directory,{recursive:true,force:true,maxRetries:5,retryDelay:100});}
