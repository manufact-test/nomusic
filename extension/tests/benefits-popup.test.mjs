import assert from "node:assert/strict";
import test from "node:test";
import { initBenefitsPanel } from "../dist/unpacked/auth/benefits-popup.js";

const tick = () => new Promise((resolve) => setTimeout(resolve, 0));
function fixture() {
  const nodes = new Map();
  for (const key of ["rewards", "friend-rewards", "total", "access", "payment", "code", "progress", "note", "create", "copy", "share", "refresh"])
    nodes.set(key, { textContent: "", hidden: false, handlers: {}, addEventListener(type, fn) { this.handlers[type] = fn; } });
  const root = { open: false, hidden: true, handlers: {},
    addEventListener(type, fn) { this.handlers[type] = fn; },
    querySelector(selector) { return nodes.get(selector.slice(15, -1)); } };
  return { root, nodes, document: { querySelector: () => root } };
}
const payload = { ok: true, entitlement: { allowed: true, source: "trial", valid_until: "2026-10-14T00:00:00Z" },
  referrals_available: true, referrals: { code: null, registered_count: 2 } };
test("Stage12 account screen requires an explicit code action and does not promise an earned discount", async () => {
  const previous = globalThis.document, fx = fixture(), calls = [];
  globalThis.document = fx.document;
  try {
    const panel = initBenefitsPanel(async (message) => {
      calls.push(message.action);
      return message.action === "referral-code" ? { ...payload, referrals: { ...payload.referrals, code: "A".repeat(32) } } : payload;
    });
    panel.signed(true); await tick(); assert.deepEqual(calls, ["benefits"], "signed in reads data without issuing a code");
    fx.root.open = true; fx.root.handlers.toggle(); await tick();
    assert.deepEqual(calls, ["benefits"]);
    assert.equal(fx.nodes.get("create").hidden, false);
    assert.match(fx.nodes.get("progress").textContent, /Зарегистрировались по\u00a0коду: 2/);
    assert.equal(fx.nodes.get("note").hidden, true);
    fx.root.handlers.toggle(); await tick(); assert.deepEqual(calls, ["benefits"], "reopening does not refetch or flash loading text");
    fx.nodes.get("create").handlers.click(); await tick();
    assert.deepEqual(calls, ["benefits", "referral-code"]);
    assert.equal(fx.nodes.get("code").textContent, "A".repeat(32));
    assert.equal(fx.nodes.get("create").hidden, true);
    panel.signed(false); assert.equal(fx.root.hidden, true);
    assert.equal(fx.nodes.get("code").textContent, "");
  } finally { globalThis.document = previous; }
});
test("Stage12 logout prevents a delayed benefits response from repopulating another account screen", async () => {
  const previous = globalThis.document, fx = fixture(); globalThis.document = fx.document;
  try {
    let resolve; const pending = new Promise((done) => { resolve = done; });
    const panel = initBenefitsPanel(() => pending);
    panel.signed(true); fx.root.open = true; fx.root.handlers.toggle();
    panel.signed(false); resolve(payload); await tick();
    assert.equal(fx.nodes.get("progress").textContent, "");
    assert.equal(fx.root.hidden, true);
  } finally { globalThis.document = previous; }
});
test("disabled benefits show one explanation without duplicate access or inactive actions", async () => {
  const previous = globalThis.document, fx = fixture(); globalThis.document = fx.document;
  try {
    const panel = initBenefitsPanel(async () => ({ ok: true, referrals_available: false, referrals: null }));
    panel.signed(true); await tick();
    assert.equal(fx.nodes.get("progress").textContent, "Подписка и\u00a0приглашения пока недоступны.");
    assert.equal(fx.root.hidden, true, "no empty section when all features are unavailable");
    for (const key of ["code", "note", "create", "copy", "share"]) assert.equal(fx.nodes.get(key).hidden, true);
  } finally { globalThis.document = previous; }
});

test("automatic rewards show credited and carried percentages without promising a live payment discount", async () => {
  const previous = globalThis.document, fx = fixture(); globalThis.document = fx.document;
  try {
    const panel = initBenefitsPanel(async () => ({ ok: true, referrals_available: false, referrals: null,
      rewards_available: true, rewards: { earned_contributions: 7, earned_discount_percent: 21, available_discount_percent: 20, carried_discount_percent: 1 } }));
    panel.signed(true); await tick();
    assert.equal(fx.root.hidden, false); assert.equal(fx.nodes.get("progress").hidden, true);
    assert.match(fx.nodes.get("rewards").textContent, /21\u202f%/);
    assert.match(fx.nodes.get("rewards").textContent, /месяц: 20\u202f%/);
    assert.match(fx.nodes.get("rewards").textContent, /следующие месяцы: 1\u202f%/);
    assert.match(fx.nodes.get("rewards").textContent, /Срок скидки начнётся с\u00a0оплаты/);
    for (const key of ["create", "copy", "share"]) assert.equal(fx.nodes.get(key).hidden, true);
    panel.signed(false); assert.equal(fx.nodes.get("rewards").textContent, ""); assert.equal(fx.root.hidden, true);
  } finally { globalThis.document = previous; }
});

test("unconfigured automatic rewards do not show another empty account section", async () => {
  const previous = globalThis.document, fx = fixture(); globalThis.document = fx.document;
  try {
    const panel = initBenefitsPanel(async () => ({ ok: true, referrals_available: false, rewards_available: true,
      rewards: { issuance_enabled: false, earned_contributions: 0, earned_discount_percent: 0, available_discount_percent: 0, carried_discount_percent: 0 } }));
    panel.signed(true); await tick();
    assert.equal(fx.root.hidden, true); assert.equal(fx.nodes.get("rewards").hidden, true);
  } finally { globalThis.document = previous; }
});


test('friend bonuses render below song rows as separate balances and clear on logout',async()=>{
 const previous=globalThis.document,fx=fixture();globalThis.document=fx.document;
 try {
  const panel=initBenefitsPanel(async()=>({ok:true,referrals_available:false,rewards_available:true,rewards:{
   earned_contributions:15,earned_discount_percent:30,available_discount_percent:20,carried_discount_percent:10,
   combined_available_discount_percent:40,friend_rewards:{earned_discount_percent:50,available_discount_percent:20,carried_discount_percent:30}}}));
  panel.signed(true);await tick();
  const song=fx.nodes.get('rewards').textContent,friend=fx.nodes.get('friend-rewards').textContent;
  assert.equal(song.split('\n').length,4);assert.match(song,/30\u202f%/);assert.match(song,/месяцы: 10\u202f%/);
  assert.match(friend,/друзей: 50\u202f%/);assert.match(friend,/месяцы: 30\u202f%/);
  assert.match(fx.nodes.get('total').textContent,/40\u202f%/);assert.doesNotMatch(song+friend,/Оплата пока недоступна/);
  panel.signed(false);assert.equal(fx.nodes.get('friend-rewards').textContent,'');assert.equal(fx.nodes.get('total').hidden,true);
 } finally {globalThis.document=previous;}
});
