/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright 2027 AIO. Isolate packaging from the repository's npm tree. */
'use strict';
const fs=require('node:fs'),path=require('node:path'),os=require('node:os'),cp=require('node:child_process'),assert=require('node:assert/strict');
const inside=(base,target)=>{const r=path.relative(base,target);return r===''||(!path.isAbsolute(r)&&r!=='..'&&!r.startsWith('..'+path.sep));};
function createWorkspace(source,tempBase,output){
 const pkg=JSON.parse(fs.readFileSync(path.join(source,'package.json'),'utf8'));
 const parent=JSON.parse(fs.readFileSync(path.join(source,'..','package.json'),'utf8'));
 for(const deps of [pkg.dependencies,pkg.devDependencies]){
  if(deps&&deps[parent.name]==='file:..'&&parent.name==='zacte'){
   delete deps[parent.name];
   console.log('Removed implicit npm parent-project reference from isolated manifest');
  }
  for(const [name,v] of Object.entries(deps||{}))assert(!/^(file:|link:|workspace:|[.]{1,2}[\\/])/.test(v),'Local dependency forbidden in packaged app: '+name);
 }
 const work=fs.mkdtempSync(path.join(tempBase,'zacte-windows-'));
 try{
  assert(!inside(path.resolve(source,'..'),work),'Packaging workspace must be outside repository');
  const names=new Set([...pkg.build.files.map(x=>x.replace(/\/\*\*\/\*$/,'')),pkg.build.directories.buildResources]);
  for(const name of names){
   if(name==='package.json')continue;
   assert(name&&!name.includes('*')&&inside(source,path.resolve(source,name))&&!path.isAbsolute(name),'Invalid packaging input '+name);
   const src=path.join(source,name);
   assert(inside(source,fs.realpathSync(src)),'Packaging input escapes app: '+name);
   fs.cpSync(src,path.join(work,name),{recursive:true,dereference:false});
  }
  pkg.build.directories.output=output;
  fs.writeFileSync(path.join(work,'package.json'),JSON.stringify(pkg,null,2));
  return work;
 }catch(e){fs.rmSync(work,{recursive:true,force:true});throw e;}
}
function verifyLock(work){
 const lock=JSON.parse(fs.readFileSync(path.join(work,'package-lock.json'),'utf8'));
 assert(lock.packages,'Expected npm package inventory');
 for(const [name,entry] of Object.entries(lock.packages)){
  if(!name)continue;
  assert(name.startsWith('node_modules/')&&!entry.link&&!name.endsWith('/zacte'),'Unexpected linked or parent package: '+name);
  const location=path.resolve(work,name);
  if(fs.existsSync(location))assert(inside(work,fs.realpathSync(location)),'Package outside isolated workspace: '+name);
 }
 assert(!Object.hasOwn(lock.packages[''].dependencies||{},'zacte'),'Parent dependency present');
 return lock;
}
function run(executable,args,cwd,env=process.env){
 const r=cp.spawnSync(executable,args,{cwd,env,stdio:'inherit'});
 if(r.error)throw r.error;
 if(r.status!==0)throw Error('Build command failed: '+args.join(' '));
}
function main(){
 const source=__dirname;
 assert(process.platform==='win32','Windows EXE packaging requires Windows');
 const npm=process.env.npm_execpath;
 assert(npm&&fs.existsSync(npm),'Use npm run build:windows from desktop');
 run(process.execPath,[path.join(source,'stage.cjs')],source);
 const output=path.join(source,'dist');
 const work=createWorkspace(source,os.tmpdir(),output);
 try{
  const env={...process.env};
  for(const key of Object.keys(env))if(/^npm_config_(prefix|local_prefix|workspace|workspaces|global|ignore_scripts|package_lock)$/i.test(key)||/^npm_package_/i.test(key)||/^npm_lifecycle_/i.test(key)||['INIT_CWD','NODE_PATH'].includes(key))delete env[key];
  run(process.execPath,[npm,'install','--workspaces=false','--no-audit','--no-fund'],work,env);
  verifyLock(work);
  // Remove stale generated runtime and executables; leave unrelated files alone.
  fs.rmSync(path.join(output,'win-unpacked'),{recursive:true,force:true});
  for(const name of ['Setup','Portable'])fs.rmSync(path.join(output,'Zacte-0.1.5-Windows-x64-'+name+'.exe'),{force:true});
  const builder=path.join(work,'node_modules','electron-builder');
  const metadata=JSON.parse(fs.readFileSync(path.join(builder,'package.json'),'utf8'));
  const bin=typeof metadata.bin==='string'?metadata.bin:metadata.bin['electron-builder'];
  assert(bin&&inside(builder,path.resolve(builder,bin)),'Invalid builder CLI');
  run(process.execPath,[path.join(builder,bin),'--win','--x64','--publish','never'],work,env);
  const resources=path.join(output,'win-unpacked','resources');
  assert(fs.existsSync(path.join(resources,'app.asar')),'Missing packaged application');
  assert(!fs.existsSync(path.join(resources,'app.asar.unpacked','node_modules','zacte')),'Parent repository leaked into runtime');
  fs.copyFileSync(path.join(work,'package-lock.json'),path.join(output,'WINDOWS-PACKAGE-LOCK.json'));
  fs.copyFileSync(path.join(work,'package.json'),path.join(output,'WINDOWS-PACKAGE-MANIFEST.json'));
  console.log('PASS: isolated Windows package, no linked parent, retained build dependency inventory');
 }finally{fs.rmSync(work,{recursive:true,force:true});}
}
module.exports={createWorkspace,verifyLock};
if(require.main===module)main();
