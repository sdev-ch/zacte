/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Mobile-only entry screen. Shared catalog, playback and persistence remain in app.js.
function mobileHome(){
  const recent=cfg.recent.map(channel).filter(c=>c&&!cfg.hidden.includes(c.id)).slice(0,4);
  const cards=[['live','Live TV','tv'],['radio','Radio','radio'],['movies','Movies','film'],['podcasts','Podcasts','podcast'],['media','Local media','local-media'],['favorites','Favorites','star'],['search','Search','search']];
  return '<section class="mobile-start" aria-label="Zacte Player Mobile"><header class="mobile-start-head"><h1>'+e(t('Your selection'))+'</h1></header>'+ (showcaseMode&&cfg.channels.length?'<div class="mobile-source-action">'+btn(t('Watch now'),'play','play','primary','data-id="'+e(cfg.channels[0].id)+'"')+'</div>':'')+continueWatching()+libraryShelves()+'<div class="mobile-destinations">'+cards.map(([action,label,icon])=>'<button data-action="'+action+'" class="mobile-destination">'+I(icon)+'<strong>'+e(action==='podcasts'?podcastText('Podcasts','Podcasts','البودكاست'):t(label))+'</strong></button>').join('')+'</div>'+ (recent.length?section('',t('Recently played'),shelf(recent)):'')+'<div class="mobile-source-action">'+btn(t('Configure my sources'),'settings','plus','secondary')+'</div></section>';
}
