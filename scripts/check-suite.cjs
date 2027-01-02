/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const fs=require('node:fs'),assert=require('node:assert/strict');
const s=require('../suite.json');assert.equal(s.version,'0.1.5');assert.equal(s.version,require('../package.json').version);assert.equal(s.version,require('../desktop/package.json').version);
for(const p of ['android/app/build.gradle','android/remote/build.gradle','gecko-lab/build.gradle'])assert(fs.readFileSync(p,'utf8').includes("versionName '"+s.version+"'"),p);
assert.equal(s.protocol,1);assert.equal(s.publication.lastPublicVersion,'0.1.4');assert(!s.publication.allowUnverifiedArtifacts);
const html=fs.readFileSync('site/engineering.html','utf8');assert(html.includes('The Form 2.0 build is undergoing validation'));assert(html.includes('id="moment"'));assert(!/releases\/download\/v0\.1\.5/.test(html));assert(!html.includes('data-asset-suffix="Chrome-Extension.zip"'));const front=fs.readFileSync('site/index.html','utf8');assert(front.includes('href="demo.html"')&&front.includes('href="player.html"')&&front.includes('id="suite"'));assert(!front.includes('Chrome-Extension.zip'));
assert(fs.readFileSync('web/index.html','utf8').includes('id="radioStage"'));assert(fs.readFileSync('web/app.js','utf8').includes('updateRadioStage(c)'));
assert.equal(require('../desktop/package.json').license,'AGPL-3.0-only');
assert.equal(require('../package.json').license,'AGPL-3.0-only');
assert(fs.readFileSync('LICENSE','utf8').includes('GNU AFFERO GENERAL PUBLIC LICENSE'));
for(const p of ['LICENSES/Apache-2.0.txt','LICENSES/GPL-3.0.txt','LICENSES/AGPL-3.0-only.txt'])assert(fs.statSync(p).size>1000,p);
for(const p of ['android/remote-common/src/main/java/org/zapnoria/remote/AboutSurface.java','gecko-lab/src/main/java/org/zapnoria/geckolab/GeckoBrowserActivity.java','web/app.js'])assert(fs.readFileSync(p,'utf8').includes('AGPL-3.0-only'),p);
assert(!fs.readFileSync('android/remote/src/main/java/org/zapnoria/remote/RemoteActivity.java','utf8').includes('community. Apache-2.0.'));
assert(!fs.readFileSync('web/app.js','utf8').includes('GitHub · Apache-2.0'));
console.log('PASS: current original-code license display and preservation of historical texts (not distribution clearance)');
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
const geckoGradle=fs.readFileSync('gecko-lab/build.gradle','utf8');for(const source of ['FormColors.java','FormGlyph.java','FormFields.java','BrandStartup.java'])assert(geckoGradle.includes('org/zapnoria/remote/'+source),'Missing Gecko shared source '+source);assert(/implementation\s+'androidx\.core:core:[0-9.]+(?:-[^']+)?'/.test(geckoGradle),'Explicit AndroidX core required for FormGlyph');
assert(acceptance.gates.some(g=>g.id==='UX-12'&&g.priority==='P0'));console.log('PASS: pinned icon inventory and Gecko Form dependency contract');

// Validate complete base/variant inventory, not merely the Web subset.
const sprite=fs.readFileSync('design/icons/zacte-icons.svg','utf8');const symbolIds=[...sprite.matchAll(/<symbol id="([^"]+)"/g)].map(m=>m[1]);const expectedSymbols=[...iconCatalog.icons.map(i=>i.symbolId),...iconCatalog.smallVariants.map(i=>'z-'+i+'-small'),...iconCatalog.filledVariants.map(i=>'z-'+i+'-filled')];assert.equal(new Set(symbolIds).size,symbolIds.length);assert.deepEqual([...symbolIds].sort(),expectedSymbols.sort());assert.equal(iconCatalog.formV2Count,iconCatalog.icons.filter(i=>i.artwork==='form-v2').length);assert.equal(iconCatalog.legacyCount,iconCatalog.count-iconCatalog.formV2Count);for(const name of ['catalog.svg','catalog-dark.svg','catalog-intermediate.svg'])assert(fs.readFileSync('design/icons/'+name,'utf8').includes(iconCatalog.formV2Count+' V2 drawings · '+iconCatalog.legacyCount+' legacy references'));console.log('PASS: complete icon inventory, variants and catalog counts');

// The completed Form candidate inventory must remain intact; this is not optical certification.
assert.equal(iconCatalog.formV2Count,258);assert.equal(iconCatalog.legacyCount,0);assert.equal(iconCatalog.smallVariants.length,258);assert(iconCatalog.icons.every(i=>i.artwork==='form-v2'&&i.variant.includes('small')));console.log('PASS: all 258 base symbols have Form candidates and compact variants');

// Startup visual contract: keep the approved Web geometry, timing and native adapters aligned.
const motionSource=fs.readFileSync('android/remote-common/src/main/java/org/zapnoria/remote/BrandStartup.java','utf8');
const webArrival=fs.readFileSync('web/style.css','utf8'),siteArrival=fs.readFileSync('site/front.css','utf8');
for(const d of require('../branding/icons.json').brand.shapes.map(s=>s[2].map(([op,...xy])=>op+xy.join(',')).join(' '))){
 assert(motionSource.includes(d),'Native startup path differs from canonical brand');
 assert(fs.readFileSync('web/index.html','utf8').includes(d),'Web startup path differs');
}
for(const css of [webArrival,siteArrival])for(const token of ['620ms','55ms','translate(11px,-9px) rotate(-12deg)','translate(-11px,9px) rotate(12deg)'])assert(css.includes(token),'Startup motion mismatch '+token);
assert(motionSource.includes('HOOK_MS=620, LOWER_DELAY_MS=55, WORD_DELAY_MS=150, WORD_MS=480'));
for(const path of ['android/app/src/main/java/org/zapnoria/tv/StartupMark.java','gecko-lab/src/main/java/org/zapnoria/geckolab/GeckoBrowserActivity.java','android/remote/src/main/java/org/zapnoria/remote/RemoteActivity.java'])assert(fs.readFileSync(path,'utf8').includes('BrandStartup'),path+' does not use shared brand motion');

// The public demo is curated independently from the user's personal provider catalog.
const demoCtx={window:{}};require('node:vm').runInNewContext(fs.readFileSync('web/demo/catalog.js','utf8'),demoCtx);
const demoRows=demoCtx.window.ZDemoCatalog;
assert.equal(demoRows.length,17);assert.equal(new Set(demoRows.map(x=>x.id)).size,17);assert.equal(new Set(demoRows.map(x=>x.url)).size,17);
for(const [kind,count,file] of [['live',4,'tv'],['radio',4,'radio'],['movie',4,'films'],['series',2,'series']]){const rows=demoRows.filter(x=>x.media===kind);assert.equal(rows.length,count);const playlist=fs.readFileSync('web/demo/catalog-'+file+'.m3u','utf8');assert.equal((playlist.match(/^#EXTINF:/gm)||[]).length,count);for(const row of rows){assert(playlist.includes('tvg-id="'+row.tvgId+'"'));assert(playlist.includes(row.url));assert(/^demo\/art\/showcase\d+\.jpg$/.test(row.logo));}}
assert.equal(demoRows.filter(x=>x.media==='podcast').length,3);
for(const row of demoRows.filter(x=>x.media!=='live'&&x.media!=='series')){assert(row.url.startsWith('https://upload.wikimedia.org/')||/^demo\/(coast|alpine|city)-documentary\.webm$/.test(row.url)||/^demo\/(coast|alpine)-radio\.ogg$/.test(row.url));assert(row.license.startsWith('https://creativecommons.org/'));assert(row.sourcePage.startsWith('https://commons.wikimedia.org/wiki/File:')||(/^demo\/(coast|alpine)-radio\.ogg$/.test(row.url)&&row.sourcePage.endsWith('/scripts/demo_sound.py')));assert(fs.readFileSync('web/demo/credits.html','utf8').includes(row.sourcePage));}
console.log('PASS: isolated 17-item licensed demo catalog, M3U metadata, artwork and credits');

assert.equal(new Set(demoRows.map(x=>x.logo)).size,17,'Each demo item needs distinct artwork');
for(const row of demoRows){assert(row.artworkSource.startsWith('https://commons.wikimedia.org/wiki/File:'));assert(row.artworkLicense&&row.artworkAuthor);assert(fs.readFileSync('web/demo/credits.html','utf8').includes(row.artworkSource));}

// Official Android distributions use the authenticated Zacte LAN protocol.
for(const edition of ['remote','browser']){
 for(const file of ['build.gradle','src/main/AndroidManifest.xml']){
  const source=fs.readFileSync('android/'+edition+'/'+file,'utf8');
  assert(!/play-services-cast|cast-sender-common|GoogleCast(?:Activity|Options)|com\\.google\\.android\\.gms\\.cast/.test(source),edition+' external SDK reintroduced');
 }
}
for(const file of ['android/remote/src/main/java/org/zapnoria/remote/RemoteActivity.java','android/browser/src/main/java/org/zapnoria/browser/BrowserActivity.java']){
 const source=fs.readFileSync(file,'utf8');assert(!source.includes('GoogleCastActivity'),file);assert(source.includes('discoverDevices()'),file);if(file.endsWith('/RemoteActivity.java')){assert(source.includes('RemoteClient.send(')&&source.includes('openCast(')&&source.includes('CastLink.valid('),file);}else{assert(source.includes('CAST_URL')&&source.includes('RemoteClient.send('),file);}
}
console.log('PASS: Zacte local protocol preserved; external Cast SDK removed from app configuration');
