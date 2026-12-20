import assert from "node:assert/strict";
import test from "node:test";
import { initAuthPanel } from "../dist/unpacked/auth/auth-popup.js";

const tick = () => new Promise((resolve) => setTimeout(resolve, 0));

function fakePopup() {
  const nodes = new Map();
  function element(name) {
    const listeners = new Map();
    return {
      name, listeners, hidden: false, value: "", textContent: "", type: "text",
      dataset: {}, attributes: {}, autocomplete: "",
      addEventListener(type, fn) { listeners.set(type, fn); },
      setAttribute(name, value) { this.attributes[name] = value; },
      focus() { this.focused = true; },
      fire(type, additional = {}) { const listener = listeners.get(type); assert.ok(listener, name + ":" + type); return listener({ preventDefault() {}, ...additional }); }
    };
  }
  for (const name of ["panel","note","email","password","form","verify-form",
    "recovery-form","new-password-form","signed","summary","identity","submit",
    "mode","code","recovery-email","reset-code","reset-password","eye",
    "reset-eye","email-suggestion","resend","back","forgot","recovery-back","reset-back",
    "logout"]) nodes.set(name,element(name));
  nodes.get("password").type = "password";
  nodes.get("reset-password").type = "password";
  return { nodes, document: { querySelector(selector) {
    if (selector === "[data-benefits-panel]") return null;
    assert.match(selector, /^\[data-auth-[a-z-]+\]$/);
    return nodes.get(selector.slice(11,-1)) ?? null;
  } } };
}

test("Stage9 email verification survives actual popup close/reopen without stored passwords or codes", async () => {
  const oldDocument = globalThis.document;
  const oldChrome = globalThis.chrome;
  const memory = {};
  globalThis.chrome = { storage: { local: {
    async get(key) { return { [key]: memory[key] }; },
    async set(values) { Object.assign(memory, values); },
    async remove(key) { delete memory[key]; }
  } } };
  const send = async ({ action, ...payload }) => {
    if (action === "status") return { ok: true, available: true, signedIn: false };
    if (action === "register") return { ok: true, verification_required: true, email: payload.email };
    if (action === "verify-email") return { ok: true, user: { email: payload.email } };
    throw new Error("Unexpected action: " + action);
  };
  try {
    const first = fakePopup();
    globalThis.document = first.document;
    initAuthPanel(send);
    await tick();
    first.nodes.get("mode").fire("click");
    first.nodes.get("email").value = "owner@example.org";
    first.nodes.get("password").value = "temporary private password";
    first.nodes.get("form").fire("submit");
    await tick();
    assert.equal(first.nodes.get("verify-form").hidden, false);
    assert.deepEqual(memory["celikom-auth-pending-email"], {
      purpose: "verify", email: "owner@example.org"
    });
    assert.doesNotMatch(JSON.stringify(memory), /password|123456|access_token/);

    // Chrome destroys the popup DOM when the user switches to their mailbox.
    const reopened = fakePopup();
    globalThis.document = reopened.document;
    initAuthPanel(send);
    await tick();
    assert.equal(reopened.nodes.get("panel").open, true, "verification panel should reopen automatically");
    assert.equal(reopened.nodes.get("verify-form").hidden, false);
    assert.equal(reopened.nodes.get("form").hidden, true);
    reopened.nodes.get("code").value = "123456";
    reopened.nodes.get("verify-form").fire("submit");
    await tick();
    assert.equal(reopened.nodes.get("signed").hidden, false);
    assert.equal(memory["celikom-auth-pending-email"], undefined);
  } finally {
    globalThis.document = oldDocument;
    globalThis.chrome = oldChrome;
  }
});

test("Stage9 recovery email persists but one-time code and new password do not", async () => {
  const oldDocument = globalThis.document;
  const oldChrome = globalThis.chrome;
  const memory = {};
  globalThis.chrome = { storage: { local: {
    async get(key) { return { [key]: memory[key] }; },
    async set(values) { Object.assign(memory, values); },
    async remove(key) { delete memory[key]; }
  } } };
  const send = async ({ action }) => {
    if (action === "status") return { ok: true, available: true, signedIn: false };
    if (action === "request-reset" || action === "reset-password") return { ok: true };
    throw new Error("Unexpected action: " + action);
  };
  try {
    const first = fakePopup();
    globalThis.document = first.document;
    initAuthPanel(send);
    await tick();
    first.nodes.get("forgot").fire("click");
    first.nodes.get("recovery-email").value = "owner@example.org";
    first.nodes.get("recovery-form").fire("submit");
    await tick();
    assert.equal(first.nodes.get("new-password-form").hidden,false);
    assert.deepEqual(memory["celikom-auth-pending-email"], { purpose:"reset",email:"owner@example.org" });

    const reopened = fakePopup();
    globalThis.document = reopened.document;
    initAuthPanel(send);
    await tick();
    assert.equal(reopened.nodes.get("panel").open,true, "reset panel should reopen automatically");
    assert.equal(reopened.nodes.get("new-password-form").hidden,false);
    reopened.nodes.get("reset-code").value = "123456";
    reopened.nodes.get("reset-password").value = "a strong new password";
    reopened.nodes.get("new-password-form").fire("submit");
    await tick();
    assert.equal(memory["celikom-auth-pending-email"],undefined);
    assert.equal(reopened.nodes.get("form").hidden,false);
  } finally {
    globalThis.document = oldDocument;
    globalThis.chrome = oldChrome;
  }
});

test("Stage9 last verified account email is offered and selectable in the next popup", async () => {
  const oldDocument = globalThis.document;
  const oldChrome = globalThis.chrome;
  const memory = {};
  globalThis.chrome = { storage: { local: {
    async get(key) { return { [key]: memory[key] }; },
    async set(values) { Object.assign(memory, values); },
    async remove(key) { delete memory[key]; }
  } } };
  let signed = true;
  const send = async ({ action }) => {
    if (action === "status") return { available: true, signedIn: signed,
      user: signed ? { email: "remembered@example.org" } : undefined };
    if (action === "logout") return { ok: true };
    throw new Error("Unexpected action " + action);
  };
  try {
    const first = fakePopup(); globalThis.document = first.document;
    initAuthPanel(send);
    await tick();
    assert.equal(memory["celikom-auth-remembered-email"], "remembered@example.org");
    signed = false;
    const next = fakePopup(); globalThis.document = next.document;
    initAuthPanel(send);
    await tick();
    next.nodes.get("email").value = "rem";
    next.nodes.get("email").fire("input");
    assert.equal(next.nodes.get("email-suggestion").hidden, false);
    next.nodes.get("email").fire("keydown", {key:"ArrowDown"});
    // The keyboard shortcut must fill the field, not accidentally submit a form.
    assert.equal(next.nodes.get("email").value, "remembered@example.org");
    assert.equal(memory["celikom-auth-remembered-email"], "remembered@example.org");
    assert.doesNotMatch(JSON.stringify(memory), /refresh_token|access_token|password/);
  } finally {
    globalThis.document = oldDocument;
    globalThis.chrome = oldChrome;
  }
});

test("account frame and cached label are visible before any server response, including offline startup", async () => {
  const oldDocument = globalThis.document, oldStorage = globalThis.localStorage;
  const fx = fakePopup(); fx.nodes.get("panel").hidden = true;
  globalThis.document = fx.document;
  globalThis.localStorage = { getItem: () => "signed", setItem() {} };
  let finish;
  try {
    initAuthPanel(({ action }) => action === "status" ? new Promise(resolve => { finish = resolve; }) : Promise.resolve({}));
    assert.equal(fx.nodes.get("panel").hidden, false, "frame exists before network completion");
    assert.equal(fx.nodes.get("summary").textContent, "Аккаунт · подключён");
    finish({ available: false }); await tick();
    assert.equal(fx.nodes.get("panel").hidden, false, "offline startup cannot remove the frame");
    assert.equal(fx.nodes.get("summary").textContent, "Аккаунт · подключён");
  } finally { globalThis.document = oldDocument; globalThis.localStorage = oldStorage; }
});
test("explicit logout replaces cached account label, so reopening cannot show connected", async () => {
  const oldDocument = globalThis.document, oldStorage = globalThis.localStorage;
  let label = "signed";
  globalThis.localStorage = { getItem: () => label, setItem: (_, value) => { label = value; } };
  const fx = fakePopup(); globalThis.document = fx.document;
  try {
    initAuthPanel(async ({ action }) => action === "status" ? {available:true,signedIn:true,user:{email:'a@example.org'}} : {ok:true});
    await tick(); fx.nodes.get('logout').fire('click'); await tick();
    assert.equal(label, 'login');
    const reopened = fakePopup(); globalThis.document = reopened.document;
    initAuthPanel(() => new Promise(() => {}));
    assert.equal(reopened.nodes.get('summary').textContent, 'Аккаунт · войти');
    assert.equal(reopened.nodes.get('panel').hidden, false);
  } finally { globalThis.document = oldDocument; globalThis.localStorage = oldStorage; }
});

test('denied Start opens a red account action immediately; delayed status keeps it and successful login clears it',async()=>{
 const oldDocument=globalThis.document,oldChrome=globalThis.chrome;
 const fx=fakePopup();globalThis.document=fx.document;globalThis.chrome={};
 let finish;
 try {
  const panel=initAuthPanel(async({action})=>{
   if(action==='status')return new Promise(resolve=>finish=resolve);
   if(action==='login')return {ok:true,user:{email:'a@example.org'}};
   return {ok:true,enabled:false};
  });
  panel.requireLogin();
  assert.equal(fx.nodes.get('panel').open,true);assert.equal(fx.nodes.get('panel').dataset.authRequired,'true');
  assert.equal(fx.nodes.get('note').textContent,'');
  assert.match(fx.nodes.get('summary').textContent,/требуется вход/);
  finish({available:true,signedIn:false});await tick();
  assert.equal(fx.nodes.get('note').textContent,'');
  assert.equal(fx.nodes.get('panel').dataset.authRequired,'true');
  fx.nodes.get('email').value='a@example.org';fx.nodes.get('password').value='longpassword123';
  fx.nodes.get('form').fire('submit');await tick();
  assert.equal(fx.nodes.get('panel').dataset.authRequired,undefined);
  assert.equal(fx.nodes.get('signed').hidden,false);
 } finally {globalThis.document=oldDocument;globalThis.chrome=oldChrome}
});


test('ordinary signed-in startup has no green welcome; real login has neutral one-time feedback',async()=>{
 const oldDocument=globalThis.document,oldChrome=globalThis.chrome;globalThis.chrome={};
 try {
  for(const source of ['promo','subscription','trial']){
   const startup=fakePopup();globalThis.document=startup.document;
   await initAuthPanel(async({action})=>action==='status'?{available:true,signedIn:true,user:{email:'a@example.org'},source}:{ok:true}).ready;
   assert.equal(startup.nodes.get('note').textContent,'');assert.equal(startup.nodes.get('note').hidden,true);
   const login=fakePopup();globalThis.document=login.document;
   await initAuthPanel(async({action})=>action==='status'?{available:true,signedIn:false}:{ok:true,user:{email:'a@example.org'}}).ready;
   login.nodes.get('email').value='a@example.org';login.nodes.get('password').value='longpassword123';login.nodes.get('form').fire('submit');await tick();
   assert.match(login.nodes.get('note').textContent.replaceAll('\u00a0',' '),/Аккаунт подключён\. Нажмите «Старт», чтобы начать пользоваться CELIKOM\./);
   assert.doesNotMatch(login.nodes.get('note').textContent,/пробн/i);
  }
 } finally {globalThis.document=oldDocument;globalThis.chrome=oldChrome}
});

test('edited registration and password survive document recreation without re-sending registration',async()=>{
 const oldDocument=globalThis.document,oldChrome=globalThis.chrome;
 const values={};let posts=0;
 globalThis.chrome={storage:{session:{get:async k=>({[k]:values[k]}),set:async v=>Object.assign(values,v),remove:async k=>{delete values[k]}}}};
 const send=async({action})=>{if(action==='status')return {available:true,signedIn:false};if(action==='register')posts++;return {ok:true,enabled:true}};
 try {
  const first=fakePopup();globalThis.document=first.document;const controller=initAuthPanel(send);await controller.ready;
  first.nodes.get('panel').open=true;first.nodes.get('mode').fire('click');
  first.nodes.get('email').value='edited@example.org';first.nodes.get('email').fire('input');
  first.nodes.get('password').value='draft-password-123';first.nodes.get('password').fire('input');await tick();
  const reopened=fakePopup();globalThis.document=reopened.document;await initAuthPanel(send).ready;
  assert.equal(reopened.nodes.get('panel').dataset.authScreen,'register');
  assert.equal(reopened.nodes.get('password').value,'draft-password-123');
  assert.equal(reopened.nodes.get('email').value,'edited@example.org');assert.equal(reopened.nodes.get('panel').open,true);assert.equal(posts,0);
  reopened.nodes.get('logout').fire('click');await tick();assert.equal(values['celikom-auth-work-v1'],undefined);
 } finally {globalThis.document=oldDocument;globalThis.chrome=oldChrome}
});
test('opening empty registration never creates an edited-work draft',async()=>{
 const oldDocument=globalThis.document,oldChrome=globalThis.chrome;const writes=[];
 globalThis.chrome={storage:{session:{get:async()=>({}),set:async v=>writes.push(v),remove:async()=>{}}}};
 try {const fx=fakePopup();globalThis.document=fx.document;await initAuthPanel(async({action})=>action==='status'?{available:true,signedIn:false}:{ok:true}).ready;fx.nodes.get('mode').fire('click');await tick();assert.equal(writes.length,0);}
 finally{globalThis.document=oldDocument;globalThis.chrome=oldChrome}
});
