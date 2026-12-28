/* SPDX-License-Identifier: Apache-2.0 */
(() => {
 const states=new WeakMap();
 let lastDiagnostic="",confirmed=false;
 const send=message=>browser.runtime.sendMessage(message).catch(()=>{});
 const check=()=>{
  for(const v of document.querySelectorAll("video")){
   const t=Number(v.currentTime),previous=states.get(v);
   states.set(v,t);
   const state={kind:"player-state",ready:v.readyState,network:v.networkState,paused:v.paused,muted:v.muted,width:v.videoWidth,error:v.error?.code||0,position:Number.isFinite(t)?Math.floor(t*10):0,restricted:!!(v.mediaKeys||v.srcObject)};
   const encoded=JSON.stringify(state);
   if(encoded!==lastDiagnostic){lastDiagnostic=encoded;send(state);}
   if(state.restricted||state.error||state.paused||state.ready<2||!state.width)continue;
   if(Number.isFinite(t)&&t>1&&Number.isFinite(previous)&&t>previous+0.05&&!confirmed){
    confirmed=true;send({kind:"playback",decoded:true,progress:true});
   }
  }
 };
 send({kind:"content-ready",agent:String(navigator.userAgent||"").slice(0,512)});
 for(const event of ["timeupdate","loadedmetadata","playing","pause","error","waiting","canplay"])document.addEventListener(event,check,true);
 setInterval(check,500);
})();
