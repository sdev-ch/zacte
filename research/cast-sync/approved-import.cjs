/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Isolated synthetic additive preview and receipt binding. Trusted receiver inputs only.
// Not an authorization layer, signature, CRDT, network, storage or production URI policy.
function validate(s){
 const id=x=>typeof x==="string"&&/^[a-f0-9]{32}$/.test(x);
 const label=x=>typeof x==="string"&&x.trim()===x&&Array.from(x).length>0&&Array.from(x).length<=100&&!/[\u0000-\u001f\u007f\u202a-\u202e\u2066-\u2069]/u.test(x);
 if(!s||!id(s.scope)||!Number.isSafeInteger(s.epoch)||s.epoch<1||!Number.isSafeInteger(s.revision)||s.revision<0||!Array.isArray(s.rows)||s.rows.length>200)return false;
 const ids=new Set();
 for(const r of s.rows){if(!r||Object.keys(r).sort().join(",")!=="id,name,ref"||!id(r.id)||!label(r.name)||typeof r.ref!=="string"||!/^https:\/\/example\.test\/[a-zA-Z0-9_.\/-]{1,128}$/.test(r.ref)||ids.has(r.id))return false;ids.add(r.id);}
 return true;
}
function fingerprint(s){return JSON.stringify([s.scope,s.epoch,s.revision,s.rows.map(r=>[r.id,r.name,r.ref])]);}
function preview(local,incoming){
 if(!validate(local)||!validate(incoming)||local.scope!==incoming.scope||local.epoch!==incoming.epoch)return {ok:false,error:"invalid_scope_or_snapshot"};
 const rows=local.rows.map(r=>({...r})),conflicts=[],duplicates=[],additions=[];
 const byId=new Map(rows.map(r=>[r.id,r])),byRef=new Map();
 for(const r of rows){if(byRef.has(r.ref))return {ok:false,error:"existing_duplicate_requires_review"};byRef.set(r.ref,r);}
 for(const r of incoming.rows){
  const same=byId.get(r.id),match=byRef.get(r.ref);
  if(same){if(same.ref===r.ref&&same.name===r.name)duplicates.push(r.id);else conflicts.push({incomingId:r.id,localId:same.id,reason:"changed_item"});continue;}
  if(match){if(match.name===r.name)duplicates.push(r.id);else conflicts.push({incomingId:r.id,localId:match.id,reason:"same_reference_different_name"});continue;}
  const n={...r};rows.push(n);additions.push(n.id);byId.set(n.id,n);byRef.set(n.ref,n);
  if(rows.length>200)return {ok:false,error:"limit"};
 }
 return {ok:true,base:fingerprint(local),incoming:fingerprint(incoming),summary:{local:local.rows.length,incoming:incoming.rows.length,additions:additions.length,duplicates:duplicates.length,conflicts:conflicts.length,result:rows.length},additions,duplicates,conflicts,rows};
}
function approve(local,incoming,approvedPreview,decision){
 if(decision!=="approve")return {ok:false,error:"not_approved",state:local};
 const p=preview(local,incoming);
 if(!p.ok||!approvedPreview||JSON.stringify(p)!==JSON.stringify(approvedPreview))return {ok:false,error:"stale_or_changed_preview",state:local};
 if(p.conflicts.length)return {ok:false,error:"review_conflicts",state:local};
 if(!p.additions.length)return {ok:true,changed:false,state:local};
 if(local.revision===Number.MAX_SAFE_INTEGER)return {ok:false,error:"revision_limit",state:local};
 return {ok:true,changed:true,state:{scope:local.scope,epoch:local.epoch,revision:local.revision+1,rows:p.rows}};
}
function verifiedStatus(prior,receipt,expected){
 const id=x=>typeof x==="string"&&/^[a-f0-9]{32}$/.test(x);
 if(!receipt||!expected||receipt.durable!==true||receipt.authenticated!==true||!id(expected.peer)||!id(expected.scope)||!id(expected.request)||!Number.isSafeInteger(expected.epoch)||expected.epoch<1||!Number.isSafeInteger(expected.revision)||expected.revision<0||!Number.isSafeInteger(receipt.completedAtMs)||receipt.completedAtMs<0||receipt.peer!==expected.peer||receipt.scope!==expected.scope||receipt.request!==expected.request||receipt.epoch!==expected.epoch||receipt.revision!==expected.revision)return {ok:false,status:prior};
 if(prior&&(prior.peer!==expected.peer||prior.scope!==expected.scope||prior.epoch!==expected.epoch||receipt.revision<prior.revision||receipt.completedAtMs<prior.lastVerifiedAtMs))return {ok:false,status:prior};
 if(prior?.request===receipt.request)return {ok:true,changed:false,status:prior};
 return {ok:true,changed:true,status:{lastVerifiedAtMs:receipt.completedAtMs,revision:receipt.revision,peer:receipt.peer,scope:receipt.scope,epoch:receipt.epoch,request:receipt.request}};
}
module.exports={validate,fingerprint,preview,approve,verifiedStatus};
