/* SPDX-License-Identifier: GPL-3.0-or-later */
import assert from 'node:assert/strict';
import {compile,restore,decide,NETWORK_ONLY} from './adapter.mjs';
const rules=[
 '||ads.example^$script,third-party',
 '@@||ads.example/allowed.js$script',
 '||publisher.example/loop.js$script,domain=publisher.example',
 '||tracking.example^$xmlhttprequest',
 '@@||tracking.example/essential$xmlhttprequest',
 '||video.example/advert.mp4$media'
].join('\n');
const e=compile(rules), compact=compile(rules,NETWORK_ONLY);
const d=(url,type='script',documentUrl='https://publisher.example/article')=>({url,type,documentUrl});
for(const engine of [e,restore(e.serialize()),compact,restore(compact.serialize())]){
 assert.equal(decide(engine,d('https://ads.example/loop.js')).cancel,true);
 assert.equal(decide(engine,d('https://ads.example/allowed.js')).cancel,false);
 assert.equal(decide(engine,d('https://ads.example/loop.js','script','https://ads.example/article')).cancel,false);
 assert.equal(decide(engine,d('https://publisher.example/loop.js')).cancel,true);
 assert.equal(decide(engine,d('https://publisher.example/loop.js','script','https://other.example/')).cancel,false);
 assert.equal(decide(engine,d('https://tracking.example/beacon','xmlhttprequest')).cancel,true);
 assert.equal(decide(engine,d('https://tracking.example/essential','xmlhttprequest')).cancel,false);
 assert.equal(decide(engine,d('https://video.example/watch?token=fixture','media')).cancel,false);
 assert.equal(decide(engine,d('https://video.example/advert.mp4','media')).cancel,true);
 assert.equal(decide(engine,d('https://ads.example/loop.js','main_frame')).cancel,false);
 assert.equal(decide(engine,{url:'https://ads.example/loop.js',type:'script'}).cancel,false);
 assert.equal(decide(engine,d('https://ads.example/loop.js'),false).cancel,false);
 for(const host of ['127.0.0.1','192.168.1.10','10.0.0.5','[fd00::1]','player.local','player.home.arpa','player']){
  assert.equal(decide(engine,d('https://ads.example/loop.js','script','http://'+host+'/')).cancel,false);
 }
 const local=compile('||player.local^\n||192.168.1.10^',NETWORK_ONLY);
 assert.equal(decide(local,d('http://player.local/app')).cancel,false);
 assert.equal(decide(local,d('http://192.168.1.10/app')).cancel,false);
}
console.log('PASS: network rules, exceptions, domains, media selection, disabled mode and serialized round-trip');
