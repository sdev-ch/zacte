(() => {
 const rows=new Map();
 const add=(raw,kind,label,origin,score,selected=false)=>{
  if(!raw)return;
  try{const u=new URL(raw,document.baseURI);
   if(u.protocol!=='https:'||u.username||u.password||u.hash||u.href.length>4096)return;
   if(origin==='link'&&!/\.(m3u8|mpd|mp4|webm|m4v|mp3|aac|ogg|opus|flac)$/i.test(u.pathname))return;
   const old=rows.get(u.href);if(old&&old.score>=score)return;
   if(!old&&rows.size>=60)return;
   rows.set(u.href,{url:u.href,kind:/\.(mp3|aac|ogg|opus|flac)$/i.test(u.pathname)?'radio':kind,name:String(label||document.title||u.hostname).slice(0,100),origin,score,selected});
  }catch{}
 };
 const docs=[document];for(let i=0;i<docs.length&&docs.length<12;i++){for(const f of docs[i].querySelectorAll('iframe')){try{const d=f.contentDocument;if(d&&d!==docs[i]&&!docs.includes(d)&&docs.length<12)docs.push(d);}catch{}}}
 const elements=selector=>docs.flatMap(d=>Array.from(d.querySelectorAll(selector))).slice(0,300);
 for(const v of elements('video,audio')){
  // Do not extract a protected player's alternatives or a browser-only media provider.
  if(v.mediaKeys||v.srcObject||v.error)continue;
  const k=v.tagName==='AUDIO'?'radio':'video',label=v.getAttribute('aria-label');
  let visible=false;try{const r=v.getBoundingClientRect();visible=r.width>=80&&r.height>=45&&r.bottom>0&&r.right>0&&r.top<window.innerHeight&&r.left<window.innerWidth&&getComputedStyle(v).visibility!=='hidden'&&getComputedStyle(v).display!=='none';}catch{}
  const active=v.paused===false&&!v.ended,score=100+(k==='video'?20:0)+(visible?15:0)+(active?30:0);
  if(v.currentSrc){
   // A selected blob/data/DRM resource is not a transferable URL. Do not try to reconstruct it.
   add(v.currentSrc,k,label,'player',score,true);
   continue;
  }
  add(v.getAttribute('src'),k,label,'declared',50);
  for(const s of v.querySelectorAll('source[src]'))add(s.src,k,label,'declared',45);
 }
 for(const a of elements('a[href]'))add(a.href,'video',a.textContent,'link',10);
 // Publicly advertised media metadata is not necessarily the active video.
 for(const m of elements('meta[property="og:video:url"],meta[property="og:video:secure_url"],meta[property="og:audio:url"],meta[property="og:audio:secure_url"]')){if(m.content)add(m.content,m.getAttribute('property').includes('audio')?'radio':'video',document.title,'link',20);}
 // Direct manifests already exposed in the document's resource timing list; no requests,
 // header capture, credential transfer, reconstruction of blob media or protected players.
 const blocked=elements('video,audio').some(v=>v.mediaKeys||v.srcObject||String(v.currentSrc||'').startsWith('blob:'));
 if(!blocked&&typeof performance!=='undefined'&&performance.getEntriesByType){for(const r of performance.getEntriesByType('resource').slice(-150)){try{const u=new URL(r.name);if(/\.(m3u8|mpd)$/i.test(u.pathname))add(u.href,'video',document.title,'observed',25);}catch{}}}
 return [...rows.values()].sort((a,b)=>b.score-a.score).map(({score,...r})=>r);
})()