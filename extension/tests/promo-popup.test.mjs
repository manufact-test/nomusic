import test from 'node:test';
import assert from 'node:assert/strict';
import { initPromoPanel } from '../dist/unpacked/auth/promo-popup.js';
import { accessLabel } from '../dist/unpacked/auth/access-status.js';
function fixture() {
 const handlers={},events=[];
 const form={addEventListener:(name,fn)=>handlers[name]=fn};
 const fieldHandlers={};
 const code={value:'',addEventListener:(name,fn)=>fieldHandlers[name]=fn},button={disabled:false},note={textContent:''};
 const root={hidden:true,querySelector:q=>q==='form'?form:q==='input'?code:q==='button'?button:note};
 const previous=globalThis.document;
 globalThis.document={querySelector:()=>root,dispatchEvent:e=>events.push(e.type)};
 return {root,code,button,note,events,edit:value=>{code.value=value;fieldHandlers.input()},focus:()=>fieldHandlers.focus(),submit:()=>handlers.submit({preventDefault(){}}),restore:()=>globalThis.document=previous};
}
test('promo popup serializes submissions and refreshes access after success',async()=>{
 const f=fixture();let finish,calls=0;
 try{
  const panel=initPromoPanel(()=>{calls++;return new Promise(r=>finish=r)});panel.signed(true);f.code.value='TEST_CODE';
  const pending=f.submit();await f.submit();assert.equal(calls,1);assert.equal(f.button.disabled,true);
  finish({ok:true,already_activated:false,revoked:false});await pending;
  assert.equal(f.code.value,'');assert.equal(f.note.textContent,'Промокод активирован.');assert.deepEqual(f.events,['celikom-promo-activated']);
 }finally{f.restore()}
});
test('logout clears code and ignores a delayed redemption response',async()=>{
 const f=fixture();let finish;
 try{
  const panel=initPromoPanel(()=>new Promise(r=>finish=r));panel.signed(true);f.code.value='TEST_CODE';const pending=f.submit();panel.signed(false);
  finish({ok:true});await pending;assert.equal(f.root.hidden,true);assert.equal(f.note.textContent,'');assert.equal(f.code.value,'');assert.deepEqual(f.events,[]);
 }finally{f.restore()}
});
test('revoked replay is not presented as a fresh grant',async()=>{
 const f=fixture();try{const panel=initPromoPanel(async()=>({ok:true,already_activated:true,revoked:true}));panel.signed(true);await f.submit();assert.match(f.note.textContent,/отозвана/);}finally{f.restore()}
});
test('lifetime and dated promo labels are explicit and incident still takes precedence',()=>{
 assert.equal(accessLabel({allowed:true,source:'promo',valid_until:null,reason:'promo_active'}),'Промокод · доступ навсегда');
 assert.match(accessLabel({allowed:true,source:'promo',valid_until:new Date(Date.now()+86400000).toISOString(),reason:'promo_active'}),/^Промокод до/);
 assert.match(accessLabel({allowed:false,source:'promo',valid_until:null,reason:'service_incident'}),/Сбой интеграции/);
});

 test('Access dates use Moscow even when the computer timezone differs', () => {
  const saved=process.env.TZ;
  try {
    process.env.TZ='America/Los_Angeles';
    const label=accessLabel({allowed:true,source:'promo',valid_until:'2035-10-31T21:00:00Z'});
    assert.match(label,/1 ноября/);assert.match(label,/00:00/);assert.match(label,/Москва/);
  } finally { if(saved===undefined) delete process.env.TZ; else process.env.TZ=saved; }
});

test('partial promo and focused empty field return immediately without music/support requests',async()=>{
 const memory={};const storage={get:async k=>({[k]:memory[k]}),set:async values=>Object.assign(memory,values),remove:async k=>{delete memory[k]}};
 for(const value of ['PARTIAL_','']){
  const first=fixture();try{const p=initPromoPanel(()=>{throw Error('must not send')},{storage});p.signed(true);await p.ready;first.root.open=true;first.focus();first.edit(value);}finally{first.restore()}
  const reopened=fixture();try{const p=initPromoPanel(()=>{throw Error('must not send')},{storage});p.signed(true);await p.ready;assert.equal(reopened.code.value,value);assert.equal(reopened.root.open,true);p.signed(false);assert.equal(memory['celikom-promo-work-v1'],undefined);}finally{reopened.restore()}
 }
});
test('late draft read cannot replace newly entered promo and success/logout cannot resurrect old draft',async()=>{
 let finish;const storage={get:()=>new Promise(r=>finish=r),set:async()=>{},remove:async()=>{}};
 const f=fixture();try{
  const p=initPromoPanel(async()=>({ok:true}),{storage});p.signed(true);f.root.open=true;f.edit('NEW_CODE');
  finish({'celikom-promo-work-v1':{at:Date.now(),value:{code:'OLD_CODE',open:true}}});await p.ready;assert.equal(f.code.value,'NEW_CODE');
  await f.submit();assert.equal(f.code.value,'');p.signed(false);p.signed(true);await p.ready;assert.equal(f.code.value,'');
 }finally{f.restore()}
});
test('opening empty promo disclosure without entering its field does not save work',async()=>{
 const writes=[];const f=fixture();try{const p=initPromoPanel(async()=>({ok:true}),{storage:{get:async()=>({}),set:async v=>writes.push(v),remove:async()=>{}}});p.signed(true);await p.ready;f.root.open=true;assert.equal(writes.length,0);}finally{f.restore()}
});

function navigationFixture(storage,clock,readOverride){
 function node(extra={}){const events={};return {open:false,...extra,events,addEventListener:(name,fn)=>events[name]=fn};}
 const accountSummary=node(),summary=node(),content=node({scrollTop:0});
 const account=node({querySelector:q=>q==='summary'?accountSummary:content});
 const input=node({value:''}),form=node(),button=node(),note=node({textContent:''});
 const root=node({closest:()=>account,querySelector:q=>q==='summary'?summary:q==='input'?input:q==='form'?form:q==='button'?button:note});
 const view=node();const doc={querySelector:()=>root,dispatchEvent(){}};
 const panel=initPromoPanel(async()=>({ok:true}),{document:doc,window:view,storage:readOverride||storage,now:()=>clock.at});
 return {panel,root,account,input,view,edit(value='PARTIAL'){root.open=account.open=true;input.value=value;input.events.input()},close(which='account'){const n=which==='account'?account:root;(which==='account'?accountSummary:summary).events.click();n.open=false;},submit:()=>form.events.submit({preventDefault(){}})};
}
function sessionMemory(){const memory={};return {memory,get:async k=>({[k]:memory[k]}),set:async values=>Object.assign(memory,values),remove:async k=>{delete memory[k]}}}
test('parent and promo closing clicks win before asynchronous toggle and reopening keeps them closed',async()=>{
 for(const which of ['account','promo']){
  const storage=sessionMemory(),clock={at:1000};const f=navigationFixture(storage,clock);f.panel.signed(true);await f.panel.ready;f.edit();f.close(which);
  const next=navigationFixture(storage,clock);next.panel.signed(true);await next.panel.ready;
  assert.equal(next.account.open,false);assert.equal(next.root.open,false);assert.equal(next.input.value,'PARTIAL');
 }
});
test('45-second navigation window starts when leaving, while expired navigation retains typed code without unfolding',async()=>{
 const storage=sessionMemory(),clock={at:1000};const f=navigationFixture(storage,clock);f.panel.signed(true);await f.panel.ready;f.edit();
 clock.at+=100000;f.view.events.pagehide();clock.at+=44000;
 const short=navigationFixture(storage,clock);short.panel.signed(true);await short.panel.ready;assert.equal(short.account.open,true);assert.equal(short.root.open,true);
 clock.at+=2000;const late=navigationFixture(storage,clock);late.panel.signed(true);await late.panel.ready;
 assert.equal(late.account.open,false);assert.equal(late.root.open,false);assert.equal(late.input.value,'PARTIAL');
});
test('successful activation followed by late disclosure events cannot create another reopening draft',async()=>{
 const storage=sessionMemory(),clock={at:1000};const f=navigationFixture(storage,clock);f.panel.signed(true);await f.panel.ready;f.edit();await f.submit();f.root.events.toggle();
 const next=navigationFixture(storage,clock);next.panel.signed(true);await next.panel.ready;assert.equal(next.root.open,false);assert.equal(next.account.open,false);assert.equal(next.input.value,'');
});
test('manual parent close while draft read is pending cannot be undone by that read',async()=>{
 const storage=sessionMemory(),clock={at:1000};let finish;
 const f=navigationFixture(storage,clock,{...storage,get:()=>new Promise(r=>finish=r)});f.panel.signed(true);f.account.open=true;f.close();
 finish({'celikom-promo-work-v1':{at:1000,value:{at:1000,code:'OLD_CODE',open:true,accountOpen:true}}});await f.panel.ready;
 assert.equal(f.account.open,false);assert.equal(f.root.open,false);
});
