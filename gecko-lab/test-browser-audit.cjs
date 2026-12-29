/* SPDX-License-Identifier: GPL-3.0-or-later */
const assert=require("node:assert/strict"),fs=require("node:fs"),path=require("node:path");
const code=n=>fs.readFileSync(path.join(__dirname,"src/main/assets/browser-audit",n),"utf8");
let now=100000,handlers={},out=[],tick,events={},players=[];
const evt=n=>({addListener:fn=>handlers[n]=fn});
const frame="https://fixture.test/frame",source="https://fixture.test/media",alias="https://fixture.test/redirect";
const browser={webRequest:{onBeforeRequest:evt("request"),onBeforeRedirect:evt("redirect"),onHeadersReceived:evt("headers"),onErrorOccurred:evt("error")},runtime:{onMessage:evt("message"),sendNativeMessage:(_,m)=>{out.push(m);return Promise.resolve()},sendMessage:m=>{handlers.message(m,{url:frame,tab:{id:1},frameId:2});return Promise.resolve()}}};
new Function("browser","Date",code("media-formats.js")+"\n"+code("background.js"))(browser,{now:()=>now});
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
handlers.message({kind:"playback",source:direct,decoded:true,progress:true},{url:direct,tab:{id:1},frameId:0});assert.equal(last().directDocument,true);assert.equal(last().visibleDocument,direct);
handlers.message({kind:"playback",source:direct,decoded:true,progress:true},{url:frame,tab:{id:1},frameId:0});assert.equal(last().directDocument,undefined);assert.equal(last().visibleDocument,undefined);
handlers.request({type:"main_frame",tabId:1,frameId:0});
handlers.message({kind:"playback",source:direct,decoded:true,progress:true},{url:direct,tab:{id:1},frameId:0});assert.equal(last().sourceMatched,false);
head(source);head(source,"r",2,404);proof(source);assert.equal(last().sourceMatched,false);
head(source+"?token=private");assert.equal(last().media,true);proof(source+"?token=private");assert.equal(last().sourceMatched,false);
for(const [mime,format] of [["application/vnd.apple.mpegurl","hls"],["audio/x-mpegurl","hls"],["application/dash+xml","dash"],["video/mp2t","transport"],["video/x-flv","flv"],["audio/mpeg","audio"],["video/mp4","video"],["video/iso.segment","fragment"],["application/mp4","fragment"]]){
 const address="https://fixture.test/format/"+format;
 head(address,"format-"+format,2,200,mime);assert.equal(last().format,format);
 proof(address);assert.equal(last().sourceMatched,format!=="fragment");assert.equal(last().format,format==="fragment"?"none":format);
}
head(source);proof(source);assert.equal(last().sourceMatched,true);head(source,"fragment-reclass",2,200,"video/iso.segment");proof(source);assert.equal(last().sourceMatched,false);
head(source);now+=60001;proof(source);assert.equal(last().sourceMatched,false);
handlers.message({kind:"local-playback",decoded:true,progress:true,source:"blob:private"},{url:frame+"?session=private",tab:{id:1},frameId:2});
assert.deepEqual(last(),{kind:"local-playback",decoded:true,progress:true,tabId:1});
const count=out.length;handlers.message({kind:"local-playback",decoded:true,progress:true},{url:"file:///private",tab:{id:1},frameId:2});assert.equal(out.length,count);
const ref="https://sdev-ch.github.io/zacte/demo/aurora.webm",refPage="https://sdev-ch.github.io/zacte/test-media.html";
head(ref);handlers.message({kind:"playback",source:ref,decoded:true,progress:true},{url:refPage,tab:{id:1},frameId:2});assert.equal(last().reference,true);
handlers.message({kind:"playback",source:ref,decoded:true,progress:true},{url:frame,tab:{id:1},frameId:2});assert.equal(last().reference,undefined);
handlers.message({kind:"playback",source:ref,decoded:true,progress:true},{url:refPage});assert.equal(last().sourceMatched,false);assert.equal(last().reference,undefined);
handlers.message({kind:"local-playback",decoded:true,progress:true},{url:frame});assert.equal(last().kind,"local-playback");assert.equal(last().tabId,-1);
assert(out.filter(m=>m.visibleDocument).every(m=>m.visibleDocument===direct&&m.directDocument===true));
const aggregate=out.map(({visibleDocument,...m})=>m);
assert(!JSON.stringify(aggregate).includes("sdev-ch.github.io"));assert(!JSON.stringify(aggregate).includes("fixture.test"));assert(!JSON.stringify(out).includes("private"));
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

// Exercise false playback signals and recovery without inventing wall-clock performance.
function playbackHarness(kind="video"){
 let clock=0,poll,seen=[],listeners={};
 const v={localName:kind,currentTime:0,currentSrc:source,readyState:4,networkState:1,paused:false,muted:true,videoWidth:kind==="audio"?0:320,error:null,seeking:false,playbackRate:1,mediaKeys:null,srcObject:null};
 const doc={createTreeWalker(){let done=false;return{nextNode(){if(done)return null;done=true;return v}}},addEventListener(name,fn){listeners[name]=fn}};
 new Function("document","performance","browser","setInterval",code("playback.js"))(doc,{now:()=>clock},{runtime:{sendMessage:m=>{seen.push({...m,at:clock});return Promise.resolve()}}},fn=>{poll=fn});
 return {v,seen,tick(delta=0,ms=250){clock+=ms;v.currentTime+=delta;poll()},reset(event){listeners[event]({target:v})},proofs(){return seen.filter(m=>m.kind==="playback"||m.kind==="local-playback")}};
}
for(const kind of ["video","audio"]){
 const h=playbackHarness(kind);for(let i=0;i<5;i++)h.tick(.25);
 assert(h.proofs().length>0);assert(h.proofs()[0].at<=1250);
}
for(const mode of ["paused","stalled","seeking","error","no-frame"]){
 const h=playbackHarness();
 if(mode==="paused")h.v.paused=true;
 if(mode==="seeking")h.v.seeking=true;
 if(mode==="error")h.v.error={code:3};
 if(mode==="no-frame")h.v.videoWidth=0;
 for(let i=0;i<16;i++)h.tick(mode==="stalled"?0:.25);
 assert.equal(h.proofs().length,0,mode);
}
const seek=playbackHarness();seek.tick(.25);seek.tick(.25);seek.reset("seeking");seek.tick(40);
 assert.equal(seek.proofs().length,0);for(let i=0;i<4;i++)seek.tick(.25);assert(seek.proofs().length>0);
const changed=playbackHarness();changed.tick(.25);changed.tick(.25);changed.tick(.25);changed.v.currentSrc="https://fixture.test/replacement";changed.tick(.25);assert.equal(changed.proofs().length,0);
for(let i=0;i<4;i++)changed.tick(.25);assert.equal(changed.proofs()[0].source,changed.v.currentSrc);
console.log("PASS: bounded playback confirmation on deterministic clock; audio, pause, stall, seek, errors, missing frame, source replacement");

// DOM-work and message-volume regression: use a deterministic clock and count
// actual TreeWalker construction, not a simulated CPU benchmark.
function inventoryHarness(){
 let clock=0,poll,seen=[],listeners={},walks=0,nodes=[];
 const doc={createTreeWalker(){walks++;let i=0;return{nextNode(){return nodes[i++]||null}}},addEventListener(name,fn){listeners[name]=fn}};
 new Function("document","performance","browser","setInterval",code("playback.js"))(doc,{now:()=>clock},{runtime:{sendMessage:m=>{seen.push(m);return Promise.resolve()}}},fn=>{poll=fn});
 const make=()=>({localName:"video",currentTime:0,currentSrc:source,readyState:4,networkState:1,paused:false,muted:true,videoWidth:320,error:null,seeking:false,playbackRate:1,mediaKeys:null,srcObject:null,isConnected:true});
 return {seen,nodes,make,event(v){listeners.play({target:v})},tick(ms=250){clock+=ms;poll()},walks:()=>walks};
}
const inventory=inventoryHarness(),candidate=inventory.make();
inventory.nodes.push(candidate);
for(let i=0;i<40;i++){candidate.currentTime+=.25;inventory.tick()}
assert.equal(inventory.walks(),5);
assert(inventory.seen.filter(m=>m.kind==="player-state").length<=11);
assert(inventory.seen.some(m=>m.kind==="playback"));
candidate.isConnected=false;const beforeRemoval=inventory.seen.length;
for(let i=0;i<4;i++)inventory.tick();
assert.equal(inventory.seen.length,beforeRemoval);
const eventsOnly=inventoryHarness(),late=eventsOnly.make();
eventsOnly.tick();eventsOnly.event(late);
assert(!eventsOnly.seen.some(m=>m.kind==="playback"));
for(let i=0;i<5;i++){late.currentTime+=.25;eventsOnly.tick()}
assert.equal(eventsOnly.walks(),1);
assert(eventsOnly.seen.some(m=>m.kind==="playback"));
const bounded=inventoryHarness(),many=Array.from({length:80},()=>bounded.make());
for(const v of many)bounded.event(v);
bounded.tick();
assert.equal(bounded.seen.filter(m=>m.kind==="player-state").length,32);
const sparse=playbackHarness();
sparse.tick(.1);
for(let i=0;i<8;i++){sparse.tick(.2);for(let j=0;j<5;j++)sparse.tick(0)}
assert.equal(sparse.proofs().length,0);
console.log("PASS: bounded media inventory, event hints without proof, detached-player cleanup, diagnostic throttling and stall reset");

// Public candidate eligibility is independent of generic format correlation.
const publicPage="https://publisher.test/watch",publicUrl="https://cdn.test/clip.mp4";
const publicHeaders=[{name:"Content-Type",value:"video/mp4"},{name:"Cache-Control",value:"public, max-age=120"},{name:"Access-Control-Allow-Origin",value:"*"}];
function candidateResponse(url=publicUrl,headers=publicHeaders,tabId=3,frameId=0){handlers.headers({url,tabId,frameId,statusCode:200,requestId:"pub",type:"media",responseHeaders:headers});}
function candidateProof({url=publicUrl,page=publicPage,tabId=3,frameId=0,anonymous=true}={}){handlers.message({kind:"playback",source:url,decoded:true,progress:true,anonymousDeclared:anonymous},{url:page,tab:{id:tabId},frameId});return last();}
candidateResponse();assert.equal(candidateProof().publicSource,publicUrl);assert.equal(last().publicPage,publicPage);
for(const options of [{anonymous:false},{tabId:4},{frameId:2},{page:"https://cdn.test/watch"},{page:publicPage+"?session=private"}])assert.equal(candidateProof(options).publicSource,undefined);
for(const extra of [{name:"Cache-Control",value:"private"},{name:"Vary",value:"Cookie"},{name:"Set-Cookie",value:"private=x"},{name:"Access-Control-Allow-Credentials",value:"true"}]){
 candidateResponse(publicUrl,[...publicHeaders,extra]);assert.equal(candidateProof().publicSource,undefined);
}
candidateResponse(publicUrl,publicHeaders.filter(x=>x.name!=="Access-Control-Allow-Origin"));assert.equal(candidateProof().publicSource,undefined);
candidateResponse(publicUrl+"?secret=x");assert.equal(candidateProof({url:publicUrl+"?secret=x"}).publicSource,undefined);
candidateResponse("https://cdn.test/seg.m4s");assert.equal(candidateProof({url:"https://cdn.test/seg.m4s"}).publicSource,undefined);
candidateResponse();handlers.request({type:"main_frame",tabId:3,frameId:0});assert.equal(candidateProof().publicSource,undefined);
console.log("PASS: explicit anonymous public media eligibility, private/cache/CORS exclusion, tab and document scope");

const blobSignals=contentCase("blob:https://fixture.test/test",false);
assert(blobSignals.some(m=>m.kind==="local-playback"&&m.sourceKind==="media-source"));
assert(!blobSignals.some(m=>m.source||m.publicSource));
assert(!contentCase(source,true).some(m=>["playback","local-playback"].includes(m.kind)));
console.log("PASS: MSE playback presence without source export; restricted proof remains excluded");

const beforeNoise=out.length;
for(let i=0;i<5000;i++)head("https://fixture.test/assets/"+i,"noise"+i,2,200,"text/css","stylesheet");
assert.equal(out.length,beforeNoise);
head(source,"real-media",2,200,"video/mp4");assert.equal(out.length,beforeNoise+1);assert.equal(last().media,true);
console.log("PASS: 5000 ordinary successful responses produce no native diagnostic traffic; media response retained");

// Unknown request observations do not become correlated or transferable sources.
const mystery="https://fixture.test/unknown";
head(mystery,"unknown",2,200,"application/octet-stream","media");
assert.equal(last().unknownMedia,true);assert.equal(last().media,false);
proof(mystery);assert.equal(last().sourceMatched,false);assert.equal(last().publicSource,undefined);
const beforeGeneric=out.length;head(mystery,"generic-xhr",2,200,"application/octet-stream","xmlhttprequest");assert.equal(out.length,beforeGeneric);
for(const [mime,format] of [["application/vnd.ms-sstr+xml","smooth"],["application/ogg","ogg"],["video/mpegts","transport"],["video/flv","flv"]]){
 head("https://fixture.test/known/"+format,"known",2,200,mime);assert.equal(last().format,format);
}
// The direct session presence path exposes only a category and progress.
function presenceCase(restricted){
 let clock=0,poll,signals=[];
 const v={localName:"video",currentTime:0,currentSrc:"blob:private",readyState:4,networkState:1,paused:false,muted:true,videoWidth:320,error:null,seeking:false,playbackRate:1,mediaKeys:restricted?{}:null,srcObject:null};
 const doc={createTreeWalker(){let done=false;return{nextNode(){if(done)return null;done=true;return v}}},addEventListener(){}};
 new Function("document","performance","browser","setInterval",code("playback.js"))(doc,{now:()=>clock},{runtime:{sendMessage:()=>Promise.resolve(),sendNativeMessage:(_,m)=>{signals.push(m);return Promise.resolve()}}},fn=>{poll=fn});
 for(let i=0;i<12;i++){clock+=250;v.currentTime+=.25;poll();}
 return signals.filter(m=>m.kind==="local-presence");
}
for(const restricted of [false,true]){
 const signals=presenceCase(restricted);assert(signals.length>=1&&signals.length<=2);
 assert.deepEqual(signals[0],{kind:"local-presence",category:restricted?"restricted":"video",progress:true});
}
const interrupted=playbackHarness();interrupted.tick(.25);
for(let i=0;i<5;i++){interrupted.tick(.25);interrupted.tick(0,1000);}
assert.equal(interrupted.proofs().length,0);
console.log("PASS: unknown binary media observations, additional MIME families, session-only presence, interrupted progression");

// Public extension-independent discovery is a probe candidate only, never the
// legacy cast-ready path. Existing privacy conditions must apply to both paths.
for(const [url,mime] of [["https://cdn.test/resource/735829","video/mp4"],["https://cdn.test/content.php","video/webm"],["https://cdn.test/movie.jpg","video/mp4"],["https://cdn.test/radio","audio/mpeg"],["https://cdn.test/manifest","application/vnd.apple.mpegurl"]]){
 const headers=publicHeaders.map(h=>h.name==="Content-Type"?{...h,value:mime}:h);
 candidateResponse(url,headers);const m=candidateProof({url});
 assert.equal(m.probeSource,url);assert.equal(m.probePage,publicPage);assert.equal(m.publicSource,undefined);
 for(const opts of [{anonymous:false},{tabId:4},{frameId:2},{page:publicPage+"?session=private"}])assert.equal(candidateProof({url,...opts}).probeSource,undefined);
 candidateResponse(url,[...headers,{name:"Set-Cookie",value:"secret=x"}]);assert.equal(candidateProof({url}).probeSource,undefined);
 candidateResponse(url,headers.filter(h=>h.name!=="Access-Control-Allow-Origin"));assert.equal(candidateProof({url}).probeSource,undefined);
 candidateResponse(url,headers);handlers.request({type:"main_frame",tabId:3,frameId:0});assert.equal(candidateProof({url}).probeSource,undefined);
}
for(const mime of ["application/octet-stream","video/iso.segment","text/html"]){
 const url="https://cdn.test/not-independent";candidateResponse(url,publicHeaders.map(h=>h.name==="Content-Type"?{...h,value:mime}:h));
 assert.equal(candidateProof({url}).probeSource,undefined);
}
candidateResponse();assert.equal(candidateProof().publicSource,publicUrl);assert.equal(last().probeSource,undefined);
console.log("PASS: extension-independent public probe candidates, legacy isolation, privacy and navigation gates");

const registry=JSON.parse(fs.readFileSync(path.join(__dirname,"media-formats.json"),"utf8"));
const classify=new Function(code("media-formats.js")+"\nreturn mediaFormat;")();
for(const [family,, ,aliases] of registry.rows)for(const mime of aliases)assert.equal(classify(mime),family);
assert.equal(classify("application/octet-stream"),"none");
assert.equal(classify("video/future-codec"),"video");
assert.equal(classify("audio/future-codec"),"audio");
assert.equal(classify("constructor"),"none");
const revoked=()=>out.filter(m=>m.kind==="source-revoked");
const opaque="https://cdn.test/opaque";
candidateResponse(opaque);assert.equal(candidateProof({url:opaque}).probeSource,opaque);
let rev=revoked().length;
candidateResponse(opaque);assert.equal(revoked().length,rev);
candidateResponse(opaque,[...publicHeaders,{name:"Cache-Control",value:"private"}]);
assert.equal(revoked().length,rev+1);assert.deepEqual(revoked().at(-1),{kind:"source-revoked",tabId:3});
assert.equal(candidateProof({url:opaque}).probeSource,undefined);
candidateResponse(opaque);candidateProof({url:opaque});rev=revoked().length;
handlers.error({url:opaque,tabId:3,frameId:0,requestId:"pub"});
assert.equal(revoked().length,rev+1);
candidateResponse(opaque);candidateProof({url:opaque});rev=revoked().length;
handlers.redirect({url:opaque,redirectUrl:"https://cdn.test/next",tabId:3,frameId:0,requestId:"pub"});
assert.equal(revoked().length,rev+1);
assert.equal(candidateProof({url:opaque}).probeSource,undefined);
console.log("PASS: shared format families, explicit unknown and immediate address-free revocation");

function nativeCandidateCase(src,protectedMedia=false){
 let clock=0,poll,signals=[];
 const v={localName:"video",currentTime:0,currentSrc:src,readyState:4,networkState:1,paused:false,muted:true,videoWidth:320,error:null,seeking:false,playbackRate:1,mediaKeys:protectedMedia?{}:null,srcObject:null};
 const doc={createTreeWalker(){let done=false;return{nextNode(){if(done)return null;done=true;return v}}},addEventListener(){}};
 new Function("document","performance","browser","setInterval",code("playback.js"))(doc,{now:()=>clock},{runtime:{sendMessage:()=>Promise.resolve(),sendNativeMessage:(_,m)=>{signals.push(m);return Promise.resolve()}}},fn=>{poll=fn});
 for(let i=0;i<12;i++){clock+=250;v.currentTime+=.25;poll();}
 return signals.filter(m=>m.kind==="media-candidate");
}
for(const url of ["https://fixture.test/opaque","https://fixture.test/video.php?token=fixture","https://cdn.test/video.mp4"]){
 const seen=nativeCandidateCase(url);assert(seen.length>=1);assert.equal(seen[0].source,url);
}
for(const url of ["blob:https://fixture.test/media","https://u:p@fixture.test/video","https://fixture.test/video#private"])assert.equal(nativeCandidateCase(url).length,0);
assert.equal(nativeCandidateCase("https://fixture.test/opaque",true).length,0);
console.log("PASS: session-bound direct media candidate independent of anonymous/CORS policy, no automatic transfer");

(async()=>{
 const manifest="https://fixture.test/adaptive?token=fixture";
 head(manifest,"manifest-query",2,200,"application/vnd.apple.mpegurl","xmlhttprequest");
 head("https://fixture.test/fragment","segment",2,200,"video/iso.segment","xmlhttprequest");
 const query=(frameId=2,tabId=1)=>handlers.message({kind:"manifest-candidates",progress:true},{url:frame,tab:{id:tabId},frameId});
 assert((await query()).some(x=>x.source===manifest&&x.format==="hls"));
 assert(!(await query()).some(x=>x.source.endsWith("/fragment")));
 assert(!(await query(3)).some(x=>x.source===manifest));
 assert(!(await query(2,2)).some(x=>x.source===manifest));
 handlers.error({url:manifest,tabId:1,frameId:2,requestId:"manifest-query"});
 assert(!(await query()).some(x=>x.source===manifest));
 head(manifest,"again",2,200,"application/vnd.apple.mpegurl","xmlhttprequest");
 handlers.request({type:"sub_frame",tabId:1,frameId:2});
 assert(!(await query()).some(x=>x.source===manifest));
 console.log("PASS: adaptive manifest candidates, query preservation, frame/tab isolation and invalidation");
})().catch(e=>{console.error(e);process.exitCode=1;});

// Local fixture query is synthetic; real HTTPS query handling remains unchanged.
assert(nativeCandidateCase("http://127.0.0.1:12345/opaque?fixture=local").some(m=>m.source==="http://127.0.0.1:12345/opaque?fixture=local"));
assert.equal(nativeCandidateCase("http://127.0.0.1:12345/opaque?fixture=wrong").length,0);
console.log("PASS: controlled query-bearing media candidate");

(async()=>{
 const controlled="http://127.0.0.1:12345/streams/dash/entry";
 head(controlled,"mse-fixture",2,200,"application/dash+xml","xmlhttprequest");
 head("http://127.0.0.1:12345/elsewhere","non-fixture",2,200,"application/dash+xml","xmlhttprequest");
 const rows=await handlers.message({kind:"manifest-candidates",progress:true},{url:frame,tab:{id:1},frameId:2});
 assert(rows.some(x=>x.source===controlled));assert(!rows.some(x=>x.source.endsWith("/elsewhere")));
 console.log("PASS: controlled DASH loopback fixture candidate, no arbitrary HTTP expansion");
})().catch(e=>{console.error(e);process.exitCode=1;});
