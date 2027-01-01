/* SPDX-License-Identifier: Apache-2.0 OR AGPL-3.0-only
 * Copyright © 2026–2027 AIO — https://aio.sdev.ch/
 * Earlier Apache-2.0 grant preserved; AGPL grant added 2027-01-01. */
'use strict';
// Transport-independent prototype. A caller MUST supply an authenticated peer
// identity and an explicitly authorized, randomly assigned shared media key.
// Never derive the shared key from a URL, filename, account or provider ID.
(function(root,factory){
 const api=factory();
 if(typeof module==='object'&&module.exports)module.exports=api;
 else root.ZacteCheckpointRegister=api;
})(globalThis,function(){
 const ID=/^[a-f0-9]{32}$/,MAX_COUNTER=2147483647,MAX_DURATION=604800000;
 const fields=['v','key','writer','seq','state','atMs','durationMs'];
 const validId=x=>typeof x==='string'&&ID.test(x);
 const requireId=x=>{if(!validId(x))throw Error('invalid opaque identity');return x;};
 const bounded=(x,min,max)=>Number.isSafeInteger(x)&&x>=min&&x<=max;
 function validate(raw){
  if(!raw||typeof raw!=='object'||Array.isArray(raw)||Object.keys(raw).length!==fields.length||!fields.every(k=>Object.prototype.hasOwnProperty.call(raw,k)))throw Error('invalid checkpoint schema');
  if(raw.v!==1||!validId(raw.key)||!validId(raw.writer)||!bounded(raw.seq,1,MAX_COUNTER))throw Error('invalid checkpoint identity or sequence');
  if(raw.state==='cleared'){
   if(raw.atMs!==0||raw.durationMs!==0)throw Error('invalid cleared checkpoint');
  }else if(raw.state==='position'){
   if(!bounded(raw.durationMs,10000,MAX_DURATION)||!bounded(raw.atMs,2000,raw.durationMs-1001))throw Error('invalid finite checkpoint');
  }else throw Error('invalid checkpoint state');
  return Object.freeze({v:1,key:raw.key,writer:raw.writer,seq:raw.seq,state:raw.state,atMs:raw.atMs,durationMs:raw.durationMs});
 }
 function compare(a,b){
  if(a.key!==b.key)throw Error('unrelated media');
  if(a.seq===b.seq&&a.writer===b.writer){
   if(a.state!==b.state||a.atMs!==b.atMs||a.durationMs!==b.durationMs)throw Error('equivocation');
   return 0;
  }
  if(a.seq!==b.seq)return a.seq>b.seq?1:-1;
  // On simultaneous writes, forgetting/completion wins. Other ties resolve
  // deterministically, never via wall clocks or the larger playback position.
  if(a.state!==b.state)return a.state==='cleared'?1:-1;
  return a.writer>b.writer?1:-1;
 }
 function receive(current,raw,{peerId,sharedKeys}={}){
  requireId(peerId);
  const incoming=validate(raw);
  // Direct-origin only. Relaying another device's events is not supported.
  if(incoming.writer!==peerId||!(sharedKeys instanceof Set)||!sharedKeys.has(incoming.key))throw Error('checkpoint not authorized');
  if(!current)return incoming;
  const existing=validate(current);
  return compare(incoming,existing)>0?incoming:existing;
 }
 function write(current,{key,writer,state,atMs=0,durationMs=0}){
  requireId(key);requireId(writer);
  let previous=0;
  if(current){const existing=validate(current);if(existing.key!==key)throw Error('unrelated media');previous=existing.seq;}
  if(previous>=MAX_COUNTER)throw Error('checkpoint counter exhausted');
  return validate({v:1,key,writer,seq:previous+1,state,atMs,durationMs});
 }
 function resumeAt(record,durationMs){
  const r=validate(record);
  if(r.state!=='position'||!bounded(durationMs,10000,MAX_DURATION)||Math.abs(durationMs-r.durationMs)>Math.max(2000,r.durationMs*.02)||r.atMs>=durationMs-1000)return null;
  return r.atMs;
 }
 return Object.freeze({validate,receive,write,resumeAt});
});
