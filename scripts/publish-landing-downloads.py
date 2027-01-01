"""Add release-bound, direct downloads to the immutable validated Web artifact.
Only the landing download section, hero download link and its CSS are changed.
The runtime build.json remains unchanged. Verify public asset metadata and headers.
"""
import argparse,hashlib,html,json,os,pathlib,re,urllib.request
p=argparse.ArgumentParser();p.add_argument('root',type=pathlib.Path);p.add_argument('metadata',type=pathlib.Path);p.add_argument('sha');p.add_argument('run');args=p.parse_args()
root=args.root;sha=args.sha;tag='v0.1.5-preview-'+sha[:12];base='https://github.com/sdev-ch/zacte/releases/download/'+tag+'/'
assert re.fullmatch('[a-f0-9]{40}',sha)
assert json.loads((root/'build.json').read_text())=={'version':'0.1.5','commit':sha}
release=json.loads(args.metadata.read_text())
assert release['tag_name']==tag and release['prerelease'] and not release['draft'] and release['target_commitish']==sha
groups=[
 ('Zacte Player',[
 ('Android Mobile','APK','Zacte-0.1.5-Player-Android-Mobile.apk'),
 ('Android TV','APK','Zacte-0.1.5-Player-Android-TV.apk'),
 ('Windows x64 · Setup','EXE','Zacte-0.1.5-Windows-x64-Setup.exe'),
 ('Windows x64 · Portable','EXE','Zacte-0.1.5-Windows-x64-Portable.exe')]),
 ('Zacte Browser',[
 ('Android Mobile · ARM64','APK','Zacte-0.1.5-Browser-Mobile-arm64.apk'),
 ('Android TV · ARM64','APK','Zacte-0.1.5-Browser-TV-arm64.apk'),
 ('Android TV · x86_64','APK','Zacte-0.1.5-Browser-TV-x86_64.apk')]),
 ('Zacte Remote',[('Android','APK','Zacte-0.1.5-Remote-Android.apk')]),
 ('Web & Open source',[('Web Preview','ZIP','Zacte-0.1.5-Web-Preview.zip'),('Source code','ZIP','Zacte-0.1.5-source.zip')])
]
aux=['SHA256SUMS.txt','PROVENANCE.json','WINDOWS-SIGNATURES.txt','APK-SIZE-REPORT.txt','Zacte-0.1.5-Filter-Notices.zip','GPL-3.0.txt','Apache-2.0.txt']
names=[n for _,rows in groups for _,_,n in rows]+aux
assets={a['name']:a for a in release['assets']}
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
def card(label,fmt,n):
 a=assets[n];size=a['size']/1048576
 return f'<a class="preview-download" data-release-asset="{e(n)}" href="{e(a["browser_download_url"])}"><strong>{e(label)}</strong><span dir="ltr">{fmt} · {size:.1f} MiB</span><span aria-hidden="true">↓</span></a>'
section=['<section id="download" class="section" aria-labelledby="download-title"><div class="section-title"><p class="eyebrow" data-copy="downloads">Downloads</p><h2 id="download-title" data-copy="downloadTitle">Choose your screen.</h2><p data-copy="preview">0.1.5 · Development preview</p></div>']
for title,rows in groups:
 section.append(f'<section class="preview-group"><h3>{e(title)}</h3><div class="download-grid">')
 if title=='Zacte Player':section.append('<a href="player.html" class="preview-download"><strong>Web</strong><span data-copy="open">Open Web Player</span><span aria-hidden="true">↗</span></a>')
 section.extend(card(*r) for r in rows);section.append('</div></section>')
section.append('<p class="fine" data-copy="olderBuild">Zacte Browser Desktop for Windows: planned edition.</p>')
section.append('<div class="preview-verification"><h3 data-copy="docs">Documentation</h3><a href="https://github.com/sdev-ch/zacte/releases/tag/'+tag+'">GitHub Release · 0.1.5 Preview</a>')
for n in aux:section.append(f'<a data-release-asset="{e(n)}" href="{e(base+n)}">{e(n)}</a>')
section.append(f'<p class="fine" dir="ltr">Build {sha[:12]} · <a href="https://github.com/sdev-ch/zacte/actions/runs/{args.run}">CI</a></p></div><p class="fine" data-copy="localizationNote">Website available in 12 languages.</p></section>')
page=root/'index.html';original=page.read_text(encoding='utf-8')
# The validated base section ends immediately before main; scope replacement to it.
start=original.index('<section id="download" class="section">');end=original.index('</main>',start)
assert original[start:end].endswith('</section>')
updated=original[:start]+''.join(section)+original[end:]
anchor='<a class="button outline" href="player.html" data-copy="open">Open Web Player</a></div><p class="fine" data-copy="preview">'
assert updated.count(anchor)==1
updated=updated.replace(anchor,anchor.replace('</div>','<a class="button outline" href="#download" data-copy="downloads">Downloads</a></div>'),1)
page.write_text(updated,encoding='utf-8')
css=root/'front.css';css.write_text(css.read_text(encoding='utf-8')+"""
/* Verified preview download catalogue — Form 2.0, content-first. */
#download .preview-group{margin:22px 0 30px;min-width:0}
#download h3{font-size:clamp(18px,2vw,23px);font-weight:650;letter-spacing:-.02em;margin:0 0 12px}
#download .download-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,235px),1fr));gap:12px}
#download .preview-download{min-height:88px;align-content:center;padding:16px;grid-template-columns:minmax(0,1fr) 24px;overflow-wrap:anywhere}
#download .preview-download strong{font-size:16px;line-height:1.35;min-width:0}
#download .preview-download span:nth-child(2){font-size:13px;line-height:1.4;min-width:0;justify-self:start}
#download .preview-download span:last-child{justify-self:center}
#download .preview-verification{border-top:1px solid var(--line);padding-top:22px;margin-top:24px;display:flex;flex-wrap:wrap;gap:8px 18px;align-items:center}
#download .preview-verification h3,#download .preview-verification p{flex-basis:100%}
#download .preview-verification a{min-height:44px;display:inline-flex;align-items:center;overflow-wrap:anywhere;text-decoration:underline;text-underline-offset:4px}
#download a:focus-visible{outline:2px solid currentColor;outline-offset:3px}
""",encoding='utf-8')
manifest={'version':'0.1.5','tag':tag,'source_commit':sha,'workflow_run':args.run,'assets':[{'name':n,'url':base+n,'size':assets[n]['size'],'sha256':sums.get(n,hashlib.sha256(checksum).hexdigest())} for n in names]}
(root/'download-manifest.json').write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
print('Published catalogue candidate:',len(names),'assets,',sha)
