/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2027 AIO — https://aio.sdev.ch/ */
'use strict';
// Candidate storage boundary. Only sealed ciphertext and a random CAS revision
// enter IndexedDB. No Player integration, signaling, network or auto-unlock.
(function(root){
 const DB='zacte-connect-private-v1',TABLE='vault',KEY='current',ID=/^[a-f0-9]{32}$/;
 const MAX_BLOB=524800;
 const copy=x=>JSON.parse(JSON.stringify(x));
 const revision=()=>Array.from(root.crypto.getRandomValues(new Uint8Array(16)),b=>b.toString(16).padStart(2,'0')).join('');
 function requireRuntime(){
  if(!root.isSecureContext||!root.indexedDB||!root.crypto?.subtle||!root.ZacteConnectVault)throw Error('secure vault storage unavailable');
  return root.ZacteConnectVault;
 }
 function envelope(row){
  if(!row||Object.keys(row).length!==2||typeof row.revision!=='string'||!ID.test(row.revision)||typeof row.blob!=='string'||row.blob.length>MAX_BLOB)throw Error('invalid stored vault');
  return row;
 }
 function database(){
  requireRuntime();
  return new Promise((resolve,reject)=>{
   const request=root.indexedDB.open(DB,1);
   let blocked=false;
   request.onupgradeneeded=()=>{const db=request.result;if(!db.objectStoreNames.contains(TABLE))db.createObjectStore(TABLE);};
   request.onblocked=()=>{blocked=true;reject(Error('vault storage upgrade blocked'));};
   request.onerror=()=>reject(Error('vault storage unavailable'));
   request.onsuccess=()=>{const db=request.result;if(blocked){db.close();return;}db.onversionchange=()=>db.close();resolve(db);};
  });
 }
 function read(db){
  return new Promise((resolve,reject)=>{
   const tx=db.transaction(TABLE,'readonly'),request=tx.objectStore(TABLE).get(KEY);
   let row;
   request.onsuccess=()=>{row=request.result;};
   tx.oncomplete=()=>{try{resolve(row===undefined?null:envelope(row));}catch(e){reject(e);}};
   tx.onabort=tx.onerror=()=>reject(Error('vault read failed'));
  });
 }
 // Atomic compare-and-replace across tabs. Crypto is performed BEFORE starting
 // the readwrite transaction, never while an IndexedDB transaction is idle.
 function replace(db,expected,next){
  return new Promise((resolve,reject)=>{
   const tx=db.transaction(TABLE,'readwrite'),store=tx.objectStore(TABLE),request=store.get(KEY);
   let reason='vault write failed';
   request.onsuccess=()=>{
    try{
     const row=request.result,actual=row===undefined?null:envelope(row).revision;
     if(actual!==expected){reason='vault changed; lock and reopen';tx.abort();return;}
     store.put(envelope(next),KEY);
    }catch(e){reason=e.message;tx.abort();}
   };
   tx.oncomplete=()=>resolve();
   tx.onabort=tx.onerror=()=>reject(Error(reason));
  });
 }
 // All operations are queued per unlocked handle; a stale handle cannot
 // overwrite another tab's checkpoint or revocation. Fail closed on conflicts.
 function handle(db,V,initial,passphrase,rev){
  let state=initial,pass=passphrase,current=rev,closing=false,stale=false,queue=Promise.resolve(),lockPromise=null;
  function operation(fn){
   if(closing||stale)return Promise.reject(Error('vault locked or stale'));
   const run=queue.then(async()=>{if(stale)throw Error('vault changed; lock and reopen');return fn();});
   queue=run.catch(()=>{});
   return run;
  }
  async function assertCurrent(){
   const row=await read(db);
   if(!row||row.revision!==current){stale=true;throw Error('vault changed; lock and reopen');}
  }
  function mutate(method,args,result){
   return operation(async()=>{
    await assertCurrent();
    const candidate=await V[method](state,...args);
    const blob=await V.seal(candidate,pass),next=revision();
    try{await replace(db,current,{revision:next,blob});}
    catch(e){stale=true;throw e;}
    // Do not advance in-memory state if the transaction failed.
    state=candidate;current=next;
    return result?copy(result(state)):undefined;
   });
  }
  const find=(s,id)=>{const p=s.peers.find(x=>x.id===id);if(!p)throw Error('peer not paired');return p;};
  return Object.freeze({
   status:()=>operation(async()=>{await assertCurrent();return {id:state.identity.id,peers:state.peers.map(p=>({id:p.id,keys:p.keys.length}))};}),
   publicIdentity:()=>operation(async()=>{await assertCurrent();return {id:state.identity.id,publicKey:state.identity.publicKey,fingerprint:await V.fingerprint(state.identity.publicKey)};}),
   pinPeer:(key,fingerprint)=>mutate('pinPeer',[key,fingerprint]),
   renamePeer:(id,name)=>mutate('renamePeer',[id,name]),
   screenNames:()=>operation(async()=>{await assertCurrent();return copy(state.screenNames||[]);}),
   authorize:(peerId,key)=>mutate('authorize',[peerId,key]),
   bindMedia:(peerId,key,localRef)=>mutate('bindMedia',[peerId,key,localRef]),
   binding:(peerId,localRef)=>operation(async()=>{await assertCurrent();find(state,peerId);return copy(state.bindings?.find(b=>b.peerId===peerId&&b.localRef===localRef)||null);}),
   revoke:peerId=>mutate('revoke',[peerId]),
   grantRemote:(id,key,seconds)=>mutate('grantRemote',[id,key,seconds]),
   revokeRemote:(id,key)=>mutate('revokeRemote',[id,key]),
   remoteGrant:(id,key)=>operation(async()=>{await assertCurrent();const g=await V.remoteGrant(state,id,key);await assertCurrent();return copy(g);}),
   signRemote:challenge=>operation(async()=>{await assertCurrent();const proof=await V.signRemote(state,challenge);await assertCurrent();return proof;}),
   verifyRemote:(challenge,proof)=>operation(async()=>{await assertCurrent();const ok=await V.verifyRemote(state,challenge,proof);await assertCurrent();return ok;}),
   signRemoteChallenge:challenge=>operation(async()=>{await assertCurrent();const proof=await V.signRemoteChallenge(state,challenge);await assertCurrent();return proof;}),
   verifyRemoteChallenge:(challenge,proof)=>operation(async()=>{await assertCurrent();const ok=await V.verifyRemoteChallenge(state,challenge,proof);await assertCurrent();return ok;}),
   libraryMembers:ids=>operation(async()=>{await assertCurrent();const members=await V.libraryMembers(state,ids);await assertCurrent();return copy(members);}),
   signLibraryRecord:(record,ids)=>operation(async()=>{await assertCurrent();const proof=await V.signLibraryRecord(state,record,ids);await assertCurrent();return proof;}),
   signSignal:ctx=>operation(async()=>{await assertCurrent();const proof=await V.signSignal(state,ctx);await assertCurrent();return proof;}),
   verifySignal:(ctx,proof)=>operation(async()=>{await assertCurrent();const ok=await V.verifySignal(state,ctx,proof);await assertCurrent();return ok;}),
   receiveRemote:(ctx,raw)=>mutate('receiveRemote',[ctx,raw],s=>find(s,ctx.sender).records.find(r=>r.key===ctx.key)),
   forgetMedia:(peerId,key)=>mutate('forgetMedia',[peerId,key]),
   localWrite:(peerId,key,value)=>mutate('localWrite',[peerId,key,value],s=>find(s,peerId).records.find(r=>r.key===key)),
   stageMedia:(localRef,value)=>mutate('stageMedia',[localRef,value],s=>(s.bindings||[]).filter(b=>b.localRef===localRef).map(b=>({peerId:b.peerId,key:b.key}))),
   pendingCheckpoint:(peerId,key)=>operation(async()=>{await assertCurrent();const p=find(state,peerId);if(!p.keys.includes(key))throw Error('media not authorized');return copy(state.pendingKeys?.includes(key)?p.records.find(r=>r.key===key):null);}),
   acknowledge:(peerId,record)=>mutate('acknowledge',[peerId,record]),
   // Caller must verify the current session before passing a remote frame.
   receive:(peerId,raw)=>mutate('receive',[peerId,raw],s=>find(s,peerId).records.find(r=>r.key===raw.key)),
   checkpoint:(peerId,key)=>operation(async()=>{await assertCurrent();const p=find(state,peerId);if(!p.keys.includes(key))throw Error('media not authorized');return copy(p.records.find(r=>r.key===key)||null);}),
   // Explicit in-memory snapshot only for the existing paired transport. It
   // contains private key material: never log, persist or send this snapshot.
   snapshotForPairedTransport:(peerId,mediaKey=null)=>operation(async()=>{
    await assertCurrent();const p=find(state,peerId);
    if(mediaKey!==null&&!p.keys.includes(mediaKey))throw Error('media not authorized');
    const scoped=mediaKey===null?p:{...p,keys:[mediaKey],records:p.records.filter(r=>r.key===mediaKey)};
    return copy({v:state.v,identity:state.identity,peers:[scoped]});
   }),
   lock:()=>{if(!lockPromise){closing=true;lockPromise=queue.finally(()=>{state=null;pass=null;current=null;db.close();});}return lockPromise;}
  });
 }
 async function exists(){const db=await database();try{return !!await read(db);}finally{db.close();}}
 async function create(passphrase){
  const V=requireRuntime(),db=await database();
  try{
   if(await read(db))throw Error('vault already exists');
   const state=await V.create(),blob=await V.seal(state,passphrase),rev=revision();
   await replace(db,null,{revision:rev,blob});
   return handle(db,V,state,passphrase,rev);
  }catch(e){db.close();throw e;}
 }
 async function unlock(passphrase){
  const V=requireRuntime(),db=await database();
  try{
   const row=await read(db);if(!row)throw Error('vault not initialized');
   const state=await V.open(row.blob,passphrase);
   if((await read(db))?.revision!==row.revision)throw Error('vault changed; reopen');
   return handle(db,V,state,passphrase,row.revision);
  }catch(e){db.close();throw e;}
 }
 root.ZacteConnectStore=Object.freeze({exists,create,unlock});
})(globalThis);
