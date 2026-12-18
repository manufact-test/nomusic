(function registerReplacementPlayer(root) {
  "use strict";
  const KEY = "__CELIKOM_REPLACEMENT_PLAYER_V1__";
  if (root[KEY]) return;
  // One verified native asset per content-script lifetime; never persisted.
  let nativeCache = null;
function createGainChain(context, audio, db) {
  const source=context.createMediaElementSource(audio),gain=context.createGain();
  const limiter=context.createDynamicsCompressor(),compensation=context.createGain(),ceiling=context.createWaveShaper();
  limiter.threshold.value=-1;limiter.knee.value=0;limiter.ratio.value=20;limiter.attack.value=0.001;limiter.release.value=0.1;
  // Web Audio fixed makeup gain: cancel it so the slider controls the actual quiet-signal gain.
  // https://webaudio.github.io/web-audio-api/#computing-the-makeup-gain
  compensation.gain.value=Math.pow(10,limiter.threshold.value*(1-1/limiter.ratio.value)*0.6/20);
  const curve=new Float32Array(4097);for(let i=0;i<curve.length;i++)curve[i]=Math.max(-0.98,Math.min(0.98,i*2/(curve.length-1)-1));
  ceiling.curve=curve;ceiling.oversample="none";
  source.connect(gain);limiter.connect(compensation);compensation.connect(ceiling);ceiling.connect(context.destination);
  let positive=null;
  const set=(value)=>{
    if(!Number.isFinite(value)||value< -12||value>12)throw new Error("invalid_audio_gain");
    const next=value>0;
    if(next!==positive){gain.disconnect();gain.connect(next?limiter:context.destination);positive=next;}
    gain.gain.setTargetAtTime(Math.pow(10,value/20),context.currentTime,0.01);
  };
  set(db);
  return {set,destroy(){for(const node of [source,gain,limiter,compensation,ceiling]){try{node.disconnect();}catch{}}}};
}

  class ReplacementPlayer {
    constructor(environment, onFatal) {
      this.environment = environment;
      this.onFatal = onFatal;
      this.destroyed = false;
      this.cancelLoad = null;
      this.playRevision = 0;
      this.playPending = false;
      this.wantPlay = false;
      this.blobUrl = null;
      this.fetchAbort = null;
      this.gainContext = null;this.gainChain = null;
      this.mediaSource = null;
      this.sourceBuffer = null;
      this.streamTask = null;
      this.streamState={phase:"idle",offset:0,receivedBytes:0,httpStatus:null};
      this.mediaEvents = [];
      this.audio = environment.document.createElement("audio");
      for (const event of ["waiting", "stalled", "seeking", "seeked", "playing", "pause", "ended", "error"]) {
        this.audio.addEventListener(event, () => {
          if (this.destroyed) return;
          const audio = this.audio;
          this.mediaEvents.push({at:Date.now(),event,timeMs:Math.round(audio.currentTime*1000),
            readyState:audio.readyState,seeking:Boolean(audio.seeking),paused:audio.paused});
          if (this.mediaEvents.length > 64) this.mediaEvents.shift();
        });
      }
      this.audio.dataset.celikomReplacement = "true";
      this.audio.hidden = true;
      this.audio.preload = "auto";
      this.audio.muted = true;
      this.audio.addEventListener("error", () => { if (!this.destroyed) onFatal("replacement-media-error", { mediaErrorCode: this.audio.error?.code || 0 }); });
      this.audio.addEventListener("ended", () => { if (!this.destroyed && !this.demoLoop) onFatal("replacement-ended"); });
    }
    async pumpRemote(asset) {
      // Page media-src permits blob: but rejects the private HTTPS origin.
      /* Commit complete verified ranges; shorten them on slow routes. */
      const source = this.mediaSource;
      const abort = this.fetchAbort;
      const waitForSourceOpen = async () => {
        if (source.readyState === "open") return;
        await new Promise((resolve, reject) => {
          const cleanup = () => {
            this.environment.clearTimeout(timeout);
            source.removeEventListener("sourceopen", opened);
            abort.signal.removeEventListener("abort", cancelled);
          };
          const opened = () => { cleanup(); resolve(); };
          const cancelled = () => { cleanup(); reject(new Error("remote-stream-cancelled")); };
          const timeout = this.environment.setTimeout(() => { cleanup(); reject(new Error("remote-stream-timeout")); }, 10000);
          source.addEventListener("sourceopen", opened, { once: true });
          abort.signal.addEventListener("abort", cancelled, { once: true });
        });
      };
      this.streamState.phase="source-open";
      await waitForSourceOpen();
      if (this.destroyed || abort.signal.aborted) return;
      const buffer = source.addSourceBuffer("audio/mpeg");
      this.sourceBuffer = buffer;
      source.duration = asset.durationMs / 1000;
      const append = async (bytes) => {
        if (this.destroyed || abort.signal.aborted) return;
        await new Promise((resolve, reject) => {
          const cleanup = () => {
            this.environment.clearTimeout(timeout);
            buffer.removeEventListener("updateend", done);
            buffer.removeEventListener("error", failed);
            abort.signal.removeEventListener("abort", cancelled);
          };
          const done = () => { cleanup(); resolve(); };
          const failed = () => { cleanup(); reject(new Error("remote-buffer-error")); };
          const cancelled = () => { cleanup(); reject(new Error("remote-stream-cancelled")); };
          const timeout = this.environment.setTimeout(() => { cleanup(); reject(new Error("remote-buffer-timeout")); }, 10000);
          buffer.addEventListener("updateend", done, { once: true });
          buffer.addEventListener("error", failed, { once: true });
          abort.signal.addEventListener("abort", cancelled, { once: true });
          try { buffer.appendBuffer(bytes); } catch (_error) { cleanup(); reject(new Error("remote-buffer-error")); }
        });
      };
      let total = null;
      let offset = 0;
      const chunkSize = 512 * 1024;
      let nextRequestSize = chunkSize;
      let retainedRetries = 0;
      const maxSize = 30 * 1024 * 1024;
      while (!this.destroyed && !abort.signal.aborted && (total === null || offset < total)) {
        if (Number.isFinite(asset.expiresAt) && asset.expiresAt<=Date.now()) throw new Error("audio-token-expired");
        let rangeTimedOut=false, rangeAbort=null;
        this.streamState.rangeDeadlineAt=Date.now()+15000;
        const rangeTimer=this.environment.setTimeout(()=>{rangeTimedOut=true;this.streamState.phase="timeout";rangeAbort?.abort();},15000);
        try {
        /* A short first range reduces startup transfer without shrinking steady buffering.
           Large metadata headers continue through the same contiguous range loop. */
        const requestSize = offset === 0 ? 64 * 1024 : nextRequestSize;
        const lastRequested = total === null
          ? offset + requestSize - 1 : Math.min(total - 1, offset + requestSize - 1);
        let bytes, nextOffset;
        let attempt = 0;
        // A failed header/body read has not committed bytes to the decoder.
        // Retry that exact signed range in place, retaining buffered playback.
        // Validation, revoked access, decoder errors and deadlines still fail open.
        for (;;) {
          Object.assign(this.streamState,{phase:"headers",offset,httpStatus:null,requestAt:Date.now(),partialBytes:0,attempts:attempt+1});
          const requestAbort = new this.environment.AbortController();
          rangeAbort=requestAbort;
          const cancelRequest = () => requestAbort.abort();
          abort.signal.addEventListener("abort", cancelRequest, {once:true});
          if (abort.signal.aborted) cancelRequest();
          let idleTimer;
          try {
            const response = await this.environment.fetch(asset.url, {
              method: "GET",
              headers: { Range: "bytes=" + offset + "-" + lastRequested },
              credentials: "omit", cache: "no-store", redirect: "error", signal: requestAbort.signal
            });
            this.streamState.httpStatus=response.status;
            if (response.status !== 206) {
              try { await response.body?.cancel(); } catch (_error) { /* status remains authoritative */ }
              const edgeBlock = [401,403,429].includes(response.status) && response.headers?.get?.("content-type")?.includes("text/html");
              const error = new Error(edgeBlock ? "remote-stream-route-blocked" : "remote-stream-http");
              error.streamDetail = { httpStatus: response.status, offset, attempts: attempt + 1 };
              throw error;
            }
            if (!(response.headers.get("content-type") || "").toLowerCase().startsWith("audio/mpeg")) {
              throw new Error("remote-stream-format");
            }
            const match = /^bytes ([0-9]+)-([0-9]+)\/([0-9]+)$/.exec(response.headers.get("content-range") || "");
            if (!match) throw new Error("remote-stream-range");
            const from = Number(match[1]), last = Number(match[2]), length = Number(match[3]);
            if (!Number.isSafeInteger(length) || length < 1 || length > maxSize
                || from !== offset || last < from || last > lastRequested
                || (total !== null && length !== total)) throw new Error("remote-stream-range");
            if (total !== null && this.loadedIdentity && response.headers.get("etag") !== this.loadedIdentity.etag)
              throw new Error("remote-stream-range");
            if (total === null) this.rememberAssetIdentity(asset, response, length);
            total = length;
            this.streamState.phase="body";
            Object.assign(this.streamState, {partialBytes:0, lastProgressAt:Date.now(), attempts:attempt+1});
            const armIdle = () => {
              this.environment.clearTimeout(idleTimer);
              idleTimer = this.environment.setTimeout(() => requestAbort.abort(), 4000);
            };
            armIdle();
            if (response.body?.getReader) {
              const reader = response.body.getReader(), chunks = [];
              let received = 0;
              try {
                for (;;) {
                  const {done, value} = await reader.read();
                  if (done) break;
                  received += value.byteLength;
                  if (received > last-from+1 || received > requestSize) throw new Error("remote-stream-range");
                  if (value.byteLength) {
                    chunks.push(value);
                    Object.assign(this.streamState, {partialBytes:received, lastProgressAt:Date.now()});
                    armIdle();
                  }
                }
              } finally { try { await reader.cancel(); } catch {} }
              const joined = new Uint8Array(received); let cursor = 0;
              for (const chunk of chunks) { joined.set(chunk, cursor); cursor += chunk.byteLength; }
              bytes = joined.buffer;
            } else bytes = await response.arrayBuffer();
            this.environment.clearTimeout(idleTimer);
            if (bytes.byteLength !== last - from + 1 || bytes.byteLength > requestSize) {
              throw new Error("remote-stream-range");
            }
            nextOffset = last + 1;
            // Aim for roughly one second of transfer per commit. Include header
            // latency, keep fast routes at 512 KiB and bound request overhead
            // at 64 KiB. No new playback delay, partial append or deadline.
            const elapsed = Math.max(1, Date.now() - this.streamState.requestAt);
            nextRequestSize = Math.max(64 * 1024, Math.min(chunkSize,
              Math.floor(bytes.byteLength * 1000 / elapsed / 16384) * 16384));
            break;
          } catch (error) {
            if (this.destroyed || (abort.signal.aborted && this.streamState.phase!=="timeout")) return;
            if (rangeTimedOut || this.streamState.phase==="timeout") throw new Error("remote-stream-timeout");
            const networkFailure = (error instanceof TypeError || error?.name==="TypeError" || error?.name==="AbortError")
              && ["headers","body"].includes(this.streamState.phase);
            const temporaryHttp = error?.message==="remote-stream-http"
              && [429,502,503,504].includes(error.streamDetail?.httpStatus);
            if (!networkFailure && !temporaryHttp) throw error;
            if (attempt >= 2) {
              if (!networkFailure) throw error;
              const failure=new Error("remote-stream-network");
              failure.streamDetail={...this.streamState,offset,attempts:attempt+1};
              throw failure;
            }
          } finally {
            this.environment.clearTimeout(idleTimer);
            abort.signal.removeEventListener("abort", cancelRequest);
          }
          attempt++;
          this.streamState.phase="retry-wait";
          await new Promise((resolve) => {
            const done = () => {
              this.environment.clearTimeout(timer);
              abort.signal.removeEventListener("abort", done);
              resolve();
            };
            const timer = this.environment.setTimeout(done, attempt * 500);
            abort.signal.addEventListener("abort", done, { once: true });
            if (abort.signal.aborted) done();
          });
          if (this.destroyed) return;
          if (rangeTimedOut) throw new Error("remote-stream-timeout");
          if (abort.signal.aborted) {
            if (this.streamState.phase==="timeout") throw new Error("remote-stream-timeout");
            return;
          }
        }
        if (this.destroyed || abort.signal.aborted) return;
        this.environment.clearTimeout(rangeTimer);
        this.streamState.rangeDeadlineAt=null;
        this.streamState.phase="buffering";
        await append(bytes);
        // Network/source-open deadlines own transport. Start the decoder's
        // readiness deadline only once the first verified bytes were appended.
        if (offset === 0) this.initialBufferAppended?.();
        offset = nextOffset;
        retainedRetries=0;
        this.streamState.recoveryUntil=null;
        Object.assign(this.streamState,{phase:"streaming",receivedBytes:offset});
        } catch (error) {
          if (this.destroyed || (abort.signal.aborted && this.streamState.phase!=="timeout")) return;
          /* Retain only verified, already committed bytes of this authorized
             preparation. Protocol/decoder/auth failures remain fatal. Existing
             request budgets and attempts stay bounded; at most two additional
             5/10-second reconnects per committed offset, then normal fallback. */
          if (abort.signal.aborted || !offset || this.retainPreparation?.()!==true || retainedRetries>=2
              || !["remote-stream-network","remote-stream-timeout"].includes(error?.message)) throw error;
          this.environment.clearTimeout(rangeTimer);
          const delay=++retainedRetries*5000;
          Object.assign(this.streamState,{phase:"retry-wait",rangeDeadlineAt:null,recoveryUntil:Date.now()+delay+15000});
          await new Promise(resolve=>{
            const done=()=>{this.environment.clearTimeout(timer);abort.signal.removeEventListener("abort",done);resolve();};
            const timer=this.environment.setTimeout(done,delay);
            abort.signal.addEventListener("abort",done,{once:true});if(abort.signal.aborted)done();
          });
        } finally { this.environment.clearTimeout(rangeTimer); }

      }
      if (!this.destroyed && !abort.signal.aborted && source.readyState === "open") {
        this.streamState.phase="complete";
        source.endOfStream();
      }
    }
    async fetchNativeAsset(asset) {
      const abort = this.fetchAbort;
      let total = null, etag = null, received = 0;
      const timer = this.environment.setTimeout(() => {this.streamState.phase="timeout";abort.abort();}, 30000);
      const readRange = async (offset, requestedEnd) => {
        Object.assign(this.streamState,{phase:"headers",offset,httpStatus:null,requestAt:Date.now()});
        let response;
        for (let attempt=0;;attempt++) {
          if(this.destroyed||abort.signal.aborted)throw new Error("Replacement cancelled");
          Object.assign(this.streamState,{phase:"headers",offset,attempt:attempt+1,requestAt:Date.now()});
          response=await this.environment.fetch(asset.url, {
            method:"GET",headers:{Range:`bytes=${offset}-${requestedEnd}`},
            credentials:"omit",cache:"no-store",redirect:"error",signal:abort.signal
          });
          this.streamState.httpStatus=response.status;
          if(response.status===206)break;
          await response.body?.cancel();
          if(![429,502,503,504].includes(response.status)||attempt>=2)throw new Error([401,403,429].includes(response.status)&&response.headers.get("content-type")?.includes("text/html")?"remote-stream-route-blocked":"remote-stream-http");
          this.streamState.phase="retry-wait";
          await new Promise(resolve=>{
            const done=()=>{this.environment.clearTimeout(wait);abort.signal.removeEventListener("abort",done);resolve();};
            const wait=this.environment.setTimeout(done,(attempt+1)*500);
            abort.signal.addEventListener("abort",done,{once:true});if(abort.signal.aborted)done();
          });
        }
        const match=/^bytes ([0-9]+)-([0-9]+)\/([0-9]+)$/.exec(response.headers.get("content-range")||"");
        const responseEtag=response.headers.get("etag");
        const size=match?Number(match[3]):0,from=match?Number(match[1]):-1,last=match?Number(match[2]):-1;
        let problem=null;
        if((response.headers.get("content-type")||"").split(";")[0].trim().toLowerCase()!==asset.mimeType)problem="remote-stream-format";
        else if(!Number.isSafeInteger(size)||size<1024||size>31457280||from!==offset||last!==Math.min(requestedEnd,size-1)||(total!==null&&size!==total)||(total!==null&&responseEtag!==etag))problem="remote-stream-range";
        if(problem){await response.body?.cancel();throw new Error(problem);}
        if(total===null){total=size;etag=responseEtag;this.rememberAssetIdentity(asset,response,size);}
        const parts=[],reader=response.body.getReader();let count=0;
        this.streamState.phase="body";
        try{
          for(;;){const {value,done}=await reader.read();if(done)break;count+=value.byteLength;if(count>last-from+1)throw new Error("remote-stream-range");parts.push(value);}
        }finally{await reader.cancel();}
        if(count!==last-from+1)throw new Error("remote-stream-range");
        if(this.destroyed||abort.signal.aborted)throw new Error("Replacement cancelled");
        received+=count;Object.assign(this.streamState,{phase:"streaming",receivedBytes:received});
        return parts;
      };
      try{
        // A real signed range is required on EVERY use, including a cache hit.
        // Its strong content hash/version ETag also fences deleted/replaced files.
        // On a cold native-file load, request the entire bounded representation
        // in ONE signed Range rather than paying another WAN round trip after
        // an initial512KiB. A possible cache hit needs only a1KiB live probe.
        const identity=JSON.stringify([new URL(asset.url).origin,new URL(asset.url).pathname,
          asset.replacementId,asset.version,asset.mimeType]);
        const firstEnd=nativeCache?.identity===identity?1023:31457279;
        const first=await readRange(0,firstEnd);
        const cacheKey=etag&&/^"[a-f0-9]{64}-[0-9]+"$/.test(etag)
          ?JSON.stringify([new URL(asset.url).origin,new URL(asset.url).pathname,asset.replacementId,asset.version,asset.mimeType,total,etag]):null;
        if(cacheKey&&nativeCache?.key===cacheKey){this.streamState.phase="cached";return nativeCache.blob;}
        nativeCache=null;
        // One sequential continuation avoids triggering hosting burst limits.
        // The total and every streamed body remain bounded to 30 MiB.
        const chunks=[first];
        const firstLength=Math.min(firstEnd+1,total);
        if(total>firstLength)chunks.push(await readRange(firstLength,total-1));
        if(this.destroyed||abort.signal.aborted)throw new Error("Replacement cancelled");
        const blob=new Blob(chunks.flat(),{type:asset.mimeType});
        if(blob.size!==total)throw new Error("remote-stream-range");
        if(cacheKey)nativeCache={key:cacheKey,identity,blob};
        this.streamState.phase="complete";return blob;
      }catch(error){
        const reason=this.streamState.phase==="timeout"?"remote-stream-timeout":error instanceof TypeError?"remote-stream-network":error.message;
        const failure=new Error(reason);failure.streamDetail={...this.streamState};abort.abort();throw failure;
      }finally{this.environment.clearTimeout(timer);}
    }
    rememberAssetIdentity(asset, response, total) {
      const etag=response.headers.get("etag");
      if (!/^"[a-f0-9]{64}-[0-9]+"$/.test(etag || "") || !etag.endsWith("-"+asset.version+'"')) { this.loadedIdentity=null; return; }
      const url=new URL(asset.url);
      this.loadedIdentity={replacementId:asset.replacementId,version:asset.version,mimeType:asset.mimeType,
        gainDb:asset.gainDb??0,origin:url.origin,path:url.pathname,total,etag};
    }
    canRevalidateAuthorization() {
      return !this.destroyed && Boolean(this.loadedIdentity)
        && ["complete","cached"].includes(this.streamState.phase);
    }
    async revalidateAuthorization(asset) {
      if (!this.canRevalidateAuthorization()) return false;
      const old=this.loadedIdentity,url=new URL(asset.url);
      if (old.replacementId!==asset.replacementId || old.version!==asset.version
          || old.mimeType!==asset.mimeType || old.gainDb!==(asset.gainDb??0)
          || old.origin!==url.origin || old.path!==url.pathname) return false;
      const abort=new this.environment.AbortController();this.authorizationAbort=abort;
      const timer=this.environment.setTimeout(()=>abort.abort(),10000);
      try {
        const response=await this.environment.fetch(asset.url,{method:"GET",headers:{Range:"bytes=0-1023"},
          credentials:"omit",cache:"no-store",redirect:"error",signal:abort.signal});
        const last=Math.min(1023,old.total-1);
        if(response.status!==206){await response.body?.cancel();throw Object.assign(new Error("remote-stream-http"),{streamDetail:{httpStatus:response.status}});}
        if(response.headers.get("etag")!==old.etag
          ||response.headers.get("content-range")!==`bytes 0-${last}/${old.total}`
          ||(response.headers.get("content-type")||"").split(";")[0].trim().toLowerCase()!==old.mimeType){
          await response.body?.cancel();return false;
        }
        const reader=response.body.getReader();let received=0;
        try {for(;;){const {done,value}=await reader.read();if(done)break;received+=value.byteLength;if(received>last+1)throw new Error("remote-stream-range");}}
        finally{await reader.cancel();}
        if(this.destroyed||abort.signal.aborted)throw new Error("Replacement cancelled");
        if(received!==last+1)throw new Error("remote-stream-range");
        return true;
      } finally {this.environment.clearTimeout(timer);if(this.authorizationAbort===abort)this.authorizationAbort=null;}
    }
    async waitForPlaybackBuffer(snapshot, refreshSnapshot) {
      if (!this.mediaSource || this.streamState.phase==="complete") return true;
      const {projectTime} = root.__CELIKOM_SYNC_ENGINE_V1__;
      let deadline = Date.now()+10000, committed=this.streamState.receivedBytes||0;
      for (;;) {
        if (this.destroyed) throw new Error("Replacement cancelled");
        if (Number.isFinite(this.assetExpiresAt) && this.assetExpiresAt<=Date.now()) throw new Error("audio-token-expired");
        snapshot = await refreshSnapshot();
        if (this.destroyed) throw new Error("Replacement cancelled");
        if (!snapshot?.player || snapshot.player.seeking || snapshot.player.readyState<2) return false;
        if (this.streamState.phase==="complete") return true;
        const target = projectTime(snapshot.player, snapshot.observedAt, Date.now());
        const required = Math.min(4, Math.max(0, this.audio.duration-target-0.05));
        let ahead = 0;
        for (let i=0; i<(this.audio.buffered?.length||0); i++) {
          if (this.audio.buffered.start(i)<=target && this.audio.buffered.end(i)>target)
            ahead = this.audio.buffered.end(i)-target;
        }
        this.streamState.bufferAheadMs = Math.round(ahead*1000);
        if (ahead>=required && ahead>0) return true;
        /* Received partial bytes alone cannot renew readiness. Only validated
           commits count; an existing bounded request/reconnect owns its deadline.
           Native original stays available until reserve and alignment succeed. */
        if ((this.streamState.receivedBytes||0)>committed) {
          committed=this.streamState.receivedBytes;deadline=Date.now()+10000;
        }
        if (Date.now()>=Math.max(deadline,this.streamState.rangeDeadlineAt||0,this.streamState.recoveryUntil||0))
          throw Object.assign(new Error("replacement-buffer-timeout"), {streamDetail:{...this.streamState}});
        await new Promise((resolve,reject) => {
          const finish = error => {
            this.environment.clearTimeout(timer); this.cancelBufferWait = null;
            error ? reject(error) : resolve();
          };
          const timer = this.environment.setTimeout(() => finish(), 100);
          this.cancelBufferWait = () => finish(new Error("Replacement cancelled"));
        });
      }
    }
    async prepareIntroPosition(snapshot, refreshSnapshot) {
      // Only the existing decoder seek is moved BEFORE muting the native
      // original. No MSE live-join, source reload, rate chase or pump changes.
      const {projectTime,targetTime,driftAt}=root.__CELIKOM_SYNC_ENGINE_V1__;
      const audio=this.audio,target=targetTime(projectTime(snapshot.player,snapshot.observedAt,Date.now()),audio.duration,this.demoLoop);
      this.audio.muted=true;
      if(!audio.seeking && Math.abs(driftAt(audio.currentTime,target,audio.duration,this.demoLoop))>40) audio.currentTime=target;
      if(audio.seeking || audio.readyState<3) await new Promise((resolve,reject)=>{
        let timer;
        const finish=error=>{this.environment.clearTimeout(timer);this.cancelIntroPosition=null;
          for(const name of ["seeked","canplay"])audio.removeEventListener(name,ready);
          audio.removeEventListener("error",failed);error?reject(error):resolve();};
        const ready=()=>{if(!audio.seeking&&audio.readyState>=3)finish();};
        const failed=()=>finish(new Error("replacement-load-timeout"));
        this.cancelIntroPosition=()=>finish(new Error("Replacement cancelled"));
        for(const name of ["seeked","canplay"])audio.addEventListener(name,ready);
        audio.addEventListener("error",failed);timer=this.environment.setTimeout(failed,10000);ready();
      });
      if(this.destroyed)throw new Error("Replacement cancelled");
      const fresh=await refreshSnapshot();
      return !fresh.player.seeking && Math.abs(driftAt(audio.currentTime,
        targetTime(projectTime(fresh.player,fresh.observedAt,Date.now()),audio.duration,this.demoLoop),audio.duration,this.demoLoop))<=80;
    }
    async prepareMidSongPosition(snapshot, refreshSnapshot) {
      // A late join must finish its decoder seek while the native original is
      // still audible. In particular, MSE may need to append several sequential
      // ranges before a seek near the end of the song becomes decodable.
      const {projectTime,targetTime,driftAt}=root.__CELIKOM_SYNC_ENGINE_V1__;
      const audio=this.audio,deadline=Date.now()+10000;
      audio.muted=true;
      const waitForDecoder=async()=>{
        const remaining=deadline-Date.now();
        if(remaining<=0)throw new Error("mid-song-join-timeout");
        await new Promise((resolve,reject)=>{
          let timer=null;
          const cleanup=()=>{
            this.environment.clearTimeout(timer);
            this.cancelMidSongPosition=null;
            audio.removeEventListener("seeked",ready);
            audio.removeEventListener("canplay",ready);
            audio.removeEventListener("error",failed);
          };
          const finish=error=>{cleanup();error?reject(error):resolve();};
          const ready=()=>{if(!audio.seeking&&audio.readyState>=3)finish();};
          const failed=()=>finish(new Error("mid-song-join-timeout"));
          this.cancelMidSongPosition=()=>finish(new Error("Replacement cancelled"));
          audio.addEventListener("seeked",ready);
          audio.addEventListener("canplay",ready);
          audio.addEventListener("error",failed);
          timer=this.environment.setTimeout(failed,remaining);
          ready();
        });
      };
      for(let attempt=0;attempt<5;attempt++){
        if(this.destroyed)throw new Error("Replacement cancelled");
        snapshot=await refreshSnapshot();
        if(this.destroyed)throw new Error("Replacement cancelled");
        if(!snapshot?.player||snapshot.player.ended)throw new Error("mid-song-join-timeout");
        // A user seek owns the native clock. Wait for its completion rather
        // than fighting it or muting the original during the seek.
        if(snapshot.player.seeking)return false;
        const target=targetTime(projectTime(snapshot.player,snapshot.observedAt,Date.now()),audio.duration,this.demoLoop);
        if(!Number.isFinite(audio.currentTime)||!Number.isFinite(audio.duration)||audio.duration<=0)
          throw new Error("mid-song-join-timeout");
        if(Math.abs(driftAt(audio.currentTime,target,audio.duration,this.demoLoop))>80) {
          try { audio.currentTime=target; }
          catch(_error) { throw new Error("mid-song-join-timeout"); }
        }
        if(audio.seeking||audio.readyState<3)await waitForDecoder();
        if(this.destroyed)throw new Error("Replacement cancelled");
        snapshot=await refreshSnapshot();
        if(this.destroyed)throw new Error("Replacement cancelled");
        if(!snapshot?.player||snapshot.player.ended)throw new Error("mid-song-join-timeout");
        if(snapshot.player.seeking)return false;
        const targetNow=targetTime(projectTime(snapshot.player,snapshot.observedAt,Date.now()),audio.duration,this.demoLoop);
        if(Math.abs(driftAt(audio.currentTime,targetNow,audio.duration,this.demoLoop))<=80)return true;
        if(Date.now()>=deadline)break;
      }
      throw new Error("mid-song-join-timeout");
    }
    async prepare(asset, options = {}) {
      const startedAt=Date.now();
      this.assetExpiresAt=asset.expiresAt;
      this.preparationTiming={nativeDownloadMs:null,sourceReadyMs:null,gainMs:null};
      this.demoLoop = asset.demoLoop === true;
      this.audio.loop = this.demoLoop;
      const parent = this.environment.document.documentElement;
      if (!parent) throw new Error("Document root is unavailable");
      parent.append(this.audio);
      let sourceUrl = asset.url;
      if (!this.demoLoop && (["audio/mp4","audio/wav","audio/x-wav"].includes(asset.mimeType)
          || (options.completeMp3 === true && asset.mimeType === "audio/mpeg"))) {
        if (!this.audio.canPlayType(asset.mimeType === 'audio/mp4' ? 'audio/mp4; codecs="mp4a.40.2"' : asset.mimeType)) throw new Error("remote-format-unsupported");
        this.fetchAbort = new this.environment.AbortController();
        const blob = await this.fetchNativeAsset(asset);
        this.preparationTiming.nativeDownloadMs=Date.now()-startedAt;
        if (this.destroyed) throw new Error("Replacement cancelled");
        this.blobUrl = this.environment.URL.createObjectURL(blob);
        sourceUrl = this.blobUrl;
      } else if (!this.demoLoop) {
        const MediaSource = this.environment.MediaSource;
        if (!MediaSource || !MediaSource.isTypeSupported("audio/mpeg")
            || !Number.isFinite(asset.durationMs) || asset.durationMs <= 0) {
          throw new Error("remote-mse-unsupported");
        }
        this.mediaSource = new MediaSource();
        this.fetchAbort = new this.environment.AbortController();
        this.blobUrl = this.environment.URL.createObjectURL(this.mediaSource);
        sourceUrl = this.blobUrl;
      } else {
        this.fetchAbort = new this.environment.AbortController();
        const fetchTimer = this.environment.setTimeout(() => this.fetchAbort?.abort(), 6000);
        try {
          const response = await this.environment.fetch(asset.url, { cache: "force-cache", signal: this.fetchAbort.signal });
          if (!response.ok) throw new Error("demo-asset-unavailable");
          const blob = await response.blob();
          if (this.destroyed) throw new Error("Replacement cancelled");
          if (!blob.size || blob.size > 5 * 1024 * 1024) throw new Error("demo-asset-size-invalid");
          this.blobUrl = this.environment.URL.createObjectURL(blob);
          sourceUrl = this.blobUrl;
        } finally { this.environment.clearTimeout(fetchTimer); this.fetchAbort = null; }
      }
      if (this.destroyed) throw new Error("Replacement cancelled");
      const sourceStartedAt=Date.now();
      let rejectReady;
      const ready = new Promise((resolve, reject) => {
        let timer = null;
        const cleanup = () => {
          this.environment.clearTimeout(timer);
          this.initialBufferAppended = null;
          for (const event of ["loadedmetadata", "canplay"]) this.audio.removeEventListener(event, onReady);
          this.audio.removeEventListener("error", onError);
          this.cancelLoad = null;
        };
        const onReady = () => {
          if (this.audio.readyState < 2 || !Number.isFinite(this.audio.duration) || this.audio.duration <= 0) return;
          cleanup(); resolve();
        };
        const onError = () => { cleanup(); reject(new Error("replacement-media-error")); };
        const startDecoderDeadline = () => {
          if (timer !== null) return;
          timer = this.environment.setTimeout(() => { cleanup(); const error=new Error("replacement-load-timeout");error.streamDetail={...this.streamState};reject(error); }, 10000);
        };
        rejectReady = (error) => { cleanup(); reject(error); };
        if (this.mediaSource) this.initialBufferAppended = startDecoderDeadline;
        else startDecoderDeadline();
        this.cancelLoad = () => { cleanup(); reject(new Error("Replacement cancelled")); };
        for (const event of ["loadedmetadata", "canplay"]) this.audio.addEventListener(event, onReady);
        this.audio.addEventListener("error", onError);
        this.audio.src = sourceUrl;
        this.audio.load();
        onReady();
      });
      if (this.mediaSource) {
        this.streamTask = this.pumpRemote(asset).catch((error) => {
          if (this.destroyed) return;
          const permitted = ["audio-token-expired", "remote-stream-network", "remote-stream-http", "remote-stream-format",
            "remote-stream-route-blocked", "remote-stream-range", "remote-stream-timeout", "remote-buffer-error", "remote-buffer-timeout"];
          const reason = this.streamState.phase==="timeout"?"remote-stream-timeout":permitted.includes(error?.message) ? error.message : "remote-stream-error";
          const detail = error.streamDetail || {...this.streamState};
          const failure = new Error(reason); failure.streamDetail = detail;
          rejectReady(failure);
          this.onFatal(reason, detail);
        });
      }
      await ready;
      const readyAt=Date.now();this.preparationTiming.sourceReadyMs=readyAt-sourceStartedAt;
      if (!this.demoLoop && !this.mediaSource && Math.abs(this.audio.duration*1000-asset.durationMs)>1500) throw new Error("duration-mismatch");
      const gainDb=asset.gainDb??0;
      if(!Number.isFinite(gainDb)||gainDb< -12||gainDb>12)throw new Error("invalid_audio_gain");
      if(gainDb!==0){
        const AudioContext=this.environment.AudioContext||this.environment.webkitAudioContext;
        if(!AudioContext)throw new Error("audio_gain_unavailable");
        this.gainContext=new AudioContext();this.gainChain=createGainChain(this.gainContext,this.audio,gainDb);
        let timeout;
        try{await Promise.race([this.gainContext.resume(),new Promise((_,reject)=>{timeout=this.environment.setTimeout(()=>reject(new Error("audio_gain_blocked")),2500)})]);}
        finally{this.environment.clearTimeout(timeout);}
        if(this.gainContext.state!=="running")throw new Error("audio_gain_blocked");
      }
      this.preparationTiming.gainMs=Date.now()-readyAt;
      if (this.destroyed) throw new Error("Replacement cancelled");
    }
    diagnostics() {
      const audio = this.audio;
      const buffered = [];
      for (let i = 0; i < Math.min(audio.buffered?.length || 0, 8); i++) {
        buffered.push([audio.buffered.start(i), audio.buffered.end(i)]);
      }
      return { currentTime:audio.currentTime, duration:Number.isFinite(audio.duration)?audio.duration:null,
        paused:audio.paused, seeking:Boolean(audio.seeking), readyState:audio.readyState,
        networkState:audio.networkState, muted:audio.muted, volume:audio.volume, playbackRate:audio.playbackRate,
        mediaEvents:this.mediaEvents.slice(),
        playPending:this.playPending, wantPlay:this.wantPlay, buffered,
        authorizationRevalidationReady:this.canRevalidateAuthorization(),
        gainContext:this.gainContext?.state || null, stream:{...this.streamState} };
    }
    async prepareCompleteJoin(snapshot, refreshSnapshot) {
      /* Mid-song adoption uses a complete native file, never an unbuffered MSE
         seek. Keep the original audible until a fresh position is decoded. */
      if (this.mediaSource || !this.blobUrl || this.destroyed) throw new Error("complete-join-unavailable");
      const {projectTime,targetTime,driftAt}=root.__CELIKOM_SYNC_ENGINE_V1__;
      this.audio.muted=true;
      const deadline=Date.now()+2500;
      for(let attempt=0;attempt<3;attempt++) {
        if(this.destroyed)throw new Error("Replacement cancelled");
        const remaining=deadline-Date.now();if(remaining<=0)throw new Error("complete-join-timeout");
        const target=targetTime(projectTime(snapshot.player,snapshot.observedAt,Date.now()),this.audio.duration,this.demoLoop);
        await new Promise((resolve,reject)=>{
          let timer=null;
          const finish=error=>{
            this.environment.clearTimeout(timer);this.cancelCompleteJoin=null;
            for(const name of ["seeked","canplay"])this.audio.removeEventListener(name,ready);
            this.audio.removeEventListener("error",failed);
            if(error)reject(error);else resolve();
          };
          const ready=()=>{if(!this.audio.seeking&&this.audio.readyState>=3)finish();};
          const failed=()=>finish(new Error("complete-join-timeout"));
          this.cancelCompleteJoin=()=>finish(new Error("Replacement cancelled"));
          for(const name of ["seeked","canplay"])this.audio.addEventListener(name,ready);
          this.audio.addEventListener("error",failed);timer=this.environment.setTimeout(failed,remaining);
          try{this.audio.currentTime=target;ready();}catch(error){finish(error);}
        });
        if(this.destroyed)throw new Error("Replacement cancelled");
        snapshot=await refreshSnapshot();
        if(this.destroyed)throw new Error("Replacement cancelled");
        if(snapshot.player.seeking)throw new Error("complete-join-timeout");
        const targetNow=targetTime(projectTime(snapshot.player,snapshot.observedAt,Date.now()),this.audio.duration,this.demoLoop);
        if(Math.abs(driftAt(this.audio.currentTime,targetNow,this.audio.duration,this.demoLoop))<=80)return;
      }
      throw new Error("complete-join-timeout");
    }
    applyState(player) {
      this.audio.volume = Math.min(1, Math.max(0, player.volume));
      this.audio.muted = Boolean(player.muted);
      this.audio.playbackRate = player.playbackRate > 0 ? player.playbackRate : 1;
    }
    play() {
      this.wantPlay = true;
      if (this.destroyed) return;
      if (this.playPending) { this.playRequestedWhilePending = true; return; }
      if (!this.audio.paused) return;
      this.playRequestedWhilePending = false;
      this.playPending = true;
      const revision = this.playRevision;
      Promise.resolve().then(async()=>{
        if(this.gainContext && this.gainContext.state!=="running")await this.gainContext.resume();
        if(this.destroyed||!this.wantPlay||revision!==this.playRevision)return;
        return this.audio.play();
      }).then(() => {
        if (this.destroyed || !this.wantPlay) this.audio.pause();
      }).catch((error) => {
        // MAIN may pause synchronously on seek/track change before its snapshot
        // reaches this world. A cancelled play is not an autoplay rejection.
        if (!this.destroyed && this.wantPlay && revision === this.playRevision && error?.name !== "AbortError") this.onFatal("replacement-play-blocked");
      }).finally(() => {
        this.playPending = false;
        // A rapid pause/resume can supersede an unresolved play/context resume.
        // Fulfil that newer intent immediately instead of waiting for a poll.
        if (!this.destroyed && this.wantPlay && this.audio.paused
            && (revision !== this.playRevision || this.playRequestedWhilePending)) this.play();
      });
    }
    pause() { ++this.playRevision; this.wantPlay = false; this.audio.pause(); }
    destroy() {
      if (this.destroyed) return;
      this.destroyed = true;
      this.fetchAbort?.abort();
      this.authorizationAbort?.abort();
      this.cancelBufferWait?.();
      this.cancelIntroPosition?.();
      this.cancelMidSongPosition?.();
      this.cancelLoad?.();
      this.cancelCompleteJoin?.();
      this.streamTask = null;
      this.sourceBuffer = null;
      this.mediaSource = null;
      this.audio.muted = true;
      this.gainChain?.destroy();this.gainChain=null;
      if(this.gainContext){void this.gainContext.close().catch(()=>{});this.gainContext=null;}
      this.pause();
      this.audio.removeAttribute("src");
      this.audio.load();
      this.audio.remove();
      if (this.blobUrl) { this.environment.URL.revokeObjectURL(this.blobUrl); this.blobUrl = null; }
    }
  }
  Object.defineProperty(root, KEY, { value: Object.freeze({ ReplacementPlayer }), writable: false });
})(globalThis);

