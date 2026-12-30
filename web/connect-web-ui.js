/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Preview UX deliberately requires comparison of a code on both screens.
function openLocalConnect(){
 const fr=ZI18n.language()==='fr',L=(en,frText)=>fr?frText:en;
 if(!ZacteLocalConnect.available()){toast(L('Local Web Connect requires a secure, compatible browser.','Connect Web local nécessite un navigateur compatible et sécurisé.'));return;}
 const d=ensureDialog('localConnectDialog');if(d.open)return;d.replaceChildren();d.className='local-connect-dialog';
 const make=(tag,txt,parent=d)=>{const el=document.createElement(tag);if(txt)el.textContent=txt;parent.append(el);return el;};
 const title=make('h2','Zacte Connect');title.id='localConnectTitle';d.setAttribute('aria-labelledby',title.id);
 make('p',L('Experimental local connection between two compatible Player screens. No account or external relay. Keep this window open.','Connexion locale expérimentale entre deux écrans Player compatibles. Aucun compte ni relais externe. Gardez cette fenêtre ouverte.'));
 const actions=make('div','');actions.className='actions';const button=(label,fn,parent=actions)=>{const b=make('button',label,parent);b.type='button';b.className='secondary';b.onclick=fn;return b;};
 const label=make('label',L('Invitation / response from the other screen','Invitation / réponse de l’autre écran'));const input=make('textarea','');input.id='connectExchange';label.htmlFor=input.id;input.maxLength=65536;input.rows=4;input.spellcheck=false;input.autocomplete='off';
 const status=make('p','');status.setAttribute('role','status');
 const outputLabel=make('label',L('Copy to the other screen','Copier vers l’autre écran'));const output=make('textarea','');output.id='connectOutput';outputLabel.htmlFor=output.id;output.readOnly=true;output.rows=4;output.spellcheck=false;
 const code=make('p','');code.className='connect-code';const verify=button(L('The codes match on both screens','Les codes correspondent sur les deux écrans'),()=>run(async()=>peer?.confirm()),d);verify.disabled=true;
 const addressLabel=make('label',L('Authorized HTTPS media address','Adresse HTTPS d’un média autorisé'));const address=make('input','');address.id='connectMediaAddress';addressLabel.htmlFor=address.id;address.type='password';address.maxLength=4096;address.autocomplete='off';address.placeholder='https://…';
 const send=button(L('Send media','Envoyer le média'),()=>run(async()=>{peer.sendMedia(address.value);address.value='';status.textContent=L('Sent. Waiting for approval.','Envoyé. En attente de validation.');}),d);send.disabled=true;
 const request=make('div','');request.className='connect-request';const close=button(L('Disconnect and close','Déconnecter et fermer'),()=>d.close(),d);let peer=null,busy=false,started=false;
 const state=s=>{verify.disabled=s.closed||!s.connected||!s.code||s.confirmed;send.disabled=!s.ready||s.pending;code.textContent=s.code?L('Compare on both screens: ','Comparez sur les deux écrans : ')+s.code:'';if(s.closed){status.textContent=L('Disconnected. Open a new session to retry.','Déconnecté. Ouvrez une nouvelle session pour réessayer.');request.replaceChildren();input.value='';output.value='';address.value='';}else if(s.ready){if(!s.incoming)request.replaceChildren();status.textContent=L('Verified local connection.','Connexion locale vérifiée.');}};
 const get=()=>peer||(peer=new ZacteLocalConnect.Peer({onState:state,onReceipt:r=>{status.textContent=({accepted:L('Accepted — playback not yet verified.','Accepté — lecture non encore vérifiée.'),declined:L('Declined.','Refusé.'),busy:L('Other screen is busy.','Autre écran occupé.'),timeout:L('No response.','Aucune réponse.')})[r.state];},onRequest:r=>{
  request.replaceChildren();make('p',L('Play media from ','Lire le média provenant de ')+r.host+'?',request);
  button(L('Play','Lire'),()=>{try{if(dialog.open||demoMode||peer.incoming?.id!==r.id||!peer.ready())throw Error();playMediaAddress(r.url);peer.respond(r.id,true);}catch{peer.respond(r.id,false);status.textContent=L('Media could not be opened.','Impossible d’ouvrir le média.');}request.replaceChildren();},request);
  button(L('Decline','Refuser'),()=>{peer.respond(r.id,false);request.replaceChildren();},request);
 }}));
 async function run(fn){if(busy)return;busy=true;try{await fn();}catch{status.textContent=L('Connection or media unavailable. Check both screens and the local network.','Connexion ou média indisponible. Vérifiez les deux écrans et le réseau local.');}finally{busy=false;}}
 button(L('Create invitation','Créer une invitation'),()=>run(async()=>{if(started)throw Error();started=true;output.value=await get().makeOffer();status.textContent=L('Copy the invitation to the second screen.','Copiez l’invitation sur le deuxième écran.');}));
 button(L('Accept invitation','Accepter l’invitation'),()=>run(async()=>{if(started)throw Error();started=true;output.value=await get().acceptOffer(input.value);input.value='';status.textContent=L('Copy the response to the first screen.','Copiez la réponse sur le premier écran.');}));
 button(L('Finish connection','Terminer la connexion'),()=>run(async()=>{if(!peer||!started)throw Error();await peer.acceptAnswer(input.value);input.value='';output.value='';status.textContent=L('Compare the code before confirming.','Comparez le code avant de confirmer.');}));
 button(L('Copy','Copier'),()=>run(async()=>{if(!output.value)throw Error();if(navigator.clipboard?.writeText)await navigator.clipboard.writeText(output.value);else{output.focus();output.select();}}));
 d.addEventListener('close',()=>{peer?.close();input.value=output.value=address.value='';d.replaceChildren();},{once:true});d.showModal();close.focus();
}
