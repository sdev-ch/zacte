'use strict';

// Provider recognition is NOT a playback compatibility result.
// Exact domain boundaries; no third-party stream extraction or credential transfer.
const providers = Object.freeze([
  {id:'youtube',name:'YouTube',hosts:['youtube.com','youtu.be','youtube-nocookie.com'],mode:'official-embed'},
  {id:'vimeo',name:'Vimeo',hosts:['vimeo.com'],mode:'official-embed'},
  {id:'dailymotion',name:'Dailymotion',hosts:['dailymotion.com','dai.ly'],mode:'official-embed'},
  {id:'twitch',name:'Twitch',hosts:['twitch.tv'],mode:'official-embed'},
  {id:'uqload',name:'Uqload',hosts:['uqload.vc','uqload.com','uqload.co','uqload.io','uqload.to'],mode:'original-page'},
  {id:'uptostream',name:'Uptostream',hosts:['uptostream.com'],mode:'original-page'},
  {id:'vidoza',name:'Vidoza',hosts:['vidoza.net','vidoza.co'],mode:'original-page'},
  {id:'streamtape',name:'Streamtape',hosts:['streamtape.com'],mode:'original-page'},
  {id:'streamwish',name:'Streamwish',hosts:['streamwish.com','streamwish.to'],mode:'original-page'},
  {id:'filemoon',name:'Filemoon',hosts:['filemoon.sx','filemoon.to'],mode:'original-page'},
  {id:'mixdrop',name:'MixDrop',hosts:['mixdrop.co','mixdrop.to'],mode:'original-page'},
  {id:'doodstream',name:'DoodStream',hosts:['doodstream.com','dood.to'],mode:'original-page'},
  {id:'vidmoly',name:'Vidmoly',hosts:['vidmoly.to'],mode:'original-page'},
  {id:'drive',name:'Google Drive',hosts:['drive.google.com'],mode:'original-page'},
  {id:'archive',name:'Internet Archive',hosts:['archive.org'],mode:'original-page'},
  {id:'facebook',name:'Facebook',hosts:['facebook.com','fb.watch'],mode:'original-page'},
  {id:'instagram',name:'Instagram',hosts:['instagram.com'],mode:'original-page'},
  {id:'tiktok',name:'TikTok',hosts:['tiktok.com'],mode:'original-page'},
  {id:'rumble',name:'Rumble',hosts:['rumble.com'],mode:'original-page'}
].map(p=>Object.freeze({...p,hosts:Object.freeze(p.hosts)})));

function parseUrl(value) {
  try {
    const u = new URL(value);
    return u.protocol==='https:' && !u.username && !u.password ? u : null;
  } catch { return null; }
}
function matches(host,domain) { return host===domain || host.endsWith('.'+domain); }
function identify(value) {
  const u=parseUrl(value);
  if(!u) return null;
  const p=providers.find(p=>p.hosts.some(d=>matches(u.hostname,d)));
  return p || {id:'generic',name:'Web video',mode:'original-page'};
}
function youtubeId(u) {
  let id=null;
  if(matches(u.hostname,'youtu.be')) id=u.pathname.split('/')[1];
  else if(u.pathname==='/watch') id=u.searchParams.get('v');
  else if(/^\/(shorts|live|embed)\//.test(u.pathname)) id=u.pathname.split('/')[2];
  return /^[A-Za-z0-9_-]{11}$/.test(id||'') ? id : null;
}
function planPlayback(value,{directMediaAuthorized=false}={}) {
  const u=parseUrl(value);
  if(!u) return {mode:'unsupported',reason:'invalid-https-url'};
  const p=identify(value);
  // Native routing only for explicitly authorized, independently transferable media.
  // No provider URL is converted into a direct media URL.
  if(p.id==='generic' && directMediaAuthorized && /\.(mp4|webm|m3u8|mpd|mov|mkv)$/i.test(u.pathname)) {
    return {mode:'native-candidate',provider:p.id,url:u.href,verified:false};
  }
  if(p.id==='youtube') {
    const id=youtubeId(u);
    if(id) return {mode:'official-embed',provider:p.id,videoId:id,verified:false,fallback:'original-page'};
  }
  if(p.mode==='official-embed') return {mode:'provider-integration-required',provider:p.id,verified:false,fallback:'original-page'};
  return {mode:'original-page',provider:p.id,verified:false};
}
module.exports={providers,identify,planPlayback};
