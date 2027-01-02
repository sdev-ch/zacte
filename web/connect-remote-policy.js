/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright 2027 AIO. Admission primitive only; no sockets or media access. */
'use strict';
(function(root){
 const ID=/^[a-f0-9]{32}$/,HASH=/^[a-f0-9]{64}$/;
 const random=()=>Array.from(root.crypto.getRandomValues(new Uint8Array(32)),b=>b.toString(16).padStart(2,'0')).join('');
 // One instance per authenticated transport handshake. The future adapter must
 // supply a fresh digest of the actual handshake, not an untrusted wire value.
 async function challenge(store,sender,key,session){
  if(typeof sender!=='string'||!ID.test(sender)||typeof key!=='string'||!ID.test(key)||typeof session!=='string'||!HASH.test(session))throw Error('invalid remote context');
  const identity=await store.publicIdentity(),grant=await store.remoteGrant(sender,key);
  const expiresAt=Math.min(Date.now()+60000,grant.expiresAt);
  const token=Object.freeze({v:1,transport:'internet',operation:'checkpoint',sender,receiver:identity.id,key,grant:grant.id,session,nonce:random(),expiresAt});
  const receiverProof=await store.signRemoteChallenge(token);
  let used=false,closed=false;
  async function assertGrant(){
   if(closed)throw Error('remote session closed');
   const current=await store.remoteGrant(sender,key);
   if(closed||current.id!==grant.id||Date.now()>=grant.expiresAt)throw Error('remote permission changed');
  }
  return Object.freeze({token,receiverProof,close:()=>{closed=true;},admit:async proof=>{
   if(used||closed||Date.now()>=expiresAt)throw Error('remote challenge unavailable');
   used=true; // consume synchronously before any await; a failed proof is terminal.
   try{
    await assertGrant();
    if(!await store.verifyRemote(token,proof))throw Error('invalid remote proof');
    await assertGrant();
    if(Date.now()>=expiresAt)throw Error('remote challenge expired');
    const deadline=Math.min(Date.now()+600000,grant.expiresAt);
    async function assertAllowed(context){
     if(closed||Date.now()>=deadline||!context||context.transport!=='internet'||context.operation!=='checkpoint'||context.sender!==sender||context.receiver!==identity.id||context.key!==key||context.session!==session)throw Error('remote operation denied');
     await assertGrant();
     if(Date.now()>=deadline)throw Error('remote session expired');
    }
    // Only an authenticated, scoped, ordered channel may call this dispatcher.
    // No URL, playback command or generic network access is accepted.
    let last=0,busy=false;
    const ctx=Object.freeze({sender,receiver:identity.id,key,grant:grant.id,deadline});
    return Object.freeze({close:()=>{closed=true;},assertAllowed,receiveCheckpoint:async frame=>{
     if(busy||closed||!frame||Object.keys(frame).length!==3||!Object.hasOwn(frame,'seq')||!Object.hasOwn(frame,'session')||!Object.hasOwn(frame,'record')||frame.session!==session||frame.seq!==last+1||frame.seq>256){closed=true;throw Error('remote frame denied');}
     busy=true;last=frame.seq;
     try{await assertAllowed(token);const committed=await store.receiveRemote(ctx,frame.record);if(closed)throw Error('remote session closed');return committed;}
     catch(e){closed=true;throw e;}finally{busy=false;}
    }});
   }catch(e){closed=true;throw e;}
  }});
 }
 // Sender verifies the receiver before returning its own session proof.
 async function respond(store,token,receiverProof,expectedSession,expectedPeer,expectedKey){
  if(token?.session!==expectedSession||token.receiver!==expectedPeer||token.key!==expectedKey||!await store.verifyRemoteChallenge(token,receiverProof))throw Error('remote receiver proof invalid');
  return store.signRemote(token);
 }
 const api=Object.freeze({challenge,respond});
 if(typeof module==='object'&&module.exports)module.exports=api;else root.ZacteRemotePolicy=api;
})(globalThis);
