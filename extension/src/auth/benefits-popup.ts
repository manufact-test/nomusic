/* Account screen only. Opening a panel never creates an invitation code. */
function typeset(text) {
  return text.replace(/(\d)[ \u00a0\u202f]*%/g, "$1\u202f%")
    .replace(/ +— +/g, "\u00a0— ")
    .replace(/(^|\s)(в|к|с|у|о|и|а|во|со|об|от|до|за|на|по|из|не|ни|для|без|при|вы) +(?=\S)/giu, "$1$2\u00a0");
}
export function initBenefitsPanel(send) {
  const root = document.querySelector("[data-benefits-panel]");
  if (!root) return { signed: () => {} };
  const q = (key) => root.querySelector("[data-benefits-" + key + "]");
  let generation = 0, code = null, signedIn = false, busy = false, loaded = false;
  const note = (text) => { q("note").textContent = text; q("note").hidden = !text; };
  function render(data) {
    const showRewards = Boolean(data.rewards_available && (data.rewards?.issuance_enabled || data.rewards?.earned_contributions));
    const showFriends = Boolean(data.rewards_available && data.rewards?.friend_rewards);
    root.hidden = !data.referrals_available && !showRewards && !showFriends;
    const ref = data.referrals;
    code = ref?.code || null;
    q("code").textContent = code || "";
    q("code").hidden = !code;
    q("create").hidden = !data.referrals_available || Boolean(code);
    q("copy").hidden = !code;
    q("share").hidden = !code || typeof globalThis.navigator?.share !== "function";
    q("progress").textContent = typeset(data.referrals_available
      ? "Зарегистрировались по коду: " + ref.registered_count + "."
      : "Подписка и приглашения пока недоступны.");
    const rewards = data.rewards;
    const rewardNode = q("rewards");
    rewardNode.hidden = !showRewards;
    if (showRewards) {
      rewardNode.textContent = rewards.earned_contributions
        ? "За одобренные песни: " + rewards.earned_discount_percent + "%.\nНа этот месяц: " + rewards.available_discount_percent + "%.\nНа следующие месяцы: " + rewards.carried_discount_percent + "%."
        : "Загрузите версию песни. После одобрения бонус начислится автоматически.";
      if (rewards.earned_contributions) rewardNode.textContent += "\nСрок скидки начнётся с оплаты.";
      rewardNode.textContent = typeset(rewardNode.textContent);
    } else rewardNode.textContent = "";
    const friends = rewards?.friend_rewards;
    q("friend-rewards").hidden = !showFriends;
    q("friend-rewards").textContent = showFriends ? typeset("За приглашённых друзей: " + friends.earned_discount_percent
      + "%.\nНа этот месяц: " + friends.available_discount_percent + "%.\nНа следующие месяцы: " + friends.carried_discount_percent + "%.") : "";
    q("total").hidden = !showFriends;
    q("total").textContent = showFriends ? typeset("Всего на этот месяц: " + rewards.combined_available_discount_percent + "% (максимум 40%).") : "";
    q("progress").hidden = !data.referrals_available;
    note("");
  }
  async function load(create = false) {
    if (!signedIn || busy) return;
    const current = generation; busy = true;
    try {
      const result = await send({ type: "CELIKOM_AUTH", action: create ? "referral-code" : "benefits" });
      if (current !== generation || !signedIn) return;
      if (result?.ok) { loaded = true; render(result); }
      else note(result?.error === "invalid_session" ? "Войдите в аккаунт ещё раз." : "Не удалось получить данные. Повторите позже.");
    } catch (_) { if (current === generation && signedIn) note("Нет связи с сервером."); }
    finally { if (current === generation) busy = false; }
  }
  root.addEventListener("toggle", () => { if (root.open && !loaded) void load(); });
  q("create").addEventListener("click", () => void load(true));
  q("copy").addEventListener("click", async () => {
    if (!code || !signedIn) return;
    const current = generation;
    try { await navigator.clipboard.writeText(code); if (current === generation) note("Код скопирован."); }
    catch (_) { if (current === generation) note("Выделите и скопируйте код вручную."); }
  });
  q("share").addEventListener("click", async () => {
    if (!code || !signedIn) return;
    const current = generation;
    try { await navigator.share({ title: "CELIKOM", text: "Мой код приглашения в CELIKOM: " + code }); }
    catch (error) { if (current === generation && error?.name !== "AbortError") note("Можно скопировать код."); }
  });
  return { signed(value) {
    signedIn = value; generation++; busy = false; loaded = false; code = null;
    root.hidden = true; root.open = false;
    q("rewards").textContent = ""; q("rewards").hidden = true;
    for (const key of ["friend-rewards", "total"]) { q(key).textContent = ""; q(key).hidden = true; }
    q("code").textContent = ""; q("code").hidden = true; note("");
    q("progress").textContent = value ? "Подписка и приглашения пока недоступны." : "";
    for (const key of ["create", "copy", "share"]) q(key).hidden = true;
    if (value) void load();
  } };
}
