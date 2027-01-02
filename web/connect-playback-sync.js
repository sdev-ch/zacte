/* SPDX-License-Identifier: AGPL-3.0-only — Copyright 2027 AIO */
'use strict';
(function(root){
 function open(adapter){
  if(!root.ZacteLocalConnect?.available()||!root.ZacteConnectStore)throw Error('secure Connect unavailable');
  let d=document.getElementById('playbackSyncDialog');
  if(!d){d=document.createElement('dialog');d.id='playbackSyncDialog';document.body.append(d);}
  if(d.open)return;d.replaceChildren();const focus=document.activeElement,L=(en,fr)=>adapter.fr?fr:en;
  const make=(tag,txt,parent=d)=>{const el=document.createElement(tag);el.textContent=txt||'';parent.append(el);return el;};
  const group=txt=>{const el=make('fieldset');make('legend',txt,el);return el;};
  function field(parent,id,txt,type='text'){
   const label=make('label',txt,parent),el=make(type==='textarea'||type==='select'?type:'input','',parent);
   el.id=id;label.htmlFor=id;if(el.tagName==='INPUT')el.type=type;el.autocomplete='off';el.spellcheck=false;return el;
  }
  function button(parent,id,txt,fn){const el=make('button',txt,parent);el.type='button';el.id=id;el.className='secondary';el.onclick=()=>run(fn);return el;}
  let store=null,peer=null,busy=false,epoch=0,ready=false,phase='idle',record=null,selectedKey='',selectedId='',selectedRef='',selectedPeer='',remembered=false,session=0,autoStarted=false;
  const active=t=>d.open&&epoch===t;
  const validKey=x=>typeof x==='string'&&/^[a-f0-9]{32}$/.test(x);
  const newKey=()=>Array.from(crypto.getRandomValues(new Uint8Array(16)),x=>x.toString(16).padStart(2,'0')).join('');
  let ownId='';
  const title=make('h2',L('Playback sync','Synchronisation de lecture'));title.id='syncTitle';d.setAttribute('aria-labelledby',title.id);
  make('p',L('Select the same film, series or podcast on both trusted screens, then exchange one invitation and its response. No media URL is sent.','Sélectionnez le même film, la même série ou le même podcast sur les deux écrans de confiance, puis échangez une invitation et sa réponse. Aucune adresse média n’est transmise.'));
  const status=make('p');status.id='syncStatus';status.setAttribute('role','status');const say=txt=>{status.textContent=txt;};
  const vault=group(L('Private vault','Coffre privé')),pass=field(vault,'syncPass',L('Passphrase (12 characters minimum)','Phrase secrète (12 caractères minimum)'),'password');pass.maxLength=1024;
  const unlock=button(vault,'syncUnlock',L('Create or unlock','Créer ou ouvrir'),async t=>{
   const password=pass.value;pass.value='';
   const next=await(root.ZacteConnectStore.exists().then(exists=>exists?root.ZacteConnectStore.unlock(password):root.ZacteConnectStore.create(password)));
   if(!active(t)){await next.lock();return;}store=next;const identity=await store.publicIdentity();if(!active(t))return;ownId=identity.id;own.value=JSON.stringify(identity);await refresh(t);say(L('Vault open. Verify the other screen identity.','Coffre ouvert. Vérifiez l’identité de l’autre écran.'));
  });
  const assoc=group(L('Associated screen','Écran associé'));
  const own=field(assoc,'syncOwnIdentity',L('My public identity','Mon identité publique'),'textarea');own.readOnly=true;
  const other=field(assoc,'syncRemoteIdentity',L('Other screen public identity','Identité publique de l’autre écran'),'textarea');other.maxLength=2048;
  const fp=field(assoc,'syncFingerprint',L('Fingerprint verified on the other screen','Empreinte vérifiée sur l’autre écran'));fp.maxLength=64;
  const pin=button(assoc,'syncPin',L('Trust this screen','Associer cet écran'),async t=>{
   const x=JSON.parse(other.value),f=fp.value.trim().toLowerCase();
   if(!x||typeof x.publicKey!=='string'||x.fingerprint!==f||x.id!==f.slice(0,32))throw Error('identity mismatch');
   await store.pinPeer(x.publicKey,f);if(!active(t))return;other.value=fp.value='';await refresh(t,x.id);
  });
  const peers=field(assoc,'syncPeer',L('Trusted screen','Écran de confiance'),'select');
  const name=field(assoc,'syncScreenName',L('Screen name (only on this device)','Nom de l’écran (uniquement sur cet appareil)'));name.maxLength=48;
  const rename=button(assoc,'syncRenameScreen',L('Save name','Enregistrer le nom'),async t=>{const id=peers.value;await store.renamePeer(id,name.value.trim());if(active(t))await refresh(t,id);});
  const revoke=button(assoc,'syncRevoke',L('Forget screen','Oublier cet écran'),async t=>{await store.revoke(peers.value);await refresh(t);});
  const media=group(L('Shared media','Média partagé')),local=field(media,'syncMedia',L('Local film, series or podcast','Film, série ou podcast local'),'select'),key=field(media,'syncKey',L('Same random media key on both screens','Même clé média aléatoire sur les deux écrans'));key.maxLength=32;
  const rememberedLabel=make('p','',media);rememberedLabel.id='syncRemembered';rememberedLabel.setAttribute('role','status');
  const generate=button(media,'syncGenerate',L('Generate shared key','Générer la clé partagée'),()=>{key.value=newKey();});
  const transport=group(L('Local connection','Connexion locale')),input=field(transport,'syncExchange',L('Invitation or response from other screen','Invitation ou réponse de l’autre écran'),'textarea'),output=field(transport,'syncOutput',L('Copy to the other screen','Copier sur l’autre écran'),'textarea');input.maxLength=66000;output.readOnly=true;
  const copyOut=button(transport,'syncCopyInvitation',L('Copy invitation or response','Copier l’invitation ou la réponse'),async t=>{try{await navigator.clipboard.writeText(output.value);if(active(t))say(L('Copied. Share only with the selected screen.','Copié. Partagez uniquement avec l’écran choisi.'));}catch{if(active(t)){output.focus();output.select();say(L('Text selected. Copy it manually.','Texte sélectionné. Copiez-le manuellement.'));}}});
  const create=button(transport,'syncCreate',L('Create invitation','Créer une invitation'),async t=>{
   if(!key.value.trim())key.value=newKey();
   await prepare(t);if(!active(t))return;const raw=await peer.makeOffer();
   if(active(t)){output.value=JSON.stringify({v:1,type:'zacte-playback-invitation',key:selectedKey,offer:raw});phase='offer';say(L('Copy this invitation to the selected screen.','Copiez cette invitation sur l’écran choisi.'));}
  });
  const accept=button(transport,'syncAccept',L('Accept invitation','Accepter l’invitation'),async t=>{
   const raw=await readInvitation(t);if(!active(t))return;
   await prepare(t);if(!active(t))return;const response=await peer.acceptOffer(raw);
   if(active(t)){output.value=response;input.value='';phase=ready?'ready':'answer';say(L('Copy the response to the first screen.','Copiez la réponse sur le premier écran.'));}
  });
  const finish=button(transport,'syncFinish',L('Finish connection','Terminer la connexion'),async t=>{await peer.acceptAnswer(input.value);if(active(t)){input.value=output.value='';phase=ready?'ready':'answer';}});
  const positions=group(L('Playback position','Position de lecture')),detail=make('p','',positions);detail.id='syncPosition';detail.setAttribute('aria-live','polite');
  const save=button(positions,'syncSave',L('Send my saved position','Envoyer ma position enregistrée'),async t=>{
   await verifySelection(t);
   const value=adapter.snapshot(selectedId);if(!value)throw Error('no local position');say(L('Waiting for confirmation.','En attente de confirmation.'));const r=await peer.sendStoredCheckpoint(selectedKey,value);if(active(t)){record=r;draw();}
  });
  const stage=button(positions,'syncStageAll',L('Share my position with associated screens','Partager ma position avec les écrans associés'),async t=>{
   if(!store||!rows.has(local.value))throw Error('media unavailable');
   const id=local.value,ref=await adapter.binding(id),value=adapter.snapshot(id);
   if(!active(t)||!value)throw Error('no local position');
   if(peer)await verifySelection(t);
   const targets=await store.stageMedia(ref,value);
   if(!active(t))return;
   say(L('Position queued for ','Position en attente pour ')+targets.length+L(' associated screens.',' écrans associés.'));
   if(ready&&peer&&selectedId===id){const next=await peer.sendPendingCheckpoint(selectedKey);if(active(t)&&next){record=next;draw();}}
  });
  const retry=button(positions,'syncRetry',L('Retry saved position','Renvoyer la position'),async t=>{await verifySelection(t);const r=await peer.resendStoredCheckpoint(selectedKey);if(active(t)&&!r)say(L('No local record to resend.','Aucune position locale à renvoyer.'));});
  const clear=button(positions,'syncClear',L('Clear shared position','Effacer la position partagée'),async t=>{await verifySelection(t);const r=await peer.sendStoredCheckpoint(selectedKey,{state:'cleared'});if(active(t)){record=r;draw();}});
  const apply=button(positions,'syncApply',L('Use position in my library','Utiliser la position dans ma bibliothèque'),async t=>{
   const connected=!!peer,id=connected?selectedPeer:peers.value,mediaId=connected?selectedId:local.value,shown=record;
   if(!shown||(!connected&&!remembered))throw Error('no saved position');
   if(connected)await verifySelection(t);
   const ref=await adapter.binding(mediaId),binding=await store.binding(id,ref);
   if(!active(t)||binding?.key!==shown.key)throw Error('association changed');
   const latest=await store.checkpoint(id,binding.key);
   if(!active(t)||(connected&&!peer?.checkpointReady())||(!connected&&(peer||peers.value!==id||local.value!==mediaId))||!latest||JSON.stringify(latest)!==JSON.stringify(shown)){
    if(active(t)){record=latest;draw();}throw Error('position changed; review again');
   }
   adapter.apply(mediaId,latest);say(L('Position applied. Open the media to resume.','Position appliquée. Ouvrez le média pour reprendre.'));
  });
  const switchScreen=button(transport,'syncSwitchScreen',L('Disconnect and choose another screen','Déconnecter et choisir un autre écran'),async t=>{
   session++;const previous=peer;peer=null;ready=false;phase='idle';record=null;selectedKey=selectedId=selectedRef=selectedPeer='';autoStarted=false;input.value=output.value='';previous?.close();await restoreBinding(t);draw();say(L('Choose an associated screen.','Choisissez un écran associé.'));
  });
  const close=make('button',L('Disconnect and lock','Déconnecter et verrouiller'));close.id='syncClose';close.type='button';close.className='secondary';close.onclick=()=>d.close();
  const rows=new Map();for(const m of adapter.media()){if(rows.has(m.id))continue;rows.set(m.id,m);const o=make('option',m.name,local);o.value=m.id;}
  function draw(){
   const fmt=ms=>{const n=Math.floor(ms/1000);return Math.floor(n/60)+':'+String(n%60).padStart(2,'0');};
   detail.textContent=record?(record.state==='cleared'?L('Shared position cleared','Position effacée'):fmt(record.atMs)+' / '+fmt(record.durationMs)):L('No shared position','Aucune position partagée');sync();
  }
  function sync(){
   assoc.hidden=media.hidden=transport.hidden=positions.hidden=!store;unlock.disabled=pass.disabled=busy||!!store;
   for(const el of [other,fp,pin,peers,revoke,local,key,generate,name,rename])el.disabled=busy||!!peer;
   key.disabled||=remembered;generate.disabled||=remembered;
   pin.disabled||=!other.value.trim()||!fp.value.trim();revoke.disabled||=!peers.value;rename.disabled||=!peers.value||!name.value.trim();
   const possible=!!store&&!!peers.value&&rows.has(local.value)&&(!key.value.trim()||validKey(key.value.trim()));
   create.disabled=busy||!!peer||!possible;accept.disabled=create.disabled||!input.value.trim();copyOut.disabled=busy||!output.value;finish.disabled=busy||phase!=='offer'||!input.value.trim();
   stage.disabled=busy||!store||!rows.has(local.value)||!!peer&&!ready;switchScreen.disabled=busy||!peer;
   input.disabled=busy||ready;for(const el of [save,retry,clear])el.disabled=busy||!ready;apply.disabled=busy||!record||(!ready&&(!!peer||!remembered));d.dataset.syncPhase=phase;
  }
  async function refresh(t,id=''){const x=await store.status(),names=await store.screenNames();if(!active(t))return;peers.replaceChildren();for(const p of x.peers){const n=names.find(n=>n.peerId===p.id),o=make('option',(n?n.name+' · ':L('Screen ','Écran '))+p.id.slice(0,8),peers);o.value=p.id;o.dataset.name=n?.name||'';}if(id)peers.value=id;await restoreBinding(t);}
  async function restoreBinding(t){
   remembered=false;record=null;key.value='';name.value=peers.selectedOptions[0]?.dataset.name||'';rememberedLabel.textContent='';
   const id=peers.value,mediaId=local.value;
   if(!store||!id||!rows.has(mediaId)||peer){draw();return;}
   const ref=await adapter.binding(mediaId),binding=await store.binding(id,ref);
   if(!active(t)||peers.value!==id||local.value!==mediaId)return;
   if(binding){const saved=await store.checkpoint(id,binding.key);if(!active(t)||peers.value!==id||local.value!==mediaId)return;remembered=true;key.value=binding.key;record=saved;rememberedLabel.textContent=L('Saved media association restored.','Association média retrouvée.');}draw();
  }
  async function verifySelection(t){
   if(!active(t)||!peer?.checkpointReady()||await adapter.binding(selectedId)!==selectedRef)throw Error('media or session changed');
   const binding=await store.binding(selectedPeer,selectedRef);
   if(!active(t)||!peer?.checkpointReady()||binding?.key!==selectedKey)throw Error('association revoked or changed');
  }
  async function deliverQueued(t,g){
   if(autoStarted||!active(t)||g!==session||!peer?.checkpointReady())return;
   autoStarted=true;
   try{
    await verifySelection(t);
    if(!active(t)||g!==session||!peer?.checkpointReady())return;
    const transport=peer,key=selectedKey,next=await transport.sendPendingCheckpoint(key);if(active(t)&&g===session&&peer===transport){if(next)record=next;draw();}
   }catch{if(active(t)&&g===session)say(L('Queued position not sent. Retry when ready.','Position en attente non envoyée. Réessayez une fois connecté.'));}
  }
  async function readInvitation(t){
   const raw=input.value.trim();
   if(!raw||raw.length>66000)throw Error('invalid invitation');
   const envelope=JSON.parse(raw);
   let offer=raw,k=key.value.trim();
   if(envelope?.type==='zacte-playback-invitation'){
    if(envelope.v!==1||Object.keys(envelope).length!==4||!validKey(envelope.key)||typeof envelope.offer!=='string'||envelope.offer.length>65536)throw Error('invalid invitation');
    if(k&&k!==envelope.key)throw Error('media key mismatch');
    k=envelope.key;offer=envelope.offer;
   }
   if(!validKey(k))throw Error('missing media association');
   const token=JSON.parse(offer);
   if(token?.v!==1||token.type!=='offer'||token.durable!==1||token.paired?.id!==peers.value||token.paired?.peer!==ownId||token.checkpoint?.writer!==peers.value)throw Error('wrong screen');
   const scope=Array.from(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode('zacte-checkpoint-scope-v1:'+k))),x=>x.toString(16).padStart(2,'0')).join('');
   if(!active(t)||token.scope!==scope)throw Error('media scope mismatch');
   key.value=k;return offer;
  }
  async function prepare(t){
   if(peer||!store||!rows.has(local.value)||!peers.value||!/^[a-f0-9]{32}$/.test(key.value.trim()))throw Error('invalid selection');
   const id=peers.value;selectedPeer=id;selectedId=local.value;selectedKey=key.value.trim();selectedRef=await adapter.binding(selectedId);if(!active(t))return;await store.bindMedia(id,selectedKey,selectedRef);if(!active(t))return;
   record=await store.checkpoint(id,selectedKey);if(!active(t))return;
   const g=++session;autoStarted=false;
   const next=await root.ZacteLocalConnect.fromStore(store,id,{mediaKey:selectedKey,
    onState:x=>{if(!active(t)||g!==session)return;ready=!!x.pairedAuthenticated&&!!x.checkpointReady;if(x.closed){phase='closed';say(L('Disconnected. Choose another screen or reconnect.','Déconnecté. Choisissez un autre écran ou reconnectez-vous.'));}else if(ready){phase='ready';say(L('Trusted connection ready.','Connexion de confiance établie.'));void deliverQueued(t,g);}draw();},
    onCheckpoint:r=>{if(active(t)&&g===session&&r.key===selectedKey){record=r;draw();say(L('Position received. Apply it if desired.','Position reçue. Appliquez-la si souhaité.'));}},
    onCheckpointReceipt:r=>{if(active(t)&&g===session&&r.record.key===selectedKey)say(r.status==='stored'?L('Confirmed by the other screen.','Confirmée par l’autre écran.'):r.status==='superseded'?L('Other screen has a newer position.','L’autre écran possède une position plus récente.'):L('Delivery not confirmed.','Réception non confirmée.'));}
   });
   if(!active(t)){next.close();return;}peer=next;phase='connecting';draw();
  }
  async function run(fn){if(busy||!d.open)return;const t=epoch;busy=true;sync();try{await fn(t);}catch{if(active(t))say(L('Action unavailable. Check the screen, film or connection.','Action indisponible. Vérifiez l’écran, le film ou la connexion.'));}finally{if(active(t)){busy=false;sync();}}}
  for(const el of [other,fp,key,input,name])el.addEventListener('input',sync);
  for(const el of [peers,local])el.addEventListener('change',()=>run(restoreBinding));
  d.addEventListener('close',()=>{epoch++;const p=peer,v=store;peer=store=null;p?.close();v?.lock().catch(()=>{});pass.value=own.value=other.value=fp.value=key.value=input.value=output.value=name.value='';d.replaceChildren();if(focus?.isConnected)focus.focus({preventScroll:true});},{once:true});
  d.showModal();say(L('Open your private vault to begin.','Ouvrez votre coffre privé pour commencer.'));draw();pass.focus();
 }
 root.ZactePlaybackSync=Object.freeze({open});
})(globalThis);
