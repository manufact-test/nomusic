// Shared presentation/permissions contract; playback source remains independent.
export function trackState(value) {
  if(!value||!['none','pending','approved'].includes(value.status))throw Error('upload_status_unavailable');
  const request=value.request_status??'none';
  if(!['none','pending','reviewed','rejected'].includes(request))throw Error('upload_status_unavailable');
  const state=value.status==='none'?(request==='pending'?'requested':request):value.status;
  const canSuggest=value.status==='none'&&request==='none',canUpload=value.status==='none';
  if(value.state!==undefined&&value.state!==state)throw Error('upload_status_unavailable');
  if(value.can_suggest!==undefined&&value.can_suggest!==canSuggest)throw Error('upload_status_unavailable');
  if(value.can_upload!==undefined&&value.can_upload!==canUpload)throw Error('upload_status_unavailable');
  return {status:value.status,request_status:request,state,can_suggest:canSuggest,can_upload:canUpload};
}
export function trackStateLabel(value){
  const s=trackState(value);
  return {none:'Версия песни CELIKOM ещё не загружена',requested:'Песня предложена · ожидает загрузки версии',
    pending:'Версия песни CELIKOM на проверке',approved:'Версия песни CELIKOM доступна для подмены',
    reviewed:'Предложение рассмотрено · версия ещё не загружена',rejected:'Предложение отклонено · версия ещё не загружена'}[s.state];
}
