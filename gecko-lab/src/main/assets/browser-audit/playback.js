/* SPDX-License-Identifier: Apache-2.0 */
(() => {
 const states=new WeakMap(),tracked=new Set();
 const MAX_PLAYERS=32,SCAN_MS=2000;let lastScan=-Infinity,lastPresence=-Infinity;
 function remember(v){
  if(!v||(v.localName!=="video"&&v.localName!=="audio")||v.isConnected===false||tracked.has(v))return;
  if(tracked.size>=MAX_PLAYERS){
   const inactive=Array.from(tracked).find(x=>x.isConnected===false||x.paused||x.ended);
   if(!inactive||v.paused||v.ended)return;
   tracked.delete(inactive);states.delete(inactive);
  }
  tracked.add(v);
 }
 const send=message=>browser.runtime.sendMessage(message).catch(()=>{});
 const local=raw=>{try{const u=new URL(raw);return raw.length<=2048&&!u.username&&!u.password&&!u.search&&!u.hash&&(u.protocol==="https:"||(u.protocol==="http:"&&u.hostname==="127.0.0.1"&&!!u.port));}catch{return false;}};
 // Bound each walk; open shadow roots are part of the supported DOM surface.
 function players(){
  const found=[],roots=[document];let budget=2048;
  for(let i=0;i<roots.length&&i<32&&budget>0&&found.length<32;i++){
   const walker=document.createTreeWalker(roots[i],1);
   for(let el=walker.nextNode();el&&budget-->0;el=walker.nextNode()){
    if(el.localName==="video"||el.localName==="audio"){found.push(el);if(found.length>=32)break;}
    if(el.shadowRoot&&roots.length<32)roots.push(el.shadowRoot);
   }
  }return found;
 }
 function check(){
  const now=performance.now();
  for(const v of tracked)if(v.isConnected===false){tracked.delete(v);states.delete(v);}
  if(now-lastScan>=SCAN_MS){lastScan=now;for(const v of players())remember(v);}
  for(const v of tracked){
   const t=Number(v.currentTime),source=v.currentSrc||"",prior=states.get(v);
   const restricted=!!(v.mediaKeys||v.srcObject);
   const state={kind:"player-state",ready:v.readyState,network:v.networkState,paused:v.paused,muted:v.muted,width:v.videoWidth||0,error:v.error?.code||0,position:Number.isFinite(t)?Math.floor(t*10):0,restricted};
   const active=!state.error&&!v.paused&&!v.seeking&&state.ready>=2&&(v.localName==="audio"||state.width>0)&&Number.isFinite(t);
   const same=prior&&prior.source===source;
   const elapsed=same?(now-prior.now)/1000:0,delta=same?t-prior.t:0;
   // Do not infer playback from a seek or jump. Count sustained plausible progression.
   // A long stall breaks accumulation: sparse isolated jumps must not add up
   // to evidence of sustained playback.
   const lastAdvance=same&&delta>.001?now:same?prior.lastAdvance:now;
   const step=active&&same&&prior.active&&elapsed>0&&elapsed<=2&&delta>=0&&now-prior.lastAdvance<=750&&now-lastAdvance<=750&&delta<=Math.max(.15,elapsed*Math.max(1,Math.abs(v.playbackRate||1))*2+.1);
   const advanced=step?prior.advanced+delta:0;
   const encoded=JSON.stringify({...state,position:0});
   const diagnosticDue=!same||encoded!==prior.diagnostic||now-prior.lastDiagnostic>=1000;
   if(diagnosticDue)send(state);
   const lastProof=same&&step?prior.lastProof:-Infinity;
   const proved=active&&advanced>=.7&&now-lastProof>=1500;
   // Local playback is not a transferable source. Keep noneligible addresses
   // inside the document; do not request, reconstruct or export them.
   if(proved){
    bind();
    if(!restricted&&typeof browser.runtime.sendNativeMessage==="function"){
     // Actual currentSrc, not arbitrary page links; a user may open this candidate in Player.
     // Keep it in the authenticated native session rather than the aggregate observer.
     try{const u=new URL(source);if(source.length<=4096&&!u.username&&!u.password&&!u.hash&&(u.protocol==="https:"||(u.protocol==="http:"&&u.hostname==="127.0.0.1"&&!!u.port&&(!u.search||u.search==="?fixture=local"))))browser.runtime.sendNativeMessage("zapnoria_tab",{kind:"media-candidate",source,category:v.localName,progress:true}).catch(()=>{});}catch{}
    }
    // Session-scoped local presence is independent of background tab mapping.
    // No URL, frame contents, credentials or transferable source in this signal.
    if(now-lastPresence>=1500&&typeof browser.runtime.sendNativeMessage==="function"){
     lastPresence=now;browser.runtime.sendNativeMessage("zapnoria_tab",{kind:"local-presence",category:restricted?"restricted":v.localName,progress:true}).catch(()=>{});
    }
    if(!restricted&&source.startsWith("blob:")&&typeof browser.runtime.sendNativeMessage==="function"){
     browser.runtime.sendMessage({kind:"manifest-candidates",progress:true}).then(rows=>{
      if(!Array.isArray(rows)||v.isConnected===false||v.paused||v.ended||v.mediaKeys||v.srcObject||v.currentSrc!==source)return;
      for(const row of rows.slice(0,8))browser.runtime.sendNativeMessage("zapnoria_tab",{kind:"manifest-candidate",source:row.source,format:row.format,progress:true}).catch(()=>{});
     }).catch(()=>{});
    }
    if(restricted){/* presence only; never create transferable evidence */}
    else if(local(source)){
    // Only standard HTML media source declarations; no script inspection or
    // reconstruction of session-dependent URLs.
    let declared=false;
    if(v.crossOrigin==="anonymous"){
     if(v.src===source)declared=true;
     else if(v.querySelectorAll){for(const item of Array.from(v.querySelectorAll("source")).slice(0,32))if(item.src===source){declared=true;break;}}
    }
    send({kind:"playback",decoded:true,progress:true,source,...(declared?{anonymousDeclared:true}:{})});
   }else send({kind:"local-playback",decoded:true,progress:true,sourceKind:source.startsWith("blob:")?"media-source":"local"});}
   states.set(v,{source,t,now,active,advanced,lastAdvance,lastProof:proved?now:lastProof,diagnostic:encoded,lastDiagnostic:diagnosticDue?now:prior.lastDiagnostic});
  }
 }
 // Seeking/emptied resets evidence even when the numeric jump is small.
 for(const event of ["seeking","emptied","loadstart"])document.addEventListener(event,e=>{if(e.target){states.delete(e.target);remember(e.target);}},true);
 // Standard media lifecycle events keep the bounded inventory current between walks.
 // They are discovery hints only, never proof of decoding or progression.
 for(const event of ["play","playing","loadeddata","canplay"])document.addEventListener(event,e=>remember(e.target),true);
 // The native session delegate sees the actual GeckoSession. Associate the
 // extension tab identifier before using any aggregate network evidence.
 let bound=false,binding=false;
 const bind=()=>{if(bound||binding||typeof browser.runtime.sendNativeMessage!=="function")return;binding=true;browser.runtime.sendMessage({kind:"tab-identity"}).then(info=>{
  if(Number.isInteger(info?.tabId)&&info.tabId>=0)return browser.runtime.sendNativeMessage("zapnoria_tab",{kind:"bind",tabId:info.tabId}).then(()=>{bound=true});
 }).catch(()=>{}).then(()=>{binding=false});};
 if(typeof browser.runtime.sendNativeMessage==="function")bind();
 send({kind:"content-ready"});
 // Polling at a bounded cadence avoids timeupdate/event amplification.
 setInterval(check,250);
})();
