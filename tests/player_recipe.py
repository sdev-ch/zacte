"""WEB-RECIPE-01: actual Chromium before/after captures, no mock UI.
Baseline runtime 62bc4c9 (published by workflow commit 96e0b55).
External origins are deliberately blocked; local radio and video must decode.
"""
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright
import subprocess,os,tempfile,json,mimetypes,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
site=root/'public-site';out=Path(os.environ.get('ZAP_OUT',tempfile.gettempdir()));out.mkdir(parents=True,exist_ok=True)
base='62bc4c9f7b113a3e2e4134bb45536df7807ee049'
if subprocess.run(['git','cat-file','-e',base+'^{commit}'],cwd=root,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL).returncode:
 subprocess.run(['git','fetch','--depth=1','origin',base],cwd=root,check=True)
old={}
for name in ('app.js','style.css','locales/fr.js','demo/catalog.js','demo/catalog-radio.m3u','demo/credits.html'):
 old[name]=subprocess.check_output(['git','show',base+':web/'+name],cwd=root)
version=json.loads((root/'package.json').read_text())['version']
for vendor in ('hls.min.js','dash.min.js','mpegts.js'):
 assert (site/'vendor'/vendor).stat().st_size>1000
mime={'.js':'application/javascript','.html':'text/html','.css':'text/css','.webm':'video/webm','.ogg':'audio/ogg','.jpg':'image/jpeg','.svg':'image/svg+xml','.json':'application/json'}
def router(before):
 def route(r):
  u=urlparse(r.request.url);name=u.path.removeprefix('/zacte/').lstrip('/') or 'index.html';f=site/name
  if u.hostname!='zacte.test' or not f.is_file():return r.abort()
  ct=mime.get(f.suffix,mimetypes.guess_type(f)[0] or 'application/octet-stream')
  if before and name in old:r.fulfill(status=200,body=old[name],content_type=ct)
  else:r.fulfill(status=200,path=str(f),content_type=ct)
 return route
def choose(p,key):
 b=p.locator('nav [data-action='+key+']')
 if b.count():
  b.click()
 else:
  p.locator('nav [data-action=more]').click()
  p.locator('[data-more-page='+key+']').click()
 p.wait_for_function('(k)=>page===k',arg=key)
def snapshot(p,phase,w,label):
 if phase=='After':
  p.evaluate("""()=>{for(const i of document.querySelectorAll('.main img[src*="/demo/art/"]'))i.loading='eager'}""")
  p.wait_for_function("""()=>[...document.querySelectorAll('.main img[src*="/demo/art/"]')].every(i=>i.complete&&i.naturalWidth>0)""",timeout=15000)
 p.screenshot(path=str(out/f'Zacte-Recipe-{phase}-{w}-{label}.png'),animations='disabled',full_page=True)
def read(p):
 return p.evaluate("""()=>({counts:Object.fromEntries(['live','radio','movie','series','podcast'].map(k=>[k,cfg.channels.filter(c=>c.media===k).length])),profile:document.documentElement.dataset.device,overflow:document.documentElement.scrollWidth>innerWidth,nav:[...document.querySelectorAll('nav button')].map(b=>({action:b.dataset.action,left:b.getBoundingClientRect().left,right:b.getBoundingClientRect().right})),unnamed:[...document.querySelectorAll('button')].filter(b=>b.getClientRects().length&&!b.innerText.trim()&&!b.getAttribute('aria-label')&&!b.title).map(b=>b.id||b.className),empty:[...document.querySelectorAll('.empty')].map(b=>b.innerText),version:document.querySelector('.version')?.innerText})""")
"""VISUAL-RECIPE-02: actual DOM geometry, contrast and media playback across themes.
No claim of human visual or physical device acceptance from automated checks.
"""
def player_geometry(pg,w,h,theme,state):
 issues=pg.locator('#player').evaluate("""p=>{const out=[],r=e=>e.getBoundingClientRect(),inside=(a,b)=>a.left>=b.left-1&&a.right<=b.right+1&&a.top>=b.top-1&&a.bottom<=b.bottom+1;for(const b of p.querySelectorAll('button[data-command-icon],.wall-pick')){if(!b.getClientRects().length||getComputedStyle(b).display==='none')continue;const x=r(b),s=b.querySelector('svg.command-glyph');if(!s)continue;const y=r(s);if(x.width<43.5||x.height<43.5||!inside(y,x)||Math.abs(x.x+x.width/2-y.x-y.width/2)>1||Math.abs(x.y+x.height/2-y.y-y.height/2)>1)out.push({id:b.id||b.className,button:x.toJSON(),glyph:y.toJSON()});}const prev=r(p.querySelector('#prev')),next=r(p.querySelector('#next')),status=r(p.querySelector('.player-signature'));if(Math.abs(prev.width-next.width)>1||Math.abs(prev.height-next.height)>1||Math.abs(prev.y-next.y)>1||status.width<80)out.push({issue:'transport asymmetry',prev:prev.toJSON(),next:next.toJSON(),status:status.toJSON()});if(p.scrollWidth>p.clientWidth+1)out.push({issue:'horizontal overflow'});return out}""")
 if issues:
  pg.screenshot(path=str(out/f'Zacte-Player-FAIL-{w}-{theme}-{state}.png'),animations='disabled')
  raise AssertionError((w,h,theme,state,issues))

def player_density(pg,w,h,theme,state):
 if not (w<=760 and h>w):return
 metrics=pg.locator('#player').evaluate("""p=>{const rect=e=>e.getBoundingClientRect(),header=rect(p.querySelector('.playerbar')),footer=rect(p.querySelector('.player-controls')),videos=[...p.querySelectorAll('#wallStage video')].filter(e=>e.getClientRects().length).map(rect),meta=[...p.querySelectorAll('.player-controls :is(#prev,#enhanceBtn,#signalBtn,#retry,#mute,#next)')].map(rect);return {chrome:header.height+footer.height,header:header.height,footer:footer.height,media:videos.reduce((n,r)=>n+r.height,0),content:p.scrollHeight,ys:meta.map(r=>r.y),overflow:p.scrollWidth>p.clientWidth}}""")
 # Measure actual content height rather than viewport clipping. Preserve 44px targets.
 ratio=metrics['media']/metrics['content']
 minimum=(.44 if w<=320 else .49) if state!='dual' else .54
 print('PLAYER DENSITY',w,h,theme,state,round(ratio,3),metrics,flush=True)
 assert metrics['header']<=110 and metrics['footer']<=106 and ratio>=minimum and not metrics['overflow'],(w,theme,state,metrics,ratio)
 assert max(metrics['ys'])-min(metrics['ys'])<=1,(w,theme,state,metrics)

def assert_immersive(pg,w,h,theme,state):
 metrics=pg.locator('#player').evaluate("""p=>{const r=e=>e.getBoundingClientRect(),a=r(p),s=r(p.querySelector('#wallStage')),f=r(p.querySelector('#full'));return {w:innerWidth,h:innerHeight,dialog:a.toJSON(),stage:s.toJSON(),button:f.toJSON(),mode:p.dataset.fullscreenMode,footer:getComputedStyle(p.querySelector('.player-controls')).display}}""")
 assert metrics['dialog']['width']>=metrics['w']-2 and metrics['dialog']['height']>=metrics['h']-2,(w,h,theme,state,metrics)
 assert metrics['stage']['width']>=metrics['dialog']['width']-2 and metrics['stage']['height']>=metrics['dialog']['height']-2,(w,h,theme,state,metrics)
 assert metrics['button']['width']>=44 and metrics['button']['right']<=metrics['w']+1 and metrics['footer']=='none',metrics
 assert metrics['mode'] in ('viewport','native'),metrics

def player_geometry_matrix(browser):
 for w,h in ((320,640),(390,844),(412,915),(844,390),(768,1024),(1280,800)):
  ctx=browser.new_context(viewport={'width':w,'height':h},reduced_motion='reduce',has_touch=w<=412,is_mobile=w<=412)
  pg=ctx.new_page();pg.route('**/*',router(False));pg.goto('https://zacte.test/zacte/player.html?showcase=1')
  pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&showcaseMode")
  for theme in ('aurora','mist','light'):
   choose(pg,'settings');pg.locator('.settings-tab[data-tab=appearance]').click();pg.locator('[data-action=theme][data-theme='+theme+']').click()
   choose(pg,'live');pg.locator('.tile[data-action=play]').first.click()
   pg.wait_for_function("()=>document.querySelector('#video').currentTime>.15")
   player_geometry(pg,w,h,theme,'single')
   player_density(pg,w,h,theme,'single')
   if w in (390,1280):
    # Actual user gesture, native Fullscreen API or explicit viewport fallback.
    pg.locator('#full').click()
    pg.wait_for_function("()=>document.querySelector('#player').classList.contains('player-expanded')")
    assert_immersive(pg,w,h,theme,'single')
    pg.screenshot(path=str(out/f'Zacte-Player-{w}-{theme}-fullscreen.png'),animations='disabled')
    pg.locator('#full').click()
    pg.wait_for_function("()=>!document.querySelector('#player').classList.contains('player-expanded')&&!document.fullscreenElement")
   assert pg.locator('[data-wall-count="4"]').is_visible() and pg.locator('[data-wall-count="4"]').is_enabled()
   assert pg.locator('#demoWallLimit').is_hidden()
   pg.locator('[data-wall-count="4"]').click()
   assert pg.locator('#demoWallLimit').is_visible()
   assert pg.locator('#wallStage video').count()==1
   assert pg.locator('[data-wall-count="1"]').get_attribute('aria-pressed')=='true'
   player_density(pg,w,h,theme,'single')
   if w in (390,1280):pg.screenshot(path=str(out/f'Zacte-Player-{w}-{theme}-single.png'),animations='disabled')
   pg.locator('[data-wall-count="2"]').click()
   pg.wait_for_function("()=>document.querySelectorAll('#wallStage video').length===2&&[...document.querySelectorAll('#wallStage video')].every(v=>v.readyState>=2&&v.videoWidth>0)")
   player_geometry(pg,w,h,theme,'dual')
   player_density(pg,w,h,theme,'dual')
   if w in (390,1280):
    pg.locator('#full').click()
    pg.wait_for_function("()=>document.querySelector('#player').classList.contains('player-expanded')")
    assert_immersive(pg,w,h,theme,'dual')
    pg.locator('#channelDrawerBtn').click()
    drawer=pg.locator('#webChannelsDialog')
    assert drawer.is_visible()
    assert drawer.locator('[aria-current=true]').count()==1
    assert drawer.locator('.drawer-pagination button:visible').count()==0
    assert drawer.evaluate("""e=>{const r=e.getBoundingClientRect(),rows=[...e.querySelectorAll('.drawer-channel')];return r.height<innerHeight-10&&r.width<innerWidth&&rows.every(b=>b.getBoundingClientRect().height>=44&&b.querySelector('.drawer-art').getBoundingClientRect().width===48)}""")
    pg.screenshot(path=str(out/f'Zacte-Player-{w}-{theme}-glass.png'),animations='disabled')
    drawer.locator('#webDrawerClose').click()
    assert pg.locator('#player').is_visible()
    pg.locator('#full').click()
    pg.wait_for_function("()=>!document.querySelector('#player').classList.contains('player-expanded')&&!document.fullscreenElement")
   rects=pg.locator('#wallStage video').evaluate_all("els=>els.map(e=>e.getBoundingClientRect().toJSON())")
   if w<=760 and h>w:
    assert abs(rects[0]['width']-rects[1]['width'])<2 and rects[1]['top']>=rects[0]['bottom'],rects
   else:assert abs(rects[0]['top']-rects[1]['top'])<2,rects
   pg.locator('[data-wall-count="4"]').click();assert pg.locator('#demoWallLimit').is_visible();assert pg.locator('#wallStage video').count()==2
   assert pg.locator('[data-wall-count="2"]').get_attribute('aria-pressed')=='true'
   if w in (390,1280):pg.screenshot(path=str(out/f'Zacte-Player-{w}-{theme}-demo-quad-notice.png'),animations='disabled')
   if w in (390,1280):pg.screenshot(path=str(out/f'Zacte-Player-{w}-{theme}-dual.png'),animations='disabled')
   pg.locator('#closePlayer').click()
   choose(pg,'live');pg.locator('.tile[data-action=play]').first.click()
   pg.wait_for_function("()=>Number.isFinite(video.duration)&&video.duration>0&&video.readyState>=2")
   pg.evaluate("()=>{video.currentTime=Math.max(0,video.duration-.15);video.play().catch(()=>{})}")
   pg.locator('#showcaseEnd').wait_for(state='visible',timeout=15000)
   player_geometry(pg,w,h,theme,'ended')
   player_density(pg,w,h,theme,'ended')
   assert pg.locator('#showcaseReplay').is_visible() and pg.locator('#showcaseLeave').is_visible()
   if w in (390,1280):pg.screenshot(path=str(out/f'Zacte-Player-{w}-{theme}-ended.png'),animations='disabled')
   pg.locator('#showcaseLeave').click()
  ctx.close()
 print('PASS PLAYER-CONTRACT-04: 54 screen/theme/state geometries, centered icons, symmetric transport, demo limit and responsive dual')

def visual_matrix(browser):
 records=[]
 for w,h in ((320,640),(390,844),(768,1024),(1280,800),(1920,1080)):
  ctx=browser.new_context(viewport={'width':w,'height':h},reduced_motion='reduce',has_touch=w<=390,is_mobile=w<=390)
  pg=ctx.new_page();pg.route('**/*',router(False))
  pg.goto('https://zacte.test/zacte/player.html?showcase=1')
  pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&showcaseMode")
  for theme in ('aurora','mist','light'):
   choose(pg,'settings');pg.locator('.settings-tab[data-tab=appearance]').click()
   pg.locator('[data-action=theme][data-theme='+theme+']').click()
   assert pg.locator('html').get_attribute('data-theme')==theme
   if w<=390:
    assert pg.locator('.settings-tab').evaluate_all("els=>els.every(e=>{const r=e.getBoundingClientRect();return r.left>=-1&&r.right<=innerWidth+1})")
   # Measure actual computed text and opaque backgrounds on the specific
   # controls. Transparent layers composite over the ancestor surface.
   contrast_js="""els=>{const rgb=s=>{const m=s.match(/[\\d.]+/g);return m?m.map(Number):[0,0,0,0]};const mix=(a,b)=>{const q=a[3]??1;return [0,1,2].map(i=>a[i]*q+b[i]*(1-q))};const lum=c=>c.slice(0,3).map(n=>n/255).map(n=>n<=.04045?n/12.92:((n+.055)/1.055)**2.4).reduce((s,n,i)=>s+n*[.2126,.7152,.0722][i],0);return els.filter(e=>e.getClientRects().length).map(e=>{let parents=[],p=e;while(p){parents.unshift(rgb(getComputedStyle(p).backgroundColor));p=p.parentElement}let bg=parents.reduce((b,a)=>mix(a,b),[255,255,255]);let fg=mix(rgb(getComputedStyle(e).color),bg);let l=[lum(fg),lum(bg)].sort((a,b)=>b-a);return {label:e.innerText||e.getAttribute('aria-label'),ratio:(l[0]+.05)/(l[1]+.05),fg,bg}})}"""
   result=pg.locator('.settings-tab,.themechoice').evaluate_all(contrast_js)
   assert result and min(x['ratio'] for x in result)>=4.5,(w,theme,result)
   pg.screenshot(path=str(out/f'Zacte-Visual-{w}-{theme}-settings.png'),animations='disabled')
   choose(pg,'home')
   pg.wait_for_function("""()=>[...document.querySelectorAll('.media-shelf img')].every(i=>i.complete&&i.naturalWidth>0&&getComputedStyle(i).visibility==='visible')""")
   assert not read(pg)['overflow'],(w,theme,'home')
   assert pg.locator('.media-shelf img').first.bounding_box()['y']<h,(w,theme,'media below fold')
   pg.screenshot(path=str(out/f'Zacte-Visual-{w}-{theme}-home.png'),animations='disabled')
   records.append({'width':w,'height':h,'theme':theme,'settingsContrast':result,'overflow':False})
   if w in (390,1280):
    choose(pg,'live');pg.locator('.tile[data-action=play]').first.click()
    pg.wait_for_function("()=>document.querySelector('#video').currentTime>.15")
    pg.locator('[data-wall-count="2"]').click()
    pg.wait_for_function("()=>document.querySelectorAll('#wallStage video').length===2&&[...document.querySelectorAll('#wallStage video')].every(v=>v.readyState>=2&&v.videoWidth>0)")
    assert pg.locator('.wall-pick').count()==2
    assert pg.locator('.wall-select').last.get_attribute('aria-label')
    pg.locator('.wall-select').last.click()
    assert pg.locator('.wall-select').last.get_attribute('aria-pressed')=='true'
    assert pg.evaluate("()=>[...document.querySelectorAll('#wallStage video')].filter(v=>!v.muted).length===1")
    contrast=pg.locator('#wallStage .wall-select,#wallStage .wall-pick').evaluate_all(contrast_js)
    assert contrast and min(x['ratio'] for x in contrast)>=4.5,(w,theme,contrast)
    records[-1]['multiViewContrast']=contrast
    pg.screenshot(path=str(out/f'Zacte-Visual-{w}-{theme}-dual.png'),animations='disabled')
    assert pg.locator('[data-wall-count="4"]').is_visible() and pg.locator('[data-wall-count="4"]').is_enabled()
    pg.locator('[data-wall-count="4"]').click()
    assert pg.locator('#demoWallLimit').is_visible()
    assert pg.locator('#wallStage video').count()==2
    pg.locator('#closePlayer').click()
    pg.evaluate("()=>{const rows=cfg.channels.map(c=>({...c,source:'quad-test'}));exitDemo(false);cfg.channels=rows;nav('live');startPlayer(rows[0].id)}")
    pg.locator('[data-wall-count="4"]').click()
    pg.wait_for_function("()=>document.querySelectorAll('#wallStage video').length===4&&[...document.querySelectorAll('#wallStage video')].every(v=>v.readyState>=2&&v.videoWidth>0)")
    pg.screenshot(path=str(out/f'Zacte-Visual-{w}-{theme}-quad.png'),animations='disabled')
    pg.locator('[data-wall-count="1"]').click()
    pg.locator('#closePlayer').click()
    pg.evaluate("startShowcase()")
   (out/'Zacte-Visual-Matrix.json').write_text(json.dumps(records,ensure_ascii=False,indent=2),encoding='utf-8')
  ctx.close()
 print('PASS VISUAL-RECIPE-02: five viewport sizes, three themes, measured control text contrast and decoded MultiView')

def assert_card_geometry(pg,w,theme,screen,layout):
 pg.wait_for_function("""()=>[...document.querySelectorAll('.media-card .tilelogo img')].every(i=>i.complete&&i.naturalWidth>0)""",timeout=15000)
 problems=pg.locator('.media-card').evaluate_all("""cards=>{const fail=[];const rect=e=>e.getBoundingClientRect();const hit=(a,b)=>Math.min(a.right,b.right)-Math.max(a.left,b.left)>1&&Math.min(a.bottom,b.bottom)-Math.max(a.top,b.top)>1;const inside=(a,b)=>a.left>=b.left-1&&a.top>=b.top-1&&a.right<=b.right+1&&a.bottom<=b.bottom+1;for(const card of cards){const nodes=['.tilelogo','.tiletitle','.tilemeta','.tileprogress','.favbtn'].map(k=>[k,card.querySelector(k)]).filter(x=>x[1]);const label=card.querySelector('.tiletitle')?.textContent;const outer=rect(card);for(const [k,n] of nodes){const r=rect(n);if(!inside(r,outer)||r.width<=0||r.height<=0)fail.push({label,issue:'outside/zero '+k,rect:r.toJSON(),card:outer.toJSON()});if((k==='.tiletitle'||k==='.tilemeta')&&(n.scrollWidth>n.clientWidth+1||n.scrollHeight>n.clientHeight+1))fail.push({label,issue:'clipped '+k});}for(let i=0;i<nodes.length;i++)for(let j=i+1;j<nodes.length;j++)if(hit(rect(nodes[i][1]),rect(nodes[j][1])))fail.push({label,issue:'collision '+nodes[i][0]+' / '+nodes[j][0],a:rect(nodes[i][1]).toJSON(),b:rect(nodes[j][1]).toJSON()});const star=rect(card.querySelector('.favbtn'));if(star.width<44||star.height<44)fail.push({label,issue:'favorite target too small'});const art=rect(card.querySelector('.tilelogo'));const title=rect(card.querySelector('.tiletitle'));if(card.closest('.listview')?title.left<art.right+5:title.top<art.bottom+5)fail.push({label,issue:'missing separation between artwork and text'});}return fail}""")
 if problems:
  pg.screenshot(path=str(out/f'Zacte-Geometry-FAIL-{w}-{theme}-{screen}-{layout}.png'),animations='disabled',full_page=True)
  raise AssertionError(json.dumps({'width':w,'theme':theme,'screen':screen,'layout':layout,'defects':problems},ensure_ascii=False))
 assert not read(pg)['overflow'],(w,theme,screen,layout,'page overflow')
 return pg.locator('.media-card').count()

def card_geometry_matrix(browser):
 report=[]
 for w,h in ((320,640),(360,800),(390,844),(412,915),(844,390),(768,1024),(1280,800),(1920,1080)):
  ctx=browser.new_context(viewport={'width':w,'height':h},reduced_motion='reduce',has_touch=w<=412,is_mobile=w<=412)
  pg=ctx.new_page();pg.route('**/*',router(False))
  pg.goto('https://zacte.test/zacte/player.html?showcase=1')
  pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&showcaseMode")
  for theme in ('aurora','mist','light'):
   print(f'CARD GEOMETRY {w}x{h} / {theme}',flush=True)
   try:choose(pg,'settings')
   except Exception:
    pg.screenshot(path=str(out/f'Zacte-Geometry-FAIL-{w}-{theme}-navigation.png'),animations='disabled')
    print(pg.locator('nav button').evaluate_all("els=>els.map(e=>({action:e.dataset.action,rect:e.getBoundingClientRect().toJSON()}))"),flush=True)
    raise
   pg.locator('.settings-tab[data-tab=appearance]').click()
   pg.locator('[data-action=theme][data-theme='+theme+']').click()
   for layout in ('grid','list'):
    if pg.evaluate("()=>prefs.layout")!=layout:
     pg.locator('[data-settings-page=appearance] [data-action=layout]').click()
    assert pg.evaluate("()=>prefs.layout")==layout
    for screen in ('home','live','radio','movies','favorites','search'):
     choose(pg,screen)
     n=assert_card_geometry(pg,w,theme,screen,layout)
     assert n>0,(w,theme,screen,layout,'empty fixture')
     if screen=='home':
      assert pg.locator('.media-shelf .tilelogo').first.bounding_box()['y']<h,(w,theme,layout,'first media below fold')
     report.append({'width':w,'height':h,'theme':theme,'screen':screen,'layout':layout,'cards':n,'collisions':0})
     (out/'Zacte-Geometry-Report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
     if screen in ('home','movies') and w in (360,390,768,1280):
      pg.screenshot(path=str(out/f'Zacte-Geometry-{w}-{theme}-{screen}-{layout}.png'),animations='disabled',full_page=True)
    choose(pg,'settings');pg.locator('.settings-tab[data-tab=appearance]').click()
   (out/'Zacte-Geometry-Report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
  ctx.close()
 print('PASS CARD CONTRACT: 288 viewport/theme/layout/screen combinations; no overlap, bounds or clipping')

report=[]
with sync_playwright() as p:
 browser=p.chromium.launch(headless=True,args=['--no-sandbox','--disable-dev-shm-usage'])
 player_geometry_matrix(browser)
 card_geometry_matrix(browser)
 # Execute baseline first for each dimension; distinguish previous fixes from remaining defects.
 for before in (True,False):
  phase='Before' if before else 'After'
  for w,h in ((390,844),(1280,800),(1920,1080)):
   ctx=browser.new_context(viewport={'width':w,'height':h},is_mobile=w==390,has_touch=w==390,reduced_motion='reduce',accept_downloads=True)
   pg=ctx.new_page();pg.route('**/*',router(before));errors=[];pg.on('pageerror',lambda e:errors.append(str(e)))
   pg.goto('https://zacte.test/zacte/player.html?showcase=1')
   pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&showcaseMode")
   snapshot(pg,phase,w,'home');row={'phase':phase,'size':[w,h],'home':read(pg)}
   if not before:
    assert pg.locator('.media-shelf .tilelogo img').evaluate_all("els=>els.every(i=>i.complete&&i.naturalWidth>0&&getComputedStyle(i).visibility==='visible')")
    assert pg.locator('.media-shelf').first.bounding_box()['y']<h
    assert pg.locator('.showcase-story').bounding_box()['y']>pg.locator('.media-shelf').last.bounding_box()['y']
    if w==390:assert pg.locator('.media-shelf .tilelogo img').first.bounding_box()['y']<h-100
   # Baseline nav buttons can be clipped; invoke same application action for the baseline
   # so each failing screen can still be captured. The candidate uses real visible controls.
   def go(k):
    if before:pg.evaluate('(k)=>nav(k)',k)
    else:choose(pg,k)
   for key in ('radio','movies','guide','favorites'):
    go(key);snapshot(pg,phase,w,key);row[key]=read(pg)
    if key=='guide':
     row['guide']['current']=pg.locator('.guide-row .current strong').count()
     row['guide']['next']=pg.locator('.guide-row:not(.header)>div:last-child strong').count()
     if not before:
      assert row['guide']['current']==row['guide']['next']==4
      assert pg.locator('.next-program').first.is_visible()
      if w==390:
       assert pg.locator('.guide-next-label').first.is_visible()
       assert pg.locator('.next-program').first.bounding_box()['y']>pg.locator('.guide-row .current').first.bounding_box()['y']
    if not before and key in ('radio','movies'):
     assert pg.locator('.tile[data-action=play]').count()==(4 if key=='radio' else 6)
     assert pg.locator('.tiletitle').first.evaluate("(e)=>getComputedStyle(e).whiteSpace==='normal'")
     assert pg.locator('.tiletitle').evaluate_all("els=>els.every(e=>e.scrollHeight<=e.clientHeight+1&&e.scrollWidth<=e.clientWidth+1)"), 'visible media title clipped'
     assert pg.locator('.tilemeta>span').evaluate_all("els=>els.every(e=>e.scrollHeight<=e.clientHeight+1&&e.scrollWidth<=e.clientWidth+1)"), 'visible media metadata clipped'
     assert pg.locator('.favbtn').first.evaluate("(e)=>e.getBoundingClientRect().width>=44&&e.getBoundingClientRect().height>=44")
   pg.evaluate("()=>{cfg.favorites=[];render()}")
   snapshot(pg,phase,w,'empty-favorites');row['emptyFavorite']=read(pg)
   if not before:
    assert pg.locator('#results .empty [data-action=home]').is_visible()
    pg.locator('#results .empty [data-action=home]').click()
    # Actual local radio playback and audio decode.
    go('radio')
    for id in ('showcase4','showcase5'):
     pg.locator('.tile[data-id='+id+']').click()
     pg.wait_for_function("()=>document.querySelector('#video').currentTime>.2&&document.querySelector('#video').webkitAudioDecodedByteCount>0",timeout=15000)
     assert pg.locator('#radioStage').is_visible()
     pg.locator('#closePlayer').click()
    go('home')
    assert pg.locator('.version').text_content().strip()==version
    assert version in pg.locator('.signature-footer').inner_text()
    assert not pg.locator('#toast').evaluate("(e)=>e.classList.contains('show')") 
    assert pg.locator('.signature-footer .about-link').get_attribute('aria-label')
    assert pg.locator('.signature-footer .about-link').evaluate("(e)=>e.getBoundingClientRect().height>=44")
    if w==390:
     assert pg.locator('nav [data-action=more]').is_visible()
     assert pg.evaluate("()=>[...document.querySelectorAll('nav button')].every(b=>{const r=b.getBoundingClientRect();return r.left>=-1&&r.right<=innerWidth+1})")
     trigger=pg.locator('nav [data-action=more]');trigger.focus();pg.keyboard.press('Enter')
     pg.locator('#moreNavigation').wait_for(state='visible')
     assert set(pg.locator('[data-more-page]').evaluate_all("els=>els.map(e=>e.dataset.morePage)"))=={'movies','media','guide','favorites','search','settings'}
     pg.keyboard.press('Escape');pg.locator('#moreNavigation').wait_for(state='hidden')
     pg.wait_for_function("()=>document.activeElement?.dataset.action==='more'")
     snapshot(pg,phase,w,'mobile-menu-focus')
    sound=pg.locator('.topbar .soundbtn')
    if not sound.is_visible():
     go('settings');pg.locator('.settings-tab[data-tab=appearance]').click()
     sound=pg.locator('[data-settings-page=appearance] [data-action=sound]')
    assert sound.is_visible() and sound.get_attribute('aria-pressed')=='false'
    assert sound.get_attribute('aria-label') or sound.inner_text().strip()
    sound.click();assert sound.get_attribute('aria-pressed')=='true'
    sound.click();assert sound.get_attribute('aria-pressed')=='false'
    go('home')
    # Download exact relative XMLTV fixture, prove current + future for all four channels.
    with pg.expect_download() as d:pg.locator('[data-action=demoGuideDownload]').click()
    xml=ET.parse(d.value.path()).getroot()
    assert len(xml.findall('channel'))==4 and len(xml.findall('programme'))>=4*2
   # Use actual language switch and retain demo catalog.
   language=pg.locator('.topbar [data-action=language][data-lang=fr]')
   if language.is_visible():language.click()
   else:
    go('settings')
    pg.locator('.settings-tab[data-tab=appearance]').click()
    pg.locator('.language-grid [data-lang=fr]').click()
   pg.wait_for_function("()=>document.documentElement.lang==='fr'&&showcaseMode")
   go('search');snapshot(pg,phase,w,'fr-search');row['frSearch']=pg.locator('.pagehead').inner_text()
   go('radio');row['frRadio']=pg.locator('.main').inner_text()
   if not before:
    assert 'DISCOVER' not in row['frSearch']
    assert 'Radio démo 1' in row['frRadio'] and 'Radio · recorded music' not in row['frRadio']
    assert not read(pg)['overflow']
    # Empty ordinary library, not just empty demo filter.
    pg.goto('https://zacte.test/zacte/player.html')
    pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&!demoMode")
    for k in ('radio','movies','favorites'):
     choose(pg,k)
     assert pg.locator('#results .empty button').count()>0
    assert not errors,errors
   report.append(row)
   (out/'Zacte-Recipe-Report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
   ctx.close()
 # Controlled network/codec failure and real recovery on the same source.
 recovery=browser.new_context(viewport={'width':1280,'height':800},reduced_motion='reduce')
 pg=recovery.new_page();pg.route('**/*',router(False));failed={'value':True}
 def recover_route(r):
  if failed['value']:r.fulfill(status=503,body='Unavailable',content_type='text/plain')
  else:r.fulfill(status=200,path=str(site/'demo/aurora.webm'),content_type='video/webm')
 pg.route('**/recovery.webm',recover_route)
 pg.goto('https://zacte.test/zacte/player.html')
 pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 pg.locator('[data-action=choiceNone]').click()
 choose(pg,'guide');pg.locator('[data-action=configureGuide]').click()
 assert pg.locator('[data-tab=guide]').get_attribute('aria-selected')=='true'
 pg.evaluate("""()=>{addM3u('#EXTM3U\\n#EXTINF:-1 group-title="Actualité",Écran de récupération\\nhttps://zacte.test/zacte/recovery.webm\\n#EXTINF:-1 group-title="Actualité",Second écran\\nhttps://zacte.test/zacte/demo/horizon.webm','Recovery','','',true,'m3u','live');persist()}""")
 choose(pg,'live')
 pg.locator('#searchInput').fill('  ecran DE RECUPERATION  ')
 assert pg.locator('.tile[data-action=play]').count()==1
 pg.locator('#searchInput').fill('no-match-12345');assert pg.locator('[data-action=clearLibraryFilters]').is_visible()
 pg.locator('[data-action=clearLibraryFilters]').click();assert pg.locator('.tile[data-action=play]').count()==2
 pg.locator('.tile[data-action=play]').filter(has_text='Écran de récupération').click()
 pg.wait_for_function("()=>document.querySelector('#video').error&&document.querySelector('#playerStatus').textContent.includes('unavailable')")
 assert pg.locator('#playbackNotice').is_visible()
 assert pg.locator('#playbackNoticeRetry').is_visible()
 assert pg.locator('#playbackNoticeClose').is_visible()
 snapshot(pg,'After',1280,'network-error')
 failed['value']=False
 pg.locator('#playbackNoticeRetry').click()
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>.2&&document.querySelector('#video').webkitAudioDecodedByteCount>0&&document.querySelector('#playerStatus').textContent==='Playing'",timeout=15000)
 assert not pg.locator('#playbackNotice').is_visible()
 snapshot(pg,'After',1280,'network-recovery')
 # Keep one old play promise pending, switch using a real control, and reject
 # the old request only after the new media has actually started decoding.
 pg.evaluate("""()=>{const original=HTMLMediaElement.prototype.play;HTMLMediaElement.prototype.play=function(){HTMLMediaElement.prototype.play=original;return new Promise((resolve,reject)=>{window.rejectOldPlay=reject;});};}""")
 pg.locator('#retry').click()
 pg.wait_for_function("()=>typeof window.rejectOldPlay==='function'")
 pg.locator('#next').click()
 pg.wait_for_function("()=>document.querySelector('#playingName').textContent==='Second écran'&&document.querySelector('#video').currentTime>.2&&document.querySelector('#playerStatus').textContent==='Playing'",timeout=15000)
 assert pg.evaluate("""async()=>{window.rejectOldPlay(new Error('stale request'));await Promise.resolve();await Promise.resolve();return document.querySelector('#playerStatus').textContent==='Playing'}""")
 pg.locator('#closePlayer').click()
 assert not pg.locator('#player').is_visible()
 recovery.close()
 # Local resume: actual finite video, user-owned library, reload, resume and restart.
 continuity=browser.new_context(viewport={'width':1280,'height':800},reduced_motion='reduce')
 pg=continuity.new_page();pg.route('**/*',router(False))
 pg.goto('https://zacte.test/zacte/player.html')
 pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 pg.locator('[data-action=choiceNone]').click()
 pg.evaluate("""()=>addM3u('#EXTM3U\\n#EXTINF:-1,Local continuity fixture\\nhttps://zacte.test/zacte/demo/coast-documentary.webm','Continuity','','',true,'m3u','movie')""")
 choose(pg,'movies');pg.locator('.tile[data-action=play]').click()
 pg.wait_for_function("()=>document.querySelector('#video').duration>12&&document.querySelector('#video').currentTime>.2")
 pg.evaluate("()=>{document.querySelector('#video').currentTime=8}")
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>=8&&!document.querySelector('#video').seeking")
 pg.locator('#closePlayer').click()
 pg.wait_for_function("()=>JSON.parse(localStorage.getItem('zacte-movie-positions-v1')||'[]').some(x=>x[1].at>=8)")
 pg.reload();pg.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 choose(pg,'home');pg.locator('.resume-library [data-action=play]').click()
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>=8&&!document.querySelector('#video').seeking",timeout=12000)
 pg.locator('#closePlayer').click()
 pg.locator('.resume-library [data-action=movieRestart]').wait_for(state='visible')
 assert 'Resume live TV' not in pg.locator('.main').inner_text()
 assert 'TV worlds' not in pg.locator('.main').inner_text()
 snapshot(pg,'After',1280,'continue-watching')
 pg.locator('.resume-library [data-action=movieRestart]').click()
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>.1&&document.querySelector('#video').currentTime<3")
 pg.locator('#closePlayer').click()
 pg.locator('.resume-library').wait_for(state='detached')
 choose(pg,'movies');pg.locator('.tile[data-action=play]').click()
 pg.wait_for_function("()=>document.querySelector('#video').duration>12&&document.querySelector('#video').currentTime>.2")
 pg.evaluate("()=>{document.querySelector('#video').currentTime=9}")
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>=9&&!document.querySelector('#video').seeking")
 pg.locator('#closePlayer').click()
 choose(pg,'home')
 pg.locator('.resume-library [data-action=play]').click()
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>=9&&!document.querySelector('#video').seeking")
 # Play naturally through the remaining duration. A seek to the final
 # fraction of a second may fall beyond the last decodable WebM keyframe.
 pg.evaluate("()=>document.querySelector('#video').play()")
 try:
  pg.wait_for_function("()=>document.querySelector('#video').ended",timeout=30000)
 except Exception:
  print('Completion diagnostics:',pg.locator('#video').evaluate("v=>({time:v.currentTime,duration:v.duration,paused:v.paused,ready:v.readyState,error:v.error?.code,seeking:v.seeking,loop:v.loop,buffered:Array.from({length:v.buffered.length},(_,i)=>[v.buffered.start(i),v.buffered.end(i)])})"),flush=True)
  snapshot(pg,'After',1280,'completion-failure')
  raise
 pg.locator('#closePlayer').click()
 pg.wait_for_function("()=>JSON.parse(localStorage.getItem('zacte-movie-positions-v1')||'[]').length===0")
 # Record again for demo isolation and explicit deletion tests.
 choose(pg,'movies');pg.locator('.tile[data-action=play]').click()
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>.2")
 pg.evaluate("()=>{document.querySelector('#video').currentTime=7}")
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>=7&&!document.querySelector('#video').seeking")
 pg.locator('#closePlayer').click()
 # The demo must never write real local progress; it remains a separate library.
 prior=pg.evaluate("()=>localStorage.getItem('zacte-movie-positions-v1')")
 pg.goto('https://zacte.test/zacte/player.html?showcase=1')
 pg.wait_for_function("()=>showcaseMode&&document.documentElement.dataset.ready==='true'")
 assert not pg.locator('.resume-library').count()
 choose(pg,'settings');pg.locator('.settings-tab[data-tab=appearance]').click()
 assert not pg.locator('[data-action=movieResumeToggle],[data-action=movieResumeClear]').count()
 assert pg.evaluate("()=>localStorage.getItem('zacte-movie-positions-v1')")==prior
 pg.goto('https://zacte.test/zacte/player.html')
 pg.wait_for_function("()=>!demoMode&&document.documentElement.dataset.ready==='true'")
 choose(pg,'home');pg.locator('.resume-library [data-action=movieForget]').click()
 assert not pg.locator('.resume-library').count()
 assert pg.evaluate("()=>JSON.parse(localStorage.getItem('zacte-movie-positions-v1')).length===0")
 choose(pg,'movies');pg.locator('.tile[data-action=play]').click()
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>.2")
 pg.evaluate("()=>{document.querySelector('#video').currentTime=6}")
 pg.wait_for_function("()=>document.querySelector('#video').currentTime>=6&&!document.querySelector('#video').seeking")
 pg.locator('#closePlayer').click()
 choose(pg,'settings');pg.locator('.settings-tab[data-tab=appearance]').click()
 pg.locator('[data-action=movieResumeToggle]').click()
 assert pg.locator('[data-action=movieResumeToggle]').get_attribute('aria-pressed')=='false'
 assert pg.evaluate("()=>JSON.parse(localStorage.getItem('zacte-movie-positions-v1')).length===0")
 continuity.close()
 visual_matrix(browser)
 browser.close()
(out/'Zacte-Recipe-Report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
print('PASS WEB-RECIPE-01: baseline/candidate captures, three viewports, offline local radio, guide, More, empty states, French, version')
