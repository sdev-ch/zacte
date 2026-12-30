/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const fs=require('node:fs'),assert=require('node:assert/strict');
const s=require('../suite.json');assert.equal(s.version,'0.1.5');assert.equal(s.version,require('../package.json').version);assert.equal(s.version,require('../desktop/package.json').version);
for(const p of ['android/app/build.gradle','android/remote/build.gradle','gecko-lab/build.gradle'])assert(fs.readFileSync(p,'utf8').includes("versionName '"+s.version+"'"),p);
assert.equal(s.protocol,1);assert.equal(s.publication.lastPublicVersion,'0.1.4');assert(!s.publication.allowUnverifiedArtifacts);
const html=fs.readFileSync('site/index.html','utf8');assert(html.includes('The Form 2.0 build is undergoing validation'));assert(html.includes('id="moment"'));assert(!/releases\/download\/v0\.1\.5/.test(html));assert(!html.includes('data-asset-suffix="Chrome-Extension.zip"'));
assert(fs.readFileSync('web/index.html','utf8').includes('id="radioStage"'));assert(fs.readFileSync('web/app.js','utf8').includes('updateRadioStage(c)'));
console.log('PASS: suite version, radio UX and verified public download boundary');

require('node:child_process').execFileSync(process.execPath,['scripts/brand-assets.cjs','--check'],{stdio:'inherit'});

const acceptance=require('../quality/acceptance-015.json');assert.equal(acceptance.version,s.version);assert.equal(new Set(acceptance.gates.map(g=>g.id)).size,acceptance.gates.length);assert(acceptance.gates.every(g=>g.requirement&&g.evidence&&['P0','P1'].includes(g.priority)&&['open','passed','failed'].includes(g.state)));assert(acceptance.gates.some(g=>g.priority==='P0'&&g.state==='open'));console.log('PASS: acceptance inventory present; release not certified');

const jade=require('../branding/palette.json');
function relativeLum(hex){const [r,g,b]=hex.slice(1).match(/../g).map(v=>parseInt(v,16)/255).map(v=>v<=0.04045?v/12.92:((v+0.055)/1.055)**2.4);return .2126*r+.7152*g+.0722*b;}
for(const [a,b] of [["brand","onBrand"],["accentDark","darkCanvas"],["accentDark","darkSurface"],["accentLight","lightCanvas"],["accentLight","lightSurface"]]){const l=[relativeLum(jade[a]),relativeLum(jade[b])].sort((x,y)=>y-x);assert((l[0]+.05)/(l[1]+.05)>=4.5,a+' / '+b+' contrast');}
const icons=require('../branding/icons.json');assert.equal(icons.brand.bg.toLowerCase(),jade.brand.toLowerCase());assert.equal(icons.brand.fg.toLowerCase(),jade.onBrand.toLowerCase());console.log('PASS: Form 2.0 contrast pairs and unchanged launcher geometry');

const form=require('../design/tokens/colors.json');assert.equal(form.designRevision,'2.0');for(const t of Object.values(form.themes))for(const [fg,bg] of [['text','background'],['secondaryText','surface'],['onPrimary','primaryAction'],['accentText','surface'],['onAccent','accent']]){const l=[relativeLum(t[fg]),relativeLum(t[bg])].sort((a,b)=>b-a);assert((l[0]+.05)/(l[1]+.05)>=4.5,fg+' on '+bg);}assert.equal(jade.brand,form.palette.white);assert.equal(jade.darkCanvas,form.themes.dark.background);console.log('PASS: canonical Form contrast pairs');

require('node:child_process').execFileSync(process.execPath,['scripts/form-icons.cjs','--check'],{stdio:'inherit'});
for(const t of Object.values(form.themes)){const l=[relativeLum(t.blockEvent),relativeLum(t.background)].sort((a,b)=>b-a);assert((l[0]+.05)/(l[1]+.05)>=4.5,'block event contrast');}

// Guard selected small surfaces against known previous-brand regressions; not visual certification.
for(const [p,expected] of [['gecko-lab/src/main/res/drawable/zacte_dialog_dark.xml',form.themes.dark.surface],['gecko-lab/src/main/res/drawable/zacte_dialog_light.xml',form.themes.light.surface]])assert(fs.readFileSync(p,'utf8').includes('android:color="'+expected+'"'),p);
assert(fs.readFileSync('desktop/main.cjs','utf8').includes("backgroundColor: '#000000'"));
assert(!/Zapnoria devices|Appareils Zapnoria|Zapnoria receiver|récepteur Zapnoria/.test(fs.readFileSync('android/remote-common/src/main/java/org/zapnoria/remote/ConnectPicker.java','utf8')));
assert(!/Mineral Jade/.test(acceptance.gates.find(g=>g.id==='UX-09').requirement));assert(acceptance.gates.some(g=>g.id==='UX-11'&&g.priority==='P0'));
assert(fs.readFileSync('web/style.css','utf8').includes('Form 2.0 — micro-surfaces'));
console.log('PASS: known Form micro-surface regressions guarded (source checks only)');

// Native form regressions: verify semantic bindings are present before runtime tests.
const nativeFields=fs.readFileSync('android/remote-common/src/main/java/org/zapnoria/remote/FormFields.java','utf8');assert(nativeFields.includes('form.controlBorder')&&nativeFields.includes('form.accentText'));
const remoteSource=fs.readFileSync('android/remote/src/main/java/org/zapnoria/remote/RemoteActivity.java','utf8');assert(remoteSource.includes('setCompoundDrawableTintList')&&remoteSource.includes('FormRemoteDialogIntermediate')&&remoteSource.includes('FormFields.input'));
for(const [n,t] of [['dark',form.themes.dark],['light',form.themes.light]]){const xml=fs.readFileSync('android/remote/src/main/res/drawable/form_dialog_'+n+'.xml','utf8');assert(xml.includes(t.surface)&&xml.includes(t.controlBorder));}

// Preserve baseline icon identities/variants and integration of shared native graphic code.
const preserve=require('../quality/ux-preservation-015.json');const iconCatalog=require('../design/icons/manifest.json');const currentIcons=new Map(iconCatalog.icons.map(i=>[i.id,i]));assert.equal(currentIcons.size,iconCatalog.icons.length);
for(const previous of preserve.iconIds){const now=currentIcons.get(previous.id);assert(now,'Missing baseline icon: '+previous.id);assert.equal(now.symbolId,previous.symbolId,'Changed symbol ID: '+previous.id);for(const v of previous.variants)assert(now.variant.includes(v),'Missing '+v+' variant: '+previous.id);}
const geckoGradle=fs.readFileSync('gecko-lab/build.gradle','utf8');for(const source of ['FormColors.java','FormGlyph.java','FormFields.java'])assert(geckoGradle.includes('org/zapnoria/remote/'+source),'Missing Gecko shared source '+source);assert(/implementation\s+'androidx\.core:core:[0-9.]+(?:-[^']+)?'/.test(geckoGradle),'Explicit AndroidX core required for FormGlyph');
assert(acceptance.gates.some(g=>g.id==='UX-12'&&g.priority==='P0'));console.log('PASS: pinned icon inventory and Gecko Form dependency contract');

// Validate complete base/variant inventory, not merely the Web subset.
const sprite=fs.readFileSync('design/icons/zacte-icons.svg','utf8');const symbolIds=[...sprite.matchAll(/<symbol id="([^"]+)"/g)].map(m=>m[1]);const expectedSymbols=[...iconCatalog.icons.map(i=>i.symbolId),...iconCatalog.smallVariants.map(i=>'z-'+i+'-small'),...iconCatalog.filledVariants.map(i=>'z-'+i+'-filled')];assert.equal(new Set(symbolIds).size,symbolIds.length);assert.deepEqual([...symbolIds].sort(),expectedSymbols.sort());assert.equal(iconCatalog.formV2Count,iconCatalog.icons.filter(i=>i.artwork==='form-v2').length);assert.equal(iconCatalog.legacyCount,iconCatalog.count-iconCatalog.formV2Count);for(const name of ['catalog.svg','catalog-dark.svg','catalog-intermediate.svg'])assert(fs.readFileSync('design/icons/'+name,'utf8').includes(iconCatalog.formV2Count+' V2 drawings · '+iconCatalog.legacyCount+' legacy references'));console.log('PASS: complete icon inventory, variants and catalog counts');

// The completed Form candidate inventory must remain intact; this is not optical certification.
assert.equal(iconCatalog.formV2Count,258);assert.equal(iconCatalog.legacyCount,0);assert.equal(iconCatalog.smallVariants.length,258);assert(iconCatalog.icons.every(i=>i.artwork==='form-v2'&&i.variant.includes('small')));console.log('PASS: all 258 base symbols have Form candidates and compact variants');

// Native command paths must remain exact canonical geometry. Fallback code is retained for compatibility.
const nativeGlyphSource=fs.readFileSync('android/remote-common/src/main/java/org/zapnoria/remote/FormGlyph.java','utf8');const nativeGlyphCases=[...nativeGlyphSource.matchAll(/case "([^"]+)":\s*p\.setStyle\(Paint\.Style\.(\w+)\);\s*p\.setStrokeWidth\(([\d.]+)f\);\s*c\.drawPath\(PathParser\.createPathFromPathData\("([^"]+)"\),p\);return true;/g)];assert.equal(nativeGlyphCases.length,(nativeGlyphSource.match(/case "/g)||[]).length);assert.equal(new Set(nativeGlyphCases.map(x=>x[1])).size,nativeGlyphCases.length);for(const n of nativeGlyphCases){const sym=sprite.match(new RegExp('<symbol id="z-'+n[1]+'"[^>]*>([\\s\\S]*?)<\\/symbol>'));assert(sym,n[1]);const paths=[...sym[1].matchAll(/<path\b[^>]* d="([^"]+)"[^>]*>/g)];assert.equal(paths.length,1,n[1]);assert.equal(paths[0][1],n[4],n[1]+' path mismatch');if(n[2]==='STROKE')assert.equal(Number(paths[0][0].match(/stroke-width="([^"]+)"/)?.[1]),Number(n[3]),n[1]+' stroke mismatch');}for(const id of ["grid","channel-list","skip-previous","return-live","link","lock","new-tab","close-tab","screen-mirror","qr-scan","choose-screen","theme-intermediate","language","diagnostics","dns","favorite-remove","copy"])assert(nativeGlyphCases.some(n=>n[1]===id),id+' native binding missing');console.log('PASS: native shared Form paths agree with canonical SVG');
