import assert from 'node:assert/strict';
import {readFile} from 'node:fs/promises';
import {spawnSync} from 'node:child_process';
import {buildSupportReport,buildSongReport} from '../extension/dist/unpacked/popup/song-report.js';
import {publicPlaybackState} from '../extension/dist/unpacked/auth/diagnostic-access.js';
const {state,now}=JSON.parse(await readFile(new URL('../extension/tests/fixtures/support-evidence-v1.json',import.meta.url),'utf8'));
const clock=Date.now;Date.now=()=>now;
try{
 const general=buildSupportReport(state,'0.4.118');
 const song=buildSongReport({...publicPlaybackState(state),supportReport:general},'audio_issue','0.4.118');
 for(const [kind,report] of [['general',general],['song',song]]){
  const result=spawnSync('php',['-r',"require 'server/bootstrap.php';$v=json_decode(stream_get_contents(STDIN),true,16,JSON_THROW_ON_ERROR);$r=$v['kind']==='song'?\\Celikom\\Support\\SongReport::normalize($v['report']):\\Celikom\\Support\\SongReport::general($v['report']);echo json_encode($r,JSON_THROW_ON_ERROR);"],{input:JSON.stringify({kind,report}),encoding:'utf8'});
  assert.equal(result.status,0,result.stderr||result.error?.message);
  const stored=JSON.parse(result.stdout);
  assert.deepEqual(stored.diagnostics.extension,report.diagnostics.extension,kind+' client→PHP evidence must lose no allowlisted fields');
  assert.equal(stored.diagnostics.currentTime,77);assert.equal(stored.diagnostics.restoreReason,'remote-stream-timeout');
  assert.doesNotMatch(result.stdout,/SECRET|PRIVATE|https:|filename|tabId|documentId|stack|token/);
 }
 console.log('Extension general/song actual client → PHP allowlist evidence roundtrip PASS');
}finally{Date.now=clock;}
