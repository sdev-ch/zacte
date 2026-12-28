/* SPDX-License-Identifier: GPL-3.0-or-later */
const assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path");
const code=n=>fs.readFileSync(path.join(__dirname,"src/main/assets/browser-audit",n),"utf8");
let now=100000,handlers={},out=[],tick,events={},players=[];
const evt=n=>({addListener:fn=>handlers[n]=fn});
const frame="https://fixture.test/frame",source="https://fixture.test/media",alias="https://fixture.test/redirect";
const browser={webRequest:{onBeforeRequest:evt("request"),onBeforeRedirect:evt("redirect"),onHeadersReceived:evt("headers"),onErrorOccurred:evt("error")},runtime:{onMessage:evt("message"),sendNativeMessage:(_,m)=>{out.push(m);return Promise.resolve()},sendMessage:m=>{handlers.message(m,{url:frame,tab:{id:1},frameId:2});return Promise.resolve()}}};
new Function("browser","Date",code("background.js"))(browser,{now:()=>now});
const head=(url,id="r",frameId=2,statusCode=200,mime="video/mp4",type="media")=>handlers.headers({url,tabId:1,frameId,statusCode,requestId:id,type,responseHeaders:[{name:"Content-Type",value:mime}]});
const proof=(url,frameId=2)=>handlers.message({kind:"playback",source:url,decoded:true,progress:true},{url:frame,tab:{id:1},frameId});
const last=()=>out.at(-1);
head(source);proof(source);assert.equal(last().sourceMatched,true);assert.equal(last().tabId,1);
handlers.message({kind:"playback",source,decoded:true,progress:true},{url:frame,tab:{id:2},frameId:2});assert.equal(last().tabId,2);assert.equal(last().sourceMatched,false);
proof(source,3);assert.equal(last().sourceMatched,false);
proof("https://fixture.test/decoy");assert.equal(last().sourceMatched,false);
handlers.redirect({url:alias,redirectUrl:source,tabId:1,frameId:2,requestId:"chain"});head(source,"chain");proof(alias);assert.equal(last().sourceMatched,true);
// A failed destination must invalidate its aliases; a later HTML response must
// not preserve a stale media match, even when the HTTP status is 200.
head(source,"r",2,404);proof(alias);assert.equal(last().sourceMatched,false);
handlers.redirect({url:alias,redirectUrl:source,tabId:1,frameId:2,requestId:"chain2"});head(source,"chain2");proof(alias);assert.equal(last().sourceMatched,true);
head(source,"r",2,200,"text/html");proof(alias);assert.equal(last().sourceMatched,false);
handlers.redirect({url:alias,redirectUrl:source,tabId:1,frameId:2,requestId:"chain3"});head(source,"chain3");handlers.error({url:source,tabId:1,frameId:2,requestId:"chain3"});proof(alias);assert.equal(last().sourceMatched,false);
head(source);handlers.message({kind:"playback",source,decoded:true,progress:false},{url:frame,tab:{id:1},frameId:2});assert.equal(last().sourceMatched,false);
handlers.request({type:"sub_frame",tabId:1,frameId:2});proof(source);assert.equal(last().sourceMatched,false);
const direct="https://fixture.test/public.webm";
head(direct,"document",0,200,"video/webm","main_frame");
handlers.message({kind:"playback",source:direct,decoded:true,progress:true},{url:direct,tab:{id:1},frameId:0});assert.equal(last().directDocument,true);
handlers.message({kind:"playback",source:direct,decoded:true,progress:true},{url:frame,tab:{id:1},frameId:0});assert.equal(last().directDocument,undefined);
handlers.request({type:"main_frame",tabId:1,frameId:0});
handlers.message({kind:"playback",source:direct,decoded:true,progress:true},{url:direct,tab:{id:1},frameId:0});assert.equal(last().sourceMatched,false);
head(source);head(source,"r",2,404);proof(source);assert.equal(last().sourceMatched,false);
head(source+"?token=private");assert.equal(last().media,true);proof(source+"?token=private");assert.equal(last().sourceMatched,false);
head(source);now+=60001;proof(source);assert.equal(last().sourceMatched,false);
handlers.message({kind:"local-playback",decoded:true,progress:true,source:"blob:private"},{url:frame+"?session=private",tab:{id:1},frameId:2});
assert.deepEqual(last(),{kind:"local-playback",decoded:true,progress:true,tabId:1});
const count=out.length;handlers.message({kind:"local-playback",decoded:true,progress:true},{url:"file:///private",tab:{id:1},frameId:2});assert.equal(out.length,count);
const ref="https://sdev-ch.github.io/zacte/demo/aurora.webm",refPage="https://sdev-ch.github.io/zacte/test-media.html";
head(ref);handlers.message({kind:"playback",source:ref,decoded:true,progress:true},{url:refPage,tab:{id:1},frameId:2});assert.equal(last().reference,true);
handlers.message({kind:"playback",source:ref,decoded:true,progress:true},{url:frame,tab:{id:1},frameId:2});assert.equal(last().reference,undefined);
handlers.message({kind:"playback",source:ref,decoded:true,progress:true},{url:refPage});assert.equal(last().sourceMatched,false);assert.equal(last().reference,undefined);
handlers.message({kind:"local-playback",decoded:true,progress:true},{url:frame});assert.equal(last().kind,"local-playback");assert.equal(last().tabId,-1);
assert(!JSON.stringify(out).includes("sdev-ch.github.io"));assert(!JSON.stringify(out).includes("fixture.test"));assert(!JSON.stringify(out).includes("private"));
console.log("PASS: production browser exact identity, frame isolation, redirects, navigation, HTTP errors, private URL exclusion and expiry");

/* Exercise the actual content script with a controlled advancing HTML5 player. */
function contentCase(src,restricted=false){
 let clock=0,poll,seen=[];
 const v={localName:"video",currentTime:0,currentSrc:src,readyState:4,networkState:1,paused:false,muted:true,videoWidth:320,error:null,seeking:false,playbackRate:1,mediaKeys:restricted?{}:null,srcObject:null};
 const doc={createTreeWalker(){let done=false;return{nextNode(){if(done)return null;done=true;return v}}},addEventListener(){}};
 new Function("document","performance","browser","setInterval",code("playback.js"))(doc,{now:()=>clock},{runtime:{sendMessage:m=>{seen.push(m);return Promise.resolve()}}},fn=>{poll=fn});
 for(let k=0;k<9;k++){clock+=250;v.currentTime+=.25;poll()}
 return seen;
}
assert(contentCase(source).some(m=>m.kind==="playback"));
for(const src of ["blob:https://fixture.test/private","https://fixture.test/media?token=private"]){
 const m=contentCase(src);
 assert(m.some(x=>x.kind==="local-playback"));assert(!m.some(x=>x.kind==="playback"));
 assert(!JSON.stringify(m).includes("private"));
}
assert(!contentCase(source,true).some(m=>["playback","local-playback"].includes(m.kind)));
console.log("PASS: actual content-script progression, non-exportable local playback and restricted media exclusion");
