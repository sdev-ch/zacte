/* SPDX-License-Identifier: AGPL-3.0-only — Copyright 2027 AIO
 * Experimental encrypted signaling. No networking, relay or production entrypoint. */
'use strict';
(function(root){
 const ID=/^[0-9a-f]{32}$/,PUB=/^04[0-9a-f]{128}$/,HEX=/^[0-9a-f]+$/,MAX=131072;
 const C=()=>root.crypto.subtle,enc=x=>new TextEncoder().encode(JSON.stringify(x));
 const hex=b=>Array.from(new Uint8Array(b),x=>x.toString(16).padStart(2,'0')).join('');
 const bytes=s=>Uint8Array.from(s.match(/../g),x=>parseInt(x,16));
 const random=n=>hex(root.crypto.getRandomValues(new Uint8Array(n)));
 const digest=async x=>hex(await C().digest('SHA-256',enc(x)));
 const exact=(x,k)=>!!x&&typeof x==='object'&&!Array.isArray(x)&&Object.keys(x).length===k.length&&k.every(a=>Object.hasOwn(x,a));
 const ids=(...a)=>a.every(x=>typeof x==='string'&&ID.test(x));
 const fresh=t=>Number.isSafeInteger(t)&&t>Date.now()&&t<=Date.now()+120000;
 const ensure=x=>{if(!x)throw Error('invalid or expired signaling envelope');};
 const fields=['v','sender','receiver','key','grant','nonce','pub','expiresAt','proof'];
 const sigctx=(t,kind,d)=>({v:1,sender:t.sender,receiver:t.receiver,key:t.key,grant:t.grant,kind,digest:d,expiresAt:t.expiresAt});
 function ticketBody(t){return ['zacte-signal-ticket-v1',t.v,t.sender,t.receiver,t.key,t.grant,t.nonce,t.pub,t.expiresAt];}
 function checkTicket(t){
  ensure(exact(t,fields)&&t.v===1&&ids(t.sender,t.receiver,t.key,t.grant,t.nonce)&&t.sender!==t.receiver&&typeof t.pub==='string'&&PUB.test(t.pub)&&fresh(t.expiresAt)&&typeof t.proof==='string'&&/^[0-9a-f]{128}$/.test(t.proof));
 }
 async function ephemeral(){
  const p=await C().generateKey({name:'ECDH',namedCurve:'P-256'},false,['deriveBits']);
  return {privateKey:p.privateKey,pub:hex(await C().exportKey('raw',p.publicKey))};
 }
 async function derive(priv,pub,tid,spub,kind){
  ensure(typeof pub==='string'&&PUB.test(pub));
  const remote=await C().importKey('raw',bytes(pub),{name:'ECDH',namedCurve:'P-256'},false,[]);
  const shared=new Uint8Array(await C().deriveBits({name:'ECDH',public:remote},priv,256));
  try{
   const material=await C().importKey('raw',shared,'HKDF',false,['deriveKey']);
   return C().deriveKey({name:'HKDF',hash:'SHA-256',salt:bytes(tid),info:enc(['zacte-signal-aead-v1',spub,kind])},material,{name:'AES-GCM',length:256},false,['encrypt','decrypt']);
  }finally{shared.fill(0);}
 }
 const aad=(tid,pub,kind)=>enc(['zacte-signal-aad-v1',tid,pub,kind]);
 const body=x=>['zacte-signal-envelope-v1',x.v,x.kind,x.ticket,x.pub,x.iv,x.data];
 function checkEnvelope(x,kind,tid){
  ensure(exact(x,['v','kind','ticket','pub','iv','data','proof'])&&x.v===1&&x.kind===kind&&x.ticket===tid&&typeof x.pub==='string'&&PUB.test(x.pub)&&typeof x.iv==='string'&&/^[0-9a-f]{24}$/.test(x.iv)&&typeof x.data==='string'&&x.data.length>=34&&x.data.length<=MAX*2+32&&x.data.length%2===0&&HEX.test(x.data)&&typeof x.proof==='string'&&/^[0-9a-f]{128}$/.test(x.proof));
 }
 async function seal(store,t,tid,p,remote,spub,kind,text){
  ensure(fresh(t.expiresAt)&&typeof text==='string'&&text.length>0&&text.length<=MAX);
  const plain=new TextEncoder().encode(text);ensure(plain.length<=MAX);
  const key=await derive(p.privateKey,remote,tid,spub,kind),iv=random(12);
  const data=hex(await C().encrypt({name:'AES-GCM',iv:bytes(iv),additionalData:aad(tid,spub,kind),tagLength:128},key,plain));
  const x={v:1,kind,ticket:tid,pub:spub,iv,data};
  const proof=await store.signSignal(sigctx(t,kind,await digest(body(x))));
  ensure(fresh(t.expiresAt));return {...x,proof};
 }
 async function unseal(store,t,tid,p,remote,kind,x){
  checkEnvelope(x,kind,tid);
  ensure(fresh(t.expiresAt)&&await store.verifySignal(sigctx(t,kind,await digest(body(x))),x.proof));
  const key=await derive(p.privateKey,remote,tid,x.pub,kind);
  const plain=await C().decrypt({name:'AES-GCM',iv:bytes(x.iv),additionalData:aad(tid,x.pub,kind),tagLength:128},key,bytes(x.data));
  ensure(fresh(t.expiresAt));return new TextDecoder('utf-8',{fatal:true}).decode(plain);
 }
 async function receiver(store,sender,key){
  ensure(ids(sender,key));
  const own=await store.publicIdentity(),grant=await store.remoteGrant(sender,key),p=await ephemeral();
  const t={v:1,sender,receiver:own.id,key,grant:grant.id,nonce:random(16),pub:p.pub,expiresAt:Math.min(grant.expiresAt,Date.now()+120000)};
  const tid=await digest(ticketBody(t));
  t.proof=await store.signSignal(sigctx(t,'ticket',tid));checkTicket(t);
  let used=false,answered=false,spub=null;
  return Object.freeze({ticket:Object.freeze({...t}),openOffer:async x=>{
   ensure(!used);used=true;
   checkEnvelope(x,'offer',tid);x=Object.freeze({...x});
   const raw=await unseal(store,t,tid,p,x.pub,'offer',x);
   spub=x.pub;return raw;
  },sealAnswer:async raw=>{
   ensure(used&&!answered&&spub);answered=true;
   return seal(store,t,tid,p,spub,spub,'answer',raw);
  }});
 }
 async function sender(store,peer,key,t){
  checkTicket(t);t=Object.freeze({...t});const own=await store.publicIdentity();
  ensure(t.sender===own.id&&t.receiver===peer&&t.key===key);
  const tid=await digest(ticketBody(t));
  ensure(await store.verifySignal(sigctx(t,'ticket',tid),t.proof));
  const p=await ephemeral();let offered=false,offerReady=false,answered=false;
  // Copy authenticated metadata; caller cannot mutate it during later awaits.
  const saved=Object.freeze({...t});
  return Object.freeze({sealOffer:async raw=>{
   ensure(!offered);offered=true;
   const x=await seal(store,saved,tid,p,saved.pub,p.pub,'offer',raw);offerReady=true;return x;
  },openAnswer:async x=>{
   ensure(offerReady&&!answered);answered=true;
   checkEnvelope(x,'answer',tid);x=Object.freeze({...x});ensure(x.pub===p.pub);
   return unseal(store,saved,tid,p,saved.pub,'answer',x);
  }});
 }
 root.ZactePrivateSignalLab=Object.freeze({receiver,sender});
})(globalThis);
