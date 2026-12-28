/* SPDX-License-Identifier: Apache-2.0 */
(() => {
 let last=0,confirmed=false;
 const check=()=>{
  for(const v of document.querySelectorAll("video")){
   if(v.mediaKeys||v.srcObject||v.error||v.paused||v.readyState<2||!v.videoWidth)continue;
   const t=Number(v.currentTime);
   if(Number.isFinite(t)&&t>1&&t>last+0.05&&!confirmed){
    confirmed=true;
    browser.runtime.sendMessage({kind:"playback",decoded:true,progress:true}).catch(()=>{});
   }
   last=t;
  }
 };
 document.addEventListener("timeupdate",check,true);
 setInterval(check,500);
})();
