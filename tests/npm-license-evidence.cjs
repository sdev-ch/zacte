/* SPDX-License-Identifier: AGPL-3.0-only */
'use strict';
const fs=require('node:fs'),os=require('node:os'),path=require('node:path'),assert=require('node:assert/strict'),{spawnSync}=require('node:child_process');
const tmp=fs.mkdtempSync(path.join(os.tmpdir(),'zacte-license-'));
try{
 const root=path.join(tmp,'project'),pkg=path.join(root,'node_modules','example'),out=path.join(tmp,'evidence');
 fs.mkdirSync(pkg,{recursive:true});
 fs.writeFileSync(path.join(pkg,'package.json'),JSON.stringify({name:'example',version:'1.0.0',license:'MIT'}));
 fs.writeFileSync(path.join(pkg,'LICENSE'),'Synthetic test notice');
 const lock={lockfileVersion:3,packages:{'':{},'.':{},'..':{version:'0.0.1'},'node_modules/example':{version:'1.0.0'}}};
 const file=path.join(root,'package-lock.json');
 fs.writeFileSync(file,JSON.stringify(lock));
 const run=()=>spawnSync(process.execPath,[path.resolve(__dirname,'../scripts/npm-license-evidence.cjs'),root,out],{encoding:'utf8'});
 const good=run();assert.equal(good.status,0,good.stderr);
 const report=JSON.parse(fs.readFileSync(path.join(out,'npm-runtime-review.json')));
 assert.equal(report.clearance,false);assert.equal(report.records.length,2);assert.equal(report.records.find(x=>x.relative==='..').unresolved,true);assert.equal(report.records.find(x=>x.name==='example').notices.length,1);
 const external=path.join(tmp,'outside');fs.mkdirSync(external);
 fs.writeFileSync(path.join(external,'package.json'),JSON.stringify({name:'outside',version:'1.0.0',license:'MIT'}));
 fs.symlinkSync(external,path.join(root,'node_modules','outside'),process.platform==='win32'?'junction':'dir');
 lock.packages['node_modules/outside']={link:true,resolved:'../outside'};
 fs.writeFileSync(file,JSON.stringify(lock));
 const linked=run();assert.equal(linked.status,0,linked.stderr);
 const evidence=JSON.parse(fs.readFileSync(path.join(out,'npm-runtime-review.json')));
 assert.equal(evidence.records.find(x=>x.relative==='node_modules/outside').externalProjectLink,true);
 assert.equal(evidence.records.find(x=>x.relative==='node_modules/outside').declaredLicense,undefined);
 lock.packages['../outside']={version:'1.0.0'};fs.writeFileSync(file,JSON.stringify(lock));
 const bad=run();assert.notEqual(bad.status,0);assert.match(bad.stderr,/Invalid package path/);
 console.log('PASS: evidence collection, root alias, traversal rejection, no clearance');
}finally{fs.rmSync(tmp,{recursive:true,force:true});}
