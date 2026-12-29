/* SPDX-License-Identifier: GPL-3.0-or-later */
const assert=require('node:assert/strict'),fs=require('node:fs');
const code=fs.readFileSync('gecko-lab/src/main/assets/browser-audit/cosmetic.js','utf8');
function element({ad=false,strong=false,protectedContent=false,control=false,alreadyHidden=false}={}){
 let display=alreadyHidden?'none':'block';
 return {nodeType:1,isConnected:true,matches(s){if(s.startsWith('video,audio'))return false;if(s==='button,a')return false;if(s.includes('[data-ad-format]'))return ad;if(s.startsWith('[data-ad-slot]'))return strong;return false;},querySelector(s){return s==='button,a'?(control?{}:null):(protectedContent?{}:null)},querySelectorAll(){return []},closest(){return null},style:{getPropertyValue(){return display},setProperty(k,v){display=v}},display:()=>display,restore(){display='block'}};
}
async function run(enabled){
 const items=[element({ad:true,strong:true}),element({ad:true,strong:true,protectedContent:true}),element(),element({ad:true,strong:true,alreadyHidden:true}),element({ad:true,strong:true,control:true}),element({ad:true,control:true})];
 const events=[],tasks=[];let notify;
 const doc={documentElement:{querySelectorAll(){return items.filter(x=>x.matches('[data-ad-format]'))}},readyState:'complete'};
 class Observer{constructor(fn){notify=fn}observe(){}disconnect(){}}
 new Function('document','browser','getComputedStyle','setTimeout','MutationObserver','addEventListener',code)(doc,{runtime:{sendNativeMessage(name,m){events.push(m);return Promise.resolve(m.kind==='cosmetic-policy'?enabled:true)}}},el=>({display:el.display()}),fn=>tasks.push(fn),Observer,()=>{});
 await new Promise(r=>setImmediate(r));while(tasks.length)tasks.shift()();
 if(enabled){
  assert.equal(items[0].display(),'none');assert.equal(items[1].display(),'block');assert.equal(items[2].display(),'block');assert.equal(items[4].display(),'none');assert.equal(items[5].display(),'block');
  assert.equal(events.filter(x=>x.kind==='cosmetic-hidden')[0].count,2);
  const late=element({ad:true,strong:true});notify([{type:'childList',addedNodes:[late],target:doc.documentElement}]);while(tasks.length)tasks.shift()();assert.equal(late.display(),'none');
  late.restore();notify([{type:'attributes',target:late}]);while(tasks.length)tasks.shift()();assert.equal(late.display(),'none');assert.equal(events.filter(x=>x.kind==='cosmetic-hidden').length,2);
 }else{assert.equal(items[0].display(),'block');assert.equal(notify,undefined);}
}
(async()=>{await run(true);await run(false);console.log('PASS: explicit ad slots and close controls, late insertion, no polling, protected media and forms, disable and unique counts')})().catch(e=>{console.error(e);process.exitCode=1});
