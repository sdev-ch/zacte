/* SPDX-License-Identifier: GPL-3.0-or-later */
const assert=require('node:assert/strict'),fs=require('node:fs'),vm=require('node:vm'),crypto=require('node:crypto');
const data=Uint8Array.from([1,2,3,4]),sha256=crypto.createHash('sha256').update(data).digest('hex');
const code=fs.readFileSync('gecko-lab/src/main/assets/browser-audit/network-filter.js','utf8');
async function run(corrupt=false){
 let listener,onMessage,onDisconnect;const status=[],timers=[],reports=[];
 const context={Uint8Array,Date,crypto:crypto.webcrypto, setTimeout:fn=>{timers.push(fn)},fetch:async url=>url.endsWith('.json')?{ok:true,json:async()=>({schema:1,engine:'@ghostery/adblocker@2.20.3',bytes:4,sha256:corrupt?'0'.repeat(64):sha256})}:{ok:true,arrayBuffer:async()=>data.buffer},ZacteFilterEngine:{restore:()=>({}),decide:(_,d)=>({cancel:d.url.includes('ad.example')})},browser:{runtime:{getURL:p=>p,connectNative:()=>({onMessage:{addListener:fn=>onMessage=fn},onDisconnect:{addListener:fn=>onDisconnect=fn},postMessage:m=>status.push(m)}),sendNativeMessage:(_,m)=>{reports.push(m);return Promise.resolve()}},webRequest:{onBeforeRequest:{addListener:(fn,filter,extra)=>{listener=fn;assert(extra.includes('blocking'));}}}}};
 vm.createContext(context);vm.runInContext(code,context);
 onMessage({kind:'network-config',enabled:true,serial:1});
 for(let i=0;i<10&&!status.some(x=>x.ready);i++)await new Promise(r=>setTimeout(r,5));
 const req={url:'https://ad.example/x',requestId:'id',tabId:1};
 assert.equal(listener(req).cancel,!corrupt||undefined);
 if(!corrupt){assert(status.some(x=>x.active&&x.serial===1));assert(vm.runInContext('ZacteNetworkFilter.consumeBlocked("id")',context));while(timers.length)timers.shift()();assert.equal(reports[0].count,1);onMessage({kind:'network-config',enabled:false,serial:2});assert.equal(listener(req).cancel,undefined);onMessage({kind:'network-config',enabled:true,serial:3});onDisconnect();assert.equal(listener(req).cancel,undefined);}
 else assert(!status.some(x=>x.active));
}
(async()=>{await run();await run(true);console.log('PASS: native opt-in, synchronous cancel, counts, disconnect fail-open and corrupt snapshot rejection')})().catch(e=>{console.error(e);process.exitCode=1});
