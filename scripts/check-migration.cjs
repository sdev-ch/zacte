/* SPDX-License-Identifier: GPL-3.0-or-later */
'use strict';
const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
const read=p=>fs.readFileSync(path.resolve(__dirname,'..',p),'utf8');
const expect=(p,s)=>assert(read(p).includes(s),p+' missing '+s);
for(const p of ['site/index.html','web/index.html','site/docs/index.html','extension/popup.html']){
 const s=read(p);assert(!s.includes('sdev-ch.github.io/zapnoria')&&!s.includes('github.com/sdev-ch/zapnoria'),p+' obsolete public URL');
 assert(!/<title>[^<]*Zapnoria/i.test(s),p+' obsolete title');
}
expect('web/app.js','<div class="wordmark">Zacte</div>');
assert(!read('site/index.html').includes('ZAC<span>TE</span>'));
assert(!read('web/app.js').includes('ZAC<span>TE</span>'));
expect('web/app.js',"localStorage.getItem('zapnoria-prefs')");
expect('android/app/src/main/AndroidManifest.xml','android:label="Zacte Player"');
expect('android/app/src/main/AndroidManifest.xml','android:scheme="zapnoria"');
expect('android/remote/src/main/AndroidManifest.xml','android:label="Zacte Remote"');
expect('desktop/main.cjs',"zapnoria://app/index.html");
expect('desktop/main.cjs',"app.getPath('appData'),'Zapnoria'");
expect('extension/popup.js','ZAPNORIA:PAIR:1:');
const ext=JSON.parse(read('extension/manifest.json'));
assert.equal(ext.name,'Zacte Cast');
assert.deepEqual(ext.permissions,['activeTab','scripting','declarativeNetRequest','storage']);
assert(!ext.host_permissions&&!ext.background,'extension permissions unexpectedly widened');
for(const flag of ['contextIsolation: true','sandbox: true','nodeIntegration: false','webSecurity: true','webviewTag: false'])expect('desktop/main.cjs',flag);
for(const p of ['site/index.html','web/index.html']){
 expect(p,"default-src 'self'");expect(p,"script-src 'self'");expect(p,"object-src 'none'");expect(p,"base-uri 'none'");
}
expect('.github/workflows/build.yml','permissions:\n  contents: read');
expect('.github/workflows/zacte-browser-public.yml','permissions:\n  contents: read\n  actions: read');
for(const name of fs.readdirSync(path.resolve(__dirname,'../.github/workflows')).filter(x=>/\.ya?ml$/.test(x)))assert(!/^\s*pull_request_target\s*:/m.test(read('.github/workflows/'+name)),name+' unexpected elevated PR trigger');
console.log('PASS: visible identity, legacy compatibility, extension permission boundary, Electron isolation, CSP and workflow privilege baseline');

// The identity mark is exactly one ordinary Z, not a play/cast illustration.
const brandGlyph='M37 30H91V40L51 88H91V98H37V88L77 40H37Z';
for(const file of ['web/icon.svg','web/zacte-banner.svg','web/index.html','android/app/src/main/res/drawable/icon.xml','android/browser/src/main/res/drawable/browser_icon.xml','android/remote/src/main/res/drawable/remote_icon.xml'])expect(file,brandGlyph);
assert(!read('site/index.html').includes('class="freedom-mark"'));
assert.equal((read('web/icon.svg').match(/<path /g)||[]).length,1);
console.log('PASS: one plain Z identity across Web and Android');

// Public browser revision and legacy download links are audited separately.
for(const p of ["site/index.html","site/docs/index.html","Downloads-Preview.html","Zapnoria-Preview.html"]){const html=read(p);assert(!/<(?:title|h1|h2|h3)[^>]*>[^<]*zapnor(?:ia|ea)/i.test(html),p+" obsolete visible heading");}
expect("site/index.html","v0.1.4-zacte-browser-arm64-1bdb3760");
expect("scripts/downloads.cjs","v0.1.4-zacte-browser-arm64-1bdb3760");

// The archived standalone preview must remain functional: all inline scripts match CSP hashes.
const crypto=require('node:crypto');const archive=read('Zapnoria-Preview.html');const declared=[...archive.matchAll(/'sha256-([A-Za-z0-9+/=]+)'/g)].map(m=>m[1]);const scripts=[...archive.matchAll(/<script>([\s\S]*?)<\/script>/g)].map(m=>crypto.createHash('sha256').update(m[1]).digest('base64'));assert.deepEqual(scripts,declared);assert(scripts.length>0);console.log('PASS: archived standalone preview retains executable CSP-protected scripts');
