import { isSupportedPage } from "./controller-bootstrap.js";

// Bounded event-driven retries fit within an ordinary MV3 wake; no permanent
// worker, polling, alarm permission, forced reload or tab focus change.
export function registerTabRecovery(api, bootstrap, readEnabled, clock = {}) {
  const jobs=new Map();
  const musicTabs=new Set();
  const schedule=clock.schedule||((fn,ms)=>{const timer=setTimeout(fn,ms);timer?.unref?.();return timer;});
  const cancel=clock.cancel||clearTimeout;
  const record=clock.record||(()=>{});
  const delays=[500,1500,4000];
  const retryable=result=>result?.retryable===true||["controller-start-timeout","bridge-connect-timeout"].includes(result?.error);
  const valid=job=>jobs.get(job.tabId)===job;
  function forget(tabId){const job=jobs.get(tabId);if(job?.timer!=null)cancel(job.timer);jobs.delete(tabId);bootstrap.forget(tabId);}
  async function recover(job) {
    if(!valid(job))return;
    job.timer=null;
    try {
      if(!await readEnabled()||!valid(job)){if(valid(job))jobs.delete(job.tabId);return;}
      let tab;try{tab=await api.tabs.get(job.tabId);}catch{if(valid(job))jobs.delete(job.tabId);return;}
      if(!valid(job))return;
      if(!isSupportedPage(tab.url)||tab.discarded||tab.status==="loading"){if(valid(job))jobs.delete(job.tabId);return;}
      musicTabs.add(job.tabId);
      if(!await readEnabled()||!valid(job)){if(valid(job))jobs.delete(job.tabId);return;}
      const result=await bootstrap.ensure(job.tabId);
      if(!valid(job))return;
      if(result?.error)record({event:"controller-missing",enabled:true,reason:result.error},job.tabId);
      if(retryable(result)&&job.attempt<delays.length&&await readEnabled()&&valid(job)){
        job.timer=schedule(()=>{void recover(job);},delays[job.attempt++]);return;
      }
    }catch{/* Local tab lifecycle failures are retried by the next browser event. */}
    if(valid(job))jobs.delete(job.tabId);
  }
  const attempt=tabId=>{if(!Number.isInteger(tabId)||jobs.has(tabId))return;const job={tabId,attempt:0,timer:null};jobs.set(tabId,job);void recover(job);};
  api.tabs.onUpdated?.addListener((tabId,change,tab)=>{
    const supported=isSupportedPage(change.url||tab?.url);
    const known=musicTabs.has(tabId)||supported;
    if(supported)musicTabs.add(tabId);
    if(change.status==="loading"||change.url||change.discarded===true)forget(tabId);
    if(known&&(change.status==="loading"||change.discarded===true||change.url))
      record({event:"tab-lifecycle",reason:change.discarded===true?"tab-discarded":change.url?"tab-navigated":"tab-loading"},tabId);
    if(change.url&&!supported)musicTabs.delete(tabId);
    // SPA navigation can change URL without a later "complete" event.
    // recover() still rejects loading/unsupported/discarded documents.
    if(change.status==="complete"||change.discarded===false||change.url)attempt(tabId);
  });
  api.tabs.onCreated?.addListener(tab=>{if(isSupportedPage(tab.url))attempt(tab.id);});
  api.tabs.onActivated?.addListener(info=>attempt(info.tabId));
  api.tabs.onReplaced?.addListener((added,removed)=>{musicTabs.delete(removed);forget(removed);attempt(added);});
  api.tabs.onRemoved?.addListener(tabId=>{
    if(musicTabs.delete(tabId))record({event:"tab-lifecycle",reason:"tab-removed"},tabId);
    forget(tabId);
  });
  const recoverOpenTabs=async()=>{
    try {
      if(!await readEnabled())return;
      for(const tab of await api.tabs.query({url:"https://music.yandex.ru/*"}))attempt(tab.id);
    }catch{/* A later tab/window event can retry Chrome lookup. */}
  };
  // Timers may be lost when MV3 sleeps. Recheck on worker wake and window
  // return too; healthy controllers are read only, never restarted.
  api.windows?.onFocusChanged?.addListener(id=>{if(id>=0)void recoverOpenTabs();});
  if(api.tabs.query)void recoverOpenTabs();
}
