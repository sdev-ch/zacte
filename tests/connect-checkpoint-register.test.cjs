/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const test=require('node:test'),assert=require('node:assert/strict'),R=require('../web/connect-checkpoint-register.js');
const A='a'.repeat(32),B='b'.repeat(32),K='c'.repeat(32),X='d'.repeat(32);
const auth=peerId=>({peerId,sharedKeys:new Set([K])});
const position=(r,writer,atMs=6000)=>R.write(r,{key:K,writer,state:'position',atMs,durationMs:18000});
const clear=(r,writer)=>R.write(r,{key:K,writer,state:'cleared'});
test('two explicit peers converge on concurrent checkpoints without wall clock',()=>{
 const a=position(null,A),b=position(null,B,4000);
 assert.deepEqual(R.receive(a,b,auth(B)),R.receive(b,a,auth(A)));
 assert.equal(R.receive(a,b,auth(B)).atMs,4000);
});
test('clear wins concurrent update, including delayed and duplicate messages',()=>{
 const a=clear(null,A),b=position(null,B);
 assert.deepEqual(R.receive(a,b,auth(B)),a);
 assert.deepEqual(R.receive(b,a,auth(A)),a);
 assert.deepEqual(R.receive(a,a,auth(A)),a);
});
test('new intentional position after clear and no resurrection by stale record',()=>{
 const a=position(null,A),b=clear(a,B),c=position(b,A,3000);
 assert.deepEqual(R.receive(b,a,auth(A)),b);
 assert.deepEqual(R.receive(c,b,auth(B)),c);
 assert.equal(c.seq,3);
});
test('peer cannot impersonate another device or share unapproved media',()=>{
 const a=position(null,A);
 assert.throws(()=>R.receive(null,a,auth(B)),/not authorized/);
 assert.throws(()=>R.receive(null,a,{peerId:A,sharedKeys:new Set([X])}),/not authorized/);
 assert.throws(()=>R.receive(null,a,{peerId:A}),/not authorized/);
});
test('schema rejects secret-bearing or unrecognized fields and invalid values',()=>{
 const a=position(null,A);
 for(const raw of [{...a,url:'https://example.invalid/token'},{...a,title:'private'},{...a,v:2},{...a,seq:0},{...a,seq:Infinity},{...a,atMs:17999},{...a,durationMs:Infinity},{...a,writer:'invalid'},{...a,state:'cleared'}])assert.throws(()=>R.validate(raw));
 assert.deepEqual(Object.keys(a).sort(),['v','key','writer','seq','state','atMs','durationMs'].sort());
 assert(Object.isFrozen(a));
});
test('equivocation is rejected and unrelated registers do not merge',()=>{
 const a=position(null,A);
 assert.throws(()=>R.receive(a,{...a,atMs:7000},auth(A)),/equivocation/);
 assert.throws(()=>R.receive({...a,key:X},a,auth(A)),/unrelated/);
});
test('resume only on finite matching timeline; completed records have no seek',()=>{
 const a=position(null,A);
 assert.equal(R.resumeAt(a,18000),6000);
 assert.equal(R.resumeAt(a,18100),6000);
 assert.equal(R.resumeAt(a,30000),null);
 assert.equal(R.resumeAt(a,Infinity),null);
 assert.equal(R.resumeAt(clear(a,A),18000),null);
});
test('counter bound is explicit and cannot wrap',()=>{
 const a={...position(null,A),seq:2147483647};
 assert.throws(()=>position(a,A),/exhausted/);
});
