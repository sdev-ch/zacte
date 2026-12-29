/* SPDX-License-Identifier: GPL-3.0-or-later */
(() => {
 // Only explicit advertisement declarations, never arbitrary layout guesses.
 const selector='[data-ad-slot],[data-ad-client],[data-advertisement="true"]';
 const protectedContent='video,audio,form,input,textarea,select,button,[role="dialog"],[role="main"],main,article';
 const hidden=new WeakSet();
 let total=0;
 function hide(el){
  if(!el||hidden.has(el)||!el.matches(selector)||el.matches(protectedContent)||el.querySelector(protectedContent))return false;
  if(el.style.getPropertyValue('display')==='none'||getComputedStyle(el).display==='none')return false;
  el.style.setProperty('display','none','important');hidden.add(el);total++;return true;
 }
 function scan(){
  if(!document.documentElement)return;
  let count=0,walk=document.createTreeWalker(document.documentElement,1);
  for(let el=walk.nextNode(),i=0;el&&i<2048;el=walk.nextNode(),i++){if(hide(el))count++;}
  if(count)browser.runtime.sendNativeMessage('zapnoria_tab',{kind:'cosmetic-hidden',count:Math.min(count,2048)}).catch(()=>{});
 }
 // The native session owns the setting. Fail closed; no filtering until enabled.
 browser.runtime.sendNativeMessage('zapnoria_tab',{kind:'cosmetic-policy'}).then(enabled=>{
  if(enabled!==true)return;
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',scan,{once:true});else scan();
  setInterval(scan,2000);
 }).catch(()=>{});
})();
