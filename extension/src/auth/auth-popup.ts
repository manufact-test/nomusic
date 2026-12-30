import { createSessionDraft } from "../popup/session-draft.js";
import { initPromoPanel } from "./promo-popup.js";
import { initBenefitsPanel } from "./benefits-popup.js";
function typesetAuth(text) {
  return text.replace(/(\d)[ \u00a0\u202f]*%/g, "$1\u202f%")
    .replace(/(^|\s)(в|к|с|у|о|и|а|во|со|об|от|до|за|на|по|из|не|ни|для|без|при|вы) +(?=\S)/giu, "$1$2\u00a0");
}
// Customer auth popup: no device list; server keeps per-device sessions.
export function initAuthPanel(send) {
  const q = (name) => document.querySelector("[data-auth-" + name + "]");
  const root = q("panel"), note = q("note"), email = q("email"), pass = q("password");
  if (!root) return;
  root.hidden = false;
  // A label only: never a session, identity or authorization decision.
  const labelKey = "celikom-account-label-v1";
  let previousLabel = "";
  try { previousLabel = globalThis.localStorage?.getItem(labelKey) || ""; } catch (_) {}
  const saveLabel = (value) => { try { globalThis.localStorage?.setItem(labelKey, value); } catch (_) {} };
  const benefits = initBenefitsPanel(send);
  const promos = initPromoPanel(send);
  let invitationsAvailable = false;
  const views = { login: q("form"), verify: q("verify-form"), recovery: q("recovery-form"),
    reset: q("new-password-form"), signed: q("signed") };
  const call = (action, more = {}) => send({ type: "CELIKOM_AUTH", action, ...more });
  const diagnostic = q("network-copy");
  diagnostic?.addEventListener("click", async () => {
    try { const result = await send({ type: "CELIKOM_DIAGNOSTICS_GET" }); if (!result?.ok) return; await navigator.clipboard.writeText(JSON.stringify(result.state, null, 2)); diagnostic.textContent = "Скопировано"; }
    catch (_) { diagnostic.textContent = "Не удалось скопировать"; }
  });
  let mode = "login", pendingEmail = "", pendingPassword = "", busy = false;
  const formDraft = createSessionDraft(globalThis.chrome?.storage?.session, "celikom-auth-work-v1");
  const draftFields = ["email", "password", "referral", "code", "recovery-email", "reset-code", "reset-password"];
  let draftReady = false, draftEdited = false;
  function saveWork() {
    if (!draftReady && !draftEdited) return;
    if (mode === "signed") { void formDraft.clear(); return; }
    const fields = Object.fromEntries(draftFields.map(name => [name, (q(name)?.value || "").slice(0, name.includes("password") ? 128 : name.includes("code") ? 6 : 254)]));
    if (!draftEdited || !Object.values(fields).some(Boolean)) { void formDraft.clear(); return; }
    void formDraft.write({ mode, fields, pendingEmail, pendingPassword, open: root.open === true });
  }
  for (const name of draftFields) q(name)?.addEventListener("input", () => { draftEdited = true; saveWork(); });
  root.addEventListener("toggle", saveWork);

  // The Chrome popup closes when users switch to their mailbox. Keep ONLY the
  // pending email + purpose in extension storage; never persist a password/code.
  const pendingKey = "celikom-auth-pending-email";
  const rememberedKey = "celikom-auth-remembered-email";
  const suggestion = q("email-suggestion");
  let rememberedEmail = "";
  let userEditingEmail = false;
  const mailStore = globalThis.chrome?.storage?.local;
  async function savePending(purpose, address) {
    if (!mailStore || !goodEmail(address)) return;
    await mailStore.set({ [pendingKey]: { purpose, email: address } });
  }
  async function loadPending() {
    if (!mailStore) return null;
    const value = (await mailStore.get(pendingKey))[pendingKey];
    if (!value || !["verify", "reset"].includes(value.purpose) || !goodEmail(value.email))
      return null;
    return value;
  }
  async function clearPending() {
    if (mailStore) await mailStore.remove(pendingKey);
  }
  async function remember(address) {
    if (!goodEmail(address)) return;
    rememberedEmail = address;
    if (mailStore) await mailStore.set({ [rememberedKey]: address });
    updateEmailSuggestion();
  }
  function updateEmailSuggestion() {
    if (!suggestion) return;
    const typed = email.value.trim().toLowerCase();
    const match = rememberedEmail && (!typed || rememberedEmail.toLowerCase().startsWith(typed))
      && typed !== rememberedEmail.toLowerCase();
    suggestion.hidden = !match;
    if (match) suggestion.textContent = rememberedEmail;
  }
  function chooseRememberedEmail() {
    if (!rememberedEmail) return;
    email.value = rememberedEmail;
    userEditingEmail = true;
    if (suggestion) suggestion.hidden = true;
    // Browser field owns focus and paste/autofill; no synthetic keyboard event.
    email.focus();
  }
  suggestion?.addEventListener("pointerdown", (event) => {
    event.preventDefault();
    chooseRememberedEmail();
  });
  suggestion?.addEventListener("click", chooseRememberedEmail);
  email.addEventListener("input", () => {
    userEditingEmail = true;
    updateEmailSuggestion();
  });
  email.addEventListener("focus", updateEmailSuggestion);
  email.addEventListener("keydown", (event) => {
    if (suggestion?.hidden === false && ["ArrowDown", "Enter"].includes(event.key)) {
      event.preventDefault();
      chooseRememberedEmail();
    }
    if (event.key === "Escape" && suggestion) suggestion.hidden = true;
  });
  email.addEventListener("blur", () => {
    if (suggestion) suggestion.hidden = true;
  });
  const errors = {
    invalid_credentials: "Не удалось войти. Проверьте email и пароль или создайте аккаунт.",
    account_unavailable: "Этот email уже используется. Попробуйте войти.",
    account_disabled: "Аккаунт ограничен.",
    email_unavailable: "Отправка писем пока недоступна. Повторите позже.",
    weak_password: "Пароль должен содержать минимум 12 символов.",
    invalid_code: "Неверный или просроченный код.",
    rate_limited: "Слишком много попыток. Подождите и повторите.",
    invalid_session: "Сессия истекла. Войдите снова.",
    invalid_request: "Проверьте введённые данные.",
    auth_network_error: "Соединение прервалось. Проверьте сеть или VPN и повторите с теми же данными.",
    auth_timeout: "Сервер не ответил вовремя. После восстановления связи повторите с теми же данными.",
    auth_route_blocked: "Сеть или VPN блокирует доступ к серверу CELIKOM. Попробуйте другое подключение.",
    auth_unavailable: "Сервер недоступен. Повторите позже.",
    invalid_referral_code: "Проверьте код приглашения.", referrals_disabled: "Приглашения пока недоступны. Можно зарегистрироваться без кода."
  };
  const show = (value = "", kind = "info") => {
    note.textContent = typesetAuth(value);
    note.hidden = !value;
    note.dataset.kind = kind;
  };
  function view(next, user) {
    const previous = mode;
    mode = next;
    if (next === "signed") { delete root.dataset.authRequired; pendingPassword = ""; for (const name of ["password", "reset-password", "code", "reset-code"]) if (q(name)) q(name).value = ""; }
    if (previous !== next) { benefits.signed(next === "signed"); promos.signed(next === "signed"); }
    if (typeof document.dispatchEvent === "function" && previous !== next) {
      if (previous === "signed") document.dispatchEvent(new Event("celikom-account-logout"));
      else if (next === "signed") document.dispatchEvent(new Event("celikom-account-login"));
    }
    const referralField = q("referral-field");
    if (referralField) referralField.hidden = next !== "register" || !invitationsAvailable;
    root.dataset.authScreen = next;
    for (const [key, el] of Object.entries(views)) el.hidden =
      key === "login" ? !["login", "register"].includes(next) : key !== next;
    q("summary").textContent = next === "signed" ? "Аккаунт · подключён" : "Аккаунт · войти";
    if (next === "signed") saveLabel("signed");
    else if (previous === "signed") saveLabel("login");
    q("identity").textContent = user?.email || "";
    q("submit").textContent = next === "register" ? "Зарегистрироваться" : "Войти";
    q("mode").textContent = next === "register" ? "У меня уже есть аккаунт" : "Создать аккаунт";
    pass.autocomplete = next === "register" ? "new-password" : "current-password";
    // Form switching must not resize/jump the popup or erase a native autofill.
    if (previous !== next) {
      const content = root.querySelector?.(".account-content");
      if (content) content.scrollTop = 0;
    }
    if (next !== "login" && next !== "register" && suggestion) suggestion.hidden = true;
    show();
    saveWork();
  }
  const goodEmail = (v) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/u.test(v) && v.length <= 254;
  const goodPass = (v) => [...v].length >= 12 && [...v].length <= 128;
  async function act(action, data, done) {
    if (busy) return;
    busy = true;
    if (diagnostic) { diagnostic.hidden = true; diagnostic.textContent = "Скопировать диагностику"; }
    show("Проверяем…", "loading");
    try {
      const result = await call(action, data);
      if (result?.ok) await done(result);
      else {
        show(errors[result?.error] || "Не удалось выполнить действие.", "error");
        if (diagnostic) diagnostic.hidden = true;
      }
    } catch (_) { show("Нет связи с сервером.", "error"); }
    finally { busy = false; }
  }
  function eye(input, control) {
    control?.addEventListener("click", () => {
      const visible = input.type === "password";
      input.type = visible ? "text" : "password";
      control.setAttribute("aria-pressed", String(visible));
      control.setAttribute("aria-label", visible ? "Скрыть пароль" : "Показать пароль");
      input.focus();
    });
  }
  eye(pass, q("eye")); eye(q("reset-password"), q("reset-eye"));
  const ready = Promise.all([call("status"), loadPending(),
    mailStore ? mailStore.get(rememberedKey) : Promise.resolve({}), formDraft.read()]).then(([state, pending, known, savedWork]) => {
    draftReady = true;
    rememberedEmail = goodEmail(known?.[rememberedKey]) ? known[rememberedKey] : "";
    const restoreWork = () => {
      if (draftEdited || !savedWork || !["login", "register", "verify", "recovery", "reset"].includes(savedWork.mode) || !savedWork.fields) return false;
      draftEdited = true;
      for (const name of draftFields) {
        const value = savedWork.fields[name];
        if (q(name) && typeof value === "string" && value.length <= (name.includes("password") ? 128 : 254)) q(name).value = value;
      }
      pendingEmail = goodEmail(savedWork.pendingEmail) ? savedWork.pendingEmail : "";
      pendingPassword = typeof savedWork.pendingPassword === "string" && savedWork.pendingPassword.length <= 128 ? savedWork.pendingPassword : "";
      view(savedWork.mode); root.open = savedWork.open === true;
      return true;
    };
    if (draftEdited) return;
    if (!state?.available) {
      if (restoreWork()) return;
      show("Нет связи с сервером аккаунтов. Повторите позже.", "loading");
      return;
    }
    root.hidden = false;
    void call("referral-settings").then((result) => {
      invitationsAvailable = result?.enabled === true;
      const field = q("referral-field");
      if (field) field.hidden = mode !== "register" || !invitationsAvailable;
    }).catch(() => {});
    if (state.signedIn) {
      void clearPending();
      void remember(state.user?.email);
      view("signed", state.user);
    } else if (state.localSession) {
      view("signed", state.user);
      q("summary").textContent = "Аккаунт · нет связи";
      show("Сервер CELIKOM временно недоступен. Вход на этом устройстве сохранён.", "loading");
    } else if (restoreWork()) {
      // A deliberately edited draft wins over generic pending-email recovery.
    } else if (pending) {
      // After switching to the mailbox, reopen the confirmation panel automatically.
      root.open = true;
      pendingEmail = pending.email;
      email.value = pending.email;
      if (pending.purpose === "reset") {
        q("recovery-email").value = pending.email;
        view("reset");
        show("Введите код из письма. Можно закрыть окно и вернуться позже.");
      } else {
        view("verify");
        show("Введите код из письма.\nДля повторной отправки войдите с паролем.");
      }
    } else {
      view("login");
      saveLabel("login");
      if (!userEditingEmail) updateEmailSuggestion();
    }
  }).catch(() => {});
  q("mode").addEventListener("click", () => view(mode === "login" ? "register" : "login"));
  views.login.addEventListener("submit", (e) => {
    e.preventDefault();
    const address = email.value.trim(), password = pass.value;
    if (!goodEmail(address)) return show("Введите корректный email.", "error");
    if (!password || (mode === "register" && !goodPass(password))) {
      return show(mode === "register" ? "Пароль: минимум 12 символов." : "Введите пароль.", "error");
    }
    const referral = mode === "register" && invitationsAvailable ? q("referral")?.value.trim().toUpperCase() : "";
    void act(mode, { email: address, password, ...(referral ? { referral_code: referral } : {}) }, async (result) => {
      await remember(address);
      if (result.verification_required) {
        pendingEmail = address; pendingPassword = password; draftEdited = true;
        await savePending("verify", address);
        pass.value = ""; view("verify"); show("Код отправлен на почту.");
      } else {
        await clearPending();
        pendingPassword = ""; pass.value = ""; view("signed", result.user);
        show("Аккаунт подключён. Нажмите «Старт», чтобы начать пользоваться CELIKOM.");
      }
    });
  });
  views.verify.addEventListener("submit", (e) => {
    e.preventDefault();
    const code = q("code").value.trim();
    if (!/^\d{6}$/.test(code)) return show("Введите шестизначный код.", "error");
    void act("verify-email", { email: pendingEmail, code }, async (result) => {
      await clearPending();
      await remember(result.user?.email);
      pendingPassword = ""; q("code").value = "";
      view("signed", result.user);
      show("Аккаунт подключён. Нажмите «Старт», чтобы начать пользоваться CELIKOM.");
    });
  });
  q("resend").addEventListener("click", () => {
    if (!pendingPassword) { view("login"); return show("Войдите с паролем, чтобы повторно получить код."); }
    void act("resend-verification", { email: pendingEmail, password: pendingPassword }, () => show("Код отправлен повторно."));
  });
  q("back").addEventListener("click", () => { pendingPassword = ""; email.value = pendingEmail; view("login"); });
  q("forgot").addEventListener("click", () => { q("recovery-email").value = email.value.trim(); view("recovery"); });
  q("recovery-back").addEventListener("click", () => view("login"));
  views.recovery.addEventListener("submit", (e) => {
    e.preventDefault();
    const address = q("recovery-email").value.trim();
    if (!goodEmail(address)) return show("Введите корректный email.", "error");
    void act("request-reset", { email: address }, async () => {
      pendingEmail = address;
      await savePending("reset", address);
      view("reset");
      show("Если почта зарегистрирована, код отправлен.");
    });
  });
  views.reset.addEventListener("submit", (e) => {
    e.preventDefault();
    const code = q("reset-code").value.trim(), password = q("reset-password").value;
    if (!/^\d{6}$/.test(code)) return show("Введите шестизначный код.", "error");
    if (!goodPass(password)) return show("Новый пароль: минимум 12 символов.", "error");
    void act("reset-password", { email: pendingEmail, code, new_password: password }, async () => {
      await clearPending();
      q("reset-password").value = ""; email.value = pendingEmail;
      for (const name of ["password", "reset-password", "code", "reset-code"]) if (q(name)) q(name).value = "";
      pendingPassword = "";
      view("login"); show("Пароль изменён. Войдите с новым паролем.");
    });
  });
  q("reset-back").addEventListener("click", () => view("login"));
  q("logout").addEventListener("click", () => {
    void act("logout", {}, async () => {
      await clearPending();
      draftEdited = false; pendingPassword = "";
      for (const name of draftFields) if (q(name)) q(name).value = "";
      await formDraft.clear();
      view("login"); show("Вы вышли.");
    });
  });
  view("login");
  q("summary").textContent = previousLabel === "signed" ? "Аккаунт · подключён"
    : previousLabel === "login" ? "Аккаунт · войти" : "Аккаунт";
  return {
    ready,
    requireLogin() {
      if (mode === "signed") view("login");
      root.open = true;
      root.dataset.authRequired = "true";
      q("summary").textContent = "Аккаунт · требуется вход";
      show();
      email.focus();
    }
  };
}
