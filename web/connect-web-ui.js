/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Preview UX deliberately requires comparison of a code on both screens.
function openLocalConnect(){
 const fr=ZI18n.language()==='fr',L=(en,frText)=>fr?frText:en;
 if(!ZacteLocalConnect.available()){toast(L('Local Web Connect requires a secure, compatible browser.','Connect Web local nécessite un navigateur compatible et sécurisé.'));return;}
 const d=ensureDialog('localConnectDialog');if(d.open)return;d.replaceChildren();d.className='local-connect-dialog';
 const previousFocus=document.activeElement;
 const make=(tag,txt,parent=d)=>{const el=document.createElement(tag);if(txt)el.textContent=txt;parent.append(el);return el;};
 const title=make('h2','Zacte Connect');title.id='localConnectTitle';d.setAttribute('aria-labelledby',title.id);
 make('p',L('Experimental local connection between two compatible Player screens. No account or external relay. Keep this window open.','Connexion locale expérimentale entre deux écrans Player compatibles. Aucun compte ni relais externe. Gardez cette fenêtre ouverte.'));
 const actions=make('div','');actions.className='actions';const button=(id,label,fn,parent=actions)=>{const b=make('button',label,parent);b.id=id;b.type='button';b.className='secondary';b.onclick=fn;const glyph=({"connectCreate":"pair","connectAccept":"connect-link","connectFinish":"connect","connectCopy":"copy","connectVerify":"check","connectSend":"send-media","connectClose":"disconnected","connectRestart":"reconnect","connectPlay":"play","connectDecline":"close"})[id];if(glyph&&typeof I==='function'&&window.ZacteFormIcons?.[glyph])b.insertAdjacentHTML('afterbegin',I(glyph));return b;};
 const label=make('label',L('Invitation / response from the other screen','Invitation / réponse de l’autre écran'));const input=make('textarea','');input.id='connectExchange';label.htmlFor=input.id;input.maxLength=65536;input.rows=4;input.spellcheck=false;input.autocomplete='off';
 const status=make('p','');status.id='connectStatus';status.setAttribute('role','status');status.setAttribute('aria-live','polite');
 const outputLabel=make('label',L('Copy to the other screen','Copier vers l’autre écran'));const output=make('textarea','');output.id='connectOutput';outputLabel.htmlFor=output.id;output.readOnly=true;output.rows=4;output.spellcheck=false;output.autocomplete='off';
 const code=make('p','');code.className='connect-code';code.id='connectCode';const verify=button('connectVerify',L('The codes match on both screens','Les codes correspondent sur les deux écrans'),()=>run(async()=>peer.confirm()),d);
 const addressLabel=make('label',L('Authorized HTTPS media address','Adresse HTTPS d’un média autorisé'));const address=make('input','');address.id='connectMediaAddress';addressLabel.htmlFor=address.id;address.type='password';address.maxLength=4096;address.autocomplete='off';address.placeholder='https://…';
 const send=button('connectSend',L('Send media','Envoyer le média'),()=>run(async()=>{peer.sendMedia(address.value);address.value='';status.textContent=L('Sent. Waiting for approval.','Envoyé. En attente de validation.');}),d);
 const request=make('div','');request.className='connect-request';
 let peer=null,busy=false,phase='idle',epoch=0,snapshot=null;
 const close=button('connectClose',L('Disconnect and close','Déconnecter et fermer'),()=>d.close(),d);
 const restart=button('connectRestart',L('Restart pairing','Recommencer l’association'),()=>reset(true),d);
 const create=button('connectCreate',L('Create invitation','Créer une invitation'),()=>run(async(ticket)=>{phase='creating';sync();const result=await get().makeOffer();if(!current(ticket))return;output.value=result;phase='offer';status.textContent=L('Copy the invitation to the second screen.','Copiez l’invitation sur le deuxième écran.');},true));
 const accept=button('connectAccept',L('Accept invitation','Accepter l’invitation'),()=>run(async(ticket)=>{phase='answering';sync();const result=await get().acceptOffer(input.value);if(!current(ticket))return;output.value=result;input.value='';phase='exchange';status.textContent=L('Copy the response to the first screen.','Copiez la réponse sur le premier écran.');},true));
 const finish=button('connectFinish',L('Finish connection','Terminer la connexion'),()=>run(async(ticket)=>{await peer.acceptAnswer(input.value);if(!current(ticket))return;input.value='';output.value='';phase='exchange';status.textContent=L('Compare the code before confirming.','Comparez le code avant de confirmer.');},true));
 const copy=button('connectCopy',L('Copy','Copier'),()=>run(async(ticket)=>{try{if(!navigator.clipboard?.writeText)throw Error();await navigator.clipboard.writeText(output.value);if(current(ticket))status.textContent=L('Copied. Share only with the intended screen.','Copié. Partagez uniquement avec l’écran voulu.');}catch{if(current(ticket)){output.focus();output.select();status.textContent=L('Text selected. Copy it manually.','Texte sélectionné. Copiez-le manuellement.');}}}));
 const syncPlayback=button('connectSyncPlayback',L('Synchronize playback','Synchroniser la lecture'),()=>{if(demoMode)return;d.addEventListener('close',()=>openPlaybackSync(),{once:true});d.close();},d);syncPlayback.hidden=!!demoMode;
 const current=ticket=>d.open&&ticket===epoch;
 function sync(){
  const ready=!!snapshot?.ready,canPaste=phase==='idle'||phase==='offer';
  create.disabled=busy||phase!=='idle';accept.disabled=busy||phase!=='idle'||!input.value.trim();
  finish.disabled=busy||phase!=='offer'||!input.value.trim();copy.disabled=busy||!output.value;
  input.disabled=busy||!canPaste;verify.disabled=busy||!snapshot?.connected||!snapshot?.code||!!snapshot?.confirmed||!!snapshot?.closed;
  address.disabled=busy||!ready||!!snapshot?.pending;send.disabled=busy||!ready||!!snapshot?.pending||!address.value.trim();
  restart.disabled=phase==='idle'&&!peer&&!busy;d.dataset.connectPhase=phase;
 }
 function reset(clearInput){
  epoch++;const old=peer;peer=null;snapshot=null;busy=false;phase='idle';old?.close();
  request.replaceChildren();output.value='';address.value='';code.textContent='';if(clearInput)input.value='';
  status.textContent=L('Create or accept an invitation to start.','Créez ou acceptez une invitation pour commencer.');sync();
 }
 function state(s){
  const wasReady=!!snapshot?.ready;snapshot=s;code.textContent=s.code?L('Compare on both screens: ','Comparez sur les deux écrans : ')+s.code:'';
  if(s.closed){phase='closed';status.textContent=L('Disconnected. Restart pairing to retry.','Déconnecté. Recommencez l’association pour réessayer.');request.replaceChildren();input.value=output.value=address.value='';}
  else if(s.ready){phase='ready';if(!s.incoming)request.replaceChildren();if(!wasReady){output.value='';input.value='';status.textContent=L('Verified local connection.','Connexion locale vérifiée.');}}
  sync();
 }
 function get(){
  if(peer)return peer;
  const session=epoch;
  peer=new ZacteLocalConnect.Peer({onState:s=>{if(current(session))state(s);},onReceipt:r=>{if(!current(session))return;status.textContent=({accepted:L('Accepted — playback not yet verified.','Accepté — lecture non encore vérifiée.'),declined:L('Declined.','Refusé.'),busy:L('Other screen is busy.','Autre écran occupé.'),timeout:L('No response. Restart pairing to retry.','Aucune réponse. Recommencez l’association.')})[r.state];},onRequest:r=>{
   if(!current(session))return;
   request.replaceChildren();make('p',L('Play media from ','Lire le média provenant de ')+r.host+'?',request);
   button('connectPlay',L('Play','Lire'),()=>{try{if(!current(session)||dialog.open||demoMode||peer.incoming?.id!==r.id||!peer.ready())throw Error();playMediaAddress(r.url);peer.respond(r.id,true);}catch{if(current(session)){peer?.respond(r.id,false);status.textContent=L('Media could not be opened.','Impossible d’ouvrir le média.');}}request.replaceChildren();},request);
   button('connectDecline',L('Decline','Refuser'),()=>{if(current(session))peer.respond(r.id,false);request.replaceChildren();},request);
  }});
  return peer;
 }
 async function run(fn,pairing=false){
  if(busy||!d.open)return;const ticket=epoch;busy=true;sync();
  try{await fn(ticket);}catch{if(current(ticket)){if(pairing)reset(false);status.textContent=L('Connection or media unavailable. Check both screens and the local network.','Connexion ou média indisponible. Vérifiez les deux écrans et le réseau local.');}}
  finally{if(current(ticket)){busy=false;sync();}}
 }
 input.addEventListener('input',sync);address.addEventListener('input',sync);
 d.addEventListener('close',()=>{epoch++;const old=peer;peer=null;old?.close();input.value=output.value=address.value='';d.replaceChildren();if(previousFocus?.isConnected)previousFocus.focus({preventScroll:true});},{once:true});
 d.showModal();reset(true);close.focus();
}
