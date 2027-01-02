/* SPDX-License-Identifier: AGPL-3.0-only */
'use strict';
const fs=require('node:fs'),assert=require('node:assert/strict');
const read=p=>fs.readFileSync(p,'utf8');
assert.match(read('web/connect-web.js'),/new RTCPeerConnection\(\{iceServers:\[\]\}\)/);
assert.match(read('web/connect-web.js'),/typ host/);
assert.doesNotMatch(read('web/connect-web.js'),/ZacteRemotePolicy/);
for(const name of ['web/index.html','web/app.js','web/connect-playback-sync.js','scripts/standalone.cjs']){
 assert.doesNotMatch(read(name),/connect-remote-policy\.js|ZacteRemotePolicy|connect-private-transport\.js|ZactePrivateTransportLab|connect-private-signaling\.js|ZactePrivateSignalLab|connect-library-replica\.js|ZacteLibraryReplicaLab|connect-library-store\.js|ZacteLibraryStoreLab/,'WAN lab must not be enabled in product: '+name);
}
for(const name of ['.github/workflows/preview-015.yml','.github/workflows/public-web-015.yml'])assert.match(read(name),/uses: \.\/\.github\/workflows\/security-connect\.yml/);
assert.match(read('.github/workflows/preview-015.yml'),/needs: \[suite, player, browser, receiver, release-review, security\]/);
console.log('PASS: LAN transport unchanged; WAN admission/dispatch isolated; security gate wired');
