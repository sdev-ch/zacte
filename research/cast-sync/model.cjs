/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Bounded test-only operation set. Trusted synthetic inputs, one list per scope.
// No networking, durable storage, crypto, authorization, real URLs or playback.
function validOp(o){
 if(!o||typeof o!=="object"||Array.isArray(o)||!["add","set","remove"].includes(o.kind)||!Number.isSafeInteger(o.clock)||o.clock<1||typeof o.actor!=="string"||!(/^[a-f0-9]{32}$/.test(o.actor))||typeof o.item!=="string"||!(/^[a-f0-9]{32}$/.test(o.item)))return false;
 if(o.kind==="remove")return Object.keys(o).sort().join(",")==="actor,clock,item,kind";
 const clean=v=>typeof v==="string"&&v.length>0&&Array.from(v).length<=100&&v.trim()===v&&!/[\u0000-\u001f\u007f\u202a-\u202e\u2066-\u2069]/u.test(v);
 const rank=v=>Number.isSafeInteger(v)&&Math.abs(v)<=1000000000;
 // Test-only references, not a production source parser or eligibility decision.
 if(o.kind==="add")return Object.keys(o).sort().join(",")==="actor,clock,item,kind,name,rank,ref"&&clean(o.name)&&rank(o.rank)&&typeof o.ref==="string"&&/^https:\/\/example\.test\/[A-Za-z0-9_.\/-]{1,128}$/.test(o.ref);
 if(Object.keys(o).sort().join(",")!=="actor,clock,field,item,kind,value")return false;
 return o.field==="name"?clean(o.value):o.field==="rank"?rank(o.value):o.field==="favorite"?typeof o.value==="boolean":false;
}
function compare(a,b){return a.clock-b.clock||(a.actor<b.actor?-1:a.actor>b.actor?1:0);}
function canonical(o){return JSON.stringify(Object.fromEntries(Object.keys(o).sort().map(k=>[k,o[k]])));}
function merge(a,b){
 const fail=error=>({ok:false,error});
 const scope=x=>x&&typeof x.scope==="string"&&/^[a-f0-9]{32}$/.test(x.scope)&&Number.isSafeInteger(x.epoch)&&x.epoch>=1&&Array.isArray(x.ops)&&x.ops.length<=4096;
 if(!scope(a)||!scope(b)||a.scope!==b.scope||a.epoch!==b.epoch)return fail("scope_or_epoch");
 const map=new Map();
 for(const o of [...a.ops,...b.ops]){if(!validOp(o))return fail("invalid");const key=o.actor+":"+o.clock;const prev=map.get(key);if(prev&&canonical(prev)!==canonical(o))return fail("equivocation");map.set(key,JSON.parse(canonical(o)));if(map.size>4096)return fail("limit");}
 return {ok:true,state:{scope:a.scope,epoch:a.epoch,ops:[...map.values()].sort(compare)}};
}
function view(state){
 const r=merge(state,{scope:state.scope,epoch:state.epoch,ops:[]});if(!r.ok)return r;
 const ops=r.state.ops,dead=new Set(ops.filter(o=>o.kind==="remove").map(o=>o.item)),items=new Map();
 for(const o of ops){if(dead.has(o.item)||o.kind!=="add")continue;if(items.has(o.item))return {ok:false,error:"duplicate_creation"};items.set(o.item,{id:o.item,name:o.name,rank:o.rank,ref:o.ref,favorite:false,created:o});}
 for(const o of ops){const row=items.get(o.item);if(!row||o.kind!=="set"||compare(o,row.created)<=0)continue;row[o.field]=o.value;}
 return {ok:true,items:[...items.values()].sort((a,b)=>a.rank-b.rank||(a.id<b.id?-1:a.id>b.id?1:0)).map(({created,...x})=>x)};
}
module.exports={validOp,compare,canonical,merge,view};
