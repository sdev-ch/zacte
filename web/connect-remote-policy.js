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
  let used=false,closed=false;
  async function assertGrant(){
   if(closed)throw Error('remote session closed');
   const current=await store.remoteGrant(sender,key);
   if(closed||current.id!==grant.id||Date.now()>=grant.expiresAt)throw Error('remote permission changed');
  }
  return Object.freeze({token,close:()=>{closed=true;},admit:async proof=>{
   if(used||closed||Date.now()>=expiresAt)throw Error('remote challenge unavailable');
   used=true; // consume synchronously before any await; a failed proof is terminal.
   try{
    await assertGrant();
    if(!await store.verifyRemote(token,proof))throw Error('invalid remote proof');
    await assertGrant();
    if(Date.now()>=expiresAt)throw Error('remote challenge expired');
    const deadline=Math.min(Date.now()+600000,grant.expiresAt);
    return Object.freeze({close:()=>{closed=true;},assertAllowed:async context=>{
     if(closed||Date.now()>=deadline||!context||context.transport!=='internet'||context.operation!=='checkpoint'||context.sender!==sender||context.receiver!==identity.id||context.key!==key||context.session!==session)throw Error('remote operation denied');
     await assertGrant();
     if(Date.now()>=deadline)throw Error('remote session expired');
    }});
   }catch(e){closed=true;throw e;}
  }});
 }
 const api=Object.freeze({challenge});
 if(typeof module==='object'&&module.exports)module.exports=api;else root.ZacteRemotePolicy=api;
})(globalThis);
