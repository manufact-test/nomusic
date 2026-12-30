import test from 'node:test';
import assert from 'node:assert/strict';
import {createNativeResourceAdapter} from './native-resource-adapter.mjs';

const now = 1800000000000;
const url = 'https://api.celikom.example/api/v1/audio/22?token='+'a'.repeat(64)+'&expires='+Math.floor((now+180000)/1000);
const nativeUrl = url + '&celikom_native_query_guard=0';
const grant = (id='123', overrides={}) => ({
  trackId:id, approved:true, entitled:true, audioUrl:url,
  expiresAt:now+180000, mimeType:'audio/mpeg', ...overrides
});
const orig = {
  downloadInfo:{trackId:'123',key:'drm',codec:'aac',
    urls:['https://official.example/native'],url:'https://official.example/native'},
  responseTime:41
};
function resource() {
  const stats={single:0,batch:0};
  const proto={
    getFileInfo:async function(params) {
      stats.single++;
      return structuredClone({...orig,downloadInfo:{...orig.downloadInfo,trackId:String(params.trackId)}});
    },
    getFileInfoBatch:async function() {
      stats.batch++;
      return {downloadInfos:[{trackId:'123',key:'secret',codec:'aac',url:'https://official.example/'}]};
    }
  };
  return {proto,stats};
}
const create=(resolve=async id=>grant(id), settings={})=>createNativeResourceAdapter({
  resolve,allowedOrigin:'https://api.celikom.example',now:()=>now,
  deadlineMs:150,...settings
});

test('disabled is transparent: no CELIKOM request',async()=>{
  let calls=0;const a=create(async()=>{calls++;return grant()});const {proto}=resource();a.attach(proto);
  assert.deepEqual(await proto.getFileInfo({trackId:'123'}),orig);
  assert.equal(calls,0);a.dispose();
});
test('W98 mapped-source ownership is exact per track and includes real batch mappings',async()=>{
  const a=create(async id=>grant(id));const {proto}=resource();a.attach(proto);a.enable();
  assert.equal(a.hasMappedTrack('123'),false);
  await proto.getFileInfo({trackId:'123'});
  assert.equal(a.hasMappedTrack('123'),true);
  assert.equal(a.classificationForTrack('123'),'ACTIVE_REPLACEMENT');
  a.forgetMappedTrack('123');
  assert.equal(a.hasMappedTrack('123'),false);
  assert.equal(a.classificationForTrack('123'),'ORIGINAL');
  await proto.getFileInfoBatch({trackIds:['123']});
  assert.equal(a.hasMappedTrack('123'),true,'batch marks only an item actually replaced in Yandex response');
  a.dispose();
});
test('W98 authoritative no-match is ORIGINAL; transport failure is UNKNOWN',async()=>{
  const originalEvents=[];
  const originalAdapter=create(async()=>null,{onEvent:(code,id)=>originalEvents.push([code,id])});
  const x=resource();originalAdapter.attach(x.proto);originalAdapter.enable();
  await x.proto.getFileInfo({trackId:'456'});
  assert.equal(originalAdapter.classificationForTrack('456'),'ORIGINAL');
  assert.equal(originalAdapter.hasMappedTrack('456'),false);
  assert.ok(originalEvents.some(([code,id])=>code==='SOURCE_ORIGINAL'&&id==='456'));
  originalAdapter.dispose();

  const unknownEvents=[];
  const unknownAdapter=create(async()=>({transient:true}),{onEvent:(code,id)=>unknownEvents.push([code,id])});
  const y=resource();unknownAdapter.attach(y.proto);unknownAdapter.enable();
  await y.proto.getFileInfo({trackId:'789'});
  assert.equal(unknownAdapter.classificationForTrack('789'),'UNKNOWN');
  assert.equal(unknownAdapter.hasMappedTrack('789'),false);
  assert.ok(unknownEvents.some(([code,id])=>code==='SOURCE_UNKNOWN'&&id==='789'));
  unknownAdapter.dispose();
});
test('approved mp3 changes only source, leaves native response intact',async()=>{
  const a=create();const {proto}=resource();a.attach(proto);a.enable();
  const r=await proto.getFileInfo({trackId:'123'});
  assert.equal(r.responseTime,41);assert.equal(r.downloadInfo.url,nativeUrl);
  assert.deepEqual(r.downloadInfo.urls,[nativeUrl]);assert.equal(r.downloadInfo.codec,'mp3');
  assert.equal(r.downloadInfo.transport,'raw');assert.equal(r.downloadInfo.key,undefined);
  assert.equal(r.downloadInfo.bitrate,320,'MP3 must not inherit original AAC bitrate');
  assert.equal(a.status,'SOURCE_MAPPING_RETURNED_NOT_AUDIO_VERIFIED');a.dispose();
});
test('W90 native positive/negative gain stays unapplied, all approved songs audited',async()=>{
  for(const value of [3, 6.5, 12, -7.5]){
    const events=[];
    const a=create(async id=>grant(id,{gainDb:value}),{onEvent:(code,id)=>events.push([code,id])});
    const {proto}=resource();a.attach(proto);a.enable();
    const single=await proto.getFileInfo({trackId:'123'});
    assert.equal(single.downloadInfo.url,nativeUrl);
    assert.equal(single.downloadInfo.gain,false,'native Yandex gain is boolean, not admin dB');
    assert.ok(events.some(([code,id])=>code==='GAIN_CONFIGURED_NATIVE_DSP_NOT_APPLIED'&&id==='123'));
    events.length=0;
    const batch=await proto.getFileInfoBatch({trackIds:['123']});
    assert.equal(batch.downloadInfos[0].url,nativeUrl);
    assert.ok(events.some(([code,id])=>code==='GAIN_CONFIGURED_NATIVE_DSP_NOT_APPLIED'&&id==='123'));
    a.dispose();
  }
  const events=[];
  const a=create(async id=>grant(id,{gainDb:0}),{onEvent:(code,id)=>events.push([code,id])});
  const {proto}=resource();a.attach(proto);a.enable();
  await proto.getFileInfo({trackId:'123'});
  await proto.getFileInfoBatch({trackIds:['123']});
  assert.ok(!events.some(([code])=>code==='GAIN_CONFIGURED_NATIVE_DSP_NOT_APPLIED'));
  a.dispose();
});

test('W91 only server-prepared Windows variant keeps same native player and bounded URL',async()=>{
  const variantUrl=url+'&variant=windows_gain_v1';
  const events=[];
  const a=create(async id=>grant(id,{audioUrl:variantUrl,gainDb:11.5,gainApplied:true}),
    {onEvent:(code,id)=>events.push([code,id])});
  const {proto}=resource();a.attach(proto);a.enable();
  const single=await proto.getFileInfo({trackId:'123'});
  assert.equal(single.downloadInfo.url,variantUrl+'&celikom_native_query_guard=0');
  assert.equal(single.downloadInfo.gain,false);
  assert.ok(events.some(([code])=>code==='GAIN_OFFLINE_VARIANT_MAPPED'));
  assert.ok(!events.some(([code])=>code==='GAIN_CONFIGURED_NATIVE_DSP_NOT_APPLIED'));
  const batch=await proto.getFileInfoBatch({trackIds:['123']});
  assert.equal(batch.downloadInfos[0].url,single.downloadInfo.url);
  a.dispose();
  for(const bad of [
    {audioUrl:variantUrl,gainDb:11.5,gainApplied:false},
    {audioUrl:url,gainDb:11.5,gainApplied:true},
    {audioUrl:url+'&variant=malicious',gainDb:11.5,gainApplied:true},
    {audioUrl:variantUrl,gainDb:0,gainApplied:true}]) {
    const b=create(async id=>grant(id,bad));const x=resource();b.attach(x.proto);b.enable();
    assert.equal((await x.proto.getFileInfo({trackId:'123'})).downloadInfo.url,
      'https://official.example/native');
    b.dispose();
  }
});

test('approved MP4 uses AAC codec, not MP3',async()=>{
  const a=create(async id=>grant(id,{mimeType:'audio/mp4'}));const {proto}=resource();a.attach(proto);a.enable();
  assert.equal((await proto.getFileInfo({trackId:'123'})).downloadInfo.codec,'aac-mp4');a.dispose();
});
test('rejects unapproved, entitlement denied, wrong origin, wrong track',async()=>{
  for(const bad of [grant('123',{approved:false}),
    grant('123',{audioUrl:'https://evil.example/m.mp3'}),
    grant('42'),grant('123',{entitled:false})]) {
    const a=create(async()=>bad);const {proto}=resource();a.attach(proto);a.enable();
    assert.deepEqual(await proto.getFileInfo({trackId:'123'}),orig);a.dispose();
  }
});
test('native error must not be hidden behind invented file-info',async()=>{
  const a=create();const {proto}=resource();
  proto.getFileInfo=async()=>{throw new Error('native unavailable')};
  a.attach(proto);a.enable();
  await assert.rejects(()=>proto.getFileInfo({trackId:'123'}),/native unavailable/);
  a.dispose();
});
test('original error propagates when CELIKOM has no valid grant',async()=>{
  const a=create(async()=>null);const {proto}=resource();
  proto.getFileInfo=async()=>{throw new Error('native unavailable')};
  a.attach(proto);a.enable();
  await assert.rejects(()=>proto.getFileInfo({trackId:'123'}),/native unavailable/);a.dispose();
});
test('deadline avoids indefinite native playback stall',async()=>{
  const a=create(async()=>new Promise(resolve=>setTimeout(()=>resolve(grant()),90)),{deadlineMs:20});
  const {proto}=resource();a.attach(proto);a.enable();
  const t=Date.now();const r=await proto.getFileInfo({trackId:'123'});
  assert.equal(r.downloadInfo.url,'https://official.example/native');
  assert.ok(Date.now()-t<85);
  await new Promise(resolve=>setTimeout(resolve,105));
  assert.equal((await proto.getFileInfo({trackId:'123'})).downloadInfo.url,'https://official.example/native');a.dispose();
});
test('Next invalidates previous in-flight track grant',async()=>{
  let release;const a=create(id=>id==='123'
    ? new Promise(resolve=>{release=resolve}) : Promise.resolve(null));
  const {proto}=resource();a.attach(proto);a.enable();
  const first=proto.getFileInfo({trackId:'123'});
  await new Promise(resolve=>setTimeout(resolve,3));
  assert.equal((await proto.getFileInfo({trackId:'456'})).downloadInfo.trackId,'456');
  release(grant('123'));
  assert.equal((await first).downloadInfo.url,'https://official.example/native');a.dispose();
});
test('Stop cancels unresolved grant and preserves native source',async()=>{
  let release;const a=create(()=>new Promise(resolve=>{release=resolve}));
  const {proto}=resource();a.attach(proto);a.enable();
  const first=proto.getFileInfo({trackId:'123'});
  await new Promise(resolve=>setTimeout(resolve,3));a.disable();release(grant());
  assert.equal((await first).downloadInfo.url,'https://official.example/native');a.dispose();
});
test('W58 Stop disables NEW single, same-track and batch requests but cannot revoke a returned Yandex media source',async()=>{
  let calls=0;
  const a=create(async id=>{calls++;return grant(id)});
  const {proto}=resource();a.attach(proto);a.enable();
  const loaded=await proto.getFileInfo({trackId:'123'});
  assert.equal(loaded.downloadInfo.url,nativeUrl);
  assert.equal(calls,1);
  a.disable();
  assert.equal(a.enabled,false);
  assert.equal(a.status,'OFF');
  assert.equal(await a.prime('123'),false);
  // The prior result is now owned/possibly buffered by Yandex: our adapter
  // cannot retroactively replace its URL or stop already-downloaded bytes.
  assert.equal(loaded.downloadInfo.url,nativeUrl);
  const previousTrackAgain=await proto.getFileInfo({trackId:'123'});
  const followingTrack=await proto.getFileInfo({trackId:'456'});
  const batch=await proto.getFileInfoBatch({trackIds:['123','456']});
  assert.equal(previousTrackAgain.downloadInfo.url,'https://official.example/native');
  assert.equal(followingTrack.downloadInfo.url,'https://official.example/native');
  assert.equal(batch.downloadInfos[0].url,'https://official.example/');
  assert.equal(calls,1,'Stop must never make another CELIKOM resolve call');
  a.dispose();
});

test('prefetch enables batch mapping for current exact ID',async()=>{
  const a=create();const {proto,stats}=resource();a.attach(proto);a.enable();
  a.trackChanged('123');assert.equal(await a.prime('123'),true);
  const r=await proto.getFileInfoBatch({trackIds:['123','456']});
  assert.equal(r.downloadInfos[0].url,nativeUrl);assert.equal(stats.batch,1);a.dispose();
});
test('batch-first playback resolves CELIKOM without requiring single-file event',async()=>{
  let calls=0;const a=create(async()=>{calls++;return grant()});
  const {proto}=resource();a.attach(proto);a.enable();
  const r=await proto.getFileInfoBatch({trackIds:['123']});
  assert.equal(r.downloadInfos[0].url,nativeUrl);
  assert.equal(r.downloadInfos[0].key,undefined);
  assert.equal(calls,1);a.dispose();
});
test('Next in batch resolves exact future track without changing Yandex queue',async()=>{
  const queried=[];
  const a=create(async id=>{queried.push(id);return grant(id);});
  const {proto}=resource();a.attach(proto);a.enable();
  const r=await proto.getFileInfoBatch({trackIds:['123','456','789']});
  assert.deepEqual(queried,['123','456','789']);
  assert.equal(r.downloadInfos.length,1,'do not append missing Yandex queue items');
  assert.equal(r.downloadInfos[0].url,nativeUrl);
  assert.deepEqual(r.downloadInfos.map(x=>x.trackId),['123']);
  a.dispose();
});
test('batch lookup bounded to three exact ids and never expands arbitrary input',async()=>{
  const queried=[];
  const a=create(async id=>{queried.push(id);return grant(id);});
  const {proto}=resource();a.attach(proto);a.enable();
  await proto.getFileInfoBatch({trackIds:['1','2','3','4','1','bogus']});
  assert.deepEqual(queried,['1','2','3']);
  a.dispose();
});
test('Stop during pending batch reverts to Yandex native batch',async()=>{
  let release;
  const a=create(()=>new Promise(resolve=>{release=resolve;}));
  const {proto}=resource();a.attach(proto);a.enable();
  const pending=proto.getFileInfoBatch({trackIds:['123']});
  await new Promise(resolve=>setTimeout(resolve,3));
  a.disable();
  release(grant('123'));
  const r=await pending;
  assert.equal(r.downloadInfos[0].url,'https://official.example/');
  a.dispose();
});
test('batch timeout preserves original and does not hang Next',async()=>{
  const a=create(()=>new Promise(()=>{}),{deadlineMs:15});
  const {proto}=resource();a.attach(proto);a.enable();
  const started=Date.now();
  const r=await proto.getFileInfoBatch({trackIds:['123']});
  assert.ok(Date.now()-started<100);
  assert.equal(r.downloadInfos[0].url,'https://official.example/');
  a.dispose();
});

test('cleanup restores original resource methods',async()=>{
  const a=create();const {proto}=resource();
  const originalSingle=proto.getFileInfo, originalBatch=proto.getFileInfoBatch;
  a.attach(proto);a.enable();a.dispose();
  assert.equal(proto.getFileInfo,originalSingle);
  assert.equal(proto.getFileInfoBatch,originalBatch);
  assert.throws(()=>a.attach(proto),/W22_UNSUPPORTED_RESOURCE/);
});
test('never maps fuzzy IDs or arbitrary input',async()=>{
  const a=create();const {proto}=resource();a.attach(proto);a.enable();
  for(const id of ['01','x:12','../2','',null]){
    const r=await proto.getFileInfo({trackId:id});
    assert.equal(r.downloadInfo.url,'https://official.example/native');
  }
  a.dispose();
});

test('slow real Yandex metadata is awaited before applying approved source',async()=>{
  const events=[];let release;
  const a=create(async id=>grant(id),{onEvent:(code,id)=>events.push([code,id])});
  const {proto}=resource();
  proto.getFileInfo=()=>new Promise(resolve=>{release=resolve;});
  a.attach(proto);a.enable();
  let settled=false;
  const pending=proto.getFileInfo({trackId:'123'}).then(v=>{settled=true;return v;});
  await new Promise(resolve=>setTimeout(resolve,170));
  assert.equal(settled,false,'no synthetic response after 130ms');
  assert.ok(events.some(([code])=>code==='NATIVE_FILEINFO_WAIT'));
  release({...orig,extraClock:{stillNative:true}});
  const reply=await pending;
  assert.equal(reply.responseTime,41);
  assert.deepEqual(reply.extraClock,{stillNative:true});
  assert.equal(reply.downloadInfo.url,nativeUrl);
  assert.ok(!events.some(([code])=>code==='SOURCE_SYNTHETIC_RESPONSE'));
  a.dispose();
});
test('native file-info error propagates with approved grant',async()=>{
  const a=create();const {proto}=resource();
  proto.getFileInfo=async()=>{throw new Error('unavailable')};
  a.attach(proto);a.enable();
  await assert.rejects(()=>proto.getFileInfo({trackId:'123'}),/unavailable/);
  a.dispose();
});
test('unsupported Yandex file-info envelope is returned unchanged',async()=>{
  const events=[];
  const a=create(async id=>grant(id),{onEvent:code=>events.push(code)});
  const {proto}=resource();
  proto.getFileInfo=async()=>({responseTime:37,otherMetadata:{sample:true}});
  a.attach(proto);a.enable();
  const value=await proto.getFileInfo({trackId:'123'});
  assert.deepEqual(value,{responseTime:37,otherMetadata:{sample:true}});
  assert.ok(events.includes('FILEINFO_SHAPE_MISSING'));
  assert.ok(!events.includes('SOURCE_MAPPED'));
  a.dispose();
});
test('batch cannot invent absent official queue entries',async()=>{
  const a=create();const {proto}=resource();
  proto.getFileInfoBatch=async()=>({downloadInfos:[{trackId:'999',url:'https://original.example/'}],responseTime:34});
  a.attach(proto);a.enable();
  const value=await proto.getFileInfoBatch({trackIds:['123']});
  assert.deepEqual(value,{downloadInfos:[{trackId:'999',url:'https://original.example/'}],responseTime:34});
  a.dispose();
});
test('batch native failure does not create a fake successful response',async()=>{
  const a=create();const {proto}=resource();
  proto.getFileInfoBatch=async()=>{throw new Error('batch unavailable');};
  a.attach(proto);a.enable();
  await assert.rejects(()=>proto.getFileInfoBatch({trackIds:['123']}),/batch unavailable/);
  a.dispose();
});
test('no approved grant never cuts off a slow native Yandex original',async()=>{
  let release;
  const a=create(async()=>null);const {proto}=resource();
  proto.getFileInfo=()=>new Promise(r=>{release=r});
  a.attach(proto);a.enable();
  let settled=false;
  const wait=proto.getFileInfo({trackId:'123'}).then(x=>{settled=true;return x});
  await new Promise(resolve=>setTimeout(resolve,50));
  assert.equal(settled,false);
  const official={downloadInfo:{trackId:'123',url:'https://official.example/native'}};
  release(official);
  assert.deepEqual(await wait,official);
  a.dispose();
});

test('W50 MP3 mapping ignores native AAC bitrate but keeps envelope and original method safe',async()=>{
  const a=create();const {proto}=resource();
  proto.getFileInfo=async params=>({responseTime:47,requestUrl:'native-resource-api',
    downloadInfo:{trackId:String(params.trackId),codec:'aac',bitrate:128,transport:'encraw',
      key:'not-for-plaintext',urls:['https://official.example/native'],gain:true}});
  a.attach(proto);a.enable();
  const r=await proto.getFileInfo({trackId:'123'});
  assert.equal(r.responseTime,47);assert.equal(r.requestUrl,'native-resource-api');
  assert.equal(r.downloadInfo.codec,'mp3');assert.equal(r.downloadInfo.transport,'raw');
  assert.equal(r.downloadInfo.bitrate,320);assert.equal(r.downloadInfo.key,undefined);
  assert.equal(r.downloadInfo.gain,false);assert.deepEqual(r.downloadInfo.urls,[nativeUrl]);
  a.dispose();
});

test('W56 genuine DownloadInfoSource telemetry cannot corrupt signed SID/expires/token',async()=>{
  const signed=url+'&sid=7';
  const a=create(async id=>grant(id,{audioUrl:signed}));
  const {proto}=resource();a.attach(proto);a.enable();
  const mapped=(await proto.getFileInfo({trackId:'123'})).downloadInfo;
  assert.equal(mapped.urls[0],signed+'&celikom_native_query_guard=0');
  assert.equal(mapped.url,mapped.urls[0]);
  // Yandex signed-source class appends its telemetry using "?" to urls[0],
  // then the media element appends a time fragment. This models that exact
  // vendor behavior verified against the pinned 5.126.1 original ASAR.
  const requested=new URL(mapped.urls[0]+'?vsid=YT55&source_index=2#t=42');
  const original=new URL(signed);
  for(const key of ['token','expires','sid'])
    assert.equal(requested.searchParams.get(key),original.searchParams.get(key),
      key+' must survive native telemetry unchanged');
  assert.equal(requested.searchParams.get('celikom_native_query_guard'),'0?vsid=YT55');
  assert.equal(requested.searchParams.get('source_index'),'2');
  assert.equal(requested.hash,'#t=42','native seek fragment must remain intact');
  const broken=new URL(signed+'?vsid=YT55&source_index=2#t=42');
  assert.equal(broken.searchParams.get('sid'),'7?vsid=YT55');
  assert.notEqual(broken.searchParams.get('sid'),original.searchParams.get('sid'));
  a.dispose();
});
test('W56 query guard only touches validated CELIKOM native mapped source',async()=>{
  const a=create();const {proto}=resource();a.attach(proto);
  const originalBefore=await proto.getFileInfo({trackId:'123'});
  assert.equal(originalBefore.downloadInfo.url,'https://official.example/native');
  a.enable();
  const invalid=grant('123',{audioUrl:url+'&celikom_native_query_guard=0'});
  a.disable();a.enable();a.dispose();
  const b=create(async()=>invalid);const obj=resource();b.attach(obj.proto);b.enable();
  const originalAfter=await obj.proto.getFileInfo({trackId:'123'});
  assert.equal(originalAfter.downloadInfo.url,'https://official.example/native',
    'untrusted guard in grant must fail the normal signed URL validator');
  b.dispose();
});

test('W76: local failure for 13 KARAT Ты has no persistent negative cache', async () => {
  let calls = 0;
  const events = [];
  const a = create(async id => {
    assert.equal(id, '106040459');
    calls++;
    return calls === 1 ? { transient: true } : grant('106040459');
  }, {onEvent:(code,id)=>events.push([code,id])});
  const {proto}=resource();
  a.attach(proto);a.enable();
  const first=await proto.getFileInfo({trackId:'106040459'});
  assert.equal(first.downloadInfo.url,'https://official.example/native');
  assert.ok(events.some(([code,id])=>code==='RESOLVE_TRANSIENT'&&id==='106040459'));
  assert.equal(await a.prime('106040459'),true,'immediate retry must query server, not cached miss');
  const second=await proto.getFileInfo({trackId:'106040459'});
  assert.equal(second.downloadInfo.url,nativeUrl);
  assert.equal(calls,2,'prime cache prevents duplicate resolve');
  a.dispose();
});
test('W76: authoritative catalog absence remains a cached original, no transient retry',async()=>{
  let calls=0;
  const events=[];
  const a=create(async()=>{calls++;return null;},{onEvent:(code)=>events.push(code)});
  const {proto}=resource();a.attach(proto);a.enable();
  assert.equal((await proto.getFileInfo({trackId:'456'})).downloadInfo.url,
    'https://official.example/native');
  assert.equal((await proto.getFileInfo({trackId:'456'})).downloadInfo.url,
    'https://official.example/native');
  assert.equal(calls,1,'genuine no-replacement remains negative-cached');
  assert.ok(!events.includes('RESOLVE_TRANSIENT'));
  a.dispose();
});


test('rejected or failed resolver response is never cached as confirmed original',async()=>{
  let calls=0;
  const a=create(async()=>{calls++;if(calls===1)throw Error('offline');return null;});
  const {proto}=resource();a.attach(proto);a.enable();
  assert.equal(await a.prime('123'),false);
  assert.equal(a.hasConfirmedOriginal('123'),false);
  assert.equal(await a.prime('123'),false);
  assert.equal(a.hasConfirmedOriginal('123'),true);
  assert.equal(calls,2);a.dispose();
});

test('W215 selected A and prefetched B share no cancellation or identity mutation', async()=>{
  let selected='123';const replies=new Map(),signals=new Map();
  const a=create((id,signal)=>new Promise(done=>{replies.set(id,done);signals.set(id,signal);}),
    {currentEntityId:()=>selected,selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();
  const first=proto.getFileInfo({trackId:'123'});await new Promise(r=>setImmediate(r));
  const prefetch=proto.getFileInfo({trackId:'456'});await new Promise(r=>setImmediate(r));
  assert.equal(signals.get('123').aborted,false);
  replies.get('456')(grant('456'));replies.get('123')(grant('123'));
  const [ar,br]=await Promise.all([first,prefetch]);
  assert.equal(ar.downloadInfo.trackId,'123');assert.equal(br.downloadInfo.trackId,'456');
  assert.equal(ar.downloadInfo.url,nativeUrl);assert.equal(br.downloadInfo.url,nativeUrl);
  assert.equal(selected,'123');a.dispose();
});
test('W215 an actual Next suppresses the obsolete selected result, preserving B',async()=>{
  let selected='123';const replies=new Map();
  const a=create(id=>new Promise(done=>replies.set(id,done)),{currentEntityId:()=>selected,selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();
  const old=proto.getFileInfo({trackId:'123'});await new Promise(r=>setImmediate(r));
  selected='456';const next=proto.getFileInfo({trackId:'456'});await new Promise(r=>setImmediate(r));
  replies.get('456')(grant('456'));const mapped=await next;
  replies.get('123')(grant('123'));const stale=await old;
  assert.equal(mapped.downloadInfo.trackId,'456');assert.equal(mapped.downloadInfo.url,nativeUrl);
  assert.equal(stale.downloadInfo.url,'https://official.example/native');a.dispose();
});
test('W215 transient lookup retries the same source selection before returning any original',async()=>{
  let calls=0;const a=create(async()=>++calls===1?{transient:true}:grant(),
    {currentEntityId:()=> '123',selectionBudgetMs:700});
  const {proto}=resource();a.attach(proto);a.enable();
  const mapped=await proto.getFileInfo({trackId:'123'});
  assert.equal(calls,2);assert.equal(mapped.downloadInfo.url,nativeUrl);
  assert.equal(a.hasConfirmedOriginal('123'),false);assert.equal(a.hasPendingSelection('123'),false);a.dispose();
});
test('W215 network suspension waits inside one native request until fresh enable',async()=>{
  let calls=0,settled=false;const a=create(async()=>{calls++;return grant();},
    {currentEntityId:()=> '123',selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();a.suspendForNetwork();
  const pending=proto.getFileInfo({trackId:'123'}).then(v=>{settled=true;return v;});
  await new Promise(r=>setTimeout(r,25));assert.equal(calls,0);assert.equal(settled,false);
  a.enable();const mapped=await pending;
  assert.equal(calls,1);assert.equal(mapped.downloadInfo.url,nativeUrl);a.dispose();
});
test('W215 explicit Stop releases a suspended request and never accepts a late grant',async()=>{
  let calls=0;const a=create(async()=>{calls++;return grant();},{currentEntityId:()=> '123',selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();a.suspendForNetwork();
  const pending=proto.getFileInfo({trackId:'123'});await new Promise(r=>setTimeout(r,10));a.disable();
  assert.equal((await pending).downloadInfo.url,'https://official.example/native');assert.equal(calls,0);a.dispose();
});
test('W215 real outage is bounded and does not create an authoritative negative cache',async()=>{
  const b=create(async()=>({transient:true}),{currentEntityId:()=> '123',selectionBudgetMs:160});
  const {proto}=resource();b.attach(proto);b.enable();const start=Date.now();
  const original=await proto.getFileInfo({trackId:'123'});
  assert.equal(original.downloadInfo.url,'https://official.example/native');
  assert.ok(Date.now()-start<500);assert.equal(b.hasConfirmedOriginal('123'),false);b.dispose();
});

for (const batch of [false,true]) {
  test(`W215 ${batch?'batch':'single'} retries genuine vendor metadata once during route transition`,async()=>{
    const {proto,stats}=resource();const original=proto[batch?'getFileInfoBatch':'getFileInfo'];
    let tries=0;
    proto[batch?'getFileInfoBatch':'getFileInfo']=async function(...args) {
      tries++; if(tries===1) throw Error('vendor connection reset');
      assert.deepEqual(args,[batch?{trackIds:['123']}:{trackId:'123'}]);
      return original.apply(this,args);
    };
    const events=[];
    const a=create(async()=>grant(),{currentEntityId:()=> '123',selectionBudgetMs:500,onEvent:c=>events.push(c)});
    a.attach(proto);a.enable();a.setNetworkHint(true);
    const value=await (batch?proto.getFileInfoBatch({trackIds:['123']}):proto.getFileInfo({trackId:'123'}));
    assert.equal(tries,2);assert.equal(batch?stats.batch:stats.single,1);
    assert.equal(batch?value.downloadInfos[0].url:value.downloadInfo.url,nativeUrl);
    assert.ok(events.includes(batch?'NATIVE_BATCH_RETRY':'NATIVE_FILEINFO_RETRY'));a.dispose();
  });
  test(`W215 ${batch?'batch':'single'} preserves a real vendor rejection outside a route transition`,async()=>{
    const {proto}=resource();const error=Error('authoritative vendor rejection');let tries=0;
    proto[batch?'getFileInfoBatch':'getFileInfo']=async()=>{tries++;throw error;};
    const a=create(async()=>grant(),{currentEntityId:()=> '123',selectionBudgetMs:300});
    a.attach(proto);a.enable();
    await assert.rejects(batch?proto.getFileInfoBatch({trackIds:['123']}):proto.getFileInfo({trackId:'123'}),e=>e===error);
    assert.equal(tries,1);a.dispose();
  });
}
test('W215 Stop during vendor retry releases the selection and cannot map its late response',async()=>{
  const {proto}=resource();const original=proto.getFileInfo;let tries=0,release,started;
  const entered=new Promise(r=>started=r),error=Error('route reset');
  proto.getFileInfo=async function(...args) { if(++tries===1)throw error;started();await new Promise(r=>release=r);return original.apply(this,args); };
  const a=create(async()=>grant(),{currentEntityId:()=> '123',selectionBudgetMs:500});
  a.attach(proto);a.enable();a.setNetworkHint(true);
  const pending=proto.getFileInfo({trackId:'123'});const rejection=assert.rejects(pending,e=>e===error);
  await entered;a.disable();await rejection;release();await new Promise(r=>setImmediate(r));
  assert.equal(a.hasMappedTrack('123'),false);assert.equal(a.hasPendingSelection('123'),false);a.dispose();
});
test('W215 a stalled vendor retry is bounded and keeps its genuine failure',async()=>{
  const {proto}=resource();let tries=0;const error=Error('native reset');
  proto.getFileInfo=async()=>{if(++tries===1)throw error;return new Promise(()=>{});};
  const a=create(async()=>grant(),{currentEntityId:()=> '123',selectionBudgetMs:80});a.attach(proto);a.enable();a.setNetworkHint(true);
  const start=Date.now();await assert.rejects(proto.getFileInfo({trackId:'123'}),e=>e===error);
  assert.equal(tries,2);assert.ok(Date.now()-start<500);assert.equal(a.hasMappedTrack('123'),false);a.dispose();
});
test('W215 concurrent same-ID single and batch share one lookup while preserving both native envelopes',async()=>{
  let done,calls=0;
  const a=create(()=>{calls++;return new Promise(r=>done=r);},{currentEntityId:()=> '123',selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();
  const single=proto.getFileInfo({trackId:'123'}),batch=proto.getFileInfoBatch({trackIds:['123']});
  await new Promise(r=>setImmediate(r));assert.equal(calls,1);done(grant());
  const [s,b]=await Promise.all([single,batch]);assert.equal(s.responseTime,41);
  assert.equal(s.downloadInfo.url,nativeUrl);assert.equal(b.downloadInfos[0].url,nativeUrl);a.dispose();
});
test('W215 A to B to A out-of-order results remain bound to their own IDs',async()=>{
  let selected='123';const replies=new Map();
  const a=create(id=>new Promise(r=>replies.set(id,r)),{currentEntityId:()=>selected,selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();
  const a1=proto.getFileInfo({trackId:'123'});await new Promise(r=>setImmediate(r));
  selected='456';const b=proto.getFileInfo({trackId:'456'});await new Promise(r=>setImmediate(r));
  selected='123';const a2=proto.getFileInfo({trackId:'123'});
  replies.get('456')(grant('456'));replies.get('123')(grant('123'));
  const [first,other,back]=await Promise.all([a1,b,a2]);
  assert.equal(first.downloadInfo.trackId,'123');assert.equal(back.downloadInfo.trackId,'123');
  assert.equal(first.downloadInfo.url,nativeUrl);assert.equal(back.downloadInfo.url,nativeUrl);
  assert.equal(other.downloadInfo.trackId,'456');assert.equal(other.downloadInfo.url,'https://official.example/native');a.dispose();
});
test('W215 real missing version completes immediately without retrying',async()=>{
  let calls=0;const a=create(async()=>{calls++;return null;},{currentEntityId:()=> '123',selectionBudgetMs:500});
  const {proto}=resource();a.attach(proto);a.enable();const start=Date.now();
  assert.equal((await proto.getFileInfo({trackId:'123'})).downloadInfo.url,'https://official.example/native');
  assert.equal(calls,1);assert.ok(Date.now()-start<100);assert.equal(a.hasConfirmedOriginal('123'),true);a.dispose();
});

test('W216 mapped source ownership survives native cache cloning without conflating A and B',async()=>{
 const a=create(async id=>grant(id,{audioUrl:url.replace('/audio/22','/audio/'+id)}));
 const {proto}=resource();a.attach(proto);a.enable();
 const first=(await proto.getFileInfo({trackId:'123'})).downloadInfo;
 const other=(await proto.getFileInfo({trackId:'456'})).downloadInfo;
 assert.equal(a.identifyMappedSource(structuredClone(first)),'123');
 assert.equal(a.identifyMappedSource(structuredClone(other)),'456');
 assert.equal(a.identifyMappedSource({trackId:'123',urls:['https://official.example/native']}),'');
 a.disable();assert.equal(a.identifyMappedSource(first),'123','identity alone never enables playback');
 a.dispose();assert.equal(a.identifyMappedSource(first),'');
});
