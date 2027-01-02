/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright 2027 AIO. Isolated transport laboratory, not a product entrypoint. */
'use strict';
(function(root){
 const ID=/^[a-f0-9]{32}$/,MAX_SDP=65536,MAX_FRAME=4096;
 const exact=(x,keys)=>!!x&&typeof x==='object'&&!Array.isArray(x)&&Object.keys(x).length===keys.length&&keys.every(k=>Object.hasOwn(x,k));
 const hex=b=>Array.from(new Uint8Array(b),x=>x.toString(16).padStart(2,'0')).join('');
 const digest=async x=>hex(await root.crypto.subtle.digest('SHA-256',new TextEncoder().encode(JSON.stringify(x))));
 function description(x,type){
  if(!exact(x,['type','sdp'])||x.type!==type||typeof x.sdp!=='string'||x.sdp.length>MAX_SDP)throw Error('invalid description');
  const lines=x.sdp.split(/\r?\n/),media=lines.filter(l=>l.startsWith('m='));
  if(media.length!==1||!media[0].startsWith('m=application ')||!lines.some(l=>l.startsWith('a=fingerprint:sha-256 '))||lines.some(l=>l.startsWith('a=candidate:')&&!/\btyp (host|srflx|prflx)\b/.test(l)))throw Error('unsupported data-only direct path');
  return {type,sdp:x.sdp};
 }
 // No default STUN, TURN, signaling or relay. A lab operator may explicitly
 // configure one STUN endpoint. Do not allow URLs with credentials or queries.
 function config(stun){
  if(stun===null)return {iceServers:[]};
  if(typeof stun!=='string'||stun.length>256||!/^stun:[a-zA-Z0-9.-]+(?::[0-9]{1,5})?$/.test(stun))throw Error('invalid explicit STUN endpoint');
  return {iceServers:[{urls:stun}]};
 }
 async function open({store,peerId,key,role,stun=null,deliverPending=false,onState=()=>{},onReceipt=()=>{}}){
  if(!root.isSecureContext||!root.RTCPeerConnection||!ID.test(peerId)||!ID.test(key)||!['sender','receiver'].includes(role))throw Error('invalid lab context');
  const identity=await store.publicIdentity();
  if(identity.id===peerId)throw Error('same identity');
  if(typeof deliverPending!=='boolean'||(deliverPending&&role!=='sender'))throw Error('invalid delivery policy');
  // Receiver must opt in before ICE can even start. Sender must have a bound
  // key, verified again by the signed remote policy before proof.
  if(role==='receiver')await store.remoteGrant(peerId,key);
  await store.checkpoint(peerId,key);
  const pc=new RTCPeerConnection(config(stun));
  let channel=null,offer=null,answer=null,session='',phase='new',closed=false,admission=null,accepted=null,started=false,queued=0,seq=0,pending=null,queue=Promise.resolve();
  const timer=setTimeout(()=>close('session limit'),600000);
  const setupTimer=setTimeout(()=>{if(phase!=='ready')close('handshake timeout');},60000);
  function emit(){try{onState({phase,closed});}catch{}}
  function close(reason='closed'){
   if(closed)return;closed=true;phase='closed';clearTimeout(timer);clearTimeout(setupTimer);
   if(pending){clearTimeout(pending.timer);pending=null;}
   admission?.close();accepted?.close();channel?.close();pc.close();emit();
  }
  function write(x){
   const raw=JSON.stringify(x);
   if(closed||channel?.readyState!=='open'||raw.length>MAX_FRAME||channel.bufferedAmount>65536)throw Error('channel unavailable');
   channel.send(raw);
  }
  function attach(ch){
   if(channel||ch.label!=='zacte-private-lab-v1'||!ch.ordered||ch.maxRetransmits!==null||ch.maxPacketLifeTime!==null){ch.close();close();return;}
   channel=ch;ch.onopen=()=>{void begin().catch(()=>close());};ch.onclose=()=>close();ch.onerror=()=>close();
   ch.onmessage=e=>{
    if(closed||typeof e.data!=='string'||e.data.length>MAX_FRAME||++queued>8){close();return;}
    queue=queue.then(()=>handle(JSON.parse(e.data))).catch(()=>close()).finally(()=>queued--);
   };
  }
  pc.ondatachannel=e=>{if(role!=='receiver'){e.channel.close();close();return;}attach(e.channel);};
  pc.onconnectionstatechange=()=>{if(['failed','closed','disconnected'].includes(pc.connectionState))close();};
  async function gather(){
   if(pc.iceGatheringState==='complete')return;
   await new Promise((resolve,reject)=>{
    const done=()=>{if(pc.iceGatheringState==='complete'){clearTimeout(t);pc.removeEventListener('icegatheringstatechange',done);resolve();}};
    const t=setTimeout(()=>{pc.removeEventListener('icegatheringstatechange',done);reject(Error('ICE gathering timeout'));},15000);
    pc.addEventListener('icegatheringstatechange',done);done();
   });
  }
  async function bind(){
   const sender=role==='sender'?identity.id:peerId,receiver=role==='receiver'?identity.id:peerId;
   session=await digest(['zacte-private-direct-lab-v1',sender,receiver,key,offer.sdp,answer.sdp]);
   await begin();
  }
  async function begin(){
   if(closed||started||!session||channel?.readyState!=='open')return;
   started=true;phase='authenticating';emit();
   if(role==='receiver'){
    admission=await root.ZacteRemotePolicy.challenge(store,peerId,key,session);
    if(closed){admission.close();return;}
    write({type:'challenge',token:admission.token,proof:admission.receiverProof});
   }
  }
  async function handle(x){
   if(closed||!started)throw Error('handshake incomplete');
   if(role==='sender'&&phase==='authenticating'&&exact(x,['type','token','proof'])&&x.type==='challenge'){
    const proof=await root.ZacteRemotePolicy.respond(store,x.token,x.proof,session,peerId,key);
    phase='awaiting-admission';write({type:'proof',proof});return;
   }
   if(role==='receiver'&&phase==='authenticating'&&exact(x,['type','proof'])&&x.type==='proof'){
    accepted=await admission.admit(x.proof);if(closed){accepted.close();return;}
    phase='ready';clearTimeout(setupTimer);write({type:'ready',session});emit();return;
   }
   if(role==='sender'&&phase==='awaiting-admission'&&exact(x,['type','session'])&&x.type==='ready'&&x.session===session){
    phase='ready';clearTimeout(setupTimer);
    if(deliverPending)await transmit(true);
    emit();return;
   }
   if(role==='receiver'&&phase==='ready'&&exact(x,['type','seq','session','record'])&&x.type==='checkpoint'){
    const committed=await accepted.receiveCheckpoint({seq:x.seq,session:x.session,record:x.record});
    const status=JSON.stringify(committed)===JSON.stringify(x.record)?'stored':'superseded';
    write({type:'receipt',session,seq:x.seq,status});return;
   }
   if(role==='sender'&&phase==='ready'&&exact(x,['type','session','seq','status'])&&x.type==='receipt'&&x.session===session&&pending&&x.seq===pending.seq&&['stored','superseded'].includes(x.status)){
    const sent=pending;
    // A receipt refers to the exact reserved record on this authenticated
    // channel. A newer staged record must survive a delayed receipt.
    if(sent.staged&&x.status==='stored')await store.acknowledge(peerId,sent.record);
    if(closed)return;
    clearTimeout(sent.timer);pending=null;onReceipt({seq:x.seq,status:x.status});return;
   }
   throw Error('unexpected remote frame');
  }
  async function transmit(staged){
   if(role!=='sender'||phase!=='ready'||pending||seq>=256)throw Error('remote send unavailable');
   const reservation={seq:seq+1,timer:null,record:null,staged};pending=reservation;
   const record=await (staged?store.pendingCheckpoint(peerId,key):store.checkpoint(peerId,key));
   if(closed)throw Error('closed');
   if(staged&&!record){pending=null;return null;}
   if(!record||record.writer!==identity.id||record.key!==key)throw Error('no local checkpoint');
   reservation.record=record;seq=reservation.seq;
   reservation.timer=setTimeout(()=>close('receipt timeout'),15000);
   write({type:'checkpoint',session,seq,record});return record;
  }
  async function step(fn){try{return await fn();}catch(e){close();throw e;}}
  return Object.freeze({
   close,
   state:()=>({phase,closed}),
   makeOffer:()=>step(async()=>{
    if(role!=='sender'||phase!=='new')throw Error('invalid role or state');
    phase='negotiating';attach(pc.createDataChannel('zacte-private-lab-v1',{ordered:true}));
    await pc.setLocalDescription(await pc.createOffer());await gather();
    offer=description(pc.localDescription.toJSON(),'offer');return JSON.stringify(offer);
   }),
   acceptOffer:raw=>step(async()=>{
    if(role!=='receiver'||phase!=='new'||typeof raw!=='string'||raw.length>MAX_SDP*2)throw Error('invalid role or offer');
    phase='negotiating';offer=description(JSON.parse(raw),'offer');
    await pc.setRemoteDescription(offer);await pc.setLocalDescription(await pc.createAnswer());await gather();
    answer=description(pc.localDescription.toJSON(),'answer');await bind();return JSON.stringify(answer);
   }),
   acceptAnswer:raw=>step(async()=>{
    if(role!=='sender'||phase!=='negotiating'||!offer||answer||typeof raw!=='string'||raw.length>MAX_SDP*2)throw Error('invalid answer');
    answer=description(JSON.parse(raw),'answer');
    // Compute the transcript before applying remote SDP: the channel may open
    // as soon as setRemoteDescription resolves.
    await bind();await pc.setRemoteDescription(answer);await begin();
   }),
   sendStored:()=>step(()=>transmit(false)),
   sendPending:()=>step(()=>transmit(true))
  });
 }
 root.ZactePrivateTransportLab=Object.freeze({open});
})(globalThis);
