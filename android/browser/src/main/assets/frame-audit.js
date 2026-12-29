/* SPDX-License-Identifier: Apache-2.0 */
(() => {
 if(location.protocol!=='https:'||!window.ZapMediaAudit)return;
 const bridge=window.ZapMediaAudit;
 const id=Array.from(crypto.getRandomValues(new Uint8Array(12)),x=>x.toString(16).padStart(2,'0')).join('');
 const encrypted=new WeakSet(),previousTime=new WeakMap();
 let timer=0;
 const snapshot=()=>{
  timer=0;
  try{
   const media=Array.from(document.querySelectorAll('video,audio')).slice(0,24);
   let playing=0,progressing=0,restricted=0,blob=0;const urls=[];
   for(const v of media){
    const blocked=!!v.mediaKeys||!!v.srcObject||encrypted.has(v);
    if(blocked)restricted++;
    if(String(v.currentSrc||'').startsWith('blob:'))blob++;
    if(v.paused||v.ended||v.error||v.readyState<2)continue;
    if(v.tagName==='VIDEO'&&!v.videoWidth)continue;
    playing++;
    const prior=previousTime.get(v),current=Number(v.currentTime);if(Number.isFinite(current)){if(prior!==undefined&&current>prior+0.05)progressing++;previousTime.set(v,current);}
    if(blocked||urls.length>=4)continue;
    try{
     const u=new URL(v.currentSrc);
     // Report only the actual decoded independent HTTPS source. No cookies,
     // request bodies, response bodies, signed query URLs or blob reconstruction.
     if(u.protocol==='https:'&&!u.username&&!u.password&&!u.search&&!u.hash&&u.href.length<=2048)
      urls.push({url:u.href,kind:v.tagName==='AUDIO'?'radio':'video'});
    }catch{}
   }
   // Aggregate completed response metadata only; do not expose URLs, bodies
   // or session values from the resource timeline.
   let responseMedia=0,responseFragments=0,responseErrors=0,responseUnknown=0;
   try{
    for(const e of performance.getEntriesByType('resource').slice(-120)){
     const m=String(e.contentType||'').toLowerCase().split(';')[0].trim(),status=Number(e.responseStatus||0);
     if(status>=400){responseErrors++;continue;}
     if(!m){responseUnknown++;continue;}
     if(m==='video/mp2t'||m==='video/iso.segment'||m==='audio/iso.segment'){responseFragments++;continue;}
     if(/^(audio|video)\//.test(m)||['application/vnd.apple.mpegurl','application/x-mpegurl','application/dash+xml'].includes(m))responseMedia++;
    }
   }catch{}
   bridge.postMessage(JSON.stringify({id,media:media.length,playing,progressing,restricted,blob,urls,responseMedia,responseFragments,responseErrors,responseUnknown}));
  }catch{}
 };
 const schedule=()=>{if(!timer)timer=setTimeout(snapshot,250);};
 for(const event of ['play','playing','pause','ended','loadeddata','emptied','error'])document.addEventListener(event,schedule,true);
 document.addEventListener('encrypted',e=>{if(e.target)encrypted.add(e.target);schedule();},true);
 document.addEventListener('DOMContentLoaded',schedule,{once:true});
 setInterval(schedule,2500);schedule();
})()