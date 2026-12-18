import test from 'node:test';import assert from 'node:assert/strict';
import {playbackPresentation} from '../dist/unpacked/popup/playback-presentation.js';
test('Preparation age alone never exposes a destructive retry; real errors remain retryable',()=>{
 assert.equal(playbackPresentation({enabled:true,phase:'READY'}).label,'Включён · играет оригинал');
 assert.equal(playbackPresentation({enabled:true,phase:'PREPARING',preparation:{stage:'loading',elapsedMs:9999}}).startDisabled,true);
 const stalled=playbackPresentation({enabled:true,phase:'PREPARING',preparation:{stage:'loading',elapsedMs:10000}});
 assert.equal(stalled.startDisabled,true);assert.equal(stalled.startLabel,'Старт');assert.equal(stalled.label,'Загружаем аудио…');
 assert.equal(playbackPresentation({enabled:true,phase:'PREPARING',preparation:{stage:'loading',elapsedMs:60000,stream:{phase:'retry-wait'}}}).label,'Восстанавливаем загрузку…');
 assert.equal(playbackPresentation({enabled:true,phase:'ERROR',replacementError:'remote-stream-network'}).startLabel,'Повторить');
 assert.equal(playbackPresentation({enabled:true,phase:'READY',suspended:true}).startDisabled,false);
 assert.equal(playbackPresentation({enabled:true,phase:'REPLACEMENT_ACTIVE'}).startDisabled,true);
});

import {canRestoreOriginal} from '../dist/unpacked/popup/playback-presentation.js';
test('Restore Original is available only for an active replacement, including a paused replacement',()=>{
 for(const phase of ['STOPPED','CONNECTING','OBSERVING','READY','PREPARING','RESTORING','ERROR'])
  assert.equal(canRestoreOriginal({enabled:true,phase}),false,phase);
 assert.equal(canRestoreOriginal(null),false);
 assert.equal(canRestoreOriginal({enabled:true,phase:'REPLACEMENT_ACTIVE',player:{paused:true}}),true);
 for(const extra of [{enabled:false},{suspended:true},{manualBypass:{trackId:'2'}}])
  assert.equal(canRestoreOriginal({enabled:true,phase:'REPLACEMENT_ACTIVE',...extra}),false);
 assert.equal(playbackPresentation({enabled:true,phase:'READY'}).startLabel,'Старт');
});
