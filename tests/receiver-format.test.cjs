/* SPDX-License-Identifier: GPL-3.0-or-later */
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const source=fs.readFileSync('web/app.js','utf8');
const start=source.indexOf(' function castMime('),end=source.indexOf(' function receiveDesktopCast(',start);
assert(start>=0&&end>start);
const ctx=vm.createContext({TextDecoder,Uint8Array,URL,AbortController,setTimeout,clearTimeout});
vm.runInContext(source.slice(start,end),ctx);
assert.equal(ctx.castMime('application/vnd.apple.mpegurl; charset=UTF-8'),'hls');
assert.equal(ctx.castMime('application/dash+xml'),'dash');
assert.equal(ctx.castMime('audio/mpeg'),'audio');
assert.equal(ctx.castMime('application/octet-stream'),null);
const prefix=s=>ctx.castPrefix(new TextEncoder().encode(s));
assert.equal(prefix('#EXTM3U\n#EXT-X-VERSION:3\n'),'hls');
assert.equal(prefix('<?xml version="1.0"?><MPD type="dynamic">'),'dash');
assert.equal(prefix('<html>not media</html>'),'invalid');
assert.equal(prefix('#EXTM3U\n#EXTINF:radio'),null);
(async()=>{
 let calls=0,cancels=0;
 ctx.fetch=async(url,options)=>{calls++;assert.equal(options.credentials,'omit');assert.equal(options.redirect,'error');return {ok:true,headers:{get:()=> 'application/octet-stream'},body:{getReader:()=>({read:async()=>({done:false,value:new TextEncoder().encode('#EXTM3U\n#EXT-X-VERSION:3\n')}),cancel:async()=>{cancels++}})}}};
 assert.equal(await ctx.probeCastSource('https://example.test/live'),'hls');
 assert.equal(calls,1);assert.equal(cancels,1);
 assert.equal(await ctx.probeCastSource('https://example.test/live?token=x'),'auto');assert.equal(calls,1);
 console.log('PASS: receiver independent MIME/prefix classification, bounded probe cleanup and private URL exclusion');
})().catch(e=>{console.error(e);process.exitCode=1});
