import {access,readFile,writeFile,mkdtemp,rm,mkdir} from 'node:fs/promises';
import {spawn,spawnSync} from 'node:child_process';
import {get as httpGet} from 'node:http';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {fileURLToPath,pathToFileURL} from 'node:url';
import {stripTypeScriptTypes} from 'node:module';
let binary,extraBrowserArgs=[];
if(process.env.CELIKOM_USE_SPARTICUZ_CHROMIUM==='1'){
 const {default:chromium,inflate,setupLambdaEnvironment}=await import('@sparticuz/chromium');
 chromium.setGraphicsMode=false;
 const moduleUrl=import.meta.resolve('@sparticuz/chromium');
 const binDir=fileURLToPath(new URL('../bin/',moduleUrl));
 console.log('Chromium fixture: extracting headless binary and fonts; WebGL disabled, SwiftShader omitted');
 binary=await inflate(join(binDir,'chromium.br'));
 await inflate(join(binDir,'fonts.tar.br'));
 const al2023Archive=join(binDir,'al2023.tar.br');
 try{await access(join(tmpdir(),'al2023','lib'));}catch{
  await rm(join(tmpdir(),'al2023'),{recursive:true,force:true});
  await inflate(al2023Archive);
 }
 setupLambdaEnvironment(join(tmpdir(),'al2023','lib'));
 extraBrowserArgs=chromium.args;
 console.log('Chromium fixture: browser files ready');
}else{
 for(const p of [process.env.CELIKOM_BROWSER_BINARY,'/usr/bin/google-chrome','/usr/bin/google-chrome-stable','/usr/bin/chromium']){if(!p)continue;try{await access(p);binary=p;break}catch{}}
 if(process.env.CELIKOM_BROWSER_BINARY&&binary!==process.env.CELIKOM_BROWSER_BINARY)throw Error('Requested browser binary unavailable');
}
if(!binary){if(process.env.REQUIRE_BROWSER_AUDIO==='1')throw Error('Chromium required');console.log('Audio gain native check deferred to CI');process.exit(0);}
const directory=await mkdtemp(join(tmpdir(),'celikom-gain-'));
try{
 const ui=await readFile('server/src/Admin/audio-gain.js','utf8');
 const player=await readFile('extension/dist/unpacked/player/replacement-player.js','utf8');
 const syncCode=await readFile('extension/dist/unpacked/player/sync-engine.js','utf8');
 const failOpenCode=await readFile('extension/dist/unpacked/player/fail-open-controller.js','utf8'),controllerCode=await readFile('extension/dist/unpacked/player/replacement-controller.js','utf8');
 const core=await readFile('extension/dist/unpacked/player/core.js','utf8'),adapterCode=await readFile('extension/dist/unpacked/adapters/yandex-music-adapter.js','utf8');
 const guardCode=await readFile('extension/dist/unpacked/player/original-audio-guard.js','utf8'),mainCode=await readFile('extension/dist/unpacked/player/main-world-entry.js','utf8');
 const dsp=ui.slice(0,ui.indexOf('\n(()=>'));
 const deployed=player.slice(player.indexOf('function createGainChain'),player.indexOf('class ReplacementPlayer'));
 const canonical=s=>stripTypeScriptTypes(s,{mode:'transform'}).trim();
 if(canonical(deployed)!==canonical(dsp))throw Error('Admin/player DSP mismatch');
 const m4aFile=join(directory,'synthetic.m4a');
 const encoded=spawnSync('ffmpeg',['-v','error','-f','lavfi','-i','sine=frequency=660:duration=3','-c:a','aac','-b:a','128k',m4aFile]);
 if(encoded.status!==0)throw Error('Synthetic M4A encoder required');
 const m4a=await readFile(m4aFile);
 const mp3File=join(directory,'synthetic.mp3');
 const encodedMp3=spawnSync('ffmpeg',['-v','error','-f','lavfi','-i','sine=frequency=440:duration=3','-c:a','libmp3lame','-b:a','128k',mp3File]);
 if(encodedMp3.status!==0)throw Error('Synthetic MP3 encoder required');
 const mp3=await readFile(mp3File);
 const seekFile=join(directory,'seek.mp3');
 const seekEncoded=spawnSync('ffmpeg',['-v','error','-f','lavfi','-i','sine=frequency=440:duration=60','-c:a','libmp3lame','-b:a','128k',seekFile]);
 if(seekEncoded.status!==0)throw Error('Long synthetic MP3 encoder required');
 const seekMp3=await readFile(seekFile);
 if(process.env.CELIKOM_REMOVE_FFMPEG_AFTER_FIXTURES==='1'&&process.env.CELIKOM_FFMPEG_BINARY){
  await rm(process.env.CELIKOM_FFMPEG_BINARY,{force:true});
  console.log('Audio fixtures ready; released temporary FFmpeg binary before Chromium extraction');
 }
 const bytes=await readFile('extension/assets/test-audio.mp3');
 const css=await readFile('server/src/Admin/admin-style.css','utf8');
 const html=`<!doctype html><html><head><style>${css}</style></head><body><main><div class="player-wrap" id="audio-version-5"><audio data-gain-audio data-gain-db="0" controls></audio></div><details class="detail-toggle" data-gain-toggle><summary>Громкость версии</summary><form class="audio-gain-form" method="post" action="/admin/audio-gain" data-audio-gain data-audio-id="audio-version-5"><input type="hidden" name="csrf" value="fixture"><input type="hidden" name="gain_before" value="0"><label>Громкость версии <output data-gain-value>0 дБ</output></label><div class="audio-gain-controls"><span>Тише</span><input name="gain_db" type="range" min="-12" max="12" step="0.5" value="0"><span>Громче</span></div><button type="button" data-gain-reset>Исходная громкость</button><button type="submit">Сохранить громкость</button><p data-gain-note>Прослушайте и сохраните</p><p data-gain-save-status hidden></p></form></details><details><summary>Технические сведения</summary></details></main><script>${ui}\n${core}\n${adapterCode}\n${guardCode}\n${mainCode}\n${player}\n${syncCode}\n${failOpenCode}\n${controllerCode}\n(async()=>{try{
 const check=(v,m)=>{if(!v)throw Error(m)};
 const render=async(db,amplitude)=>{document.body.dataset.gainStep='offline '+db;
  const context=new OfflineAudioContext(1,44100,44100),source=context.createBufferSource(),buffer=context.createBuffer(1,44100,44100),signal=buffer.getChannelData(0);
  for(let i=0;i<signal.length;i++)signal[i]=amplitude*Math.sin(2*Math.PI*440*i/44100);source.buffer=buffer;
  const facade={currentTime:0,destination:context.destination,createMediaElementSource:()=>source,createGain:()=>context.createGain(),createDynamicsCompressor:()=>context.createDynamicsCompressor(),createWaveShaper:()=>context.createWaveShaper()};
  createGainChain(facade,null,db);source.start();const audio=(await context.startRendering()).getChannelData(0);const kept=audio.slice(10000);return {rms:Math.sqrt(kept.reduce((n,x)=>n+x*x,0)/kept.length),peak:Math.max(...kept.map(Math.abs))};
 };
 const base=await render(0,0.03),boost=await render(6,0.03),quiet=await render(-6,0.03),loud=await render(12,0.95);
 check(boost.rms/base.rms>1.9&&boost.rms/base.rms<2.1,'quiet signal boost '+JSON.stringify({base,boost,quiet,loud,ratio:boost.rms/base.rms}));check(quiet.rms/base.rms>0.49&&quiet.rms/base.rms<0.52,'attenuation');check(loud.peak<=0.9801,'peak ceiling');
 document.body.dataset.gainStep='actual media';
 const {ReplacementPlayer}=globalThis.__CELIKOM_REPLACEMENT_PLAYER_V1__,fatal=[];
 const p=new ReplacementPlayer(window,r=>fatal.push(r));await p.prepare({url:'data:audio/mpeg;base64,${bytes.toString('base64')}',demoLoop:true,gainDb:6});
 check(p.gainContext.state==='running','real media gain context');p.applyState({volume:.4,muted:false,playbackRate:1});p.play();await new Promise(r=>setTimeout(r,150));check(!p.audio.paused&&p.audio.volume===.4,'real amplified media playback and volume sync');
 p.applyState({volume:.3,muted:true,playbackRate:1});check(p.audio.muted,'mute sync');const context=p.gainContext;p.destroy();await new Promise(r=>setTimeout(r,50));check(context.state==='closed'&&!p.audio.isConnected,'gain cleanup');check(fatal.length===0,'no media errors');
 document.body.dataset.gainStep='M4A direct playback';
 const m4aBytes=Uint8Array.from(atob('${m4a.toString('base64')}'),c=>c.charCodeAt(0));
 let m4aRequests=0;
 // Floki has no physical audio output. Keep the actual Chromium decoder and gain graph
 // running against Chrome's documented silent sink; never change production behavior.
 class HeadlessSilentAudioContext extends AudioContext {
  async resume(){
   if(!this._silentSinkReady){
    if(typeof this.setSinkId!=='function')throw Error('Chrome silent audio sink unsupported');
    this._silentSinkReady=this.setSinkId({type:'none'});
   }
   await this._silentSinkReady;
   return super.resume();
  }
 }
 const m4aEnvironment={document,URL,AbortController,AudioContext:HeadlessSilentAudioContext,setTimeout:window.setTimeout.bind(window),clearTimeout:window.clearTimeout.bind(window),fetch:async(url,options)=>{
  m4aRequests++;if(m4aRequests===1)return new Response('{}',{status:503,headers:{'content-type':'application/json'}});const range=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);check(Boolean(range),'M4A signed Range');
  const from=Number(range[1]),last=Math.min(Number(range[2]),m4aBytes.length-1);
  return new Response(m4aBytes.slice(from,last+1),{status:206,headers:{'Content-Type':'audio/mp4','Content-Range':'bytes '+from+'-'+last+'/'+m4aBytes.length}});
 }};
 const direct=new ReplacementPlayer(m4aEnvironment,r=>fatal.push(r));
 await direct.prepare({url:'https://private.example/audio',mimeType:'audio/mp4',durationMs:3023,gainDb:6});
 check(!direct.mediaSource&&direct.audio.src.startsWith('blob:'),'M4A original container through native decoder');
 check(Math.abs(direct.audio.duration-3)<.1&&m4aRequests===2,'M4A temporary 503 retried in place and native duration preserved');
 direct.applyState({volume:1,muted:false,playbackRate:1});direct.play();
 for(let i=0;i<60&&(direct.audio.paused||direct.audio.currentTime<=0);i++)await new Promise(r=>setTimeout(r,50));
 check(!direct.audio.paused&&direct.audio.currentTime>0,'M4A native plays '+JSON.stringify({paused:direct.audio.paused,currentTime:direct.audio.currentTime,readyState:direct.audio.readyState,networkState:direct.audio.networkState,duration:direct.audio.duration,gainState:direct.gainContext?.state,gainClock:direct.gainContext?.currentTime,error:direct.audio.error?.message,fatal}));
 direct.audio.currentTime=1;
 await new Promise(r=>direct.audio.addEventListener('seeked',r,{once:true}));check(Math.abs(direct.audio.currentTime-1)<.3,'M4A native seeks');direct.pause();check(direct.audio.paused,'M4A pauses');direct.destroy();check(direct.audio.muted&&!direct.audio.getAttribute('src'),'M4A destroy releases local source');

 document.body.dataset.gainStep='actual MP3 MSE ranges';
 const mp3Bytes=Uint8Array.from(atob('${mp3.toString('base64')}'),c=>c.charCodeAt(0));
 const streaming=new ReplacementPlayer({...m4aEnvironment,MediaSource,fetch:async(url,options)=>{
  const match=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);check(Boolean(match),'MP3 range');
  const from=Number(match[1]),last=Math.min(Number(match[2]),mp3Bytes.length-1);
  return new Response(mp3Bytes.slice(from,last+1),{status:206,headers:{'content-type':'audio/mpeg','content-range':'bytes '+from+'-'+last+'/'+mp3Bytes.length}});
 }},r=>fatal.push(r));
 await streaming.prepare({url:'https://private.example/audio',mimeType:'audio/mpeg',durationMs:3030});
 check(streaming.audio.readyState>=2&&streaming.mediaSource,'actual MP3 MSE decoder loads');
 streaming.applyState({volume:1,muted:false,playbackRate:1});streaming.play();for(let i=0;i<40&&(streaming.audio.paused||streaming.audio.currentTime<=0);i++)await new Promise(r=>setTimeout(r,50));
 check(streaming.audio.currentTime>0&&!streaming.audio.paused,'actual MP3 MSE plays');streaming.destroy();

 document.body.dataset.gainStep='paused native cache authorization and rapid resume';
 const renewalTag='"'+'e'.repeat(64)+'-1"';let renewalReads=0;
 const renewalEnv={...m4aEnvironment,fetch:async(url,options)=>{
  renewalReads++;const match=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);
  const from=Number(match[1]),last=Math.min(Number(match[2]),m4aBytes.length-1);
  return new Response(m4aBytes.slice(from,last+1),{status:206,headers:{'content-type':'audio/mp4','content-range':'bytes '+from+'-'+last+'/'+m4aBytes.length,'etag':renewalTag}});
 }};
 const renewal=new ReplacementPlayer(renewalEnv,r=>fatal.push(r)),renewalAsset={url:'https://private.example/renewal?token=old',replacementId:901,version:1,mimeType:'audio/mp4',durationMs:3023,gainDb:6};
 await renewal.prepare(renewalAsset);check(renewalReads===1,'cold native file has one bounded HTTP request');
 const renewalSeek=new Promise(r=>renewal.audio.addEventListener('seeked',r,{once:true}));renewal.audio.currentTime=1;await renewalSeek;
 const renewalAudio=renewal.audio,renewalContext=renewal.gainContext,renewalPosition=renewal.audio.currentTime;
 check(await renewal.revalidateAuthorization({...renewalAsset,url:'https://private.example/renewal?token=fresh'}),'new signed grant checked against loaded bytes');
 check(renewalReads===2&&renewal.audio===renewalAudio&&renewal.gainContext===renewalContext&&renewal.audio.currentTime===renewalPosition,'authorization renewal preserves decoder, gain graph and paused position');
 await renewalContext.suspend();let unblockResume;const resumeGate=new Promise(r=>unblockResume=r),realResume=renewalContext.resume.bind(renewalContext);
 renewalContext.resume=async()=>{await resumeGate;return realResume();};
 renewal.play();await Promise.resolve();renewal.pause();renewal.play();unblockResume();
 for(let i=0;i<30&&renewal.audio.paused;i++)await new Promise(r=>setTimeout(r,10));
 check(!renewal.audio.paused,'rapid pause/resume starts actual native audio without a polling snapshot');renewal.destroy();

 document.body.dataset.gainStep='late intro aligns decoded audio before native mute';
 const introMaster=document.createElement('audio');document.body.append(introMaster);
 const introMasterUrl=URL.createObjectURL(new Blob([mp3Bytes],{type:'audio/mpeg'}));
 const introMasterLoaded=new Promise(r=>introMaster.addEventListener('loadeddata',r,{once:true}));introMaster.src=introMasterUrl;introMaster.load();await introMasterLoaded;
 const introMasterSeek=new Promise(r=>introMaster.addEventListener('seeked',r,{once:true}));introMaster.currentTime=.1;await introMasterSeek;await introMaster.play();
 const lateGuard=new __CELIKOM_ORIGINAL_GUARD_V1__.OriginalAudioGuard();let lateGuardCount=0;
 const lateSnapshot=()=>({observedAt:Date.now(),track:{id:'902',confidence:260,ambiguous:false,metadata:{durationMs:3030}},
  player:{mediaId:'intro-master',currentTime:introMaster.currentTime,duration:introMaster.duration,paused:introMaster.paused,seeking:introMaster.seeking,ended:introMaster.ended,readyState:introMaster.readyState,volume:1,muted:false,playbackRate:1}});
 const lateEnvironment={...m4aEnvironment,MediaSource,fetch:async(url,options)=>{
  await new Promise(r=>setTimeout(r,450));const match=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);
  const from=Number(match[1]),last=Math.min(Number(match[2]),mp3Bytes.length-1);
  return new Response(mp3Bytes.slice(from,last+1),{status:206,headers:{'content-type':'audio/mpeg','content-range':'bytes '+from+'-'+last+'/'+mp3Bytes.length}});
 }};
 const lateBridge={sessionId:'native-late-intro',isHealthy:()=>true,getSnapshot:async()=>lateSnapshot(),post(){},request:async(type,payload)=>{
  if(type==='GUARD_ENGAGE'){
   const audio=lateEngine.operation.player.audio;
   check(!audio.seeking&&audio.readyState>=3,'original cannot be muted while intro decoder is seeking');
   check(Math.abs(audio.currentTime-introMaster.currentTime)<.1,'intro position is ready before native mute');
   lateGuardCount++;lateGuard.engage(introMaster,'intro-master',payload.token);return {snapshot:lateSnapshot()};
  }
  if(type==='GUARD_RELEASE')return lateGuard.release(payload.token);return {};
 }};
 const lateEngine=new __CELIKOM_REPLACEMENT_CONTROLLER_V1__.ReplacementController(lateBridge,lateEnvironment,{resolveAsset:async()=>({found:true,url:'https://private.example/late-intro',mimeType:'audio/mpeg',durationMs:3030,expiresAt:Date.now()+600000})});
 let lateTick;
 try{
  lateEngine.configure(true,'');lateEngine.update(lateSnapshot());lateTick=setInterval(()=>lateEngine.update(lateSnapshot()),20);
  for(let i=0;i<100&&lateEngine.phase!=='REPLACEMENT_ACTIVE';i++)await new Promise(r=>setTimeout(r,20));
  check(lateEngine.phase==='REPLACEMENT_ACTIVE'&&lateGuardCount===1,'delayed ordinary MP3 intro adopts once after priming');
  await new Promise(r=>setTimeout(r,100));check(!lateEngine.operation.player.audio.paused&&!lateEngine.operation.player.audio.seeking,'primed intro continues without a second decoder seek');
 }finally{clearInterval(lateTick);lateEngine.destroy();lateGuard.release();introMaster.pause();introMaster.remove();URL.revokeObjectURL(introMasterUrl);}

 document.body.dataset.gainStep='eleven-second first MP3 headers';
 let slowCalls=0;const slowStart=performance.now();
 const slow=new ReplacementPlayer({...m4aEnvironment,MediaSource,fetch:async(url,options)=>{
  slowCalls++;await new Promise((resolve,reject)=>{
   const timer=setTimeout(resolve,11000);
   options.signal.addEventListener('abort',()=>{clearTimeout(timer);reject(new DOMException('Aborted','AbortError'));},{once:true});
  });
  return new Response(mp3Bytes,{status:206,headers:{'content-type':'audio/mpeg','content-range':'bytes 0-'+(mp3Bytes.length-1)+'/'+mp3Bytes.length}});
 }},r=>fatal.push(r));
 try{
  await slow.prepare({url:'https://private.example/slow',mimeType:'audio/mpeg',durationMs:3030});
  check(performance.now()-slowStart>=10500,'real transport wait exceeded old deadline');
  check(slowCalls===1&&slow.audio.readyState>=2&&slow.audio.muted,'delayed first request decodes without a retry and remains muted until activation');
  slow.applyState({volume:1,muted:false,playbackRate:1});slow.play();
  for(let i=0;i<40&&(slow.audio.paused||slow.audio.currentTime<=0);i++)await new Promise(r=>setTimeout(r,50));
  check(!slow.audio.paused&&slow.audio.currentTime>0,'delayed native MP3 actually plays');
 }finally{slow.destroy();}

 document.body.dataset.gainStep='delayed MP3 seek completion';
 const seekBytes=Uint8Array.from(atob('${seekMp3.toString('base64')}'),c=>c.charCodeAt(0));
 let releaseTail;const tailGate=new Promise(r=>releaseTail=r);
 const delayed=new ReplacementPlayer({...m4aEnvironment,MediaSource,fetch:async(url,options)=>{
  const range=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);
  const from=Number(range[1]),last=Math.min(Number(range[2]),seekBytes.length-1);
  if(from>0)await tailGate;
  return new Response(seekBytes.slice(from,last+1),{status:206,headers:{'content-type':'audio/mpeg','content-range':'bytes '+from+'-'+last+'/'+seekBytes.length}});
 }},r=>fatal.push(r));
 await delayed.prepare({url:'https://private.example/seek',mimeType:'audio/mpeg',durationMs:60030});
 const timeProperty=Object.getOwnPropertyDescriptor(HTMLMediaElement.prototype,'currentTime');let seekWrites=0;
 Object.defineProperty(delayed.audio,'currentTime',{configurable:true,get(){return timeProperty.get.call(this)},set(value){seekWrites++;timeProperty.set.call(this,value)}});
 const seekSync=new __CELIKOM_SYNC_ENGINE_V1__.SyncEngine(),seekStart=Date.now();
 const seekSnapshot={observedAt:seekStart,player:{currentTime:50,duration:60,paused:false,ended:false,seeking:false,readyState:4,playbackRate:1,volume:1,muted:false}};
 seekSync.sync(delayed,seekSnapshot,true,seekStart);
 check(delayed.audio.seeking,'actual MP3 seek waits for missing bytes');
 for(let i=0;i<12;i++){await new Promise(r=>setTimeout(r,100));seekSync.sync(delayed,seekSnapshot,false,Date.now());}
 check(seekWrites===1,'pending native decoder seek is not restarted by drift ticks: '+seekWrites);
 releaseTail();await delayed.streamTask;
 for(let i=0;i<60&&(delayed.audio.seeking||delayed.audio.currentTime<=50);i++)await new Promise(r=>setTimeout(r,50));
 check(!delayed.audio.seeking&&!delayed.audio.paused&&delayed.audio.currentTime>50,'actual buffered seek resumes playback');
 check(!delayed.diagnostics().seeking&&delayed.diagnostics().stream.phase==='complete','active decoder diagnostics');
 delayed.destroy();check(fatal.length===0,'no delayed-seek fatal');

 document.body.dataset.gainStep='live approval from complete native MP3 while original advances';
 const liveMaster=document.createElement('audio');liveMaster.hidden=true;document.body.append(liveMaster);
 const liveUrl=URL.createObjectURL(new Blob([seekBytes],{type:'audio/mpeg'}));
 const liveLoaded=new Promise(r=>liveMaster.addEventListener('loadeddata',r,{once:true}));liveMaster.src=liveUrl;liveMaster.load();await liveLoaded;
 const liveSeek=new Promise(r=>liveMaster.addEventListener('seeked',r,{once:true}));liveMaster.currentTime=42;await liveSeek;await liveMaster.play();
 const liveGuard=new __CELIKOM_ORIGINAL_GUARD_V1__.OriginalAudioGuard();let liveReads=0,livePlayers=0,liveDelayed=false,liveUnlock,liveApproved=false;
 const liveTail=new Promise(r=>liveUnlock=r);
 const liveSnapshot=()=>({observedAt:Date.now(),track:{id:'202',confidence:260,ambiguous:false,metadata:{durationMs:60030}},guard:liveGuard.state(),
  player:{mediaId:'approval-master',currentTime:liveMaster.currentTime,duration:liveMaster.duration,paused:liveMaster.paused,seeking:liveMaster.seeking,ended:liveMaster.ended,readyState:liveMaster.readyState,volume:liveMaster.volume,muted:liveMaster.muted,playbackRate:1}});
 const liveBridge={sessionId:'approval-real-mp3',isHealthy:()=>true,getSnapshot:async()=>liveSnapshot(),post(){},request:async(type,payload)=>{
  if(type==='GUARD_ENGAGE'){
   check(!liveEngine.operation.player.mediaSource,'live join must not use MediaSource');
   check(liveEngine.operation.player.audio.readyState>=3&&!liveEngine.operation.player.audio.seeking,'approved MP3 guard waits for completed middle seek');
   liveGuard.engage(liveMaster,'approval-master',payload.token);return{snapshot:liveSnapshot()};
  }
  if(type==='GUARD_RELEASE')return liveGuard.release(payload.token);
  return{};
 }};
 const liveEnvironment={...m4aEnvironment,MediaSource,fetch:async(url,options)=>{
  const range=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);const from=Number(range[1]),last=Math.min(Number(range[2]),seekBytes.length-1);
  if(from===0)liveReads++;
  if(last>=524288&&!liveDelayed){liveDelayed=true;await liveTail;}
  return new Response(seekBytes.slice(from,last+1),{status:206,headers:{'content-type':'audio/mpeg','content-range':'bytes '+from+'-'+last+'/'+seekBytes.length}});
 }};
 const liveEngine=new __CELIKOM_REPLACEMENT_CONTROLLER_V1__.ReplacementController(liveBridge,liveEnvironment,{resolveAsset:async()=>liveApproved?({found:true,url:'https://private.example/just-approved',mimeType:'audio/mpeg',durationMs:60030,expiresAt:Date.now()+60000}):({found:false}),
  createPlayer:onFatal=>{livePlayers++;return new ReplacementPlayer(liveEnvironment,onFatal);}});
 let liveTick;
 try{
  liveEngine.configure(true,'');liveEngine.update(liveSnapshot());
  for(let i=0;i<50&&!liveEngine.negativeResolution;i++)await new Promise(r=>setTimeout(r,10));
  check(liveEngine.phase==='IDLE'&&!liveGuard.state().active,'unapproved song leaves original playing');
  liveApproved=true;liveEngine.negativeResolution.until=Date.now()-1;liveEngine.tick();
  liveTick=setInterval(()=>{liveEngine.update(liveSnapshot());liveEngine.tick();},100);
  await new Promise(r=>setTimeout(r,1800));
  check(!liveMaster.paused&&!liveMaster.muted&&liveMaster.currentTime>43,'fully downloading approved middle keeps original running beyond old join deadline');
  check(liveEngine.phase==='PREPARING'&&livePlayers===1&&liveReads===1,'complete-file join retains one in-flight decoder without retries');
  liveUnlock();
  for(let i=0;i<120&&liveEngine.phase!=='REPLACEMENT_ACTIVE';i++)await new Promise(r=>setTimeout(r,50));
  check(liveEngine.phase==='REPLACEMENT_ACTIVE'&&!liveEngine.lastError,'approved complete MP3 automatically adopts without reload');
  const livePlayer=liveEngine.operation.player;
  for(let i=0;i<40&&(livePlayer.audio.paused||livePlayer.audio.seeking);i++)await new Promise(r=>setTimeout(r,25));
  check(!livePlayer.audio.paused&&!livePlayer.audio.seeking&&Math.abs(livePlayer.audio.currentTime-liveMaster.currentTime)<.35,'real approved MP3 plays aligned to current original');
  check(livePlayers===1&&liveReads===1&&liveEngine.restoreCount===0,'approval avoids load-destroy-retry loop');
  liveMaster.pause();liveEngine.update(liveSnapshot());check(livePlayer.audio.paused,'pause remains effective after live approval');
 }finally{clearInterval(liveTick);liveUnlock();liveEngine.destroy();liveGuard.release();liveMaster.pause();liveMaster.remove();URL.revokeObjectURL(liveUrl);}

 document.body.dataset.gainStep='seeks during controller download';
 const waitUntil=async(fn,label)=>{for(let i=0;i<100;i++){if(fn())return;await new Promise(r=>setTimeout(r,30));}throw Error(label);};
 let unlockFirst,markFirst;const firstGate=new Promise(r=>unlockFirst=r),firstStarted=new Promise(r=>markFirst=r);let firstReads=0;
 const incidentEnvironment={...m4aEnvironment,MediaSource,fetch:async(url,options)=>{
  const range=/^bytes=(\\d+)-(\\d+)$/.exec(options.headers.Range);
  const from=Number(range[1]),last=Math.min(Number(range[2]),seekBytes.length-1);
  if(from===0){firstReads++;markFirst();await firstGate;}
  return new Response(seekBytes.slice(from,last+1),{status:206,headers:{'content-type':'audio/mpeg','content-range':'bytes '+from+'-'+last+'/'+seekBytes.length}});
 }};
 let incidentSnapshot={observedAt:Date.now(),track:{id:'101',confidence:260,ambiguous:false,metadata:{durationMs:60030}},player:{mediaId:'incident-master',currentTime:.1,duration:60.03,paused:false,seeking:false,ended:false,readyState:4,volume:1,muted:false,playbackRate:1}};
 const incidentBridge={sessionId:'incident-test',isHealthy:()=>true,getSnapshot:async()=>incidentSnapshot,post(){},request:async(type)=>type==='GUARD_ENGAGE'?{snapshot:incidentSnapshot}:{released:true}};
 const incident=new __CELIKOM_REPLACEMENT_CONTROLLER_V1__.ReplacementController(incidentBridge,incidentEnvironment,{resolveAsset:async()=>({found:true,url:'https://private.example/controller-seek',mimeType:'audio/mpeg',durationMs:60030,expiresAt:Date.now()+60000,replacementId:101,version:1})});
 const incidentUpdate=(time,seeking)=>{incidentSnapshot={...incidentSnapshot,observedAt:Date.now(),player:{...incidentSnapshot.player,currentTime:time,seeking,readyState:seeking?1:4}};incident.update(incidentSnapshot,'SEEK');};
 incident.configure(true,'');incident.update(incidentSnapshot);await firstStarted;const operation=incident.operation;
 incidentUpdate(20,true);incidentUpdate(38,true);check(incident.operation===operation,'loading survives repeated same-track seeks');
 unlockFirst();await waitUntil(()=>operation.loaded,'native preparation finishes during source seek');
 check(incident.phase==='PREPARING'&&incident.operation===operation,'prepared decoder waits for source readiness');
 incidentUpdate(38,false);await waitUntil(()=>incident.phase==='REPLACEMENT_ACTIVE','prepared operation activates after source seek');
 await waitUntil(()=>!operation.player.audio.seeking&&!operation.player.audio.paused&&operation.player.audio.currentTime>38,'native replacement resumes at final seek target');
 check(firstReads===1&&incident.restoreCount===0&&incident.activationCount===1,'one native download; no preparation cancellation');
 incident.configure(false,'');await waitUntil(()=>incident.phase==='IDLE','Stop releases native replacement');
 incident.destroy();

 document.body.dataset.gainStep='native stream transition';
 const blob=await fetch('data:audio/mpeg;base64,${bytes.toString('base64')}').then(r=>r.blob());
 const master=document.createElement('audio');master.hidden=true;master.muted=true;document.body.append(master);
 const urls=[URL.createObjectURL(blob),URL.createObjectURL(blob)];
 const ready=()=>new Promise((resolve,reject)=>{master.addEventListener('loadeddata',resolve,{once:true});master.addEventListener('error',reject,{once:true});});
 let loaded=ready();master.src=urls[0];master.load();await loaded;
 navigator.mediaSession.metadata=new MediaMetadata({title:'Fixture A',artist:'CELIKOM'});
 const adapter=__CELIKOM_YANDEX_ADAPTER_V1__.createAdapter(window);let previous=null,latest;
 for(const [id,title] of [['11','Fixture A'],['12','Fixture B']])adapter.ingestTrackPayload({id,title,artists:[{name:'CELIKOM'}],durationMs:Math.round(master.duration*1000)},'native-fixture');
 const observe=s=>{latest=s;if(previous&&s.track.id!=='11')previous.destroy();};
 adapter.mount({onSnapshot:observe,onPlayerEvent:e=>observe(e.snapshot)});
 try{
  check(latest.track.id==='11','native initial identity');
  const playerBar=document.createElement('section');playerBar.className='PlayerBar_root__fixture';
  playerBar.innerHTML='<a class="Meta_title__fixture" href="https://music.yandex.ru/album/1/track/13">Fixture A</a><span class="Meta_artistCaption__fixture">CELIKOM</span>';
  document.body.append(playerBar);
  try{
   const duplicateAdapter=__CELIKOM_YANDEX_ADAPTER_V1__.createAdapter({window,document,navigator,location:{href:'https://music.yandex.ru/',origin:'https://music.yandex.ru'}});
   for(const id of ['11','13'])duplicateAdapter.ingestTrackPayload({id,title:'Fixture A',artists:[{name:'CELIKOM'}],durationMs:Math.round(master.duration*1000)},'native-fixture');
   check(duplicateAdapter.trackState(master).id==='13','native DOM current title link resolves duplicate recording ID');
   playerBar.querySelector('a').hidden=true;
   check(duplicateAdapter.trackState(master).id===null,'native hidden title link cannot resolve duplicate recording');
  }finally{playerBar.remove();}
  previous=new ReplacementPlayer(window,r=>fatal.push(r));await previous.prepare({url:urls[0],demoLoop:true});previous.applyState({volume:.4,muted:false,playbackRate:1});previous.play();await new Promise(r=>setTimeout(r,50));check(!previous.audio.paused,'native previous replacement plays');
  loaded=ready();master.src=urls[1];
  const playing=master.play();check(previous.destroyed&&previous.audio.paused&&previous.audio.muted,'native old replacement silent before new play');await loaded;await playing;
  check(adapter.getSnapshot().track.id===null,'native stale metadata cannot restart previous recording');
  navigator.mediaSession.metadata=new MediaMetadata({title:'Fixture B',artist:'CELIKOM'});
  check(latest.track.id==='12','native metadata setter refresh is synchronous');
 }finally{previous?.destroy();adapter.unmount();master.pause();master.remove();for(const url of urls)URL.revokeObjectURL(url);}

 document.body.dataset.gainStep='native original handoff';
 const original=document.createElement('audio');original.hidden=true;document.body.append(original);
 const source=URL.createObjectURL(blob),loadedOriginal=new Promise((resolve,reject)=>{original.addEventListener('loadeddata',resolve,{once:true});original.addEventListener('error',reject,{once:true});});original.src=source;original.load();await loadedOriginal;await original.play();
 navigator.mediaSession.metadata=new MediaMetadata({title:'Fixture A',artist:'CELIKOM'});
 window.__STATE_PATCHES__=[[...['Fixture A','Fixture B'].map((title,index)=>({id:String(11+index),title,artists:[{name:'CELIKOM'}],durationMs:Math.round(original.duration*1000)}))]];
 const channel=__CELIKOM_PLAYER_CORE_V1__.CHANNEL,sessionId='native-handoff-session';let requestId=0;
 const message=(type,payload={},id=null)=>window.postMessage({channel,protocolVersion:1,direction:'to-main',sessionId,type,payload,requestId:id},'*');
 const exchange=(type,payload={})=>new Promise((resolve,reject)=>{const id=String(++requestId);const timer=setTimeout(()=>{window.removeEventListener('message',listener);reject(Error('native handoff response timeout'));},3000);const listener=e=>{if(e.source===window&&e.data?.direction==='from-main'&&e.data?.sessionId===sessionId&&e.data?.requestId===id){clearTimeout(timer);window.removeEventListener('message',listener);if(e.data.payload.ok)resolve(e.data.payload.result);else reject(Error(e.data.payload.error));}};window.addEventListener('message',listener);message('REQUEST',{type,payload},id);});
 message('INIT');await new Promise(r=>setTimeout(r,30));
 const snapshot=await exchange('GET_SNAPSHOT');
 const physicalMute=()=>Object.getOwnPropertyDescriptor(HTMLMediaElement.prototype,'muted').get.call(original);
 message('POLICY_UPDATE',{revision:1,enabled:true});await exchange('GET_SNAPSHOT');
 original.pause();const firstPlay=original.play();check(physicalMute(),'first native play after refresh is muted synchronously');await firstPlay;
 await exchange('GUARD_ENGAGE',{trackId:'11',mediaId:snapshot.player.mediaId,token:sessionId+':1'});
 check(physicalMute(),'native original guard');
 const old=new ReplacementPlayer(window,r=>fatal.push(r));await old.prepare({url:source,demoLoop:true});old.applyState({volume:.4,muted:false,playbackRate:1});old.play();await new Promise(r=>setTimeout(r,30));
 navigator.mediaSession.metadata=new MediaMetadata({title:'Fixture B',artist:'CELIKOM'});
 check(old.audio.paused&&old.audio.muted,'native old replacement silenced');check(physicalMute(),'native OLD ORIGINAL stays silent while metadata is ahead of stream');
 await exchange('GUARD_RELEASE',{token:sessionId+':1',reason:'guard-lost:master-binding-changed'});check(physicalMute(),'old controller acknowledgement does not unmute old original');
 await new Promise(r=>setTimeout(r,850));
 const nextSource=URL.createObjectURL(blob);let audibleEvents=[];
 const verifySilent=e=>{if(!physicalMute())audibleEvents.push(e.type)};
 for(const event of ['emptied','loadstart','loadedmetadata','canplay','play','playing'])original.addEventListener(event,verifySilent);
 const nextLoaded=new Promise((resolve,reject)=>{original.addEventListener('loadeddata',resolve,{once:true});original.addEventListener('error',reject,{once:true})});
 original.src=nextSource;original.load();await nextLoaded;await original.play();
 await new Promise(r=>setTimeout(r,200));
 check(physicalMute()&&audibleEvents.length===0,'slow metadata-first transition stays silent past old deadline through actual new play');
 await exchange('GUARD_ENGAGE',{trackId:'12',mediaId:snapshot.player.mediaId,token:sessionId+':3',preparing:true});
 await new Promise(r=>setTimeout(r,80));check(physicalMute(),'verified preparation reserves transition silence');
 for(const event of ['emptied','loadstart','loadedmetadata','canplay','play','playing'])original.removeEventListener(event,verifySilent);
 original.volume=.23;
 await exchange('GUARD_ENGAGE',{trackId:'12',mediaId:snapshot.player.mediaId,token:sessionId+':3'});check(physicalMute(),'handoff has no unmuted interval');
 await exchange('GUARD_RELEASE',{token:sessionId+':3',reason:'manual-original'});check(!physicalMute()&&original.volume===.23,'manual restore preserves intent');
 await exchange('GUARD_ENGAGE',{trackId:'12',mediaId:snapshot.player.mediaId,token:sessionId+':4'});
 navigator.mediaSession.metadata=new MediaMetadata({title:'Fixture A',artist:'CELIKOM'});
 check(physicalMute(),'next transition protected before negative verdict');
 await exchange('GUARD_TRANSITION_END',{token:sessionId+':5',trackId:'11',mediaId:snapshot.player.mediaId});check(!physicalMute(),'unmapped song immediately restores original');
 old.destroy();
 document.body.dataset.gainStep='bounded native intro';
 message('POLICY_UPDATE',{revision:2,enabled:true,holdIntro:true,reset:true});await exchange('GET_SNAPSHOT');
 original.pause();
 const introSource=URL.createObjectURL(blob),introLoaded=new Promise(r=>original.addEventListener('loadeddata',r,{once:true}));
 original.src=introSource;original.load();await introLoaded;
 const introSeek=new Promise(r=>original.addEventListener('seeked',r,{once:true}));original.currentTime=.1;await introSeek;
 const heldPlay=original.play();check(original.paused&&physicalMute(),'bounded intro holds native play at validated beginning');
 await new Promise(r=>setTimeout(r,80));check(original.paused&&Math.abs(original.currentTime-.1)<.01,'native intro clock cannot run ahead while preparing');
 await exchange('GUARD_ENGAGE',{trackId:'11',mediaId:snapshot.player.mediaId,token:sessionId+':6',preparing:true});
 await exchange('GUARD_ENGAGE',{trackId:'11',mediaId:snapshot.player.mediaId,token:sessionId+':6'});await heldPlay;
 check(!original.paused&&physicalMute(),'ready replacement releases exactly the pending native play');
 await exchange('GUARD_RELEASE',{token:sessionId+':6',reason:'manual-original'});
 original.pause();
 __CELIKOM_MAIN_BRIDGE_V1__.destroy();original.pause();original.remove();URL.revokeObjectURL(source);URL.revokeObjectURL(nextSource);URL.revokeObjectURL(introSource);

 const toggle=document.querySelector('[data-gain-toggle]');check(!toggle.open,'gain collapsed initially');toggle.open=true;
 const input=document.querySelector('[name=gain_db]');input.value='6';input.dispatchEvent(new Event('input'));await new Promise(r=>setTimeout(r,50));check(document.querySelector('[data-gain-value]').textContent==='+6 дБ','slider display');
 document.querySelector('[data-gain-reset]').click();check(input.value==='0','reset');
 input.value='12';input.dispatchEvent(new Event('input'));check(input.style.getPropertyValue('--gain-fill')==='100%','max fills entire track');
 let saves=0;const oldFetch=window.fetch;window.fetch=async(url,options)=>{if(options?.method==='POST'){saves++;return new Response(JSON.stringify({saved:true,gain_db:12}),{headers:{'Content-Type':'application/json'}});}return oldFetch(url,options);};
 const position=scrollY,address=location.href,form=document.querySelector('[data-audio-gain]');
 form.requestSubmit();form.dispatchEvent(new Event('submit',{cancelable:true}));await new Promise(r=>setTimeout(r,100));
 check(saves===1,'one save');check(document.querySelector('[data-gain-save-status]').textContent==='Громкость сохранена.','inline confirmation');check(document.querySelector('[name=gain_before]').value==='12','next-save lease');check(scrollY===position&&location.href===address&&toggle.open,'save preserves scroll, URL and disclosure');window.fetch=oldFetch;

 check(document.documentElement.scrollWidth<=innerWidth,'mixer horizontal layout');document.body.dataset.gainResult='pass';
 }catch(e){document.body.dataset.gainResult=e.message+' at '+document.body.dataset.gainStep+' '+e.stack}})();</script></body></html>`;
 const file=join(directory,'gain.html');await writeFile(file,html);await mkdir('dist/layout-proof',{recursive:true});
 const version=spawnSync(binary,['--version'],{encoding:'utf8'});if(version.status!==0)throw Error('Chromium could not start: '+(version.stderr||version.stdout||'unknown error'));console.log('Browser gate: '+String(version.stdout||version.stderr).trim());
 const usePipe=process.env.CELIKOM_USE_SPARTICUZ_CHROMIUM==='1';
 const headlessArgs=usePipe?[]:['--headless=new'];
 const debugArgs=usePipe?['--remote-debugging-pipe']:['--remote-debugging-port=0'];
 const stdio=usePipe?['pipe','pipe','pipe','pipe','pipe']:['ignore','ignore','pipe'];
 const browserArgs=[...headlessArgs,'--no-sandbox','--disable-gpu','--disable-vulkan','--disable-dev-shm-usage','--mute-audio','--autoplay-policy=no-user-gesture-required','--window-size=420,600',...debugArgs,'--user-data-dir='+join(directory,'profile')];
 if(!usePipe)browserArgs.push(pathToFileURL(file).href);
 browserArgs.push(...extraBrowserArgs);
 const browser=spawn(binary,browserArgs,{stdio,detached:process.platform!=='win32'});
 /* Keep bounded synthetic-fixture launch diagnostics when Chrome cannot start. */
 let launchError='';browser.stderr.on('data',chunk=>{launchError=(launchError+chunk.toString()).slice(-3000);});
 const exited=new Promise(resolve=>browser.once('exit',resolve));
 let socket,pipeWrite;
 try{
  const pause=ms=>new Promise(r=>setTimeout(r,ms));
  let call,lastStep='browser startup';
  if(usePipe){
   pipeWrite=browser.stdio[3];
   const pipeRead=browser.stdio[4];
   let input=Buffer.alloc(0),id=0;
   const pending=new Map();
   const rejectPending=error=>{for(const entry of pending.values())entry.reject(error);pending.clear();};
   pipeRead.on('data',chunk=>{
    input=Buffer.concat([input,chunk]);
    let boundary;
    while((boundary=input.indexOf(0))!==-1){
     const raw=input.subarray(0,boundary).toString();
     input=input.subarray(boundary+1);
     if(!raw)continue;
     let message;
     try{message=JSON.parse(raw);}catch(error){rejectPending(Error('Invalid Chromium pipe message: '+error.message));continue;}
     if(pending.has(message.id)){
      const entry=pending.get(message.id);pending.delete(message.id);
      if(message.error)entry.reject(Error(message.error.message));else entry.resolve(message.result||{});
     }
    }
   });
   pipeRead.on('error',rejectPending);
   pipeRead.on('close',()=>rejectPending(Error('Chromium debugging pipe closed: '+launchError)));
   const send=(method,params={},sessionId)=>new Promise((resolve,reject)=>{
    const seq=++id,timer=setTimeout(()=>{pending.delete(seq);reject(Error('Browser pipe RPC timeout: '+method+' at '+lastStep+'; stderr: '+launchError));},10000);
    pending.set(seq,{resolve:value=>{clearTimeout(timer);resolve(value);},reject:error=>{clearTimeout(timer);reject(error);}});
    const message={id:seq,method,params};if(sessionId)message.sessionId=sessionId;
    pipeWrite.write(JSON.stringify(message)+'\0',error=>{if(error){clearTimeout(timer);pending.delete(seq);reject(error);}});
   });
   const created=await send('Target.createTarget',{url:pathToFileURL(file).href});
   if(!created.targetId)throw Error('Chromium did not create the audio fixture page');
   const attached=await send('Target.attachToTarget',{targetId:created.targetId,flatten:true});
   if(!attached.sessionId)throw Error('Chromium could not attach to its fixture page');
   const sessionId=attached.sessionId;
   call=(method,params={})=>send(method,params,sessionId);
   console.log('Chromium DevTools pipe connected');
  }else{
   let port;
   for(let i=0;i<600&&!port;i++){try{port=(await readFile(join(directory,'profile','DevToolsActivePort'),'utf8')).split('\n')[0].trim();}catch{}if(!port)await pause(50);}
   if(!port)throw Error('Chrome debug port unavailable: '+launchError);
   console.log('Chrome DevTools port: '+port+'; waiting up to 15 seconds for the listener');
   const getJson=url=>new Promise((resolve,reject)=>{
    const request=httpGet(url,response=>{
     let body='';
     response.setEncoding('utf8');
     response.on('data',chunk=>{body+=chunk;});
     response.on('end',()=>{
      if(response.statusCode!==200){reject(Error('HTTP '+response.statusCode+': '+body.slice(0,500)));return;}
      try{resolve(JSON.parse(body));}catch(error){reject(error);}
     });
    });
    request.setTimeout(1500,()=>request.destroy(Error('DevTools HTTP timeout')));
    request.on('error',reject);
   });
   let pages,lastFetchError;
   for(let i=0;i<300&&!pages;i++){
    if(browser.exitCode!==null)break;
    try{pages=await getJson('http://127.0.0.1:'+port+'/json/list');}
    catch(error){lastFetchError=error;}
    if(!pages)await pause(50);
   }
   if(!pages)throw Error('Chrome DevTools endpoint did not become ready: '+(lastFetchError?.message||'no response')+'; exit='+browser.exitCode+'; stderr: '+launchError);
   const page=pages.find(x=>x.type==='page');if(!page)throw Error('Chrome page unavailable; stderr: '+launchError);
   socket=new WebSocket(page.webSocketDebuggerUrl);await new Promise((resolve,reject)=>{socket.onopen=resolve;socket.onerror=reject;});
   let id=0;const pending=new Map();
   socket.onclose=()=>{for(const {reject} of pending.values())reject(Error('Browser closed during media test: '+launchError));pending.clear();};
   socket.onmessage=event=>{const message=JSON.parse(event.data);if(pending.has(message.id)){const entry=pending.get(message.id);pending.delete(message.id);if(message.error)entry.reject(Error(message.error.message));else entry.resolve(message.result||{});}};
   call=(method,params={})=>new Promise((resolve,reject)=>{
    const seq=++id,timer=setTimeout(()=>{pending.delete(seq);reject(Error('Browser RPC timeout: '+method+' at '+lastStep));},5000);
    pending.set(seq,{resolve:value=>{clearTimeout(timer);resolve(value);},reject:error=>{clearTimeout(timer);reject(error);}});
    socket.send(JSON.stringify({id:seq,method,params}));
   });
  }
 let state;
  for(let i=0;i<400;i++){
   const r=await call('Runtime.evaluate',{expression:'JSON.stringify({result:document.body?.dataset.gainResult,step:document.body?.dataset.gainStep})',returnByValue:true});
   state=JSON.parse(r.result.value||'{}');if(state.step&&state.step!==lastStep){lastStep=state.step;console.log('Media fixture: '+lastStep);}if(state.result)break;await pause(100);
  }
  if(state?.result!=='pass')throw Error('Audio gain browser: '+(state?.result||'no result at '+state?.step));
  const shot=await call('Page.captureScreenshot',{format:'png'});await writeFile(join(process.cwd(),'dist/layout-proof/audio-gain.png'),Buffer.from(shot.data,'base64'));
 }finally{socket?.close();pipeWrite?.end();if(process.platform==='win32')spawnSync('taskkill',['/PID',String(browser.pid),'/T','/F'],{stdio:'ignore'});else {try{process.kill(-browser.pid,'SIGTERM');}catch{browser.kill('SIGTERM');}}await Promise.race([exited,new Promise(resolve=>setTimeout(resolve,1500))]);browser.stderr.destroy();}
 console.log('Native audio gain: actual decoded media, amplitude boost/attenuation/ceiling, volume/mute/cleanup, native stale-track transition/old-original mute handoff and admin slider/reset PASS');
}finally{await rm(directory,{recursive:true,force:true,maxRetries:5,retryDelay:100});}
