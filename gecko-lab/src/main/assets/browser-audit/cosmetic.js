/* SPDX-License-Identifier: GPL-3.0-or-later */
(() => {
 // Exact advertising markers, not arbitrary class substrings or blanket video blocking.
 const selector='[data-ad-slot],[data-ad-client],[data-ad-unit],[data-advertisement="true"],ins.adsbygoogle,[id^="div-gpt-ad-"],[id^="google_ads_iframe_"],[data-ad-format],[aria-label="Advertisement" i],[aria-label="Publicité" i]';
 const protectedContent='video,audio,form,input,textarea,select,[role="dialog"],[role="main"],main,article,iframe:not([id^="google_ads_iframe_"])';
 const strong='[data-ad-slot],[data-ad-client],[data-ad-unit],[data-advertisement="true"],ins.adsbygoogle,[id^="div-gpt-ad-"],[id^="google_ads_iframe_"]';
 const hidden=new WeakSet(),pending=new Set();
 let scheduled=false,observer;
 function hide(el){
  if(!el||!el.matches(selector)||el.matches(protectedContent)||el.querySelector(protectedContent))return false;
  // A labelled container may contain useful controls. An explicit ad unit may
  // contain its own close button; do not leave a blank fixed box because of it.
  if(!el.matches(strong)&&(el.matches('button,a')||el.querySelector('button,a')))return false;
  if(el.style.getPropertyValue('display')==='none'||getComputedStyle(el).display==='none')return false;
  el.style.setProperty('display','none','important');
  if(hidden.has(el))return false;hidden.add(el);return true;
 }
 function flush(){
  scheduled=false;let count=0,processed=0;
  for(const el of pending){pending.delete(el);if(el.isConnected!==false&&hide(el))count++;if(++processed>=256)break;}
  if(count)browser.runtime.sendNativeMessage('zapnoria_tab',{kind:'cosmetic-hidden',count}).catch(()=>{});
  if(pending.size)schedule();
 }
 function schedule(){if(!scheduled){scheduled=true;setTimeout(flush,50);}}
 function collect(root){
  if(!root)return;
  if(root.matches?.(selector))pending.add(root);
  for(const el of root.querySelectorAll?.(selector)||[]){pending.add(el);if(pending.size>=4096)break;}
  if(pending.size)schedule();
 }
 function start(){
  if(!document.documentElement)return;
  collect(document.documentElement);
  observer=new MutationObserver(records=>{
   for(const r of records){
    if(r.type==='attributes'){if(r.target.matches?.(selector))pending.add(r.target);const parent=r.target.closest?.(selector);if(parent)pending.add(parent);}
    else{for(const el of r.addedNodes)if(el.nodeType===1)collect(el);const parent=r.target.closest?.(selector);if(parent)pending.add(parent);}
   }
   if(pending.size)schedule();
  });
  observer.observe(document.documentElement,{subtree:true,childList:true,attributes:true,attributeFilter:['id','class','data-ad-slot','data-ad-client','data-ad-unit','data-advertisement','data-ad-format','aria-label','style']});
  addEventListener('pagehide',()=>{observer.disconnect();pending.clear();},{once:true});
 }
 browser.runtime.sendNativeMessage('zapnoria_tab',{kind:'cosmetic-policy'}).then(enabled=>{
  if(enabled!==true)return;
  if(document.documentElement)start();else document.addEventListener('DOMContentLoaded',start,{once:true});
 }).catch(()=>{});
})();
