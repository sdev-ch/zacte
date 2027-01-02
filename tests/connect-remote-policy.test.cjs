/* SPDX-License-Identifier: AGPL-3.0-only */
'use strict';
const test=require('node:test'),assert=require('node:assert/strict');
const V=require('../web/connect-vault.js'),G=require('../web/connect-remote-policy.js');
const K='a'.repeat(32),D='b'.repeat(64),P='fixture-only vault passphrase';
async function pair(){
 let a=await V.create(),b=await V.create();
 a=await V.pinPeer(a,b.identity.publicKey,await V.fingerprint(b.identity.publicKey));
 b=await V.pinPeer(b,a.identity.publicKey,await V.fingerprint(a.identity.publicKey));
 a=await V.bindMedia(a,b.identity.id,K,'c'.repeat(64));b=await V.bindMedia(b,a.identity.id,K,'d'.repeat(64));
 return [a,b];
}
function handle(state){return {publicIdentity:async()=>({id:state().identity.id}),remoteGrant:(id,k)=>V.remoteGrant(state(),id,k),verifyRemote:(x,proof)=>V.verifyRemote(state(),x,proof),signRemoteChallenge:x=>V.signRemoteChallenge(state(),x),verifyRemoteChallenge:(x,proof)=>V.verifyRemoteChallenge(state(),x,proof),signRemote:x=>V.signRemote(state(),x)};}
test('WAN denied by default; sealed grants, expiry, revocation and local independence',async()=>{
 let [a,b]=await pair();const id=a.identity.id;
 await assert.rejects(V.remoteGrant(b,id,K),/unavailable/);
 await assert.rejects(V.grantRemote(b,id,K,31*86400),/duration/);
 await assert.rejects(V.grantRemote(b,id,'f'.repeat(32),60),/not bound/);
 b=await V.grantRemote(b,id,K,3600);
 const blob=await V.seal(b,P);assert(!blob.includes(b.remoteGrants[0].id));
 b=await V.open(blob,P);assert.deepEqual(await V.remoteGrant(b,id,K),b.remoteGrants[0]);
 const expired=structuredClone(b);expired.remoteGrants[0].issuedAt=Date.now()-120000;expired.remoteGrants[0].expiresAt=Date.now()-60000;
 await assert.rejects(V.remoteGrant(expired,id,K),/unavailable/);
 b=await V.revokeRemote(b,id,K);await assert.rejects(V.remoteGrant(b,id,K),/unavailable/);
 assert(b.peers[0].keys.includes(K));
 b=await V.grantRemote(b,id,K,60);b=await V.forgetMedia(b,id,K);assert.equal(b.remoteGrants,undefined);
});
test('one-time WAN admission: proof, scope, recipient, transport and revocation',async()=>{
 let [a,b]=await pair();const id=a.identity.id;
 await assert.rejects(G.challenge(handle(()=>b),id,K,D),/unavailable/);
 b=await V.grantRemote(b,id,K,3600);
 const g=await G.challenge(handle(()=>b),id,K,D),token=g.token;
 const proof=await V.signRemote(a,token);
 await assert.rejects(V.signRemote(a,{...token,transport:'local'}));
 assert.equal(await V.verifyRemote(b,{...token,session:'e'.repeat(64)},proof),false);
 assert.equal(await V.verifyRemote(b,{...token,nonce:'f'.repeat(64)},proof),false);
 const expired={...token,expiresAt:Date.now()-1};await assert.rejects(V.signRemote(a,expired),/expired/);
 const allowed=await g.admit(proof);await allowed.assertAllowed(token);
 await assert.rejects(g.admit(proof),/unavailable/);
 for(const patch of [{transport:'local'},{operation:'play'},{key:'e'.repeat(32)},{session:'f'.repeat(64)},{receiver:a.identity.id}])await assert.rejects(allowed.assertAllowed({...token,...patch}),/denied/);
 const next=await G.challenge(handle(()=>b),id,K,D);
 await assert.rejects(next.admit(proof),/invalid remote proof/);
 await assert.rejects(next.admit(await V.signRemote(a,next.token)),/unavailable/);
 b=await V.grantRemote(b,id,K,3600);await assert.rejects(allowed.assertAllowed(token),/changed/);
 const fresh=await G.challenge(handle(()=>b),id,K,D);
 b=await V.revoke(b,id);await assert.rejects(fresh.admit(await V.signRemote(a,fresh.token)));
 assert.equal(b.remoteGrants,undefined);
});

test('mutual admission, ordered checkpoint dispatch and rejection before commit',async()=>{
 let [a,b]=await pair();const id=a.identity.id,receiver=b.identity.id;
 b=await V.grantRemote(b,id,K,3600);
 const H=handle(()=>b);H.receiveRemote=async(ctx,r)=>{b=await V.receiveRemote(b,ctx,r);return b.peers[0].records[0];};
 const g=await G.challenge(H,id,K,D);
 await assert.rejects(G.respond(handle(()=>a),g.token,'0'.repeat(128),D,receiver,K),/proof invalid/);
 await assert.rejects(G.respond(handle(()=>a),g.token,g.receiverProof,'f'.repeat(64),receiver,K),/proof invalid/);
 const proof=await G.respond(handle(()=>a),g.token,g.receiverProof,D,receiver,K);
 assert.notEqual(proof,g.receiverProof);
 const session=await g.admit(proof);
 const R=require('../web/connect-checkpoint-register.js'),r=R.write(null,{key:K,writer:id,state:'position',atMs:6000,durationMs:20000});
 assert.deepEqual(await session.receiveCheckpoint({seq:1,session:D,record:r}),r);
 await assert.rejects(session.receiveCheckpoint({seq:1,session:D,record:r}),/denied/);
 const h=await G.challenge(H,id,K,D),next=await h.admit(await G.respond(handle(()=>a),h.token,h.receiverProof,D,receiver,K));
 const changed=R.write(r,{key:K,writer:id,state:'cleared'});
 b=await V.revokeRemote(b,id,K);
 await assert.rejects(next.receiveCheckpoint({seq:1,session:D,record:changed}));
 assert.deepEqual(b.peers[0].records[0],r);
 await assert.rejects(V.receiveRemote(b,{sender:id,receiver,key:K,grant:g.token.grant,deadline:Date.now()+10000},changed));
 assert.deepEqual(b.peers[0].records[0],r);
 b=await V.grantRemote(b,id,K,3600);
 const z=await G.challenge(H,id,K,D),last=await z.admit(await G.respond(handle(()=>a),z.token,z.receiverProof,D,receiver,K));
 await assert.rejects(last.receiveCheckpoint({seq:1,session:D,record:{...changed,url:'https://example.invalid'}}),/schema/);
 assert.deepEqual(b.peers[0].records[0],r);
});
