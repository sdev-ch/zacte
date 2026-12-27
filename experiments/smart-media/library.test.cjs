const {test}=require('node:test');
const assert=require('node:assert/strict');
const {normalizeMedia,upsert,progress,playbackTarget}=require('./library.cjs');
test('direct playback and deduplication',()=>{let items=upsert([],{mediaUrl:'https://example.org/movie.mp4',title:'Movie',kind:'film'});items=progress(items,items[0].id,25,100);items=upsert(items,{mediaUrl:'https://example.org/movie.mp4',title:'Movie'});assert.equal(items.length,1);assert.equal(items[0].position,25);assert.equal(playbackTarget(items[0]).mode,'native');});
test('temporary stream falls back to original page',()=>{const x=normalizeMedia({pageUrl:'https://example.org/watch/1',mediaUrl:'https://example.org/movie.mp4?token=secret'});assert.equal(x.mediaUrl,null);assert.equal(playbackTarget(x).mode,'web');});
test('reject unsafe or temporary-only sources',()=>{for(const x of [{pageUrl:'javascript:alert(1)'},{pageUrl:'https://example.org/?token=secret'},{mediaUrl:'https://user:pass@example.org/movie.mp4'},{mediaUrl:'https://example.org/movie.mp4?token=secret'}])assert.throws(()=>normalizeMedia(x));});
