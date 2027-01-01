import { access, mkdtemp, writeFile, rm } from 'node:fs/promises';
import { spawnSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath,pathToFileURL } from 'node:url';
const php=process.env.CELIKOM_PHP_BINARY||'php';
let browser;
for(const candidate of [process.env.CELIKOM_BROWSER_BINARY,'/usr/bin/google-chrome','/usr/bin/google-chrome-stable','/usr/bin/chromium']){
  if(!candidate)continue;try{await access(candidate);browser=candidate;break}catch{}
}
if(!browser)throw new Error('Chromium required for product analytics layout check');
const fixture=spawnSync(php,[fileURLToPath(new URL('./product-analytics-layout.php',import.meta.url))],{encoding:'utf8'});
if(fixture.status!==0)throw new Error(fixture.stderr||fixture.stdout||'PHP fixture failed');
const checks=`<script>try{
 const panel=document.querySelector('.product-analytics');
 const details=panel.querySelector('details:not(.product-analytics-help)');details.open=true;
 const wrappers=[...panel.querySelectorAll('.product-analytics-scroll')];
 if(wrappers.length!==2)throw new Error('summary/daily tables missing');
 if(document.documentElement.scrollWidth>innerWidth+1)throw new Error('whole page overflows: '+document.documentElement.scrollWidth+' / '+innerWidth);
 for(const wrap of wrappers){
  if(wrap.scrollWidth<=wrap.clientWidth)throw new Error('table squeezed into viewport');
  for(const th of wrap.querySelectorAll('th')){const s=getComputedStyle(th);if(parseFloat(s.fontSize)<14||s.whiteSpace!=='nowrap'||s.overflowWrap!=='normal')throw new Error('small or wrapped heading');}
  for(const td of wrap.querySelectorAll('td')){const s=getComputedStyle(td);if(parseFloat(s.fontSize)<15||s.whiteSpace!=='nowrap')throw new Error('small or wrapped number');}
  wrap.scrollLeft=wrap.scrollWidth; if(wrap.scrollLeft<=0)throw new Error('cannot scroll sideways');
  if(wrap.querySelector('tr:last-child td:last-child').getBoundingClientRect().right>wrap.getBoundingClientRect().right+2)throw new Error('last cell inaccessible');
 }
 if(panel.querySelector('.product-analytics-help').open)throw new Error('help unnecessarily expanded');
 if(panel.querySelector('tbody tr th').textContent!=='Сегодня')throw new Error('duplicated preset dates');
 if(!/^\\d{2}\\.\\d{2}\\.\\d{4}$/.test(wrappers[1].querySelector('tbody tr th').textContent))throw new Error('daily date duplicated');
 document.body.dataset.layout='pass';
}catch(error){document.body.dataset.layout=error.message}</script>`;
const dir=await mkdtemp(join(tmpdir(),'pa-layout-'));
try{
 const path=join(dir,'fixture.html');await writeFile(path,fixture.stdout.replace('</body>',checks+'</body>'));
 for(const width of [1365,900,375]){
  const r=spawnSync(browser,['--headless=new','--no-sandbox','--disable-dev-shm-usage','--disable-gpu',`--user-data-dir=${join(dir,'profile-'+width)}`,`--window-size=${width},900`,'--dump-dom',pathToFileURL(path).href],{encoding:'utf8',timeout:30000});
  if(r.status!==0||!r.stdout.includes('data-layout="pass"'))throw new Error(`Analytics layout ${width}px: `+(r.stdout.match(/data-layout="([^"]*)"/)?.[1]||r.stderr.slice(-600)));
 }
 console.log('PASS actual AdminView summary + daily: 14/15px nowrap, accessible horizontal scrolling, no page overflow at desktop/tablet/mobile widths');
}finally{await rm(dir,{recursive:true,force:true})}
