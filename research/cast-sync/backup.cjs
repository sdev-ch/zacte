/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Synthetic reference only. No production data, provider, or automatic restore.
const {randomBytes,hkdfSync,createCipheriv,createDecipheriv}=require('node:crypto');
const MAGIC=Buffer.from('ZACTEB01'), MAX=2*1024*1024, HEADER=52;
const id=x=>typeof x==='string'&&/^[a-f0-9]{32}$/.test(x);
const fields=(x,k)=>x!==null&&typeof x==='object'&&!Array.isArray(x)&&Object.keys(x).sort().join(',')===k;
function valid(s){
 if(!fields(s,'epoch,revision,rows,scope')||!id(s.scope)||!Number.isSafeInteger(s.epoch)||s.epoch<1||!Number.isSafeInteger(s.revision)||s.revision<0||!Array.isArray(s.rows)||s.rows.length>200)return false;
 const ids=new Set(),refs=new Set();
 for(const r of s.rows){if(!fields(r,'id,name,ref')||!id(r.id)||typeof r.name!=='string'||r.name.trim()!==r.name||!r.name||Array.from(r.name).length>100||/[\x00-\x1f\x7f\u202a-\u202e\u2066-\u2069]/u.test(r.name)||typeof r.ref!=='string'||!/^https:\/\/example\.test\/[a-zA-Z0-9_.\/-]{1,128}$/.test(r.ref)||ids.has(r.id)||refs.has(r.ref))return false;ids.add(r.id);refs.add(r.ref);}
 return true;
}
function key(secret,salt){if(!Buffer.isBuffer(secret)||secret.length!==32)throw Error('invalid recovery key');return Buffer.from(hkdfSync('sha256',secret,salt,Buffer.from('Zacte synthetic backup v1'),32));}
function createRecoveryKey(){return randomBytes(32);}
function seal(state,secret){
 if(!valid(state))throw Error('invalid snapshot');
 const salt=randomBytes(32),iv=randomBytes(12),header=Buffer.concat([MAGIC,salt,iv]),k=key(secret,salt);
 try{const payload=Buffer.from(JSON.stringify(state),'utf8');if(payload.length>MAX)throw Error('size');const cipher=createCipheriv('aes-256-gcm',k,iv);cipher.setAAD(header);return Buffer.concat([header,cipher.update(payload),cipher.final(),cipher.getAuthTag()]);}finally{k.fill(0);}
}
function open(archive,secret){
 if(!Buffer.isBuffer(archive)||archive.length<=HEADER+16||archive.length>HEADER+MAX+16||!archive.subarray(0,8).equals(MAGIC))throw Error('invalid archive');
 const header=archive.subarray(0,HEADER),iv=header.subarray(40),k=key(secret,header.subarray(8,40));
 try{const d=createDecipheriv('aes-256-gcm',k,iv);d.setAAD(header);d.setAuthTag(archive.subarray(-16));const plain=Buffer.concat([d.update(archive.subarray(HEADER,-16)),d.final()]);const text=new TextDecoder('utf-8',{fatal:true}).decode(plain),state=JSON.parse(text);if(!valid(state)||JSON.stringify(state)!==text)throw Error('invalid snapshot');return state;}catch{throw Error('incorrect key or damaged archive');}finally{k.fill(0);}
}
module.exports={createRecoveryKey,seal,open};
