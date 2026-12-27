(() => {
 const rows=new Map();
 const format=(u,mime='')=>{
  const p=u.pathname.toLowerCase(),m=String(mime||'').toLowerCase().split(';')[0].trim();
  if(/\.m3u8$/.test(p)||['application/vnd.apple.mpegurl','application/x-mpegurl','audio/mpegurl'].includes(m))return 'hls';
  if(/\.mpd$/.test(p)||m==='application/dash+xml')return 'dash';
  if(/\.(ts|m2ts|mts)$/.test(p)||m==='video/mp2t')return 'mpeg-ts';
  if(/\.flv$/.test(p)||m==='video/x-flv')return 'flv';
  if(/\.(mp3|aac|adts|m4a|wav|oga|ogg|opus|flac|amr)$/.test(p)||/^audio\/(mpeg|mp4|aac|aacp|ogg|opus|flac|wav|x-wav|amr|webm)$/.test(m))return 'audio';
  if(/\.(mp4|webm|m4v|mov|mkv|ogv|3gp|3g2|mpg|mpeg|vob)$/.test(p)||/^video\/(mp4|webm|quicktime|x-matroska|ogg|3gpp|3gpp2|mpeg)$/.test(m))return 'video';
  return '';
 };
 const add=(raw,kind,label,origin,score,selected=false,base=document.baseURI,mime='')=>{
  if(!raw)return;
  try{const u=new URL(raw,base);
   if(u.protocol!=='https:'||u.username||u.password||u.hash||u.href.length>4096)return;
   const fmt=format(u,mime);
   if(origin==='link'&&!fmt)return;
   const old=rows.get(u.href);if(old&&old.score>=score)return;
   if(!old&&rows.size>=60)return;
   rows.set(u.href,{url:u.href,kind:fmt==='audio'?'radio':fmt==='mpeg-ts'?'transport-stream':kind,format:fmt||'unknown',name:String(label||document.title||u.hostname).slice(0,100),origin,score,selected});
  }catch{}
 };
 const docs=[document];for(let i=0;i<docs.length&&docs.length<12;i++){for(const f of docs[i].querySelectorAll('iframe')){try{const d=f.contentDocument;if(d&&d!==docs[i]&&!docs.includes(d)&&docs.length<12)docs.push(d);}catch{}}}
 const roots=[...docs];let budget=600;for(let i=0;i<roots.length&&roots.length<24&&budget>0;i++){for(const el of roots[i].querySelectorAll('*')){if(--budget<0)break;try{if(el.shadowRoot&&!roots.includes(el.shadowRoot)&&roots.length<24)roots.push(el.shadowRoot);}catch{}}}
 const elements=selector=>roots.flatMap(d=>Array.from(d.querySelectorAll(selector))).slice(0,300);
 for(const v of elements('video,audio')){
  // Do not extract a protected player's alternatives or a browser-only media provider.
  if(v.mediaKeys||v.srcObject||v.error)continue;
  const k=v.tagName==='AUDIO'?'radio':'video',label=v.getAttribute('aria-label');
  let visible=false;try{const r=v.getBoundingClientRect();visible=r.width>=80&&r.height>=45&&r.bottom>0&&r.right>0&&r.top<window.innerHeight&&r.left<window.innerWidth&&getComputedStyle(v).visibility!=='hidden'&&getComputedStyle(v).display!=='none';}catch{}
  const active=v.paused===false&&!v.ended,score=100+(k==='video'?20:0)+(visible?15:0)+(active?30:0);
  if(v.currentSrc){
   // A selected blob/data/DRM resource is not a transferable URL. Do not try to reconstruct it.
   add(v.currentSrc,k,label,'player',score,true,v.ownerDocument?.baseURI||document.baseURI);
   continue;
  }
  add(v.getAttribute('src'),k,label,'declared',50,false,v.ownerDocument?.baseURI||document.baseURI,v.getAttribute('type'));
  for(const s of v.querySelectorAll('source[src]'))add(s.src,k,label,'declared',45,false,v.ownerDocument?.baseURI||document.baseURI,s.type);
 }
 for(const a of elements('a[href]'))add(a.href,'video',a.textContent,'link',10,false,document.baseURI,a.type);
 // An iframe may itself point to an explicitly published direct media file.
 // Only its declared URL is considered; never inspect cross-origin documents,
 // extract credentials, or promote an embedded HTML player to a Cast URL.
 for(const frame of elements('iframe[src]')){
  try{
   const u=new URL(frame.src,document.baseURI);
   if(u.protocol==='https:'&&!u.search&&!u.hash&&format(u))add(u.href,'video',document.title,'embedded-link',35);
  }catch{}
 }
 // Publicly advertised media metadata is not necessarily the active video.
 for(const m of elements('meta[property="og:video:url"],meta[property="og:video:secure_url"],meta[property="og:audio:url"],meta[property="og:audio:secure_url"]')){if(m.content)add(m.content,m.getAttribute('property').includes('audio')?'radio':'video',document.title,'link',20);}
 // Observe completed resource metadata where the engine exposes it. No replay,
 // request modification, response body access or transfer of session credentials.
 const restricted=elements('video,audio').some(v=>v.mediaKeys||v.srcObject);
 const blocked=restricted||elements('video,audio').some(v=>String(v.currentSrc||'').startsWith('blob:'));
 // A blob URL alone can be ordinary Media Source Extensions. Never rebuild it;
 // independent public manifest candidates remain distinct from the blob itself.
 if(!restricted){
  const timelines=[typeof performance!=='undefined'?performance:null];
  for(const d of docs.slice(1)){try{if(d.defaultView?.performance)timelines.push(d.defaultView.performance);}catch{}}
  for(const timing of timelines){
   if(!timing?.getEntriesByType)continue;
   for(const entry of timing.getEntriesByType('resource').slice(-150)){
    try{
     const u=new URL(entry.name),mime=String(entry.contentType||'').toLowerCase().split(';')[0].trim(),fmt=format(u,mime),status=Number(entry.responseStatus||0);
     if(u.search||u.hash||status>=400||status>0&&status<200||/^(?:text\/html|application\/json|text\/javascript|application\/javascript)$/.test(mime))continue;
     if(/\.(m4s|cmfv|cmfa|aacp)$/.test(u.pathname.toLowerCase())||/(?:\/|[-_])(?:init|segment|chunk|fragment|part)[-_0-9.]/i.test(u.pathname))continue;
     // A completed TS response is still potentially one segment. Do not infer live.
     // MIME-only candidates are shown only for progressive media; adaptive
     // extensionless manifests need a format-aware receiver command.
     if(fmt==='hls'&&/\.m3u8$/i.test(u.pathname)||fmt==='dash'&&/\.mpd$/i.test(u.pathname)||mime&&fmt==='video'||mime&&fmt==='audio'||mime&&fmt==='flv'){
      add(u.href,'video',document.title,'observed',25,false,document.baseURI,mime);
     }
    }catch{}
   }
  }
 }
 // A browser-only player is visible to the user but is not a direct Cast source.
 // Only the current page is returned; never export embedded frame URLs or credentials.
 if(document.URL&&rows.size<60){
  const known=/^(?:.+\.)?(?:youtube\.com|youtu\.be|vimeo\.com|dailymotion\.com|dai\.ly|twitch\.tv|uqload\.(?:com|vc|co|io|to)|uptostream\.com|vidoza\.(?:net|co)|streamtape\.com|streamwish\.(?:com|to)|filemoon\.(?:sx|to)|mixdrop\.(?:co|to)|doodstream\.com|dood\.to|vidmoly\.to)$/i;
  try{
   const page=new URL(document.URL);
   const embedded=elements('iframe[src]').some(f=>{try{return known.test(new URL(f.src,document.baseURI).hostname)||f.hasAttribute('allowfullscreen');}catch{return false;}});
   if(!rows.has(page.href)&&(blocked||(!rows.size&&(elements('video,audio').length||known.test(page.hostname)))||embedded&&!Array.from(rows.values()).some(r=>r.selected))){
    if(page.protocol==='https:'&&!page.username&&!page.password&&page.href.length<=8192)
     rows.set(page.href,{url:page.href,kind:'video',name:String(document.title||page.hostname).slice(0,100),origin:'browser-page',score:1,selected:false});
   }
  }catch{}
 }
 return [...rows.values()].sort((a,b)=>b.score-a.score).map(({score,...r})=>restricted?{...r,restricted:true}:r);
})()