import { createSessionDraft } from "../popup/session-draft.js";
export function initPromoPanel(send, options = {}) {
  const doc = options.document || document;
  const root = doc.querySelector("[data-auth-promo-panel]");
  if (!root) return { signed() {} };
  const form = root.querySelector("form"), code = root.querySelector("input"), button = root.querySelector("button"), note = root.querySelector("[data-promo-note]");
  let generation = 0, busy = false, signedIn = false, edited = false;
  const account = root.closest?.("[data-auth-panel]"), content = account?.querySelector(".account-content");
  const draft = createSessionDraft(options.storage || globalThis.chrome?.storage?.session, "celikom-promo-work-v1");
  let saved = draft.read();
  let restoration = Promise.resolve();
  function save() {
    if (!signedIn || !edited) return;
    void draft.write({ code: code.value.slice(0, 64), open: root.open === true, accountOpen: account?.open === true, scroll: content?.scrollTop || 0 });
  }
  // Focusing the field to fetch a code is deliberate work even before typing.
  code.addEventListener?.("focus", () => { edited = true; save(); });
  code.addEventListener?.("input", () => { edited = true; save(); });
  root.addEventListener?.("toggle", save);
  content?.addEventListener("scroll", save);

  const errors = { invalid_promo: "Проверьте код: от 8 до 64 латинских букв, цифр, дефисов или подчёркиваний.", promo_unavailable: "Промокод недоступен или закончился лимит активаций.", promo_payment_pending: "Эта скидка станет доступна после подключения оплаты.", promo_lifetime_active: "У вас уже есть бессрочный доступ.", rate_limited: "Слишком много попыток. Повторите через 15 минут.", invalid_session: "Войдите в аккаунт ещё раз." };
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (busy || !signedIn) return;
    const current = generation; busy = true; button.disabled = true; note.textContent = "Проверяем промокод…";
    try {
      const result = await send({ type: "CELIKOM_AUTH", action: "promo-redeem", code: code.value.trim() });
      if (current !== generation) return;
      if (result?.ok) {
        note.textContent = result.revoked ? "Эта активация отозвана. Повторно использовать код нельзя." : result.already_activated ? "Вы уже активировали этот промокод." : "Промокод активирован.";
        code.value = ""; edited = false; saved = Promise.resolve(null); void draft.clear();
        doc.dispatchEvent(new Event("celikom-promo-activated"));
      } else note.textContent = errors[result?.error] || "Нет связи. Повторите попытку позже.";
    } catch (_) { if (current === generation) note.textContent = "Нет связи. Повторите попытку позже."; }
    finally { if (current === generation) { busy = false; button.disabled = false; } }
  });
  return {
    get ready() { return restoration; },
    signed(value) {
      const current = ++generation;
      signedIn = value; busy = false; root.hidden = !value; button.disabled = false; note.textContent = "";
      if (!value) { edited = false; code.value = ""; saved = Promise.resolve(null); void draft.clear(); return; }
      restoration = saved.then(work => {
        if (current !== generation || !signedIn || edited || !work || typeof work.code !== "string" || work.code.length > 64) return;
        code.value = work.code; edited = true; root.open = work.open === true;
        if (account) account.open = work.accountOpen === true;
        if (content && Number.isFinite(work.scroll)) content.scrollTop = Math.max(0, work.scroll);
      });
    }
  };
}
