/* SPDX-License-Identifier: GPL-3.0-or-later */
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import {performance} from 'node:perf_hooks';
import assert from 'node:assert/strict';
import {compile,restore,decide} from './adapter.mjs';
const root=process.argv[2];
if(!root)throw Error('snapshot directory required');
const manifest=JSON.parse(fs.readFileSync(path.join(root,'manifest.json'),'utf8'));
assert.equal(manifest.schema,1);
const profiles=[['core',['easylist','easyprivacy','liste-fr']],['annoyances',['easylist','easyprivacy','liste-fr','fanboy-annoyances']]];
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
for(const [profile,ids] of profiles){
 const texts=ids.map(id=>{
  const row=manifest.lists.find(x=>x.id===id);assert(row);
  const data=fs.readFileSync(path.join(root,row.file));
  assert.equal(data.length,row.bytes);assert.equal(crypto.createHash('sha256').update(data).digest('hex'),row.sha256);
  return data.toString('utf8');
 });
 global.gc?.();
 const before=process.memoryUsage().heapUsed,begin=performance.now();
 const engine=compile(texts.join('\n')),parseMs=performance.now()-begin;
 const bytes=engine.serialize(),start=performance.now(),loaded=restore(bytes),restoreMs=performance.now()-start;
 const cases=requests.map(r=>({type:r.type,host:new URL(r.url).hostname,blocked:decide(loaded,r).cancel}));
 assert.equal(cases[3].blocked,false);assert.equal(cases[4].blocked,false);assert.equal(cases[5].blocked,false);
 const rounds=20000,latencies=[];
 for(let i=0;i<rounds;i++){const r=requests[i%requests.length],t=performance.now();decide(loaded,r);latencies.push(performance.now()-t);}
 latencies.sort((a,b)=>a-b);
 report.push({profile,ids,parseMs,restoreMs,serializedBytes:bytes.length,heapDeltaBytes:process.memoryUsage().heapUsed-before,p50Ms:latencies[Math.floor(rounds*.5)],p95Ms:latencies[Math.floor(rounds*.95)],p99Ms:latencies[Math.floor(rounds*.99)],requests:rounds,cases});
}
fs.mkdirSync('dist',{recursive:true});fs.writeFileSync('dist/benchmark.json',JSON.stringify(report,null,2)+'\n');console.log(JSON.stringify(report,null,2));
