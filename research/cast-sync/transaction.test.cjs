/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const assert=require('node:assert/strict'),fs=require('node:fs'),os=require('node:os'),path=require('node:path');
const {openRegistry}=require('./transaction.cjs');
const dir=fs.mkdtempSync(path.join(os.tmpdir(),'zacte-registry-')),db=path.join(dir,'test.sqlite');
let n=0;const check=(x)=>{assert.ok(x,`case ${++n}`)};const id=n=>n.toString(16).padStart(32,'0'),scope=id(100),peer=id(50),row=(n,name,ref)=>({id:id(n),name,ref:'https://example.test/'+ref}),s=(rows,revision=0)=>({scope,epoch:1,revision,rows}),c=n=>({peer,request:id(n),scope,epoch:1});
const a=row(1,'News A','a'),b=row(2,'News B','b'),d=row(3,'News C','c'),e=row(4,'News D','d');let allowed=true,clock=1000,inject=false;const options={initial:s([a]),authorize:x=>allowed&&x.peer===peer,now:()=>clock,beforeCommit:()=>{if(inject)throw Error('injected write failure');}};let r=openRegistry(db,options);
try{
 let p=r.prepare(c(10),s([a,b]));check(p.ok&&p.summary.additions===1);check(r.read().rows.length===1);check(!r.decide(p.proposal,'decline').ok);check(r.read().rows.length===1);
 p=r.prepare(c(10),s([a,b]));let ack=r.decide(p.proposal,'approve');check(ack.ok&&ack.receipt.revision===1);check(r.read().rows.length===2);check(!r.decide(p.proposal,'approve').ok);
 r.close();r=openRegistry(db,options);check(r.read().rows.length===2);check(r.status(c(10),s([a,b])).replayed);check(r.prepare(c(10),s([a,b])).replayed);check(r.read().revision===1);check(r.prepare(c(10),s([d])).error==='request_reused');
 const p1=r.prepare(c(11),s([d])),p2=r.prepare(c(12),s([e]));check(r.decide(p1.proposal,'approve').ok);check(r.decide(p2.proposal,'approve').error==='stale_or_changed_preview');check(r.read().rows.length===3);
 p=r.prepare(c(13),s([e]));allowed=false;check(r.decide(p.proposal,'approve').error==='denied');check(!r.status(c(10),s([a,b])).ok);allowed=true;
 p=r.prepare(c(13),s([e]));clock+=60000;check(r.decide(p.proposal,'approve').error==='expired');check(r.read().rows.length===3);
 p=r.prepare(c(13),s([e]));inject=true;assert.throws(()=>r.decide(p.proposal,'approve'),/injected/);check(r.read().rows.length===3);check(!r.status(c(13),s([e])).ok);inject=false;
 r.close();r=openRegistry(db,options);check(r.read().rows.length===3);check(!r.status(c(13),s([e])).ok);p=r.prepare(c(13),s([e]));check(r.decide(p.proposal,'approve').ok);check(r.read().rows.length===4);
 p=r.prepare(c(14),s([a]));ack=r.decide(p.proposal,'approve');check(ack.ok&&ack.receipt.added===0&&ack.receipt.revision===3);check(r.status(c(14),s([a])).replayed);
 p=r.prepare(c(15),s([{...a,name:'Different'}]));check(p.ok&&p.conflicts.length===1);check(r.decide(p.proposal,'approve').error==='review_conflicts');check(r.read().rows[0].name==='News A');
 p=r.prepare(c(16),s([a]));r.close();r=openRegistry(db,options);check(r.decide(p.proposal,'approve').error==='unknown_proposal');check(!r.status(c(16),s([a])).ok);check(!r.prepare({...c(17),scope:id(101)},s([a])).ok);check(!r.prepare({...c(17),peer:id(99)},s([a])).ok);
 console.log(`PASS: ${n} real SQLite reference assertions (plus injected failure)`);
}finally{r.close();fs.rmSync(dir,{recursive:true,force:true});}
