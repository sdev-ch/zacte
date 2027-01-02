/* SPDX-License-Identifier: Apache-2.0 OR AGPL-3.0-only
 * Copyright © 2026–2027 AIO — https://aio.sdev.ch/
 * Earlier Apache-2.0 grant preserved; AGPL grant added 2027-01-01. */
'use strict';
// Experimental sealed, direct-peer state. No network, UI or storage side effects.
// The caller must authorize the initial public-key pin in a verified session.
(function(root,factory){
 const api=factory(typeof module==='object'&&module.exports?require('./connect-checkpoint-register.js'):root.ZacteCheckpointRegister);
 if(typeof module==='object'&&module.exports)module.exports=api;else root.ZacteConnectVault=api;
})(globalThis,function(R){
 const ID=/^[a-f0-9]{32}$/,HASH=/^[a-f0-9]{64}$/,MAX_PEERS=16,MAX_KEYS=32,MAX_LIFETIME_KEYS=1024,MAX_BYTES=262144,ITER=310000;
 const encoder=()=>new TextEncoder();
 const crypto=()=>{if(!globalThis.crypto?.subtle)throw Error('WebCrypto required');return globalThis.crypto;};
 const hex=b=>Array.from(new Uint8Array(b),x=>x.toString(16).padStart(2,'0')).join('');
 function bytes(s,min,max=min){if(typeof s!=='string'||s.length<min*2||s.length>max*2||s.length%2||!/^[0-9a-f]+$/.test(s))throw Error('invalid binary field');return Uint8Array.from(s.match(/../g),x=>parseInt(x,16));}
 const random=n=>hex(crypto().getRandomValues(new Uint8Array(n)));
 const exact=(x,keys)=>!!x&&typeof x==='object'&&!Array.isArray(x)&&Object.keys(x).length===keys.length&&keys.every(k=>Object.prototype.hasOwnProperty.call(x,k));
 const fail=()=>{throw Error('invalid vault state');};
 const pubKey=raw=>crypto().subtle.importKey('spki',bytes(raw,80,160),{name:'ECDSA',namedCurve:'P-256'},false,['verify']);
 const privKey=raw=>crypto().subtle.importKey('pkcs8',bytes(raw,100,256),{name:'ECDSA',namedCurve:'P-256'},false,['sign']);
 async function fingerprint(raw){const k=await pubKey(raw);const canonical=await crypto().subtle.exportKey('spki',await crypto().subtle.importKey('spki',bytes(raw,80,160),{name:'ECDSA',namedCurve:'P-256'},true,['verify']));return hex(await crypto().subtle.digest('SHA-256',canonical));}
 async function create(){
  const pair=await crypto().subtle.generateKey({name:'ECDSA',namedCurve:'P-256'},true,['sign','verify']);
  const publicKey=hex(await crypto().subtle.exportKey('spki',pair.publicKey)),privateKey=hex(await crypto().subtle.exportKey('pkcs8',pair.privateKey));
  return {v:1,identity:{id:(await fingerprint(publicKey)).slice(0,32),publicKey,privateKey},peers:[]};
 }
 async function validate(raw){
  if(!raw||!exact(raw,['v','identity','peers',...['bindings','retiredKeys','pendingKeys','screenNames','remoteGrants'].filter(k=>Object.hasOwn(raw,k))])||raw.v!==1||!exact(raw.identity,['id','publicKey','privateKey'])||!ID.test(raw.identity.id)||!Array.isArray(raw.peers)||raw.peers.length>MAX_PEERS)fail();
  const identity={...raw.identity};
  if((await fingerprint(identity.publicKey)).slice(0,32)!==identity.id)fail();
  const challenge=crypto().getRandomValues(new Uint8Array(32));
  const signature=await crypto().subtle.sign({name:'ECDSA',hash:'SHA-256'},await privKey(identity.privateKey),challenge);
  if(!await crypto().subtle.verify({name:'ECDSA',hash:'SHA-256'},await pubKey(identity.publicKey),signature,challenge))fail();
  const peers=[],ids=new Set([identity.id]),allKeys=new Set();
  for(const p of raw.peers){
   if(!exact(p,['id','fingerprint','publicKey','keys','records'])||!ID.test(p.id)||!HASH.test(p.fingerprint)||ids.has(p.id)||!Array.isArray(p.keys)||p.keys.length>MAX_KEYS||!Array.isArray(p.records)||p.records.length>p.keys.length)fail();
   if(await fingerprint(p.publicKey)!==p.fingerprint||p.fingerprint.slice(0,32)!==p.id)fail();
   ids.add(p.id);
   const keys=new Set(),recordKeys=new Set(),records=[];
   for(const k of p.keys){if(typeof k!=='string'||!ID.test(k)||allKeys.has(k))fail();allKeys.add(k);keys.add(k);}
   for(const r of p.records){const record=R.validate(r);if(!keys.has(record.key)||recordKeys.has(record.key)||![identity.id,p.id].includes(record.writer))fail();recordKeys.add(record.key);records.push(record);}
   peers.push({id:p.id,fingerprint:p.fingerprint,publicKey:p.publicKey,keys:[...keys],records});
  }
  // Optional local-only bindings extend the v1 sealed payload. Old vaults
  // remain readable; the transport snapshot omits this field entirely.
  const bindings=[],localPairs=new Set(),boundKeys=new Set();
  if(Object.hasOwn(raw,'bindings')){
   if(!Array.isArray(raw.bindings)||raw.bindings.length>MAX_PEERS*MAX_KEYS)fail();
   for(const b of raw.bindings){
    if(!exact(b,['peerId','key','localRef'])||!ID.test(b.peerId)||!ID.test(b.key)||typeof b.localRef!=='string'||!HASH.test(b.localRef))fail();
    const p=peers.find(p=>p.id===b.peerId),pair=b.peerId+':'+b.localRef;
    if(!p||!p.keys.includes(b.key)||localPairs.has(pair)||boundKeys.has(b.key))fail();
    localPairs.add(pair);boundKeys.add(b.key);bindings.push({...b});
   }
  }
  const retiredKeys=[];
  if(Object.hasOwn(raw,'retiredKeys')){
   if(!Array.isArray(raw.retiredKeys)||raw.retiredKeys.length>MAX_LIFETIME_KEYS)fail();
   for(const k of raw.retiredKeys){if(typeof k!=='string'||!ID.test(k)||allKeys.has(k))fail();allKeys.add(k);retiredKeys.push(k);}
  }
  if(allKeys.size>MAX_LIFETIME_KEYS)fail();
  const pendingKeys=[];
  if(Object.hasOwn(raw,'pendingKeys')){
   if(!Array.isArray(raw.pendingKeys)||raw.pendingKeys.length>MAX_PEERS*MAX_KEYS)fail();
   const seen=new Set();
   for(const k of raw.pendingKeys){
    if(typeof k!=='string'||!boundKeys.has(k)||seen.has(k)||!peers.some(p=>p.records.some(r=>r.key===k&&r.writer===identity.id)))fail();
    seen.add(k);pendingKeys.push(k);
   }
  }
  const screenNames=[],named=new Set();
  if(Object.hasOwn(raw,'screenNames')){
   if(!Array.isArray(raw.screenNames)||raw.screenNames.length>MAX_PEERS)fail();
   for(const n of raw.screenNames){
    if(!exact(n,['peerId','name'])||!peers.some(p=>p.id===n.peerId)||named.has(n.peerId)||!validName(n.name))fail();
    named.add(n.peerId);screenNames.push({...n});
   }
  }
  const remoteGrants=[],granted=new Set(),grantIds=new Set();
  if(Object.hasOwn(raw,'remoteGrants')){
   if(!Array.isArray(raw.remoteGrants)||raw.remoteGrants.length>MAX_PEERS*MAX_KEYS)fail();
   for(const g of raw.remoteGrants){
    if(!exact(g,['peerId','key','id','issuedAt','expiresAt'])||typeof g.id!=='string'||!ID.test(g.id)||grantIds.has(g.id)||granted.has(g.key)||!bindings.some(b=>b.peerId===g.peerId&&b.key===g.key)||!Number.isSafeInteger(g.issuedAt)||g.issuedAt<0||!Number.isSafeInteger(g.expiresAt)||g.expiresAt<=g.issuedAt||g.expiresAt-g.issuedAt>30*86400000)fail();
    grantIds.add(g.id);granted.add(g.key);remoteGrants.push({...g});
   }
  }
  return {v:1,identity,peers,...(bindings.length?{bindings}:{}),...(retiredKeys.length?{retiredKeys}:{}),...(pendingKeys.length?{pendingKeys}:{}),...(screenNames.length?{screenNames}:{}),...(remoteGrants.length?{remoteGrants}:{})};
 }
 // A public key alone proves no association. The UI must compare the complete
 // fingerprint through a previously verified channel, with explicit consent.
 async function pinPeer(state,publicKey,confirmedFingerprint){
  const s=await validate(state),fp=await fingerprint(publicKey),id=fp.slice(0,32);
  if(!HASH.test(confirmedFingerprint)||fp!==confirmedFingerprint||id===s.identity.id)throw Error('unconfirmed peer');
  const existing=s.peers.find(p=>p.id===id);
  if(existing){if(existing.fingerprint!==fp||existing.publicKey!==publicKey)throw Error('peer key mismatch');return s;}
  if(s.peers.length>=MAX_PEERS)throw Error('peer limit');
  s.peers.push({id,fingerprint:fp,publicKey,keys:[],records:[]});return s;
 }
 const validName=n=>typeof n==='string'&&n.length>=1&&n.length<=48&&n===n.trim()&&!/[\u0000-\u001f\u007f-\u009f\u202a-\u202e\u2066-\u2069]/u.test(n);
 async function renamePeer(state,id,name){const s=await validate(state);peer(s,id);if(!validName(name))throw Error('invalid screen name');s.screenNames=[...(s.screenNames||[]).filter(n=>n.peerId!==id),{peerId:id,name}];return s;}
 function peer(s,id){const p=s.peers.find(x=>x.id===id);if(!p)throw Error('peer not paired');return p;}
 async function authorize(state,id,key){
  const s=await validate(state),p=peer(s,id);
  if(typeof key!=='string'||!ID.test(key))throw Error('invalid shared key');
  if(p.keys.includes(key))return s;
  if(s.retiredKeys?.includes(key))throw Error('retired media key; generate a new one');
  if(p.keys.length>=MAX_KEYS||s.peers.some(x=>x.keys.includes(key))||(s.retiredKeys?.length||0)+s.peers.reduce((n,x)=>n+x.keys.length,0)>=MAX_LIFETIME_KEYS)throw Error('key limit or reuse');
  p.keys.push(key);return s;
 }
 async function bindMedia(state,id,key,localRef){
  if(typeof localRef!=='string'||!HASH.test(localRef))throw Error('invalid local media reference');
  const s=await authorize(state,id,key);
  const list=s.bindings||[],existing=list.find(b=>b.peerId===id&&b.localRef===localRef),byKey=list.find(b=>b.key===key);
  if(existing&&existing.key!==key||byKey&&(byKey.peerId!==id||byKey.localRef!==localRef))throw Error('media association conflict');
  if(!existing)s.bindings=[...list,{peerId:id,key,localRef}];
  return s;
 }
 function dropPending(s,keys){
  if(s.pendingKeys){s.pendingKeys=s.pendingKeys.filter(k=>!keys.includes(k));if(!s.pendingKeys.length)delete s.pendingKeys;}
 }
 function dropRemote(s,keys){
  if(s.remoteGrants){s.remoteGrants=s.remoteGrants.filter(g=>!keys.includes(g.key));if(!s.remoteGrants.length)delete s.remoteGrants;}
 }
 function retire(s,keys){if(keys.length)s.retiredKeys=[...(s.retiredKeys||[]),...keys];dropPending(s,keys);dropRemote(s,keys);}
 // Inbound WAN checkpoint permission is separate from local pairing.
 async function grantRemote(state,id,key,seconds){
  const s=await validate(state);peer(s,id);
  if(!s.bindings?.some(b=>b.peerId===id&&b.key===key))throw Error('media not bound');
  if(!Number.isSafeInteger(seconds)||seconds<60||seconds>30*86400)throw Error('invalid remote permission duration');
  const issuedAt=Date.now(),g={peerId:id,key,id:random(16),issuedAt,expiresAt:issuedAt+seconds*1000};
  dropRemote(s,[key]);s.remoteGrants=[...(s.remoteGrants||[]),g];return s;
 }
 async function revokeRemote(state,id,key){
  const s=await validate(state);const p=peer(s,id);if(!p.keys.includes(key))throw Error('media not authorized');dropRemote(s,[key]);return s;
 }
 function currentRemote(s,id,key){
  const g=s.remoteGrants?.find(x=>x.peerId===id&&x.key===key),now=Date.now();
  if(!g||now<g.issuedAt||now>=g.expiresAt)throw Error('remote permission unavailable');
  return g;
 }
 async function remoteGrant(state,id,key){const s=await validate(state);peer(s,id);return {...currentRemote(s,id,key)};}
 // Dedicated domain: a local pairing proof cannot authorize an Internet session.
 function remoteTranscript(x){
  if(!exact(x,['v','transport','operation','sender','receiver','key','grant','session','nonce','expiresAt'])||x.v!==1||x.transport!=='internet'||x.operation!=='checkpoint'||![x.sender,x.receiver,x.key,x.grant].every(k=>typeof k==='string'&&ID.test(k))||x.sender===x.receiver||![x.session,x.nonce].every(k=>typeof k==='string'&&HASH.test(k))||!Number.isSafeInteger(x.expiresAt))throw Error('invalid remote challenge');
  const now=Date.now();if(x.expiresAt<=now||x.expiresAt>now+60000)throw Error('remote challenge expired or invalid');
  return encoder().encode(JSON.stringify(['zacte-protocol-remote-proof-v1',x.v,x.transport,x.operation,x.sender,x.receiver,x.key,x.grant,x.session,x.nonce,x.expiresAt]));
 }
 async function signRemote(state,x){
  const payload=remoteTranscript(x),s=await validate(state);
  if(x.sender!==s.identity.id||!s.bindings?.some(b=>b.peerId===x.receiver&&b.key===x.key))throw Error('remote recipient or media not authorized');
  return hex(await crypto().subtle.sign({name:'ECDSA',hash:'SHA-256'},await privKey(s.identity.privateKey),payload));
 }
 async function signRemoteChallenge(state,x){
  const payload=remoteTranscript(x),s=await validate(state);
  if(x.receiver!==s.identity.id||currentRemote(s,x.sender,x.key).id!==x.grant)throw Error('remote permission changed');
  return hex(await crypto().subtle.sign({name:'ECDSA',hash:'SHA-256'},await privKey(s.identity.privateKey),encoder().encode(JSON.stringify(['zacte-remote-receiver-v1',hex(payload)]))));
 }
 async function verifyRemoteChallenge(state,x,proof){
  const payload=remoteTranscript(x),s=await validate(state);
  if(x.sender!==s.identity.id||!s.bindings?.some(b=>b.peerId===x.receiver&&b.key===x.key))throw Error('remote recipient or media not authorized');
  return crypto().subtle.verify({name:'ECDSA',hash:'SHA-256'},await pubKey(peer(s,x.receiver).publicKey),bytes(proof,64),encoder().encode(JSON.stringify(['zacte-remote-receiver-v1',hex(payload)])));
 }
 async function receiveRemote(state,ctx,raw){
  const s=await validate(state),r=R.validate(raw);
  if(!exact(ctx,['sender','receiver','key','grant','deadline'])||ctx.receiver!==s.identity.id||ctx.sender!==r.writer||ctx.key!==r.key||!Number.isSafeInteger(ctx.deadline)||Date.now()>=ctx.deadline)throw Error('remote operation denied');
  if(currentRemote(s,ctx.sender,ctx.key).id!==ctx.grant)throw Error('remote permission changed');
  const next=await receive(s,ctx.sender,r);
  if(Date.now()>=ctx.deadline||currentRemote(next,ctx.sender,ctx.key).id!==ctx.grant)throw Error('remote permission expired');
  return next;
 }
 // Dedicated signatures for encrypted signaling; not LAN or admission proofs.
 function signalTranscript(x){
  if(!exact(x,['v','sender','receiver','key','grant','kind','digest','expiresAt'])||x.v!==1||!['ticket','offer','answer'].includes(x.kind)||![x.sender,x.receiver,x.key,x.grant].every(k=>typeof k==='string'&&ID.test(k))||x.sender===x.receiver||typeof x.digest!=='string'||!HASH.test(x.digest)||!Number.isSafeInteger(x.expiresAt)||x.expiresAt<=Date.now()||x.expiresAt>Date.now()+120000)throw Error('invalid signaling context');
  return encoder().encode(JSON.stringify(['zacte-private-signal-proof-v1',x.sender,x.receiver,x.key,x.grant,x.kind,x.digest,x.expiresAt]));
 }
 async function signalSigner(state,x,sign){
  const payload=signalTranscript(x),s=await validate(state),senderSide=x.kind==='offer',signer=senderSide?x.sender:x.receiver,recipient=senderSide?x.receiver:x.sender;
  if(s.identity.id!==(sign?signer:recipient))throw Error('wrong signaling identity');
  const remote=s.identity.id===x.sender?x.receiver:x.sender;
  const p=peer(s,remote);
  if(!s.bindings?.some(b=>b.peerId===remote&&b.key===x.key))throw Error('media not bound');
  if(s.identity.id===x.receiver&&currentRemote(s,x.sender,x.key).id!==x.grant)throw Error('remote permission changed');
  return {s,p,payload};
 }
 async function signSignal(state,x){
  const {s,payload}=await signalSigner(state,x,true);
  return hex(await crypto().subtle.sign({name:'ECDSA',hash:'SHA-256'},await privKey(s.identity.privateKey),payload));
 }
 async function verifySignal(state,x,proof){
  const {p,payload}=await signalSigner(state,x,false);
  return crypto().subtle.verify({name:'ECDSA',hash:'SHA-256'},await pubKey(p.publicKey),bytes(proof,64),payload);
 }
 async function verifyRemote(state,x,proof){
  const payload=remoteTranscript(x),s=await validate(state);
  if(x.receiver!==s.identity.id||currentRemote(s,x.sender,x.key).id!==x.grant)throw Error('remote permission changed');
  return crypto().subtle.verify({name:'ECDSA',hash:'SHA-256'},await pubKey(peer(s,x.sender).publicKey),bytes(proof,64),payload);
 }
 // Explicit user-selected fan-out; distinct pairwise keys and counters.
 // One candidate is sealed in a single CAS transaction by the store.
 async function stageMedia(state,localRef,value){
  if(typeof localRef!=='string'||!HASH.test(localRef))throw Error('invalid local media reference');
  const s=await validate(state),bindings=(s.bindings||[]).filter(b=>b.localRef===localRef);
  if(!bindings.length)throw Error('no associated screens');
  for(const b of bindings){
   const p=peer(s,b.peerId);
   setRecord(p,R.write(p.records.find(r=>r.key===b.key),{key:b.key,writer:s.identity.id,state:value.state,atMs:value.atMs??0,durationMs:value.durationMs??0}));
  }
  s.pendingKeys=[...new Set([...(s.pendingKeys||[]),...bindings.map(b=>b.key)])];
  return s;
 }
 async function acknowledge(state,id,raw){
  const s=await validate(state),p=peer(s,id),r=R.validate(raw);
  if(!p.keys.includes(r.key)||r.writer!==s.identity.id)throw Error('receipt not authorized');
  const current=p.records.find(x=>x.key===r.key);
  // A delayed receipt cannot remove a newer queued position.
  if(current&&JSON.stringify(current)===JSON.stringify(r))dropPending(s,[r.key]);
  return s;
 }
 async function revoke(state,id){const s=await validate(state);retire(s,peer(s,id).keys);s.peers=s.peers.filter(p=>p.id!==id);if(s.screenNames){s.screenNames=s.screenNames.filter(n=>n.peerId!==id);if(!s.screenNames.length)delete s.screenNames;}if(s.bindings){s.bindings=s.bindings.filter(b=>b.peerId!==id);if(!s.bindings.length)delete s.bindings;}return s;}
 async function forgetMedia(state,id,key){const s=await validate(state),p=peer(s,id);if(!p.keys.includes(key))throw Error('media not authorized');retire(s,[key]);p.keys=p.keys.filter(k=>k!==key);p.records=p.records.filter(r=>r.key!==key);if(s.bindings){s.bindings=s.bindings.filter(b=>b.key!==key);if(!s.bindings.length)delete s.bindings;}return s;}
 function setRecord(p,r){p.records=p.records.filter(x=>x.key!==r.key);p.records.push(r);}
 async function localWrite(state,id,key,value){
  const s=await validate(state),p=peer(s,id);if(!p.keys.includes(key))throw Error('media not authorized');
  const record=R.write(p.records.find(x=>x.key===key),{key,writer:s.identity.id,state:value.state,atMs:value.atMs??0,durationMs:value.durationMs??0});setRecord(p,record);dropPending(s,[key]);return s;
 }
 // Must be called only after a fresh session proof has been authenticated.
 // Counter gaps are bounded. An offline acknowledgement protocol is still needed.
 async function receive(state,id,raw){
  const s=await validate(state),p=peer(s,id),record=R.validate(raw),current=p.records.find(x=>x.key===record.key);
  if(record.seq>(current?.seq||0)+64)throw Error('checkpoint sequence jump');
  const next=R.receive(current,record,{peerId:id,sharedKeys:new Set(p.keys)});setRecord(p,next);if(next.writer!==s.identity.id)dropPending(s,[record.key]);return s;
 }
 function transcript(digest,signer,recipient,role){
  if(typeof digest!=='string'||!HASH.test(digest)||!ID.test(signer)||!ID.test(recipient)||signer===recipient||!['offer','answer'].includes(role))throw Error('invalid session transcript');
  return encoder().encode(JSON.stringify(['zacte-connect-proof-v1',digest,signer,recipient,role]));
 }
 // Lab-only library signature domain; never expose the private key.
 async function signLibraryRecord(state,x,memberIds){
  const s=await validate(state);
  if(!exact(x,['v','group','actor','seq','kind','item','media','deleted','label'])||x.v!==1||x.actor!==s.identity.id||![x.group,x.actor,x.item].every(k=>typeof k==='string'&&ID.test(k))||!Number.isSafeInteger(x.seq)||x.seq<1||x.seq>2147483647||!['list','favorite','member'].includes(x.kind)||typeof x.deleted!=='boolean')throw Error('invalid library record');
  if(x.kind==='member'?typeof x.media!=='string'||!ID.test(x.media)||x.label!=='':x.media!=='')throw Error('invalid library media');
  if(x.kind==='list'&&!x.deleted){if(typeof x.label!=='string'||x.label.length<1||x.label.length>80||x.label!==x.label.trim()||/[\u0000-\u001f\u007f-\u009f\u202a-\u202e\u2066-\u2069]/u.test(x.label))throw Error('invalid library label');}
  else if(x.label!=='')throw Error('invalid library label');
  await libraryMembers(s,memberIds);
  const data=encoder().encode(JSON.stringify(['zacte-library-record-v1',x.v,x.group,x.actor,x.seq,x.kind,x.item,x.media,x.deleted,x.label]));
  return hex(await crypto().subtle.sign({name:'ECDSA',hash:'SHA-256'},await privKey(s.identity.privateKey),data));
 }
 async function libraryMembers(state,ids){
  const s=await validate(state);
  if(!Array.isArray(ids)||ids.length<1||ids.length>16||new Set(ids).size!==ids.length||!ids.includes(s.identity.id)||ids.some(id=>typeof id!=='string'||!ID.test(id)))throw Error('invalid library members');
  return ids.map(id=>{const p=id===s.identity.id?s.identity:peer(s,id);return {id,publicKey:p.publicKey};});
 }
 async function prove(state,id,digest,role){
  const s=await validate(state);peer(s,id);
  return hex(await crypto().subtle.sign({name:'ECDSA',hash:'SHA-256'},await privKey(s.identity.privateKey),transcript(digest,s.identity.id,id,role)));
 }
 async function verify(state,id,digest,role,proof){
  const s=await validate(state),p=peer(s,id);
  return crypto().subtle.verify({name:'ECDSA',hash:'SHA-256'},await pubKey(p.publicKey),bytes(proof,64),transcript(digest,id,s.identity.id,role));
 }
 async function derive(pass,salt){
  if(typeof pass!=='string'||pass.length<12||pass.length>1024)throw Error('passphrase length');
  const material=await crypto().subtle.importKey('raw',encoder().encode(pass),'PBKDF2',false,['deriveKey']);
  return crypto().subtle.deriveKey({name:'PBKDF2',salt,iterations:ITER,hash:'SHA-256'},material,{name:'AES-GCM',length:256},false,['encrypt','decrypt']);
 }
 const aad=()=>encoder().encode('zacte-connect-vault-v1:PBKDF2-SHA256:310000:AES256-GCM');
 async function seal(state,pass){
  const s=await validate(state),data=encoder().encode(JSON.stringify(s));if(data.length>MAX_BYTES)throw Error('vault size limit');
  const salt=bytes(random(16),16),iv=bytes(random(12),12),key=await derive(pass,salt);
  const ciphertext=await crypto().subtle.encrypt({name:'AES-GCM',iv,additionalData:aad(),tagLength:128},key,data);
  return JSON.stringify({v:1,salt:hex(salt),iv:hex(iv),ciphertext:hex(ciphertext)});
 }
 async function open(blob,pass){
  if(typeof blob!=='string'||blob.length>MAX_BYTES*2+512)throw Error('invalid vault envelope');
  const x=JSON.parse(blob);if(!exact(x,['v','salt','iv','ciphertext'])||x.v!==1)throw Error('invalid vault envelope');
  const salt=bytes(x.salt,16),iv=bytes(x.iv,12),ciphertext=bytes(x.ciphertext,17,MAX_BYTES+16),key=await derive(pass,salt);
  const data=await crypto().subtle.decrypt({name:'AES-GCM',iv,additionalData:aad(),tagLength:128},key,ciphertext);
  return validate(JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(data)));
 }
 return Object.freeze({create,fingerprint,pinPeer,renamePeer,authorize,bindMedia,revoke,forgetMedia,grantRemote,revokeRemote,remoteGrant,signRemote,verifyRemote,signRemoteChallenge,verifyRemoteChallenge,receiveRemote,signSignal,verifySignal,libraryMembers,signLibraryRecord,localWrite,stageMedia,acknowledge,receive,prove,verify,seal,open});
});
