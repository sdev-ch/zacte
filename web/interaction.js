/* SPDX-License-Identifier: GPL-3.0-or-later — shared, local interaction primitives. */
'use strict';
(() => {
 const interactive='button,a,input,select,textarea,summary,[contenteditable],[role=button]';
 const reduced=()=>matchMedia('(prefers-reduced-motion: reduce)').matches;
 // Touch only, primary pointer, axis lock, no global gesture interception.
 function gesture(surface,{axis='x',enabled=()=>true,accept=()=>true,move=()=>{},finish=()=>{},cancel=()=>{}}){
  let state=null,suppressClick=false;
  surface.addEventListener('click',e=>{if(suppressClick&&e.detail!==0){suppressClick=false;e.preventDefault();e.stopImmediatePropagation();}},true);
  function reset(){const s=state;state=null;if(s){try{if(surface.hasPointerCapture(s.id))surface.releasePointerCapture(s.id);}catch{}}return s;}
  function abort(){if(reset())cancel();}
  surface.addEventListener('pointerdown',e=>{suppressClick=false;if(state||e.pointerType!=='touch'||!e.isPrimary||!enabled()||e.target.closest(interactive))return;state={id:e.pointerId,x:e.clientX,y:e.clientY,locked:false};try{surface.setPointerCapture(e.pointerId);}catch{}});
  surface.addEventListener('pointermove',e=>{if(!state||state.id!==e.pointerId)return;const dx=e.clientX-state.x,dy=e.clientY-state.y,a=axis==='x'?dx:dy,b=axis==='x'?dy:dx;if(!state.locked){if(Math.max(Math.abs(a),Math.abs(b))<9)return;if(Math.abs(a)<Math.abs(b)*1.25||!accept(a)){abort();return;}state.locked=true;}move(a);});
  surface.addEventListener('pointerup',e=>{if(!state||state.id!==e.pointerId)return;const dx=e.clientX-state.x,dy=e.clientY-state.y,a=axis==='x'?dx:dy,b=axis==='x'?dy:dx;const s=reset();if(s.locked&&Math.abs(a)>=64&&Math.abs(a)>Math.abs(b)*1.25&&accept(a)){suppressClick=true;finish(a);}else cancel();});
  surface.addEventListener('pointercancel',abort);surface.addEventListener('lostpointercapture',abort);
 }
 function dismiss(panel,handle,{axis='y',direction=()=>1,enabled=()=>true}={}){
  if(!handle)return;let settle=null;
  // Chromium can suppress the next independent tap after a touch drag even
  // when pointer events completed normally. Cancel compatibility mouse
  // synthesis on this dedicated non-interactive handle only. Never cancel
  // the close button, form controls, content scrolling or story gestures.
  handle.addEventListener('touchstart',e=>{
   if(panel.open&&enabled()&&e.touches.length===1&&!e.target.closest(interactive)&&e.cancelable)e.preventDefault();
  },{passive:false});
  const clear=()=>{if(settle){settle.cancel();settle=null;}panel.style.removeProperty('translate');panel.classList.remove('touch-dragging');};
  function restore(){const offset=panel.style.translate;clear();if(offset&&!reduced()&&panel.open&&panel.animate){settle=panel.animate([{translate:offset},{translate:'0px 0px'}],{duration:180,easing:'cubic-bezier(.2,.75,.25,1)'});settle.onfinish=()=>{settle=null;};}}
  gesture(handle,{axis,enabled:()=>panel.open&&enabled(),accept:a=>a*direction()>0,move:a=>{if(reduced())return;if(settle){settle.cancel();settle=null;}panel.classList.add('touch-dragging');const dist=Math.min(Math.abs(a),axis==='y'?panel.clientHeight:panel.clientWidth)*direction();panel.style.translate=axis==='y'?'0px '+dist+'px':dist+'px 0px';},finish:()=>{requestAnimationFrame(()=>{clear();if(panel.open)panel.close();});},cancel:restore});
  panel.addEventListener('close',clear);
 }
 window.ZacteTouch=Object.freeze({gesture,dismiss});
})();
