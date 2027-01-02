/* SPDX-License-Identifier: AGPL-3.0-only */
'use strict';
const {test}=require('node:test'),assert=require('node:assert/strict'),R=require('../lab/connect-library-replica.js');
const group='a'.repeat(32),actors=['b','c','d'].map(x=>x.repeat(32)),list='1'.repeat(32),media='2'.repeat(32);
const change=(kind,item,deleted=false,label='',media='')=>({kind,item,media,deleted,label});
async function fixture(){
 const keys=await Promise.all(actors.map(()=>crypto.subtle.generateKey({name:'ECDSA',namedCurve:'P-256'},false,['sign','verify'])));
 const members=new Map(actors.map((a,i)=>[a,keys[i].publicKey]));
 return {keys,members,r:await R.open(group,members)};
}
test('three independent replicas converge after concurrent edits and repeated delivery',async()=>{
 const {keys,r}=await fixture();
 const base=await r.write([],actors[0],keys[0].privateKey,change('list',list,false,'Cinema'));
 const a=await r.write(base,actors[0],keys[0].privateKey,change('favorite',media));
 const b=await r.write(base,actors[1],keys[1].privateKey,change('member',list,false,'',media));
 const c=await r.write(base,actors[2],keys[2].privateKey,change('list',list,false,'Films'));
 const left=await r.merge(await r.merge(a,b),c),right=await r.merge(await r.merge(c,a),b);
 assert.deepEqual(left,right);assert.deepEqual(await r.merge(left,left),left);
 assert.deepEqual(await r.view(left),{lists:[{id:list,label:'Films'}],favorites:[media],members:[{list,media}]});
});
test('concurrent removal wins; stale device cannot resurrect a deleted list',async()=>{
 const {keys,r}=await fixture();
 const base=await r.write([],actors[0],keys[0].privateKey,change('list',list,false,'Cinema'));
 const membership=await r.write(base,actors[0],keys[0].privateKey,change('member',list,false,'',media));
 const remove=await r.write(membership,actors[1],keys[1].privateKey,change('list',list,true));
 const rename=await r.write(membership,actors[2],keys[2].privateKey,change('list',list,false,'Old name'));
 const merged=await r.merge(remove,rename);assert.deepEqual(await r.view(merged),{lists:[],favorites:[],members:[]});
 assert.deepEqual(await r.merge(merged,membership),merged);
 assert(merged.some(x=>x.record.deleted));
});
test('wrong group, unknown member, forged content and unexpected fields fail closed',async()=>{
 const {keys,members,r}=await fixture();
 const base=await r.write([],actors[0],keys[0].privateKey,change('list',list,false,'Cinema'));
 const x=base[0];for(const patch of [{group:'e'.repeat(32)},{actor:'f'.repeat(32)},{label:'Forged'},{url:'https://example.invalid'},{seq:0}])
  await assert.rejects(r.merge(base,[{...x,record:{...x.record,...patch}}]));
 await assert.rejects(r.write(base,actors[0],keys[1].privateKey,change('favorite',media)));
 const other=await R.open('e'.repeat(32),members);await assert.rejects(other.merge([],base),/unknown group/);
 await assert.rejects(r.merge(base,Array(513).fill(x)),/capacity/);
 assert.deepEqual(await r.view(base),{lists:[{id:list,label:'Cinema'}],favorites:[],members:[]});
});
test('same author, same logical version, different content is rejected',async()=>{
 const {keys,r}=await fixture();
 const a=await r.write([],actors[0],keys[0].privateKey,change('list',list,false,'One'));
 const b=await r.write([],actors[0],keys[0].privateKey,change('list',list,false,'Two'));
 await assert.rejects(r.merge(a,b),/equivocation/);
});
