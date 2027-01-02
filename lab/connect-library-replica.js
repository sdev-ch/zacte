/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright 2027 AIO. Zacte Protocol library replica candidate.
 * No network, storage, credentials, playback or application side effects. */
'use strict';
(function(root){
 const ID=/^[a-f0-9]{32}$/,SIG=/^[a-f0-9]{128}$/,MAX=512,MAX_SEQ=2147483647;
 const exact=(x,keys)=>!!x&&typeof x==='object'&&!Array.isArray(x)&&Object.keys(x).length===keys.length&&keys.every(k=>Object.hasOwn(x,k));
 const id=x=>typeof x==='string'&&ID.test(x);
 const text=x=>typeof x==='string'&&x.length>=1&&x.length<=80&&x===x.trim()&&!/[\u0000-\u001f\u007f-\u009f\u202a-\u202e\u2066-\u2069]/u.test(x);
 const fail=message=>{throw Error(message);};
 const fields=['v','group','actor','seq','kind','item','media','deleted','label'];
 function validate(x){
  if(!exact(x,fields)||x.v!==1||![x.group,x.actor,x.item].every(id)||!Number.isSafeInteger(x.seq)||x.seq<1||x.seq>MAX_SEQ||!['list','favorite','member'].includes(x.kind)||typeof x.deleted!=='boolean')fail('invalid library record');
  if(x.kind==='member'){if(!id(x.media)||x.label!=='')fail('invalid member');}
  else if(x.media!=='')fail('invalid media field');
  if(x.kind==='list'&&!x.deleted){if(!text(x.label))fail('invalid list label');}
  else if(x.label!=='')fail('unexpected label');
  return Object.freeze(Object.fromEntries(fields.map(k=>[k,x[k]])));
 }
 const key=x=>[x.kind,x.item,x.media].join(':');
 const canonical=x=>{const r=validate(x);return JSON.stringify(['zacte-library-record-v1',...fields.map(k=>r[k])]);};
 const bytes=x=>new TextEncoder().encode(canonical(x));
 const hex=x=>Array.from(new Uint8Array(x),b=>b.toString(16).padStart(2,'0')).join('');
 const unhex=x=>Uint8Array.from(x.match(/../g),v=>parseInt(v,16));
 const compare=(a,b)=>{
  if(a.seq!==b.seq)return a.seq>b.seq?1:-1;
  if(a.actor===b.actor){if(canonical(a)!==canonical(b))fail('record equivocation');return 0;}
  if(a.deleted!==b.deleted)return a.deleted?1:-1;
  return a.actor>b.actor?1:-1;
 };
 // Membership is supplied by a trusted local authority, NOT by a remote snapshot.
 // Key map must have been authenticated before invoking this experimental primitive.
 async function open(group,members){
  if(!id(group)||!(members instanceof Map)||members.size<1||members.size>16)fail('invalid replica membership');
  const trusted=new Map(members);
  for(const [actor,pub] of trusted)if(!id(actor)||pub?.type!=='public'||pub.algorithm?.name!=='ECDSA'||pub.algorithm?.namedCurve!=='P-256'||!pub.usages.includes('verify'))fail('invalid member key');
  async function verify(raw){
   if(!exact(raw,['record','signature'])||typeof raw.signature!=='string'||!SIG.test(raw.signature))fail('invalid signed record');
   const record=validate(raw.record),signature=raw.signature;
   if(record.group!==group||!trusted.has(record.actor))fail('unknown group or actor');
   if(!await root.crypto.subtle.verify({name:'ECDSA',hash:'SHA-256'},trusted.get(record.actor),unhex(signature),bytes(record)))fail('invalid record signature');
   return Object.freeze({record,signature});
  }
  async function merge(current,incoming){
   if(!Array.isArray(current)||!Array.isArray(incoming)||current.length>MAX||incoming.length>MAX)fail('replica capacity');
   // Validate before returning any result; caller commits the returned snapshot atomically.
   const candidate=new Map(),seen=new Map();
   for(const raw of [...current,...incoming]){
    const x=await verify(raw),k=key(x.record),old=candidate.get(k);
    const version=[k,x.record.actor,x.record.seq].join(':'),prior=seen.get(version);
    if(prior&&canonical(prior)!==canonical(x.record))fail('record equivocation');
    seen.set(version,x.record);
    const order=old?compare(x.record,old.record):1;
    if(!old||order>0||(order===0&&x.signature<old.signature))candidate.set(k,x);
    if(candidate.size>MAX)fail('replica capacity; tombstones cannot be silently evicted');
   }
   return Object.freeze([...candidate.entries()].sort(([a],[b])=>a<b?-1:a>b?1:0).map(([,x])=>x));
  }
  async function write(current,actor,privateKey,change){
   if(!trusted.has(actor)||!exact(change,['kind','item','media','deleted','label']))fail('invalid local change');
   const verified=await merge([],current),seq=verified.reduce((n,x)=>Math.max(n,x.record.seq),0)+1;
   const record=validate({v:1,group,actor,seq,...change});
   const signature=typeof privateKey==='function'?await privateKey(record):hex(await root.crypto.subtle.sign({name:'ECDSA',hash:'SHA-256'},privateKey,bytes(record)));
   return merge(verified,[{record,signature}]);
  }
  async function view(snapshot){
   const verified=await merge([],snapshot),active=verified.map(x=>x.record).filter(x=>!x.deleted);
   const lists=active.filter(x=>x.kind==='list').map(x=>Object.freeze({id:x.item,label:x.label}));
   const live=new Set(lists.map(x=>x.id));
   return Object.freeze({lists:Object.freeze(lists),favorites:Object.freeze(active.filter(x=>x.kind==='favorite').map(x=>x.item)),members:Object.freeze(active.filter(x=>x.kind==='member'&&live.has(x.item)).map(x=>Object.freeze({list:x.item,media:x.media})))});
  }
  return Object.freeze({merge,write,view});
 }
 const api=Object.freeze({open});
 if(typeof module==='object'&&module.exports)module.exports=api;else root.ZacteLibraryReplicaLab=api;
})(globalThis);
