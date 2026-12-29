/* SPDX-License-Identifier: GPL-3.0-or-later */
'use strict';
const assert=require('node:assert/strict'),fs=require('node:fs'),vm=require('node:vm');
const source=fs.readFileSync('web/app.js','utf8');
const start=source.indexOf('let castPlaybackProof=null;'),end=source.indexOf('function bindPrimary(v){',start);
assert(start>=0&&end>start);
function harness(url){
 let now=0,receipts=[],callbacks=[];
 const v={currentTime:0,readyState:4,videoWidth:0,webkitAudioDecodedByteCount:0,paused:false,seeking:false,ended:false,error:null,playbackRate:1,requestVideoFrameCallback(fn){callbacks.push(fn)}};
 const ctx=vm.createContext({performance:{now:()=>now},trackedDesktopCast:'id1',video:v,playing:[{id:'cast-session',url}],pi:0,reportDesktopCast(id,state){receipts.push([id,state])}});
 vm.runInContext(source.slice(start,end),ctx);
 const run=s=>vm.runInContext(s,ctx);
 return {v,receipts,callbacks,begin(){run('beginCastProof(video)')},tick(n=4){for(let i=0;i<n;i++){now+=250;v.currentTime+=.25;run('sampleCastProof(video)')}},switchId(){ctx.trackedDesktopCast='id2';run('beginCastProof(video)')},reset(){run('resetCastProgress(video)')}};
}
const delayed=harness('https://receiver.test/fixture/video.mp4');
delayed.v.webkitAudioDecodedByteCount=1000;delayed.begin();delayed.tick();
assert.deepEqual(delayed.receipts,[],'audio data before video must not confirm video');
delayed.v.videoWidth=320;delayed.tick(1);assert.equal(delayed.callbacks.length,1);
delayed.tick(2);assert.equal(delayed.callbacks.length,1);assert.deepEqual(delayed.receipts,[]);
delayed.callbacks.shift()();delayed.tick(1);assert.deepEqual(delayed.receipts,[['id1','frame'],['id1','playing']]);
const audio=harness('https://receiver.test/fixture/radio.mp3');
audio.begin();audio.tick();assert.deepEqual(audio.receipts,[],'time alone is not audio decode');
audio.v.webkitAudioDecodedByteCount=1000;audio.tick(1);assert.deepEqual(audio.receipts,[['id1','playing']]);
const stale=harness('https://receiver.test/fixture/video.mp4');stale.v.videoWidth=320;stale.begin();const old=stale.callbacks.shift();stale.switchId();old();assert.deepEqual(stale.receipts,[]);stale.callbacks.shift()();stale.tick();assert.deepEqual(stale.receipts,[['id2','frame'],['id2','playing']]);
const paused=harness('https://receiver.test/fixture/radio.mp3');paused.v.webkitAudioDecodedByteCount=1000;paused.begin();paused.v.paused=true;paused.tick();assert.deepEqual(paused.receipts,[]);paused.v.paused=false;paused.tick();assert.deepEqual(paused.receipts,[['id1','playing']]);
console.log('PASS: receiver delayed video frame, actual audio decode requirement, stale callback isolation and pause');
