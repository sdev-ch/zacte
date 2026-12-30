/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Experimental local transport. No signaling server, ICE servers, storage or remote code.
(function(root){
 const MAX_TOKEN=65536, MAX_FRAME=8192, ID=/^[a-f0-9]{32}$/;
 const hex=b=>Array.from(b,x=>x.toString(16).padStart(2,'0')).join('');
 const newId=()=>hex(crypto.getRandomValues(new Uint8Array(16)));
 const available=()=>!!(root.isSecureContext&&root.crypto?.subtle&&root.RTCPeerConnection);
 const link=raw=>{
  if(typeof raw!=='string'||raw.length>4096||raw!==raw.trim()||/[\u0000-\u0020\u007f]/.test(raw))throw Error('invalid media address');
  const u=new URL(raw);
  if(u.protocol!=='https:'||!u.hostname||u.username||u.password||u.hash)throw Error('HTTPS media address required');
  return raw;
 };
 function token(raw,type){
  if(typeof raw!=='string'||raw.length>MAX_TOKEN)throw Error('invalid invitation');
  const x=JSON.parse(raw);
  if(!x||x.v!==1||x.type!==type||typeof x.sdp!=='string'||x.sdp.length>MAX_TOKEN||typeof x.id!=='string'||!ID.test(x.id))throw Error('invalid invitation');
  const lines=x.sdp.split(/\r?\n/),media=lines.filter(l=>l.startsWith('m='));
  if(media.length!==1||!media[0].startsWith('m=application ')||!lines.some(l=>l.startsWith('a=fingerprint:sha-256 '))||lines.some(l=>l.startsWith('a=candidate:')&&!/\btyp host\b/.test(l)))throw Error('unsupported invitation');
  return {v:1,type,id:x.id,sdp:x.sdp};
 }
 async function digest(offer,answer){
  const raw=JSON.stringify([offer.id,offer.sdp,answer.sdp]);
  return hex(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode(raw))));
 }
 class Peer {
  constructor({onState=()=>{},onRequest=()=>{},onReceipt=()=>{}}={}){
   if(!available())throw Error('secure WebRTC unavailable');
   this.onState=onState;this.onRequest=onRequest;this.onReceipt=onReceipt;this.closed=false;this.confirmed=false;this.remoteConfirmed=false;this.hash='';this.offer=null;this.answer=null;this.channel=null;this.incoming=null;this.outgoing=null;this.seen=new Set();
   this.pc=new RTCPeerConnection({iceServers:[]});
   this.pc.ondatachannel=e=>{if(this.channel||e.channel.label!=='zacte-connect-1'){e.channel.close();return;}this.attach(e.channel);};
   this.pc.onconnectionstatechange=()=>{if(['failed','closed'].includes(this.pc.connectionState))this.close();else this.emit();};
   this.expire=setTimeout(()=>{if(!this.ready())this.close();},300000);
  }
  emit(){this.onState({closed:this.closed,connected:this.channel?.readyState==='open',code:this.hash.slice(0,16).match(/.{1,4}/g)?.join(' ')||'',confirmed:this.confirmed,ready:this.ready(),pending:!!this.outgoing,incoming:!!this.incoming});}
  ready(){return !this.closed&&this.channel?.readyState==='open'&&!!this.hash&&this.confirmed&&this.remoteConfirmed;}
  attach(ch){
   this.channel=ch;ch.onopen=()=>{this.tryVerify();this.emit();};ch.onclose=()=>this.close();ch.onerror=()=>this.close();ch.onmessage=e=>{try{this.message(e.data);}catch{this.close();}};
  }
  async gathered(){
   if(this.pc.iceGatheringState==='complete')return;
   await new Promise((resolve,reject)=>{
    const done=()=>{if(this.pc.iceGatheringState==='complete'){clearTimeout(timer);this.pc.removeEventListener('icegatheringstatechange',done);resolve();}};
    const timer=setTimeout(()=>{this.pc.removeEventListener('icegatheringstatechange',done);reject(Error('local gathering timed out'));},12000);
    this.pc.addEventListener('icegatheringstatechange',done);done();
   });
  }
  async makeOffer(){
   if(this.closed||this.offer)throw Error('already started');
   this.attach(this.pc.createDataChannel('zacte-connect-1',{ordered:true}));
   await this.pc.setLocalDescription(await this.pc.createOffer());await this.gathered();
   this.offer=token(JSON.stringify({v:1,type:'offer',id:newId(),sdp:this.pc.localDescription.sdp}),'offer');return JSON.stringify(this.offer);
  }
  async acceptOffer(raw){
   if(this.closed||this.offer)throw Error('already started');
   this.offer=token(raw,'offer');await this.pc.setRemoteDescription({type:'offer',sdp:this.offer.sdp});
   await this.pc.setLocalDescription(await this.pc.createAnswer());await this.gathered();
   this.answer=token(JSON.stringify({v:1,type:'answer',id:this.offer.id,sdp:this.pc.localDescription.sdp}),'answer');
   this.hash=await digest(this.offer,this.answer);this.emit();return JSON.stringify(this.answer);
  }
  async acceptAnswer(raw){
   if(this.closed||!this.offer||this.answer)throw Error('unexpected answer');
   const a=token(raw,'answer');if(a.id!==this.offer.id)throw Error('wrong invitation');
   this.answer=a;this.hash=await digest(this.offer,a);await this.pc.setRemoteDescription({type:'answer',sdp:a.sdp});this.emit();
  }
  confirm(){if(this.closed||!this.hash||this.channel?.readyState!=='open')throw Error('not connected');this.confirmed=true;this.tryVerify();this.emit();}
  tryVerify(){if(this.confirmed&&this.channel?.readyState==='open')this.write({type:'verify',hash:this.hash});}
  write(x){
   const raw=JSON.stringify({v:1,...x});if(this.closed||this.channel?.readyState!=='open'||raw.length>MAX_FRAME||this.channel.bufferedAmount>MAX_FRAME*4)throw Error('channel unavailable');this.channel.send(raw);
  }
  message(raw){
   if(typeof raw!=='string'||raw.length>MAX_FRAME)throw Error('frame');
   const x=JSON.parse(raw);if(!x||x.v!==1)throw Error('version');
   if(x.type==='verify'){if(!this.hash||x.hash!==this.hash)throw Error('verification mismatch');this.remoteConfirmed=true;this.emit();return;}
   if(!this.ready()||typeof x.id!=='string'||!ID.test(x.id))throw Error('unauthorized frame');
   if(x.type==='media'){
    link(x.url);
    if(this.seen.has(x.id)||this.seen.size>=256)throw Error('duplicate or session limit');
    this.seen.add(x.id);
    if(this.incoming){this.write({type:'receipt',id:x.id,state:'busy'});return;}
    this.incoming={id:x.id,url:x.url};this.incomingTimer=setTimeout(()=>this.respond(x.id,false),60000);this.emit();
    this.onRequest({id:x.id,url:x.url,host:new URL(x.url).hostname});return;
   }
   if(x.type==='receipt'&&['accepted','declined','busy'].includes(x.state)&&this.outgoing?.id===x.id){
    clearTimeout(this.outgoingTimer);this.outgoing=null;this.emit();this.onReceipt({id:x.id,state:x.state});return;
   }
   throw Error('unexpected message');
  }
  sendMedia(url){
   if(!this.ready()||this.outgoing)throw Error('not ready or busy');
   const id=newId();this.write({type:'media',id,url:link(url)});this.outgoing={id};
   this.outgoingTimer=setTimeout(()=>{this.outgoing=null;this.close();this.onReceipt({id,state:'timeout'});},65000);this.emit();return id;
  }
  respond(id,accepted){
   if(this.incoming?.id!==id||!this.ready())return false;
   clearTimeout(this.incomingTimer);this.incoming=null;try{this.write({type:'receipt',id,state:accepted?'accepted':'declined'});}catch{this.close();return false;}this.emit();return true;
  }
  close(){
   if(this.closed)return;this.closed=true;clearTimeout(this.expire);clearTimeout(this.incomingTimer);clearTimeout(this.outgoingTimer);this.incoming=null;this.outgoing=null;this.offer=null;this.answer=null;this.hash='';this.seen.clear();
   try{this.channel?.close();}catch{}try{this.pc.close();}catch{}this.emit();
  }
 }
 root.ZacteLocalConnect=Object.freeze({available,Peer,validateMedia:link});
})(globalThis);
