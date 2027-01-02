/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const fs = require('node:fs');
const path = require('node:path');
const root = path.resolve(__dirname, '..');
require('node:child_process').execFileSync(process.execPath,[path.join(root,'scripts/brand-assets.cjs')],{stdio:'inherit'});
const web = path.join(root, 'web');
for (const file of ['vendor/hls.min.js', 'vendor/HLS-LICENSE', 'vendor/mpegts.js', 'vendor/MPEGTS-LICENSE', 'vendor/dash.min.js', 'vendor/DASH-LICENSE']) {
    if (!fs.existsSync(path.join(web, file))) throw Error('Missing bundled HLS runtime. Run npm install --ignore-scripts and npm run vendor at repository root.');
}
fs.rmSync(path.join(__dirname, 'web'), { recursive: true, force: true });
fs.cpSync(web, path.join(__dirname, 'web'), { recursive: true });
require('../scripts/public-source-boundary.cjs').assertPublicSources(path.join(__dirname,'web'));
fs.copyFileSync(path.join(root, 'LICENSE'), path.join(__dirname, 'LICENSE'));
for(const name of ['COPYRIGHT.md','LICENSING-POLICY.md'])fs.copyFileSync(path.join(root,name),path.join(__dirname,name));
fs.cpSync(path.join(root,'LICENSES'),path.join(__dirname,'LICENSES'),{recursive:true});
console.log('Staged shared web assets and license for desktop packaging.');
