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
