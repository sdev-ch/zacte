/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Isolated reference model. Operations must originate from an authenticated, explicitly authorized receiver-side adapter.
// eligible is a trusted policy result, never an assertion accepted from network input. URI syntax guard is deliberately conservative; production must use its reviewed URI parser and source policy. No persistence, network, decoding or UI side effects.
function apply(state, op) {
 const fail=(error)=>({ok:false,error,state});
 const clean=(s)=>typeof s==="string"&&s.trim()===s&&s.length>0&&Array.from(s).length<=100&&!/[\u0000-\u001f\u007f\u202a-\u202e\u2066-\u2069]/u.test(s);
 const validId=s=>typeof s==="string"&&/^[a-f0-9]{32}$/.test(s);
 const safeUri=s=>typeof s==="string"&&s.length<=4096&&!/[\s\\\u0000-\u001f\u007f?#]/u.test(s)&&/^https:\/\/[A-Za-z0-9.-]+(?::[0-9]{1,5})?(?:\/[^\s]*)?$/i.test(s);
 if(!state||!Number.isSafeInteger(state.revision)||!Array.isArray(state.lists)||!op||op.expectedRevision!==state.revision||state.revision>=Number.MAX_SAFE_INTEGER)return fail("revision");
 let lists=state.lists.map(l=>({...l,items:l.items.map(i=>({...i}))})), list=lists.find(l=>l.id===op.listId);
 if(op.type==="create"){if(!validId(op.listId)||!clean(op.name)||list||lists.length>=20)return fail("list");lists.push({id:op.listId,name:op.name,items:[]});}
 else if(!list)return fail("list");
 else if(op.type==="add"){if(!Array.isArray(op.items)||!op.items.length||op.items.length>20||lists.reduce((s,l)=>s+l.items.length,0)+op.items.length>200)return fail("limit");let ids=new Set(lists.flatMap(l=>l.items.map(i=>i.id))),sources=new Set(list.items.map(i=>i.uri));for(const i of op.items){if(!i||!validId(i.id)||!clean(i.name)||!safeUri(i.uri)||i.eligible!==true||ids.has(i.id)||sources.has(i.uri)||!["tv","radio","video","audio"].includes(i.kind))return fail("invalid_item");ids.add(i.id);sources.add(i.uri);list.items.push({id:i.id,name:i.name,uri:i.uri,kind:i.kind});}}
 else if(op.type==="rename"){let i=list.items.find(i=>i.id===op.itemId);if(!i||!clean(op.name))return fail("item");i.name=op.name;}
 else if(op.type==="renameList"){if(!clean(op.name))return fail("name");list.name=op.name;}
 else if(op.type==="remove"){if(!list.items.some(i=>i.id===op.itemId))return fail("item");list.items=list.items.filter(i=>i.id!==op.itemId);}
 else if(op.type==="move"){let p=list.items.findIndex(i=>i.id===op.itemId);if(p<0||!Number.isInteger(op.index)||op.index<0||op.index>=list.items.length)return fail("position");list.items.splice(op.index,0,list.items.splice(p,1)[0]);}
 else return fail("operation");
 return {ok:true,state:{revision:state.revision+1,lists}};
}
function neighbor(state,listId,currentId,direction){const l=state.lists.find(x=>x.id===listId);if(!l||![1,-1].includes(direction))return null;const i=l.items.findIndex(x=>x.id===currentId);if(i<0)return null;return l.items[i+direction]?.id||null;}
module.exports={apply,neighbor};
