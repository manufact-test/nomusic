// Exact module addresses observed in signed official Yandex archives.
// IDs can be reused by an unrelated lazy chunk: inspect factory TEXT first,
// never execute unrelated modules or enumerate the vendor's whole module table.
export const VENDOR_PLAYER_MODULE_IDS = Object.freeze([7123, 27277]);
function candidates(requireFn) {
  if (typeof requireFn !== 'function' || typeof requireFn.m !== 'object' || !requireFn.m) return [];
  return VENDOR_PLAYER_MODULE_IDS.filter(id => {
    const factory=requireFn.m[id];
    if(typeof factory!=='function')return false;
    try {
      const source=Function.prototype.toString.call(factory);
      return source.includes('reloadEntity')&&source.includes('playbackState')&&source.includes('mediaController');
    } catch {return false;}
  });
}
export function hasVendorPlayerModule(requireFn) {return candidates(requireFn).length>0;}
export function vendorPlayerModuleId(requireFn) {
  const present=candidates(requireFn);
  return present.length===1?present[0]:null;
}
