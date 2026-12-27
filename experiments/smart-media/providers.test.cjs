'use strict';
const {test}=require('node:test');
const assert=require('node:assert/strict');
const {providers,identify,planPlayback}=require('./providers.cjs');
test('recognizes every configured domain and subdomain without claiming playback',()=>{
 for(const p of providers) for(const host of p.hosts) {
  assert.equal(identify('https://'+host+'/example').id,p.id);
  assert.equal(identify('https://www.'+host+'/example').id,p.id);
  assert.equal(identify('https://'+host+'.example.org/').id,'generic');
  assert.equal(planPlayback('https://'+host+'/example').verified,false);
 }
});
test('YouTube routes to official player, including Shorts',()=>{
 for(const url of ['https://www.youtube.com/watch?v=dQw4w9WgXcQ','https://youtu.be/dQw4w9WgXcQ','https://www.youtube.com/shorts/dQw4w9WgXcQ']) {
  const p=planPlayback(url); assert.equal(p.mode,'official-embed');assert.equal(p.videoId,'dQw4w9WgXcQ');
 }
});
test('hosts retain original page; no conversion into extracted stream',()=>{
 for(const host of ['uqload.vc','uptostream.com','vidoza.net']) assert.equal(planPlayback('https://'+host+'/example').mode,'original-page');
});
test('direct media needs explicit authorization',()=>{
 const url='https://example.org/sample.m3u8';
 assert.equal(planPlayback(url).mode,'original-page');
 assert.equal(planPlayback(url,{directMediaAuthorized:true}).mode,'native-candidate');
 assert.equal(planPlayback('https://youtube.com/sample.mp4',{directMediaAuthorized:true}).mode,'provider-integration-required');
});
test('malformed or unsafe URLs rejected',()=>{
 for(const u of ['javascript:alert(1)','file:///tmp/a','http://example.org','https://user:pass@example.org']) assert.equal(planPlayback(u).mode,'unsupported');
});
