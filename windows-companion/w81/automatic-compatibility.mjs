import fs from 'node:fs';
import crypto from 'node:crypto';
import {createRequire} from 'node:module';
import {pathToFileURL} from 'node:url';
import {inspectVendorHookContract,smokeVendorHook,smokeVendorSourceOwnership} from './vendor-hook-contract.mjs';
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
  const modules = new Map(), roots = new Set(), loose = [], allScripts = [];
  for (const [path,source] of Object.entries(sources)) {
    let ast;
    try { ast = parse(source,{ecmaVersion:'latest',sourceType:'script',allowReturnOutsideFunction:true,allowHashBang:true}); }
    catch { ast = parse(source,{ecmaVersion:'latest',sourceType:'module',allowReturnOutsideFunction:true,allowHashBang:true}); }
    allScripts.push(hash(JSON.stringify(canonical(ast))));
    let found = false;
    walk(ast,node=> {
      if (node.type !== 'CallExpression' || node.callee?.type !== 'MemberExpression' ||
          node.callee.property?.name !== 'push') return;
      const container = node.arguments?.[0];
      const table = container?.type === 'ArrayExpression' ? container.elements?.[1] : null;
      if (table?.type !== 'ObjectExpression') return;
      const namespace = source.slice(node.callee.object.start,node.callee.object.end)
        .match(/webpack(?:Chunk)?[A-Za-z0-9_$]*/)?.[0];
      if (!namespace) return;
      for (const property of table.properties) {
        if (property.type !== 'Property' || property.computed ||
            !['FunctionExpression','ArrowFunctionExpression'].includes(property.value?.type))
          throw Error('UNKNOWN_WEBPACK_FACTORY');
        const rawId = String(property.key?.value ?? property.key?.name ?? '');
        if (!/^\d{1,8}$/.test(rawId)) throw Error('UNKNOWN_WEBPACK_MODULE_ID');
        const id=namespace+'/'+rawId;
        found = true;
        const fn=property.value, body=source.slice(fn.start,fn.end);
        const digest=hash(JSON.stringify(canonical(fn)));

        const dependencies = new Set();
        let dynamic = false;
        const req=fn.params?.[2]?.name;
        walk(fn, x=> {
          if (req && x.type === 'CallExpression' && x.callee?.type === 'Identifier' && x.callee.name === req) {
            const arg=x.arguments?.[0];
            if (arg?.type !== 'Literal' || !/^\d{1,8}$/.test(String(arg.value))) dynamic = true;
            else dependencies.add(namespace+'/'+String(arg.value));
          }
        });
        const previous=modules.get(id);
        if (previous) {
          previous.digests.add(digest);
          dependencies.forEach(x=>previous.dependencies.add(x));
          previous.dynamic ||= dynamic;
        } else modules.set(id,{digests:new Set([digest]), dependencies, dynamic});
        if (hooks.test(body)) roots.add(id);
      }
    });
    // Main/preload and unbundled hook code participate in the comparison too.
    if (!found && (hooks.test(source) || /(?:^|\/)(?:main|preload)(?:\/|\.)/.test(path)))
      loose.push(hash(JSON.stringify(canonical(ast))));
  }
  if (roots.size === 0) throw Error('NO_PLAYBACK_CONTRACT');
  const selected=new Set();
  let requiresFullComparison = false;
  function include(id) {
    if (selected.has(id)) return;
    const module=modules.get(id);
    if (!module) { requiresFullComparison = true; return; }
    if (module.dynamic) requiresFullComparison = true;
    selected.add(id);
    module.dependencies.forEach(include);
  }
  roots.forEach(include);
  const records=[...selected].sort().map(id=>[id,[...modules.get(id).digests].sort()]);
  return {digest:hash(JSON.stringify(requiresFullComparison
    ? {allScripts:allScripts.sort()} : {records,loose:loose.sort()})),
    modules:records.length, roots:roots.size, mode:requiresFullComparison ? 'all-javascript' : 'playback-dependency-closure'};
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
  const baselineBytes=fs.readFileSync(baseline),candidateBytes=fs.readFileSync(candidate);
  const baselineSources=asarSources(baselineBytes),candidateSources=asarSources(candidateBytes);
  const before=fingerprintSources(baselineSources);
  const after=fingerprintSources(candidateSources);
  let referenceHook,candidateHook;
  try {
    referenceHook=inspectVendorHookContract(baselineSources);
    candidateHook=inspectVendorHookContract(candidateSources);
  } catch (error) {
    fs.writeFileSync(output,JSON.stringify({schema:1,compatible:false,
      reasonCode:'PLAYER_LAYOUT_CHANGED',baselineArchiveSha256:hash(baselineBytes),
      candidateArchiveSha256:hash(candidateBytes)},null,2)+'\n');
    throw error;
  }
  const hookContractEqual=referenceHook.digest===candidateHook.digest;
  let hookSmokePassed=false,sourceOwnershipSmokePassed=false;
  try {
    hookSmokePassed=await smokeVendorHook(referenceHook)&&await smokeVendorHook(candidateHook);
    await smokeVendorSourceOwnership(referenceHook);
    await smokeVendorSourceOwnership(candidateHook);
    sourceOwnershipSmokePassed=true;
  } catch { /* Persist a real compatibility failure, not a transient download failure. */ }
  const compatible=hookContractEqual&&hookSmokePassed&&sourceOwnershipSmokePassed;
  const result={schema:1,compatible,sourceOwnershipSmokePassed,
    reasonCode:compatible?'':!hookContractEqual?'RUNTIME_CONTRACT_CHANGED':'VENDOR_SMOKE_FAILED',
    identicalJavaScript:before.digest===after.digest,hookContractEqual,hookSmokePassed,
    hookBaselineSha256:referenceHook.digest,hookCandidateSha256:candidateHook.digest,
    baselineArchiveSha256:hash(baselineBytes),candidateArchiveSha256:hash(candidateBytes),
    baseline:before,candidate:after};
  fs.writeFileSync(output,JSON.stringify(result,null,2)+'\n');
  if (!result.compatible) throw Error('RUNTIME_CONTRACT_CHANGED');
  console.log('W213_VENDOR_HOOK_CONTRACT_AND_SMOKE_PASS', after.modules);
}
