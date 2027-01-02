/* SPDX-License-Identifier: GPL-3.0-or-later */
'use strict';
const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
const root=path.resolve(__dirname,'..'),repo='sdev-ch/zacte',prefix='https://github.com/'+repo+'/releases/download/';
const sources=['README.md','site/index.html','web/downloads.html'];
const primary='https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-1bdb3760/Zacte-0.1.4-GeckoView-Browser-arm64.apk';
const tags=new Map();
for(const file of sources){
 const text=fs.readFileSync(path.join(root,file),'utf8');
 assert(!text.includes('sdev-ch/zapnoria')&&!text.includes('sdev-ch.github.io/zapnoria'),file+' has obsolete repository URL');
 assert(!/https:\/\/github\.com\/sdev-ch\/zacte\/actions\/runs\/\d+\/artifacts\//.test(text),file+' uses authenticated CI artifact as consumer link');
 // README is a project overview, not an archive download catalogue.
 // Keep the public landing canonical; legacy downloadable files remain audited.
 if(file==='README.md'){
  assert(text.includes('https://sdev-ch.github.io/zacte/#download'),file+' missing canonical download chooser');
  assert(!text.includes(primary),file+' promotes obsolete 0.1.4 APK');
 }else{
  assert(text.includes(primary),file+' missing historical public ARM64 APK');
 }
 for(const match of text.matchAll(/https:\/\/github\.com\/sdev-ch\/zacte\/releases\/download\/([^/"\s<)]+)\/([^/"\s<)]+)/g)){
  if(!tags.has(match[1]))tags.set(match[1],new Set());tags.get(match[1]).add(match[2]);
 }
}
assert(tags.size>=2);
console.log('PASS: canonical README download chooser, historical public ARM64 APK and no authenticated artifact links');
(async()=>{
 if(!process.argv.includes('--online'))return;
 for(const [tag,names] of tags){
  const headers={'Accept':'application/vnd.github+json','User-Agent':'Zacte-release-audit'};
  if(process.env.GH_TOKEN)headers.Authorization='Bearer '+process.env.GH_TOKEN;
  const response=await fetch('https://api.github.com/repos/'+repo+'/releases/tags/'+encodeURIComponent(tag),{headers,signal:AbortSignal.timeout(15000)});
  assert(response.ok,tag+' HTTP '+response.status);
  const release=await response.json();
  assert.equal(release.draft,false);
  for(const name of names){
   const a=release.assets.find(x=>x.name===name&&x.state==='uploaded'&&x.size>0&&x.browser_download_url===prefix+tag+'/'+name);
   assert(a,tag+' missing '+name);console.log('PASS public asset '+tag+'/'+name+' '+a.size+' bytes');
  }
 }
})().catch(e=>{console.error(e);process.exitCode=1});
