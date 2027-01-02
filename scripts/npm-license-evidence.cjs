/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright 2027 AIO
 * Evidence only: never infer legal clearance from package metadata. */
'use strict';
const fs=require('node:fs'),path=require('node:path'),crypto=require('node:crypto');
const [baseArg,outArg]=process.argv.slice(2);
if(!baseArg||!outArg)throw Error('Usage: node scripts/npm-license-evidence.cjs PROJECT OUTPUT');
const base=fs.realpathSync(path.resolve(baseArg)),out=path.resolve(outArg);
function isInside(parent,child){
 const rel=path.relative(parent,child);
 return rel!==''&&rel!=='..'&&!rel.startsWith('..'+path.sep)&&!path.isAbsolute(rel);
}
const lock=JSON.parse(fs.readFileSync(path.join(base,'package-lock.json'),'utf8'));
if(!lock.packages)throw Error('Package lock v2/v3 required');
fs.mkdirSync(path.join(out,'notices'),{recursive:true});
const hash=b=>crypto.createHash('sha256').update(b).digest('hex');
const records=[];
for(const [relative,entry] of Object.entries(lock.packages)){
 if(!relative||relative==='.'||relative==='./')continue;
 // npm may include parent project metadata in a nested project's lock.
 // Record it as unresolved, never read anything beyond the audit root.
 if(relative==='..'||relative==='../'){records.push({relative,version:entry.version??null,externalProjectMetadata:true,unresolved:true});continue;}
 const dir=path.resolve(base,relative);
 if(!isInside(base,dir))throw Error('Invalid package path: '+JSON.stringify(relative));
 if(fs.existsSync(dir)&&!isInside(base,fs.realpathSync(dir))){
  // Nested npm installs may link the parent project into node_modules.
  // Never follow this link; retain explicit unresolved evidence for review.
  records.push({relative,version:entry.version??null,externalProjectLink:true,unresolved:true});
  continue;
 }
 const pkgfile=path.join(dir,'package.json');
 if(!fs.existsSync(pkgfile)){records.push({relative,version:entry.version,dev:!!entry.dev,optional:!!entry.optional,missing:true});continue;}
 const pkg=JSON.parse(fs.readFileSync(pkgfile,'utf8')),notices=[];
 for(const name of fs.readdirSync(dir).sort()){
  if(!/^(licen[cs]es?|copying|notice|copyright|authors)([._ -]|$)/i.test(name))continue;
  const f=path.join(dir,name);
  if(!fs.statSync(f).isFile())continue;
  if(!isInside(base,fs.realpathSync(f)))throw Error('Notice resolves outside project: '+relative+'/'+name);
  const bytes=fs.readFileSync(f),sha256=hash(bytes);
  fs.writeFileSync(path.join(out,'notices',sha256+'.txt'),bytes);
  notices.push({name,sha256});
 }
 records.push({relative,name:pkg.name,version:pkg.version,declaredLicense:pkg.license??null,repository:pkg.repository??null,dev:!!entry.dev,optional:!!entry.optional,integrity:entry.integrity??null,notices});
}
if(!records.length)throw Error('No package evidence');
fs.copyFileSync(path.join(base,'package-lock.json'),path.join(out,'package-lock.json'));
fs.writeFileSync(path.join(out,'npm-runtime-review.json'),JSON.stringify({revision:process.env.GITHUB_SHA??null,clearance:false,records},null,2));
console.log('Collected '+records.length+' npm package records; no legal approval inferred.');
