// Exact module addresses observed in signed official Yandex archives.
// Never enumerate/execute unrelated factories or guess an unknown player.
export const VENDOR_PLAYER_MODULE_IDS = Object.freeze([7123, 27277]);
export function vendorPlayerModuleId(requireFn) {
  if (typeof requireFn !== 'function' || typeof requireFn.m !== 'object' || !requireFn.m) return null;
  const present = VENDOR_PLAYER_MODULE_IDS.filter(id => typeof requireFn.m[id] === 'function');
  return present.length === 1 ? present[0] : null;
}
