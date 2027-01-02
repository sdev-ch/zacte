/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright 2027 AIO. Encrypted library persistence laboratory.
 * Separate IndexedDB database; no Player, network or automatic trust. */
'use strict';
(function(root){
 const ID=/^[a-f0-9]{32}$/,HEX=/^[a-f0-9]+$/,MAX=524288,ITER=310000;
 const enc=new TextEncoder(),exact=(x,k)=>!!x&&typeof x==='object'&&!Array.isArray(x)&&Object.keys(x).length===k.length&&k.every(a=>Object.hasOwn(x,a));
 const hex=b=>Array.from(new Uint8Array(b),v=>v.toString(16).padStart(2,'0')).join('');
 const bytes=s=>Uint8Array.from(s.match(/../g),v=>parseInt(v,16));
 const random=n=>hex(root.crypto.getRandomValues(new Uint8Array(n)));
 const crypto=()=>root.crypto.subtle;
 const fail=m=>{throw Error(m);};
 function config(group,ids){
  if(typeof group!=='string'||!ID.test(group)||!Array.isArray(ids)||ids.length<1||ids.length>16||new Set(ids).size!==ids.length||ids.some(x=>typeof x!=='string'||!ID.test(x)))fail('invalid group');
  return {group,ids:[...ids].sort()};
 }
 async function authority(connect,group,ids){
  const c=config(group,ids),identity=await connect.publicIdentity();
  if(!c.ids.includes(identity.id))fail('local identity not in group');
  const members=await connect.libraryMembers(c.ids),keys=new Map();
  if(members.length!==c.ids.length)fail('member mismatch');
  for(const m of members){
   if(!c.ids.includes(m.id)||keys.has(m.id)||typeof m.publicKey!=='string'||!HEX.test(m.publicKey)||m.publicKey.length%2)fail('invalid member');
   const raw=bytes(m.publicKey);
   if(hex(await crypto().digest('SHA-256',raw)).slice(0,32)!==m.id)fail('member fingerprint mismatch');
   keys.set(m.id,await crypto().importKey('spki',raw,{name:'ECDSA',namedCurve:'P-256'},false,['verify']));
  }
  return {id:identity.id,replica:await root.ZacteLibraryReplicaLab.open(group,keys)};
 }
 async function key(pass,salt){
  if(typeof pass!=='string'||pass.length<12||pass.length>1024)fail('passphrase length');
  const base=await crypto().importKey('raw',enc.encode(pass),'PBKDF2',false,['deriveKey']);
  return crypto().deriveKey({name:'PBKDF2',salt,iterations:ITER,hash:'SHA-256'},base,{name:'AES-GCM',length:256},false,['encrypt','decrypt']);
 }
 const aad=group=>enc.encode('zacte-library-storage-v1:'+group);
 async function seal(state,pass){
  const data=enc.encode(JSON.stringify(state));if(data.length>MAX)fail('library size limit');
  const salt=random(16),iv=random(12);
  const ciphertext=hex(await crypto().encrypt({name:'AES-GCM',iv:bytes(iv),additionalData:aad(state.group),tagLength:128},await key(pass,bytes(salt)),data));
  return {v:1,salt,iv,ciphertext};
 }
 async function unseal(blob,group,pass){
  if(!exact(blob,['v','salt','iv','ciphertext'])||blob.v!==1||typeof blob.salt!=='string'||!/^[a-f0-9]{32}$/.test(blob.salt)||typeof blob.iv!=='string'||!/^[a-f0-9]{24}$/.test(blob.iv)||typeof blob.ciphertext!=='string'||blob.ciphertext.length<34||blob.ciphertext.length>MAX*2+32||blob.ciphertext.length%2||!HEX.test(blob.ciphertext))fail('invalid library envelope');
  const data=await crypto().decrypt({name:'AES-GCM',iv:bytes(blob.iv),additionalData:aad(group),tagLength:128},await key(pass,bytes(blob.salt)),bytes(blob.ciphertext));
  const state=JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(data));
  if(!exact(state,['v','group','ids','records'])||state.v!==1||state.group!==group||!Array.isArray(state.records))fail('invalid library state');
  const c=config(state.group,state.ids);if(JSON.stringify(c.ids)!==JSON.stringify(state.ids))fail('invalid member order');
  return state;
 }
 function db(){
  if(!root.isSecureContext||!root.indexedDB||!root.ZacteLibraryReplicaLab)fail('secure library storage unavailable');
  return new Promise((resolve,reject)=>{
   const req=root.indexedDB.open('zacte-library-lab-v1',1);let blocked=false;
   req.onupgradeneeded=()=>req.result.createObjectStore('groups');
   req.onblocked=()=>{blocked=true;reject(Error('library database blocked'));};
   req.onerror=()=>reject(Error('library database failed'));
   req.onsuccess=()=>{if(blocked){req.result.close();return;}req.result.onversionchange=()=>req.result.close();resolve(req.result);};
  });
 }
 function read(db,group){
  return new Promise((resolve,reject)=>{
   const tx=db.transaction('groups','readonly'),req=tx.objectStore('groups').get(group);
   tx.oncomplete=()=>{const row=req.result;if(row!==undefined&&(!exact(row,['revision','blob'])||typeof row.revision!=='string'||!ID.test(row.revision))){reject(Error('invalid library row'));return;}resolve(row||null);};
   tx.onabort=tx.onerror=()=>reject(Error('library read failed'));
  });
 }
 function cas(db,group,expected,next){
  return new Promise((resolve,reject)=>{
   const tx=db.transaction('groups','readwrite'),table=tx.objectStore('groups'),req=table.get(group);let reason='library write failed';
   req.onsuccess=()=>{if((req.result?.revision??null)!==expected){reason='library changed; reopen';tx.abort();return;}table.put(next,group);};
   tx.oncomplete=()=>resolve();tx.onerror=tx.onabort=()=>reject(Error(reason));
  });
 }
 function handle(db,connect,initial,passphrase,revision){
  let state=initial,pass=passphrase,rev=revision,closed=false,stale=false,queue=Promise.resolve(),lockPromise=null;
  function op(fn){if(closed||stale)return Promise.reject(Error('library locked or stale'));const next=queue.then(async()=>{if(stale)fail('library changed; reopen');return fn();});queue=next.catch(()=>{});return next;}
  async function current(){if((await read(db,state.group))?.revision!==rev){stale=true;fail('library changed; reopen');}}
  async function checked(){await current();return authority(connect,state.group,state.ids);}
  function mutate(fn){return op(async()=>{
   const a=await checked(),records=await fn(a),candidate={...state,records},blob=await seal(candidate,pass),next=random(16);
   // Check live trust again immediately before the local CAS. Revocation and
   // library storage use different databases: this is not cross-DB atomic.
   await authority(connect,state.group,state.ids);
   try{await cas(db,state.group,rev,{revision:next,blob});}catch(e){stale=true;throw e;}
   state=candidate;rev=next;return a.replica.view(records);
  });}
  return Object.freeze({
   snapshot:()=>op(async()=>{const a=await checked(),records=await a.replica.merge([],state.records);await authority(connect,state.group,state.ids);await current();return records;}),
   view:()=>op(async()=>{const a=await checked(),view=await a.replica.view(state.records);await authority(connect,state.group,state.ids);await current();return view;}),
   write:change=>mutate(a=>a.replica.write(state.records,a.id,record=>connect.signLibraryRecord(record,state.ids),change)),
   merge:incoming=>mutate(a=>a.replica.merge(state.records,incoming)),
   lock:()=>{if(!lockPromise){closed=true;lockPromise=queue.finally(()=>{state=null;pass=null;rev=null;db.close();});}return lockPromise;}
  });
 }
 async function create(connect,group,ids,pass){
  const c=config(group,ids);await authority(connect,group,c.ids);const database=await db();
  try{const state={v:1,...c,records:[]},blob=await seal(state,pass),rev=random(16);await authority(connect,group,c.ids);await cas(database,group,null,{revision:rev,blob});return handle(database,connect,state,pass,rev);}catch(e){database.close();throw e;}
 }
 async function unlock(connect,group,pass){
  if(typeof group!=='string'||!ID.test(group))fail('invalid group');
  const database=await db();try{
   const row=await read(database,group);if(!row)fail('library missing');
   const state=await unseal(row.blob,group,pass),a=await authority(connect,group,state.ids);
   state.records=await a.replica.merge([],state.records);
   await authority(connect,group,state.ids);if((await read(database,group))?.revision!==row.revision)fail('library changed; reopen');
   return handle(database,connect,state,pass,row.revision);
  }catch(e){database.close();throw e;}
 }
 root.ZacteLibraryStoreLab=Object.freeze({create,unlock});
})(globalThis);
