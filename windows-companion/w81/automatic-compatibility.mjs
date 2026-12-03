import fs from 'node:fs';
import crypto from 'node:crypto';
import {createRequire} from 'node:module';
import {pathToFileURL} from 'node:url';
const require = createRequire(new URL('../w23/package.json', import.meta.url));
const hash = value => crypto.createHash('sha256').update(value).digest('hex');
const hooks = /getFileInfo|getFileInfoBatch|getMediaSource|reloadEntity|queueState|playerState|mediaProvider|QUALITY_CHANGE/;
function walk(node, visit) {
  if (!node || typeof node !== 'object') return;
  if (typeof node.type === 'string') visit(node);
  for (const [key, value] of Object.entries(node)) {
    if (['start','end','loc','range','raw'].includes(key)) continue;
    if (Array.isArray(value)) value.forEach(x => walk(x,visit));
    else if (value && typeof value === 'object') walk(value,visit);
  }
}
function canonical(node) {
  if (Array.isArray(node)) return node.map(canonical);
  if (!node || typeof node !== 'object') return node;
  return Object.fromEntries(Object.entries(node).filter(([k]) =>
    !['start','end','loc','range','raw'].includes(k)).map(([k,v])=>[k,canonical(v)]));
}
export function fingerprintSources(sources) {
  const {parse} = require('acorn');
  const modules = new Map(), roots = new Set(), loose = [];
  for (const [path,source] of Object.entries(sources)) {
    const ast = parse(source,{ecmaVersion:'latest',sourceType:'script',allowReturnOutsideFunction:true,allowHashBang:true});
    let found = false;
    walk(ast,node=> {
      if (node.type !== 'Property' || node.computed ||
          !['FunctionExpression','ArrowFunctionExpression'].includes(node.value?.type)) return;
      const id = String(node.key?.value ?? node.key?.name ?? '');
      if (!/^\d{1,8}$/.test(id)) return;
      found = true;
      const fn=node.value, body=source.slice(fn.start,fn.end);
      const digest=hash(JSON.stringify(canonical(fn)));
      if (modules.has(id) && modules.get(id).digest !== digest) throw Error('MODULE_ID_COLLISION');
      const dependencies = new Set();
      const req=fn.params?.[2]?.name;
      walk(fn, x=> {
        if (req && x.type === 'CallExpression' && x.callee?.type === 'Identifier' && x.callee.name === req) {
          const arg=x.arguments?.[0];
          if (arg?.type !== 'Literal' || !/^\d{1,8}$/.test(String(arg.value))) throw Error('DYNAMIC_MODULE_DEPENDENCY');
          dependencies.add(String(arg.value));
        }
      });
      modules.set(id,{digest, dependencies});
      if (hooks.test(body)) roots.add(id);
    });
    // Main/preload and unbundled hook code participate in the comparison too.
    if (!found && (hooks.test(source) || /(?:^|\/)(?:main|preload)(?:\/|\.)/.test(path)))
      loose.push(hash(JSON.stringify(canonical(ast))));
  }
  if (roots.size === 0) throw Error('NO_PLAYBACK_CONTRACT');
  const selected=new Set();
  function include(id) {
    if (selected.has(id)) return;
    const module=modules.get(id);
    if (!module) throw Error('MISSING_MODULE_DEPENDENCY');
    selected.add(id);
    module.dependencies.forEach(include);
  }
  roots.forEach(include);
  const records=[...selected].sort().map(id=>[id,modules.get(id).digest]);
  return {digest:hash(JSON.stringify({records,loose:loose.sort()})), modules:records.length, roots:roots.size};
}
export function asarSources(bytes) {
  if (bytes.length < 16 || bytes.readUInt32LE(0)!==4) throw Error('ASAR_INVALID');
  const length=bytes.readUInt32LE(12), start=16+((length+3)&~3);
  if (length<2 || length>30*1024*1024 || start>bytes.length) throw Error('ASAR_HEADER_INVALID');
  const tree=JSON.parse(bytes.subarray(16,16+length));
  const sources={};
  function scan(files,prefix='') {
    for (const [name,node] of Object.entries(files)) {
      const path=prefix ? prefix+'/'+name : name;
      if (node.files) { scan(node.files,path); continue; }
      if (!/\.(?:js|cjs|mjs)$/.test(path)) continue;
      if (node.unpacked || node.link) throw Error('UNPACKED_JAVASCRIPT');
      const size=Number(node.size), offset=Number(node.offset);
      if (!Number.isSafeInteger(size) || size<0 || size>32*1024*1024 ||
          !Number.isSafeInteger(offset) || offset<0 || start+offset+size>bytes.length) throw Error('ASAR_BOUNDS');
      sources[path]=bytes.subarray(start+offset,start+offset+size).toString('utf8');
    }
  }
  scan(tree.files);
  return sources;
}
if (process.argv[1] && import.meta.url===pathToFileURL(process.argv[1]).href) {
  const [baseline,candidate,output]=process.argv.slice(2);
  const before=fingerprintSources(asarSources(fs.readFileSync(baseline)));
  const after=fingerprintSources(asarSources(fs.readFileSync(candidate)));
  const result={schema:1, compatible:before.digest===after.digest, baseline:before,candidate:after};
  fs.writeFileSync(output,JSON.stringify(result,null,2)+'\n');
  if (!result.compatible) throw Error('RUNTIME_CONTRACT_CHANGED');
  console.log('W213_PLAYBACK_DEPENDENCY_CONTRACT_UNCHANGED', after.modules);
}
