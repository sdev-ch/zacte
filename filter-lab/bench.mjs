/* SPDX-License-Identifier: GPL-3.0-or-later */
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import {performance} from 'node:perf_hooks';
import assert from 'node:assert/strict';
import {compile,restore,decide,NETWORK_ONLY} from './adapter.mjs';
const root=process.argv[2];
if(!root)throw Error('snapshot directory required');
const manifest=JSON.parse(fs.readFileSync(path.join(root,'manifest.json'),'utf8'));
assert.equal(manifest.schema,1);
const core=['easylist','easyprivacy','liste-fr'];
const profiles=[['core-full',core,{}],['core-network',core,NETWORK_ONLY],['annoyances-network',[...core,'fanboy-annoyances'],NETWORK_ONLY]];
const requests=[
 ['https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js','script'],
 ['https://securepubads.g.doubleclick.net/tag/js/gpt.js','script'],
 ['https://www.google-analytics.com/g/collect','xmlhttprequest'],
 ['https://www.psychologies.com/article','main_frame'],
 ['https://video.fixture.example/watch?token=fixture','media'],
 ['https://video.fixture.example/manifest','xmlhttprequest'],
 ['https://publisher.fixture.example/article.css','stylesheet']
].map(([url,type])=>({url,type,documentUrl:'https://www.psychologies.com/article'}));
const report=[];
for(const [profile,ids,options] of profiles){
 let texts=ids.map(id=>{
  const row=manifest.lists.find(x=>x.id===id);assert(row);
  const data=fs.readFileSync(path.join(root,row.file));
  assert.equal(data.length,row.bytes);assert.equal(crypto.createHash('sha256').update(data).digest('hex'),row.sha256);
  return data.toString('utf8');
 });
 global.gc?.();
 const before=process.memoryUsage().heapUsed,begin=performance.now();
 let engine=compile(texts.join('\n'),options);const parseMs=performance.now()-begin;
 const heapAfterParse=process.memoryUsage().heapUsed;
 const bytes=engine.serialize();
 engine=null;texts=null;global.gc?.();
 const restoreBaseline=process.memoryUsage(),start=performance.now(),loaded=restore(bytes),restoreMs=performance.now()-start;
 global.gc?.();const afterRestore=process.memoryUsage();
 if(profile==='core-network'){fs.mkdirSync('dist',{recursive:true});fs.writeFileSync('dist/network-core.bin',bytes);fs.writeFileSync('dist/network-core.json',JSON.stringify({schema:1,engine:'@ghostery/adblocker@2.20.3',source:'c5868fb0ccabd6fe225c457dd45be937597b3e8b',sha256:crypto.createHash('sha256').update(bytes).digest('hex'),bytes:bytes.length,ids},null,2)+'\n');}
 const cases=requests.map(r=>({type:r.type,host:new URL(r.url).hostname,blocked:decide(loaded,r).cancel}));
 assert.equal(cases[3].blocked,false);assert.equal(cases[4].blocked,false);assert.equal(cases[5].blocked,false);
 const rounds=20000,latencies=[];
 for(let i=0;i<rounds;i++){const r=requests[i%requests.length],t=performance.now();decide(loaded,r);latencies.push(performance.now()-t);}
 latencies.sort((a,b)=>a-b);
 report.push({profile,ids,parseMs,restoreMs,serializedBytes:bytes.length,parseHeapDeltaBytes:heapAfterParse-before,restoreHeapDeltaBytes:afterRestore.heapUsed-restoreBaseline.heapUsed,restoreExternalDeltaBytes:afterRestore.external-restoreBaseline.external,p50Ms:latencies[Math.floor(rounds*.5)],p95Ms:latencies[Math.floor(rounds*.95)],p99Ms:latencies[Math.floor(rounds*.99)],requests:rounds,cases});
}
assert.deepEqual(report[0].cases,report[1].cases,'network-only profile must preserve controlled core decisions');
fs.mkdirSync('dist',{recursive:true});fs.writeFileSync('dist/benchmark.json',JSON.stringify(report,null,2)+'\n');console.log(JSON.stringify(report,null,2));
