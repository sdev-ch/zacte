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
