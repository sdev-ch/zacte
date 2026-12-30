/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Only complete, published releases. Offline fallback links stay on the last known public version.
(async()=>{
 const current='0.1.4',owner='sdev-ch/zacte',root='https://github.com/'+owner+'/releases/download/';
 const tagPattern=/^v(\d+)\.(\d+)\.(\d+)(?:-preview\.(\d+)(?:\.(\d+))?)?$/;
 const suffixes=['Android-Preview.apk','Windows-x64-Setup.exe','Windows-x64-Portable.exe','Remote-Preview.apk','Browser-Preview.apk','Chrome-Extension.zip'];
 const fixed=['SHA256SUMS-ANDROID.txt','SHA256SUMS-WINDOWS.txt','WINDOWS-SIGNATURES.txt','SHA256SUMS-REMOTE.txt','SHA256SUMS-BROWSER.txt','SHA256SUMS-EXTENSION.txt'];
 const parse=r=>{const m=tagPattern.exec(r?.tag_name||'');return m?{r,version:m.slice(1,4).join('.'),rank:[...m.slice(1,4).map(Number),m[4]===undefined?Number.MAX_SAFE_INTEGER:Number(m[4]),Number(m[5]||0)]}:null;};
 const cmp=(a,b)=>{for(let i=0;i<5;i++)if(a.rank[i]!==b.rank[i])return b.rank[i]-a.rank[i];return 0;};
 const ctrl=new AbortController(),timer=setTimeout(()=>ctrl.abort(),4000);
 try{
  const response=await fetch('https://api.github.com/repos/'+owner+'/releases?per_page=30',{signal:ctrl.signal,credentials:'omit',referrerPolicy:'no-referrer'});
  if(!response.ok)return;const data=await response.json();if(!Array.isArray(data))return;
  const candidates=data.filter(r=>!r.draft&&Array.isArray(r.assets)).map(parse).filter(x=>x&&x.version===current).sort(cmp);
  const latest=candidates.find(({r,version})=>[...suffixes.map(s=>'Zapnoria-'+version+'-'+s),...fixed].every(name=>r.assets.some(a=>a.name===name&&a.state==='uploaded'&&a.size>0&&a.browser_download_url===root+r.tag_name+'/'+name)));
  if(!latest)return;
  for(const a of document.querySelectorAll('a[data-asset-suffix]')){
    const old=a.dataset.assetSuffix,suffix=suffixes.find(s=>old===s),name=suffix?'Zapnoria-'+latest.version+'-'+suffix:old;
    if((suffix||fixed.includes(name))&&!a.href.includes('/v0.1.5-preview-'))a.href=root+latest.r.tag_name+'/'+name;
  }
  for(const el of document.querySelectorAll('[data-release-tag]'))if(!el.textContent.startsWith('v0.1.5-preview-'))el.textContent=latest.r.tag_name;
 }catch{}finally{clearTimeout(timer);}
})();

/* Activate a complete published 0.1.5 preview only when all required assets exist. */
(async()=>{try{
 const repo='sdev-ch/zacte',root='https://github.com/'+repo+'/releases/download/';
 const response=await fetch('https://api.github.com/repos/'+repo+'/releases?per_page=30',{signal:AbortSignal.timeout(6000),credentials:'omit',referrerPolicy:'no-referrer'});if(!response.ok)return;
 const releases=await response.json();if(!Array.isArray(releases))return;
 const required=['Zacte-0.1.5-Player-Android-TV.apk','Zacte-0.1.5-Player-Android-Mobile.apk','Zacte-0.1.5-Remote-Android.apk','Zacte-0.1.5-Windows-x64-Setup.exe','Zacte-0.1.5-Windows-x64-Portable.exe','Zacte-0.1.5-Browser-Mobile-arm64.apk','Zacte-0.1.5-Browser-TV-arm64.apk','Zacte-0.1.5-Browser-TV-x86_64.apk','Zacte-0.1.5-Web-Preview.zip','SHA256SUMS.txt','PROVENANCE.json'];
 // A Form site must never silently serve a previous green or different source build.
 const buildResponse=await fetch('build.json',{cache:'no-cache',signal:AbortSignal.timeout(3000)});
 if(!buildResponse.ok)return;const build=await buildResponse.json();
 if(build.version!=='0.1.5'||!/^[0-9a-f]{40}$/.test(build.commit||''))return;
 const expectedTag='v0.1.5-preview-'+build.commit.slice(0,12);
 const release=releases.find(r=>!r.draft&&r.prerelease&&r.tag_name===expectedTag&&r.target_commitish===build.commit&&required.every(name=>r.assets?.some(a=>a.name===name&&a.state==='uploaded'&&a.size>0&&a.browser_download_url===root+r.tag_name+'/'+name)));
 if(!release)return;
 const prefix=root+release.tag_name+'/';
 const refresh=()=>{const fr=document.documentElement.lang==='fr';for(const a of document.querySelectorAll('[data-preview-asset]')){a.href=prefix+a.dataset.previewAsset;a.removeAttribute('aria-disabled');if(a.hasAttribute('data-preview-only'))continue;a.textContent=(fr?'Télécharger ':'Download ')+(a.dataset.previewAsset.endsWith('.apk')?'APK':'EXE')+' · 0.1.5 ↓';}for(const el of document.querySelectorAll('[data-release-tag]'))el.textContent=release.tag_name;
 const status=document.querySelector('#previewStatus');if(status){status.textContent=fr?'Form 2.0 · preview 0.1.5 de cette révision · validation physique encore ouverte.':'Form 2.0 · matching 0.1.5 preview · physical acceptance still pending.';const link=document.createElement('a');link.href=prefix+'SHA256SUMS.txt';link.textContent=' SHA-256';status.append(link);}
 const notice=document.querySelector('[data-t=nextNotice]');if(notice)notice.textContent=fr?'La preview 0.1.5 est disponible. Ce n’est pas une version stable.':'0.1.5 preview is available. This is not a stable release.';
 const version=document.querySelector('[data-t=edVersion]');if(version)version.textContent=fr?'Form 2.0 · preview publique 0.1.5':'Form 2.0 · public preview 0.1.5';
 const old=document.querySelector('[data-t=preview]');if(old)old.textContent=fr?'Preview 0.1.5 · versions distinctes, non certifiées pour la production.':'0.1.5 preview · separate editions, not production certified.';
 const remote=document.querySelector('[data-t=remoteNotice]');if(remote)remote.textContent=fr?'Utilisez des éditions 0.1.5 compatibles sur vos appareils.':'Use matching 0.1.5 preview builds.';
 };
 refresh();document.querySelector('#language')?.addEventListener('change',refresh);
}catch{}})();
