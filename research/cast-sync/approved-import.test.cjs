/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const {validate,fingerprint,preview,approve,verifiedStatus}=require('./approved-import.cjs');
function runTests(validate,fingerprint,preview,approve,verifiedStatus){
 let n=0;const check=x=>{if(!x)throw Error("case "+(n+1));n++};const id=n=>n.toString(16).padStart(32,"0"),row=(n,name,ref)=>({id:id(n),name,ref:"https://example.test/"+ref}),state=(rows,revision=1,epoch=1,scope=id(100))=>({scope,epoch,revision,rows});
 const a=row(1,"News A","a"),b=row(2,"News B","b"),c=row(3,"News C","c"),local=state([a,b]),remote=state([a,c]),p=preview(local,remote);
 check(p.ok&&p.summary.additions===1&&p.summary.duplicates===1&&p.summary.result===3);
 check(local.rows.length===2&&remote.rows.length===2);
 check(!approve(local,remote,p,"decline").ok);
 check(!approve(local,remote,p,"pending").ok);
 const accepted=approve(local,remote,p,"approve");check(accepted.ok&&accepted.changed&&accepted.state.rows.map(r=>r.name).join()==="News A,News B,News C");
 check(accepted.state.revision===2);
 const repeat=preview(accepted.state,remote);check(repeat.summary.additions===0&&repeat.summary.duplicates===2);
 check(approve(accepted.state,remote,repeat,"approve").changed===false);
 check(!approve(accepted.state,remote,p,"approve").ok);
 check(!approve(local,state([a,row(4,"Different","d")]),p,"approve").ok);
 const sameRef=preview(local,state([row(9,"News A","a")]));check(sameRef.summary.duplicates===1&&sameRef.summary.additions===0);
 const diffName=preview(local,state([row(9,"Other name","a")]));check(diffName.summary.conflicts===1&&!approve(local,state([row(9,"Other name","a")]),diffName,"approve").ok);
 check(preview(local,state([{...a,name:"Edited"}])).summary.conflicts===1);
 check(!preview(local,state([c],1,2)).ok);
 check(!preview(local,state([c],1,1,id(101))).ok);
 check(!preview(local,state([{...c,ref:"https://example.test/c?token=x"}])).ok);
 check(!preview(local,state([c,c])).ok);
 check(!preview(state([a,row(9,"News A","a")]),remote).ok);
 check(preview(local,state([row(5,"Same title","different"),row(6,"Same title","other")])).summary.additions===2);
 check(!preview(local,state([{...c,id:[c.id]}])).ok);
 const expected={peer:id(50),scope:id(100),epoch:1,revision:2,request:id(60)};
 const prior={lastVerifiedAtMs:1000,revision:1,peer:id(50),scope:id(100),epoch:1,request:id(59)};
 const receipt={...expected,durable:true,authenticated:true,completedAtMs:2000};
 check(verifiedStatus(prior,receipt,expected).status.lastVerifiedAtMs===2000);
 for(const bad of [{durable:false},{authenticated:false},{revision:0},{peer:[id(50)]},{completedAtMs:NaN},{scope:id(101)},{epoch:2},{request:id(61)},{completedAtMs:500}])check(verifiedStatus(prior,{...receipt,...bad},expected).status===prior);
 const done=verifiedStatus(prior,receipt,expected).status;check(verifiedStatus(done,{...receipt,completedAtMs:3000},expected).status===done);
 check(!approve(local,remote,{...p,summary:{...p.summary,additions:0}},"approve").ok);
 check(approve(local,remote,p,"approve").state.rows[0]!==local.rows[0]);
 return n;
}
console.log('PASS: '+runTests(validate,fingerprint,preview,approve,verifiedStatus)+' isolated checks');
