'use strict';
// Portable library core. No credentials or transient stream URLs are persisted.
const http = value => { try { const u=new URL(value); return u.protocol==='https:' && !u.username && !u.password ? u : null; } catch { return null; } };
function normalizeMedia(input) {
  const page=http(input.pageUrl);
  const direct=http(input.mediaUrl);
  const permanent=direct && !direct.search && /\.(mp4|webm|m3u8|mpd|mkv|mov)$/i.test(direct.pathname);
  if (!page && !permanent) throw new TypeError('A valid HTTPS source is required');
  // Query-bearing page URLs may contain session secrets: refuse persistence.
  const safePage=page && !page.search && !page.hash ? page.href : null;
  if (!safePage && !permanent) throw new TypeError('No durable source');
  const mediaUrl=permanent ? direct.origin+direct.pathname : null;
  const pageUrl=safePage;
  return {id:mediaUrl || pageUrl,title:String(input.title||'Untitled media').trim().slice(0,200)||'Untitled media',kind:['film','series','video'].includes(input.kind)?input.kind:'video',pageUrl,mediaUrl,position:0,duration:0,addedAt:Date.now()};
}
function upsert(entries,input) {
  const item=normalizeMedia(input), old=entries.find(e=>e.id===item.id);
  return [{...item,...(old?{position:old.position,duration:old.duration,addedAt:old.addedAt}: {})},...entries.filter(e=>e.id!==item.id)];
}
function progress(entries,id,position,duration) {
  if(!Number.isFinite(position)||!Number.isFinite(duration)||position<0||duration<=0) return entries;
  return entries.map(e=>e.id===id?{...e,position:Math.min(position,duration),duration}:e);
}
function playbackTarget(item) { return item.mediaUrl?{mode:'native',url:item.mediaUrl}:{mode:'web',url:item.pageUrl}; }
module.exports={normalizeMedia,upsert,progress,playbackTarget};
