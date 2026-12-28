/* SPDX-License-Identifier: Apache-2.0 */
(() => {
 if(location.protocol!=='https:'||!window.ZapMediaAudit)return;
 const bridge=window.ZapMediaAudit;
 const id=Array.from(crypto.getRandomValues(new Uint8Array(12)),x=>x.toString(16).padStart(2,'0')).join('');
 const encrypted=new WeakSet();
 let timer=0;
 const snapshot=()=>{
  timer=0;
  try{
   const media=Array.from(document.querySelectorAll('video,audio')).slice(0,24);
   let playing=0,restricted=0,blob=0;const urls=[];
   for(const v of media){
    const blocked=!!v.mediaKeys||!!v.srcObject||encrypted.has(v);
    if(blocked)restricted++;
    if(String(v.currentSrc||'').startsWith('blob:'))blob++;
    if(v.paused||v.ended||v.error||v.readyState<2)continue;
    if(v.tagName==='VIDEO'&&!v.videoWidth)continue;
    playing++;
    if(blocked||urls.length>=4)continue;
    try{
     const u=new URL(v.currentSrc);
     // Report only the actual decoded independent HTTPS source. No cookies,
     // request bodies, response bodies, signed query URLs or blob reconstruction.
     if(u.protocol==='https:'&&!u.username&&!u.password&&!u.search&&!u.hash&&u.href.length<=2048)
      urls.push({url:u.href,kind:v.tagName==='AUDIO'?'radio':'video'});
    }catch{}
   }
   bridge.postMessage(JSON.stringify({id,media:media.length,playing,restricted,blob,urls}));
  }catch{}
 };
 const schedule=()=>{if(!timer)timer=setTimeout(snapshot,250);};
 for(const event of ['play','playing','pause','ended','loadeddata','emptied','error'])document.addEventListener(event,schedule,true);
 document.addEventListener('encrypted',e=>{if(e.target)encrypted.add(e.target);schedule();},true);
 document.addEventListener('DOMContentLoaded',schedule,{once:true});
 setInterval(schedule,2500);schedule();
})()