/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Local reference backend: Node 22+ SQLite, synthetic single-list inputs only.
// Trusted receiver adapter owns authorization and TV approval. Not a network API.
const {DatabaseSync}=require('node:sqlite');
const {createHash,randomBytes}=require('node:crypto');
const {openSync,closeSync}=require('node:fs');
const {validate,preview,approve,fingerprint}=require('./approved-import.cjs');
const id=x=>typeof x==='string'&&/^[a-f0-9]{32}$/.test(x);
const hash=x=>createHash('sha256').update(x).digest('hex');
function openRegistry(path,{initial,authorize,now=Date.now,beforeCommit=()=>{}}){
 if(typeof authorize!=='function')throw Error('authorization adapter required');
 try{closeSync(openSync(path,'wx',0o600));}catch(e){if(e.code!=='EEXIST')throw e;}
 const db=new DatabaseSync(path);const staged=new Map();
 db.exec('PRAGMA busy_timeout=3000; PRAGMA journal_mode=WAL; PRAGMA synchronous=FULL; CREATE TABLE IF NOT EXISTS registry (singleton INTEGER PRIMARY KEY CHECK(singleton=1), value TEXT NOT NULL); CREATE TABLE IF NOT EXISTS receipts (request TEXT PRIMARY KEY, binding TEXT NOT NULL, value TEXT NOT NULL);');
 const read=()=>JSON.parse(db.prepare('SELECT value FROM registry WHERE singleton=1').get().value);
 const fail=error=>({ok:false,error});
 function txn(fn){db.exec('BEGIN IMMEDIATE');try{const result=fn();db.exec('COMMIT');return result;}catch(e){try{db.exec('ROLLBACK');}catch{}throw e;}}
 try{txn(()=>{const row=db.prepare('SELECT value FROM registry WHERE singleton=1').get();if(!row){if(!validate(initial))throw Error('invalid initial state');db.prepare('INSERT INTO registry VALUES(1,?)').run(JSON.stringify(initial));}else if(!validate(JSON.parse(row.value)))throw Error('invalid stored state');});}catch(e){db.close();throw e;}
 function context(c,s){return c&&id(c.peer)&&id(c.request)&&id(c.scope)&&Number.isSafeInteger(c.epoch)&&c.scope===s.scope&&c.epoch===s.epoch&&authorize(c)===true;}
 const binding=(c,incoming)=>hash(JSON.stringify([c.peer,c.request,c.scope,c.epoch,fingerprint(incoming)]));
 function receipt(c,b){const r=db.prepare('SELECT binding,value FROM receipts WHERE request=?').get(c.request);if(!r)return null;return r.binding===b?{ok:true,replayed:true,receipt:JSON.parse(r.value)}:fail('request_reused');}
 function prepare(c,incoming){const s=read();if(!context(c,s)||!validate(incoming))return fail('denied_or_invalid');const b=binding(c,incoming),old=receipt(c,b);if(old)return old;const p=preview(s,incoming);if(!p.ok)return p;const t=now();if(!Number.isSafeInteger(t)||t<0||t>Number.MAX_SAFE_INTEGER-60000)return fail('clock');for(const [k,v] of staged)if(t>=v.expires||t<v.created)staged.delete(k);if(staged.size>=32)return fail('staging_limit');const proposal=randomBytes(16).toString('hex');staged.set(proposal,{c:{...c},incoming:JSON.parse(JSON.stringify(incoming)),p,b,created:t,expires:t+60000});return {ok:true,proposal,summary:{...p.summary},conflicts:p.conflicts.map(x=>({...x})),expires:t+60000};}
 // Only the trusted receiver UI may call decide. No remote approval flag.
 function decide(proposal,decision){const v=staged.get(proposal);if(!v)return fail('unknown_proposal');staged.delete(proposal);if(decision!=='approve')return fail('not_approved');const t=now();if(!Number.isSafeInteger(t)||t<v.created||t>=v.expires)return fail('expired');return txn(()=>{const s=read();if(!context(v.c,s))return fail('denied');const old=receipt(v.c,v.b);if(old)return old;const result=approve(s,v.incoming,v.p,'approve');if(!result.ok)return fail(result.error);if(db.prepare('SELECT count(*) AS n FROM receipts').get().n>=4096)return fail('receipt_limit');const ack={peer:v.c.peer,request:v.c.request,scope:s.scope,epoch:s.epoch,revision:result.state.revision,added:v.p.summary.additions,duplicates:v.p.summary.duplicates,committedAtMs:t};if(result.changed)db.prepare('UPDATE registry SET value=? WHERE singleton=1').run(JSON.stringify(result.state));db.prepare('INSERT INTO receipts VALUES(?,?,?)').run(v.c.request,v.b,JSON.stringify(ack));beforeCommit();return {ok:true,replayed:false,receipt:ack};});}
 function status(c,incoming){const s=read();if(!context(c,s)||!validate(incoming))return fail('denied_or_invalid');return receipt(c,binding(c,incoming))||fail('unknown_request');}
 return {prepare,decide,status,read,close:()=>{staged.clear();db.close();}};
}
module.exports={openRegistry};
