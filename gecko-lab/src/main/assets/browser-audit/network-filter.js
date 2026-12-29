/* SPDX-License-Identifier: GPL-3.0-or-later */
const ZacteNetworkFilter=(()=>{
 const api=globalThis.browser,engineApi=globalThis.ZacteFilterEngine;
 let engine=null,enabled=false,ready=false,port=null,retry=0,serial=0;
 const blocked=new Map(),counts=new Map();
 let countTimer=false;
 const status=()=>{try{port?.postMessage({kind:"network-status",ready,active:ready&&enabled,serial});}catch{}};
 function connect(){
  if(port||typeof api.runtime.connectNative!=="function")return;
  try{
   const next=api.runtime.connectNative("zapnoria_browser");port=next;
   next.onMessage.addListener(m=>{
    if(m?.kind!=="network-config"||!Number.isSafeInteger(m.serial))return;
    enabled=m.enabled===true;serial=m.serial;retry=0;status();
   });
   next.onDisconnect.addListener(()=>{if(port!==next)return;port=null;enabled=false;if(retry++<6)setTimeout(connect,Math.min(1000*retry,6000));});
   status();
  }catch{if(retry++<6)setTimeout(connect,Math.min(1000*retry,6000));}
 }
 async function initialize(){
  try{
   if(!engineApi||!globalThis.crypto?.subtle)throw Error("engine missing");
   const metaResponse=await fetch(api.runtime.getURL("network-core.json"));
   if(!metaResponse.ok)throw Error("manifest missing");
   const meta=await metaResponse.json();
   if(meta.schema!==1||meta.engine!=="@ghostery/adblocker@2.20.3"||!Number.isSafeInteger(meta.bytes)||meta.bytes<=0||meta.bytes>8*1024*1024||!/^[a-f0-9]{64}$/.test(meta.sha256))throw Error("manifest invalid");
   const response=await fetch(api.runtime.getURL("network-core.bin"));
   if(!response.ok)throw Error("snapshot missing");
   const bytes=new Uint8Array(await response.arrayBuffer());
   if(bytes.length!==meta.bytes)throw Error("size mismatch");
   const digest=Array.from(new Uint8Array(await crypto.subtle.digest("SHA-256",bytes)),b=>b.toString(16).padStart(2,"0")).join("");
   if(digest!==meta.sha256)throw Error("integrity failure");
   engine=engineApi.restore(bytes);ready=true;
  }catch{engine=null;ready=false;}
  status();
 }
 function report(tab){
  if(!Number.isInteger(tab)||tab<0)return;
  if(counts.size<64||counts.has(tab))counts.set(tab,(counts.get(tab)||0)+1);
  if(!countTimer){countTimer=true;setTimeout(()=>{
   countTimer=false;
   for(const [tabId,count] of counts)api.runtime.sendNativeMessage("zapnoria_browser",{kind:"network-blocked",tabId,count}).catch(()=>{});
   counts.clear();
  },500);}
 }
 function before(details){
  if(!enabled||!ready)return {};
  try{
   if(!engineApi.decide(engine,details,true).cancel)return {};
   if(typeof details.requestId==="string"){blocked.set(details.requestId,Date.now());while(blocked.size>1024)blocked.delete(blocked.keys().next().value);}
   report(details.tabId);return {cancel:true};
  }catch{return {};}
 }
 function consumeBlocked(id){if(!blocked.has(id))return false;const time=blocked.get(id);blocked.delete(id);return Date.now()-time<60000;}
 try{api.webRequest.onBeforeRequest.addListener(before,{urls:["https://*/*","http://*/*","wss://*/*","ws://*/*"]},["blocking"]);connect();initialize();}catch{ready=false;status();}
 return Object.freeze({consumeBlocked});
})();
