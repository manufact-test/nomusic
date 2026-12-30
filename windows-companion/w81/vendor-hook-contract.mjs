import {VENDOR_PLAYER_MODULE_IDS} from "../w23/vendor-player-module.mjs";
import {createRequire} from 'node:module';
import crypto from 'node:crypto';
import vm from 'node:vm';
import assert from 'node:assert/strict';
import {createNativeResourceAdapter} from '../w22/native-resource-adapter.mjs';
import {createLiveMediaProviderHook} from '../w23/live-media-provider-hook.mjs';
const require=createRequire(new URL('../w23/package.json',import.meta.url));
const hash=x=>crypto.createHash('sha256').update(JSON.stringify(x)).digest('hex');
function walk(node,visit) {
 if(!node||typeof node!=='object')return;
 if(node.type)visit(node);
 for(const [key,value] of Object.entries(node)) {
  if(['start','end','raw','loc','range'].includes(key))continue;
  if(Array.isArray(value))value.forEach(x=>walk(x,visit));
  else if(value&&typeof value==='object')walk(value,visit);
 }
}
// Binding names can change with minification. Public property names, literals,
// operators, control flow and the exact IDs of imported modules must not change.
function normalized(node,imports) {
 const names=new Map();
 function name(value) {
  if(imports.has(value))return 'import:'+imports.get(value);
  if(['Promise','Object','Array','Math','Error','String','Number','undefined','NaN','Infinity'].includes(value))return value;
  if(!names.has(value))names.set(value,'binding:'+names.size);
  return names.get(value);
 }
 function copy(value,parent=null,key='') {
  if(Array.isArray(value))return value.map(x=>copy(x,parent,key));
  if(!value||typeof value!=='object')return value;
  if(value.type==='Identifier') {
   const property=(parent?.type==='MemberExpression'&&key==='property'&&!parent.computed)||
    (['Property','MethodDefinition','PropertyDefinition'].includes(parent?.type)&&key==='key'&&!parent.computed);
   return {type:'Identifier',name:property?value.name:name(value.name)};
  }
  return Object.fromEntries(Object.entries(value).filter(([k])=>!['start','end','raw','loc','range'].includes(k))
   .map(([k,v])=>[k,copy(v,value,k)]));
 }
 return copy(node);
}
function methodName(m){return m.key?.name??m.key?.value;}
function exactFactoryAst(value) {
 if(Array.isArray(value))return value.map(exactFactoryAst);
 if(!value||typeof value!=='object')return value;
 return Object.fromEntries(Object.entries(value).filter(([k])=>!['start','end','raw','loc','range'].includes(k))
  .map(([k,v])=>[k,exactFactoryAst(v)]));
}
// Webpack may renumber an unchanged dependency (5.133.2 moved the RAW/ENCRAW
// enum). Compare its complete factory, not its address, ONLY when the factory
// has no imports and the require parameter is used solely to declare exports.
// Other dependencies retain their exact numeric address; missing, ambiguous or
// importing factories never receive a content-based identity.
function leafDependencies(sources) {
 const factories=new Map();
 for(const source of Object.values(sources)) {
  if(!source.includes('webpack')||!source.includes('.push('))continue;
  let ast;
  try {ast=parseScript(source);} catch {continue;}
  walk(ast,node=>{
   if(node.type!=='CallExpression'||node.callee?.property?.name!=='push')return;
   const table=node.arguments?.[0]?.elements?.[1];
   if(table?.type!=='ObjectExpression')return;
   for(const entry of table.properties) {
    const fn=entry.value,id=String(entry.key?.value??entry.key?.name);
    if(!/^\d{1,8}$/.test(id)||!['FunctionExpression','ArrowFunctionExpression'].includes(fn?.type))continue;
    if(factories.has(id)){factories.set(id,null);continue;}
    const req=fn.params?.[2];let leaf=req?.type==='Identifier';
    function scan(value,parent,key) {
     if(!value||typeof value!=='object')return;
     if(value.type==='Identifier'&&value.name===req?.name&&value!==req&&
       !(parent?.type==='MemberExpression'&&key==='object'&&!parent.computed&&parent.property?.name==='d'))leaf=false;
     for(const [k,v]of Object.entries(value)) {
      if(['start','end','raw','loc','range'].includes(k))continue;
      if(Array.isArray(v))v.forEach(x=>scan(x,value,k));else if(v&&typeof v==='object')scan(v,value,k);
     }
    }
    scan(fn,null,'');
    // Keep every identifier too: an unknown global is not a minifier binding.
    factories.set(id,leaf?'leaf:'+hash(exactFactoryAst(fn)):null);
   }
  });
 }
 return factories;
}
function parseScript(source) {
 const {parse}=require('acorn');
 try {return parse(source,{ecmaVersion:'latest',sourceType:'script'});}
 catch {return parse(source,{ecmaVersion:'latest',sourceType:'module'});}
}
export function inspectVendorHookContract(sources) {
 const leaves=leafDependencies(sources);
 const providers=[],players=[];
 for(const source of Object.values(sources)) {
  if(!/getFileInfo|getMediaSource|reloadEntity/.test(source))continue;
  let ast;
  ast=parseScript(source);
  walk(ast,node=>{
   if(node.type!=='CallExpression'||node.callee?.property?.name!=='push')return;
   const table=node.arguments?.[0]?.elements?.[1];
   if(table?.type!=='ObjectExpression')return;
   for(const entry of table.properties) {
    const fn=entry.value,id=String(entry.key?.value??entry.key?.name);
    if(!['FunctionExpression','ArrowFunctionExpression'].includes(fn?.type))continue;
    const imports=new Map(),req=fn.params?.[2]?.name;
    for(const statement of fn.body?.body||[]) {
     if(statement.type!=='VariableDeclaration')continue;
     for(const declaration of statement.declarations) {
      const init=declaration.init;
      if(declaration.id?.type==='Identifier'&&init?.type==='CallExpression'&&
       init.callee?.type==='Identifier'&&init.callee.name===req&&init.arguments?.[0]?.type==='Literal')
       imports.set(declaration.id.name,leaves.get(String(init.arguments[0].value))||String(init.arguments[0].value));
     }
    }
    let exportedPlayer='';
    walk(fn.body,n=>{
     if(n.type==='Property'&&methodName(n)==='VE'&&n.value?.type==='ArrowFunctionExpression'&&n.value.body?.type==='Identifier')
      exportedPlayer=n.value.body.name;
    });
    walk(fn.body,n=>{
     if(!['ClassDeclaration','ClassExpression'].includes(n.type))return;
     const methods=n.body.body.filter(x=>x.type==='MethodDefinition');
     const get=name=>methods.find(m=>methodName(m)===name);
     if(VENDOR_PLAYER_MODULE_IDS.includes(Number(id))&&n.id?.name===exportedPlayer&&get('state')?.kind==='get'&&get('reloadEntity')) {
      const state=get('state'),reload=get('reloadEntity');
      const fields=new Set();walk(n,x=>{if(x.type==='MemberExpression'&&x.object?.type==='ThisExpression')fields.add(x.property?.name);});
      if(!['playbackState','mediaController'].every(x=>fields.has(x)))throw Error('PLAYER_DISCOVERY_FIELDS_CHANGED');
      players.push({moduleId:Number(id),factory:source.slice(fn.start,fn.end),digest:hash([normalized(state,imports),normalized(reload,imports)]),
       state:source.slice(state.start,state.end),reload:source.slice(reload.start,reload.end)});
     }
     if(get('getFileInfo')&&get('getMediaSource')&&get('getFileInfoBatchRequest')) {
      const names=['getFileInfo','getMediaSource','getFileInfoBatchRequest'];
      const relevant=names.map(get);
      providers.push({digest:hash(relevant.map(m=>normalized(m,imports))),
       methods:relevant.map(m=>source.slice(m.start,m.end))});
     }
    });
   }
  });
 }
 if(players.length!==1||providers.length!==1)throw Error('HOOK_CONTRACT_NOT_UNIQUE');
 return {digest:hash({player:players[0].digest,provider:providers[0].digest}),player:players[0],provider:providers[0]};
}
export async function smokeVendorHook(contract) {
 // Only method declarations from a verified vendor archive are compiled in an
 // isolated context. No vendor constructor, installer, account or network runs.
 const context=vm.createContext(Object.create(null),{codeGeneration:{strings:false,wasm:false}});
 const declarations=[contract.player.state,contract.player.reload,...contract.provider.methods];
 const product=vm.runInContext('({'+declarations.join(',')+'})',context,{timeout:100});
 const Player=function(){};
 Object.defineProperty(Player.prototype,'state',Object.getOwnPropertyDescriptor(product,'state'));
 Player.prototype.reloadEntity=product.reloadEntity;
 const provider=Object.create(Object.fromEntries(contract.provider.methods.map((_,i)=>{
  const name=['getFileInfo','getMediaSource','getFileInfoBatchRequest'][i];return [name,product[name]];
 })));
 const media={getFileInfoProvider:provider,getMediaSource(){}};
 const current={value:{mediaProvider:media}};
 const player=new Player();
 player.mediaController={currentMediaPlayer:current};
 player.playbackState={queueState:{},playerState:{}};
 const moduleId=contract.player.moduleId ?? 7123;
 const req=id=>id===moduleId?{VE:Player}:null;req.m={[moduleId]:vm.runInContext('('+contract.player.factory+')',context,{timeout:100})};
 const hook=createLiveMediaProviderHook();
 try {
  assert.equal(hook.attach(req),true);
  // Run the real vendor getter with a bounded VM evaluation.
  context.player=player;
  vm.runInContext('player.state',context,{timeout:100});
  assert.equal(hook.findFileInfoProvider(),provider);
  assert.equal(hook.attachAdapter({attach(shim){
   shim.getFileInfo=params=>Promise.resolve({id:params.trackId,entity:params.entity});
   shim.getFileInfoBatch=params=>Promise.resolve(params);
   return true;
  }}),true);
  const entity={data:{meta:{id:'144530503'}}};
  const single=await provider.getFileInfo({entity});
  assert.equal(single.id,'144530503');assert.equal(single.entity,entity);
  const batch={trackIds:'144530503,123'};
  assert.equal(await provider.getFileInfoBatchRequest(batch),batch);
 } finally {hook.dispose();}
 return true;
}

// W216: execute the real signed vendor source methods, including their async
// entity.mediaSourceData write. No constructor, installer, account or network.
export async function smokeVendorSourceOwnership(contract, {
 adapterFactory=createNativeResourceAdapter, hookFactory=createLiveMediaProviderHook,
 expectProtected=true
}={}) {
 const method=contract.provider.methods.find(x=>x.startsWith('async getMediaSource('));
 const quality=method?.match(/\(0,([\w$]+)\.i\)\(\{productQuality/)?.[1];
 const entityType=method?.match(/\(0,([\w$]+)\.l\)\(/)?.[1];
 const transport=method?.match(/([\w$]+)\.o\.RAW/)?.[1];
 const codec=method?.match(/([\w$]+)\.DM\.includes/)?.[1];
 assert.ok(quality&&entityType&&transport&&codec,'verified vendor source method dependencies');
 const context=vm.createContext({[quality]:{i:()=> 'nq'},[entityType]:{l:()=>false},
  [transport]:{o:{RAW:'raw',ENCRAW:'encraw'}},[codec]:{DM:['mp3','aac']}},
  {codeGeneration:{strings:false,wasm:false}});
 const product=vm.runInContext('({'+[contract.player.state,contract.player.reload,
  ...contract.provider.methods].join(',')+'})',context,{timeout:100});
 const proto=Object.fromEntries(['getFileInfo','getMediaSource','getFileInfoBatchRequest'].map(k=>[k,product[k]]));
 const provider=Object.create(proto);
 Object.assign(provider,{variables:{isMediaSourcePreloadEnabled:false},
  mediaConfigController:{quality:{value:'nq'}},transport:'raw',codecs:['mp3'],
  getFileInfoFromResource:async({trackId})=>({downloadInfo:{trackId,codec:'aac',transport:'raw',
   urls:['https://official.example/'+trackId],key:'native-key'},responseTime:17}),
  createMediaSource:({downloadInfo})=>({data:downloadInfo,src:downloadInfo.urls[0]})});
 class Player {reloadEntity(){}}
 Object.defineProperty(Player.prototype,'state',Object.getOwnPropertyDescriptor(product,'state'));
 const player=new Player();player.mediaController={currentMediaPlayer:{value:{mediaProvider:{getFileInfoProvider:provider,getMediaSource(){}}}}};
 player.playbackState={queueState:{currentEntity:{value:{entity:{data:{meta:{id:'999'}}}}}},playerState:{status:{value:'playing'}}};
 const moduleId=contract.player.moduleId ?? 7123;
 const req=id=>id===moduleId?{VE:Player}:null;req.m={[moduleId]:vm.runInContext('('+contract.player.factory+')',context,{timeout:100})};
 const replies=new Map(),events=[];
 const origin='https://api.celikom.example',expires=Math.floor(Date.now()/1000)*1000+120000;
 const grant=id=>({trackId:id,approved:true,entitled:true,mimeType:'audio/mpeg',expiresAt:expires,
  audioUrl:origin+'/api/v1/audio/'+id+'?token='+'a'.repeat(64)+'&expires='+expires/1000});
 const adapter=adapterFactory({resolve:id=>new Promise(r=>replies.set(id,r)),allowedOrigin:origin,
  currentEntityId:()=> '999',selectionBudgetMs:1000,deadlineMs:500});
 const hook=hookFactory({onEvent:(c,id)=>events.push([c,id])});
 try {
  assert.equal(hook.attach(req),true);void player.state;
  assert.equal(hook.attachAdapter(adapter),true);adapter.enable();
  const entity={data:{meta:{id:'48592437'}}};
  const result=provider.getMediaSource({entity});
  await new Promise(setImmediate);assert.ok(replies.has('48592437'));
  entity.data.meta.id='48591588';replies.get('48592437')(grant('48592437'));
  await new Promise(setImmediate);
  if(expectProtected){assert.ok(replies.has('48591588'));replies.get('48591588')(grant('48591588'));}
  const source=await result;
  assert.equal(entity.data.meta.id,'48591588');
  assert.equal(source.data.trackId,expectProtected?'48591588':'48592437');
  assert.equal(entity.mediaSourceData,source);
  assert.equal(source.data.urls[0].includes('/audio/'+(expectProtected?'48591588':'48592437')+'?'),true);
  if(expectProtected)assert.ok(events.some(([c])=>c==='FILEINFO_ENTITY_IDENTITY_CHANGED'));
  return {entityId:entity.data.meta.id,sourceId:source.data.trackId};
 } finally {hook.dispose();adapter.dispose();}
}
