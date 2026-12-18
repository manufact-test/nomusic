import type { ExtensionState } from "../shared/messages.js";
export function playbackPresentation(state: ExtensionState) {
  if (state.track?.playbackMismatch) return {label:"Сбой плеера Яндекса",retry:true,
    startDisabled:false,startLabel:"Обновить Яндекс"};
  const waiting=state.phase==="PREPARING";
  const retry=state.phase==="ERROR"||Boolean(state.manualBypass||state.suspended||(!waiting&&state.replacementError));
  const label=waiting ? state.preparation?.stream?.phase==="retry-wait"?"Восстанавливаем загрузку…":state.preparation?.stage==="loading"?"Загружаем аудио…":"Проверяем подмену…"
    :state.phase==="READY"?"Включён · играет оригинал":null;
  return {label,retry,startDisabled:state.enabled&&!retry,startLabel:retry?"Повторить":"Старт"};
}

export function canRestoreOriginal(state: ExtensionState | null) {
  return Boolean(state?.enabled && state.phase === "REPLACEMENT_ACTIVE"
    && !state.suspended && !state.manualBypass);
}
