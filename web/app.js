/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const t = window.ZI18n.t;
const PRODUCT_VERSION = '0.1.5';
const C = window.ZCore, $ = s => document.querySelector(s), app = $('#app'), native = window.ZapnoriaNative, desktop = window.ZapnoriaDesktop;
const tvMode = !!native?.isTelevision?.();
const compactWeb=window.matchMedia('(max-width:760px), (orientation:landscape) and (max-height:540px)');
let deviceProfile = tvMode ? 'tv' : native ? 'mobile' : desktop ? 'desktop' : compactWeb.matches?'mobile':'web';
document.documentElement.dataset.device = deviceProfile;
const icons = {"home":"<path d=\"M3 10.5 12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z\"/>","tv":"<rect x=\"3\" y=\"5\" width=\"18\" height=\"13\" rx=\"3\"/><path d=\"M8 21h8m-4-3v3\"/><path d=\"m10 9 5 2.5-5 2.5z\" fill=\"currentColor\" stroke=\"none\"/>","guide":"<rect x=\"3\" y=\"4\" width=\"18\" height=\"17\" rx=\"3\"/><path d=\"M3 10h18M8 2v4m8-4v4M7 14h4m3 0h3m-10 4h4\"/>","star":"<path d=\"m12 3 2.8 5.7 6.2.9-4.5 4.4 1.1 6.2-5.6-3-5.6 3 1.1-6.2L3 9.6l6.2-.9z\"/>","search":"<circle cx=\"10.5\" cy=\"10.5\" r=\"6.5\"/><path d=\"m16 16 4.5 4.5\"/>","settings":"<path d=\"M4 7h16M4 17h16\"/><circle cx=\"9\" cy=\"7\" r=\"2.5\" fill=\"var(--panel,#101827)\"/><circle cx=\"15\" cy=\"17\" r=\"2.5\" fill=\"var(--panel,#101827)\"/>","plus":"<path d=\"M12 5v14M5 12h14\"/>","play":"<path d=\"m8 5 12 7-12 7z\" fill=\"currentColor\" stroke=\"none\"/>","layers":"<path d=\"m12 3 10 5-10 5L2 8zm-10 9 10 5 10-5M2 16l10 5 10-5\"/>","sport":"<circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"m12 7 5 4-2 6H9l-2-6zM12 3v4m9 2-4 2m1 8-3-2m-9 2 3-2M3 9l4 2\"/>","film":"<rect x=\"3\" y=\"4\" width=\"18\" height=\"16\" rx=\"3\"/><path d=\"M7 4v16M17 4v16M3 10h4m-4 4h4m10-4h4m-4 4h4\"/>","music":"<path d=\"M4 14a8 8 0 0 1 16 0v3\"/><rect x=\"3\" y=\"13\" width=\"4\" height=\"7\" rx=\"2\"/><rect x=\"17\" y=\"13\" width=\"4\" height=\"7\" rx=\"2\"/><path d=\"M17 21h-5\"/>","media":"<path d=\"M3 7a2 2 0 0 1 2-2h5l2 2h7a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z\"/><path d=\"m10 11 5 3-5 3z\"/>","news":"<rect x=\"3\" y=\"4\" width=\"18\" height=\"16\" rx=\"3\"/><path d=\"M7 8h10M7 12h10M7 16h6\"/>","globe":"<circle cx=\"12\" cy=\"12\" r=\"9\"/><ellipse cx=\"12\" cy=\"12\" rx=\"4\" ry=\"9\"/><path d=\"M3 12h18\"/>","arrow":"<path d=\"M4 12h15m-6-6 6 6-6 6\"/>","download":"<path d=\"M12 3v12m-5-5 5 5 5-5M4 16v3a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-3\"/>","back":"<path d=\"m15 5-7 7 7 7\"/>","close":"<path d=\"m6 6 12 12M18 6 6 18\"/>","channels":"<rect x=\"3\" y=\"4\" width=\"18\" height=\"16\" rx=\"3\"/><path d=\"M8 4v16m4-11h5m-5 3h5m-5 3h5\"/>","last":"<path d=\"M4 10h10a5 5 0 0 1 0 10M9 5l-5 5 5 5\"/>","full":"<path d=\"M9 3H5a2 2 0 0 0-2 2v4m12-6h4a2 2 0 0 1 2 2v4M3 15v4a2 2 0 0 0 2 2h4m12-6v4a2 2 0 0 1-2 2h-4\"/>","shrink":"<path d=\"M3 9h6V3m6 0v6h6M3 15h6v6m12-6h-6v6\"/>","one":"<rect x=\"3\" y=\"5\" width=\"18\" height=\"14\" rx=\"2\"/>","two":"<rect x=\"3\" y=\"5\" width=\"18\" height=\"14\" rx=\"2\"/><path d=\"M12 5v14\"/>","four":"<rect x=\"3\" y=\"4\" width=\"18\" height=\"16\" rx=\"2\"/><path d=\"M12 4v16M3 12h18\"/>","retry":"<path d=\"M20 10a8 8 0 1 0-2 8M20 4v6h-6\"/>","volume":"<path d=\"M4 9h4l5-4v14l-5-4H4zM16 9a4 4 0 0 1 0 6m3-9a8 8 0 0 1 0 12\"/>","muted":"<path d=\"M4 9h4l5-4v14l-5-4H4zM16 9l5 6m0-6-5 6\"/>","next":"<path d=\"m9 5 7 7-7 7\"/>","more":"<circle cx=\"5\" cy=\"12\" r=\"1.3\" fill=\"currentColor\"/><circle cx=\"12\" cy=\"12\" r=\"1.3\" fill=\"currentColor\"/><circle cx=\"19\" cy=\"12\" r=\"1.3\" fill=\"currentColor\"/>","shield":"<path d=\"M12 3 4 6v6c0 4 3 7 8 9 5-2 8-5 8-9V6z\"/><path d=\"m9 12 2 2 4-4\"/>","palette":"<path d=\"M12 3a9 9 0 1 0 0 18h1a2 2 0 0 0 1-3.7 1.3 1.3 0 0 1 .7-2.3H18a3 3 0 0 0 3-3 9 9 0 0 0-9-9z\"/><path d=\"M7 10h.01M11 7h.01M16 8h.01M7 15h.01\" stroke-width=\"3\"/>"};
const formAliases={"home":"home","tv":"live-tv","guide":"tv-guide","star":"favorite","search":"search","settings":"settings","play":"play","pause":"pause","stop":"stop","music":"music","back":"back","close":"close","full":"fullscreen","shrink":"exit-fullscreen","one":"live-tv","two":"multiview-2","four":"multiview-4","volume":"volume","muted":"mute","next":"chevron-right","shield":"shield","last":"skip-previous","arrow":"forward","channels":"tv-guide","layers":"multiview-2","media":"open-player","plus":"channel-plus"};
const formIcon=id=>window.ZacteFormIcons?.[id];
const I = n => `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" data-form-icon="${formIcon(formAliases[n]||n)?(formAliases[n]||n):'legacy'}">${formIcon(formAliases[n]||n) || icons[n] || icons.tv}</svg>`;
const e = v => String(v ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const blank = () => ({ version: 1, channels: [], sources: [], favorites: [], recent: [], hidden: [], epgUrl: '',podcastFeeds:[],podcastReferences:[] });
let cfg = blank(), savedDevice = null, deviceReadFailed = false;
try {
    if(native?.loadLibrary){const raw=native.loadLibrary();if(raw===null||raw===undefined)deviceReadFailed=true;else if(raw){savedDevice=JSON.parse(raw);cfg=C.cleanConfig(savedDevice.cfg);}}
    if(!savedDevice){const raw=localStorage.getItem('zapnoria-v1');if(raw)cfg=C.cleanConfig(JSON.parse(raw));}
}catch{if(native?.loadLibrary)deviceReadFailed=true;}
;
let privateSources = new Set([...cfg.sources.filter(s => s.type !== 'm3u' || C.hasCredentials(s.url)).map(s => s.id), ...cfg.channels.filter(c => C.hasCredentials(c.url) || C.hasCredentials(c.logo)).map(c => c.source)]), basicAuth = new Map(), xtreamSessions = new Map(), privateEpg = C.hasCredentials(cfg.epgUrl), demoMode = false, showcaseMode = false, localVideoUrl = null, realConfig = null, realEpg = null;
if(savedDevice){for(const id of savedDevice.privateSources||[])privateSources.add(id);basicAuth=new Map((savedDevice.basic||[]).filter(x=>Array.isArray(x)&&x.length===2&&privateSources.has(x[0])));xtreamSessions=new Map((savedDevice.xtream||[]).filter(x=>Array.isArray(x)&&x.length===2&&privateSources.has(x[0])));privateEpg=!!savedDevice.privateEpg;}
let choiceSetupDone=false;try{choiceSetupDone=localStorage.getItem('zacte-choice-setup-v1')==='1'||localStorage.getItem('zapnoria-prefs')!==null;}catch{}
let prefs = { theme: 'aurora', sound: false, introSound: false, resumeMovies: true, layout: tvMode?'list':'grid', sort: 'provider' };
try {
    prefs = { ...prefs, ...JSON.parse(localStorage.getItem('zapnoria-prefs') || '{}') };
}
catch { }
;
let rememberPrivate=!!savedDevice?.rememberPrivate, rememberedM3u=new Set(savedDevice?.rememberedM3u||[]), recentSaveTimer;
let settingsTab='sources',pinRecord=null,pinUnlocked=false,pinFailures=0,pinRetryAt=0;
try{pinRecord=JSON.parse(localStorage.getItem('zapnoria-settings-pin')||'null');pinRetryAt=Number(localStorage.getItem('zapnoria-pin-retry')||0);}catch{}
let audioCtx;
let page = tvMode?'live':'home', query = '', group = '', offset = 0, epg = new Map(), busy = false, playing = [], pi = -1, hls = null, tsPlayer = null, dashPlayer = null, activeBefore = null, toastTimer;
const makeNavs = () => [['home', t("Home"), 'home'], ['live', t("Live TV"), 'tv'], ['radio', t('Radio'), 'radio'], ['podcasts', podcastText('Podcasts','Podcasts','البودكاست'), 'podcast'], ['media', t('Local media'), 'local-media'], ['guide', t('Guide TV'), 'guide'], ['movies', t("Movies"), 'film'], ['favorites', t("Favorites"), 'star'], ['search', t("Search"), 'search'], ['settings', t("Settings"), 'settings']];
let navs = makeNavs();

/* A finite user-owned collection of direct audio episode URLs. */
const podcastMarks=Object.create(null);try{const raw=JSON.parse(localStorage.getItem('zacte-podcast-positions-v1')||'{}');if(raw&&typeof raw==='object'&&!Array.isArray(raw))for(const [id,pos] of Object.entries(raw).slice(0,500))if(/^[a-z0-9_-]{1,80}$/i.test(id)&&Number.isFinite(pos)&&pos>=0&&pos<=604800)podcastMarks[id]=pos;}catch{}
// Preserve old position-only entries; only duration-validated episodes may sync.
const podcastSyncKey='zacte-podcast-sync-positions-v1',podcastSyncMarks=new Map();
try{const raw=JSON.parse(localStorage.getItem(podcastSyncKey)||'[]');if(Array.isArray(raw))for(const item of raw.slice(0,500)){
 if(!Array.isArray(item)||item.length!==2)continue;const [id,m]=item;
 if(typeof id==='string'&&/^[a-z0-9_-]{1,80}$/i.test(id)&&m&&Number.isSafeInteger(m.atMs)&&Number.isSafeInteger(m.durationMs)&&m.durationMs>=10000&&m.durationMs<=604800000&&m.atMs>=2000&&m.atMs<=m.durationMs-1001&&Math.floor(m.atMs/1000)===podcastMarks[id])podcastSyncMarks.set(id,{atMs:m.atMs,durationMs:m.durationMs});
}}catch{}
function podcastSyncEligible(c){
 if(native||demoMode||!c||c.media!=='podcast'||c.source!=='personal-podcasts'||!(/^[a-z0-9_-]{1,80}$/i.test(c.id))||privateSources.has(c.source)||channel(c.id)?.url!==c.url||C.hasCredentials(c.url))return false;
 try{const u=new URL(c.url);return u.protocol==='https:'&&!u.username&&!u.password&&!u.search&&!u.hash&&c.id===C.hash(c.source+'|'+c.url);}catch{return false;}
}
function podcastSyncPosition(c){if(!podcastSyncEligible(c))return null;const m=podcastSyncMarks.get(c.id);return m&&Math.floor(m.atMs/1000)===podcastPosition(c.id)?m:null;}
function putPodcastSync(id,m){
 podcastSyncMarks.delete(id);
 if(m){podcastSyncMarks.set(id,m);if(podcastSyncMarks.size>500)podcastSyncMarks.delete(podcastSyncMarks.keys().next().value);}
}
function flushPodcastSync(){try{localStorage.setItem(podcastSyncKey,JSON.stringify([...podcastSyncMarks]));}catch{}}
let podcastMarkSaved=0;
function podcastPosition(id){return Math.max(0,Number(podcastMarks[id])||0);}
function flushPodcastMarks(){try{localStorage.setItem('zacte-podcast-positions-v1',JSON.stringify(podcastMarks));podcastMarkSaved=Date.now();flushPodcastSync();}catch{}}
function savePodcastPosition(id,seconds,duration=null){
 const c=channel(id);if(demoMode||c?.media!=='podcast'||!Number.isFinite(seconds)||seconds<0||seconds>604800)return;
 podcastMarks[id]=Math.floor(seconds);
 const atMs=Math.round(seconds*1000),durationMs=Math.round(duration*1000);
 if(podcastSyncEligible(c)&&Number.isFinite(duration)&&durationMs>=10000&&durationMs<=604800000&&atMs>=2000&&atMs<=durationMs-1001&&Math.floor(atMs/1000)===podcastMarks[id])putPodcastSync(id,{atMs,durationMs});
 else putPodcastSync(id,null);
 if(seconds===0||Date.now()-podcastMarkSaved>=5000)flushPodcastMarks();
}
window.zapPodcastPosition=(id,ms)=>savePodcastPosition(id,ms/1000);
window.addEventListener('pagehide',flushPodcastMarks);

// Local, bounded playback checkpoints. No URLs, titles, credentials or device
// identifiers are stored here, exported, or sent over Connect.
const movieMarks=new Map();let movieMarksSaved=0,movieMarksDirty=false,movieSession=null;
const movieMarkKey='zacte-movie-positions-v1';
try{const raw=JSON.parse(localStorage.getItem(movieMarkKey)||'[]');if(Array.isArray(raw))for(const item of raw.slice(0,500)){if(!Array.isArray(item)||item.length!==2)continue;const [id,m]=item;if(typeof id==='string'&&/^[a-z0-9_-]{1,80}$/i.test(id)&&m&&Number.isFinite(m.at)&&Number.isFinite(m.duration)&&Number.isFinite(m.updated)&&m.at>=2&&m.duration>=10&&m.duration<=604800&&m.at<m.duration-1)movieMarks.set(id,{at:m.at,duration:m.duration,updated:m.updated});}}catch{}
function movieSourceEligible(c){return c&&['movie','series'].includes(c.media)&&/^[a-z0-9_-]{1,80}$/i.test(c.id)&&!privateSources.has(c.source)&&/^(https?:|zapnoria:)/.test(c.url)&&!C.hasCredentials(c.url)&&!C.hasCredentials(c.logo);}
function movieEligible(c){return !demoMode&&prefs.resumeMovies!==false&&movieSourceEligible(c)&&channel(c.id)?.url===c.url;}
function pruneMovieMarks(){if(demoMode||!movieMarks.size)return;const keep=new Set(cfg.channels.filter(movieSourceEligible).map(c=>c.id));for(const id of movieMarks.keys())if(!keep.has(id))forgetMovie(id,false);flushMovieMarks();}
function moviePosition(c){return movieEligible(c)?movieMarks.get(c.id):null;}
function flushMovieMarks(){if(!movieMarksDirty)return;try{localStorage.setItem(movieMarkKey,JSON.stringify([...movieMarks].sort((a,b)=>b[1].updated-a[1].updated).slice(0,500)));movieMarksSaved=Date.now();movieMarksDirty=false;}catch{}}
function forgetMovie(id,flush=true){if(movieMarks.delete(id))movieMarksDirty=true;if(flush)flushMovieMarks();}
function clearMovieMarks(){movieSession=null;invalidateNativeMovieSession();movieMarks.clear();movieMarksDirty=true;flushMovieMarks();}
function captureMovieProgress(force=false){const s=movieSession;if(!s||s.v!==video||s.epoch!==primaryEpoch||!movieEligible(s.c)||wallSlots.length||webResume)return;const v=s.v,d=v.duration,at=v.currentTime;if(v.readyState<2||v.seeking||v.error||!v.seekable.length||!Number.isFinite(d)||d<10||d>604800||!Number.isFinite(at))return;if(v.ended||at>=d-1){forgetMovie(s.c.id,true);if(v.ended)movieSession=null;return;}if(at<2){if(force&&s.started)forgetMovie(s.c.id,true);return;}s.started=true;const old=movieMarks.get(s.c.id),pos=Math.floor(at);if(!old||old.at!==pos||old.duration!==Math.round(d)){movieMarks.set(s.c.id,{at:pos,duration:Math.round(d),updated:Date.now()});movieMarksDirty=true;if(movieMarks.size>500){const oldest=[...movieMarks].sort((a,b)=>a[1].updated-b[1].updated)[0];movieMarks.delete(oldest[0]);}}if(force||Date.now()-movieMarksSaved>=5000)flushMovieMarks();}
let nativeMovieToken='',nativeMovieIds=new Map();
function invalidateNativeMovieSession(){nativeMovieToken='';nativeMovieIds.clear();}
window.zapNativeMovieProgress=(token,id,ms,durationMs,ended,force)=>{if(!native||!nativeMovieToken||token!==nativeMovieToken||!nativeMovieIds.has(id))return;const c=channel(id);if(c?.url!==nativeMovieIds.get(id)||!movieEligible(c)||!Number.isFinite(ms)||!Number.isFinite(durationMs)||ms<0||durationMs<10000||durationMs>604800000)return;const at=ms/1000,d=durationMs/1000;if(ended||at>=d-1){forgetMovie(id);return;}if(at<2)return;const pos=Math.floor(at),old=movieMarks.get(id);if(!old||old.at!==pos||old.duration!==Math.round(d)){movieMarks.set(id,{at:pos,duration:Math.round(d),updated:Date.now()});movieMarksDirty=true;if(movieMarks.size>500){const oldest=[...movieMarks].sort((a,b)=>a[1].updated-b[1].updated)[0];movieMarks.delete(oldest[0]);}}if(force||Date.now()-movieMarksSaved>=5000)flushMovieMarks();};
window.zapNativeMovieInvalidated=(token,id)=>{if(!native||!nativeMovieToken||token!==nativeMovieToken||!nativeMovieIds.has(id))return;const c=channel(id);if(c?.url===nativeMovieIds.get(id)&&movieEligible(c))forgetMovie(id);};
window.zapNativeMovieClosed=token=>{if(!native||!token||token!==nativeMovieToken)return;flushMovieMarks();invalidateNativeMovieSession();if(!demoMode)render();};
function movieResumeTime(n){return n>=3600?Math.floor(n/3600)+':'+String(Math.floor(n/60)%60).padStart(2,'0')+':'+String(Math.floor(n)%60).padStart(2,'0'):podcastTime(n);}
function continueWatching(){if(demoMode||prefs.resumeMovies===false)return '';const rows=visible().map(c=>({c,m:moviePosition(c)})).filter(x=>x.m).sort((a,b)=>b.m.updated-a.m.updated).slice(0,8);if(!rows.length)return '';return '<section class="section resume-library" aria-labelledby="resumeLibraryTitle"><div class="sectionhead"><h2 id="resumeLibraryTitle">'+I('play')+e(t('Continue watching'))+'</h2></div><div class="resume-library-list">'+rows.map(({c,m})=>'<article class="resume-library-row"><div class="resume-library-art">'+mediaArtwork(c)+'</div><div class="resume-library-info"><strong>'+e(c.name)+'</strong><small>'+e(t('Continue at ')+movieResumeTime(m.at))+' / '+e(movieResumeTime(m.duration))+'</small><progress aria-label="'+e(t('Playback progress'))+'" max="'+m.duration+'" value="'+m.at+'"></progress></div><div class="resume-library-actions">'+btn(t('Resume'),'play','play','primary','data-id="'+e(c.id)+'" aria-label="'+e(t('Resume')+' · '+c.name)+'"')+btn(t('Start over'),'movieRestart','refresh','secondary','data-id="'+e(c.id)+'" aria-label="'+e(t('Start over')+' · '+c.name)+'"')+btn(t('Forget position'),'movieForget','close','secondary','data-id="'+e(c.id)+'" aria-label="'+e(t('Forget position')+' · '+c.name)+'"')+'</div></article>').join('')+'</div></section>';}
window.addEventListener('pagehide',()=>{captureMovieProgress(true);flushMovieMarks();});
document.addEventListener('visibilitychange',()=>{if(document.hidden){captureMovieProgress(true);flushMovieMarks();}});

function podcastTime(seconds){return Math.floor(seconds/60)+':'+String(Math.floor(seconds%60)).padStart(2,'0');}
let podcastDraft=null,podcastQuery='';
function podcastMatches(name,show){const normalize=value=>String(value||'').normalize('NFD').replace(/\p{M}/gu,'').toLocaleLowerCase();return normalize(name+' '+show).includes(normalize(podcastQuery.trim()));}
function filterPodcastLibrary(){const rows=[...document.querySelectorAll('.podcast-row')];let shown=0;for(const row of rows){row.hidden=!podcastMatches(row.dataset.episode,row.dataset.show);if(!row.hidden)shown++;}const status=$('#podcastSearchStatus');if(status)status.textContent=shown+' / '+rows.length;const empty=$('#podcastNoMatches');if(empty)empty.hidden=shown!==0||rows.length===0;const clear=$('#podcastClearSearch');if(clear)clear.disabled=!podcastQuery;}
function podcastPage(){
 const rows=visible().filter(c=>c.media==='podcast'),tr=podcastText;
 return head('AUDIO',tr('Your podcasts','Vos podcasts','البودكاست الخاص بك'),tr('Listen at your pace. Keep only what you choose.','Écoutez à votre rythme. Gardez uniquement ce que vous choisissez.','استمع على وتيرتك واحتفظ بما تختار.'))+
 '<section class="podcast-library" aria-labelledby="podcastLibraryTitle"><header class="podcast-library-heading"><h2 id="podcastLibraryTitle">'+e(tr('My library','Ma bibliothèque','مكتبتي'))+'</h2></header>'+(rows.length?'<div class="podcast-search"><label for="podcastSearch" class="podcast-search-label">'+e(tr('Find an episode or show','Rechercher un épisode ou une émission','ابحث عن حلقة أو برنامج'))+'</label><div class="podcast-search-field">'+I('search')+'<input id="podcastSearch" type="search" autocomplete="off" maxlength="160" value="'+e(podcastQuery)+'" placeholder="'+e(tr('Search my library','Chercher dans ma bibliothèque','ابحث في مكتبتي'))+'"><button type="button" id="podcastClearSearch" data-action="podcastClearSearch" aria-label="'+e(tr('Clear search','Effacer la recherche','مسح البحث'))+'" '+(!podcastQuery?'disabled':'')+'>'+I('close')+'</button></div><output id="podcastSearchStatus" aria-live="polite">'+rows.filter(c=>podcastMatches(c.name,c.group)).length+' / '+rows.length+'</output></div>':'')+'<div class="podcast-collection">'+(rows.length?rows.map(c=>{const at=podcastPosition(c.id);return '<article class="podcast-row" data-episode="'+e(c.name)+'" data-show="'+e(c.group||'')+'" '+(!podcastMatches(c.name,c.group)?'hidden':'')+'><div class="podcast-art" aria-hidden="true">'+mediaArtwork(c)+'</div><div class="podcast-copy"><strong>'+e(c.name)+'</strong>'+(c.group&&c.group!=='Podcasts'?'<span class="podcast-show">'+e(c.group)+'</span>':'')+'<small>'+e(at?tr('Continue at ','Reprendre à ','متابعة عند ')+podcastTime(at):tr('Ready to listen','Prêt à écouter','جاهز للاستماع'))+'</small></div><div class="podcast-actions">'+btn(at?tr('Resume','Reprendre','متابعة'):tr('Play','Écouter','استماع'),'play','play','primary','data-id="'+e(c.id)+'"')+btn(tr('Replay','Réécouter','إعادة الاستماع'),'podcastReplay','refresh','secondary','data-id="'+e(c.id)+'"')+btn(tr('Remove','Retirer','إزالة'),'podcastRemove','close','secondary','data-id="'+e(c.id)+'"')+'</div></article>';}).join(''):'<p class="podcast-empty">'+e(tr('Add an episode or choose one from an RSS feed.','Ajoutez un épisode ou choisissez-le dans un flux RSS.','أضف حلقة أو اخترها من خلاصة RSS.'))+'</p>')+'<p id="podcastNoMatches" class="podcast-empty" '+(!rows.length||rows.some(c=>podcastMatches(c.name,c.group))?'hidden':'')+'>'+e(tr('No matching episode in your library.','Aucun épisode correspondant dans votre bibliothèque.','لا توجد حلقة مطابقة في مكتبتك.'))+'</p></div></section>'+podcastSourcesPanel()+
 '<section class="panel podcast-add"><h2>'+e(tr('Add an episode','Ajouter un épisode','إضافة حلقة'))+'</h2><form id="podcastForm"><label for="podcastName">'+e(tr('Title','Titre','العنوان'))+'</label><input id="podcastName" maxlength="160" required><label for="podcastUrl">'+e(tr('Direct audio link','Lien audio direct','رابط صوت مباشر'))+'</label><input id="podcastUrl" type="url" required maxlength="4096" autocomplete="off" placeholder="https://…"><button type="submit" class="primary">'+I('plus')+e(tr('Save episode','Enregistrer','حفظ الحلقة'))+'</button></form><p>'+e(tr('Use a stable public audio URL. Temporary or signed links can be opened in Media without saving.','Utilisez un lien audio public stable. Les liens temporaires ou signés peuvent être ouverts dans Médias sans enregistrement.','استخدم رابطاً صوتياً عاماً ثابتاً. يمكن فتح الروابط المؤقتة في الوسائط دون حفظ.'))+'</p></section>';
}
function podcastSourcesPanel(){
 const tr=podcastText,feeds=cfg.podcastFeeds||[],refs=cfg.podcastReferences||[],draft=podcastDraft;
 if(showcaseMode)return '<p class="fine"><a href="demo/catalog-podcasts.xml">RSS · Space archives</a> · <a href="demo/credits.html" target="_blank" rel="noopener">'+e(formCopy('Sources and licenses','Sources et licences'))+'</a></p>';
 if(demoMode)return '<p class="fine">'+e(tr('Exit demo to build your library.','Quittez la démo pour créer votre bibliothèque.','اخرج من العرض لإنشاء مكتبتك.'))+'</p>';
 const saved=feeds.map((x,i)=>'<div class="podcast-source-row"><span>'+e(x.name)+'</span>'+btn(tr('Browse','Consulter','استعراض'),'podcastFeedOpen','refresh','secondary','data-index="'+i+'"')+btn(tr('Remove feed','Retirer le flux','إزالة الخلاصة'),'podcastFeedRemove','close','secondary','data-index="'+i+'"')+'</div>').join('');
 const references=refs.map((x,i)=>'<div class="podcast-source-row"><a href="'+e(x.url)+'" target="_blank" rel="noopener noreferrer">'+e(x.name)+' ↗</a>'+btn(tr('Remove','Retirer','إزالة'),'podcastReferenceRemove','close','secondary','data-index="'+i+'"')+'</div>').join('');
 const preview=draft?'<form id="podcastSelectForm" class="podcast-preview"><h3>'+e(draft.name)+'</h3><p>'+e(tr('Choose episodes. Nothing plays automatically.','Choisissez les épisodes. Aucune lecture automatique.','اختر الحلقات. لا تشغيل تلقائي.'))+'</p>'+draft.items.map((item,i)=>'<label class="podcast-select-row"><input type="checkbox" name="episode" value="'+i+'" '+(cfg.channels.some(c=>c.media==='podcast'&&c.url===item.url)?'disabled checked':'')+'><span>'+e(item.name)+'</span></label>').join('')+'<button type="submit" class="primary">'+e(tr('Save feed and selected episodes','Enregistrer le flux et les épisodes choisis','حفظ الخلاصة والحلقات المختارة'))+'</button>'+btn(tr('Cancel','Annuler','إلغاء'),'podcastDraftCancel','close').replace('<button ','<button type="button" ')+'</form>':'';
 return '<section class="podcast-source-tools"><details class="panel podcast-source-panel" '+(draft?'open':'')+'><summary>'+I('podcast')+'<strong>'+e(tr('RSS feeds','Flux RSS','خلاصات RSS'))+'</strong>'+I('chevron-down')+'</summary><p>'+e(tr('Consult your shows on demand. No push notifications.','Consultez vos émissions à la demande. Aucune notification push.','استعرض برامجك عند الطلب. لا إشعارات دفع.'))+'</p>'+saved+'<form id="podcastFeedForm"><label for="podcastFeedUrl">'+e(tr('Public HTTPS RSS address','Adresse RSS publique HTTPS','عنوان RSS عام عبر HTTPS'))+'</label><input id="podcastFeedUrl" type="url" maxlength="4096" required placeholder="https://…"><button type="submit" class="primary">'+e(tr('Show episodes','Voir les épisodes','عرض الحلقات'))+'</button></form>'+preview+'</details><details class="panel podcast-source-panel"><summary>'+I('link')+'<strong>'+e(tr('Platform references','Références externes','مراجع المنصات'))+'</strong>'+I('chevron-down')+'</summary><p>'+e(tr('YouTube video or Spotify show/episode: opens on its original platform only when chosen.','Vidéo YouTube, émission ou épisode Spotify : ouverture sur la plateforme d’origine uniquement à votre demande.','فيديو YouTube أو برنامج أو حلقة Spotify: يفتح على المنصة الأصلية عند اختيارك فقط.'))+'</p>'+references+'<form id="podcastReferenceForm"><label for="podcastReferenceName">'+e(tr('Title','Titre','العنوان'))+'</label><input id="podcastReferenceName" required maxlength="160"><label for="podcastReferenceUrl">'+e(tr('YouTube or Spotify link','Lien YouTube ou Spotify','رابط YouTube أو Spotify'))+'</label><input id="podcastReferenceUrl" type="url" required maxlength="4096"><button type="submit" class="primary">'+e(tr('Save reference','Enregistrer la référence','حفظ المرجع'))+'</button></form></details></section>';
}
function parsePodcastFeed(xml,url){
 const tr=podcastText;if(typeof xml!=='string'||xml.length>4*1024*1024||/<!DOCTYPE|<!ENTITY/i.test(xml))throw Error(tr('Unsupported or oversized RSS feed.','Flux RSS trop volumineux ou non pris en charge.','خلاصة RSS كبيرة أو غير مدعومة.'));
 const doc=new DOMParser().parseFromString(xml,'application/xml'),ch=doc.querySelector('rss > channel');if(doc.querySelector('parsererror')||!ch)throw Error(tr('Invalid RSS 2.0 feed.','Flux RSS 2.0 invalide.','خلاصة RSS 2.0 غير صالحة.'));
 const direct=(node,name)=>Array.from(node.children).find(x=>x.localName===name),name=(direct(ch,'title')?.textContent||url).trim().slice(0,160),items=[],seen=new Set();
 for(const item of Array.from(ch.children).filter(x=>x.localName==='item').slice(0,500)){const enclosure=direct(item,'enclosure'),u=C.podcastPublicUrl(enclosure?.getAttribute('url')||''),type=(enclosure?.getAttribute('type')||'').toLowerCase();if(!u||seen.has(u)||!(type.startsWith('audio/')||/\.(mp3|m4a|aac|ogg|opus|flac|wav)$/i.test(u)))continue;seen.add(u);items.push({url:u,name:(direct(item,'title')?.textContent||name).trim().slice(0,160)});if(items.length>=100)break;}
 if(!items.length)throw Error(tr('No supported public audio episodes. Private, signed or query URLs are not saved.','Aucun épisode audio public compatible. Les liens privés, signés ou avec paramètres ne sont pas enregistrés.','لا حلقات صوتية عامة مدعومة. لا تُحفظ الروابط الخاصة أو الموقعة أو ذات المعلمات.'));
 return {url,name,items};
}
async function browsePodcastFeed(raw){if(demoMode)return;const url=C.podcastPublicUrl(raw);if(!url)throw Error(podcastText('Use public HTTPS RSS without query parameters.','Utilisez un flux RSS HTTPS public sans paramètres.','استخدم RSS عاماً عبر HTTPS دون معلمات.'));const next=parsePodcastFeed(await fetchText(url),url);if(demoMode||page!=='podcasts')return;podcastDraft=next;render();}
function savePodcastSelection(indices){if(demoMode||!podcastDraft)return;const draft=podcastDraft,prior=cfg,source='personal-podcasts',known=new Set(cfg.channels.filter(c=>c.media==='podcast').map(c=>c.url)),selected=[];for(const i of indices){const x=draft.items[i];if(!x||known.has(x.url))continue;known.add(x.url);selected.push({id:C.hash(source+'|'+x.url),source,name:x.name,group:draft.name,url:x.url,logo:'',tvgId:'',kind:'auto',media:'podcast'});}const feeds=(cfg.podcastFeeds||[]).filter(x=>x.url!==draft.url);if(cfg.channels.length+selected.length>20000||feeds.length>=100)throw Error('Library limit reached');cfg={...cfg,channels:[...cfg.channels,...selected],podcastFeeds:[...feeds,{url:draft.url,name:draft.name}]};if(!persist()){cfg=prior;return;}podcastDraft=null;render();}
function addPodcastReference(name,raw){if(demoMode)return;const url=C.podcastReferenceUrl(raw),title=String(name).trim().slice(0,160),list=cfg.podcastReferences||[];if(!url||!title)throw Error(podcastText('Use a YouTube video or Spotify show/episode link.','Utilisez une vidéo YouTube ou un épisode/une émission Spotify.','استخدم رابط فيديو YouTube أو حلقة Spotify.'));if(list.some(x=>x.url===url)||list.length>=500)throw Error('Reference already saved or library full');const prior=cfg;cfg={...cfg,podcastReferences:[...list,{url,name:title}]};if(!persist()){cfg=prior;return;}render();}
function removePodcastSource(key,index){if(demoMode)return;const prior=cfg;cfg={...cfg,[key]:(cfg[key]||[]).filter((_,i)=>i!==index)};if(!persist()){cfg=prior;return;}render();}
function addPodcast(name,raw){if(demoMode)throw Error(podcastText('Leave demo first.','Quittez la démo.','اخرج من العرض التجريبي أولاً.'));const url=mediaAddress(raw),u=new URL(url);if(u.protocol!=='https:'||u.username||u.password||u.search||u.hash||C.hasCredentials(url))throw Error(podcastText('Use a stable HTTPS episode link, or open it temporarily in Media.','Utilisez un lien HTTPS stable, ou ouvrez-le temporairement dans Médias.','استخدم رابط HTTPS ثابتاً أو افتحه مؤقتاً في الوسائط.'));const title=String(name).trim().slice(0,160);if(!title)throw Error(podcastText('Enter a title.','Saisissez un titre.','أدخل عنواناً.'));const source='personal-podcasts',id=C.hash(source+'|'+url);if(cfg.channels.some(c=>c.id===id))throw Error(podcastText('Episode already saved.','Épisode déjà enregistré.','الحلقة محفوظة بالفعل.'));const previous=cfg.channels;cfg.channels=[...previous,{id,source,name:title,group:'Podcasts',url,logo:'',tvgId:'',kind:'auto',media:'podcast'}];if(!persist()){cfg.channels=previous;return;}render();}
function removePodcast(id){if(channel(id)?.media!=='podcast'||demoMode)return;const prior=cfg;cfg={...cfg,channels:cfg.channels.filter(c=>c.id!==id),favorites:cfg.favorites.filter(x=>x!==id),recent:cfg.recent.filter(x=>x!==id),hidden:cfg.hidden.filter(x=>x!==id)};if(!persist()){cfg=prior;return;}delete podcastMarks[id];putPodcastSync(id,null);flushPodcastMarks();render();}

const mobilePrimary=['home','live','radio','podcasts'];
let mobileProfile=deviceProfile==='mobile';
if(!native&&!desktop)compactWeb.addEventListener('change',()=>{deviceProfile=compactWeb.matches?'mobile':'web';mobileProfile=deviceProfile==='mobile';document.documentElement.dataset.device=deviceProfile;const more=$('#moreNavigation');if(more?.open)more.close();if(!$('#player')?.open)render();});
function navigationItems(){return mobileProfile?navs.filter(([p])=>mobilePrimary.includes(p)):navs;}
function moreNav(){if(!mobileProfile)return '';return `<button class="navbtn ${mobilePrimary.includes(page)?'':'active'}" data-action="more" aria-label="${e(t('More'))}" aria-haspopup="dialog" aria-expanded="false">${I('more')}${e(t('More'))}</button>`;}
const palettes = ['var(--form-secondarySurface)','var(--form-raised)'];
const visible = () => {const hidden=new Set(cfg.hidden);return cfg.channels.filter(c=>!hidden.has(c.id))};
const isRadio=c=>c.media!=='movie'&&c.media!=='series'&&c.media!=='podcast'&&(c.media==='radio'||/\bradio\b/i.test(c.group||'')||/\.(mp3|aac|ogg|opus|flac|m4a|wav)(?:$|[?#])/i.test(c.url||''));
const channel = id => cfg.channels.find(c => c.id === id);
const groups = () => [...new Set(visible().map(c => c.group))].sort((a, b) => a.localeCompare(b, ZI18n.language()));
function publicConfig() { const keep = cfg.channels.filter(c => !privateSources.has(c.source)); return C.cleanConfig({ ...cfg, channels: keep, sources: cfg.sources.filter(s => !privateSources.has(s.id)), epgUrl: privateEpg ? '' : cfg.epgUrl }); }
function persist() { if (demoMode)
    return true; try {
    if(native?.saveLibrary){if(deviceReadFailed)throw Error('Library could not be decrypted; existing data was not overwritten.');const retainedPrivate=new Set([...privateSources].filter(id=>rememberPrivate||rememberedM3u.has(id)));const stored=C.cleanConfig({...cfg,channels:cfg.channels.filter(c=>!privateSources.has(c.source)||retainedPrivate.has(c.source)),sources:cfg.sources.filter(x=>!privateSources.has(x.id)||retainedPrivate.has(x.id)),epgUrl:!privateEpg||rememberPrivate?cfg.epgUrl:''});const data={cfg:stored,rememberPrivate,rememberedM3u:[...rememberedM3u],privateSources:[...retainedPrivate],privateEpg:privateEpg&&rememberPrivate,basic:rememberPrivate?[...basicAuth]:[],xtream:rememberPrivate?[...xtreamSessions]:[]};if(!native.saveLibrary(JSON.stringify(data)))throw Error('Device storage unavailable');localStorage.removeItem('zapnoria-v1');pruneMovieMarks();}else {localStorage.setItem('zapnoria-v1', JSON.stringify(publicConfig()));pruneMovieMarks();}
    return true;
}
catch {
    toast(t(deviceReadFailed?'Saved Android library could not be read. Existing data was not overwritten.':'Local storage is full or unavailable. Export your configuration.'));
    return false;
} }
function toast(s) { const t = $('#toast'); t.textContent = s; t.classList.add('show'); clearTimeout(toastTimer); toastTimer = setTimeout(() => t.classList.remove('show'), 4200); }
function nav(p, g = '') { if(p!=='podcasts'){podcastDraft=null;podcastQuery='';} if(p==='settings'&&pinRecord&&!pinUnlocked){pinPrompt('unlock');return;}if(page==='settings'&&p!=='settings')pinUnlocked=false;if(p==='settings'&&page!=='settings')settingsTab=tvMode?'devices':'sources';chime('nav'); page = p; group = g; query = ''; offset = 0; render(); window.scrollTo(0, 0); const initialFocus=document.activeElement;requestAnimationFrame(() => { if(page!==p||(document.activeElement!==initialFocus&&document.activeElement!==document.body))return;if (p === 'search')
    $('#searchInput')?.focus();
else
    ($('.main [data-autofocus]')||(tvMode?$('.main .tile, .main .primary, .main .settings-tab'):null))?.focus({ preventScroll: true }); }); }
const btn = (txt, action, icon = '', cls = 'secondary', extra = '') => `<button class="${cls}" data-action="${action}" ${extra}>${icon ? I(icon) : ''}${e(txt)}</button>`;
function head(k, title, subtitle) { return `<header class="pagehead"><small>${e(k)}</small><h1>${e(title)}</h1><p>${e(subtitle)}</p></header>`; }
function section(k, t, body, link = '') { return `<section class="section"><div class="sectionhead"><div><small>${e(k)}</small><h2>${e(t)}</h2></div>${link}</div>${body}</section>`; }
function empty(msg, cta = true) { return `<div class="empty">${e(msg)}${cta ? '<br>' + btn(t("Configure my sources"), 'settings', 'plus', 'primary') : ''}</div>`; }
function time(n) { return Number.isFinite(n) ? new Date(n).toLocaleTimeString(ZI18n.language() === 'fr' ? 'fr-CH' : 'en-GB', { hour: '2-digit', minute: '2-digit' }) : '—'; }
function program(c) { return C.current(epg.get(c.tvgId) || epg.get(c.name)); }
function mediaGlyph(c){return c.media==='podcast'?'podcast':c.media==='series'?'series':c.media==='movie'?'film':isRadio(c)?'radio':'tv';}
function mediaArtwork(c){return c.logo?'<span class="media-art-fallback" aria-hidden="true">'+I(mediaGlyph(c))+'</span><img src="'+e(c.logo)+'" alt="" loading="'+(showcaseMode?'eager':'lazy')+'" decoding="async" referrerpolicy="no-referrer">':I(mediaGlyph(c));}
function artworkState(img){if(!img.matches?.('.tilelogo img,.guide-art img,.podcast-art img,.resume-library-art img'))return;const parent=img.parentElement;if(!parent)return;const loaded=img.complete&&img.naturalWidth>0;parent.dataset.artReady=String(loaded);if(img.complete&&!loaded)img.hidden=true;else img.hidden=false;}
function syncArtwork(root){root.querySelectorAll('.tilelogo img,.guide-art img,.podcast-art img,.resume-library-art img').forEach(artworkState);}
app.addEventListener('load',ev=>artworkState(ev.target),true);
function tile(c, i) { const p = program(c), mark=moviePosition(c), initials = c.name.split(/\s+/).slice(0, 2).map(x => x[0] || '').join('').toUpperCase(); return `<div class="tilewrap media-card" data-media="${e(c.media||'live')}"><button class="tile" data-action="play" data-id="${e(c.id)}" style="--tilecolor:${palettes[i % palettes.length]}${t("\" aria-label=\"Watch ")}${e(c.name)}"><span class="tilelogo"><span class="channel-initials">${I(mediaGlyph(c))}<span>${e(initials)}</span></span>${c.logo ? `<img src="${e(c.logo)}" alt="" loading="${showcaseMode||i<6?'eager':'lazy'}" decoding="async" fetchpriority="${i<6?'auto':'low'}" referrerpolicy="no-referrer">` : ""}</span><span class="tilecopy"><span class="tiletitle" title="${e(c.name)}">${e(c.name)}</span><span class="tilemeta">${I(mediaGlyph(c))}<span>${e(mark?t('Continue at ')+movieResumeTime(mark.at):p ? p.title : c.group)}</span></span>${mark?`<span class="tileprogress" aria-hidden="true"><i style="width:${Math.min(100,mark.at/mark.duration*100)}%"></i></span>`:p ? `<span class="tileprogress"><i style="width:${Math.max(0, Math.min(100, (Date.now() - p.start) / (p.stop - p.start) * 100))}%"></i></span>` : ''}</span></button><button class="favbtn ${cfg.favorites.includes(c.id) ? 'on' : ''}" data-action="favorite" data-id="${e(c.id)}" aria-label="${cfg.favorites.includes(c.id) ? t("Remove from") : t("Add to")}${t(" favorites: ")}${e(c.name)}" aria-pressed="${cfg.favorites.includes(c.id)}">${I('star')}</button></div>`; }
function shelf(cs) { return cs.length ? `<div class="shelf ${prefs.layout === 'list' ? 'listview' : ''}">${cs.map(tile).join('')}</div>` : empty(t("No channels available."), false); }
function catIcon(g) { return /sport/i.test(g) ? 'sport' : /film|cin[eé]|movie/i.test(g) ? 'film' : /music|musique|musik|música|musica|音乐|音楽|музык|موسيقى|संगीत/i.test(g) ? 'music' : /info|news/i.test(g) ? 'news' : 'layers'; }
function podcastText(en,fr,ar){return ({fr,ar})[ZI18n.language()]||en;}
function formCopy(en,fr){return ZI18n.language()==='fr'?fr:en;}
function showcaseStory(){return '<aside class="showcase-story" aria-labelledby="showcaseStoryTitle"><div><small>'+e(t('THE RIGHT TO ZAP.'))+'</small><h2 id="showcaseStoryTitle">'+e(formCopy('Player demo','Démo du Player'))+'</h2><p>'+e(cfg.channels.length===17?formCopy('Choose a channel, radio, film, series or podcast. Sample guide; real playback.','Choisissez une chaîne, une radio, un film, une série ou un podcast. Guide exemple ; lecture réelle.'):formCopy('External playback test.','Test de lecture externe.'))+'</p><p class="demo-catalog-links"><a href="demo/catalog-tv.m3u" download>'+I('tv')+' TV M3U</a> · <a href="demo/catalog-radio.m3u" download>'+I('radio')+' Radio M3U</a> · <a href="demo/catalog-films.m3u" download>'+I('film')+' Films</a> · <a href="demo/catalog-series.m3u" download>'+I('series')+' '+e(formCopy('Series','Séries'))+'</a> · <a href="demo/catalog-podcasts.xml">'+I('podcast')+' RSS</a> · '+btn(formCopy('Example XMLTV','XMLTV exemple'),'demoGuideDownload','guide','secondary')+' · <a href="demo/credits.html" target="_blank" rel="noopener">'+e(formCopy('Sources and licenses','Sources et licences'))+'</a></p></div><div class="showcase-sequence" aria-hidden="true">'+I('search')+'<i></i>'+I('play')+'<i></i>'+I('stop')+'</div></aside>';}
function showcaseMessage(c){return c?.name||'';}
function updateShowcaseCaption(){const el=$('#showcaseCaption');if(el)el.hidden=true;/* The existing playingName header identifies the media, never cover the picture. */}
function updateShowcaseEnd(){const el=$('#showcaseEnd'),c=playing[pi];if(!el)return;const active=showcaseMode&&!localVideoUrl&&c?.source==='showcase'&&/\.webm(?:$|[?#])/i.test(c.url)&&!wallSlots.length&&video.ended;el.hidden=!active;if(active){$('#showcaseEndTitle').textContent=formCopy('Playback complete.','Lecture terminée.');$('#showcaseEndText').textContent=formCopy('Replay or close the player.','Revoir ou fermer le lecteur.');$('#showcaseReplay').textContent=formCopy('Replay','Revoir');$('#showcaseLeave').textContent=formCopy('Close player','Fermer le lecteur');$('#showcaseCaption').hidden=true;}}

function libraryShelves(){const cs=visible();return [['live',t('Live TV'),'tv',cs.filter(c=>c.media!=='movie'&&c.media!=='series'&&c.media!=='podcast'&&!isRadio(c))],['radio',t('Radio'),'radio',cs.filter(isRadio)],['movies',t('Movies'),'film',cs.filter(c=>c.media==='movie')],['movies',formCopy('Series','Séries'),'series',cs.filter(c=>c.media==='series')],['podcasts',podcastText('Podcasts','Podcasts','البودكاست'),'podcast',cs.filter(c=>c.media==='podcast')]].filter(x=>x[3].length).map(([action,label,icon,rows])=>'<section class="section media-shelf"><div class="sectionhead"><h2>'+I(icon)+e(label)+'</h2>'+btn(t('View all'),action,'chevron-right','linkbtn')+'</div>'+shelf(rows.slice(0,6))+'</section>').join('');}
function home() { const cs = visible();if(showcaseMode&&cs.length)return '<header class="library-entry"><h1>'+e(t('Your selection'))+'</h1>'+btn(t('Watch now'),'play','play','primary','data-id="'+e(cs[0].id)+'" data-autofocus')+'</header>'+continueWatching()+libraryShelves();const recent = cfg.recent.map(channel).filter(c => c && !cfg.hidden.includes(c.id)), fav = cs.filter(c => cfg.favorites.includes(c.id)), gs = groups(); return `<div class="hero"><div class="heroart form-brand-art" aria-hidden="true"><img src="brand/form-mark-2.svg" alt=""></div><div class="herocontent"><span class="pill"><span class="dot"></span> ${demoMode ? (showcaseMode ? t('REAL MEDIA SHOWCASE') : t("INTERACTIVE PREVIEW · FICTIONAL")) : cs.length ? t("YOUR MEDIA LIBRARY") : t("YOUR TV, YOUR RULES")}</span><h1>${cs.length ? formCopy("Your media.<br><em>Your choice.</em>","Vos médias.<br><em>Vos choix.</em>") : formCopy("Your media.<br><em>Your time.</em>","Vos médias.<br><em>Votre temps.</em>")}</h1><p>${cs.length ? `${cs.length} ${formCopy("items in your library. Go directly to the media you choose.","médias dans votre bibliothèque. Accédez directement à ce que vous choisissez.")}` : formCopy("TV, radio, films and personal media. Bring your sources. No Zacte account required.","TV, radio, films et médias personnels. Ajoutez vos sources. Aucun compte Zacte obligatoire.")}</p><div class="actions">${cs.length ? btn(t("Watch now"), 'play', 'play', 'primary', `data-id="${e((recent[0] || cs[0]).id)}" data-autofocus`) : btn(t("Add my playlist"), 'settings', 'plus', 'primary', 'data-autofocus')}${btn(cs.length ? 'Guide TV' : t("Launch demo"), cs.length ? 'guide' : 'showcase', 'guide')}${t("</div></div><div class=\"hero-spec\"><span>FORM / 2.0</span><span>TV · RADIO · MEDIA</span></div></div>")}${continueWatching()}${section(t("YOUR PICKS"), recent.length ? t("Recently played") : fav.length ? t("Your selection") : t("Ready to watch"), cs.length ? shelf([...new Map([...recent, ...fav, ...cs].map(c => [c.id, c])).values()].slice(0, 6)) : empty(t("Your library is waiting for its first channels. Import an authorized M3U playlist.")), cs.length ? btn(t("View all"), 'search', 'arrow', 'linkbtn') : '')}${libraryShelves()}${section(t('EXPLORE'), t("Media categories"), gs.length ? `<div class="shelf">${gs.slice(0, 12).map((g, i) => `<button class="tile category" data-action="group" data-group="${e(g)}" style="--tilecolor:${palettes[i % palettes.length]}">${I(catIcon(g))}<strong>${e(g)}</strong><span>${cs.filter(c => c.group === g).length} ${e(t('Media items'))}</span></button>`).join('')}</div>` : `<div class="shelf demo">${[[t("Sports"), 'sport'], [t("Cinema"), 'film'], [t("News"), 'news'], [t("Music"), 'music']].map(([g, i]) => `<button class="tile category" data-action="settings">${I(i)}<strong>${g}${t("</strong><span>Example category</span></button>")}`).join('')}</div>`)}${showcaseMode?'':quickActions()}`; }
function librarySearchKey(value){return String(value||'').normalize('NFD').replace(/\p{M}/gu,'').toLocaleLowerCase().trim();}
function filtered() { let cs = visible(); if (page === 'movies')
    cs = cs.filter(c => c.media === 'movie'||c.media==='series'); if (page === 'live')
    cs = cs.filter(c => c.media !== 'movie'&&c.media!=='series'&&c.media!=='podcast'&&!isRadio(c)); if(page==='radio')cs=cs.filter(isRadio); if (page === 'favorites')
    cs = cs.filter(c => cfg.favorites.includes(c.id)); if (group)
    cs = cs.filter(c => c.group === group); if (query) {
    const q = librarySearchKey(query);
    cs = cs.filter(c => librarySearchKey(c.name + ' ' + c.group).includes(q));
} if (prefs.sort === 'az')
    cs = [...cs].sort((a, b) => a.name.localeCompare(b.name, ZI18n.language())); return cs; }
function libraryEmpty(){const hasFilter=Boolean(query||group);if(hasFilter)return `<div class="empty">${e(t("No matching media."))}<br>${btn(t("Clear filters"),"clearLibraryFilters","refresh","secondary")}</div>`;if(page==="favorites")return `<div class="empty">${e(t("Choose a favorite using the star next to a media item."))}<br>${btn(t("Explore your library"),"home","home","primary")}</div>`;const msg=page==="radio"?t("Add a radio playlist or try the demo radio stations."):page==="movies"?t("Add a film or series, or try the demo films."):t("Add a media source or explore the demo.");return `<div class="empty">${e(msg)}<div class="actions">${btn(t("Configure my sources"),"settings","plus","primary")}${!demoMode?btn(t("Play real demo"),"showcase","play","secondary"):btn(t("Explore your library"),"home","home","secondary")}</div></div>`;}
function results() { const cs = filtered(), n = tvMode?24:48; offset = Math.min(offset, Math.max(0, Math.floor((cs.length - 1) / n) * n)); return `<div id="results">${cs.length?shelf(cs.slice(offset, offset + n)):libraryEmpty()}${cs.length > n ? `<div class="pagination"><button class="secondary" data-action="pagePrev" aria-label="${e(t('Previous'))}" ${offset === 0 ? 'disabled' : ''}>‹</button>${offset + 1}–${Math.min(offset + n, cs.length)} / ${cs.length}<button class="secondary" data-action="pageNext" aria-label="${e(t('Next'))}" ${offset + n >= cs.length ? 'disabled' : ''}>›</button></div>` : ''}</div>`; }
function libraryGroups(){let cs=visible();if(page==='radio')cs=cs.filter(isRadio);if(page==='movies')cs=cs.filter(c=>c.media==='movie'||c.media==='series');if(page==='live')cs=cs.filter(c=>c.media!=='movie'&&c.media!=='series'&&c.media!=='podcast'&&!isRadio(c));if(page==='favorites')cs=cs.filter(c=>cfg.favorites.includes(c.id));return [...new Set(cs.map(c=>c.group).filter(Boolean))].sort((a,b)=>a.localeCompare(b,ZI18n.language()));}
function library() { const last=cfg.recent.map(channel).find(c=>c&&c.media!=='movie'&&c.media!=='series'&&c.media!=='podcast'&&!isRadio(c)&&!cfg.hidden.includes(c.id));const resume=page==='live'&&last?`<div class="resume-strip"><span class="resume-live"><i></i>${e(t('Last channel'))}</span><strong>${e(last.name)}</strong>${btn(t('Resume'),'play','play','primary',`data-id="${e(last.id)}"`)}</div>`:'';const names = { radio:[t('AUDIO'),t('Radio'),t('Listen to your radio stations.')], live: [t("LIVE NOW"), t("All channels"), t("Explore your library by category.")], movies: [t("YOUR CINEMA"), t("Movies"), formCopy('Your films and series.','Vos films et séries.')], favorites: [t("YOUR COLLECTION"), t("Favorites"), t("Your favorite channels, just a remote click away.")], search: [t("DISCOVER"), t("Search"), t("Search for a channel or category.")] }; return head(...names[page]) + resume + (tvMode?channelSpotlight():'') + `<div class="library-toolbar"><div class="searchbox">${I('search')}${t("<input id=\"searchInput\" aria-label=\"Search channels\" placeholder=\"Search channels…\" value=\"")}${e(query)}" autocomplete="off"></div>` + `<div class="filters"><button class="chip ${!group ? 'on' : ''}${t("\" data-action=\"filter\" data-group=\"\">All</button>")}${libraryGroups().map(g => `<button class="chip ${group === g ? 'on' : ''}" data-action="filter" data-group="${e(g)}">${e(g)}</button>`).join('')}</div>` + `<div class="viewtools">${btn(prefs.layout === 'grid' ? t("List view") : t("Grid view"), 'layout', prefs.layout === 'grid' ? 'list' : 'grid')}${btn(prefs.sort === 'az' ? t("Provider order") : t("Sort A–Z"), 'sort', 'sort')}</div>` + '</div>' + results(); }
function channelSpotlight(){const candidates=filtered(),c=candidates.find(x=>x.id===cfg.recent[0])||candidates[0];if(!c)return '';return '<aside class="channel-spotlight" aria-hidden="true"><div class="spot-art"><span id="spotInitials"></span><img id="spotImage" alt="" hidden></div><div class="spot-copy"><small id="spotGroup"></small><h2 id="spotName"></h2><p id="spotProgramme"></p></div><div class="spot-count"><strong>'+candidates.length+'</strong><small>'+e(t('Channels'))+'</small></div></aside>';}
function refreshSpotlight(c){if(!c||!$('#spotName'))return;$('#spotName').textContent=c.name;$('#spotGroup').textContent=c.group||t('Channels');$('#spotProgramme').textContent=program(c)?.title||t('No program information');$('#spotInitials').textContent=c.name.trim().slice(0,3).toUpperCase();const img=$('#spotImage');img.hidden=true;img.removeAttribute('src');if(c.logo&&/^https:\/\//i.test(c.logo)){const requested=c.logo;img.onload=()=>{if(img.getAttribute('src')===requested)img.hidden=false;};img.onerror=()=>{img.hidden=true;};img.referrerPolicy='no-referrer';img.src=requested;}}
app.addEventListener('focusin',ev=>{const tile=ev.target.closest?.('.tile[data-action=play]');if(tile&&tvMode)refreshSpotlight(channel(tile.dataset.id));});
app.addEventListener('error',ev=>artworkState(ev.target),true);
function guide() { if(showcaseMode)refreshShowcaseGuide(); const cs = visible().filter(c => c.media !== 'movie'&&c.media!=='series'&&c.media!=='podcast'&&!isRadio(c)&&(!showcaseMode||c.media==='live')); return head(t("PROGRAMS"), 'Guide TV', showcaseMode?formCopy('Fictional example schedule, not a live broadcast.','Grille fictive de démonstration, pas de diffusion en direct.'):t("Current and upcoming programs from your XMLTV source.")) + (!epg.size ? `<div class="empty">${e(t("No XMLTV guide loaded. Configure a program source."))}<br>${btn(t('Configure TV guide'),'configureGuide','guide','primary')}</div>` : btn(t("Refresh guide"), 'epgRefresh', 'guide')) + (cs.length ? `${t("<div class=\"section guide\"><div class=\"guide-row header\"><div>CHANNEL</div><div>NOW</div><div>UP NEXT</div></div>")}${cs.slice(offset, offset + 80).map(c => { const ps = epg.get(c.tvgId) || epg.get(c.name) || [], now = Date.now(), p = C.current(ps, now), next = ps.find(x => x.start > now); const cell = (x, cls) => `<div class="${cls}" ${cls==='current'?'data-current-label="'+e(t('NOW'))+'"':''}>${cls==='next-program'?'<span class="guide-next-label">'+e(t('Up next'))+'</span>':''}${x ? `<small>${time(x.start)} — ${time(x.stop)}</small><strong>${e(x.title)}</strong>${cls === 'current' ? `<div class="progress"><i style="width:${Math.max(0, Math.min(100, (now - x.start) / (x.stop - x.start) * 100))}%"></i></div>` : ''}` : t("<small>Not available</small>")}</div>`; return `<div class="guide-row"><button data-action="play" data-id="${e(c.id)}" class="guide-channel"><span class="guide-art">${mediaArtwork(c)}</span><span>${e(c.name)}</span></button>${cell(p, 'current')}${cell(next, 'next-program')}</div>`; }).join('')}</div>${cs.length > 80 ? `<div class="pagination"><button class="secondary" data-action="guidePrev" aria-label="${e(t('Previous'))}" ${offset === 0 ? 'disabled' : ''}>‹</button>${offset + 1}–${Math.min(offset + 80, cs.length)} / ${cs.length}<button class="secondary" data-action="guideNext" aria-label="${e(t('Next'))}" ${offset + 80 >= cs.length ? 'disabled' : ''}>›</button></div>` : ''}` : ''); }
function settings() { return head(t("CONTROL CENTER"), t("Your TV universe"), t("Import, customize and transfer configurations without an account.")) + `<div class="stats"><div class="stat"><b>${cfg.channels.length}${t("</b><small>Channels</small></div><div class=\"stat\"><b>")}${cfg.sources.length}</b><small>Sources</small></div><div class="stat"><b>${groups().length}${t("</b><small>Worlds</small></div><div class=\"stat\"><b>")}${cfg.favorites.length}${t("</b><small>Favorites</small></div></div><section class=\"section settingsgrid\">")}${discoveryPanel()}${authPanel()}<div class="panel"><h2>${I('plus')}${t(" New source</h2><p>Your provider’s HTTP(S) URL or a local M3U file. Links stay on this device.</p><form id=\"sourceForm\"><label for=\"sourceName\">Name</label><input id=\"sourceName\" placeholder=\"My television\" maxlength=\"80\"><label for=\"sourceUrl\">URL M3U / M3U8</label><input id=\"sourceUrl\" type=\"password\" autocomplete=\"off\" placeholder=\"https://…\" required><label class=\"checkline\"><input type=\"checkbox\" id=\"sourceRemember\"> Remember URLs on this device (unencrypted)</label><div class=\"actions\"><button class=\"primary\" type=\"submit\">Import playlist</button></div></form><label for=\"m3uFile\">Or M3U / M3U8 file</label><input type=\"file\" id=\"m3uFile\" accept=\".m3u,.m3u8,.txt\"><label for=\"m3uText\">Or paste M3U content</label><textarea id=\"m3uText\" placeholder=\"#EXTM3U\"></textarea>")}${btn(t("Import text"), 'pasteM3u')}</div><div class="panel"><h2>${I('guide')}${t(" XMLTV programs</h2><p>Match by tvg-id, with channel name fallback. No program data is invented.</p><form id=\"epgForm\"><label for=\"epgUrl\">XMLTV URL (uncompressed XML)</label><input id=\"epgUrl\" type=\"password\" autocomplete=\"off\" value=\"")}${e(cfg.epgUrl)}${t("\" placeholder=\"https://…\" required><div class=\"actions\"><button class=\"primary\" type=\"submit\">Load guide</button></div></form><label for=\"epgFile\">Or XML file</label><input type=\"file\" id=\"epgFile\" accept=\".xml\"><p>")}${epg.size ? epg.size + t(" program identifiers loaded") : t("No guide loaded in memory")}${t("</p><hr style=\"border:0;border-top:1px solid var(--line);margin:22px 0\"><h2>Transfer to TV</h2><p>Export JSON, then import it on Android. This file may contain IPTV credentials: never publish it on GitHub.</p><div class=\"actions\">")}${btn(t("Export JSON"), 'export', 'download')}${btn(t("Copy JSON"), 'copy')}${t("</div><label for=\"configFile\">Import JSON configuration</label><input type=\"file\" id=\"configFile\" accept=\".json\"><label for=\"configText\">Or paste JSON configuration</label><textarea id=\"configText\" placeholder=\"{…}\"></textarea>")}${btn(t("Restore"), 'restore')}${t("<form id=\"configUrlForm\"><label for=\"configUrl\">Or trusted JSON URL (optional)</label><input id=\"configUrl\" type=\"url\" placeholder=\"https://…\" required><div class=\"actions\"><button class=\"secondary\" type=\"submit\">Import from URL</button></div></form></div></section>")}${languagePanel()}${appearancePanel()}${vaultPanel()}${section(t("LIBRARY"), t("My sources"), `<div class="panel">${cfg.sources.length ? cfg.sources.map(s => `<div class="source-row"><div><strong>${e(s.name)}</strong><small>${cfg.channels.filter(c => c.source === s.id).length}${t(" channels · ")}${privateSources.has(s.id) ? t("Private session") : s.type === 'xtream' ? 'Xtream' : s.url ? t("Remote URL") : t("Local import")}</small></div><div class="actions">${(s.url || xtreamSessions.has(s.id) || basicAuth.has(s.id)) ? btn(t("Refresh"), 'refreshSource', '', 'secondary', `data-id="${e(s.id)}"`) : ''}${btn(t("Delete"), 'removeSource', '', 'danger', `data-id="${e(s.id)}"`)}</div></div>`).join('') : t("<p>No sources configured.</p>")}</div>`)}${section(t("CUSTOMIZATION"), t("Manage channels"), `${t("<div class=\"panel\"><label for=\"manageSearch\">Filter by name</label><input id=\"manageSearch\" placeholder=\"Search…\"><div id=\"manageResults\">")}${manageRows('')}</div></div>`)}${t("<p class=\"footnote\">Private sources remain in memory for the session and are excluded from plain exports. Remembered sources are not encrypted. Web: HTTPS and CORS depend on the provider. Android: native network playback, formats depend on device codecs.</p>")}`; }
function manageRows(q) { const rows = cfg.channels.filter(c => c.name.toLowerCase().includes(q.toLowerCase())).slice(0, 60); return rows.length ? rows.map(c => `<div class="source-row"><div><strong>${e(c.name)}</strong><small>${e(c.group)}${cfg.hidden.includes(c.id) ? t(" · HIDDEN") : ''}</small></div><div class="actions">${btn(t("Edit"), 'edit', '', 'secondary', `data-id="${e(c.id)}"`)}${btn(cfg.hidden.includes(c.id) ? t("Show") : t("Hide"), 'hide', '', 'secondary', `data-id="${e(c.id)}"`)}</div></div>`).join('') : t("<p>No channels.</p>"); }
function clock() { const el = $('#clock'); if (el)
    el.textContent = time(Date.now()); }
setInterval(clock, 10000);
let remoteLibraryKey='',desktopPairActive=false,trackedDesktopCast=null;
function publishRemoteLibrary(){if(!(native?.remoteLibrary&&tvMode)&&!desktopPairActive)return;const rows=demoMode?[]:visible().filter(c=>c.media!=='movie'&&c.media!=='series'&&c.media!=='podcast').slice(0,20000).map(c=>({id:c.id,name:c.name,group:c.group,kind:isRadio(c)?'radio':'tv'}));const raw=JSON.stringify(rows);if(raw!==remoteLibraryKey){remoteLibraryKey=raw;if(tvMode)native?.remoteLibrary?.(raw);}if(desktopPairActive)desktop.remoteCatalog(rows,dialog.open?playing[activeWallIndex()]?.id||'':'');}
const choiceWords={"en":["Make it yours","Optional sounds are off unless you choose them. You can change this in Appearance.","Interface sounds","Startup sound","Enable all","Keep off","Save choices"],"fr":["À vous de choisir","Les sons facultatifs sont désactivés tant que vous ne les choisissez pas. Modifiez-les dans Apparence.","Sons d’interface","Son de démarrage","Tout activer","Tout refuser","Enregistrer mes choix"],"de":["Deine Wahl","Optionale Töne sind aus, bis du sie auswählst. Änderungen sind jederzeit möglich.","Oberflächentöne","Startton","Alle aktivieren","Alle ablehnen","Auswahl speichern"],"es":["Tú eliges","Los sonidos opcionales están desactivados hasta que los elijas.","Sonidos de interfaz","Sonido de inicio","Activar todo","Rechazar todo","Guardar opciones"],"pt":["Tu escolhes","Os sons opcionais estão desativados até os escolheres.","Sons da interface","Som inicial","Ativar tudo","Recusar tudo","Guardar escolhas"],"it":["Scegli tu","I suoni facoltativi sono disattivati finché non li scegli.","Suoni interfaccia","Suono di avvio","Attiva tutto","Rifiuta tutto","Salva scelte"],"ar":["الاختيار لك","الأصوات الاختيارية معطّلة حتى تختارها.","أصوات الواجهة","صوت البدء","تفعيل الكل","رفض الكل","حفظ الاختيارات"],"zh":["由你选择","可选声音默认关闭，直到你主动选择。","界面声音","启动声音","全部启用","全部拒绝","保存选择"],"ja":["自分で選ぶ","オプションの音は選択するまで無効です。","操作音","起動音","すべて有効","すべて拒否","選択を保存"],"ru":["Ваш выбор","Необязательные звуки выключены до вашего выбора.","Звуки интерфейса","Звук запуска","Включить всё","Отклонить всё","Сохранить выбор"],"hi":["आपकी पसंद","वैकल्पिक ध्वनियाँ आपकी अनुमति तक बंद हैं।","इंटरफ़ेस ध्वनि","स्टार्टअप ध्वनि","सभी चालू करें","सभी अस्वीकार करें","चयन सहेजें"]};
const choiceWord=i=>(choiceWords[ZI18n.language()]||choiceWords.en)[i];
function choiceSetupPanel(){if(choiceSetupDone||demoMode||native||desktop)return '';return '<section class="panel choice-setup" aria-labelledby="choiceSetupTitle"><h2 id="choiceSetupTitle">'+e(choiceWord(0))+'</h2><p>'+e(choiceWord(1))+'</p><div class="choice-setup-options"><label><input id="choiceUiSound" type="checkbox" '+(prefs.sound?'checked':'')+'>'+e(choiceWord(2))+'</label><label><input id="choiceIntroSound" type="checkbox" '+(prefs.introSound?'checked':'')+'>'+e(choiceWord(3))+'</label></div><div class="actions">'+btn(choiceWord(4),'choiceAll','','secondary')+btn(choiceWord(5),'choiceNone','','secondary')+btn(choiceWord(6),'choiceSave','','secondary')+'</div></section>';}
function applyChoiceSetup(mode){prefs.sound=mode==='all'||(mode==='save'&&!!$('#choiceUiSound')?.checked);prefs.introSound=mode==='all'||(mode==='save'&&!!$('#choiceIntroSound')?.checked);if(!prefs.sound&&!prefs.introSound)stopUiTones();choiceSetupDone=true;try{localStorage.setItem('zacte-choice-setup-v1','1');}catch{}savePrefs();render();}
function render() { publishRemoteLibrary();const priorFocus=document.activeElement;const focusKey=priorFocus?.dataset?.action?{action:priorFocus.dataset.action,id:priorFocus.dataset.id,tab:priorFocus.dataset.tab,lang:priorFocus.dataset.lang,group:priorFocus.dataset.group,theme:priorFocus.dataset.theme}:null;document.documentElement.lang = ZI18n.language(); ZI18n.applyStatic();if(typeof refreshCommandIcons==='function')refreshCommandIcons(); native?.setLanguage?.(ZI18n.language());native?.setNavigationSounds?.(!!prefs.sound); desktop?.setLanguage?.(ZI18n.language()); document.documentElement.dataset.theme = ['aurora', 'light', 'mist'].includes(prefs.theme) ? prefs.theme : 'aurora'; native?.setTheme?.(document.documentElement.dataset.theme); app.innerHTML = `${t("<div class=\"shell\"><nav class=\"rail\" aria-label=\"Main navigation\"><img class=\"brand\" src=\"icon.svg\" width=\"46\" height=\"46\" alt=\"Zacte\">")}${navigationItems().map(([p, t, i]) => `<button class="navbtn ${page === p ? 'active' : ''}" data-action="${p}" ${page === p ? 'aria-current="page"' : ''}>${I(i)}${t}</button>`).join('')}${moreNav()}</nav><main class="main"><header class="topbar"><div class="wordmark"><img class="header-brand" src="icon.svg" width="28" height="28" alt=""><span>Zacte</span></div><span class="version">${PRODUCT_VERSION}</span><button class="by-aio about-link aio-label" data-action="about" aria-label="${e(t("About Zapnoria"))} — AIO">${aioSignature()}</button><div class="spacer"></div><span class="status"><span class="dot"></span>${native ? (tvMode?'ANDROID TV':'ANDROID MOBILE') : desktop ? 'WINDOWS' : t("WEB MODE")}</span><span class="clock" id="clock"></span>${btn(ZI18n.language() === 'fr' ? 'EN' : 'FR', 'language', '', 'secondary', `data-lang="${ZI18n.language() === 'fr' ? 'en' : 'fr'}" aria-label="${ZI18n.language() === 'fr' ? 'English' : 'Français'}"`)}${btn(prefs.sound ? t("Sound on") : t("Sound off"), 'sound', prefs.sound?'volume':'muted', 'soundbtn', 'aria-pressed="'+Boolean(prefs.sound)+'" aria-label="'+e(prefs.sound?t('Sound on'):t('Sound off'))+'" title="'+e(prefs.sound?t('Sound on'):t('Sound off'))+'"')}${demoMode ? btn(t("Exit demo"), 'exitDemo', '', 'secondary') : ''}${page==='home'&&!native&&!desktop?'':t("<button class=\"iconbtn\" aria-label=\"Settings\" data-action=\"settings\">")+I('settings')+"</button>"}</header>${showcaseMode?(page==='home'?'':'<p class="demo-catalog-note">'+e(formCopy('Demo library · example channels and recorded audio','Bibliothèque démo · chaînes exemples et audio enregistré'))+' · <a href="demo/credits.html" target="_blank" rel="noopener">'+e(formCopy('Sources and licenses','Sources et licences'))+'</a></p>'):''}${page === 'home' ? (choiceSetupPanel()+(mobileProfile ? mobileHome() : home())) : page === 'settings' ? settings() : page === 'guide' ? guide() : page==='media'?mediaPage():page==='podcasts'?podcastPage():library()}${showcaseMode&&page==='home'?showcaseStory():''}${signatureFooter()}</main></div>`; syncArtwork(app);clock();if(tvMode&&$('#spotName'))refreshSpotlight(filtered().find(c=>c.id===cfg.recent[0])||filtered()[0]); const guideFile=$('#epgFile');if(guideFile)guideFile.accept='.xml,.gz,application/gzip';const guideLabel=app.querySelector('label[for="epgUrl"]');if(guideLabel)guideLabel.textContent=t('XMLTV URL (.xml / .xml.gz)'); if(page==='settings'){const remember=$('#sourceRemember');if(remember)remember.checked=true;const label=remember?.parentElement;if(label&&native?.saveLibrary)label.lastChild.textContent=' '+t('Save this playlist on this Android device (encrypted)');applySettingsTabs();} if(focusKey&&(tvMode||priorFocus?.matches(':focus-visible')||focusKey.action==='theme')){const matching=[...app.querySelectorAll('[data-action]')].find(el=>el.dataset.action===focusKey.action&&el.dataset.id===focusKey.id&&el.dataset.tab===focusKey.tab&&el.dataset.lang===focusKey.lang&&el.dataset.group===focusKey.group&&el.dataset.theme===focusKey.theme&&el.getClientRects().length);if(matching)matching.focus({preventScroll:true});} }
let req = 0;
const pending = new Map();
window.zapNativeResult = (id, ok, text) => { const p = pending.get(String(id)); if (p) {
    pending.delete(String(id));
    clearTimeout(p.timer);
    ok ? p.resolve(text) : p.reject(Error(text));
} };
async function fetchText(url, authorization = '') { const u = C.allowed(url, undefined, ['http:', 'https:']); if (!u)
    throw Error(t("Invalid HTTP(S) URL")); if (desktop?.fetchText) {
        const result = await desktop.fetchText(u, authorization);
        if (!result?.ok) throw Error(t(result?.error || "Connection failed"));
        return result.text;
    } if (native?.fetchText)
    return new Promise((resolve, reject) => { const id = String(++req), timer = setTimeout(() => { pending.delete(id); reject(Error(t("Network timeout"))); }, 45000); pending.set(id, { resolve, reject, timer }); if (authorization) {
        if (native.fetchTextAuth)
            native.fetchTextAuth(id, u, authorization);
        else {
            pending.delete(id);
            clearTimeout(timer);
            reject(Error(t("Android version does not support Basic authentication")));
        }
    }
    else
        native.fetchText(id, u); }); if (location.protocol === 'https:' && u.startsWith('http:'))
    throw Error(t("HTTP blocked on HTTPS. Use Android or an HTTPS source.")); const controller = new AbortController(), timeout = setTimeout(() => controller.abort(), 30000); try {
    const r = await fetch(u, { signal: controller.signal, credentials: 'omit', referrerPolicy: 'no-referrer', ...(authorization ? { headers: { Authorization: authorization }, redirect: 'error' } : {}) });
    if (!r.ok)
        throw Error('HTTP ' + r.status);
    const reader = r.body?.getReader();
    if (!reader)
        return await r.text();
    const dec = new TextDecoder();
    let str = '', total = 0;
    while (true) {
        const { done, value } = await reader.read();
        if (done)
            break;
        total += value.byteLength;
        if (total > 15 * 1024 * 1024) {
            await reader.cancel();
            throw Error(t("File exceeds 15 MB"));
        }
        str += dec.decode(value, { stream: true });
    }
    return str + dec.decode();
}
finally {
    clearTimeout(timeout);
} }
async function task(fn) { if (busy) {
    toast(t("An operation is already in progress"));
    return;
} busy = true; app.setAttribute('aria-busy', 'true'); try {
    await fn();
}
catch (err) {
    toast((err instanceof TypeError ? t("Connection failed") : err?.name === 'AbortError' ? t("Network timeout") : err?.message || t("Error")) + (!native && !desktop && err instanceof TypeError ? t(" — Check CORS and HTTPS.") : ''));
}
finally {
    busy = false;
    app.removeAttribute('aria-busy');
} }
function addM3u(text, name, url = '', existing = '', remember = true, type = 'm3u', mediaKind = 'auto') { if (demoMode)
    exitDemo(false); const id = existing || C.hash((url || name) + '|' + (url ? 'remote' : Date.now())), cs = C.parseM3U(text, url, id); if (!cs.length)
    throw Error(t("No valid channel URL found")); const old = new Map(cfg.channels.filter(c => c.source === id).map(c => [c.id, c])); if (existing) {
    for (const c of cs) {
        const previous = old.get(c.id);
        if (previous) {
            c.name = previous.name;
            c.group = previous.group;
        }
    }
} if(['live','radio','movie'].includes(mediaKind)){for(const c of cs)c.media=mediaKind;}else if(/radio/i.test(name||'')||/ipradio/i.test(url))for(const c of cs)c.media='radio';else for(const c of cs)if(isRadio(c))c.media='radio'; if (!remember || type!=='m3u' || C.hasCredentials(url) || cs.some(c => C.hasCredentials(c.url) || C.hasCredentials(c.logo)))
    privateSources.add(id);
else
    privateSources.delete(id); if(native?.saveLibrary&&type==='m3u'){if(remember)rememberedM3u.add(id);else rememberedM3u.delete(id);} cfg.channels = [...cfg.channels.filter(c => c.source !== id), ...cs].slice(0, 20000); cfg.sources = [...cfg.sources.filter(s => s.id !== id), { id, name: name || t("My playlist"), url, type, mediaKind }]; cfg = C.cleanConfig(cfg); const saved=persist(); render(); if(!saved)return;toast(cs.length + t(" channels imported")); }
function parseEpg(text) { const doc = new DOMParser().parseFromString(text, 'application/xml'); if (doc.querySelector('parsererror') || doc.documentElement.tagName !== 'tv')
    throw Error(t("Invalid XMLTV")); const next = new Map(); for (const n of Array.from(doc.querySelectorAll('programme')).slice(0, 150000)) {
    const id = n.getAttribute('channel'), start = C.xmlTime(n.getAttribute('start')), stop = C.xmlTime(n.getAttribute('stop'));
    if (!id || !Number.isFinite(start) || !Number.isFinite(stop) || stop <= start)
        continue;
    const p = { start, stop, title: n.querySelector('title')?.textContent || t("Untitled") };
    if (!next.has(id))
        next.set(id, []);
    next.get(id).push(p);
} for (const v of next.values())
    v.sort((a, b) => a.start - b.start); for (const n of doc.querySelectorAll('channel')) {
    const arr = next.get(n.getAttribute('id'));
    if (arr)
        for (const display of n.querySelectorAll('display-name'))
            if (!next.has(display.textContent))
                next.set(display.textContent, arr);
} epg = next; render(); toast(t("TV guide loaded")); }
function restore(text) { if (demoMode)
    exitDemo(false); const c = C.cleanConfig(JSON.parse(text)); if ((cfg.channels.length||cfg.podcastFeeds?.length||cfg.podcastReferences?.length) && !confirm(t("Replace the local configuration? Private sources require encrypted storage or vault export.")))
    return; cfg = c; rememberedM3u.clear();if(native?.saveLibrary)for(const src of c.sources)if(src.type==='m3u')rememberedM3u.add(src.id); privateSources = new Set([...c.sources.filter(s=>s.type!=='m3u'||C.hasCredentials(s.url)).map(s=>s.id),...c.channels.filter(x=>C.hasCredentials(x.url)||C.hasCredentials(x.logo)).map(x=>x.source)]); xtreamSessions.clear(); basicAuth.clear(); privateEpg = C.hasCredentials(c.epgUrl); epg = new Map(); persist(); nav('home'); toast(t("Configuration restored")); }
function download() { if (demoMode) {
    toast(t("Exit the demo before exporting."));
    return;
} if (!confirm(t("Export remembered sources? URLs may contain passwords. Private sources are excluded.")))
    return; const txt = JSON.stringify(publicConfig(), null, 2); if (native?.saveConfigFile){native.saveConfigFile(txt,'zacte-config.json');return;}if (native?.shareText) {
    native.shareText(txt);
    return;
} const u = URL.createObjectURL(new Blob([txt], { type: 'application/json' })), a = document.createElement('a'); a.href = u; a.download = 'zacte-config.json'; a.click(); setTimeout(() => URL.revokeObjectURL(u), 1000); }
function saveRecent(c) { if (c.url?.startsWith('blob:')||c.id==='cast-session') return; cfg.recent = [c.id, ...cfg.recent.filter(id => id !== c.id)].slice(0, 24); if(!demoMode){clearTimeout(recentSaveTimer);recentSaveTimer=setTimeout(()=>persist(),600);} }
let video = $('#video');const dialog = $('#player');
let signalGraph=null,signalAudioEpoch=0,signalPicture=0,signalAudio=0,syncTimer=null,syncFrame=null;
function decorateCommands(){const map={closePlayer:'back',lastChannelBtn:'last',channelDrawerBtn:'channel-list',full:document.documentElement.classList.contains('unused')?'shrink':'full',retry:'refresh',mute:'volume',prev:'skip-previous',next:'skip-next',wallPrimaryPick:'channel-list',enhanceBtn:'compare',signalBtn:'diagnostics'};for(const [id,icon] of Object.entries(map)){const el=document.getElementById(id);if(!el)continue;el.dataset.commandIcon=icon;}for(const el of document.querySelectorAll('[data-wall-count]'))el.dataset.commandIcon=({1:'one',2:'two',4:'four'})[el.dataset.wallCount];refreshCommandIcons();}
function refreshCommandIcons(){for(const el of document.querySelectorAll('[data-command-icon]')){const id=el.id;let name=el.dataset.commandIcon;if(id==='full'&&el.getAttribute('aria-pressed')==='true')name='shrink';if(id==='mute'){const audible=wallSlots.length?([video,...wallSlots.map(s=>s.video)][wallActive]||video):video;const muted=(wallSlots.length?wallMuted:video.muted)||audible.volume===0;const label=t(muted?'Unmute':'Mute');name=muted?'muted':'volume';el.setAttribute('aria-pressed',String(muted));el.setAttribute('aria-label',label);el.title=label;if(el.textContent.trim()!==label)el.textContent=label;}if(['lastChannelBtn','channelDrawerBtn','enhanceBtn','signalBtn','retry','prev','next','mute'].includes(id)){const label=id==='mute'?el.getAttribute('aria-label'):(el.textContent.trim()||el.getAttribute('aria-label'));if(label){el.setAttribute('aria-label',label);el.title=label;}el.classList.add('visual-command');}const old=el.querySelector('svg.command-glyph');if(old&&old.dataset.glyph===name)continue;if(old)old.remove();const markup=I(name).replace('<svg ','<svg class="command-glyph" data-glyph="'+name+'" ');el.insertAdjacentHTML('afterbegin',markup);}}
let wallSlots=[],wallActive=0,wallMuted=false,wallPreviousMute=false;
decorateCommands();
const wallStage=$('#wallStage');
for(const b of document.querySelectorAll('[data-wall-count]'))b.onclick=()=>setWall(Number(b.dataset.wallCount));
$('#wallPrimarySelect').onclick=()=>selectWall(0);$('#wallPrimaryPick').onclick=()=>{selectWall(0);openWebChannels();};
$('#channelDrawerBtn').onclick=()=>openWebChannels();
$('#lastChannelBtn').onclick=()=>{const prev=wallActive?wallSlots[wallActive-1]?.previous:previousWebChannel;if(prev>=0)changeWebChannel(prev);};
function dashKind(c){return c?.kind==='dash'||/\.mpd(?:$|[?#])/i.test(c?.url||'');}
function createDash(c,v,status){if(!window.dashjs?.MediaPlayer){status('DASH unavailable on this device.');return null;}let engine=null;try{engine=window.dashjs.MediaPlayer().create();engine.on(window.dashjs.MediaPlayer.events.ERROR,()=>status('DASH stream unavailable: network, CORS or format.'));engine.initialize(v,c.url,true);return engine;}catch(e){if(engine)try{engine.reset();}catch{}status('DASH stream unavailable: network, CORS or format.');return null;}}
function transportKind(c){if(c?.kind==='mpegts'||c?.kind==='flv')return c.kind;const u=c?.url||'';return /\.flv(?:$|[?#])/i.test(u)?'flv':/\.(ts|m2ts|mts)(?:$|[?#])/i.test(u)?'mpegts':'';}
function createTransport(c,v,status){const kind=transportKind(c);if(!kind||!window.mpegts?.isSupported()){status('MPEG-TS / FLV unavailable on this device.');return null;}let engine=null;try{engine=window.mpegts.createPlayer({type:kind,url:c.url,isLive:!(/\.(m2ts|mts)(?:$|[?#])/i.test(c.url)||c.media==='movie')},{enableWorker:false,enableStashBuffer:true});engine.on(window.mpegts.Events.ERROR,()=>status('MPEG-TS / FLV unavailable: network, CORS or codec.'));engine.attachMediaElement(v);engine.load();Promise.resolve(engine.play()).catch(()=>status('Press Play.'));return engine;}catch(e){if(engine)try{engine.destroy();}catch{}status('MPEG-TS / FLV unavailable: network, CORS or codec.');return null;}}
let webResume=null,primaryEpoch=0,primaryStatus='';
function syncPlaybackNotice(){const panel=$('#playbackNotice');if(!panel)return;const msg=$('#playerStatus').textContent;const failures=['Stream unavailable or format incompatible with this browser.','HLS stream unavailable: network, CORS or format.','Stream incompatible with this browser','This format requires the Android player.','HTTP blocked on this HTTPS portal. Use Android.','HLS unavailable: install hls.js (npm run vendor) or use Android.','DASH stream unavailable: network, CORS or format.','Transport stream unavailable: network, CORS or format.','HLS unavailable'];const active=dialog.open&&(failures.some(x=>msg===t(x))||msg===formCopy('No network. Check your connection.','Aucun réseau. Vérifiez votre connexion.'));panel.hidden=!active;if(active){$('#playbackNoticeText').textContent=msg;$('#playbackNoticeTitle').textContent=t('Playback unavailable');$('#playbackNoticeRetry').textContent=t('Retry');$('#playbackNoticeClose').textContent=t('Close player');}}
function setPrimaryStatus(msg){primaryStatus=msg;if(wallActive===0&&dialog.open){$('#playerStatus').textContent=msg;syncPlaybackNotice();}}
const playbackNoticeObserver=new MutationObserver(syncPlaybackNotice);playbackNoticeObserver.observe($('#playerStatus'),{childList:true,characterData:true,subtree:true});
$('#playbackNoticeRetry').onclick=()=>$('#retry').click();$('#playbackNoticeClose').onclick=()=>$('#closePlayer').click();
function stop() { $('#playbackNotice').hidden=true;captureMovieProgress(true);movieSession=null;primaryEpoch++;primaryStatus=''; if(webResume){webResume.abort();webResume=null;}castPlaybackProof=null;video.classList.add('awaiting-frame');if(dashPlayer){const old=dashPlayer;dashPlayer=null;try{old.reset();}catch{}}if(tsPlayer){const old=tsPlayer;tsPlayer=null;old.destroy();}if (hls) {
    hls.destroy();
    hls = null;
} stopSyncWatch();video.pause(); video.removeAttribute('src'); video.load(); releaseSignalAudio(); }
function startPlayer(id,replay=false) { resetWall();const c = channel(id); if (!c)
    return; if(!native||demoMode){if(!startupCuePlayed&&prefs.introSound)chime('brand');else chime('play');} const pool = c.media==='podcast'?[c]:visible().filter(x=>(c.media==='movie'||c.media==='series')?x.media===c.media:isRadio(c)?isRadio(x):x.media!=='movie'&&x.media!=='series'&&x.media!=='podcast'&&!isRadio(x)); playing = pool.some(x => x.id === id) ? pool : [c, ...pool]; pi = playing.findIndex(x => x.id === id);previousWebChannel=-1; saveRecent(c); if (native?.play && !demoMode) {
    invalidateNativeMovieSession();nativeMovieToken=Array.from(crypto.getRandomValues(new Uint32Array(4)),x=>x.toString(16).padStart(8,'0')).join('');nativeMovieIds=new Map(playing.filter(movieEligible).map(x=>[x.id,x.url]));
    native.play(JSON.stringify(playing.map(x => {const allowed=nativeMovieIds.has(x.id),m=allowed&&!(replay&&x.id===id)?moviePosition(x):null;return {id:x.id,name:x.name,url:x.url,kind:x.kind,group:x.group,media:x.media,logo:x.logo||'',program:program(x)?.title||'',resumeMs:x.media==='podcast'&&!replay?Math.round(podcastPosition(x.id)*1000):m?Math.round(m.at*1000):0,resumeDurationMs:m?Math.round(m.duration*1000):0,resumeAllowed:allowed,resumeToken:allowed?nativeMovieToken:''};})),pi);
    return;
} activeBefore = document.activeElement; if (!dialog.open)
    dialog.showModal(); tune(!replay?(c.media==='podcast'?podcastPosition(c.id):moviePosition(c)?.at??null):null); }
function tune(resumeAt=null) { const c = playing[pi]; if (!c)
    return; stop();const epoch=primaryEpoch,element=video;const current=()=>epoch===primaryEpoch&&element===video&&playing[pi]===c&&dialog.open;const statusText=msg=>{if(current())setPrimaryStatus(t(msg));};if(!native&&movieEligible(c)&&!wallSlots.length)movieSession={c,v:element,epoch,started:false,expectedDuration:moviePosition(c)?.duration??null};if(Number.isFinite(resumeAt)&&resumeAt>0){const v=video,abort=new AbortController();webResume=abort;const deadline=setTimeout(()=>abort.abort(),12000);abort.signal.addEventListener('abort',()=>{clearTimeout(deadline);if(webResume===abort)webResume=null;},{once:true});const restore=()=>{if(v!==video||playing[pi]!==c||!dialog.open){abort.abort();return;}if(!Number.isFinite(v.duration)||v.duration<=0||!v.seekable.length)return;const podcastRecord=podcastSyncPosition(c),expected=podcastRecord?podcastRecord.durationMs/1000:movieSession?.expectedDuration;if(resumeAt>=v.duration-1||((movieEligible(c)||podcastRecord)&&Number.isFinite(expected)&&Math.abs(v.duration-expected)>Math.max(2,expected*.02))){abort.abort();if(movieEligible(c))forgetMovie(c.id);if(c.media==='podcast')savePodcastPosition(c.id,0);return;}for(let i=0;i<v.seekable.length;i++){const start=v.seekable.start(i),end=v.seekable.end(i);if(resumeAt>=start&&resumeAt<=end){try{v.currentTime=resumeAt;abort.abort();}catch{}return;}}};for(const name of ['loadedmetadata','durationchange','canplay','progress'])v.addEventListener(name,restore,{signal:abort.signal});}syncRecovered=false;applyPicture(0); saveRecent(c);if(desktopPairActive)publishRemoteLibrary(); $('#playingName').textContent = c.name;updatePlayerArt(c);updateRadioStage(c);$('#lastChannelBtn').disabled=previousWebChannel<0;updateWallButtons(); const fictional=demoMode&&!showcaseMode&&!localVideoUrl; $('#demoScreen').hidden = !fictional; video.hidden = fictional; video.loop=false;$('#showcaseEnd').hidden=true;updateShowcaseCaption(); $('#playerInfo').textContent = c.group + ' · ' + (pi + 1) + ' / ' + playing.length; $('#playerProgram').textContent = program(c)?.title || t("No program information"); if (fictional) {
    $('#demoName').textContent = c.name;
    statusText('Fictional preview · no stream');
    return;
} statusText('Connecting to stream…'); if (!/^(https?:|zapnoria:|blob:)/.test(c.url)) {
    statusText('This format requires the Android player.');
    return;
} if (location.protocol === 'https:' && c.url.startsWith('http:')) {
    statusText('HTTP blocked on this HTTPS portal. Use Android.');
    return;
} if(dashKind(c)){dashPlayer=createDash(c,video,msg=>{if(!current())return;statusText(msg);if(c.id==="cast-session"&&/unavailable/i.test(msg))reportDesktopCast(trackedDesktopCast,"failed");});return;} if(transportKind(c)){tsPlayer=createTransport(c,video,msg=>{if(!current())return;statusText(msg);if(c.id==="cast-session"&&/unavailable/i.test(msg))reportDesktopCast(trackedDesktopCast,"failed");});return;} const isHls = c.kind === 'hls' || /\.m3u8(?:$|[?#])/i.test(c.url); if (isHls && !video.canPlayType('application/vnd.apple.mpegurl') && !window.Hls?.isSupported()) {
    statusText('HLS unavailable: install hls.js (npm run vendor) or use Android.');
    return;
} if (isHls && !video.canPlayType('application/vnd.apple.mpegurl') && window.Hls?.isSupported()) {
    const engine = new Hls({ enableWorker: true, backBufferLength: 30, maxLiveSyncPlaybackRate:1.03 });hls=engine;
    engine.on(Hls.Events.MANIFEST_PARSED, () => {if(current()&&hls===engine)element.play().catch(err=>{if(err?.name!=='AbortError'&&!element.error&&element.paused)statusText('Press Play.');});});
    engine.on(Hls.Events.ERROR, (_, d) => {if(current()&&hls===engine&&d.fatal){statusText('HLS stream unavailable: network, CORS or format.');if(c.id==='cast-session')reportDesktopCast(trackedDesktopCast,'failed');}});
    engine.loadSource(c.url);engine.attachMedia(element);
}
else {
    video.src = c.url;
    element.play().catch(err => {if(err?.name!=='AbortError'&&!element.error&&element.paused)statusText('Press Play or check the stream format.');});
} }
let previousWebChannel=-1;
function changeWebChannel(index){if(index<0||index>=playing.length||(wallSlots.length&&!wallCompatible(playing[index])))return;if(wallActive>0){const slot=wallSlots[wallActive-1];if(!slot||slot.index===index)return;chime('transition');slot.previous=slot.index;loadWallSlot(slot,index);syncWallHeader();return;}if(index===pi)return;chime('transition');previousWebChannel=pi;pi=index;tune(wallSlots.length?null:moviePosition(playing[pi])?.at??null);if(wallSlots.length)syncWallHeader();}
function zap(step) { if (!playing.length)
    return; changeWebChannel((activeWallIndex() + step + playing.length) % playing.length); }
// A cast receipt confirms what the receiver actually renders, not a play() request.
let castPlaybackProof=null;
function currentCast(v,id){return !!id&&id===trackedDesktopCast&&v===video&&playing[pi]?.id==='cast-session';}
function resetCastProgress(v){const q=castPlaybackProof;if(q&&q.video===v){q.position=v.currentTime;q.at=performance.now();q.advanced=0;q.lastAdvance=q.at;}}
function requestCastFrame(v,q){
 if(q.frame||q.framePending||v.videoWidth<=0||typeof v.requestVideoFrameCallback!=='function')return;
 q.framePending=true;
 v.requestVideoFrameCallback(()=>{
  q.framePending=false;
  if(castPlaybackProof!==q||!currentCast(v,q.id)||v.error||v.readyState<2||v.videoWidth<=0)return;
  if(!q.frame){q.frame=true;reportDesktopCast(q.id,'frame');}
 });
}
function decodedCastAudio(v){
 if(v.videoWidth!==0)return false;
 // A missing video frame is not audio evidence. The desktop Chromium engine
 // exposes decoded audio bytes; require an explicitly audio-only source or
 // actual track inventory, not a transient zero videoWidth.
 const url=playing[pi]?.url||'';
 const audioOnly=playing[pi]?.kind==='audio'||/\.(mp3|aac|m4a|wav|oga|opus|flac)(?:$|[?#])/i.test(url)||(v.videoTracks?.length===0&&v.audioTracks?.length>0);
 return audioOnly&&Number.isFinite(v.webkitAudioDecodedByteCount)&&v.webkitAudioDecodedByteCount>0;
}
function beginCastProof(v){
 const id=trackedDesktopCast;if(!currentCast(v,id))return;
 if(castPlaybackProof?.id===id&&castPlaybackProof.video===v){resetCastProgress(v);requestCastFrame(v,castPlaybackProof);return;}
 const now=performance.now(),q={id,video:v,frame:false,framePending:false,playing:false,position:v.currentTime,at:now,lastAdvance:now,advanced:0};
 castPlaybackProof=q;requestCastFrame(v,q);
}
function sampleCastProof(v){
 const q=castPlaybackProof;if(!q||q.video!==v||!currentCast(v,q.id)||q.playing)return;
 if(v.paused||v.seeking||v.ended||v.error||v.readyState<2){resetCastProgress(v);return;}
 requestCastFrame(v,q);
 const now=performance.now(),pos=v.currentTime,elapsed=(now-q.at)/1000,delta=pos-q.position;
 if(!Number.isFinite(pos)||elapsed<=0||elapsed>1.5||delta<0||delta>Math.max(.15,elapsed*Math.max(1,Math.abs(v.playbackRate||1))*2+.1)){
  resetCastProgress(v);return;
 }
 if(delta>.001)q.lastAdvance=now;
 if(now-q.lastAdvance>750)q.advanced=0;else q.advanced+=delta;
 q.at=now;q.position=pos;
 // If frame callbacks are absent, use a decoded-frame counter, not dimensions alone.
 if(v.videoWidth>0&&!q.frame&&typeof v.requestVideoFrameCallback!=='function'&&(v.getVideoPlaybackQuality?.().totalVideoFrames||0)>0){
  q.frame=true;reportDesktopCast(q.id,'frame');
 }
 if(q.advanced>=.75&&(q.frame||decodedCastAudio(v))){
  q.playing=true;reportDesktopCast(q.id,'playing');
 }
}
function bindPrimary(v){
 for(const event of ['play','playing','pause','waiting','ended','emptied','error','seeking'])v.addEventListener(event,()=>{if(v===video){if(event!=='play')syncRadioRhythm(event==='playing');syncRadioControls();}});
 v.addEventListener('playing',()=>{if(v!==video||!dialog.open||v.paused||v.error)return;v.classList.remove('awaiting-frame');beginCastProof(v);setPrimaryStatus(t('Playing'));startSyncWatch();});
 for(const event of ['loadedmetadata','durationchange','seeked','timeupdate'])v.addEventListener(event,()=>{if(v===video)syncRadioControls();});
 v.addEventListener('timeupdate',()=>{if(v===video&&dialog.open)captureMovieProgress();sampleCastProof(v);if(v===video&&dialog.open&&playing[pi]?.media==='podcast'&&Number.isFinite(v.duration)&&v.readyState>=2&&!webResume){if(!v.seeking&&!v.error&&v.seekable.length)savePodcastPosition(playing[pi].id,v.currentTime,v.duration);}});
 v.addEventListener('ended',()=>{if(v!==video)return;captureMovieProgress(true);if(playing[pi]?.media==='podcast')savePodcastPosition(playing[pi].id,0);stopSyncWatch();if(showcaseMode&&dialog.open){setPrimaryStatus(formCopy('Selection ended','Sélection terminée'));updateShowcaseEnd();}});
 v.addEventListener('playing',()=>{if(v===video){$('#showcaseEnd').hidden=true;updateShowcaseCaption();}});
 for(const event of ['seeking','waiting','stalled','emptied','pause'])v.addEventListener(event,()=>resetCastProgress(v));
 v.addEventListener('error',()=>{if(v!==video||!dialog.open||!v.error)return;if(playing[pi]?.id==='cast-session'){castPlaybackProof=null;reportDesktopCast(trackedDesktopCast,'failed');}setPrimaryStatus(t('Stream unavailable or format incompatible with this browser.'));});
 v.addEventListener('waiting',()=>{if(v!==video||!dialog.open||v.error)return;setPrimaryStatus(navigator.onLine===false&&/^https?:/.test(playing[pi]?.url||'')?formCopy('No network. Check your connection.','Aucun réseau. Vérifiez votre connexion.'):t('Buffering…'));});
 v.addEventListener('volumechange',()=>{if(v!==video)return;if(wallSlots.length&&wallActive!==0&&!v.muted)v.muted=true;refreshCommandIcons();syncRadioControls();});
 v.addEventListener('pause',()=>{if(v===video){if(dialog.open)captureMovieProgress(true);stopSyncWatch();}});v.addEventListener('seeked',()=>{if(v===video&&dialog.open)captureMovieProgress(true);});
}
bindPrimary(video);
$('#radioPlay').onclick=()=>{
 const v=video,epoch=primaryEpoch;
 if(v.paused||v.ended){
  v.play().then(()=>{if(v===video&&epoch===primaryEpoch&&dialog.open)syncRadioControls();}).catch(err=>{if(v===video&&epoch===primaryEpoch&&dialog.open){if(err?.name!=='AbortError'&&!v.error&&v.paused)setPrimaryStatus(t('Press Play.'));syncRadioControls();}});
 }else{v.pause();syncRadioRhythm(false);}
 // paused changes synchronously; the media event is queued on the event loop.
 // Update the visible action immediately, then reconcile on media events.
 syncRadioControls();
};
$('#radioMute').onclick=()=>{if(video.muted||video.volume===0){if(video.volume===0)video.volume=.5;video.muted=false;}else video.muted=true;syncRadioControls();refreshCommandIcons();};
$('#radioVolume').oninput=ev=>{video.volume=Number(ev.target.value);if(video.volume>0)video.muted=false;syncRadioControls();refreshCommandIcons();};
$('#radioSeek').oninput=ev=>{if(!ev.target.disabled)video.currentTime=Number(ev.target.value);};
window.addEventListener('offline',()=>{if(dialog.open&&/^https?:/.test(playing[activeWallIndex()]?.url||''))$('#playerStatus').textContent=formCopy('No network. Check your connection.','Aucun réseau. Vérifiez votre connexion.');});
$('#showcaseReplay').onclick=()=>{if(!dialog.open||!showcaseMode||!video.ended)return;$('#showcaseEnd').hidden=true;video.currentTime=0;video.play().catch(()=>{$('#playerStatus').textContent=t('Press Play.');});};
$('#showcaseLeave').onclick=()=>dialog.close();
function releaseSignalAudio(){signalAudioEpoch++;signalAudio=0;if(!signalGraph)return;const old=video,graph=signalGraph;signalGraph=null;try{graph.source.disconnect();graph.context.close().catch(()=>{});}catch{}const fresh=old.cloneNode(false);fresh.removeAttribute('src');fresh.volume=old.volume;fresh.muted=old.muted;fresh.loop=old.loop;old.replaceWith(fresh);video=fresh;bindPrimary(fresh);}
function signalAllowed(){// MediaElementSource must never intercept unverified cross-origin media.
 const src=video.currentSrc||video.src||'';return !wallSlots.length&&video.readyState>=1&&src.startsWith('blob:');
}
function applyPicture(mode){signalPicture=mode;video.style.filter=mode===1?'contrast(1.08) saturate(1.06)':mode===2?'brightness(1.08) contrast(.95)':'';for(const s of wallSlots)s.video.style.filter='';}
async function applyAudio(mode){const ticket=++signalAudioEpoch;if(mode===0&&!signalGraph){signalAudio=0;return true;}if(mode!==0&&!signalAllowed())return false;if(!signalGraph){const AC=window.AudioContext||window.webkitAudioContext;if(!AC)return false;let ctx=null;try{ctx=new AC();await ctx.resume();if(ticket!==signalAudioEpoch||!signalAllowed()){await ctx.close();return false;}if(ctx.state!=='running'){await ctx.close();return false;}const low=ctx.createBiquadFilter(),voice=ctx.createBiquadFilter(),comp=ctx.createDynamicsCompressor(),gain=ctx.createGain();low.type='lowshelf';low.frequency.value=180;voice.type='peaking';voice.frequency.value=1800;voice.Q.value=.85;comp.threshold.value=-20;comp.knee.value=15;comp.ratio.value=3;comp.attack.value=.008;comp.release.value=.15;const source=ctx.createMediaElementSource(video);signalGraph={context:ctx,source,low,voice,comp,gain};}catch{if(ctx)ctx.close().catch(()=>{});return false;}}
 const g=signalGraph;if(!g||ticket!==signalAudioEpoch)return false;g.source.disconnect();for(const node of [g.low,g.voice,g.comp,g.gain])node.disconnect();if(mode===0){g.source.connect(g.context.destination);}else if(mode===1){g.low.gain.value=-3;g.voice.gain.value=2.5;g.gain.gain.value=.82;g.source.connect(g.low).connect(g.voice).connect(g.gain).connect(g.context.destination);}else{g.gain.gain.value=.85;g.source.connect(g.comp).connect(g.gain).connect(g.context.destination);}signalAudio=mode;return true;}
function stopSyncWatch(){if(syncTimer!==null)clearInterval(syncTimer);syncTimer=null;if(syncFrame!==null)video.cancelVideoFrameCallback?.(syncFrame);syncFrame=null;}
let syncRecovered=false;
function startSyncWatch(){if(!signalPicture&&!signalAudio)return;if(syncTimer!==null||syncRecovered||wallSlots.length||!video.requestVideoFrameCallback||!video.videoWidth)return;const v=video;let lastFrame=performance.now(),lastMedia=v.currentTime,advancing=0,frameWindow=performance.now(),frameStats=v.getVideoPlaybackQuality?.();const frame=()=>{if(v!==video||syncTimer===null)return;lastFrame=performance.now();syncFrame=v.requestVideoFrameCallback(frame);};syncFrame=v.requestVideoFrameCallback(frame);syncTimer=setInterval(()=>{if(v!==video||!dialog.open||wallSlots.length){stopSyncWatch();return;}const now=performance.now(),delta=v.currentTime-lastMedia;lastMedia=v.currentTime;if(document.hidden||v.paused||v.seeking||v.readyState<3||!v.videoWidth){advancing=0;lastFrame=now;return;}advancing=delta>.2?advancing+delta:0;if(now-frameWindow>=5000){const q=v.getVideoPlaybackQuality?.();if(signalPicture&&q&&frameStats){const total=q.totalVideoFrames-frameStats.totalVideoFrames,dropped=q.droppedVideoFrames-frameStats.droppedVideoFrames;if(total>=40&&dropped/total>.2){applyPicture(0);$('#playerStatus').textContent=t('Picture enhancement disabled to protect playback');}}frameWindow=now;frameStats=q;}if(now-lastFrame>5500&&advancing>3&&!syncRecovered){const pos=v.currentTime;let seekable=false;for(let i=0;i<v.seekable.length;i++)if(pos>=v.seekable.start(i)&&pos<v.seekable.end(i))seekable=true;if(seekable){syncRecovered=true;stopSyncWatch();try{v.currentTime=pos;}catch{}$('#playerStatus').textContent=t('Playback resynchronized');}}},1000);}
function openEnhancement(){if(!dialog.open)return;const d=ensureDialog('enhancementDialog');if(d.open)return;const origin=document.activeElement;d.setAttribute('aria-labelledby','enhanceTitle');d.innerHTML='<header class="drawer-heading"><h2 id="enhanceTitle">'+e(t('Signal enhancement'))+'</h2><button type="button" id="enhanceClose" class="iconbtn" aria-label="'+e(t('Close'))+'">×</button></header><p class="signal-note">'+e(t('Optional processing · original by default'))+'</p><fieldset><legend>'+e(t('Picture processing'))+'</legend><div id="pictureProfiles"></div></fieldset><fieldset><legend>'+e(t('Audio processing'))+'</legend><div id="audioProfiles"></div></fieldset><p id="enhanceStatus" role="status" class="signal-note"></p><button type="button" id="resyncBtn" class="secondary">'+e(t('Resynchronize playback'))+'</button>';const status=d.querySelector('#enhanceStatus');const draw=()=>{for(const [id,labels,selected,fn] of [['pictureProfiles',['Original','Cinema','Dark scenes'],signalPicture,i=>{if(wallSlots.length&&i){status.textContent=t('Single view required');return;}applyPicture(i);if(i)startSyncWatch();draw();}],['audioProfiles',['Original','Voice clarity','Night audio'],signalAudio,async i=>{try{if(!await applyAudio(i))status.textContent=t('Audio processing unavailable for this source');else{status.textContent='';if(i)startSyncWatch();}}catch{status.textContent=t('Audio processing unavailable for this source');}if(d.open)draw();}]]){const row=d.querySelector('#'+id);row.replaceChildren();labels.forEach((label,i)=>{const b=document.createElement('button');b.type='button';b.className='secondary';b.textContent=t(label);b.setAttribute('aria-pressed',String(selected===i));b.onclick=()=>fn(i);row.append(b);});}};draw();d.querySelector('#resyncBtn').onclick=()=>{const v=wallActive?wallSlots[wallActive-1]?.video:video;if(!v)return;const pos=v.currentTime;for(let i=0;i<v.seekable.length;i++)if(pos>=v.seekable.start(i)&&pos<v.seekable.end(i)){try{v.currentTime=pos;status.textContent=t('Playback resynchronized');return;}catch{}}status.textContent=t('Resynchronization unavailable');};d.showModal();d.addEventListener('close',()=>{if(origin?.isConnected)origin.focus({preventScroll:true});},{once:true});d.querySelector('#enhanceClose').onclick=()=>d.close();d.querySelector('#enhanceClose').focus();}
$('#enhanceBtn').onclick=openEnhancement;
function signalValues(){const v=wallActive?wallSlots[wallActive-1]?.video:video;if(!v)return [];let ahead=0;for(let i=0;i<v.buffered.length;i++)if(v.buffered.start(i)<=v.currentTime&&v.buffered.end(i)>=v.currentTime){ahead=v.buffered.end(i)-v.currentTime;break;}const quality=v.getVideoPlaybackQuality?.();const engine=wallActive?wallSlots[wallActive-1]?.hls:hls;const level=engine?.levels?.[engine.currentLevel];return [[t('Resolution'),v.videoWidth&&v.videoHeight?v.videoWidth+' × '+v.videoHeight:'—'],[t('Buffered ahead'),ahead.toFixed(1)+' s'],[t('Declared video bitrate'),level?.bitrate>0?(level.bitrate/1000000).toFixed(2)+' Mbit/s':'—'],[t('Dropped frames'),quality?String(quality.droppedVideoFrames)+' / '+quality.totalVideoFrames:'—'],[t('Playback state'),v.error?t('Stream unavailable'):v.paused?t('Paused'):v.readyState<3?t('Buffering…'):t('Playing')]];}
function openSignal(){if(!dialog.open)return;const d=ensureDialog('signalDialog');if(d.open)return;const origin=document.activeElement;d.setAttribute('aria-labelledby','signalTitle');d.innerHTML='<header class="drawer-heading"><h2 id="signalTitle">'+e(t('Stream diagnostics'))+'</h2><button type="button" id="signalClose" class="iconbtn" aria-label="'+e(t('Close'))+'">×</button></header><p class="signal-note">'+e(t('Local measurements · no data is sent'))+'</p><dl class="signal-metrics"></dl>';const draw=()=>{const list=d.querySelector('.signal-metrics');list.replaceChildren();for(const [name,value] of signalValues()){const cell=document.createElement('div'),dt=document.createElement('dt'),dd=document.createElement('dd');dt.textContent=name;dd.textContent=value;cell.append(dt,dd);list.append(cell);}};draw();d.showModal();const timer=setInterval(()=>{if(d.open&&dialog.open)draw();else{clearInterval(timer);if(d.open)d.close();}},1000);d.addEventListener('close',()=>{clearInterval(timer);if(origin?.isConnected&&dialog.open)origin.focus({preventScroll:true});},{once:true});d.querySelector('#signalClose').onclick=()=>d.close();d.querySelector('#signalClose').focus();}
$('#signalBtn').onclick=openSignal;
$('#retry').onclick = () => {if(wallActive){const s=wallSlots[wallActive-1];loadWallSlot(s,s.index);syncWallHeader();}else{const c=playing[pi];const vod=c&&(['movie','series'].includes(c.media)||/\.(mp4|webm|mkv|mov|m4v)(?:$|[?#])/i.test(c.url)||c.id==='local');const at=vod&&Number.isFinite(video.duration)?video.currentTime:null;tune(at);}};
$('#mute').onclick = () => {const v=wallSlots.length?([video,...wallSlots.map(s=>s.video)][wallActive]||video):video;if(v.volume===0){v.volume=.5;if(wallSlots.length){wallMuted=false;applyWallAudio();}else v.muted=false;}else if(wallSlots.length){wallMuted=!wallMuted;applyWallAudio();}else video.muted=!video.muted;refreshCommandIcons();syncRadioControls();};
function closeWebPlayer(){if(dialog.open)chime('close');reportDesktopCast(trackedDesktopCast,'cancelled');trackedDesktopCast=null;leavePlayerFullscreen();resetWall();applyPicture(0);stop();dialog.close();if(playing[pi]?.id==='cast-session'){playing=[];pi=0;}if(desktopPairActive)publishRemoteLibrary();}
$('#closePlayer').onclick = closeWebPlayer;
$('#next').onclick = () => zap(1);
$('#prev').onclick = () => zap(-1);
$('#playerAbout').innerHTML = aioSignature();$('#playerAbout').setAttribute('aria-label',t('About Zapnoria')+' — AIO');$('#playerAbout').title='AIO';
$('#playerAbout').onclick = openAbout;
let playerFullscreen=false,ownsFullscreen=false,fullscreenEpoch=0;
function syncFullscreen(){dialog.classList.toggle('player-expanded',playerFullscreen);const b=$('#full'),label=t(playerFullscreen?'Exit full screen':'Full screen');b.setAttribute('aria-pressed',String(playerFullscreen));b.setAttribute('aria-label',label);b.title=label;dialog.dataset.fullscreenMode=playerFullscreen?(ownsFullscreen?'native':'viewport'):'none';refreshCommandIcons();}
function leavePlayerFullscreen(){fullscreenEpoch++;playerFullscreen=false;const owned=ownsFullscreen;ownsFullscreen=false;syncFullscreen();if(owned&&document.fullscreenElement)document.exitFullscreen?.().catch(()=>{});}
$('#full').onclick=async()=>{
 if(playerFullscreen){leavePlayerFullscreen();return;}
 if(!dialog.open)return;
 const epoch=++fullscreenEpoch;playerFullscreen=true;syncFullscreen();
 // The root, rather than the dialog or an individual video, preserves MultiView
 // and the modal top layer. The viewport fallback is immediate and functional.
 if(document.fullscreenElement)return;
 try{
  if(document.fullscreenEnabled&&document.documentElement.requestFullscreen){
   await document.documentElement.requestFullscreen();
   if(epoch!==fullscreenEpoch||!playerFullscreen||!dialog.open){if(!playerFullscreen&&document.fullscreenElement===document.documentElement)await document.exitFullscreen?.();return;}
   ownsFullscreen=document.fullscreenElement===document.documentElement;syncFullscreen();
  }
 }catch{/* Embedded browsers may deny fullscreen; retain immersive viewport mode. */}
};
document.addEventListener('fullscreenchange',()=>{if(ownsFullscreen&&!document.fullscreenElement){ownsFullscreen=false;playerFullscreen=false;fullscreenEpoch++;syncFullscreen();}});
dialog.addEventListener('cancel',ev=>{if(playerFullscreen){ev.preventDefault();leavePlayerFullscreen();}});

dialog.addEventListener('close', () => { if(dialog.open)return;dismissDemoWallLimit();captureMovieProgress(true);flushMovieMarks();flushPodcastMarks();leavePlayerFullscreen();resetWall();if(hls||tsPlayer||dashPlayer||video.hasAttribute('src')||!video.paused)stop(); if(localVideoUrl){URL.revokeObjectURL(localVideoUrl);localVideoUrl=null;playing=[];pi=-1;} render(); if (activeBefore?.dataset.id)
    Array.from(app.querySelectorAll('[data-action=play]')).find(x => x.dataset.id === activeBefore.dataset.id)?.focus(); });
function edit(id) { const c = channel(id); if (!c)
    return; const d = $('#editDialog'); d.innerHTML = `${t("<h2>Edit channel</h2><form id=\"editForm\"><label for=\"editName\">Name</label><input id=\"editName\" required maxlength=\"250\" value=\"")}${e(c.name)}${t("\"><label for=\"editGroup\">Category</label><input id=\"editGroup\" required maxlength=\"250\" value=\"")}${e(c.group)}${t("\"><div class=\"actions\"><button class=\"primary\" type=\"submit\">Save</button><button type=\"button\" class=\"secondary\" id=\"cancelEdit\">Cancel</button></div></form>")}`; d.showModal(); $('#cancelEdit').onclick = () => d.close(); $('#editForm').onsubmit = ev => { ev.preventDefault(); c.name = $('#editName').value.trim() || c.name; c.group = $('#editGroup').value.trim() || c.group; persist(); d.close(); render(); toast(t("Channel updated")); }; }
app.addEventListener('click', ev => { const b = ev.target.closest('[data-action]'); if (!b)
    return; const a = b.dataset.action, id = b.dataset.id, g = b.dataset.group; if (!['sound','introSound','choiceAll','choiceNone','choiceSave','play','podcastReplay'].includes(a)&&!navs.some(x=>x[0]===a))
    chime('tap'); if (navs.some(x => x[0] === a))
    return nav(a); switch (a) {
    case 'clearLibraryFilters':query='';group='';offset=0;render();$('#searchInput')?.focus();break;
    case 'more':openMoreNavigation();break;
    case 'settingsTab':
        settingsTab=b.dataset.tab;activateSettingsTab();if(tvMode)b.scrollIntoView({block:'nearest',inline:'nearest'});break;
    case 'pinSet':pinPrompt('set');break;
    case 'pinDisable':pinPrompt('disable');break;
    case 'pinLock':pinUnlocked=false;nav(tvMode?'live':'home');break;
    case 'localConnect':openLocalConnect();break;
    case 'remotePair':if(desktop?.pairRemote)openDesktopPair();else native?.remotePairing?.();break;
    case 'nativeMedia':native?.openMedia?.();break;
    case 'movieRestart':if(movieEligible(channel(id))){forgetMovie(id);startPlayer(id,true);}break;
    case 'movieForget':if(!demoMode){forgetMovie(id);render();}break;
    case 'movieResumeToggle':if(demoMode)break;prefs.resumeMovies=prefs.resumeMovies===false;if(!prefs.resumeMovies){movieSession=null;clearMovieMarks();}savePrefs();render();break;
    case 'movieResumeClear':if(!demoMode){clearMovieMarks();render();}break;
    case 'podcastReplay':savePodcastPosition(id,0);startPlayer(id,true);break;
    case 'podcastRemove':removePodcast(id);break;
    case 'podcastFeedOpen':{const row=cfg.podcastFeeds?.[Number(b.dataset.index)];if(row)task(()=>browsePodcastFeed(row.url));break;}
    case 'podcastFeedRemove':removePodcastSource('podcastFeeds',Number(b.dataset.index));break;
    case 'podcastReferenceRemove':removePodcastSource('podcastReferences',Number(b.dataset.index));break;
    case 'podcastDraftCancel':podcastDraft=null;render();break;
    case 'podcastClearSearch':podcastQuery='';$('#podcastSearch').value='';filterPodcastLibrary();$('#podcastSearch').focus();break;
    case 'about':
        openAbout();
        break;
    case 'language':
        ZI18n.setLanguage(b.dataset.lang);
        navs = makeNavs();
        if (demoMode) {
            const previousShowcase = showcaseMode, previousPage = page, previousFavorites = [...cfg.favorites], previousRecent = [...cfg.recent];
            exitDemo(false);
            if (previousShowcase) startShowcase(); else startDemo();
            cfg.favorites = previousFavorites;
            cfg.recent = previousRecent;
            nav(previousPage);
        }
        else
            render();
        $('#app [data-action=language][data-lang="' + ZI18n.language() + '"]')?.focus();
        break;
    case 'vaultSave':
        task(() => saveVault(false));
        break;
    case 'vaultExport':
        task(() => saveVault(true));
        break;
    case 'vaultUnlock':
        task(() => unlockVault());
        break;
    case 'vaultDelete':
        if (confirm(t("Delete the encrypted vault stored on this device?"))) {
            try {
                localStorage.removeItem('zapnoria-vault');
            }
            catch { }
            render();
            toast(t("Vault deleted"));
        }
        break;
    case 'choiceAll':case 'choiceNone':case 'choiceSave':
        applyChoiceSetup(a==='choiceAll'?'all':a==='choiceNone'?'none':'save');break;
    case 'sound':
        prefs.sound = !prefs.sound;
        if(!prefs.sound)stopUiTones();
        savePrefs();
        if (prefs.sound)
            chime('play');
        render();
        break;
    case 'introSound':
        prefs.introSound=!prefs.introSound;if(!prefs.introSound)stopUiTones();savePrefs();if(prefs.introSound){startupCuePlayed=false;chime('brand');}render();break;
    case 'theme':
        if(!['aurora','light','mist'].includes(b.dataset.theme))break;
        prefs.theme = b.dataset.theme;
        savePrefs();
        render();
        break;
    case 'layout':
        prefs.layout = prefs.layout === 'grid' ? 'list' : 'grid';
        savePrefs();
        render();
        break;
    case 'sort':
        prefs.sort = prefs.sort === 'az' ? 'provider' : 'az';
        savePrefs();
        render();
        break;
    case 'showcase':
        startShowcase();
        break;
    case 'publicHls':
        startShowcase(true);
        break;
    case 'demo':
        startDemo();
        break;
    case 'exitDemo':
        exitDemo();
        break;
    case 'group': {const sample=visible().find(c=>c.group===g);return nav(sample?.media==='podcast'?'podcasts':sample?.media==='movie'||sample?.media==='series'?'movies':sample&&isRadio(sample)?'radio':'live',g);}
    case 'filter':
        group = g;
        offset = 0;
        render();
        Array.from(app.querySelectorAll('[data-action=filter]')).find(x => x.dataset.group === g)?.focus();
        break;
    case 'play':
        startPlayer(id);
        break;
    case 'favorite':
        cfg.favorites = cfg.favorites.includes(id) ? cfg.favorites.filter(x => x !== id) : [...cfg.favorites, id];
        persist();
        render();
        Array.from(app.querySelectorAll('[data-action=favorite]')).find(x => x.dataset.id === id)?.focus();
        break;
    case 'pageNext':
        offset += tvMode?24:48;
        render();
        break;
    case 'pagePrev':
        offset -= tvMode?24:48;
        render();
        break;
    case 'guideNext':
        offset += 80;
        render();
        break;
    case 'guidePrev':
        offset = Math.max(0, offset - 80);
        render();
        break;
    case 'pasteM3u':
        task(() => addM3u($('#m3uText').value, t("Pasted playlist"), '', '', $('#sourceRemember')?.checked || false,'m3u',$('#sourceMediaKind')?.value||'auto'));
        break;
    case 'refreshSource': {
        if (demoMode)
            break;
        const s = cfg.sources.find(x => x.id === id);
        if (s)
            task(async () => { if (xtreamSessions.has(id))
                return connectXtream(xtreamSessions.get(id), id); const auth = basicAuth.get(id); if (s.type === 'basic' && !auth)
                throw Error(t("Reconnect this Basic source.")); return addM3u(await fetchText(s.url, auth || ''), s.name, s.url, id, rememberedM3u.has(id)||!privateSources.has(id), s.type, s.mediaKind||'auto'); });
        break;
    }
    case 'removeSource':
        if (demoMode) {
            toast(t("Exit the demo to manage sources"));
            break;
        }
        if (confirm(t("Delete this source and its channels?"))) {
            privateSources.delete(id);rememberedM3u.delete(id);
            xtreamSessions.delete(id);
            basicAuth.delete(id);
            cfg.sources = cfg.sources.filter(s => s.id !== id);
            cfg.channels = cfg.channels.filter(c => c.source !== id);
            cfg = C.cleanConfig(cfg);
            persist();
            render();
        }
        break;
    case 'configureGuide':
        nav('settings');if(page==='settings'){settingsTab='guide';activateSettingsTab();}break;
    case 'demoGuideDownload':
        downloadShowcaseGuide();
        break;
    case 'epgRefresh':
        if(showcaseMode){refreshShowcaseGuide();render();break;}
        if (demoMode) {
            toast(t("Fictional demonstration programs"));
            break;
        }
        if (cfg.epgUrl)
            task(async () => loadGuide(cfg.epgUrl));
        else
            nav('settings');
        break;
    case 'export':
        download();
        break;
    case 'copy': {
        if (demoMode || !confirm(t("Copy remembered sources, potentially including credentials?")))
            break;
        const txt = JSON.stringify(publicConfig());
        if (native?.copyText) {
            native.copyText(txt);
            toast(t("Configuration copied"));
        }
        else if (navigator.clipboard)
            navigator.clipboard.writeText(txt).then(() => toast(t("Configuration copied"))).catch(() => toast(t("Copy denied. Use Export JSON.")));
        else
            toast(t("Clipboard unavailable. Use Export JSON."));
        break;
    }
    case 'restore':
        task(() => restore($('#configText').value));
        break;
    case 'edit':
        edit(id);
        break;
    case 'hide':
        cfg.hidden = cfg.hidden.includes(id) ? cfg.hidden.filter(x => x !== id) : [...cfg.hidden, id];
        persist();
        render();
        break;
} });
app.addEventListener('submit', ev => { ev.preventDefault(); if(ev.target.id==='podcastFeedForm'){const url=$('#podcastFeedUrl').value;task(()=>browsePodcastFeed(url));return;}if(ev.target.id==='podcastSelectForm'){const ids=[...new FormData(ev.target).getAll('episode')].map(Number);task(()=>savePodcastSelection(ids));return;}if(ev.target.id==='podcastReferenceForm'){const name=$('#podcastReferenceName').value,url=$('#podcastReferenceUrl').value;task(()=>addPodcastReference(name,url));return;}if(ev.target.id==='podcastForm'){const name=$('#podcastName').value,raw=$('#podcastUrl').value;task(()=>addPodcast(name,raw));return;} if (ev.target.id === 'sourceForm') {
    const name = $('#sourceName').value, url = $('#sourceUrl').value, remember = $('#sourceRemember').checked, mediaKind=$('#sourceMediaKind')?.value||'auto';
    task(async () => { checkTransport(url); addM3u(await fetchText(url), name, url, '', remember,'m3u',mediaKind); });
} if(ev.target.id==='directSourceForm'){const name=$('#directName').value, raw=$('#directUrl').value, kind=$('#directMediaKind').value,remember=$('#directRemember').checked;task(()=>{const url=mediaAddress(raw);const safe=name.trim().replace(/[\r\n,]/g,' ').slice(0,80)||t('Media');addM3u('#EXTM3U\n#EXTINF:-1,'+safe+'\n'+url,safe,'','',remember,'m3u',kind);});}if(ev.target.id==='mediaAddressForm'){const raw=$('#mediaAddress').value;task(()=>playMediaAddress(raw));}if (ev.target.id === 'xtreamForm') {
    const info = { server: $('#xcServer').value.trim(), user: $('#xcUser').value, password: $('#xcPass').value, output: $('#xcOutput').value, name: $('#xcName').value.trim() || t("IPTV subscription"), movies: $('#xcMovies').checked };
    task(() => connectXtream(info));
} if (ev.target.id === 'basicForm') {
    const url = $('#basicUrl').value, user = $('#basicUser').value, pw = $('#basicPass').value;
    task(async () => { checkTransport(url); if (user.includes(':'))
        throw Error(t("Invalid Basic username")); const auth = 'Basic ' + btoa(String.fromCharCode(...new TextEncoder().encode(user + ':' + pw))); const text = await fetchText(url, auth); const id = C.hash(url + '|basic|' + user); addM3u(text, t("HTTP Basic source"), url, id, false, 'basic'); basicAuth.set(id, auth);persist(); });
} if (ev.target.id === 'epgForm') {
    const url = $('#epgUrl').value;
    if (demoMode) exitDemo(false);
    task(async () => { await loadGuide(url); cfg.epgUrl = C.allowed(url, undefined, ['http:', 'https:']); privateEpg = C.hasCredentials(url); persist(); render(); });
} if (ev.target.id === 'configUrlForm') {
    const url = $('#configUrl').value;
    task(async () => restore(await fetchText(url)));
} });
app.addEventListener('input', ev => { if(ev.target.id==='podcastSearch'){podcastQuery=ev.target.value;filterPodcastLibrary();return;} if (ev.target.id === 'searchInput') {
    query = ev.target.value;
    offset = 0;
    $('#results').outerHTML = results();
} if (ev.target.id === 'manageSearch')
    $('#manageResults').innerHTML = manageRows(ev.target.value); });
app.addEventListener('change', ev => { if(ev.target.id==='rememberPrivate'){rememberPrivate=ev.target.checked;if(!persist()){rememberPrivate=!rememberPrivate;ev.target.checked=rememberPrivate;}return;} if (ev.target.id === 'swissPreset' && ev.target.value !== '') { const item=ZSources.ch[Number(ev.target.value)]; if(item){$('#sourceName').value=item[0];$('#sourceUrl').value=item[1];if($('#sourceMediaKind'))$('#sourceMediaKind').value='auto';$('#presetInfo').textContent=item[2];} return; } if(ev.target.id==='radioPreset'&&ev.target.value){$('#sourceName').value=t('Swiss radio');$('#sourceUrl').value=ev.target.value;$('#sourceMediaKind').value='radio';return;}if (ev.target.id === 'guidePreset' && ev.target.value) { $('#epgUrl').value=ZSources.url(ev.target.value); $('#guideHint').textContent='Selected — click Load guide to download.'; return; } const f = ev.target.files?.[0]; if (!f)
    return; if (ev.target.id === 'localVideoFile') { openLocalVideo(f); return; } if (ev.target.id === 'epgFile') { task(async()=>{if(demoMode)exitDemo(false); await loadGuideFile(f);}); return; } task(async () => { if (f.size > (ev.target.id === 'vaultFile' ? 22 : 15) * 1024 * 1024)
    throw Error(t("File exceeds 15 MB")); const txt = await f.text(); if (ev.target.id === 'm3uFile')
    addM3u(txt, f.name, '', '', $('#sourceRemember')?.checked || false,'m3u',$('#sourceMediaKind')?.value||'auto'); if (ev.target.id === 'epgFile') {
    if (demoMode)
        exitDemo(false);
    parseEpg(txt);
} ; if (ev.target.id === 'configFile')
    restore(txt); if (ev.target.id === 'vaultFile') {
    const pass = $('#vaultPass').value;
    await restoreVault(await C.openVault(JSON.parse(txt), pass));
} }); });
// Spatial focus for TV remotes, gamepads exposed as keyboard, and keyboards.
function moveFocus(key) { const root = $('#localConnectDialog')?.open&&!dialog.open ? $('#localConnectDialog') : $('#browserAddDialog')?.open ? $('#browserAddDialog') : $('#desktopPairDialog')?.open ? $('#desktopPairDialog') : $('#castConfirmDialog')?.open ? $('#castConfirmDialog') : $('#enhancementDialog')?.open ? $('#enhancementDialog') : $('#signalDialog')?.open ? $('#signalDialog') : $('#moreNavigation')?.open ? $('#moreNavigation') : $('#webChannelsDialog')?.open ? $('#webChannelsDialog') : $('#pinDialog')?.open ? $('#pinDialog') : $('#tvPicker')?.open ? $('#tvPicker') : $('#aboutDialog').open ? $('#aboutDialog') : dialog.open ? dialog : $('#editDialog').open ? $('#editDialog') : app; const els = Array.from(root.querySelectorAll('button:not([disabled]),input:not([disabled]),textarea,select,a[href]')).filter(x => x.getClientRects().length && x.tabIndex >= 0 && !x.closest('[hidden],[inert]') && getComputedStyle(x).visibility === 'visible'); const cur = document.activeElement;
    // In settings, a vertical form is traversed in reading order rather than jumping columns.
    if(tvMode && page==='settings' && root===app && ['ArrowUp','ArrowDown'].includes(key)){
        // Explicit field-to-action navigation for the M3U editor, independent of panel geometry.
        const pair=key==='ArrowDown'&&cur?.id==='m3uText'?'[data-action="pasteM3u"]':key==='ArrowUp'&&cur?.dataset?.action==='pasteM3u'?'#m3uText':key==='ArrowDown'&&cur?.id==='sourceRemember'?'#sourceForm button[type="submit"]':null;
        const target=pair&&root.querySelector(pair);
        if(target&&els.includes(target)){target.focus({preventScroll:true});target.scrollIntoView({block:'nearest',inline:'nearest'});return;}

        const scope=cur?.closest('form')||cur?.closest('.panel');
        const local=scope?els.filter(x=>scope.contains(x)):[];
        const i=local.indexOf(cur), step=key==='ArrowDown'?1:-1;
        const next=i>=0?local[i+step]:null;
        if(next){next.focus({preventScroll:true});next.scrollIntoView({block:'nearest',inline:'nearest'});return;}
        const panel=cur?.closest('.panel'), inside=panel?els.filter(x=>panel.contains(x)):[];
        const j=inside.indexOf(cur), nextPanel=j>=0?inside[j+step]:null;
        if(nextPanel){nextPanel.focus({preventScroll:true});nextPanel.scrollIntoView({block:'nearest',inline:'nearest'});return;}
    }
    if (!els.includes(cur)) {
    els[0]?.focus();
    return;
} const r = cur.getBoundingClientRect(), cx = r.left + r.width / 2, cy = r.top + r.height / 2; let best, score = Infinity; for (const x of els) {
    if (x === cur)
        continue;
    const b = x.getBoundingClientRect(), dx = b.left + b.width / 2 - cx, dy = b.top + b.height / 2 - cy;
    const main = key === 'ArrowLeft' ? -dx : key === 'ArrowRight' ? dx : key === 'ArrowUp' ? -dy : dy, side = Math.abs(key === 'ArrowLeft' || key === 'ArrowRight' ? dy : dx);
    if (main <= 5)
        continue;
    const s = main + side * 3 + side * side / (main + 1);
    if (s < score) {
        score = s;
        best = x;
    }
} if (best) {
    best.focus({ preventScroll: true });
    best.scrollIntoView({ block: 'nearest', inline: 'nearest', behavior: 'instant' });
} }
window.zapBack = () => { if($('#browserAddDialog')?.open)$('#browserAddDialog').close();else if($('#desktopPairDialog')?.open)$('#desktopPairDialog').close();else if($('#castConfirmDialog')?.open)$('#castConfirmDialog').close();else if($('#enhancementDialog')?.open)$('#enhancementDialog').close();else if($('#signalDialog')?.open)$('#signalDialog').close();else if($('#moreNavigation')?.open)$('#moreNavigation').close();else if($('#webChannelsDialog')?.open)$('#webChannelsDialog').close();else if($('#pinDialog')?.open)$('#pinDialog').close();else if($('#tvPicker')?.open)$('#tvPicker').close();else if ($('#aboutDialog').open) $('#aboutDialog').close();
else if (dialog.open){if(playerFullscreen)leavePlayerFullscreen();else closeWebPlayer();}
else if ($('#editDialog').open)
    $('#editDialog').close();
else if (page !== (tvMode?'live':'home'))
    nav(tvMode?'live':'home');
else
    return false; return true; };
document.addEventListener('keydown', ev => { if(tvMode&&['Enter',' ','Select'].includes(ev.key)&&document.activeElement?.tagName==='SELECT'){ev.preventDefault();openTvPicker(document.activeElement);return;}if (ev.key === 'Escape' || ev.key === 'BrowserBack' || ev.key === 'GoBack') {
    if (window.zapBack())
        ev.preventDefault();
    return;
} if (!$('#enhancementDialog')?.open && !$('#signalDialog')?.open && !$('#aboutDialog').open && !$('#webChannelsDialog')?.open && dialog.open && ['PageUp', 'PageDown', 'ChannelUp', 'ChannelDown'].includes(ev.key)) {
    ev.preventDefault();
    zap(['PageUp', 'ChannelUp'].includes(ev.key) ? -1 : 1);
    return;
} if(!ev.key.startsWith('Arrow'))return;if(tvMode&&pickerDirection(ev.key)){ev.preventDefault();return;}const tag=document.activeElement?.tagName;const textField=/INPUT|TEXTAREA/.test(tag||'');if(tag==='VIDEO'||(!tvMode&&/INPUT|TEXTAREA|SELECT/.test(tag||''))||(tvMode&&textField&&['ArrowLeft','ArrowRight'].includes(ev.key)&&document.activeElement?.type!=='checkbox'))return;ev.preventDefault();moveFocus(ev.key); });
// artworkState is the only image error handler; preserve the fallback and its geometry.
desktop?.onCommand?.(command => { if (['home', 'settings', 'search'].includes(command)) { if (dialog.open) closeWebPlayer(); nav(command); } });
performance.mark?.('zapnoria:render-start');
render();
const webBrandStart=performance.now();
requestAnimationFrame(()=>requestAnimationFrame(()=>{performance.mark?.('zapnoria:ui-ready');performance.measure?.('zapnoria:first-render','zapnoria:render-start','zapnoria:ui-ready');document.documentElement.dataset.ready='true';if(!native)chime('brand');const splash=$('#startup');if(splash){const dismiss=()=>{splash.classList.add('startup-exit');setTimeout(()=>splash.remove(),180);};if(native||matchMedia('(prefers-reduced-motion: reduce)').matches)dismiss();else {const remaining=Math.max(0,740-(performance.now()-webBrandStart));setTimeout(dismiss,remaining);}}native?.uiReady?.();}));
// Do not rewrite an existing encrypted library during the critical first paint.
if(!savedDevice&&!deviceReadFailed){const saveInitial=()=>persist();if(window.requestIdleCallback)requestIdleCallback(saveInitial,{timeout:1500});else setTimeout(saveInitial,50);}
if(tvMode)requestAnimationFrame(()=>($('.main .tile, .main .primary')||$('.navbtn.active'))?.focus());
if (new URLSearchParams(location.search).get('showcase') === '1') startShowcase();
else if (new URLSearchParams(location.search).get('demo') === '1') startDemo();
else if(new URLSearchParams(location.search).get('view')==='podcasts')nav('podcasts');
// Saved guide URLs are never auto-fetched; user refreshes on demand.
function savePrefs() { try {
    localStorage.setItem('zapnoria-prefs', JSON.stringify(prefs));
}
catch { } }
// Original, short synthesized UI cues. No media sampling, external audio or forced playback.
let lastChime=-Infinity,startupCuePlayed=false;const activeUiTones=new Set();
function stopUiTones(){for(const tone of activeUiTones){try{tone.stop();}catch{}}activeUiTones.clear();}
function chime(kind) { const brand=kind==='brand';if(brand?(!prefs.introSound||startupCuePlayed):!prefs.sound)return;try {
    const AC=window.AudioContext||window.webkitAudioContext;
    if(!AC)return;
    if(kind==='nav'&&performance.now()-lastChime<90)return;
    audioCtx ||= new AC();
    const requested=performance.now();const emit=()=>{if((brand?(!prefs.introSound||startupCuePlayed):!prefs.sound)||audioCtx.state!=='running'||performance.now()-requested>450)return;lastChime=performance.now();if(brand)startupCuePlayed=true;
      const notes=brand?[[523.25,0,.40],[783.99,.09,.49],[1046.50,.19,.40]]:kind==='play'?[[587.33,0,.10],[783.99,.055,.13]]:kind==='close'?[[659.25,0,.095],[440,.05,.14]]:kind==='transition'?[[523.25,0,.065],[659.25,.035,.075]]:kind==='nav'?[[523.25,0,.065]]:[[392,0,.085]];
      const now=audioCtx.currentTime;
      for(const [hz,delay,duration] of notes){const o=audioCtx.createOscillator(),g=audioCtx.createGain(),at=now+delay;o.type='sine';o.frequency.value=hz;g.gain.setValueAtTime(.0001,at);g.gain.exponentialRampToValueAtTime(brand?.021:.018,at+(brand?.022:.009));g.gain.exponentialRampToValueAtTime(.0001,at+duration);o.connect(g).connect(audioCtx.destination);activeUiTones.add(o);o.onended=()=>{activeUiTones.delete(o);o.disconnect();g.disconnect();};o.start(at);o.stop(at+duration+.01);}
    };
    if(audioCtx.state==='running')emit();else if(navigator.userActivation?.isActive)audioCtx.resume().then(emit).catch(()=>{});
} catch {} }
function checkTransport(url) { if (!C.allowed(url, undefined, ['http:', 'https:']))
    throw Error(t("Invalid HTTP(S) URL")); if (/^http:/i.test(url) && !confirm(t("This server uses unencrypted HTTP. Your credentials may be exposed on the network. Continue?")))
    throw Error(t("Connection canceled")); }
function authPanel() { return `<div class="panel authpanel"><small class="eyebrow">CONNECT / 01</small><h2>${I('globe')}${t(" IPTV subscription</h2><p>Credentials from your provider (Xtream compatible). No Zapnoria registration.</p><form id=\"xtreamForm\" autocomplete=\"off\"><label for=\"xcName\">Connection name</label><input id=\"xcName\" placeholder=\"My subscription\"><label for=\"xcServer\">Server and port</label><input id=\"xcServer\" type=\"url\" required placeholder=\"https://server.example:443\"><label for=\"xcUser\">Username</label><input id=\"xcUser\" required autocomplete=\"off\" placeholder=\"Your username\"><label for=\"xcPass\">Password</label><input id=\"xcPass\" type=\"password\" autocomplete=\"off\" required placeholder=\"••••••••\"><label for=\"xcOutput\">Live format</label><select id=\"xcOutput\"><option value=\"m3u8\">HLS · M3U8</option><option value=\"ts\">MPEG-TS · Android</option></select><label class=\"checkline\"><input type=\"checkbox\" id=\"xcMovies\" checked> Also import movies if available</label><p class=\"privacyline\">Private session: credentials and channels are not exported in plain text and are cleared on restart.</p><button class=\"primary\" type=\"submit\">")}${I('arrow')}${t(" Connect my subscription</button></form></div><div class=\"panel\"><small>CONNECT / 02</small><h2>")}${I('globe')}${t(" Playlist HTTP Basic</h2><p>For a playlist protected by an Authorization header. Playback of streams that also require this header is not supported yet.</p><form id=\"basicForm\" autocomplete=\"off\"><label for=\"basicUrl\">Playlist URL</label><input id=\"basicUrl\" type=\"password\" autocomplete=\"off\" required placeholder=\"https://…\"><label for=\"basicUser\">Username</label><input id=\"basicUser\" required autocomplete=\"off\"><label for=\"basicPass\">Password</label><input id=\"basicPass\" type=\"password\" required autocomplete=\"off\"><button class=\"primary\" type=\"submit\">Import in private session</button></form></div>")}`; }
function languagePanel() { const langs=[['en','English'],['fr','Français'],['de','Deutsch'],['es','Español'],['pt','Português'],['it','Italiano'],['ar','عربي'],['zh','中文'],['hi','हिन्दी'],['ja','日本語'],['ru','Русский']]; return section(t('LANGUAGE'), t('Interface language'), `<div class="panel"><div class="actions language-grid">${langs.map(([code,label])=>btn(label,'language','','secondary',`data-lang="${code}" aria-pressed="${ZI18n.language()===code}"`)).join('')}</div><p>${e(t('English and French are the primary translations. Other languages currently translate core controls; English fallback applies.'))}</p></div>`); }
function appearancePanel() { return section('DESIGN LAB', t("Personalize your experience"), `<div class="panel"><div class="themegrid">${[['aurora', t('Dark'), '#000000','theme-dark'], ['light', t('Light'), '#FFFFFF','theme-light'], ['mist', t('Mist'), '#E5E5EA','theme-intermediate']].map(([id, n, col, glyph]) => `<button class="themechoice ${prefs.theme === id ? 'selected' : ''}" data-action="theme" data-theme="${id}" aria-pressed="${prefs.theme === id}" style="--swatch:${col}"><span></span>${I(glyph)}${n}</button>`).join('')}</div><div class="actions">${btn(prefs.sound ? t("Disable sound") : t("Enable sound"), 'sound', prefs.sound ? 'volume' : 'muted', 'secondary', 'aria-pressed="'+Boolean(prefs.sound)+'"')}${btn(prefs.introSound?formCopy('Startup sound on','Son de démarrage actif'):formCopy('Startup sound off','Son de démarrage coupé'),'introSound',prefs.introSound?'volume':'muted','secondary','aria-pressed="'+Boolean(prefs.introSound)+'"')}${!demoMode?btn(t(prefs.resumeMovies===false?'Remember film positions: off':'Remember film positions: on'),'movieResumeToggle','play','secondary','aria-pressed="'+String(prefs.resumeMovies!==false)+'"')+btn(t('Clear film positions'),'movieResumeClear','close','secondary'):''}${btn(prefs.layout === 'grid' ? t("List view") : t("Grid view"), 'layout', prefs.layout === 'grid' ? 'list' : 'grid')}${btn(demoMode ? t("Exit demo") : t("Interactive preview"), demoMode ? 'exitDemo' : 'demo', 'play')}${t("</div><p>Animations respect system reduced-motion preferences. Local synthesized sounds, disabled by default.</p></div>")}`); }
async function connectXtream(info, existing = '') {
    if (demoMode)
        exitDemo(false);
    let u;
    try {
        u = C.xtreamUrls(info.server, info.user, info.password, info.output);
    }
    catch {
        throw Error(t("Invalid server address, username or password"));
    }
    ;
    checkTransport(u.base);
    const id = existing || C.hash(u.base + '|' + info.user + '|xtream');
    let channels = [], moviesUnavailable = false, account;
    try {
        account = JSON.parse(await fetchText(u.api));
    }
    catch (err) {
        if (/^HTTP (401|403)$/.test(err.message))
            throw Error(t("Credentials rejected"));
        const text = await fetchText(u.m3u);
        addM3u(text, info.name, u.m3u, id, false, 'xtream');
        xtreamSessions.set(id, info);
        cfg.epgUrl = u.epg;
        privateEpg = true;
        render();
        toast(t("Xtream playlist imported · catalog API unavailable"));
        return;
    }
    if (String(account?.user_info?.auth) !== '1')
        throw Error(t("Credentials rejected by provider"));
    if (account.user_info.status && String(account.user_info.status).toLowerCase() !== 'active')
        throw Error(t("Subscription is not active"));
    const get = async (a) => JSON.parse(await fetchText(u.action(a)));
    try {
        const [rows, groups] = await Promise.all([get('get_live_streams'), get('get_live_categories').catch(() => [])]);
        channels = C.xtreamChannels(rows, groups, u, id, 'live', info.output);
    }
    catch {
        const text = await fetchText(u.m3u);
        addM3u(text, info.name, u.m3u, id, false, 'xtream');
        xtreamSessions.set(id, info);
        cfg.epgUrl = u.epg;
        privateEpg = true;
        render();
        toast(t("Xtream playlist imported · API catalog unavailable"));
        return;
    }
    if (info.movies) {
        try {
            const [rows, groups] = await Promise.all([get('get_vod_streams'), get('get_vod_categories').catch(() => [])]);
            channels.push(...C.xtreamChannels(rows, groups, u, id, 'movie'));
        }
        catch {
            moviesUnavailable = true;
        }
    }
    if (!channels.length)
        throw Error(t("No content available for this subscription"));
    privateSources.add(id);
    xtreamSessions.set(id, info);
    cfg.channels = [...cfg.channels.filter(c => c.source !== id), ...channels].slice(0, 20000);
    cfg.sources = [...cfg.sources.filter(s => s.id !== id), { id, name: info.name, url: u.m3u, type: 'xtream' }];
    cfg.epgUrl = u.epg;
    privateEpg = true;
    cfg = C.cleanConfig(cfg);
    epg = new Map();
    persist();
    render();
    toast(channels.length + t(" items imported") + (moviesUnavailable ? t(" · movie catalog unavailable") : ''));
}
function startDemo() {invalidateNativeMovieSession(); if (demoMode)
    return; realConfig = cfg; realEpg = epg; demoMode = true; cfg = blank(); epg = new Map(); const names = [['AURA ONE', t("General"), t("The evening show")], ['VELOCITY', t("Sports"), t("World champions")], ['NOVA CINÉ', t("Cinema"), t("Beyond the stars")], ['PULSE', t("Music"), 'Live Sessions'], ['WORLD 360', t("News"), t("The world in perspective")], ['TERRA', t("Documentaries"), t("Ocean planet")], ['STUDIO 8', 'Culture', t("Design of tomorrow")], ['LUMEN', t("Entertainment"), t("Night of ideas")], ['MOTION', t("Sports"), 'Arena Live'], ['KIDS ORBIT', t("Kids"), t("Little explorers")], ['SPECTRA', t("Cinema"), 'Horizons'], ['ATLAS', t("Documentaries"), t("Unknown lands")]]; const now = Date.now(); cfg.channels = names.map(([name, group, title], i) => { const id = 'demo' + i; epg.set(id, [{ start: now - 1200000, stop: now + 2400000 + i * 200000, title }, { start: now + 2400000 + i * 200000, stop: now + 6000000, title: t("Next program (demo)") }]); return { id, name, group, tvgId: id, logo: '', source: 'demo', url: 'https://example.invalid/demo/' + i, kind: 'auto', media: i === 10 ? 'movie' : 'live' }; }); cfg.favorites = ['demo0', 'demo2']; nav('home'); toast(t("Interactive preview: fictional channels and programs")); }
function exitDemo(go = true) { if (!demoMode)
    return; demoMode = false; showcaseMode = false; delete document.documentElement.dataset.sample; cfg = realConfig; epg = realEpg; realConfig = null; realEpg = null;
    try { const clean = C.withoutDemoMode(location.href); if (clean !== location.href) history.replaceState(history.state, '', clean); } catch { /* Native or file history may be unavailable. */ }
    if (go) nav('home'); }
function vaultPanel() { let has = false; try {
    has = !!localStorage.getItem('zapnoria-vault');
}
catch { } return section('PRIVACY / VAULT', t("Private vault"), `<div class="panel vaultpanel"><h2>${I('layers')}${t(" Your credentials, under lock</h2><p>Save private subscriptions and transfer them to another installation using an AES-GCM encrypted vault. The passphrase is never stored. Backups are manual.</p><label for=\"vaultPass\">Passphrase (at least 12 characters)</label><input id=\"vaultPass\" type=\"password\" autocomplete=\"off\" placeholder=\"Your passphrase\">")}${e(formCopy('Your lists, favorites, subscriptions and appearance settings can travel with you in an encrypted recovery file. Private sources remain protected.','Vos listes, favoris, abonnements et réglages d’apparence vous suivent dans un fichier de récupération chiffré. Les sources privées restent protégées.'))}<div class="actions">${btn(t("Save vault"), 'vaultSave', 'star', 'primary')}${btn(t("Export encrypted"), 'vaultExport', 'download')}${has ? btn(t("Unlock"), 'vaultUnlock', 'play') : ''}${has ? btn(t("Delete vault"), 'vaultDelete', '', 'danger') : ''}${t("</div><label for=\"vaultFile\">Restore an encrypted vault (JSON file)</label><input id=\"vaultFile\" type=\"file\" accept=\".json\"><p>Warning: losing the passphrase means losing access to the vault. Do not reuse your IPTV password.</p></div>")}`); }
async function saveVault(exportFile) { if (demoMode)
    throw Error(t("Exit demo before saving")); const pass = $('#vaultPass').value; const vault = await C.sealVault({ recoveryVersion:2, cfg, privateSources: [...privateSources], privateEpg, xtream: [...xtreamSessions], basic: [...basicAuth], preferences:C.recoveryPrefs(prefs) }, pass); const txt = JSON.stringify(vault); if (exportFile) {
    if (native?.saveConfigFile){native.saveConfigFile(txt,'zacte-recovery.json');return;}if (native?.shareText) {
        native.shareText(txt);
        toast(t("Encrypted vault share requested"));
        return;
    }
    const url = URL.createObjectURL(new Blob([txt], { type: 'application/json' }));
    const a = document.createElement('a');
    a.href = url;
    a.download = 'zacte-recovery.json';
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
}
else {
    try {
        localStorage.setItem('zapnoria-vault', txt);
    }
    catch {
        throw Error(t("Vault too large for this device: use Export encrypted"));
    }
} render(); toast(exportFile ? t("Encrypted vault exported") : t("Encrypted vault saved")); }
async function unlockVault() { let txt; try {
    txt = localStorage.getItem('zapnoria-vault');
}
catch { } if (!txt)
    throw Error(t("No local vault")); await restoreVault(await C.openVault(JSON.parse(txt), $('#vaultPass').value)); }
async function restoreVault(payload) { if (!payload?.cfg)
    throw Error(t("Incomplete vault")); const next = C.cleanConfig(payload.cfg), privacy=C.recoveryPrivacy(next,payload), restoredPrefs=payload.recoveryVersion===2?C.recoveryPrefs(payload.preferences):{}; if (!confirm(t("Restore this vault and replace the active configuration?")))
    return; if (demoMode)
    exitDemo(false); const previous={cfg,privateSources,privateEpg,rememberedM3u,xtreamSessions,basicAuth,epg};cfg = next; rememberedM3u=new Set();privateSources = privacy.privateIds; privateEpg = privacy.privateEpg; const pairs = (x) => Array.isArray(x) ? x.filter(p => Array.isArray(p) && p.length === 2 && privateSources.has(p[0])) : []; xtreamSessions = new Map(pairs(payload.xtream).filter(p => p[1] && typeof p[1].server === 'string' && typeof p[1].user === 'string' && typeof p[1].password === 'string')); basicAuth = new Map(pairs(payload.basic).filter(p => typeof p[1] === 'string' && /^Basic [A-Za-z0-9+/=]+$/.test(p[1]))); epg = new Map(); if(!persist()){({cfg,privateSources,privateEpg,rememberedM3u,xtreamSessions,basicAuth,epg}=previous);render();return;}prefs={...prefs,...restoredPrefs};savePrefs();nav('home'); toast(t("Vault unlocked")); }

function mediaPage(){return '<div class="media-podcast-link">'+btn(podcastText('Your podcasts','Vos podcasts','البودكاست الخاص بك'),'podcasts','headphones','secondary')+'</div>'+head('MEDIA',t('Local media'),t('Open a video or audio file stored on this device.'))+`<div class="panel">${native?.openMedia?btn(t('Browse files'),'nativeMedia','film','primary','data-autofocus'):`<label class="secondary file-action">${e(t('Open video file'))}<input id="localVideoFile" type="file" accept="video/*,audio/*,.mkv,.webm,.mp4"></label>`}<p>${e(t('Media stays on this device. Supported formats depend on the player and device.'))}</p></div><div class="panel"><h2>${e(t('Direct media address'))}</h2><form id="mediaAddressForm"><label for="mediaAddress">${e(t('Media URL'))}</label><input id="mediaAddress" type="password" autocomplete="off" required placeholder="https://…"><button class="primary" type="submit">${e(t('Play'))}</button></form><p>${e(t('HTTP(S) and native RTSP. Shared network folders require a compatible system file provider.'))}</p></div>`}
function quickActions(){return `<div class="nova-actions"><div><small>01 / ${e(t("PLAY"))}</small><h3>${e(t('Play real demo'))}</h3><p>${e(formCopy('Explore an example library with original and open media.','Explorez une bibliothèque exemple avec des médias originaux et libres.'))}</p>${btn(t('Play real demo'),'showcase','play','primary')}</div><div><small>02 / ${e(t("DISCOVER"))}</small><h3>${e(t('Source discovery'))}</h3><p>${e(formCopy('Import your own playlist or media address.','Importez votre propre liste ou adresse multimédia.'))}</p>${btn(t('Configure my sources'),'settings','plus')}</div><div><small>03 / ${e(t("MEDIA"))}</small><h3>${e(t('Open video file'))}</h3><p>${e(t('Play a compatible local video without uploading it.'))}</p><label class="secondary file-action">${e(t('Open video file'))}<input id="localVideoFile" type="file" accept="video/*,audio/*,.mkv,.webm,.mp4"></label></div></div>`}
function discoveryPanel(){if(!native||demoMode||!ZSources.ch.length)return '';let regions;try{regions=new Intl.DisplayNames([ZI18n.language()],{type:'region'})}catch{};const region=c=>c==='US2'?'US — Cable & satellite':c==='US_SPORTS'?'US — Sports teams':regions?.of(c)||c;return `<div class="panel discovery"><div class="discovery-top"><span class="discovery-glyph">✦</span><div><small>SWITZERLAND / EPG DIRECTORY</small><h2>${e(t('Source discovery'))}</h2></div></div><p>${e(t('Choose a source you are authorized to use. Nothing is loaded automatically.'))}</p><label for="swissPreset">${e(t('Swiss playlist directory'))}</label><select id="swissPreset"><option value="">${e(t('Choose a playlist…'))}</option>${ZSources.ch.map((x,i)=>`<option value="${i}">${e(x[0])}</option>`).join('')}</select><p id="presetInfo">${e(t('Provider networks, rights, multicast, codecs and Web CORS restrictions may apply.'))}</p><a href="${e(ZSources.upstream)}" target="_blank" rel="noopener noreferrer">${e(t('Upstream Swiss catalog'))} ↗</a><hr><label for="guidePreset">${e(t('Country guide (XMLTV GZIP)'))}</label><select id="guidePreset"><option value="">${e(t('Choose a country…'))}</option>${ZSources.epg.map(c=>`<option value="${c}">${e(region(c))} (${c})</option>`).join('')}</select><p id="guideHint">${e(t('One country at a time. Guide is downloaded only after clicking Load guide.'))}</p><a href="${e(ZSources.guideDirectory)}" target="_blank" rel="noopener noreferrer">${e(t('Upstream guide directory'))} ↗</a><hr><p>${e(t('Optional public HLS test from Mux. This is a test video, not a TV channel. Network availability may vary.'))}</p>${btn(t('Public HLS test'),'publicHls','play')}</div>`}
function aioSignature(){return `<svg class="aio-signature" viewBox="0 0 250 162" fill="currentColor" aria-hidden="true" focusable="false"><g transform="translate(0 162) scale(.1 -.1)"><path d="M1648 1600 c-109 -19 -274 -96 -297 -137 -8 -16 -5 -110 5 -161 5 -23 6 -23 52 15 103 84 211 123 342 123 156 0 274 -51 390 -169 99 -100 160 -215 185 -351 23 -125 8 -269 -37 -375 -108 -248 -369 -403 -621 -367 -96 14 -219 69 -282 127 -35 33 -40 35 -47 18 -4 -10 -4 -56 -1 -103 4 -70 9 -88 27 -103 73 -61 257 -117 386 -117 158 0 354 80 478 195 68 62 165 200 206 290 84 186 90 421 14 615 -88 229 -254 392 -478 471 -87 31 -238 45 -322 29z"/><path d="M617 1558 c-54 -150 -148 -392 -222 -568 -12 -30 -42 -104 -65 -165 -24 -60 -51 -129 -61 -152 -11 -24 -19 -48 -19 -54 0 -10 -26 -77 -61 -156 -11 -24 -19 -46 -19 -50 0 -5 -17 -51 -39 -103 -97 -237 -119 -301 -107 -306 7 -3 48 -4 91 -2 l79 3 8 38 c4 21 15 48 23 60 8 12 15 28 15 37 0 8 7 29 16 45 9 17 31 70 51 120 19 50 38 95 42 100 4 6 20 43 36 83 l28 72 252 0 c190 0 255 3 263 12 5 7 18 39 28 71 16 51 16 65 6 120 -22 105 -52 206 -104 347 -28 74 -68 185 -90 245 -21 61 -45 124 -52 140 -8 17 -17 47 -20 68 -6 32 -10 37 -35 37 -25 0 -31 -6 -44 -42z m55 -431 c9 -18 28 -64 43 -102 14 -39 44 -115 66 -170 21 -55 39 -103 39 -107 0 -5 -79 -8 -176 -8 -171 0 -175 1 -170 20 3 11 9 30 12 43 15 57 149 357 159 357 6 0 18 -15 27 -33z"/><path d="M1061 800 l1 -800 78 0 c72 0 78 2 84 22 3 13 6 373 6 801 l0 777 -85 0 -85 0 1 -800z"/><path d="M1723 900 c-44 -18 -66 -51 -71 -104 -5 -63 20 -100 78 -117 34 -10 46 -9 78 5 44 20 82 71 82 110 0 38 -36 95 -67 107 -30 11 -71 11 -100 -1z"/></g></svg>`}
function signatureFooter(){return `<footer class="signature-footer"><small>ZACTE · ${PRODUCT_VERSION} · OPEN SOURCE</small><button type="button" class="about-link" data-action="about" aria-label="${e(t('About Zapnoria'))} — AIO">${aioSignature()}</button></footer>`}
function openAbout(){const d=$('#aboutDialog');if(d.open)return;d.innerHTML=`<div class="credits-watermark" aria-hidden="true">${aioSignature()}</div><header class="credits-head"><div><small>ZACTE · ${PRODUCT_VERSION}</small><h2 id="aboutTitle">${e(t('About Zapnoria'))}</h2></div><button type="button" id="closeAbout" class="iconbtn" aria-label="${e(t('Close'))}">×</button></header><div class="credits-body"><p>${e(t('AIO · AI-assisted design and software engineering in Switzerland. Human-directed open-source development.'))}</p><a class="creator-link" href="https://aio.sdev.ch" target="_blank" rel="noopener noreferrer">${aioSignature()} AIO · aio.sdev.ch ↗</a><h3>${e(t('Technology'))}</h3><p>Web: HTML5 · CSS · JavaScript · HLS.js · XMLTV · Web Crypto<br>Windows: Electron · Chromium · Node.js · NSIS<br>Android / TV: Java · AndroidX · Media3 · ExoPlayer · System WebView<br>Browser / Remote: ZXing · Android Keystore · AES-GCM · HMAC<br>Connect: authenticated LAN · Web Crypto<br>Builds: Gradle · GitHub Actions · GitHub Pages</p><h3>${e(t('Resources and acknowledgements'))}</h3>${native&&ZSources.upstream?'<p><a href="'+e(ZSources.upstream)+'" target="_blank" rel="noopener noreferrer">IPTV-CH / WebTV</a> · <a href="'+e(ZSources.guideDirectory)+'" target="_blank" rel="noopener noreferrer">XMLTV directory</a></p>':''}<p>${e(t('Thanks to GitHub for hosting the source code, builds and website, and to the open-source communities behind these tools.'))}</p><p>${e(t('External catalogs are optional; rights, subscriptions and network restrictions apply. No provider affiliation is claimed.'))}</p><p><strong>AGPL-3.0-only</strong> · ${e(formCopy("Original AIO code newly licensed under AGPLv3. Earlier grants and third-party licenses remain valid.","Code original AIO nouvellement licencié sous AGPLv3. Licences antérieures et licences des composants tiers conservées."))}</p><a href="https://github.com/sdev-ch/zacte/blob/release/0.1.5/LICENSES/README.md" target="_blank" rel="noopener noreferrer">${e(formCopy("Source and licenses","Sources et licences"))} ↗</a> · <a href="https://sdev-ch.github.io/zacte/" target="_blank" rel="noopener noreferrer">Zacte ↗</a></div>`;const origin=document.activeElement;d.showModal();d.addEventListener("close",()=>{if(origin?.isConnected)origin.focus({preventScroll:true});},{once:true});$('#closeAbout').onclick=()=>d.close();$('#closeAbout').focus();}
async function loadGuideFile(file){const next=await ZGuide.parse(file,visible());epg=next;render();toast(t('TV guide loaded'));}
async function loadGuide(url){if(!visible().length)throw Error(t('Import channels before loading a guide'));const u=C.allowed(url,undefined,['http:','https:']);if(!u)throw Error(t('Invalid HTTP(S) URL'));if(/\.gz(?:$|[?#])/i.test(u)){if(location.protocol==='https:'&&u.startsWith('http:'))throw Error(t('HTTP blocked on HTTPS. Use Android or an HTTPS source.'));const ctrl=new AbortController(), timer=setTimeout(()=>ctrl.abort(),60000);try{const r=await fetch(u,{signal:ctrl.signal,credentials:'omit',referrerPolicy:'no-referrer'});if(!r.ok)throw Error('HTTP '+r.status);await loadGuideFile(await ZGuide.boundedBlob(r));}finally{clearTimeout(timer)}}else{const txt=await fetchText(u);await loadGuideFile(new Blob([txt]))}}
function refreshShowcaseGuide(){
 const now=Date.now(),slot=30*60*1000,start=Math.floor(now/slot)*slot;
 epg=new Map();
 for(const row of cfg.channels.filter(c=>c.media==='live')){
  const titles=[row.name.split(' · ').at(-1),formCopy('Creative showcase','Découverte créative'),formCopy('Open screen','Écran ouvert'),formCopy('Short-form collection','Collection de formats courts')];
  const programs=Array.from({length:97},(_,i)=>({start:start+(i-1)*slot,stop:start+i*slot,title:formCopy('Example · ','Exemple · ')+titles[(Math.floor(start/slot)+i+Number(row.id.replace('showcase','')))%titles.length]}));
  epg.set(row.tvgId,programs);
 }
}
function downloadShowcaseGuide(){
 if(!showcaseMode)return;
 refreshShowcaseGuide();
 const x=s=>String(s).replace(/[&<>"']/g,ch=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&apos;'}[ch]));
 const stamp=ms=>new Date(ms).toISOString().replace(/[-:T]/g,'').slice(0,14)+' +0000';
 const rows=cfg.channels.filter(c=>c.media==='live');
 const xml='<?xml version="1.0" encoding="UTF-8"?><tv generator-info-name="Zacte fictional demo guide">'+rows.map(c=>'<channel id="'+x(c.tvgId)+'"><display-name>'+x(c.name)+'</display-name></channel>').join('')+rows.flatMap(c=>(epg.get(c.tvgId)||[]).map(p=>'<programme channel="'+x(c.tvgId)+'" start="'+stamp(p.start)+'" stop="'+stamp(p.stop)+'"><title>'+x(p.title)+'</title></programme>')).join('')+'</tv>';
 const url=URL.createObjectURL(new Blob([xml],{type:'application/xml'})),a=document.createElement('a');a.href=url;a.download='Zacte-Demo-Guide.xml';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);
}
function startShowcase(external=false){invalidateNativeMovieSession();
 if(external&&(!native||!ZSources.publicHls))return;
 if(demoMode)exitDemo(false);
 if(!/^(https?:|zapnoria:)$/.test(location.protocol)&&!external){toast(t('Open the hosted Web player for real demo media.'));return;}
 realConfig=cfg;realEpg=epg;demoMode=true;showcaseMode=true;document.documentElement.dataset.sample='true';cfg=blank();epg=new Map();
 if(external){cfg.channels=[{id:'showcase0',name:'Big Buck Bunny — HLS test',url:ZSources.publicHls,kind:'hls',group:t('Media showcase'),media:'live',source:'showcase',logo:'',tvgId:'zacte-demo-1'}];}
 else {
  cfg.channels=window.ZDemoCatalog.map(r=>({...r,name:t(r.name),group:t(r.group),url:new URL(r.url,location.href).href,logo:new URL(r.logo,location.href).href,kind:'auto',source:'showcase'}));
  cfg.sources=[{id:'showcase',name:formCopy('Open demo library','Bibliothèque de démonstration'),url:new URL('demo/catalog-tv.m3u',location.href).href,type:'m3u'}];
  cfg.favorites=['showcase0','showcase4','showcase8'];
  cfg.podcastFeeds=[{name:'Space archives · STS-1',url:new URL('demo/catalog-podcasts.xml',location.href).href}];
 }
 refreshShowcaseGuide();nav('home');
}
function openLocalVideo(file){if(!file||dialog.open)return;chime('play');resetWall();if(localVideoUrl)URL.revokeObjectURL(localVideoUrl);localVideoUrl=URL.createObjectURL(file);playing=[{id:'local',name:file.name,url:localVideoUrl,group:'Local media',kind:'auto'}];pi=0;activeBefore=document.activeElement;dialog.showModal();tune();}

/* Device-specific settings navigation. Keep inactive forms mounted so changing tabs does not erase input. */
function mediaOptions(selected,auto=true){return (auto?['auto','live','radio','movie']:['live','radio','movie']).map(k=>'<option value="'+k+'" '+(k===selected?'selected':'')+'>'+e(t(({auto:'Automatic',live:'TV',radio:'Radio',movie:'Movies'})[k]))+'</option>').join('');}
function mediaAddress(raw){const url=C.allowed(String(raw||'').trim(),undefined,native?['http:','https:','rtsp:']:['http:','https:']);if(!url)throw Error(t('Unsupported media address'));if(/^http:/i.test(url))checkTransport(url);return url;}
function playMediaAddress(raw){const url=mediaAddress(raw),row={id:'temporary-media',name:t('Media'),url,group:t('Local media'),kind:/\.m3u8(?:$|[?#])/i.test(url)?'hls':/\.mpd(?:$|[?#])/i.test(url)?'dash':'auto',media:'movie'};if(native?.play){native.play(JSON.stringify([row]),0);return;}resetWall();playing=[row];pi=0;previousWebChannel=-1;activeBefore=document.activeElement;dialog.showModal();tune();}
function applySettingsTabs(){
 const main=$('.main'),grid=main.querySelector('.settingsgrid');if(!grid)return;
 const groupsByTab={devices:[],sources:[],accounts:[],guide:[],appearance:[],security:[],channels:[],transfer:[]};
 const src=$('#sourceForm')?.closest('.panel'),disc=grid.querySelector('.discovery'),gp=$('#epgForm')?.closest('.panel');
 if(disc){const label=disc.querySelector('label[for="guidePreset"]'),select=disc.querySelector('#guidePreset'),hint=disc.querySelector('#guideHint');if(label&&select&&hint&&gp){const link=hint.nextElementSibling;const box=document.createElement('div');box.className='guide-picker';for(const el of [label,select,hint,link])if(el)box.append(el);gp.insertBefore(box,gp.querySelector('form'));}groupsByTab.sources.push(disc);}
 if(src){const form=src.querySelector('#sourceForm');const category=document.createElement('div');category.innerHTML='<label for="sourceMediaKind">'+e(t('Library type'))+'</label><select id="sourceMediaKind">'+mediaOptions('auto')+'</select>';form.prepend(category);groupsByTab.sources.push(src);}
 const direct=document.createElement('div');direct.className='panel';direct.innerHTML='<h2>'+e(t('Direct media address'))+'</h2><p>'+e(t('Add an authorized video, radio or TV stream by URL.'))+'</p><form id="directSourceForm"><label for="directMediaKind">'+e(t('Library type'))+'</label><select id="directMediaKind">'+mediaOptions('movie',false)+'</select><label for="directName">'+e(t('Name'))+'</label><input id="directName" maxlength="80"><label for="directUrl">'+e(t('Media URL'))+'</label><input id="directUrl" type="password" required autocomplete="off" placeholder="https://…"><label class="checkline"><input id="directRemember" type="checkbox" '+(native?'checked':'')+'>'+e(t('Remember on this device'))+'</label><button class="primary" type="submit">'+e(t('Add media'))+'</button></form>';groupsByTab.sources.push(direct);
 if(disc){const radio=document.createElement('div');radio.innerHTML='<label for="radioPreset">'+e(t('Radio playlists'))+'</label><select id="radioPreset"><option value="">'+e(t('Choose a playlist…'))+'</option><option value="'+e(ZSources.radio)+'">'+e(t('Swiss radio'))+'</option></select>';disc.append(radio);const list=disc.querySelector('#swissPreset');if(list){for(const option of [...list.options])if(/radio/i.test(option.textContent))option.remove();}}
 for(const panel of [...grid.querySelectorAll(':scope > .panel')])if(panel!==src&&panel!==disc&&panel!==gp)groupsByTab.accounts.push(panel);
 if(gp){const hr=gp.querySelector('hr');if(hr){const transfer=document.createElement('div');transfer.className='panel';while(hr.nextSibling)transfer.append(hr.nextSibling);hr.remove();groupsByTab.transfer.push(transfer);}groupsByTab.guide.push(gp);}
 for(const sec of [...main.querySelectorAll(':scope > .section')]){if(sec===grid)continue;
  if(sec.querySelector('.language-grid,.themegrid'))groupsByTab.appearance.push(sec);
  else if(sec.querySelector('.vaultpanel'))groupsByTab.security.push(sec);
  else if(sec.querySelector('#manageSearch'))groupsByTab.channels.push(sec);
  else groupsByTab.sources.push(sec);
 }
 const controls=document.createElement('div');controls.className='panel';controls.innerHTML='<h2>'+e(t('Settings lock'))+'</h2><p>'+e(t('Protect configuration changes with a six-digit PIN. This is a local parental guard, not a system security boundary.'))+'</p><div class="actions">'+(pinRecord?btn(t('Change PIN'),'pinSet')+btn(t('Disable PIN'),'pinDisable')+btn(t('Lock now'),'pinLock'):btn(t('Set PIN'),'pinSet','settings','primary'))+'</div>'+(native?.saveLibrary?'<label class="checkline"><input id="rememberPrivate" type="checkbox" '+(rememberPrivate?'checked':'')+'>'+e(t('Save private subscriptions encrypted on this Android device'))+'</label><p>'+e(t('Playlists marked Save are kept encrypted. Xtream and Basic credentials stay in memory unless you enable this option.'))+'</p>':'<p>'+e(t('Public playlists are saved automatically. For private subscriptions, use the encrypted vault below.'))+'</p>');
 groupsByTab.security.unshift(controls);if(tvMode&&native?.remotePairing||desktop?.pairRemote){const remote=document.createElement('div');remote.className='panel';remote.innerHTML='<h2>'+e(t('Connected devices'))+'</h2><p>'+e(t('Connect Zacte Browser or Remote on the same local network. Scan the QR code or use the supported manual pairing code.'))+'</p>'+btn(t('Connect devices'),'remotePair','connect','primary');groupsByTab.devices.push(remote);}
 if(globalThis.ZacteLocalConnect?.available()){const local=document.createElement('div');local.className='panel';local.innerHTML='<h2>Zacte Connect · Web</h2><p>'+e(ZI18n.language()==='fr'?'Connexion locale expérimentale entre deux Players compatibles, sans compte.':'Experimental local connection between compatible Players, without an account.')+'</p>'+btn(ZI18n.language()==='fr'?'Connexion Web locale':'Local Web connection','localConnect','connect','primary');groupsByTab.devices.push(local);}
 const tabs=document.createElement('div');tabs.className='settings-tabs';tabs.setAttribute('role','tablist');tabs.setAttribute('aria-label',t('Settings'));tabs.setAttribute('aria-orientation',tvMode?'vertical':'horizontal');
 if(!groupsByTab.devices.length){const unavailable=document.createElement('div');unavailable.className='panel';unavailable.innerHTML='<h2>Zacte Connect</h2><p role="status">'+e(t('Local connection is unavailable in this environment. Use a supported secure browser or a compatible Zacte edition.'))+'</p>';groupsByTab.devices.push(unavailable);}if(!Object.hasOwn(groupsByTab,settingsTab))settingsTab='sources';const labels={devices:'Connected devices',sources:'Sources',accounts:'Subscriptions',guide:'TV guide',appearance:'Appearance',security:'Security',channels:'Manage channels',transfer:'Transfer'};
 const tabIcons={devices:'connect',sources:'layers',accounts:'globe',guide:'guide',appearance:'settings',security:'lock',channels:'tv',transfer:'arrow'};tabs.innerHTML=Object.entries(labels).map(([id,label])=>btn(t(label),'settingsTab',tabIcons[id],'settings-tab','id="settings-tab-'+id+'" data-tab="'+id+'" role="tab" aria-controls="settings-'+id+'"')).join('');
 const wrap=document.createElement('div');wrap.className='settings-pages';
 for(const [id,els] of Object.entries(groupsByTab)){const panel=document.createElement('section');panel.id='settings-'+id;panel.dataset.settingsPage=id;panel.setAttribute('role','tabpanel');panel.setAttribute('aria-labelledby','settings-tab-'+id);for(const el of els)panel.append(el);wrap.append(panel);}
 const workspace=document.createElement('div');workspace.className='settings-workspace';workspace.append(tabs,wrap);grid.replaceWith(workspace);activateSettingsTab();
}
function activateSettingsTab(){for(const el of app.querySelectorAll('[data-settings-page]')){const active=el.dataset.settingsPage===settingsTab;el.hidden=!active;if(active&&!tvMode&&!window.matchMedia('(prefers-reduced-motion: reduce)').matches&&el.animate)el.animate([{opacity:.55,transform:'translateY(5px)'},{opacity:1,transform:'none'}],{duration:150,easing:'cubic-bezier(.2,.8,.2,1)'});}for(const el of app.querySelectorAll('.settings-tab'))el.setAttribute('aria-selected',String(el.dataset.tab===settingsTab));if(!tvMode){const active=app.querySelector('.settings-tab[aria-selected=true]');active?.scrollIntoView({block:'nearest',inline:'nearest',behavior:'instant'});}}
async function openDesktopPair(){
 const d=ensureDialog('desktopPairDialog');if(d.open)return;d.innerHTML='<h2>'+e(t('Connect a phone'))+'</h2><p>'+e(t('On your phone, open Zacte Browser, tap Cast and scan this QR once. Both devices must be on the same local network.'))+'</p><p role="status" id="pairStatus">'+e(t('Connecting to stream…'))+'</p><canvas id="pairCanvas" hidden></canvas><textarea id="pairText" readonly hidden aria-label="Pairing code"></textarea><button id="pairStop" class="secondary">'+e(t('Revoke pairing'))+'</button><button id="pairClose" class="secondary">'+e(t('Close'))+'</button>';
 d.querySelector('#pairStop').onclick=()=>{desktop.stopRemote();desktopPairActive=false;d.close();};d.querySelector('#pairClose').onclick=()=>d.close();d.showModal();try{const r=await desktop.pairRemote();if(!r||!Array.isArray(r.matrix))throw Error('pair');desktopPairActive=true;publishRemoteLibrary();if(!d.open)return;const canvas=d.querySelector('#pairCanvas'),n=r.matrix.length,scale=5;canvas.width=canvas.height=(n+8)*scale;const ctx=canvas.getContext('2d');ctx.fillStyle='white';ctx.fillRect(0,0,canvas.width,canvas.height);ctx.fillStyle='black';r.matrix.forEach((row,y)=>row.forEach((on,x)=>{if(on)ctx.fillRect((x+4)*scale,(y+4)*scale,scale,scale);}));canvas.hidden=false;const input=d.querySelector('#pairText');input.hidden=true;input.value=r.payload;const manual=document.createElement('button');manual.className='secondary';manual.textContent=t('Show manual code');manual.onclick=()=>{input.hidden=!input.hidden;};input.before(manual);const status=d.querySelector('#pairStatus');status.textContent=t(r.paired?'Connected':'Pairing code expires in two minutes unless a companion connects.');
 const tick=async()=>{if(!d.open||!desktop.pairState)return;try{const state=await desktop.pairState();if(!d.open)return;status.textContent=t(state==='paired'?'Connected':state==='waiting'?'Pairing code expires in two minutes unless a companion connects.':'Local network unavailable. Check network and firewall.');}catch{}if(d.open)setTimeout(tick,600);};tick();
 }catch{if(d.open)d.querySelector('#pairStatus').textContent=t('Local network unavailable. Check network and firewall.');}}
function receiveDesktopRemote(cmd){if(demoMode)return;if(cmd&&typeof cmd==='object'&&cmd.library){window.zapBrowserAdd(cmd.library,cmd.url);return;}const modal=[...document.querySelectorAll('dialog[open]')].find(d=>d!==dialog);
 if(typeof cmd==='object'&&cmd?.tune){if(modal||cfg.hidden.includes(cmd.tune))return;const c=channel(cmd.tune);if(!c)return;if(dialog.open){const i=playing.findIndex(x=>x.id===cmd.tune);if(i>=0){changeWebChannel(i);return;}closeWebPlayer();}startPlayer(cmd.tune);return;}
 if(typeof cmd!=='string')return;
 if(cmd==='BACK'){window.zapBack();return;}
 if(['UP','DOWN','LEFT','RIGHT','OK'].includes(cmd)){window.zapRemoteKey({UP:'ArrowUp',DOWN:'ArrowDown',LEFT:'ArrowLeft',RIGHT:'ArrowRight',OK:'Enter'}[cmd]);return;}
 if(modal)return;
 const pages={NAV_TV:'live',NAV_RADIO:'radio',NAV_MEDIA:'media',NAV_GUIDE:'guide',NAV_SETTINGS:'settings',NAV_FAVORITES:'favorites'};
 if(pages[cmd]){if(dialog.open)closeWebPlayer();nav(pages[cmd]);return;}
 if(!dialog.open)return;const v=wallActive?wallSlots[wallActive-1]?.video:video;if(!v)return;
 switch(cmd){case 'CHANNEL_UP':zap(1);break;case 'CHANNEL_DOWN':zap(-1);break;case 'PLAY_PAUSE':if(v.paused)v.play().catch(()=>{});else v.pause();break;case 'SEEK_BACK':case 'SEEK_FORWARD':if(v.seekable.length){const pos=v.currentTime+(cmd==='SEEK_BACK'?-15:15);for(let i=0;i<v.seekable.length;i++){if(v.currentTime>=v.seekable.start(i)&&v.currentTime<=v.seekable.end(i)){v.currentTime=Math.max(v.seekable.start(i),Math.min(v.seekable.end(i),pos));break;}}}break;case 'MENU':openWebChannels();break;case 'INFO':openSignal();break;case 'SINGLE':setWall(1);break;case 'DUAL':setWall(2);break;case 'QUAD':setWall(4);break;case 'VOL_UP':v.volume=Math.min(1,v.volume+.05);break;case 'VOL_DOWN':v.volume=Math.max(0,v.volume-.05);break;case 'MUTE':$('#mute').click();break;case 'LAST':$('#lastChannelBtn').click();break;case 'LIVE':if(v.seekable.length){try{v.currentTime=Math.max(v.seekable.start(v.seekable.length-1),v.seekable.end(v.seekable.length-1)-2);}catch{}}break;}
}
function reportDesktopCast(id,state){if(typeof id==='string'&&/^[a-f0-9]{32}$/.test(id))desktop?.castProgress?.(id,state);}
 // Inspect only the explicitly accepted direct source, never an embedded page.
 function castMime(raw){
  const m=(raw||'').split(';')[0].trim().toLowerCase();
  if(['application/vnd.apple.mpegurl','application/x-mpegurl','audio/mpegurl','audio/x-mpegurl'].includes(m))return 'hls';
  if(m==='application/dash+xml')return 'dash';
  if(['video/mp2t','video/mpegts','video/mpeg-ts'].includes(m))return 'mpegts';
  if(['video/x-flv','video/flv'].includes(m))return 'flv';
  if(['audio/mpeg','audio/mp3','audio/aac','audio/aacp','audio/flac','audio/x-flac','audio/wav','audio/x-wav','audio/mp4'].includes(m))return 'audio';
  if(['video/mp4','video/webm','audio/webm','application/ogg','audio/ogg','video/ogg'].includes(m))return 'auto';
  return null;
 }
 function castPrefix(bytes){
  if(bytes.length>=377&&bytes[0]===71&&bytes[188]===71&&bytes[376]===71)return 'mpegts';
  if(bytes.length>=4&&bytes[0]===70&&bytes[1]===76&&bytes[2]===86&&bytes[3]===1)return 'flv';
  const s=new TextDecoder().decode(bytes).trim();
  if(s.startsWith('#EXTM3U')&&s.includes('#EXT-X-'))return 'hls';
  if(/^(?:<\?xml[^>]*>\s*)?(?:<!--[\s\S]*?-->\s*)*<(?:[A-Za-z_][\w.-]*:)?MPD(?:\s|>)/.test(s))return 'dash';
  if(/^(?:<!doctype\s+html|<html(?:\s|>)|<head(?:\s|>)|<body(?:\s|>))/i.test(s))return 'invalid';
  return null;
 }
 async function probeCastSource(url){
  const u=new URL(url);
  if(u.protocol!=='https:'||u.search||u.username||u.password||u.hash)return 'auto';
  const controller=new AbortController(),timer=setTimeout(()=>controller.abort(),3000);
  let reader;
  try{
   const response=await fetch(url,{signal:controller.signal,credentials:'omit',redirect:'error',cache:'no-store',referrerPolicy:'no-referrer'});
   if(!response.ok)return 'auto';
   const type=castMime(response.headers.get('content-type'));if(type)return type;
   if(!response.body)return 'auto';
   reader=response.body.getReader();const bytes=new Uint8Array(4096);let used=0;
   while(used<bytes.length){const {done,value}=await reader.read();if(done)break;const n=Math.min(value.length,bytes.length-used);bytes.set(value.subarray(0,n),used);used+=n;const hint=castPrefix(bytes.subarray(0,used));if(hint)return hint;}
   return 'auto';
  }catch{return 'auto';}finally{clearTimeout(timer);controller.abort();if(reader)reader.cancel().catch(()=>{});}
 }
 function receiveDesktopCast(value,id){
  const pair=$('#desktopPairDialog');if(id&&pair?.open)pair.close();
  if(demoMode||[...document.querySelectorAll('dialog[open]')].some(d=>d!==dialog)){reportDesktopCast(id,'failed');return;}
  let u;try{u=new URL(value);if(!['http:','https:'].includes(u.protocol)||u.username||u.password||u.hash)throw Error('url');}catch{reportDesktopCast(id,'failed');return;}
  const d=ensureDialog('castConfirmDialog');d.replaceChildren();const h=document.createElement('h2'),p=document.createElement('p'),yes=document.createElement('button'),no=document.createElement('button');
  let accepted=false;h.textContent='Zacte Cast';p.textContent=t('Play authorized media link from')+' '+u.hostname+'?';yes.textContent=t('Play');no.textContent=t('Close');
  d.addEventListener('close',()=>{if(!accepted)reportDesktopCast(id,'cancelled');},{once:true});
  yes.onclick=async()=>{accepted=true;d.close();try{if(dialog.open)closeWebPlayer();if(localVideoUrl){URL.revokeObjectURL(localVideoUrl);localVideoUrl=null;}resetWall();playing=[{id:'cast-session',name:'Zacte Cast',url:value,group:'Cast',kind:/\.m3u8$/i.test(u.pathname)?'hls':/\.mpd$/i.test(u.pathname)?'dash':'auto'}];pi=0;trackedDesktopCast=id||null;reportDesktopCast(id,'loading');dialog.showModal();const selected=playing[pi];if(selected.kind==='auto'&&!/\.(mp4|webm|mp3|aac|m4a|wav|oga|opus|flac|ts|m2ts|mts|flv)$/i.test(u.pathname)){const hint=await probeCastSource(value);if(playing[pi]!==selected||trackedDesktopCast!==(id||null)||!dialog.open)return;if(hint==='invalid'){reportDesktopCast(id,'failed');$('#playerStatus').textContent=t('Stream unavailable or format incompatible with this browser.');return;}selected.kind=hint;}tune();}catch{reportDesktopCast(id,'failed');}};
  no.onclick=()=>d.close();d.append(h,p,yes,no);d.showModal();
 }
desktop?.onRemote?.(receiveDesktopRemote);desktop?.onCast?.(receiveDesktopCast);
function ensureDialog(id){let d=document.getElementById(id);if(!d){d=document.createElement('dialog');d.id=id;document.body.append(d);}return d;}
async function pinDigest(value,salt){const key=await crypto.subtle.importKey('raw',new TextEncoder().encode(value),'PBKDF2',false,['deriveBits']);const bits=await crypto.subtle.deriveBits({name:'PBKDF2',salt:Uint8Array.from(salt),iterations:210000,hash:'SHA-256'},key,256);return Array.from(new Uint8Array(bits)).map(x=>x.toString(16).padStart(2,'0')).join('');}
function pinPrompt(mode){
 if(!globalThis.crypto?.subtle){toast(t('PIN protection requires a secure local or HTTPS context.'));return;}
 const d=ensureDialog('pinDialog');if(d.open)return;
 const setup=mode==='set',changing=setup&&!!pinRecord,existing=mode!=='set'||changing;
 d.innerHTML='<form id="pinForm"><h2>'+e(t(setup?'Set PIN':mode==='disable'?'Disable PIN':'Unlock settings'))+'</h2><p>'+e(t('Enter six digits.'))+'</p>'+(existing?'<label>'+e(t('Current PIN'))+'<input id="pinOld" type="password" inputmode="numeric" maxlength="6" autocomplete="off"></label>':'')+(setup?'<label>'+e(t('New PIN'))+'<input id="pinNew" type="password" inputmode="numeric" maxlength="6" autocomplete="off"></label><label>'+e(t('Confirm PIN'))+'<input id="pinConfirm" type="password" inputmode="numeric" maxlength="6" autocomplete="off"></label>':'')+'<div class="pin-keys">'+['1','2','3','4','5','6','7','8','9','0','⌫'].map(n=>'<button type="button" data-digit="'+n+'">'+n+'</button>').join('')+'<button type="button" id="pinNext">'+e(t('Next field'))+'</button></div><p id="pinMessage" role="status"></p><div class="actions"><button type="submit" class="primary">'+e(t('Confirm'))+'</button><button id="pinCancel" type="button" class="secondary">'+e(t('Cancel'))+'</button></div></form>';
 let active=d.querySelector('input');const inputs=[...d.querySelectorAll('input')];inputs.forEach(i=>i.onfocus=()=>active=i);d.querySelectorAll('[data-digit]').forEach(b=>b.onclick=()=>{if(b.dataset.digit==='⌫')active.value=active.value.slice(0,-1);else if(active.value.length<6)active.value+=b.dataset.digit;});d.querySelector('#pinNext').onclick=()=>{active=inputs[(inputs.indexOf(active)+1)%inputs.length];if(tvMode){inputs.forEach(i=>i.classList.toggle('pin-active',i===active));}else active.focus();};d.querySelector('#pinCancel').onclick=()=>d.close();
 d.querySelector('form').onsubmit=async ev=>{ev.preventDefault();const submit=d.querySelector('[type=submit]');if(submit.disabled)return;submit.disabled=true;const msg=d.querySelector('#pinMessage');try{if(existing){if(Date.now()<pinRetryAt)throw Error(t('Too many attempts. Try again later.'));const old=d.querySelector('#pinOld').value;if(!/^\d{6}$/.test(old)||await pinDigest(old,pinRecord.salt)!==pinRecord.hash){if(++pinFailures>=3){pinRetryAt=Date.now()+60000;localStorage.setItem('zapnoria-pin-retry',String(pinRetryAt));pinFailures=0;}throw Error(t('Incorrect PIN'));}pinFailures=0;pinRetryAt=0;localStorage.removeItem('zapnoria-pin-retry');}
 if(setup){const value=d.querySelector('#pinNew').value;if(!/^\d{6}$/.test(value)||value!==d.querySelector('#pinConfirm').value)throw Error(t('PINs must match and contain six digits.'));const salt=Array.from(crypto.getRandomValues(new Uint8Array(16)));const next={salt,hash:await pinDigest(value,salt)};localStorage.setItem('zapnoria-settings-pin',JSON.stringify(next));pinRecord=next;pinUnlocked=true;d.close();render();}
 else if(mode==='disable'){localStorage.removeItem('zapnoria-settings-pin');pinRecord=null;pinUnlocked=false;d.close();render();}
 else{pinUnlocked=true;d.close();nav('settings');}
 }catch(err){msg.textContent=err.message;}finally{submit.disabled=false;}};
 d.showModal();if(tvMode){active.classList.add('pin-active');d.querySelector('[data-digit]').focus();}else active.focus();
}
function openTvPicker(select){if(!select||select.disabled)return;const d=ensureDialog('tvPicker');if(d.open)return;d.innerHTML='<header class="drawer-heading"><h2>'+e(select.labels?.[0]?.textContent||t('Select an option'))+'</h2><button type="button" class="secondary picker-close">'+e(t('Close'))+'</button></header><div class="tv-picker-list">'+[...select.options].map((o,i)=>'<button type="button" class="picker-choice" data-index="'+i+'" '+(o.disabled?'disabled':'')+' aria-selected="'+(select.selectedIndex===i)+'">'+e(o.textContent)+'</button>').join('')+'</div>';
 const focusOrigin=()=>{if(select.isConnected)select.focus({preventScroll:true});};d.onclose=()=>{const active=document.activeElement;if(!d.open&&(!active||active===document.body||active===d||d.contains(active)))focusOrigin();};d.querySelectorAll('[data-index]').forEach(b=>b.onclick=()=>{select.selectedIndex=Number(b.dataset.index);select.dispatchEvent(new Event('change',{bubbles:true}));d.close();focusOrigin();});d.querySelector('.picker-close').onclick=()=>d.close();d.showModal();const focused=d.querySelector('[aria-selected=true]:not([disabled])')||d.querySelector('.picker-choice:not([disabled])')||d.querySelector('.picker-close');focused?.focus();focused?.scrollIntoView({block:'nearest'});
}
function pickerDirection(key){const d=$('#tvPicker');if(!d?.open)return false;const choices=[...d.querySelectorAll('.picker-choice:not([disabled])')],close=d.querySelector('.picker-close'),cur=document.activeElement,i=choices.indexOf(cur);if(key==='ArrowLeft'||key==='ArrowRight'){close.focus();return true;}if(key==='ArrowUp'||key==='ArrowDown'){const next=cur===close?(key==='ArrowDown'?choices[0]:choices.at(-1)):choices[i+(key==='ArrowDown'?1:-1)]||close;next?.focus();next?.scrollIntoView({block:'nearest'});return true;}return false;}
window.zapRemoteKey=key=>{const el=document.activeElement;if(key==='Enter'){if(el?.tagName==='SELECT'){openTvPicker(el);return true;}if(el?.matches('button,a[href],input[type=checkbox]')){el.click();return true;}return false;}if(pickerDirection(key))return true;if(el?.matches('textarea,input:not([type=checkbox]):not([type=file])')&&['ArrowLeft','ArrowRight'].includes(key))return false;moveFocus(key);return true;};
if(tvMode){document.addEventListener('mousedown',ev=>{if(ev.target.tagName==='SELECT'){ev.preventDefault();openTvPicker(ev.target);}},true);document.addEventListener('click',ev=>{if(ev.target.tagName==='SELECT'){ev.preventDefault();openTvPicker(ev.target);}},true);}
window.zapTVFocus=()=>{if(tvMode&&!$('#pinDialog')?.open&&!$('#tvPicker')?.open){const last=[...document.querySelectorAll('.main .tile')].find(x=>x.dataset.id===cfg.recent[0]);(last||$('.main .tile,.main .primary')||$('.navbtn.active'))?.focus();}};
window.zapBrowserAdd=(cmd,value)=>{if(demoMode||document.querySelector('dialog[open]'))return;if(pinRecord&&!pinUnlocked){toast(t('Unlock settings before adding media'));return;}let u;try{u=new URL(value);if(!['ADD_TV','ADD_RADIO'].includes(cmd)||u.protocol!=='https:'||u.username||u.password||u.search||u.hash||value.length>4096)return;}catch{return;}if(cfg.channels.some(c=>c.url===u.href)){toast(t('Media already in library'));return;}if(cfg.channels.length>=20000){toast(t('Library full'));return;}const d=ensureDialog('browserAddDialog');d.replaceChildren();const h=document.createElement('h2'),p=document.createElement('p'),name=document.createElement('input'),yes=document.createElement('button'),no=document.createElement('button');h.textContent=t(cmd==='ADD_RADIO'?'Add radio from Browser':'Add TV from Browser');p.textContent=u.hostname;name.value=u.hostname;name.maxLength=100;name.setAttribute('aria-label',t('Name'));yes.textContent=t('Confirm');no.textContent=t('Cancel');no.onclick=()=>d.close();yes.onclick=()=>{if(pinRecord&&!pinUnlocked){d.close();return;}const title=name.value.replace(/[\r\n,]/g,' ').trim()||u.hostname;d.close();try{addM3u('#EXTM3U\n#EXTINF:-1 group-title="Browser",'+title+'\n'+u.href,title,'', '',true,'m3u',cmd==='ADD_RADIO'?'radio':'live');}catch{toast(t('No valid channel URL found'));}};d.append(h,p,name,yes,no);d.showModal();};
window.zapRemoteNav=p=>{if(!['live','radio','media','guide','settings','favorites'].includes(p)||document.querySelector('dialog[open]'))return;nav(p);};
window.zapRemoteTune=id=>{if(demoMode||document.querySelector('dialog[open]'))return;const c=channel(id);if(c&&c.media!=='movie'&&c.media!=='series'&&c.media!=='podcast')startPlayer(id);};
window.zapNativeTuned=id=>{const c=channel(id);if(c&&!demoMode)saveRecent(c);};window.addEventListener('pagehide',()=>{if(recentSaveTimer){clearTimeout(recentSaveTimer);persist();}});

// Optional touch shortcuts on existing launch controls. Never capture media/list scrolling.
let panelLaunch=null;
document.addEventListener('pointerdown',ev=>{if(ev.pointerType!=='touch'||!ev.isPrimary||document.documentElement.dataset.device==='tv')return;const target=ev.target.closest('[data-action="more"],#channelDrawerBtn');if(target)panelLaunch={id:ev.pointerId,target,x:ev.clientX,y:ev.clientY};});
document.addEventListener('pointercancel',()=>{panelLaunch=null;});
document.addEventListener('pointerup',ev=>{const p=panelLaunch;panelLaunch=null;if(!p||p.id!==ev.pointerId||!p.target.isConnected)return;const dx=ev.clientX-p.x,dy=ev.clientY-p.y;const more=p.target.matches('[data-action="more"]');const rtl=getComputedStyle(p.target).direction==='rtl';if(more?-dy>64&&-dy>Math.abs(dx)*1.3:(rtl?-dx:dx)>64&&Math.abs(dx)>Math.abs(dy)*1.3){if(more)openMoreNavigation();else openWebChannels();}});
function bindPanelDismiss(d,axis){
 const header=d.querySelector('.drawer-heading');if(!header)return;
 window.ZacteTouch.dismiss(d,header,{axis:axis==='down'?'y':'x',direction:()=>axis==='down'?1:getComputedStyle(d).direction==='rtl'?1:-1,enabled:()=>document.documentElement.dataset.device!=='tv'});
}
function openMoreNavigation(){
 const d=ensureDialog('moreNavigation');if(d.open)return;const trigger=app.querySelector('[data-action="more"]');let navigating=false;
 const groups=[{label:podcastText('Watch and listen','Regarder et écouter','المشاهدة والاستماع'),keys:['movies','media','guide']},{label:podcastText('Your collection','Votre collection','مجموعتك'),keys:['favorites','search']},{label:t('Settings'),keys:['settings']}];
 const entries=navs.filter(([p])=>!mobilePrimary.includes(p)),known=new Set(groups.flatMap(g=>g.keys));const extra=entries.filter(([p])=>!known.has(p));if(extra.length)groups.push({label:t('More'),keys:extra.map(([p])=>p)});
 const row=([p,label,icon])=>'<button class="more-row" data-more-page="'+p+'" '+(p===page?'aria-current="page"':'')+'>'+I(icon)+'<span>'+e(label)+'</span>'+I('chevron-right')+'</button>';
 d.innerHTML='<header class="drawer-heading"><h2 id="moreTitle">'+e(t('More'))+'</h2><button class="iconbtn" id="moreClose" aria-label="'+e(t('Close'))+'">'+I('close')+'</button></header><div class="more-links">'+groups.map(g=>{const items=g.keys.map(k=>entries.find(([p])=>p===k)).filter(Boolean);return items.length?'<section class="more-group"><h3>'+e(g.label)+'</h3>'+items.map(row).join('')+'</section>':''}).join('')+'</div>';
 d.setAttribute('aria-labelledby','moreTitle');d.querySelector('#moreClose').onclick=()=>{trigger?.setAttribute('aria-expanded','false');d.close();};bindPanelDismiss(d,'down');d.querySelectorAll('[data-more-page]').forEach(b=>b.onclick=()=>{const keyboard=b.matches(':focus-visible');navigating=true;d.close();nav(b.dataset.morePage);if(keyboard)requestAnimationFrame(()=>{if(b.dataset.morePage==='search')return;const heading=$('.main h1');if(heading){heading.tabIndex=-1;heading.focus({preventScroll:true});}});});
 d.addEventListener('close',()=>{if(d.open)return;trigger?.setAttribute('aria-expanded','false');if(!navigating&&trigger?.isConnected)trigger.focus({preventScroll:true});},{once:true});d.showModal();trigger?.setAttribute('aria-expanded','true');(d.querySelector('[aria-current="page"]')||d.querySelector('[data-more-page]'))?.focus();
}
function openWebChannels(){
 if(!playing.length)return;const d=ensureDialog('webChannelsDialog');if(d.open)return;
 let start=0,search='',groupFilter='';const groupNames=[...new Set(playing.map(c=>c.group||''))].filter(Boolean).sort();
 d.innerHTML='<header class="drawer-heading"><h2 id="drawerTitle">'+e(t('Channels'))+(wallSlots.length?' · '+e(t('Screen'))+' '+(wallActive+1):'')+'</h2><button type="button" class="iconbtn" id="webDrawerClose" aria-label="'+e(t('Close'))+'">×</button></header><input type="search" id="drawerSearch" aria-label="'+e(t('Search channels'))+'" placeholder="'+e(t('Search channels…'))+'"><details class="drawer-filter" id="drawerFilter"><summary id="drawerGroup" aria-label="'+e(t('Categories'))+'"><span class="filter-label">'+e(t('Categories'))+'</span><strong id="drawerGroupName">'+e(t('All'))+'</strong>'+I('chevron-down')+'</summary><div class="drawer-filter-options" role="group" aria-label="'+e(t('Categories'))+'">'+['',...groupNames].map(g=>'<button type="button" data-group-choice="'+e(g)+'" aria-pressed="'+String(!g)+'"><span>'+e(g||t('All'))+'</span>'+I('check')+'</button>').join('')+'</div></details><div id="webDrawerRows"></div><div class="pagination drawer-pagination"><button type="button" id="drawerPrev" class="secondary" aria-label="'+e(t('Previous'))+'">'+I('chevron-left')+'</button><span id="drawerCount" aria-live="polite"></span><button type="button" id="drawerNext" class="secondary" aria-label="'+e(t('Next'))+'">'+I('chevron-right')+'</button></div>';
 function rows(){const found=playing.map((c,i)=>({c,i})).filter(({c})=>(!wallSlots.length||wallCompatible(c))&&(!groupFilter||c.group===groupFilter)&&(!search||librarySearchKey(c.name+' '+c.group).includes(librarySearchKey(search))));start=Math.min(start,Math.max(0,Math.floor((found.length-1)/40)*40));d.querySelector('#webDrawerRows').innerHTML=found.slice(start,start+40).map(({c,i})=>'<button type="button" class="drawer-channel" data-pick="'+i+'" aria-current="'+(i===activeWallIndex()?'true':'false')+'"><span>'+String(i+1).padStart(3,'0')+'</span><span class="drawer-art" aria-hidden="true">'+(c.logo&&/^https:\/\//i.test(c.logo)?'<img src="'+e(c.logo)+'" alt="" loading="lazy" decoding="async" referrerpolicy="no-referrer">':'')+'<span>'+e(c.name.slice(0,2).toUpperCase())+'</span></span><strong>'+e(c.name)+'</strong><small class="drawer-category">'+e(c.group)+'</small><span class="drawer-current" aria-hidden="true">'+I('check')+'</span></button>').join('');d.querySelectorAll('.drawer-art img').forEach(img=>{img.addEventListener('error',()=>img.remove(),{once:true});if(img.complete&&!img.naturalWidth)img.remove();});d.querySelector('#drawerCount').textContent=found.length?(start+1)+'–'+Math.min(start+40,found.length)+' / '+found.length:'0';d.querySelector('#drawerPrev').disabled=start===0;d.querySelector('#drawerNext').disabled=start+40>=found.length;d.querySelector('.drawer-pagination').classList.toggle('single-page',found.length<=40);d.querySelectorAll('[data-pick]').forEach(b=>b.onclick=()=>{d.close();changeWebChannel(Number(b.dataset.pick));});}
 d.querySelector('#drawerSearch').oninput=ev=>{search=ev.target.value.toLowerCase();start=0;rows();};const filter=d.querySelector('#drawerFilter'),summary=d.querySelector('#drawerGroup');for(const b of filter.querySelectorAll('[data-group-choice]'))b.onclick=()=>{groupFilter=b.dataset.groupChoice;d.querySelector('#drawerGroupName').textContent=groupFilter||t('All');for(const c of filter.querySelectorAll('[data-group-choice]'))c.setAttribute('aria-pressed',String(c===b));filter.open=false;start=0;rows();summary.focus({preventScroll:true});};filter.addEventListener('keydown',ev=>{if(ev.key==='Escape'&&filter.open){ev.preventDefault();ev.stopPropagation();filter.open=false;summary.focus({preventScroll:true});}});d.addEventListener('click',ev=>{if(filter.open&&!filter.contains(ev.target))filter.open=false;},{signal:(()=>{const a=new AbortController();d.addEventListener('close',()=>a.abort(),{once:true});return a.signal;})()});d.querySelector('#drawerPrev').onclick=()=>{start=Math.max(0,start-40);rows();};d.querySelector('#drawerNext').onclick=()=>{start+=40;rows();};d.querySelector('#webDrawerClose').onclick=()=>d.close();bindPanelDismiss(d,'side');d.setAttribute('aria-labelledby','drawerTitle');start=Math.floor(Math.max(0,activeWallIndex())/40)*40;rows();d.querySelector('#webDrawerClose').innerHTML=I('close');d.showModal();(d.querySelector('[aria-current=true]')||d.querySelector('#webDrawerClose')).focus({preventScroll:true});
}

/* 0.1.5 PRISM — independent video sessions; secondary streams capped and disposed on close. */
function activeWallIndex(){return wallActive?wallSlots[wallActive-1]?.index??pi:pi;}
function wallCompatible(c){return !!c&&!isRadio(c)&&/^(https?:|zapnoria:)/.test(c.url)&&!(location.protocol==='https:'&&c.url.startsWith('http:'));}
function wallChoices(){return playing.map((c,i)=>i).filter(i=>wallCompatible(playing[i]));}
function updateWallButtons(){const count=wallChoices().length,allowed=!(demoMode&&!showcaseMode)&&!localVideoUrl&&wallCompatible(playing[pi]);const limited=demoMode;if(!limited)dismissDemoWallLimit();for(const b of document.querySelectorAll('[data-wall-count]')){const n=Number(b.dataset.wallCount);b.hidden=false;b.disabled=!(limited&&n===4)&&(n>1&&(!allowed||count<n));b.setAttribute('aria-pressed',String(n===wallSlots.length+1));}$('#wallPrimaryName').textContent=playing[pi]?.name||'';$('#wallPrimarySelect').setAttribute('aria-label',t('Select screen')+' 1 — '+(playing[pi]?.name||''));$('#wallPrimaryPick').setAttribute('aria-label',t('Choose channel')+' 1');}
function disposeWallSlot(s){s.generation=(s.generation||0)+1;if(s.dashPlayer){const old=s.dashPlayer;s.dashPlayer=null;try{old.reset();}catch{}}if(s.tsPlayer){const old=s.tsPlayer;s.tsPlayer=null;old.destroy();}if(s.hls){s.hls.destroy();s.hls=null;}s.video.pause();s.video.removeAttribute('src');s.video.load();}
function resetWall(){const was=wallSlots.length>0;for(const s of wallSlots){disposeWallSlot(s);s.el.remove();}wallSlots=[];wallActive=0;wallStage.dataset.count='1';if(was)video.muted=wallMuted;$('#wallPrimary').removeAttribute('data-selected');updateWallButtons();}
function loadWallSlot(s,index){disposeWallSlot(s);s.video.classList.add('awaiting-frame');s.index=index;const c=playing[index],v=s.video,gen=s.generation;s.label.textContent=c?.name||'';s.status.textContent=t('Connecting to stream…');s.status.dataset.routine='false';s.button.setAttribute('aria-label',t('Select screen')+' '+s.number+' — '+(c?.name||''));v.loop=false;$('#showcaseEnd').hidden=true;updateShowcaseCaption();if(!wallCompatible(c)){s.status.textContent=t('Stream incompatible with this browser');return;}
 const status=msg=>{if(s.generation===gen){s.status.textContent=t(msg);s.status.dataset.routine=String(msg==='Playing');if(wallActive===s.number-1)$('#playerStatus').textContent=s.status.textContent;}};
 const play=()=>{if(s.generation===gen)v.play().catch(()=>status('Press Play.'));};
 v.onplaying=()=>{if(s.generation===gen)v.classList.remove('awaiting-frame');status('Playing');};v.onwaiting=()=>status('Buffering…');v.onended=()=>status(formCopy('Selection ended','Sélection terminée'));v.onerror=()=>status('Stream incompatible with this browser');
 if(dashKind(c)){s.dashPlayer=createDash(c,v,status);return;}
 if(transportKind(c)){s.tsPlayer=createTransport(c,v,status);return;}
 const isHls=c.kind==='hls'||/\.m3u8(?:$|[?#])/i.test(c.url);
 if(isHls&&!v.canPlayType('application/vnd.apple.mpegurl')){if(!window.Hls?.isSupported()){status('HLS unavailable');return;}s.hls=new Hls({enableWorker:true,capLevelToPlayerSize:true,maxBufferLength:12,maxMaxBufferLength:20,backBufferLength:0});s.hls.on(Hls.Events.MANIFEST_PARSED,play);s.hls.on(Hls.Events.ERROR,(_,d)=>{if(d.fatal)status('HLS stream unavailable: network, CORS or format.');});s.hls.loadSource(c.url);s.hls.attachMedia(v);}else{v.src=c.url;play();}
}
function applyWallAudio(){const all=[video,...wallSlots.map(s=>s.video)];all.forEach(v=>v.muted=true);if(!wallMuted&&all[wallActive])all[wallActive].muted=false;refreshCommandIcons();}
function syncWallHeader(){const c=playing[activeWallIndex()];if(!c)return;if(desktopPairActive)publishRemoteLibrary();$('#playingName').textContent=c.name;updatePlayerArt(c);$('#playerInfo').textContent=c.group+' · '+(activeWallIndex()+1)+' / '+playing.length;$('#playerProgram').textContent=program(c)?.title||t('No program information');$('#lastChannelBtn').disabled=(wallActive?wallSlots[wallActive-1]?.previous:previousWebChannel)<0;$('#playerStatus').textContent=wallActive?wallSlots[wallActive-1].status.textContent:primaryStatus||(video.paused?t('Press Play.'):t('Playing'));}
function selectWall(n){if(n<0||n>wallSlots.length)return;wallActive=n;$('#wallPrimary').dataset.selected=String(n===0);$('#wallPrimarySelect').setAttribute('aria-pressed',String(n===0));for(const s of wallSlots){s.el.dataset.selected=String(n===s.number-1);s.button.setAttribute('aria-pressed',String(n===s.number-1));}if(wallSlots.length)applyWallAudio();syncWallHeader();}
let demoWallLimitTimer;
function dismissDemoWallLimit(){clearTimeout(demoWallLimitTimer);$('#demoWallLimit').hidden=true;}
function showDemoWallLimit(){clearTimeout(demoWallLimitTimer);const notice=$('#demoWallLimit');notice.textContent=t('Four views are not available in the demo. Use the full Zacte Player.');notice.hidden=false;demoWallLimitTimer=setTimeout(dismissDemoWallLimit,4200);}
function setWall(count){if(count===4&&demoMode){showDemoWallLimit();return;}dismissDemoWallLimit();if(![1,2,4].includes(count)||count===wallSlots.length+1)return;if(count>1){captureMovieProgress(true);movieSession=null;applyPicture(0);if(signalGraph)applyAudio(0).catch(()=>{});stopSyncWatch();}if(count===1){const active=activeWallIndex();resetWall();if(active!==pi){previousWebChannel=pi;pi=active;tune();}else{syncWallHeader();updateShowcaseCaption();updateShowcaseEnd();}return;}const candidates=wallChoices();if(candidates.length<count||!wallCompatible(playing[pi])||localVideoUrl||(demoMode&&!showcaseMode))return;
 const active=activeWallIndex();const oldMute=wallSlots.length?wallMuted:video.muted;resetWall();if(active!==pi){pi=active;tune();}wallPreviousMute=oldMute;wallMuted=oldMute;wallStage.dataset.count=String(count);
 const start=candidates.indexOf(pi);for(let i=1;i<count;i++){const el=document.createElement('section');el.className='wall-pane';el.innerHTML='<video controls playsinline muted preload="metadata"></video><div class="wall-meta"><button type="button" class="wall-select"></button><span class="wall-state" role="status"></span><button type="button" class="wall-pick" aria-label="'+e(t('Choose channel'))+'" title="'+e(t('Choose channel'))+'">☷</button></div>';wallStage.append(el);const s={el,video:el.querySelector('video'),button:el.querySelector('button'),status:el.querySelector('.wall-state'),number:i+1,previous:-1,hls:null,generation:0};s.label=s.button;s.button.onclick=()=>selectWall(i);el.querySelector('.wall-pick').dataset.commandIcon='channels';refreshCommandIcons();el.querySelector('.wall-pick').onclick=()=>{selectWall(i);openWebChannels();};s.video.addEventListener('pointerdown',()=>selectWall(i));s.video.addEventListener('volumechange',()=>{if(wallActive!==i&&!s.video.muted)s.video.muted=true;refreshCommandIcons();});wallSlots.push(s);loadWallSlot(s,candidates[(start+i)%candidates.length]);}selectWall(0);updateWallButtons();
}

document.addEventListener('visibilitychange',()=>{if(document.hidden&&wallSlots.length){video.pause();for(const s of wallSlots)s.video.pause();}});

function syncRadioRhythm(playing){const stage=$('#radioStage'),rhythm=stage?.querySelector('.radio-rhythm');if(rhythm)rhythm.dataset.playing=String(playing&&!stage.hidden&&!document.hidden);}
function syncRadioControls(){
 const stage=$('#radioStage');if(!stage||stage.hidden)return;
 const play=$('#radioPlay'),mute=$('#radioMute'),slider=$('#radioVolume'),paused=video.paused||video.ended,silent=video.muted||video.volume===0;
 const icon=paused?'play':'pause',vol=silent?'muted':'volume';
 for(const [b,g,label,pressed] of [[play,icon,t(paused?'Play':'Pause'),!paused],[mute,vol,t(silent?'Unmute':'Mute'),silent]]){if(b.dataset.glyph!==g){b.innerHTML=I(g);b.dataset.glyph=g;}b.setAttribute('aria-label',label);b.title=label;b.setAttribute('aria-pressed',String(pressed));}
 if(document.activeElement!==slider)slider.value=String(video.volume);
 const seek=$('#radioSeek'),duration=Number.isFinite(video.duration)&&video.duration>0?video.duration:0;const podcast=playing[pi]?.media==='podcast';$('#radioTimeline').hidden=!podcast;seek.disabled=!duration||!video.seekable.length;seek.max=String(duration||1);if(document.activeElement!==seek)seek.value=String(video.currentTime||0);const format=s=>{s=Math.max(0,Math.floor(s||0));return Math.floor(s/60)+':'+String(s%60).padStart(2,'0');};$('#radioTime').textContent=format(video.currentTime)+' / '+format(duration);
}
function updateRadioStage(c){
 const stage=$('#radioStage'),art=$('#radioArtwork');if(!stage||!art)return;
 const radio=(isRadio(c)||c.media==='podcast')&&!(demoMode&&!showcaseMode&&!localVideoUrl);
 stage.hidden=!radio;$('#wallPrimary').classList.toggle('radio-mode',radio);dialog.classList.toggle('audio-presentation',radio);video.controls=!radio;art.replaceChildren();
 let rhythm=stage.querySelector('.radio-rhythm');if(!rhythm){rhythm=document.createElement('div');rhythm.className='radio-rhythm';rhythm.setAttribute('aria-hidden','true');for(let i=0;i<9;i++)rhythm.append(document.createElement('span'));stage.append(rhythm);document.addEventListener('visibilitychange',()=>syncRadioRhythm(!video.paused&&!video.ended&&video.readyState>=3&&!video.seeking));}rhythm.dataset.playing='false';
 if(!radio)return;
 syncRadioControls();
 stage.querySelector('small').textContent=c.media==='podcast'?podcastText('PODCAST','PODCAST','بودكاست'):t('WEB RADIO');$('#radioStation').textContent=c.name;$('#radioGroup').textContent=c.group||'';
 const initials=document.createElement('span');initials.textContent=c.name.trim().slice(0,3).toUpperCase();art.append(initials);
 if(c.logo&&/^https:\/\//i.test(c.logo)){const img=new Image();img.alt='';img.decoding='async';img.referrerPolicy='no-referrer';img.onload=()=>{if(img.parentNode===art)initials.hidden=true;};img.onerror=()=>img.remove();art.append(img);img.src=c.logo;}
}
function updatePlayerArt(c){const art=$('#playerArt');if(!art)return;art.replaceChildren();const label=document.createElement('span');label.textContent=c.name.trim().slice(0,3).toUpperCase();art.append(label);if(c.logo&&/^https:\/\//i.test(c.logo)){const img=new Image();img.alt='';img.decoding='async';img.referrerPolicy='no-referrer';img.onload=()=>{if(img.parentNode===art)label.hidden=true;};img.onerror=()=>img.remove();art.append(img);img.src=c.logo;}}

/* Explicit private playback synchronization — original AIO additions AGPL-3.0-only. */
function openPlaybackSync(){
 if(demoMode||!cfg.channels.some(c=>movieEligible(c)||podcastSyncEligible(c))){toast(formCopy('Add an eligible film, series or podcast first.','Ajoutez d’abord un film, une série ou un podcast compatible.'));return;}
 try{ZactePlaybackSync.open({
  fr:ZI18n.language()==='fr',
  media:()=>cfg.channels.filter(c=>movieEligible(c)||podcastSyncEligible(c)).map(c=>({id:c.id,name:c.name})),
  // Local fingerprint only: never transmitted, never derived into a shared key.
  binding:async id=>{const c=channel(id);if(!movieEligible(c)&&!podcastSyncEligible(c))throw Error('media unavailable');const bytes=new TextEncoder().encode(JSON.stringify(['zacte-local-media-v1',c.id,c.url]));return Array.from(new Uint8Array(await crypto.subtle.digest('SHA-256',bytes)),x=>x.toString(16).padStart(2,'0')).join('');},
  snapshot:id=>{const c=channel(id),p=podcastSyncPosition(c);if(p)return {state:'position',...p};const m=moviePosition(c);return m?{state:'position',atMs:Math.round(m.at*1000),durationMs:Math.round(m.duration*1000)}:null;},
  apply:(id,raw)=>{const record=ZacteCheckpointRegister.validate(raw);const c=channel(id);if((!movieEligible(c)&&!podcastSyncEligible(c))||dialog.open)throw Error('media unavailable');
   if(podcastSyncEligible(c)){if(record.state==='cleared')savePodcastPosition(id,0);else{podcastMarks[id]=Math.floor(record.atMs/1000);putPodcastSync(id,{atMs:record.atMs,durationMs:record.durationMs});flushPodcastMarks();}render();return;}
   if(record.state==='cleared'){forgetMovie(id);render();return;}
   if(movieMarks.size>=500&&!movieMarks.has(id)){const old=[...movieMarks].sort((a,b)=>a[1].updated-b[1].updated)[0];if(old)movieMarks.delete(old[0]);}
   movieMarks.set(id,{at:record.atMs/1000,duration:record.durationMs/1000,updated:Date.now()});movieMarksDirty=true;flushMovieMarks();render();
  }
 });}catch{toast(formCopy('Secure synchronization unavailable.','Synchronisation sécurisée indisponible.'));}
}
