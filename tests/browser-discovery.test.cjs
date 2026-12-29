'use strict';
const test=require('node:test'),assert=require('node:assert/strict'),vm=require('node:vm'),fs=require('node:fs');
const script=fs.readFileSync('android/browser/src/main/assets/discover.js','utf8');
const node=(tag,url,extra={})=>({tagName:tag,currentSrc:url,getAttribute:key=>key==='src'?url:null,querySelectorAll:()=>[],...extra});
test('only public direct candidates, no DRM or credential URLs',()=>{const media=[node('VIDEO','https://media.example/a.m3u8'),node('AUDIO','https://media.example/radio.mp3'),node('VIDEO','https://media.example/protected.mp4',{mediaKeys:{}}),node('VIDEO','blob:https://media.example/a'),node('VIDEO','https://user:pass@media.example/a.mp4')];const links=[{href:'https://media.example/a.m3u8',textContent:'duplicate'},{href:'https://media.example/b.webm',textContent:'public'},{href:'https://media.example/watch',textContent:'page'}];const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='video,audio'?media:links};const rows=vm.runInNewContext(script,{document,URL});assert.deepEqual(Array.from(rows,r=>r.url),['https://media.example/a.m3u8','https://media.example/radio.mp3','https://media.example/b.webm']);assert.equal(rows[1].kind,'radio');});
test('bounded discovery',()=>{const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='video,audio'?[]:Array.from({length:100},(_,i)=>({href:'https://media.example/'+i+'.mp4'}))};assert.equal(vm.runInNewContext(script,{document,URL}).length,60);});

test('exact selected player URL takes precedence over declared and unrelated links',()=>{
 const video=node('VIDEO','https://media.example/selected.m3u8',{paused:false,getAttribute:k=>k==='src'?'https://media.example/other.mp4':null,querySelectorAll:()=>[{src:'https://media.example/alternative.mp4'}]});
 const declared=node('VIDEO','',{getAttribute:k=>k==='src'?'https://media.example/declared.mp4':null});
 const blob=node('VIDEO','blob:https://media.example/x',{getAttribute:k=>k==='src'?'https://media.example/not-selected.mp4':null});
 const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='video,audio'?[declared,blob,video]:[{href:'https://media.example/trailer.mp4'}]};
 const rows=vm.runInNewContext(script,{document,URL});
 assert.deepEqual(Array.from(rows,r=>r.url),['https://media.example/selected.m3u8','https://media.example/declared.mp4','https://media.example/trailer.mp4']);
 assert.equal(rows[0].origin,'player');assert.equal(rows[0].selected,true);assert.equal(rows[1].selected,false);
});
test('multiple selected players stay distinguishable',()=>{const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='video,audio'?[node('VIDEO','https://media.example/one.mp4'),node('VIDEO','https://media.example/two.mp4')]:[]};assert.equal(vm.runInNewContext(script,{document,URL}).filter(r=>r.selected&&r.kind==='video').length,2);});

test('same-origin embedded video and public media metadata',()=>{const child={querySelectorAll:s=>s==='video,audio'?[node('VIDEO','https://media.example/embedded.m3u8')]:[]};const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='iframe'?[{contentDocument:child}]:s.startsWith('meta')?[{content:'https://media.example/public.mp4',getAttribute:()=> 'og:video:url'}]:[]};const rows=vm.runInNewContext(script,{document,URL});assert.deepEqual(Array.from(rows,r=>r.url),['https://media.example/embedded.m3u8','https://media.example/public.mp4']);});
test('observed public manifest is not a selected player, protected player suppresses observation',()=>{const performance={getEntriesByType:()=>[{name:'https://media.example/live.m3u8'}]};let media=[];const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='video,audio'?media:[]};let rows=vm.runInNewContext(script,{document,URL,performance});assert.equal(rows[0].origin,'observed');assert.equal(rows[0].selected,false);media=[node('VIDEO','blob:https://media.example/1',{mediaKeys:{}})];assert.equal(vm.runInNewContext(script,{document,URL,performance}).length,0);});

test('open shadow root and relative embedded source are discoverable',()=>{const media=node('VIDEO','',{ownerDocument:{baseURI:'https://media.example/nested/'},getAttribute:k=>k==='src'?'movie.mp4':null});const root={querySelectorAll:s=>s==='video,audio'?[media]:[]};const document={baseURI:'https://media.example/',title:'Fixture',querySelectorAll:s=>s==='*'?[{shadowRoot:root}]:[]};assert.equal(vm.runInNewContext(script,{document,URL})[0].url,'https://media.example/nested/movie.mp4');});


test('cross-origin embedded player is identified as a browser page, not a transferable iframe',()=>{
 const document={URL:'https://publisher.example/watch/film',baseURI:'https://publisher.example/',title:'Film',querySelectorAll:s=>s==='iframe[src]'?[{src:'https://www.youtube.com/embed/abcdefghijk',hasAttribute:()=>true}]:[]};
 const rows=vm.runInNewContext(script,{document,URL});
 assert.equal(rows.length,1);assert.equal(rows[0].origin,'browser-page');assert.equal(rows[0].url,document.URL);assert.equal(rows[0].selected,false);
});
test('protected media may be bookmarked by page but is not a Cast candidate',()=>{
 const document={URL:'https://publisher.example/watch/film',baseURI:'https://publisher.example/',title:'Film',querySelectorAll:s=>s==='video,audio'?[node('VIDEO','blob:https://publisher.example/123',{mediaKeys:{}})]:[]};
 const rows=vm.runInNewContext(script,{document,URL});
 assert.equal(rows.length,1);assert.equal(rows[0].origin,'browser-page');assert.equal(rows[0].url,document.URL);
});
test('known provider page is a browser-only candidate, not an invented stream',()=>{
 const document={URL:'https://www.youtube.com/watch?v=abcdefghijk',baseURI:'https://www.youtube.com/',title:'Video',querySelectorAll:()=>[]};
 const rows=vm.runInNewContext(script,{document,URL});
 assert.equal(rows.length,1);assert.equal(rows[0].origin,'browser-page');
});

test('explicit MPEG-TS stream candidates do not collect HLS transport segments',()=>{
 const document={baseURI:'https://media.example/',title:'Live TV',querySelectorAll:s=>s==='a[href]'?[{href:'https://media.example/live.ts?channel=1'},{href:'https://media.example/channel.m2ts'}]:[]};
 const performance={getEntriesByType:()=>[{name:'https://media.example/segment001.ts'},{name:'https://media.example/part.m4s'},{name:'https://media.example/live.m3u8'}]};
 const rows=vm.runInNewContext(script,{document,URL,performance});
 assert.equal(rows.length,3);assert.equal(rows.filter(x=>x.format==='mpeg-ts').length,2);assert.equal(rows.some(x=>x.url.endsWith('segment001.ts')),false);assert.equal(rows.some(x=>x.format==='hls'),true);
});
test('FLV, MPEG-PS, and declared MIME-only sources are recognized',()=>{
 const links=[{href:'https://media.example/live.flv'},{href:'https://media.example/movie.mpeg'},{href:'https://media.example/channel',type:'video/mp2t'},{href:'https://media.example/manifest',type:'application/dash+xml'},{href:'https://media.example/audio',type:'audio/mpeg'},{href:'https://media.example/page',type:'text/html'}];
 const document={baseURI:'https://media.example/',title:'Media',querySelectorAll:s=>s==='a[href]'?links:[]};
 const rows=vm.runInNewContext(script,{document,URL});assert.deepEqual(Array.from(rows,x=>x.format),['flv','video','mpeg-ts','dash','audio']);
});

test('explicit public embedded media is a direct candidate, never an auto-selected source',()=>{
 const frames=[{src:'https://media.example/film.mp4',hasAttribute:()=>true},{src:'https://media.example/private.mp4?token=private',hasAttribute:()=>true},{src:'https://media.example/watch',hasAttribute:()=>true}];
 const document={URL:'https://publisher.example/watch',baseURI:'https://publisher.example/',title:'Authorized sample',querySelectorAll:s=>s==='iframe[src]'?frames:[]};
 const rows=vm.runInNewContext(script,{document,URL});
 const direct=rows.filter(x=>x.origin==='embedded-link');assert.equal(direct.length,1);assert.equal(direct[0].url,'https://media.example/film.mp4');assert.equal(direct[0].selected,false);
 assert.equal(rows.some(x=>x.url.includes('token=')),false);assert.equal(rows.some(x=>x.url==='https://media.example/watch'),false);
});

test('completed response MIME reveals extensionless progressive media, rejects HTML and failed requests',()=>{
 const child={querySelectorAll:()=>[],defaultView:{performance:{getEntriesByType:()=>[{name:'https://cdn.example/video',contentType:'video/mp4',responseStatus:200},{name:'https://cdn.example/radio',contentType:'audio/mpeg',responseStatus:206}]}}};
 const document={baseURI:'https://publisher.example/',title:'Fixture',querySelectorAll:s=>s==='iframe'?[{contentDocument:child}]:[]};
 const performance={getEntriesByType:()=>[{name:'https://cdn.example/error.m3u8',responseStatus:403},{name:'https://cdn.example/login.mpd',contentType:'text/html',responseStatus:200},{name:'https://cdn.example/chunk-123.mp4',contentType:'video/mp4'},{name:'https://cdn.example/stream.ts',contentType:'video/mp2t'},{name:'https://cdn.example/playlist.m3u8',contentType:'application/vnd.apple.mpegurl',responseStatus:200}]};
 const rows=vm.runInNewContext(script,{document,URL,performance});
 assert.deepEqual(Array.from(rows,r=>r.url),['https://cdn.example/playlist.m3u8','https://cdn.example/video','https://cdn.example/radio']);
 assert.equal(rows.every(r=>r.origin==='observed'&&!r.selected),true);
});

test('ordinary MSE is not itself DRM: independent public manifest may be offered',()=>{
 const document={URL:'https://publisher.example/watch',baseURI:'https://publisher.example/',title:'MSE fixture',querySelectorAll:s=>s==='video,audio'?[node('VIDEO','blob:https://publisher.example/123')]:[]};
 const performance={getEntriesByType:()=>[{name:'https://cdn.example/live.m3u8',contentType:'application/vnd.apple.mpegurl',responseStatus:200}]};
 const rows=vm.runInNewContext(script,{document,URL,performance});assert.equal(rows[0].url,'https://cdn.example/live.m3u8');assert.equal(rows[0].selected,false);assert.equal(rows.some(r=>r.url.startsWith('blob:')),false);
});

test('frame auditor measures real progress and aggregates response evidence without leaking timeline URLs',()=>{
 const source=fs.readFileSync('android/browser/src/main/assets/frame-audit.js','utf8'),reports=[],tasks=[],events={};
 let tick;const v={tagName:'VIDEO',currentSrc:'https://media.example/clip.mp4',currentTime:0,readyState:3,videoWidth:320,paused:false};
 const doc={querySelectorAll:()=>[v],addEventListener:(name,fn)=>events[name]=fn};
 const performance={getEntriesByType:()=>[
 {contentType:'video/mp4',responseStatus:200,name:'https://media.example/private?token=secret'},
 {contentType:'video/mp2t',responseStatus:200},{contentType:'video/mp4',responseStatus:403},{contentType:''}]};
 vm.runInNewContext(source,{location:{protocol:'https:'},window:{ZapMediaAudit:{postMessage:x=>reports.push(JSON.parse(x))}},crypto:{getRandomValues:a=>a.fill(1)},document:doc,performance,URL,setTimeout:fn=>(tasks.push(fn),1),setInterval:fn=>(tick=fn,1)});
 tasks.shift()();assert.equal(reports[0].playing,1);assert.equal(reports[0].progressing,0);
 v.currentTime=1;tick();tasks.shift()();assert.equal(reports[1].progressing,1);
 assert.equal(reports[1].responseMedia,1);assert.equal(reports[1].responseFragments,1);assert.equal(reports[1].responseErrors,1);assert.equal(reports[1].responseUnknown,1);
 assert.equal(JSON.stringify(reports).includes('token=secret'),false);
 v.currentSrc='https://media.example/clip.mp4?token=private';tick();tasks.shift()();assert.equal(reports[2].urls.length,0);
 v.currentSrc='https://media.example/clip.mp4';events.encrypted({target:v});tasks.shift()();assert.equal(reports[3].restricted,1);assert.equal(reports[3].urls.length,0);
});
