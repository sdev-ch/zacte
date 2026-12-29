const assert=require('node:assert/strict'),fs=require('node:fs');
const code=fs.readFileSync('gecko-lab/src/main/assets/browser-audit/cosmetic.js','utf8');
function element(ad,protectedContent,alreadyHidden=false){
 let display=alreadyHidden?'none':'block';
 return {matches(s){return s.startsWith('[data-ad')?ad:false},querySelector(){return protectedContent?{}:null},style:{getPropertyValue(){return display},setProperty(k,v){display=v}},display:()=>display};
}
async function run(enabled){
 const items=[element(true,false),element(true,true),element(false,false),element(true,false,true)];
 const events=[];let poll;
 const doc={documentElement:{},readyState:'complete',createTreeWalker(){let i=0;return{nextNode(){return items[i++]||null}}}};
 new Function('document','browser','getComputedStyle','setInterval',code)(doc,{runtime:{sendNativeMessage(name,m){events.push(m);return Promise.resolve(m.kind==='cosmetic-policy'?enabled:true)}}},el=>({display:el.display()}),fn=>{poll=fn});
 await new Promise(r=>setImmediate(r));
 if(enabled){assert.equal(items[0].display(),'none');assert.equal(items[1].display(),'block');assert.equal(items[2].display(),'block');assert.equal(events.filter(x=>x.kind==='cosmetic-hidden')[0].count,1);poll();assert.equal(events.filter(x=>x.kind==='cosmetic-hidden').length,1);}
 else{assert.equal(items[0].display(),'block');assert.equal(poll,undefined);}
}
(async()=>{await run(true);await run(false);console.log('PASS: explicit DOM ad slots only; protect media/forms, no duplicate counts, respect disable')})().catch(e=>{console.error(e);process.exitCode=1});
