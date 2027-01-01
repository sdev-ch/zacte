/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const fs=require('node:fs'),path=require('node:path');const root=path.resolve(__dirname,'..'), out=path.join(root,'public-site');require('node:child_process').execFileSync(process.execPath,[path.join(root,'scripts/downloads.cjs'),'sdev-ch/zacte'],{stdio:'inherit'});fs.rmSync(out,{recursive:true,force:true});fs.cpSync(path.join(root,'web'),out,{recursive:true});fs.renameSync(path.join(out,'index.html'),path.join(out,'player.html'));fs.cpSync(path.join(root,'site'),out,{recursive:true});fs.cpSync(path.join(root,'design'),path.join(out,'design'),{recursive:true});const downloads=path.join(out,'downloads.html');if(fs.existsSync(downloads))fs.writeFileSync(downloads,fs.readFileSync(downloads,'utf8').replaceAll('href="index.html"','href="player.html"'));fs.writeFileSync(path.join(out,'.nojekyll'),'');fs.writeFileSync(path.join(out,'build.json'),JSON.stringify({version:require('../package.json').version,commit:process.env.GITHUB_SHA||'local'})+'\n');// The general suite scopes ZAP_OUT to its test step; the final staging step must still find the exact same-run recordings.
const captureCandidates=process.env.ZAP_OUT?[process.env.ZAP_OUT]:process.env.RUNNER_TEMP?[path.join(process.env.RUNNER_TEMP,'zacte-pulse'),path.join(process.env.RUNNER_TEMP,'zacte-web')]:[];
const captureDir=captureCandidates.find(dir=>fs.existsSync(dir));
if(captureDir&&fs.existsSync(captureDir)){const dest=path.join(out,'screenshots');fs.mkdirSync(dest,{recursive:true});for(const name of fs.readdirSync(captureDir)){if(/^Zacte-Choice-(TV|Radio|Video)\.(webm|png)$/.test(name)){const media=path.join(out,'demo');fs.mkdirSync(media,{recursive:true});fs.copyFileSync(path.join(captureDir,name),path.join(media,name));}else if(/^Zacte-[A-Za-z0-9-]+\.png$/.test(name))fs.copyFileSync(path.join(captureDir,name),path.join(dest,name));}}// A final CI staging pass (without the test-step variable) must never silently omit a recording.
if(process.env.GITHUB_ACTIONS==='true'&&!process.env.ZAP_OUT&&captureDir){
 for(const label of ['TV','Radio','Video']){
  for(const ext of ['webm','png']){
   const f=path.join(out,'demo','Zacte-Choice-'+label+'.'+ext);
   if(!fs.existsSync(f)||fs.statSync(f).size===0)throw Error('Missing verified choice media: '+f);
  }
 }
}
require('./public-source-boundary.cjs').assertPublicSources(out);console.log('Pages site staged: landing at /, player at /player.html; no bundled provider sources');
