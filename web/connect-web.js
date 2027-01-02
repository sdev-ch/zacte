/* SPDX-License-Identifier: Apache-2.0 OR AGPL-3.0-only
 * Copyright © 2026–2027 AIO — https://aio.sdev.ch/
 * Earlier Apache-2.0 grant preserved; AGPL grant added 2027-01-01. */
'use strict';
// Experimental local transport. No signaling server, ICE servers, storage or remote code.
(function(root){
 const MAX_TOKEN=65536, MAX_FRAME=8192, ID=/^[a-f0-9]{32}$/;
 const MAX_CHECKPOINT_KEYS=32, MAX_CHECKPOINT_EVENTS=256, MAX_CHECKPOINT_ADVANCE=64;
 const pairedVaults=new WeakMap(),durableStores=new WeakMap();
 const hex=b=>Array.from(b,x=>x.toString(16).padStart(2,'0')).join('');
 const newId=()=>hex(crypto.getRandomValues(new Uint8Array(16)));
 const available=()=>!!(root.isSecureContext&&root.crypto?.subtle&&root.RTCPeerConnection);
 const link=raw=>{
  if(typeof raw!=='string'||raw.length>4096||raw!==raw.trim()||/[\u0000-\u0020\u007f]/.test(raw))throw Error('invalid media address');
  const u=new URL(raw);
  if(u.protocol!=='https:'||!u.hostname||u.username||u.password||u.hash)throw Error('HTTPS media address required');
  return raw;
 };
 function token(raw,type){
  if(typeof raw!=='string'||raw.length>MAX_TOKEN)throw Error('invalid invitation');
  const x=JSON.parse(raw);
  if(!x||x.v!==1||x.type!==type||typeof x.sdp!=='string'||x.sdp.length>MAX_TOKEN||typeof x.id!=='string'||!ID.test(x.id))throw Error('invalid invitation');
  const lines=x.sdp.split(/\r?\n/),media=lines.filter(l=>l.startsWith('m='));
  if(media.length!==1||!media[0].startsWith('m=application ')||!lines.some(l=>l.startsWith('a=fingerprint:sha-256 '))||lines.some(l=>l.startsWith('a=candidate:')&&!/\btyp host\b/.test(l)))throw Error('unsupported invitation');
  const out={v:1,type,id:x.id,sdp:x.sdp};
  if(Object.prototype.hasOwnProperty.call(x,'checkpoint')){
   const cap=x.checkpoint;if(!cap||typeof cap!=='object'||Object.keys(cap).length!==2||cap.v!==1||typeof cap.writer!=='string'||!ID.test(cap.writer))throw Error('invalid checkpoint capability');
   out.checkpoint={v:1,writer:cap.writer};
  }
  if(Object.prototype.hasOwnProperty.call(x,'paired')){
   const p=x.paired;if(!p||typeof p!=='object'||Object.keys(p).length!==3||p.v!==1||typeof p.id!=='string'||!ID.test(p.id)||typeof p.peer!=='string'||!ID.test(p.peer)||p.id===p.peer)throw Error('invalid paired capability');
   out.paired={v:1,id:p.id,peer:p.peer};
  }
  if(Object.prototype.hasOwnProperty.call(x,'durable')){
   if(x.durable!==1||!out.checkpoint||!out.paired)throw Error('invalid durable capability');
   out.durable=1;
  }
  if(Object.hasOwn(x,'scope')){
   if(out.durable!==1||typeof x.scope!=='string'||!/^[a-f0-9]{64}$/.test(x.scope))throw Error('invalid checkpoint scope');
   out.scope=x.scope;
  }
  return out;
 }
 async function digest(offer,answer){
  // Preserve the exact legacy transcript when capability negotiation is absent.
  // If both opt in, bind both roles and ephemeral identities to the verified transcript.
  const transcript=[offer.id,offer.sdp,answer.sdp];
  if(offer.checkpoint&&answer.checkpoint)transcript.push('checkpoint-v1',offer.checkpoint.writer,answer.checkpoint.writer);
  if(offer.paired&&answer.paired)transcript.push('paired-v1',offer.paired.id,offer.paired.peer,answer.paired.id,answer.paired.peer);
  if(offer.durable===1&&answer.durable===1)transcript.push('durable-checkpoint-receipt-v1');
  if(offer.scope||answer.scope){if(!offer.scope||offer.scope!==answer.scope)throw Error('checkpoint scope mismatch');transcript.push('checkpoint-scope-v1',offer.scope);}
  const raw=JSON.stringify(transcript);
  return hex(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode(raw))));
 }
 class Peer {
  constructor({onState=()=>{},onRequest=()=>{},onReceipt=()=>{},checkpointKeys=[],onCheckpoint=()=>{},paired=null}={}){
   if(!available())throw Error('secure WebRTC unavailable');
   this.onState=onState;this.onRequest=onRequest;this.onReceipt=onReceipt;this.closed=false;this.confirmed=false;this.remoteConfirmed=false;this.hash='';this.offer=null;this.answer=null;this.channel=null;this.incoming=null;this.outgoing=null;this.seen=new Set();
   this.pairedId='';this.pairedPeer='';this.role='';this.proofStarted=false;this.proofReceived=false;this.queuedFrames=0;this.messageQueue=Promise.resolve();
   if(paired!==null){
    if(!root.ZacteConnectVault||!root.ZacteCheckpointRegister||!paired.vault||typeof paired.peerId!=='string'||!ID.test(paired.peerId)||!Array.isArray(checkpointKeys)||checkpointKeys.length)throw Error('invalid paired configuration');
    const vault=JSON.parse(JSON.stringify(paired.vault)),trusted=vault.peers?.find(p=>p.id===paired.peerId);
    if(!trusted||typeof vault.identity?.id!=='string'||!ID.test(vault.identity.id)||vault.identity.id===paired.peerId)throw Error('peer not paired');
    this.pairedId=vault.identity.id;this.pairedPeer=paired.peerId;checkpointKeys=trusted.keys;pairedVaults.set(this,vault);
   }
   if(!Array.isArray(checkpointKeys)||checkpointKeys.length>MAX_CHECKPOINT_KEYS||checkpointKeys.some(k=>typeof k!=='string'||!ID.test(k)))throw Error('invalid checkpoint permissions');
   if(checkpointKeys.length&&!root.ZacteCheckpointRegister)throw Error('checkpoint register unavailable');
   this.checkpointKeys=new Set(checkpointKeys);this.checkpointWriter=checkpointKeys.length?(this.pairedId||newId()):'';this.checkpointPeer='';this.checkpoints=new Map();this.checkpointEvents=0;this.onCheckpoint=onCheckpoint;
   if(this.pairedId){const trusted=pairedVaults.get(this).peers.find(p=>p.id===this.pairedPeer);for(const raw of trusted.records){const r=root.ZacteCheckpointRegister.validate(raw);if(!this.checkpointKeys.has(r.key)||![this.pairedId,this.pairedPeer].includes(r.writer)||this.checkpoints.has(r.key))throw Error('invalid stored checkpoint');this.checkpoints.set(r.key,r);}}
   this.pc=new RTCPeerConnection({iceServers:[]});
   this.pc.ondatachannel=e=>{if(this.channel||e.channel.label!=='zacte-connect-1'){e.channel.close();return;}this.attach(e.channel);};
   this.pc.onconnectionstatechange=()=>{if(['failed','closed'].includes(this.pc.connectionState))this.close();else this.emit();};
   this.expire=setTimeout(()=>{if(!this.ready())this.close();},300000);
  }
  emit(){this.onState({closed:this.closed,connected:this.channel?.readyState==='open',code:this.hash.slice(0,16).match(/.{1,4}/g)?.join(' ')||'',confirmed:this.confirmed,ready:this.ready(),pending:!!this.outgoing,incoming:!!this.incoming,checkpointReady:this.checkpointReady(),pairedAuthenticated:!!this.pairedId&&this.ready()});}
  ready(){return !this.closed&&this.channel?.readyState==='open'&&!!this.hash&&this.confirmed&&this.remoteConfirmed;}
  checkpointReady(){return this.ready()&&!!this.checkpointWriter&&!!this.checkpointPeer;}
  pairedCapability(){return this.pairedId?{paired:{v:1,id:this.pairedId,peer:this.pairedPeer}}:{};}
  requirePaired(remote){if((remote.scope||'')!==(durableStores.get(this)?.scope||''))throw Error('checkpoint scope mismatch or downgrade');if((remote.durable===1)!==durableStores.has(this))throw Error('durable capability mismatch or downgrade');if(!this.pairedId){if(remote.paired)throw Error('paired mode required');return;}const p=remote.paired;if(!p||p.id!==this.pairedPeer||p.peer!==this.pairedId)throw Error('paired identity mismatch or downgrade');if(remote.checkpoint&&remote.checkpoint.writer!==p.id)throw Error('checkpoint writer mismatch');}
  checkpointCapability(){return this.checkpointWriter?{checkpoint:{v:1,writer:this.checkpointWriter},...(durableStores.has(this)?{durable:1,...(durableStores.get(this).scope?{scope:durableStores.get(this).scope}:{})}:{})}:{};}
  negotiateCheckpoint(remote){if(remote?.checkpoint&&this.checkpointWriter){if(remote.checkpoint.writer===this.checkpointWriter)throw Error('duplicate checkpoint identity');this.checkpointPeer=remote.checkpoint.writer;}}
  checkpointState(key){if(!this.checkpointKeys.has(key))throw Error('checkpoint not authorized');return this.checkpoints.get(key)||null;}
  sendCheckpoint(key,{state,atMs=0,durationMs=0}={}){
   if(durableStores.has(this))throw Error('use durable checkpoint method');
   if(!this.checkpointReady()||!this.checkpointKeys.has(key)||this.checkpointEvents>=MAX_CHECKPOINT_EVENTS)throw Error('checkpoint unavailable');
   const record=root.ZacteCheckpointRegister.write(this.checkpointState(key),{key,writer:this.checkpointWriter,state,atMs,durationMs});
   this.write({type:'checkpoint',id:newId(),record});this.checkpointEvents++;this.checkpoints.set(key,record);return record;
  }
  durableTask(fn){
   const binding=durableStores.get(this);if(!binding)return Promise.reject(Error('durable store required'));
   if(binding.pending>=32){this.close();return Promise.reject(Error('checkpoint queue limit'));}
   binding.pending++;const task=binding.queue.then(async()=>{if(this.closed)throw Error('closed');return fn(binding.store);});
   binding.queue=task.catch(()=>this.close()).finally(()=>binding.pending--);return task;
  }
  async assertDurableAssociation(key){
   const binding=durableStores.get(this);if(!binding)return;
   const status=await binding.store.status();
   if(status.id!==this.pairedId||!status.peers.some(p=>p.id===this.pairedPeer))throw Error('peer revoked');
   const scoped=binding.mediaKey;
   if(scoped&&key&&key!==scoped)throw Error('checkpoint outside selected scope');
   if(key||scoped)await binding.store.checkpoint(this.pairedPeer,key||scoped);
   if(this.closed)throw Error('closed');
  }
  sendStoredCheckpoint(key,value){
   if(!this.checkpointReady()||!this.checkpointKeys.has(key))return Promise.reject(Error('checkpoint unavailable'));
   return this.durableTask(async store=>{
    if(!this.checkpointReady()||this.checkpointEvents>=MAX_CHECKPOINT_EVENTS)throw Error('checkpoint unavailable');
    await this.assertDurableAssociation(key);
    const record=await store.localWrite(this.pairedPeer,key,value);
    if(!this.checkpointReady())throw Error('closed after local commit');
    this.checkpoints.set(key,record);
    this.writeDurableRecord(record);return record;
   });
  }
  // A local commit is not a remote delivery. Receipt is sent only after the
  // receiving store has committed its result. Never block the write queue
  // waiting for an acknowledgement from the remote message queue.
  writeDurableRecord(record){
   const b=durableStores.get(this);
   if(!b||b.receipts.size>=32||this.checkpointEvents>=MAX_CHECKPOINT_EVENTS)throw Error('checkpoint delivery limit');
   const id=newId(),timer=setTimeout(()=>{
    if(!b.receipts.delete(id))return;
    this.reportCheckpointReceipt(b,{id,record,status:'unconfirmed'});
    this.close();
   },15000);
   b.receipts.set(id,{record,timer});
   try{this.write({type:'checkpoint',id,record});this.checkpointEvents++;}
   catch(e){clearTimeout(timer);b.receipts.delete(id);throw e;}
  }
  reportCheckpointReceipt(binding,event){try{binding.onCheckpointReceipt(Object.freeze(event));}catch{/* consumer errors do not change the protocol */}}
  async receiveDurableReceipt(x){
   const b=durableStores.get(this);
   if(!b||!this.checkpointReady()||Object.keys(x).length!==7||!['stored','superseded'].includes(x.status))throw Error('invalid checkpoint receipt');
   await this.assertDurableAssociation(x.key);
   const pending=b.receipts.get(x.id);
   if(!pending||x.key!==pending.record.key||x.writer!==pending.record.writer||x.seq!==pending.record.seq)throw Error('unexpected checkpoint receipt');
   // Only a correlated authenticated receipt can clear the sealed queue.
   await b.store.acknowledge(this.pairedPeer,pending.record);
   if(this.closed)return;
   clearTimeout(pending.timer);b.receipts.delete(x.id);
   this.reportCheckpointReceipt(b,{id:x.id,record:pending.record,status:x.status});
  }
  // Explicit reconciliation of a local-origin record after an offline write
  // or unconfirmed delivery. Never relay a record signed by another writer,
  // never create a new sequence just to retry a previously persisted record.
  resendStoredCheckpoint(key){
   if(!this.checkpointReady()||!this.checkpointKeys.has(key))return Promise.reject(Error('checkpoint unavailable'));
   return this.durableTask(async store=>{
    await this.assertDurableAssociation(key);
    const record=await store.checkpoint(this.pairedPeer,key);
    if(!record||record.writer!==this.pairedId)return null;
    if(!this.checkpointReady())throw Error('closed');
    this.checkpoints.set(key,record);this.writeDurableRecord(record);return record;
   });
  }
  // Automatic dispatch is limited to explicitly staged records. Read the
  // queue inside the same serialized transport operation; do not substitute
  // an arbitrary local-origin checkpoint when no staged record remains.
  sendPendingCheckpoint(key){
   if(!this.checkpointReady()||!this.checkpointKeys.has(key))return Promise.reject(Error('checkpoint unavailable'));
   return this.durableTask(async store=>{
    await this.assertDurableAssociation(key);
    const record=await store.pendingCheckpoint(this.pairedPeer,key);
    if(!record)return null;
    if(record.writer!==this.pairedId||record.key!==key)throw Error('invalid pending record');
    if(!this.checkpointReady())throw Error('closed');
    this.checkpoints.set(key,record);this.writeDurableRecord(record);return record;
   });
  }
  async receiveCheckpoint(x){
   if(durableStores.has(this))return this.durableTask(async store=>{
    if(!this.checkpointReady()||this.checkpointEvents>=MAX_CHECKPOINT_EVENTS||Object.keys(x).length!==4||this.seen.has(x.id)||this.seen.size>=256)throw Error('checkpoint unavailable');
    const record=root.ZacteCheckpointRegister.validate(x.record),current=this.checkpointState(record.key);
    await this.assertDurableAssociation(record.key);
    const next=await store.receive(this.pairedPeer,record);
    if(!this.checkpointReady())throw Error('closed after local commit');
    this.seen.add(x.id);this.checkpointEvents++;
    const changed=!current||JSON.stringify(next)!==JSON.stringify(current);
    if(changed)this.checkpoints.set(record.key,next);
    this.write({type:'checkpoint-receipt',id:x.id,key:record.key,writer:record.writer,seq:record.seq,status:JSON.stringify(next)===JSON.stringify(record)?'stored':'superseded'});
    if(changed)this.onCheckpoint(next);
   });
   if(!this.checkpointReady()||this.checkpointEvents>=MAX_CHECKPOINT_EVENTS||Object.keys(x).length!==4||this.seen.has(x.id))throw Error('checkpoint unavailable');
   const register=root.ZacteCheckpointRegister,record=register.validate(x.record),current=this.checkpointState(record.key);
   if(record.seq>(current?.seq||0)+MAX_CHECKPOINT_ADVANCE)throw Error('checkpoint sequence jump');
   const next=register.receive(current,record,{peerId:this.checkpointPeer,sharedKeys:this.checkpointKeys});
   if(this.seen.size>=256)throw Error('session limit');this.seen.add(x.id);this.checkpointEvents++;
   if(!current||JSON.stringify(next)!==JSON.stringify(current)){this.checkpoints.set(record.key,next);this.onCheckpoint(next);}
  }
  attach(ch){
   this.channel=ch;ch.onopen=()=>{this.tryVerify();this.emit();};ch.onclose=()=>this.close();ch.onerror=()=>this.close();ch.onmessage=e=>{if(this.closed)return;if(typeof e.data!=='string'||e.data.length>MAX_FRAME||this.queuedFrames>=32){this.close();return;}this.queuedFrames++;this.messageQueue=this.messageQueue.then(async()=>{if(!this.closed)await this.message(e.data);}).catch(()=>this.close()).finally(()=>this.queuedFrames--);};
  }
  async gathered(){
   if(this.pc.iceGatheringState==='complete')return;
   await new Promise((resolve,reject)=>{
    const done=()=>{if(this.pc.iceGatheringState==='complete'){clearTimeout(timer);this.pc.removeEventListener('icegatheringstatechange',done);resolve();}};
    const timer=setTimeout(()=>{this.pc.removeEventListener('icegatheringstatechange',done);reject(Error('local gathering timed out'));},12000);
    this.pc.addEventListener('icegatheringstatechange',done);done();
   });
  }
  async makeOffer(){
   if(this.closed||this.offer)throw Error('already started');
   this.role='offer';this.attach(this.pc.createDataChannel('zacte-connect-1',{ordered:true}));
   await this.pc.setLocalDescription(await this.pc.createOffer());await this.gathered();
   this.offer=token(JSON.stringify({v:1,type:'offer',id:newId(),sdp:this.pc.localDescription.sdp,...this.checkpointCapability(),...this.pairedCapability()}),'offer');return JSON.stringify(this.offer);
  }
  async acceptOffer(raw){
   if(this.closed||this.offer)throw Error('already started');
   this.offer=token(raw,'offer');this.role='answer';this.requirePaired(this.offer);await this.pc.setRemoteDescription({type:'offer',sdp:this.offer.sdp});
   await this.pc.setLocalDescription(await this.pc.createAnswer());await this.gathered();
   this.answer=token(JSON.stringify({v:1,type:'answer',id:this.offer.id,sdp:this.pc.localDescription.sdp,...(this.offer.checkpoint?this.checkpointCapability():{}),...this.pairedCapability()}),'answer');
   if(this.answer.checkpoint)this.negotiateCheckpoint(this.offer);
   this.hash=await digest(this.offer,this.answer);this.tryVerify();this.emit();return JSON.stringify(this.answer);
  }
  async acceptAnswer(raw){
   if(this.closed||!this.offer||this.answer)throw Error('unexpected answer');
   const a=token(raw,'answer');if(a.id!==this.offer.id)throw Error('wrong invitation');
   if(a.checkpoint&&!this.offer.checkpoint)throw Error('unsolicited checkpoint capability');
   this.requirePaired(a);this.answer=a;if(a.checkpoint)this.negotiateCheckpoint(a);this.hash=await digest(this.offer,a);await this.pc.setRemoteDescription({type:'answer',sdp:a.sdp});this.tryVerify();this.emit();
  }
  confirm(){if(this.pairedId)throw Error('paired proof required');if(this.closed||!this.hash||this.channel?.readyState!=='open')throw Error('not connected');this.confirmed=true;this.tryVerify();this.emit();}
  tryVerify(){if(this.pairedId){if(this.closed||!this.hash||this.channel?.readyState!=='open'||this.proofStarted)return;this.proofStarted=true;const hash=this.hash;this.assertDurableAssociation().then(()=>root.ZacteConnectVault.prove(pairedVaults.get(this),this.pairedPeer,hash,this.role)).then(async proof=>{await this.assertDurableAssociation();if(this.closed||this.hash!==hash)return;this.write({type:'paired-proof',proof});this.confirmed=true;this.emit();}).catch(()=>this.close());return;}if(this.confirmed&&this.channel?.readyState==='open')this.write({type:'verify',hash:this.hash});}
  write(x){
   const raw=JSON.stringify({v:1,...x});if(this.closed||this.channel?.readyState!=='open'||raw.length>MAX_FRAME||this.channel.bufferedAmount>MAX_FRAME*4)throw Error('channel unavailable');this.channel.send(raw);
  }
  async message(raw){
   if(typeof raw!=='string'||raw.length>MAX_FRAME)throw Error('frame');
   const x=JSON.parse(raw);if(!x||x.v!==1)throw Error('version');
   if(x.type==='paired-proof'){
    if(!this.pairedId||!this.hash||this.proofReceived||Object.keys(x).length!==3||typeof x.proof!=='string'||!/^[a-f0-9]{128}$/.test(x.proof))throw Error('unexpected paired proof');
    this.proofReceived=true;const hash=this.hash;
    await this.assertDurableAssociation();
    if(!await root.ZacteConnectVault.verify(pairedVaults.get(this),this.pairedPeer,hash,this.role==='offer'?'answer':'offer',x.proof))throw Error('peer proof failed');
    await this.assertDurableAssociation();
    if(this.closed||this.hash!==hash)return;this.remoteConfirmed=true;this.emit();return;
   }
   if(x.type==='verify'){if(this.pairedId||!this.hash||x.hash!==this.hash)throw Error('verification mismatch');this.remoteConfirmed=true;this.emit();return;}
   if(!this.ready()||typeof x.id!=='string'||!ID.test(x.id))throw Error('unauthorized frame');
   if(x.type==='checkpoint'){await this.receiveCheckpoint(x);return;}
   if(x.type==='checkpoint-receipt'){await this.receiveDurableReceipt(x);return;}
   if(x.type==='media'){
    if(durableStores.has(this))throw Error('checkpoint-only candidate');link(x.url);
    if(this.seen.has(x.id)||this.seen.size>=256)throw Error('duplicate or session limit');
    this.seen.add(x.id);
    if(this.incoming){this.write({type:'receipt',id:x.id,state:'busy'});return;}
    this.incoming={id:x.id,url:x.url};this.incomingTimer=setTimeout(()=>this.respond(x.id,false),60000);this.emit();
    this.onRequest({id:x.id,url:x.url,host:new URL(x.url).hostname});return;
   }
   if(x.type==='receipt'&&['accepted','declined','busy'].includes(x.state)&&this.outgoing?.id===x.id){
    clearTimeout(this.outgoingTimer);this.outgoing=null;this.emit();this.onReceipt({id:x.id,state:x.state});return;
   }
   throw Error('unexpected message');
  }
  sendMedia(url){
   if(durableStores.has(this))throw Error('checkpoint-only candidate');
   if(!this.ready()||this.outgoing)throw Error('not ready or busy');
   const id=newId();this.write({type:'media',id,url:link(url)});this.outgoing={id};
   this.outgoingTimer=setTimeout(()=>{this.outgoing=null;this.close();this.onReceipt({id,state:'timeout'});},65000);this.emit();return id;
  }
  respond(id,accepted){
   if(this.incoming?.id!==id||!this.ready())return false;
   clearTimeout(this.incomingTimer);this.incoming=null;try{this.write({type:'receipt',id,state:accepted?'accepted':'declined'});}catch{this.close();return false;}this.emit();return true;
  }
  close(){
   if(this.closed)return;this.closed=true;clearTimeout(this.expire);clearTimeout(this.incomingTimer);clearTimeout(this.outgoingTimer);this.incoming=null;this.outgoing=null;this.offer=null;this.answer=null;this.hash='';this.seen.clear();this.checkpointKeys.clear();this.checkpoints.clear();this.checkpointWriter='';this.checkpointPeer='';pairedVaults.delete(this);
   const binding=durableStores.get(this);if(binding){
    for(const [id,pending] of binding.receipts){clearTimeout(pending.timer);this.reportCheckpointReceipt(binding,{id,record:pending.record,status:'unconfirmed'});}
    binding.receipts.clear();durableStores.delete(this);
   }
   try{this.channel?.close();}catch{}try{this.pc.close();}catch{}this.emit();
  }
 }
 async function fromStore(store,peerId,callbacks={}){
  const {onCheckpointReceipt=()=>{},mediaKey=null,...options}=callbacks;
  if(mediaKey!==null&&(typeof mediaKey!=='string'||!ID.test(mediaKey)))throw Error('invalid checkpoint scope');
  const vault=await store.snapshotForPairedTransport(peerId,mediaKey);
  if(!vault.peers.find(p=>p.id===peerId)?.keys.length)throw Error('no authorized checkpoint keys');
  const scope=mediaKey?hex(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode('zacte-checkpoint-scope-v1:'+mediaKey)))):'';
  if(typeof onCheckpointReceipt!=='function')throw Error('invalid receipt callback');
  const peer=new Peer({...options,paired:{vault,peerId}});
  durableStores.set(peer,{store,mediaKey,scope,queue:Promise.resolve(),pending:0,receipts:new Map(),onCheckpointReceipt});
  return peer;
 }
 root.ZacteLocalConnect=Object.freeze({available,Peer,fromStore,validateMedia:link});
})(globalThis);
