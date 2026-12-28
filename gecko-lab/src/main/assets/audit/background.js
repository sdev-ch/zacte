/* SPDX-License-Identifier: Apache-2.0 */
// Controlled laboratory only. Correlate evidence inside the extension, not by exporting URLs.
const filter={urls:["http://127.0.0.1/*"]};
const frames=new Map(),MAX=64,TTL=60000;
const local=raw=>typeof raw==="string"&&/^http:\/\/127\.0\.0\.1:[0-9]{1,5}\/[^?#\s]*$/.test(raw);
const key=(tab,frame)=>Number.isInteger(tab)&&tab>=0&&Number.isInteger(frame)&&frame>=0?tab+":"+frame:null;
const send=message=>browser.runtime.sendNativeMessage("zapnoria_lab",message).catch(()=>{});
const remember=(k,now)=>{
 for(const [id,at] of frames)if(now<at||now-at>TTL)frames.delete(id);
 if(k===null)return;frames.delete(k);frames.set(k,now);
 while(frames.size>MAX)frames.delete(frames.keys().next().value);
};
browser.webRequest.onHeadersReceived.addListener(d=>{
 if(!local(d.url))return;
 const type=(d.responseHeaders||[]).find(h=>String(h.name).toLowerCase()==="content-type");
 const mime=String(type?.value||"").split(";")[0].trim().toLowerCase();
 const media=/^(video|audio)\//.test(mime)||["application/dash+xml","application/vnd.apple.mpegurl","application/x-mpegurl"].includes(mime);
 const valid=media&&d.statusCode>=200&&d.statusCode<300;
 if(valid)remember(key(d.tabId,d.frameId),Date.now());
 send({kind:"response",media:valid,range:valid&&d.statusCode===206,error:d.statusCode>=400});
},filter,["responseHeaders"]);
browser.webRequest.onBeforeRedirect.addListener(d=>{if(local(d.url))send({kind:"redirect"});},filter);
browser.webRequest.onErrorOccurred.addListener(d=>{if(local(d.url))send({kind:"failure"});},filter);
browser.runtime.onMessage.addListener((message,sender)=>{
 if(!local(sender.url))return;
 if(message?.kind==="content-ready"){send({kind:"content-ready",agent:typeof message.agent==="string"&&message.agent.length<=512?message.agent:""});return;}
 if(message?.kind==="player-state"){const n=(v,max)=>Number.isFinite(v)?Math.max(0,Math.min(max,Math.floor(v))):0;send({kind:"player-state",ready:n(message.ready,4),network:n(message.network,3),paused:message.paused===true,muted:message.muted===true,width:n(message.width,8192),error:n(message.error,4),position:n(message.position,1000000),restricted:message.restricted===true});return;}
 if(message?.kind!=="playback")return;
 const k=key(sender.tab?.id,sender.frameId),at=k===null?undefined:frames.get(k),now=Date.now();
 send({kind:"playback",decoded:message.decoded===true,progress:message.progress===true,correlated:at!==undefined&&now>=at&&now-at<=TTL});
});
