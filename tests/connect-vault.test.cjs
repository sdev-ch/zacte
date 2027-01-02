/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const test=require('node:test'),assert=require('node:assert/strict');
const V=require('../web/connect-vault.js'),R=require('../web/connect-checkpoint-register.js');
const K='a'.repeat(32),D='b'.repeat(64),P='test-only correct passphrase';
async function pair(){
 let a=await V.create(),b=await V.create();
 a=await V.pinPeer(a,b.identity.publicKey,await V.fingerprint(b.identity.publicKey));
 b=await V.pinPeer(b,a.identity.publicKey,await V.fingerprint(a.identity.publicKey));
 return [await V.authorize(a,b.identity.id,K),await V.authorize(b,a.identity.id,K)];
}
test('sealed state restores the same identities, permission and cleared position',async()=>{
 let [a,b]=await pair();
 a=await V.localWrite(a,b.identity.id,K,{state:'position',atMs:6000,durationMs:18000});
 b=await V.receive(b,a.identity.id,a.peers[0].records[0]);
 b=await V.localWrite(b,a.identity.id,K,{state:'cleared'});
 const blob=await V.seal(b,P),reopened=await V.open(blob,P);
 assert.deepEqual(reopened,b);
 assert(!blob.includes(b.identity.privateKey));assert(!blob.includes(a.identity.id));assert(!blob.includes(K));
 assert.equal(R.resumeAt(reopened.peers[0].records[0],18000),null);
 const stale=await V.receive(reopened,a.identity.id,a.peers[0].records[0]);
 assert.equal(stale.peers[0].records[0].state,'cleared');
 const next=await V.localWrite(stale,a.identity.id,K,{state:'position',atMs:3000,durationMs:18000});
 assert.equal(next.peers[0].records[0].seq,3);
});
test('wrong password, edited ciphertext, extra envelope field and short passphrase fail closed',async()=>{
 const a=await V.create(),blob=await V.seal(a,P);
 await assert.rejects(V.open(blob,'incorrect passphrase'));
 const x=JSON.parse(blob);x.ciphertext=(x.ciphertext[0]==='0'?'1':'0')+x.ciphertext.slice(1);
 await assert.rejects(V.open(JSON.stringify(x),P));
 await assert.rejects(V.open(JSON.stringify({...JSON.parse(blob),extra:true}),P));
 await assert.rejects(V.seal(a,'short'));
 assert.notEqual(await V.seal(a,P),blob);
});
test('fresh transcript proof binds signer, recipient and role across reopen',async()=>{
 let [a,b]=await pair();a=await V.open(await V.seal(a,P),P);
 const proof=await V.prove(a,b.identity.id,D,'offer');
 assert.equal(await V.verify(b,a.identity.id,D,'offer',proof),true);
 assert.equal(await V.verify(b,a.identity.id,'c'.repeat(64),'offer',proof),false);
 assert.equal(await V.verify(b,a.identity.id,D,'answer',proof),false);
 await assert.rejects(V.verify(a,b.identity.id,D,'offer',proof).then(ok=>{if(!ok)throw Error('reflection rejected');}));
 b=await V.revoke(b,a.identity.id);
 await assert.rejects(V.verify(b,a.identity.id,D,'offer',proof),/not paired/);
});
test('unconfirmed key, replacement private key and unauthorized source cannot enter state',async()=>{
 const a=await V.create(),b=await V.create();
 await assert.rejects(V.pinPeer(a,b.identity.publicKey,'0'.repeat(64)),/unconfirmed/);
 await assert.rejects(V.seal({...a,identity:{...a.identity,privateKey:b.identity.privateKey}},P));
 await assert.rejects(V.authorize(a,b.identity.id,K),/not paired/);
 await assert.rejects(V.seal({...a,url:'https://example.invalid/secret'},P));
});
test('revocation and media removal survive reopen and reject delayed frames',async()=>{
 let [a,b]=await pair();a=await V.localWrite(a,b.identity.id,K,{state:'position',atMs:5000,durationMs:18000});
 const event=a.peers[0].records[0];b=await V.receive(b,a.identity.id,event);
 b=await V.forgetMedia(b,a.identity.id,K);b=await V.open(await V.seal(b,P),P);
 assert.equal(b.peers[0].records.length,0);
 await assert.rejects(V.receive(b,a.identity.id,event),/not authorized/);
 b=await V.revoke(b,a.identity.id);assert.equal(b.peers.length,0);
 await assert.rejects(V.receive(b,a.identity.id,event),/not paired/);
});
test('durable receive rejects jumps, impersonation and extra data',async()=>{
 const [a,b]=await pair();
 const record=R.write(null,{key:K,writer:a.identity.id,state:'position',atMs:3000,durationMs:18000});
 await assert.rejects(V.receive(b,a.identity.id,{...record,seq:9999}),/jump/);
 await assert.rejects(V.receive(b,a.identity.id,{...record,writer:b.identity.id}),/not authorized/);
 await assert.rejects(V.receive(b,a.identity.id,{...record,title:'private'}));
});

test('sealed local bindings survive reopen, reject ambiguous reassignment and follow revocation',async()=>{
 let [a,b]=await pair();const id=b.identity.id,ref='d'.repeat(64),other='e'.repeat(64),key2='f'.repeat(32);
 a=await V.bindMedia(a,id,K,ref);const blob=await V.seal(a,P);assert(!blob.includes(ref));a=await V.open(blob,P);
 assert.deepEqual(a.bindings,[{peerId:id,key:K,localRef:ref}]);
 assert.deepEqual(await V.bindMedia(a,id,K,ref),a);
 await assert.rejects(V.bindMedia(a,id,key2,ref),/conflict/);
 await assert.rejects(V.bindMedia(a,id,K,other),/conflict/);
 await assert.rejects(V.seal({...a,bindings:[...a.bindings,...a.bindings]},P));
 a=await V.forgetMedia(a,id,K);assert.equal(a.bindings,undefined);
 a=await V.bindMedia(a,id,key2,other);a=await V.revoke(a,id);assert.equal(a.bindings,undefined);
});

test('retired keys cannot resurrect old records after forget, revoke, repin or reopen',async()=>{
 let [a,b]=await pair();const id=b.identity.id,newKey='c'.repeat(32);
 a=await V.forgetMedia(a,id,K);a=await V.open(await V.seal(a,P),P);
 await assert.rejects(V.authorize(a,id,K),/retired/);
 a=await V.authorize(a,id,newKey);a=await V.revoke(a,id);
 a=await V.open(await V.seal(a,P),P);
 a=await V.pinPeer(a,b.identity.publicKey,await V.fingerprint(b.identity.publicKey));
 for(const k of [K,newKey])await assert.rejects(V.authorize(a,id,k),/retired/);
 assert.deepEqual(a.retiredKeys,[K,newKey]);
 await assert.rejects(V.seal({...a,retiredKeys:[K,K]},P));
 const full=Array.from({length:1024},(_,i)=>i.toString(16).padStart(32,'0'));
 const bounded=await V.open(await V.seal({...a,retiredKeys:full},P),P);
 await assert.rejects(V.authorize(bounded,id,'f'.repeat(32)),/limit/);
});

test('three-screen fan-out is sealed, pairwise, and old receipts cannot clear newer queued positions',async()=>{
 let [a,b]=await pair();const c=await V.create(),id=b.identity.id,cid=c.identity.id,ref='d'.repeat(64),second='e'.repeat(32);
 a=await V.pinPeer(a,c.identity.publicKey,await V.fingerprint(c.identity.publicKey));
 a=await V.bindMedia(a,id,K,ref);a=await V.bindMedia(a,cid,second,ref);
 a=await V.stageMedia(a,ref,{state:'position',atMs:7000,durationMs:20000});
 const old=a.peers[0].records[0];assert.deepEqual(a.pendingKeys,[K,second]);
 a=await V.open(await V.seal(a,P),P);assert.deepEqual(a.pendingKeys,[K,second]);
 assert.equal(a.peers[1].records[0].key,second);assert.equal(a.peers[1].records[0].atMs,7000);
 a=await V.stageMedia(a,ref,{state:'position',atMs:8000,durationMs:20000});
 a=await V.acknowledge(a,id,old);assert.deepEqual(a.pendingKeys,[K,second]);
 a=await V.acknowledge(a,id,a.peers[0].records[0]);assert.deepEqual(a.pendingKeys,[second]);
 await assert.rejects(V.acknowledge(a,id,a.peers[1].records[0]),/not authorized/);
 a=await V.revoke(a,cid);assert.equal(a.pendingKeys,undefined);
 await assert.rejects(V.stageMedia(a,'f'.repeat(64),{state:'cleared'}),/no associated/);
});

test('local screen names survive sealing and are removed on revoke',async()=>{
 let [a,b]=await pair();const id=b.identity.id;
 a=await V.renamePeer(a,id,'Salon');a=await V.open(await V.seal(a,P),P);
 assert.deepEqual(a.screenNames,[{peerId:id,name:'Salon'}]);
 await assert.rejects(V.renamePeer(a,id,'x'.repeat(49)),/invalid/);
 await assert.rejects(V.renamePeer(a,id,'bad\\nname'),/invalid/);
 a=await V.renamePeer(a,id,'TV');assert.deepEqual(a.screenNames,[{peerId:id,name:'TV'}]);
 a=await V.revoke(a,id);assert.equal(a.screenNames,undefined);
});
