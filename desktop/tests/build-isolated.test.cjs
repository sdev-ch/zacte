/* SPDX-License-Identifier: AGPL-3.0-only */
'use strict';
const {test}=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path'),os=require('node:os');
const {createWorkspace,verifyLock}=require('../build-isolated.cjs');
test('isolated packaging copies only selected application assets and rejects parent npm links',()=>{
 const base=fs.mkdtempSync(path.join(os.tmpdir(),'zacte-pack-test-'));
 try{
  const source=path.join(base,'repo','desktop');fs.mkdirSync(path.join(source,'assets'),{recursive:true});fs.mkdirSync(path.join(source,'node_modules','zacte'),{recursive:true});
  fs.writeFileSync(path.join(source,'main.cjs'),'module.exports=1');
  fs.writeFileSync(path.join(source,'assets','icon.ico'),'fixture');
  fs.writeFileSync(path.join(source,'..','package.json'),JSON.stringify({name:'zacte'}));
  fs.writeFileSync(path.join(source,'package.json'),JSON.stringify({dependencies:{example:'1.0.0',zacte:'file:..'},build:{files:['main.cjs','package.json'],directories:{buildResources:'assets'}}}));
  const work=createWorkspace(source,base,path.join(source,'dist'));
  assert.equal(fs.readFileSync(path.join(work,'main.cjs'),'utf8'),'module.exports=1');
  assert(!fs.existsSync(path.join(work,'node_modules')));
  assert.deepEqual(JSON.parse(fs.readFileSync(path.join(work,'package.json'))).dependencies,{example:'1.0.0'});
  const original=JSON.parse(fs.readFileSync(path.join(source,'package.json')));assert.equal(original.dependencies.zacte,'file:..');
  original.dependencies.unsafe='file:../other';fs.writeFileSync(path.join(source,'package.json'),JSON.stringify(original));
  assert.throws(()=>createWorkspace(source,base,path.join(source,'dist')),/Local dependency forbidden/);
  const write=packages=>fs.writeFileSync(path.join(work,'package-lock.json'),JSON.stringify({packages}));
  write({'':{dependencies:{example:'1.0.0'}},'node_modules/example':{version:'1.0.0'}});assert(verifyLock(work));
  write({'':{dependencies:{zacte:'file:..'}},'node_modules/zacte':{link:true,resolved:'..'}});assert.throws(()=>verifyLock(work),/linked or parent/);
 }finally{fs.rmSync(base,{recursive:true,force:true});}
});
