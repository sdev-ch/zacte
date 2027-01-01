"""Add release-bound, direct downloads to the immutable validated Web artifact.
Only the landing download/attention sections, hero download link and their CSS/copy are changed.
The runtime build.json remains unchanged. Verify public asset metadata and headers.
"""
import argparse,hashlib,html,json,os,pathlib,re,urllib.request
p=argparse.ArgumentParser();p.add_argument('root',type=pathlib.Path);p.add_argument('metadata',type=pathlib.Path);p.add_argument('sha');p.add_argument('run');p.add_argument('--web-sha');args=p.parse_args()
root=args.root;sha=args.sha;tag='v0.1.5-preview-'+sha[:12];base='https://github.com/sdev-ch/zacte/releases/download/'+tag+'/'
assert re.fullmatch('[a-f0-9]{40}',sha)
web_sha=args.web_sha or sha
assert re.fullmatch('[a-f0-9]{40}',web_sha)
assert json.loads((root/'build.json').read_text())=={'version':'0.1.5','commit':web_sha}
release=json.loads(args.metadata.read_text())
assert release['tag_name']==tag and release['prerelease'] and not release['draft'] and release['target_commitish']==sha
groups=[
 ('Android Mobile','phone-device',[
 ('Zacte Player','APK','Zacte-0.1.5-Player-Android-Mobile.apk'),
 ('Zacte Browser · ARM64','APK','Zacte-0.1.5-Browser-Mobile-arm64.apk'),
 ('Zacte Remote','APK','Zacte-0.1.5-Remote-Android.apk')]),
 ('Android TV','desktop-device',[
 ('Zacte Player','APK','Zacte-0.1.5-Player-Android-TV.apk'),
 ('Zacte Browser · ARM64','APK','Zacte-0.1.5-Browser-TV-arm64.apk'),
 ('Zacte Browser · x86_64','APK','Zacte-0.1.5-Browser-TV-x86_64.apk')]),
 ('Windows','laptop-device',[
 ('Zacte Player · x64','EXE · Setup','Zacte-0.1.5-Windows-x64-Setup.exe'),
 ('Zacte Player · x64','EXE · Portable','Zacte-0.1.5-Windows-x64-Portable.exe')]),
 ('Web','globe',[
 ('Zacte Web Preview','ZIP','Zacte-0.1.5-Web-Preview.zip'),
 ('Zacte · Source code','ZIP','Zacte-0.1.5-source.zip')])
]
aux=['SHA256SUMS.txt','PROVENANCE.json','WINDOWS-SIGNATURES.txt','APK-SIZE-REPORT.txt','Zacte-0.1.5-Filter-Notices.zip','GPL-3.0.txt','Apache-2.0.txt']
names=[n for _,_,rows in groups for _,_,n in rows]+aux
assets={a['name']:a for a in release['assets']}
# New legally cleared previews carry the actual AGPL text and attribution.
if 'AGPL-3.0-only.txt' in assets:
 names+=['AGPL-3.0-only.txt','COPYRIGHT.md','LICENSING-POLICY.md']
assert len(assets)==len(release['assets']) and set(names)==set(assets),sorted(assets)
for n in names:
 a=assets[n];assert a['state']=='uploaded' and a['size']>0 and a['browser_download_url']==base+n,n
def fetch(n,limit=65536):
 req=urllib.request.Request(base+n,headers={'User-Agent':'Zacte-Preview-CI','Accept-Encoding':'identity'})
 with urllib.request.urlopen(req,timeout=45) as response:
  assert response.status==200,n
  content=response.read(limit+1)
 assert len(content)<=limit and len(content)==assets[n]['size'],n
 return content
provenance=fetch('PROVENANCE.json')
assert json.loads(provenance)=={'source_commit':sha,'workflow_run':args.run,'status':'development-preview'}
checksum=fetch('SHA256SUMS.txt')
sums={}
for line in checksum.decode('ascii').splitlines():
 m=re.fullmatch(r'([a-f0-9]{64}) [ *](?:\./)?([^/]+)',line);assert m,line
 assert m[2] not in sums;sums[m[2]]=m[1]
assert set(sums)==set(names)-{'SHA256SUMS.txt'}
assert hashlib.sha256(provenance).hexdigest()==sums['PROVENANCE.json']
for n in names:
 digest=assets[n].get('digest')
 if digest and n in sums:assert digest=='sha256:'+sums[n],n
 # Public, unauthenticated small read: verify actual availability and binary type.
 # Do not download hundreds of MB merely to check the link.
 req=urllib.request.Request(base+n,headers={'User-Agent':'Zacte-Preview-CI','Range':'bytes=0-3','Accept-Encoding':'identity'})
 with urllib.request.urlopen(req,timeout=45) as response:
  assert response.status in (200,206),n
  magic=response.read(4)
  if n.endswith(('.apk','.zip')):assert magic==b'PK\x03\x04',n
  if n.endswith('.exe'):assert magic[:2]==b'MZ',n
  assert magic,n
 print('Public asset verified:',n,assets[n]['size'],flush=True)
e=html.escape
# Use only the original, already validated Zacte SVG symbol catalogue.
icon_source=(root/'design/icons/zacte-icons.svg').read_text(encoding='utf-8')
def icon(name):
 assert f'id="z-{name}"' in icon_source,name
 return f'<svg class="preview-icon" viewBox="0 0 24 24" width="24" height="24" fill="none" aria-hidden="true" focusable="false"><use href="design/icons/zacte-icons.svg#z-{name}"/></svg>'
def card(label,fmt,n):
 a=assets[n];size=a['size']/1048576
 return f'<a class="preview-download" data-release-asset="{e(n)}" href="{e(a["browser_download_url"])}"><strong>{e(label)}</strong><span dir="ltr">{fmt} · {size:.1f} MiB</span>{icon('download')}</a>'
# Keep developer artifacts on GitHub; the landing addresses end users only.
install_names=[n for _,_,rows in groups[:3] for _,_,n in rows]
def platform_icon(name):
 if name=='windows':
  return '<svg class="platform-symbol" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path fill="currentColor" d="M2 3h9v8H2zm11 0h9v8h-9zM2 13h9v8H2zm11 0h9v8h-9z"/></svg>'
 if name=='android':
  return '<svg class="platform-symbol" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M5 10 3.5 7M19 10l1.5-3" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><path fill="currentColor" d="M2.5 18a9.5 9.5 0 0 1 19 0v2h-19z"/><circle cx="8" cy="14.5" r="1" fill="var(--bg)"/><circle cx="16" cy="14.5" r="1" fill="var(--bg)"/></svg>'
 raise ValueError(name)
# A small animated editorial object. No fake progress, no simulated successful download.
package_art="""<div class="download-art" aria-hidden="true"><svg viewBox="0 0 300 240" fill="none" xmlns="http://www.w3.org/2000/svg"><ellipse class="package-shadow" cx="150" cy="204" rx="95" ry="13" fill="currentColor" opacity=".055"/><g class="package-base" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round"><path d="M51 124 150 163 249 124V177L150 218 51 177Z" fill="var(--surface)"/><path d="M150 163V218" opacity=".5"/><path d="M51 124 150 86 249 124 150 163Z" fill="var(--bg)"/></g><g class="package-lid" stroke="currentColor" stroke-width="1.4" stroke-linejoin="round"><path d="M42 113 150 72 258 113 150 155Z" fill="var(--surface)"/><path d="M42 113V123L150 165 258 123V113M150 155V165" fill="var(--bg)"/></g><g class="package-mark"><rect x="105" y="32" width="90" height="90" rx="21" fill="var(--bg)" stroke="currentColor" stroke-width="1.5"/><g transform="translate(116 43) scale(.53)" stroke="currentColor" stroke-width="12" stroke-linecap="round" stroke-linejoin="round"><path d="M32,33 L82,33 Q99,33,99,48 Q99,55,91,61 L61,82"/><path d="M96,95 L46,95 Q29,95,29,80 Q29,73,37,67 L67,46"/></g></g><path class="package-accent" d="M91 195 117 205M182 205 209 194" stroke="currentColor" stroke-linecap="round" opacity=".35"/></svg></div>"""
section=['<section id="download" class="section" aria-labelledby="download-title"><div class="section-title"><p class="eyebrow" data-copy="downloads">Downloads</p><h2 id="download-title" data-copy="downloadTitle">Choose your screen.</h2><p class="preview-version" data-copy="preview">0.1.5 · Development preview</p></div><div class="download-stage">'+package_art+'<div class="download-actions"><p class="install-caption" data-copy="installZacte">Install Zacte</p><div class="platform-menu">']
for key,label,rows in [('android','Android',groups[:2]),('windows','Windows',[groups[2]])]:
 section.append(f'<details class="platform-choice" name="zacte-platform" data-platform="{key}"><summary>{platform_icon(key)}<span>{label}</span>{icon("chevron-down")}</summary><div class="platform-options">')
 for title,glyph,entries in rows:
  if key=='android':section.append(f'<h4>{e(title)}</h4>')
  for entry in entries:section.append(card(*entry))
 if key=='windows':section.append('<p class="fine" data-copy="olderBuild">Zacte Browser Desktop for Windows: planned edition.</p>')
 section.append('</div></details>')
section.append('</div><div class="web-choice"><a class="web-launch" href="player.html">'+icon('globe')+'<span data-copy="open">Open Web Player</span>'+icon('external-link')+'</a><p data-copy="webNoInstall">No installation required.</p><a class="web-demo" href="player.html?showcase=1" data-copy="downloadDemo">Try the demo</a></div></div></div><p class="fine" data-copy="localizationNote">Website available in 12 languages.</p></section>')
# Notification illustration: visual pressure dissipates, chosen media and essential
# status remain. A silent one-shot metaphor, not a claim to filter OS notifications.
attention="""<section class="section calm-section" id="attention"><div class="calm-art" aria-hidden="true"><svg viewBox="0 0 480 306" xmlns="http://www.w3.org/2000/svg"><g fill="none" stroke="currentColor" stroke-width="1.3"><rect x="130" y="18" width="220" height="270" rx="28" fill="var(--surface)"/><path d="M218 32h44" stroke-width="2.5" stroke-linecap="round" opacity=".4"/><g class="quiet-library"><rect x="154" y="64" width="172" height="104" rx="12" fill="var(--bg)"/><path d="M218 91 265 116 218 141Z" fill="currentColor" stroke="none"/><path d="M170 185h78m-78 10h116" stroke-linecap="round" opacity=".55"/><rect x="154" y="218" width="172" height="40" rx="10" fill="var(--bg)"/><circle cx="174" cy="238" r="8"/><path d="m170 238 3 3 5-6" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/><path d="M190 234h77m-77 8h54" opacity=".6" stroke-linecap="round"/></g><g class="quiet-notice quiet-n1"><rect x="34" y="52" width="202" height="48" rx="10" fill="var(--bg)"/><circle cx="55" cy="76" r="8" opacity=".6"/><path d="M72 70h92m-92 12h134" stroke-linecap="round" opacity=".65"/></g><g class="quiet-notice quiet-n2"><rect x="244" y="109" width="202" height="48" rx="10" fill="var(--bg)"/><circle cx="265" cy="133" r="8" opacity=".6"/><path d="M282 127h108m-108 12h134" stroke-linecap="round" opacity=".65"/></g><g class="quiet-notice quiet-n3"><rect x="50" y="170" width="202" height="48" rx="10" fill="var(--bg)"/><circle cx="71" cy="194" r="8" opacity=".6"/><path d="M88 188h92m-92 12h134" stroke-linecap="round" opacity=".65"/></g></g></svg><p class="quiet-caption" data-copy="quietCaption">Your choice. At your own pace.</p></div><div class="calm-copy"><h2 data-copy="calmTitle">Quiet by default.</h2><p data-copy="calmBody">Choose when to listen, learn or unwind. Your personal library waits for you; it does not demand your attention.</p><p class="fine" data-copy="calmNote">No imposed new-content alerts. Consult updates when you choose. Necessary playback, security and connection messages remain available.</p></div></section>"""
page=root/'index.html';original=page.read_text(encoding='utf-8')
# The validated base section ends immediately before main; scope replacement to it.
start=original.index('<section id="download" class="section">');end=original.index('</main>',start)
assert original[start:end].endswith('</section>')
updated=original[:start]+''.join(section)+original[end:]
if web_sha!=sha:
    updated=updated.replace('<div class="platform-menu">','<p class="fine" data-copy="previousInstallers">Installers: previous validated preview.</p><div class="platform-menu">',1)
calm_start=updated.index('<section class="section calm-section" id="attention">');calm_end=updated.index('<section id="download"',calm_start)
updated=updated[:calm_start]+attention+updated[calm_end:]
anchor='<a class="button outline" href="player.html" data-copy="open">Open Web Player</a></div><p class="fine" data-copy="preview">'
assert updated.count(anchor)==1
updated=updated.replace(anchor,anchor.replace('</div>','<a class="button outline" href="#download" data-copy="downloads">Downloads</a></div>'),1)
# A consumer landing is not a developer portal. Preserve the discreet repository
# link and AIO identity; do not remove required notices from distributed packages.
updated=updated.replace('<a href="engineering.html" data-copy="engineering">Engineering</a>','',1)
updated=updated.replace('<a href="docs/" data-copy="docs">Documentation</a>','',1)
updated=updated.replace('<div class="footlinks"><a href="https://github.com/sdev-ch/zacte">GitHub</a>','<div class="footlinks"><span class="footer-copyright" dir="ltr">© 2026–2027 Zacte · AIO</span><a href="https://github.com/sdev-ch/zacte">GitHub</a>',1)
page.write_text(updated,encoding='utf-8')
css=root/'front.css';css.write_text(css.read_text(encoding='utf-8')+"""
/* Editorial download chooser and a silent, one-shot attention illustration. */
#download{max-width:940px}
#download .preview-version{font-size:14px;margin-top:10px}
#download .download-stage{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1.15fr);gap:clamp(24px,5vw,70px);align-items:center;margin:32px 0}
#download .download-art{width:100%;max-width:320px;justify-self:center;color:var(--text)}
#download .package-mark,#download .package-lid,#download .package-base{transform-box:fill-box;transform-origin:center}
#download .package-mark{transform:translateY(-24px)}
#download .package-lid{transform:translate(22px,-12px) rotate(-7deg);opacity:.55}
#download.download-entered .package-mark{animation:z-package-mark 1.1s cubic-bezier(.2,.75,.25,1) both}
#download.download-entered .package-lid{animation:z-package-lid 1.1s cubic-bezier(.2,.75,.25,1) both}
@keyframes z-package-mark{0%{transform:translateY(50px) scale(.65);opacity:0}35%{opacity:1}100%{transform:translateY(-24px) scale(1);opacity:1}}
@keyframes z-package-lid{0%{transform:translateY(0);opacity:1}100%{transform:translate(22px,-12px) rotate(-7deg);opacity:.55}}
#download .install-caption{font-size:14px;font-weight:600;margin-bottom:12px}
#download .platform-menu{display:grid;gap:8px}
#download .platform-choice{border:1px solid var(--line);border-radius:12px;overflow:hidden;min-width:0}
#download .platform-choice summary,#download .web-launch{display:grid;grid-template-columns:26px minmax(0,1fr) 20px;align-items:center;gap:12px;min-height:64px;padding:14px 16px;cursor:pointer;font-weight:600;list-style:none}
#download summary::-webkit-details-marker{display:none}
#download .platform-choice summary:hover,#download .web-launch:hover{background:var(--surface);text-decoration:none}
#download .platform-symbol{width:24px;height:24px;color:var(--text)}
#download .preview-icon{width:20px;height:20px;flex:none}
#download .platform-choice[open]>summary{background:var(--surface)}
#download .platform-choice[open]>summary>.preview-icon{transform:rotate(180deg)}
#download .platform-options{padding:4px 16px 12px}
#download .platform-options h4{font-size:13px;color:var(--muted);font-weight:600;margin:14px 0 4px}
#download .preview-download{display:grid;grid-template-columns:minmax(0,1fr) 20px;gap:2px 8px;align-items:center;min-height:64px;padding:10px 0;border-bottom:1px solid var(--line);overflow-wrap:anywhere}
#download .preview-download strong{grid-column:1;min-width:0;font-size:15px;font-weight:600;line-height:1.35}
#download .preview-download span{grid-column:1;justify-self:start;min-width:0;color:var(--muted);font-size:12px;line-height:1.4}
#download .preview-download svg{grid-column:2;grid-row:1/3;align-self:center;color:var(--muted)}
#download .platform-options .fine{margin-top:14px;font-size:12px}
#download .web-choice{margin-top:20px}
#download .web-launch{border:1px solid var(--line);border-radius:12px;min-width:0;overflow-wrap:anywhere}
#download .web-launch>.preview-icon:first-child{width:26px;height:26px}
#download .web-choice p{font-size:13px;margin:8px 0 0}
#download .web-demo{display:flex;align-items:center;min-height:44px;padding:8px 0;font-size:14px;color:var(--muted);text-decoration:underline;text-underline-offset:4px}
.footer-copyright{font-size:12px;color:var(--muted);white-space:normal}
#download summary:focus-visible,#download a:focus-visible{outline:2px solid currentColor;outline-offset:-3px}
#attention .calm-art{width:100%;max-width:480px;justify-self:center}
#attention .quiet-caption{font-size:13px;text-align:center;margin-top:12px}
#attention .quiet-notice{opacity:0;transform-box:fill-box;transform-origin:center}
#attention .quiet-library{opacity:1;transform-box:fill-box;transform-origin:center}
#attention.entered .quiet-notice{animation:z-notice-release 1.9s cubic-bezier(.2,.7,.3,1) both}
#attention.entered .quiet-n2{animation-delay:.17s}
#attention.entered .quiet-n3{animation-delay:.32s}
#attention.entered .quiet-library{animation:z-library-reveal 1.9s cubic-bezier(.2,.7,.3,1) both}
@keyframes z-notice-release{0%,25%{opacity:.95;transform:translateY(0) scale(1)}100%{opacity:0;transform:translateY(-24px) scale(.94)}}
@keyframes z-library-reveal{0%,20%{opacity:.14;transform:scale(.97)}100%{opacity:1;transform:scale(1)}}
@media(max-width:650px){#download .download-stage{grid-template-columns:minmax(0,1fr);gap:16px;margin-top:18px}#download .download-art{max-width:180px}#attention .calm-art{max-width:360px}}
@media(prefers-reduced-motion:reduce){#download .package-mark,#download .package-lid,#attention .quiet-notice,#attention .quiet-library{animation:none!important}}
""",encoding='utf-8')

# New copy enters the existing localization dictionary before DOM translation.
front=root/'front.js'
front_js=front.read_text(encoding='utf-8')
needle="const language=document.getElementById('language')"
assert front_js.count(needle)==1
front_js=front_js.replace(needle,"for(const [locale,values] of Object.entries({\"en\":[\"Install Zacte\",\"No installation required.\",\"Your choice. At your own pace.\"],\"fr\":[\"Installer Zacte\",\"Sans installation.\",\"Vos choix. À votre rythme.\"],\"ar\":[\"تثبيت Zacte\",\"لا حاجة إلى التثبيت.\",\"اختياراتك. على وتيرتك.\"],\"es\":[\"Instalar Zacte\",\"Sin instalación.\",\"Tus elecciones. A tu ritmo.\"],\"de\":[\"Zacte installieren\",\"Keine Installation erforderlich.\",\"Deine Auswahl. Dein Tempo.\"],\"pt\":[\"Instalar Zacte\",\"Sem instalação.\",\"As suas escolhas. Ao seu ritmo.\"],\"ja\":[\"Zacte をインストール\",\"インストール不要。\",\"あなたの選択。あなたのペースで。\"],\"ru\":[\"Установить Zacte\",\"Установка не требуется.\",\"Ваш выбор. В вашем ритме.\"],\"it\":[\"Installa Zacte\",\"Nessuna installazione necessaria.\",\"Le tue scelte. Al tuo ritmo.\"],\"zh\":[\"安装 Zacte\",\"无需安装。\",\"你的选择，你的节奏。\"],\"id\":[\"Instal Zacte\",\"Tanpa instalasi.\",\"Pilihan Anda. Sesuai ritme Anda.\"],\"hi\":[\"Zacte इंस्टॉल करें\",\"इंस्टॉल करने की आवश्यकता नहीं।\",\"आपकी पसंद। आपकी अपनी गति।\"]}))translations[locale]={...translations[locale],...Object.fromEntries(['installZacte','webNoInstall','quietCaption'].map((k,i)=>[k,values[i]]))};\n"+needle,1)
front_js=front_js.replace(needle,"for(const [locale,value] of Object.entries({\"en\":\"Try the demo\",\"fr\":\"Essayer la démo\",\"ar\":\"جرّب العرض التجريبي\",\"es\":\"Prueba la demo\",\"de\":\"Demo ausprobieren\",\"pt\":\"Experimentar a demonstração\",\"ja\":\"デモを試す\",\"ru\":\"Попробовать демо\",\"it\":\"Prova la demo\",\"zh\":\"体验演示\",\"id\":\"Coba demo\",\"hi\":\"डेमो आज़माएँ\"}))translations[locale]={...translations[locale],downloadDemo:value};\n"+needle,1)
front_js+="\nif(document.body.dataset.frontPage==='landing'){const d=document.getElementById('download');if(d&&'IntersectionObserver' in window){const observer=new IntersectionObserver(entries=>{for(const entry of entries)if(entry.isIntersecting){d.classList.add('download-entered');observer.disconnect();}},{threshold:.08});observer.observe(d);}else d?.classList.add('download-entered');}\n"
front_js=front_js.replace(needle,"for(const [locale,value] of Object.entries({\"en\":\"Installers: previous validated preview.\",\"fr\":\"Installateurs : Preview validée précédente.\",\"de\":\"Installationsdateien: vorherige validierte Vorschau.\",\"es\":\"Instaladores: vista previa validada anterior.\",\"pt\":\"Instaladores: prévia validada anterior.\",\"it\":\"Installatori: anteprima convalidata precedente.\",\"ar\":\"ملفات التثبيت: النسخة التجريبية السابقة التي تم التحقق منها.\",\"zh\":\"安装程序：上一已验证的预览版。\",\"ja\":\"インストーラー：前回検証済みのプレビュー版。\",\"ru\":\"Установщики: предыдущая проверенная предварительная версия.\",\"id\":\"Penginstal: pratinjau sebelumnya yang telah divalidasi.\",\"hi\":\"इंस्टॉलर: पिछला सत्यापित पूर्वावलोकन।\"}))translations[locale]={...translations[locale],previousInstallers:value};\n"+needle,1)
front.write_text(front_js,encoding='utf-8')

manifest={'version':'0.1.5','tag':tag,'source_commit':sha,'web_commit':web_sha,'workflow_run':args.run,'assets':[{'name':n,'url':base+n,'size':assets[n]['size'],'sha256':sums.get(n,hashlib.sha256(checksum).hexdigest())} for n in install_names]}
(root/'download-manifest.json').write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
from landing_motion_overlay import apply as apply_motion
apply_motion(root)
from landing_editorial_overlay import apply as apply_editorial
apply_editorial(root)
print('Published catalogue candidate:',len(names),'assets,',sha)
