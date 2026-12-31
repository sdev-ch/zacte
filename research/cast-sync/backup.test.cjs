/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const assert=require('node:assert/strict'),fs=require('node:fs'),os=require('node:os'),path=require('node:path');
const {createRecoveryKey,seal,open}=require('./backup.cjs');
const id=n=>n.toString(16).padStart(32,'0');
const sample={scope:id(10),epoch:1,revision:7,rows:[{id:id(1),name:'Private news',ref:'https://example.test/a'},{id:id(2),name:'Music',ref:'https://example.test/b'}]};
let n=0;const check=(condition)=>{assert.ok(condition);n++;},reject=(fn)=>{assert.throws(fn);n++;};
const k=createRecoveryKey(),a=seal(sample,k),b=seal(sample,k);
check(k.length===32);check(!k.equals(createRecoveryKey()));check(!a.equals(b));check(JSON.stringify(open(a,k))===JSON.stringify(sample));check(JSON.stringify(open(b,k))===JSON.stringify(sample));check(!a.includes(Buffer.from('Private news')));check(!a.includes(Buffer.from('example.test')));check(!a.includes(k));
reject(()=>open(a,createRecoveryKey()));reject(()=>seal(sample,Buffer.alloc(31)));reject(()=>open(a,'key'));reject(()=>open(a.subarray(0,-1),k));reject(()=>open(Buffer.alloc(3*1024*1024),k));
for(const at of [0,8,40,52,a.length-1]){const altered=Buffer.from(a);altered[at]^=1;reject(()=>open(altered,k));}
for(const invalid of [{...sample,credentials:'secret'},{...sample,scope:[sample.scope]},{...sample,revision:-1},{...sample,rows:[{...sample.rows[0],ref:'https://example.test/a?token=secret'}]},{...sample,rows:[{...sample.rows[0],password:'secret'}]},{...sample,rows:[sample.rows[0],sample.rows[0]]},{...sample,rows:[sample.rows[0],{...sample.rows[0],id:id(3)}]}])reject(()=>seal(invalid,k));
const dir=fs.mkdtempSync(path.join(os.tmpdir(),'zacte-backup-'));try{const file=path.join(dir,'backup.zacte');fs.writeFileSync(file,a,{flag:'wx',mode:0o600,flush:true});check(JSON.stringify(open(fs.readFileSync(file),k))===JSON.stringify(sample));reject(()=>fs.writeFileSync(file,b,{flag:'wx'}));check(fs.readFileSync(file).equals(a));}finally{fs.rmSync(dir,{recursive:true,force:true});}
k.fill(0);console.log(`PASS: ${n} synthetic backup assertions`);
