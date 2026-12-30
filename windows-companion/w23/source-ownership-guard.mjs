// The vendor writes an awaited download source back to its queue entity. Keep
// that handoff bound to the entity's actual identity, including cached sources.
const id = value => {
  const s = typeof value === 'number' && Number.isSafeInteger(value) ? String(value) : value;
  return typeof s === 'string' && /^[1-9][0-9]{0,23}$/.test(s) ? s : '';
};
export const entityTrackId = entity => { try { return id(entity?.data?.meta?.id); } catch { return ''; } };
export function guardMediaSource(original, {active, identify, onEvent = () => {}}) {
  const emit = (code, track) => { try { onEvent(code, track); } catch {} };
  return async function(params, ...rest) {
    if (!active()) return original.call(this, params, ...rest);
    const entity = params?.entity;
    for (let attempt = 0; attempt < 2; attempt++) {
      const before = entityTrackId(entity);
      const source = await original.call(this,
        attempt ? {...params, disableCache:true} : params, ...rest);
      if (!active()) return source;
      const after = entityTrackId(entity);
      const actual = identify(source?.data); // Only a recorded CELIKOM source is authoritative here.
      if (!after || (!actual && before === after) || actual === after) return source;
      emit('SOURCE_HANDOFF_IDENTITY_MISMATCH', after);
      if (actual) emit('SOURCE_HANDOFF_OBSERVED_TRACK', actual);
      // A late/preloaded A source must never be handed to the caller as B.
      // Retry the genuine vendor provider for the SAME entity, bypassing cache.
      if (attempt === 0) { emit('SOURCE_HANDOFF_IDENTITY_RETRY', after); continue; }
      if (entity?.mediaSourceData === source) entity.mediaSourceData = null;
      emit('SOURCE_HANDOFF_IDENTITY_BLOCKED', after);
      throw new Error('CELIKOM_SOURCE_IDENTITY_MISMATCH');
    }
  };
}
