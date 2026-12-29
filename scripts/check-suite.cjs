/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const fs=require('node:fs'),assert=require('node:assert/strict');
const s=require('../suite.json');assert.equal(s.version,'0.1.5');assert.equal(s.version,require('../package.json').version);assert.equal(s.version,require('../desktop/package.json').version);
for(const p of ['android/app/build.gradle','android/remote/build.gradle','gecko-lab/build.gradle'])assert(fs.readFileSync(p,'utf8').includes("versionName '"+s.version+"'"),p);
assert.equal(s.protocol,1);assert.equal(s.publication.lastPublicVersion,'0.1.4');assert(!s.publication.allowUnverifiedArtifacts);
const html=fs.readFileSync('site/index.html','utf8');assert(html.includes('0.1.5 is not yet available to download'));assert(!/releases\/download\/v0\.1\.5/.test(html));assert(!html.includes('data-asset-suffix="Chrome-Extension.zip"'));
assert(fs.readFileSync('web/index.html','utf8').includes('id="radioStage"'));assert(fs.readFileSync('web/app.js','utf8').includes('updateRadioStage(c)'));
console.log('PASS: suite version, radio UX and verified public download boundary');

require('node:child_process').execFileSync(process.execPath,['scripts/brand-assets.cjs','--check'],{stdio:'inherit'});

const acceptance=require('../quality/acceptance-015.json');assert.equal(acceptance.version,s.version);assert.equal(new Set(acceptance.gates.map(g=>g.id)).size,acceptance.gates.length);assert(acceptance.gates.every(g=>g.requirement&&g.evidence&&['P0','P1'].includes(g.priority)&&['open','passed','failed'].includes(g.state)));assert(acceptance.gates.some(g=>g.priority==='P0'&&g.state==='open'));console.log('PASS: acceptance inventory present; release not certified');
