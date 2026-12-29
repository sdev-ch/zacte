/* SPDX-License-Identifier: Apache-2.0 */
// Local observation. Only visible direct documents and explicitly public anonymous HTML media may carry an eligible address. Never export credentials.
const filter={urls:["http://127.0.0.1/*","https://*/*"]};
const mediaByFrame=new Map(),redirects=new Map(),manifests=new Map(),MAX=128,TTL=60000;
const local=raw=>{try{const u=new URL(raw);return raw.length<=2048&&!u.username&&!u.password&&!u.search&&!u.hash&&(u.protocol==="https:"||(u.protocol==="http:"&&u.hostname==="127.0.0.1"&&!!u.port));}catch{return false;}};
// Validate the document separately from resource eligibility. A page's query is
// not evidence of an exportable media URL; never forward it to native.
const documentAllowed=raw=>{try{const u=new URL(raw);return typeof raw==="string"&&raw.length<=8192&&!u.username&&!u.password&&(u.protocol==="https:"||(u.protocol==="http:"&&u.hostname==="127.0.0.1"&&!!u.port));}catch{return false;}};
const manifestAddress=raw=>{try{const u=new URL(raw);return typeof raw==="string"&&raw.length<=4096&&(u.protocol==="https:"||(u.protocol==="http:"&&u.hostname==="127.0.0.1"&&!!u.port&&u.pathname==="/streams/dash/entry"&&!u.search))&&!u.username&&!u.password&&!u.hash;}catch{return false;}};
const key=(tab,frame)=>Number.isInteger(tab)&&tab>=0&&Number.isInteger(frame)&&frame>=0?tab+":"+frame:null;
const send=(message,tab)=>browser.runtime.sendNativeMessage("zapnoria_browser",{...message,tabId:Number.isInteger(tab)&&tab>=0?tab:-1}).catch(()=>{});
const fresh=(at,now)=>Number.isFinite(at)&&now>=at&&now-at<=TTL;
function put(map,k,value){
 for(const [id,row] of map)if(!fresh(row.at,value.at))map.delete(id);
 map.delete(k);map.set(k,value);
 while(map.size>MAX)map.delete(map.keys().next().value);
}
// Invalidate every alias of a failed/reclassified resource within this frame.
function invalidate(k,url){
 if(k===null)return;
 const row=mediaByFrame.get(k+"\n"+url),target=row?.final||url;
 let revokeTab=null;
 for(const [id,value] of mediaByFrame)if(value.k===k&&(value.final===target||id===k+"\n"+url)){
  if(value.exposed)revokeTab=value.tab;
  mediaByFrame.delete(id);
 }
 if(revokeTab!==null)send({kind:"source-revoked"},revokeTab);
}
// MIME is a format hint, not proof of an independently playable resource.
// Conservative public-media eligibility: explicit cache/public CORS policy,
// anonymous cross-origin element, exact declared source, no credential state.
// This is an eligibility hint; receiver decoding remains the final gate.
function publicPolicy(headers,format,url){
 const values=name=>(headers||[]).filter(h=>String(h.name).toLowerCase()===name).map(h=>String(h.value||"").trim());
 const cache=values("cache-control").join(",").toLowerCase().split(",").map(x=>x.trim().split("=")[0]);
 const vary=values("vary").join(",").toLowerCase().split(",").map(x=>x.trim());
 const cors=values("access-control-allow-origin");
 if(!cache.includes("public")||cache.some(x=>["private","no-store","no-cache"].includes(x))||vary.some(x=>["*","cookie","authorization"].includes(x))||cors.length!==1||cors[0]!=="*"||values("set-cookie").length||values("access-control-allow-credentials").some(x=>x.toLowerCase()==="true"))return false;
 try{const u=new URL(url);return local(url)&&u.protocol==="https:"&&["video","audio","hls","dash","smooth","ogg","transport","flv"].includes(format);}catch{return false;}
}
// Legacy directly selectable candidates remain unchanged. New sources require
// a user-initiated independent native decoder check, regardless of suffix.
function legacyPublicMedia(format,url){
 try{const u=new URL(url);return local(url)&&u.protocol==="https:"&&((format==="video"&&/\.(mp4|webm|ogv)$/i.test(u.pathname))||(format==="audio"&&/\.(mp3|aac|m4a|wav|oga|opus|flac)$/i.test(u.pathname))||(format==="hls"&&/\.m3u8$/i.test(u.pathname))||(format==="dash"&&/\.mpd$/i.test(u.pathname)));}catch{return false;}
}
function publicCandidate(message,sender,row,matched){
 if(!matched||sender.frameId!==0||message.anonymousDeclared!==true||row.directDocument||row.redirected||!row.publicPolicy||row.final!==message.source||!local(sender.url))return false;
 try{const page=new URL(sender.url),src=new URL(row.final);return page.protocol==="https:"&&src.protocol==="https:"&&page.origin!==src.origin;}catch{return false;}
}
function reset(tab,frame){
 for(const [id,row] of mediaByFrame)if(row.tab===tab&&(frame===0||row.frame===frame))mediaByFrame.delete(id);
 for(const [id,row] of redirects)if(row.tab===tab&&(frame===0||row.frame===frame))redirects.delete(id);
 for(const [id,row] of manifests)if(row.tab===tab&&(frame===0||row.frame===frame))manifests.delete(id);
}
browser.webRequest.onBeforeRequest.addListener(d=>{
 if(d.type==="main_frame"||d.type==="sub_frame"){reset(d.tabId,d.frameId);if(d.type==="main_frame")send({kind:"navigation"},d.tabId);}
},filter);
browser.webRequest.onBeforeRedirect.addListener(d=>{
 const manifestKey=key(d.tabId,d.frameId);if(manifestKey!==null)manifests.delete(manifestKey+"\n"+d.url);
 if(!local(d.url))return;
 const k=key(d.tabId,d.frameId),prior=redirects.get(d.requestId),now=Date.now();
 invalidate(k,d.url);
 if(k!==null&&local(d.redirectUrl)&&typeof d.requestId==="string"){
  const chain=prior&&prior.k===k&&prior.next===d.url&&fresh(prior.at,now)?prior.chain:[d.url];
  if(chain.length<8)put(redirects,d.requestId,{k,tab:d.tabId,frame:d.frameId,chain:[...chain,d.redirectUrl],next:d.redirectUrl,at:now});
  else redirects.delete(d.requestId);
 }
 send({kind:"redirect"},d.tabId);
},filter);
browser.webRequest.onHeadersReceived.addListener(d=>{
 // Count media response types even for non-exportable addresses. Never retain their URLs.
 if(!documentAllowed(d.url))return;
 const type=(d.responseHeaders||[]).find(h=>String(h.name).toLowerCase()==="content-type");
 const mime=String(type?.value||"").split(";")[0].trim().toLowerCase();
 const format=mediaFormat(mime),media=format!=="none";
 const valid=media&&d.statusCode>=200&&d.statusCode<300;
 // Unknown binary responses explicitly requested as media are observations,
 // not format confirmation or exportable sources. Never retain their URL.
 const unknownMedia=!media&&d.type==="media"&&(!mime||mime==="application/octet-stream"||mime==="binary/octet-stream")&&d.statusCode>=200&&d.statusCode<300;
 const k=key(d.tabId,d.frameId),now=Date.now(),redirect=redirects.get(d.requestId);
 if(k!==null&&manifestAddress(d.url)&&d.statusCode>=200){
  const id=k+"\n"+d.url;
  if(valid&&["hls","dash","smooth"].includes(format)&&d.type!=="main_frame"&&d.type!=="sub_frame")put(manifests,id,{k,tab:d.tabId,frame:d.frameId,at:now,url:d.url,format});
  else if(d.statusCode>=400||d.statusCode<300)manifests.delete(id);
 }
 if((!valid||format==="fragment")&&(d.statusCode>=400||(d.statusCode>=200&&d.statusCode<300)))invalidate(k,d.url);
 if(valid&&format!=="fragment"&&local(d.url)&&k!==null&&d.type!=="sub_frame"){
  // A direct media document can play in Gecko itself. Only exact URL evidence;
  // its redirects must not be treated as independent playable documents.
  const directDocument=d.type==="main_frame"&&d.frameId===0;
  if(d.type==="main_frame"&&!directDocument)return;
  const aliases=!directDocument&&redirect&&redirect.k===k&&redirect.next===d.url&&fresh(redirect.at,now)?redirect.chain:[d.url];
  const policy=publicPolicy(d.responseHeaders,format,d.url),legacy=legacyPublicMedia(format,d.url);
  const same=previous=>previous&&previous.final===d.url&&previous.format===format&&previous.directDocument===directDocument&&previous.redirected===(aliases.length>1)&&previous.publicPolicy===policy&&previous.legacyPublic===legacy;
  // Invalidate the old chain before inserting any new alias. Otherwise
  // reclassifying the final URL deletes an alias just inserted for this response.
  for(const url of aliases){
   const previous=mediaByFrame.get(k+"\n"+url);
   if(previous&&!same(previous))invalidate(k,url);
  }
  for(const url of aliases){
   const previous=mediaByFrame.get(k+"\n"+url);
   put(mediaByFrame,k+"\n"+url,{k,tab:d.tabId,frame:d.frameId,at:now,final:d.url,directDocument,format,redirected:aliases.length>1,publicPolicy:policy,legacyPublic:legacy,exposed:!!(same(previous)&&previous.exposed)});
  }
 }
 if(d.statusCode>=200&&!(d.statusCode>=300&&d.statusCode<400))redirects.delete(d.requestId);
 // Ordinary successful non-media responses need no native message. Keep invalidation above.
 if(valid||unknownMedia||d.statusCode>=400)send({kind:"response",media:valid,unknownMedia,format:valid?format:"none",range:valid&&d.statusCode===206,error:d.statusCode>=400},d.tabId);
},filter,["responseHeaders"]);
browser.webRequest.onErrorOccurred.addListener(d=>{
 if(typeof ZacteNetworkFilter!=="undefined"&&ZacteNetworkFilter.consumeBlocked(d.requestId))return;
 const manifestKey=key(d.tabId,d.frameId);if(manifestKey!==null)manifests.delete(manifestKey+"\n"+d.url);
 if(!local(d.url))return;
 const k=key(d.tabId,d.frameId);invalidate(k,d.url);
 redirects.delete(d.requestId);send({kind:"failure"},d.tabId);
},filter);
browser.runtime.onMessage.addListener((message,sender)=>{
 if(!documentAllowed(sender.url))return;
 if(message?.kind==="tab-identity")return Promise.resolve({tabId:Number.isInteger(sender.tab?.id)&&sender.tab.id>=0?sender.tab.id:-1});
 // Only return observed adaptive manifests to the playing content script in its own frame.
 // They are candidates, not a source match. No fragments, credentials or cross-frame guesses.
 if(message?.kind==="manifest-candidates"){
  const k=key(sender.tab?.id,sender.frameId),now=Date.now();
  if(k===null||message.progress!==true)return Promise.resolve([]);
  return Promise.resolve(Array.from(manifests.values()).filter(r=>r.k===k&&fresh(r.at,now)).slice(-8).map(r=>({source:r.url,format:r.format})));
 }
 // Aggregate playback remains useful even when Gecko omits frame identity; it is never correlation.
 if(message?.kind==="local-playback"){const sourceKind=["restricted","media-source","local"].includes(message.sourceKind)?message.sourceKind:null;send({kind:"local-playback",decoded:message.decoded===true,progress:message.progress===true,...(sourceKind?{sourceKind}:{})},sender.tab?.id);return;}
 if(message?.kind==="content-ready"){send({kind:"content-ready"},sender.tab?.id);return;}
 if(message?.kind==="player-state"){const n=(v,max)=>Number.isFinite(v)?Math.max(0,Math.min(max,Math.floor(v))):0;send({kind:"player-state",ready:n(message.ready,4),network:n(message.network,3),paused:message.paused===true,muted:message.muted===true,width:n(message.width,8192),error:n(message.error,4),position:n(message.position,1000000),restricted:message.restricted===true},sender.tab?.id);return;}
 if(message?.kind!=="playback")return;
 const k=key(sender.tab?.id,sender.frameId),now=Date.now();
 const row=k!==null&&local(message.source)?mediaByFrame.get(k+"\n"+message.source):null;
 const matched=!!row&&fresh(row.at,now)&&message.decoded===true&&message.progress===true;
 const directDocument=matched&&row.directDocument===true&&sender.frameId===0&&sender.url===message.source&&row.final===message.source;
 const candidate=publicCandidate(message,sender,row,matched);
 const sameFrame=k!==null&&Array.from(mediaByFrame.values()).some(r=>r.k===k&&fresh(r.at,now));
 const ownedReference="https://sdev-ch.github.io/zacte/demo/aurora.webm";
 const reference=matched&&message.source===ownedReference&&row.final===ownedReference&&sender.url==="https://sdev-ch.github.io/zacte/test-media.html";
 if(candidate||directDocument||reference)row.exposed=true;
 send({kind:"playback",decoded:message.decoded===true,progress:message.progress===true,correlated:sameFrame,sourceMatched:matched,format:matched?row.format:"none",...(candidate?(row.legacyPublic?{publicSource:row.final,publicPage:sender.url}:{probeSource:row.final,probePage:sender.url}):{}),...(reference?{reference:true}:{}),...(directDocument?{directDocument:true,...(sender.url.startsWith("https://")?{visibleDocument:sender.url}:{})}:{})},sender.tab?.id);
});
