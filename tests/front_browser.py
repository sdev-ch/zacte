"""Public landing and finite demo acceptance; actual WebM, no fake UI."""
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright
import os, subprocess, tempfile
root=Path(__file__).resolve().parents[1]
out=Path(os.environ.get('ZAP_OUT',tempfile.gettempdir()));out.mkdir(parents=True,exist_ok=True)
subprocess.run(['node',str(root/'scripts/site.cjs')],check=True)
site=root/'public-site'
subprocess.run([os.environ.get('PYTHON','python'),str(root/'tests/player_recipe.py')],check=True)
with sync_playwright() as p:
 browser=p.chromium.launch(headless=True,args=['--no-sandbox','--disable-dev-shm-usage'])
 page=browser.new_page(viewport={'width':1440,'height':900},reduced_motion='reduce')
 errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
 def route(r):
  u=urlparse(r.request.url);f=site/(u.path.removeprefix('/zacte/').lstrip('/') or 'index.html')
  types={'.html':'text/html','.css':'text/css','.js':'application/javascript','.svg':'image/svg+xml','.webm':'video/webm','.ogg':'audio/ogg','.jpg':'image/jpeg','.json':'application/json'}
  if u.hostname=='zacte.test' and f.is_file():r.fulfill(status=200,path=str(f),content_type=types.get(f.suffix,'application/octet-stream'))
  else:r.abort()
 page.route('**/*',route)
 page.goto('https://zacte.test/zacte/')
 page.locator('h1').wait_for()
 assert page.locator('.hero h1').inner_text().replace('\n',' ')=='Your media. Your time.'
 assert page.locator('svg.hero-mark path').count()==2
 assert page.locator('svg.hero-mark path[pathLength="1"]').count()==2
 assert page.locator('svg.hero-mark .hook-a').evaluate("e=>getComputedStyle(e).animationName")== 'none' # reduced motion
 assert page.locator('header .brand img').get_attribute('src')=='brand/form-mark-2.svg'
 assert page.locator('#suite article').count()==4
 assert page.locator('#philosophy h2').inner_text().replace('\n',' ')=='THE END OF ENDLESS SCROLLING.'
 assert page.locator('main #aio').count()==0
 assert not page.locator('#aio').is_visible()
 page.locator('#aioTrigger').click()
 assert 'AI-assisted engineering' in page.locator('#aioTitle').inner_text()
 page.keyboard.press('Escape')
 page.locator('#aio').wait_for(state='hidden')
 assert page.locator('.hero img.product-capture').count()==0
 assert page.locator('img[src*="Zacte-Pulse-Mobile-Portrait"],img[src*="Zacte-Language-"]').count()==0
 assert page.locator('[data-copy=localizationNote]').inner_text()=='Website available in 12 languages.'
 assert page.locator('.hero svg.opening-art').count()==1
 assert page.locator('.hero-film .hero-fragment').count()==8
 page.emulate_media(reduced_motion='no-preference')
 page.evaluate("()=>scrollTo(0,0)")
 page.wait_for_function("()=>Number(document.querySelector('.hero-film').dataset.heroProgress)<.1")
 page.evaluate("()=>scrollTo(0,document.querySelector('.editorial-hero').offsetHeight*.65)")
 page.wait_for_function("()=>Number(document.querySelector('.hero-film').dataset.heroProgress)>.55")
 assert float(page.locator('#hero-identity-film').get_attribute('opacity'))>.5
 page.evaluate("()=>scrollTo(0,0)")
 page.wait_for_function("()=>Number(document.querySelector('.hero-film').dataset.heroProgress)<.1")
 page.emulate_media(reduced_motion='reduce')
 proof=page.locator('details.runtime-evidence')
 assert proof.count()==1 and proof.get_attribute('open') is None
 proof.locator('summary').click()
 for im in page.locator('img.product-capture').all():
  im.scroll_into_view_if_needed();page.wait_for_function('(im)=>im.complete&&im.naturalWidth>0',arg=im.element_handle(),timeout=10000)
 proof.locator('summary').click()
 assert proof.get_attribute('open') is None
 page.evaluate('()=>window.scrollTo(0,0)')
 def assert_layout(label):
  # Capture the actual failing layout and identify overflowing elements; no hidden overflow fix.
  report=page.evaluate("""()=>({width:innerWidth,document:document.documentElement.scrollWidth,overflow:[...document.querySelectorAll('body *')].filter(e=>{const r=e.getBoundingClientRect();return r.width>0&&(r.right>innerWidth+1||r.left< -1)&&getComputedStyle(e).position!=='absolute'}).slice(0,20).map(e=>({tag:e.tagName,cls:String(e.className),text:(e.textContent||'').trim().slice(0,60),left:e.getBoundingClientRect().left,right:e.getBoundingClientRect().right}))})""")
  if report['document']>report['width']:
   page.screenshot(path=str(out/f'Zacte-Layout-Failure-{label}.png'),animations='disabled',full_page=True)
   raise AssertionError(f'{label}: {report}')
 def choose_language(code):
  page.locator('#language').click()
  page.locator(f'[data-language-choice="{code}"]').click()
  page.locator('#languagePanel').wait_for(state='hidden')
  page.wait_for_function("()=>document.querySelector('#language').getAttribute('aria-expanded')==='false'")
 def choose_theme(mode):
  page.locator('#theme').click()
  page.locator(f'[data-theme-choice="{mode}"]').click()
  page.locator('#themePanel').wait_for(state='hidden')
 assert page.locator('header select').count()==0
 page.locator('#language').click()
 assert page.locator('#languageChoices button').count()==12
 assert page.locator('#languageChoices [aria-pressed=true]').count()==1
 assert page.evaluate("()=>[...document.querySelectorAll('#languageChoices button')].every(b=>b.getBoundingClientRect().height>=44)")
 page.screenshot(path=str(out/'Zacte-Language-Desktop.png'),animations='disabled')
 page.keyboard.press('Escape')
 page.locator('#languagePanel').wait_for(state='hidden')
 page.wait_for_function("()=>document.activeElement.id==='language'")
 for language in ['en','fr','ar','es','de','pt','ja','ru','it','zh','id','hi']:
  choose_language(language)
  assert page.locator('html').get_attribute('lang')==('zh-Hans' if language=='zh' else language)
  if language!='en':
   assert page.locator('.hero h1').inner_text().replace('\n',' ')!='Your media. Your time.'
  assert page.locator('html').get_attribute('dir')==('rtl' if language=='ar' else 'ltr')
  assert 'Zacte Browser Desktop' in page.locator('[data-copy=olderBuild]').inner_text()
  assert 'gecko' not in page.locator('[data-copy=olderBuild]').inner_text().lower()
  if language=='fr':
   assert 'Vos médias.' in page.locator('h1').inner_text()
  for width in [320,390,768,1024,1440]:
   page.set_viewport_size({'width':width,'height':900})
   assert_layout(f'{language}-{width}')
   if width==1440 or (language in ['en','fr','ar'] and width in [320,390]):
    page.screenshot(path=str(out/f'Zacte-Front-{language}-{width}.png'),animations='disabled',full_page=True)
 page.set_viewport_size({'width':390,'height':844})
 page.locator('#language').click()
 assert page.locator('#languagePanel').evaluate('(d)=>{const r=d.getBoundingClientRect();return r.left>=0&&r.right<=innerWidth&&r.bottom<=innerHeight}')
 page.screenshot(path=str(out/'Zacte-Language-Mobile.png'),animations='disabled')
 page.keyboard.press('Escape')
 page.locator('#languagePanel').wait_for(state='hidden')
 page.locator('#menu').click()
 assert page.locator('#menuPanel a').count()==7
 page.screenshot(path=str(out/'Zacte-Menu-Mobile.png'),animations='disabled')
 page.keyboard.press('Escape')
 page.locator('#menuPanel').wait_for(state='hidden')
 choose_language('fr')
 assert 'Vos médias.' in page.locator('h1').inner_text()
 page.locator('#aioTrigger').click()
 assert 'Ingénierie assistée par l’IA' in page.locator('#aioTitle').inner_text()
 page.keyboard.press('Escape')
 page.locator('#aio').wait_for(state='hidden')
 for mode in ['light','mist','dark']:
  choose_theme(mode)
  assert page.locator('html').get_attribute('data-theme')==mode
  assert_layout(f'fr-{mode}')
  page.screenshot(path=str(out/f'Zacte-Front-Theme-{mode}.png'),animations='disabled')
 choose_language('zh')
 page.reload(wait_until='domcontentloaded')
 page.wait_for_function("()=>document.documentElement.lang==='zh-Hans'")
 assert page.evaluate("()=>localStorage.getItem('zapnoria-language')===null")
 choose_language('en')
 page.set_viewport_size({'width':1440,'height':900})
 page.emulate_media(reduced_motion='no-preference')
 story=page.locator('.story-stage')
 assert story.locator('.story-scene').count()==4
 for n in [1,2,3,4]:
  page.locator(f'#story-{n}').evaluate("(e)=>e.scrollIntoView({block:'center',behavior:'instant'})")
  page.wait_for_function(f"()=>document.querySelector('.story-stage').dataset.scene==='{n}'")
  assert story.locator(f'[data-story-pick="{n}"]').get_attribute('aria-pressed')=='true'
 # Observe actual persistent SVG geometry as scroll moves forward and backward.
 def position_chapter(fraction):
  page.locator('#story-1').evaluate("(e,f)=>{const r=e.getBoundingClientRect();window.scrollTo({top:scrollY+r.top+r.height*f-innerHeight*.5,behavior:'instant'})}",fraction)
  page.wait_for_function(f"()=>Math.abs(Number(document.querySelector('.story-stage').style.getPropertyValue('--story-p'))-{fraction})<.08")
  return story.locator('.film-tile').first.evaluate("(e)=>({opacity:Number(e.getAttribute('opacity')),transform:e.getAttribute('transform')})")
 assert story.locator('.film-world').is_visible()
 early=position_chapter(.30);late=position_chapter(.70);back=position_chapter(.30)
 assert late['opacity']<early['opacity'] and late['transform']!=early['transform'],(early,late)
 assert back['transform']==early['transform'] or abs(back['opacity']-early['opacity'])<.02,(early,back)
 page.screenshot(path=str(out/'Zacte-Story-Control.png'),animations='allow')
 page.emulate_media(reduced_motion='reduce')
 story.locator('[data-story-pick="2"]').click()
 page.wait_for_function("()=>document.querySelector('.story-stage').dataset.scene==='2'")
 assert page.locator('#brandSound').count()==0
 page.locator('#brandReplay').click()
 page.emulate_media(reduced_motion='no-preference')
 scene=page.locator('.ecosystem-graphic')
 assert scene.locator('svg .vector-link').count()==3
 if page.evaluate("()=>CSS.supports('animation-timeline:view()')"):
  page.evaluate("()=>window.scrollTo({top:document.querySelector('.ecosystem-graphic').getBoundingClientRect().top+scrollY-innerHeight+100,behavior:'instant'})")
  page.wait_for_timeout(150)
  before=scene.locator('.vector-link').first.evaluate("(e)=>parseFloat(getComputedStyle(e).strokeDashoffset)")
  page.evaluate("()=>window.scrollTo({top:document.querySelector('.ecosystem-graphic').getBoundingClientRect().top+scrollY-100,behavior:'instant'})")
  page.wait_for_timeout(150)
  after=scene.locator('.vector-link').first.evaluate("(e)=>parseFloat(getComputedStyle(e).strokeDashoffset)")
  assert after<before,(before,after)
  page.screenshot(path=str(out/'Zacte-Scroll-Ecosystem.png'),animations='allow')
 page.emulate_media(reduced_motion='reduce')
 assert scene.locator('.vector-link').first.evaluate("(e)=>parseFloat(getComputedStyle(e).strokeDashoffset)===0")
 page.locator('.hero a[href="demo.html"]').click()
 assert page.locator('.demo-experiences a').count()==3
 assert page.locator('.demo-experiences a').first.get_attribute('href')=='player.html?showcase=1'
 page.locator('.demo-experiences a').first.click()
 page.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&demoMode&&showcaseMode")
 assert page.evaluate("()=>cfg.channels.length===17&&cfg.channels.filter(c=>c.media==='series').length===2&&cfg.channels.filter(c=>c.media==='live').length===4&&cfg.channels.filter(c=>c.media==='radio').length===4&&cfg.channels.filter(c=>c.media==='movie').length===4&&cfg.channels.filter(c=>c.media==='podcast').length===3&&cfg.channels.every(c=>c.logo)&&cfg.favorites.length===3")
 assert page.locator('.demo-catalog-links a[href="demo/catalog-radio.m3u"]').is_visible()
 assert page.locator('.media-shelf').count()==5
 assert page.locator('.media-shelf .tilewrap[data-media=series] img').count()==2
 page.wait_for_function("()=>[...document.querySelectorAll('.media-shelf img')].filter(i=>i.complete&&i.naturalWidth>0).length>=4")
 page.screenshot(path=str(out/'Zacte-Demo-Color-Desktop.png'),animations='disabled',full_page=True)
 page.locator('nav [data-action=guide]').click()
 assert page.locator('.guide-row:not(.header)').count()==4
 assert page.locator('.guide-row .current strong').count()==4
 assert page.locator('.guide-channel img').count()==4
 page.locator('nav [data-action=radio]').click()
 assert page.locator('.tile[data-action=play]').count()==4
 page.locator('nav [data-action=movies]').click()
 assert page.locator('.tile[data-action=play]').count()==6
 assert page.locator('.tilewrap[data-media=series]').count()==2
 page.locator('nav [data-action=podcasts]').click()
 assert page.locator('.podcast-row').count()==3
 assert page.locator('.podcast-art img').count()==3
 assert page.locator('a[href="demo/catalog-podcasts.xml"]').is_visible()
 assert page.evaluate("()=>cfg.channels.filter(c=>c.media==='radio').every(c=>/\.(mp3|ogg)$/.test(c.url))&&cfg.channels.filter(c=>c.media==='radio'&&c.url.includes('/demo/')&&c.url.endsWith('.ogg')).length===2")
 assert page.evaluate("()=>cfg.channels.filter(c=>c.media!=='live'&&c.media!=='series').every(c=>(c.url.startsWith('https://upload.wikimedia.org/')||/\/demo\/(coast|alpine|city)-documentary\.webm$/.test(c.url)||/\/demo\/(coast|alpine)-radio\.ogg$/.test(c.url))&&c.sourcePage&&c.license.startsWith('https://creativecommons.org/'))")
 page.locator('nav [data-action=home]').click()
 assert page.evaluate("()=>I('music').includes('data-form-icon=\"music\"') && I('radio').includes('data-form-icon=\"radio\"')")
 assert page.locator('.topbar [data-action=settings]').count()==0
 assert page.locator('nav [data-action=settings],nav [data-action=more]').count()>0
 page.get_by_role('button',name='Watch now').click()
 page.wait_for_function('()=>document.querySelector("#video").currentTime>.2',timeout=12000)
 page.wait_for_function("()=>document.querySelector('#video').webkitAudioDecodedByteCount>0",timeout=12000)
 assert page.locator('#video').evaluate('(v)=>!v.muted&&v.volume>0')
 assert not page.locator('#showcaseCaption').is_visible()
 assert page.locator('#video').evaluate("v=>getComputedStyle(v).filter==='none'"),'demo video visually filtered'
 assert page.locator('#video').evaluate("""v=>{const c=document.createElement('canvas');c.width=64;c.height=36;const g=c.getContext('2d');g.drawImage(v,0,0,64,36);const a=g.getImageData(0,0,64,36).data;let colored=0;for(let i=0;i<a.length;i+=4)if(Math.max(a[i],a[i+1],a[i+2])-Math.min(a[i],a[i+1],a[i+2])>18)colored++;return colored>a.length/4*.08;}"""),'decoded Player lacks color'
 page.screenshot(path=str(out/'Zacte-Demo-Color-Playback.png'),animations='disabled')
 mute=page.locator('#mute')
 assert mute.locator('svg').get_attribute('data-form-icon')=='volume'
 mute.click()
 assert mute.get_attribute('aria-pressed')=='true'
 assert mute.locator('svg').get_attribute('data-form-icon')=='mute'
 assert page.locator('#video').evaluate('(v)=>v.muted')
 page.locator('#video').evaluate('(v)=>{v.muted=false}')
 page.wait_for_function("()=>document.querySelector('#mute').getAttribute('aria-pressed')==='false'")
 assert mute.locator('svg').get_attribute('data-form-icon')=='volume'
 page.go_back(wait_until='domcontentloaded')
 v=page.locator('#demoVideo');assert v.evaluate('(v)=>v.paused&&!v.loop&&!v.autoplay')
 for language in ['en','fr','ar']:
  choose_language(language)
  for width in [320,390,768,1024,1440]:
   page.set_viewport_size({'width':width,'height':900})
   assert_layout(f'demo-{language}-{width}')
 choose_language('en')
 page.locator('#playPause').click()
 page.wait_for_function('()=>document.querySelector("#demoVideo").currentTime>.2',timeout=12000)
 assert v.evaluate("""v=>{const c=document.createElement('canvas');c.width=64;c.height=36;const g=c.getContext('2d');g.drawImage(v,0,0,64,36);const a=g.getImageData(0,0,64,36).data;let colored=0;for(let i=0;i<a.length;i+=4)if(Math.max(a[i],a[i+1],a[i+2])-Math.min(a[i],a[i+1],a[i+2])>18)colored++;return colored>a.length/4*.08;}"""),'sample video lacks real color'
 page.locator('#playPause').click()
 assert v.evaluate('(v)=>v.paused')
 page.locator('#stop').click()
 assert v.evaluate('(v)=>v.currentTime<.1')
 page.locator('[data-clip="1"]').click()
 assert v.get_attribute('src')=='demo/horizon.webm'
 assert v.evaluate('(v)=>v.paused')
 page.locator('#replay').click()
 page.wait_for_function('()=>document.querySelector("#demoVideo").currentTime>.2',timeout=12000)
 assert v.evaluate("""v=>{const c=document.createElement('canvas');c.width=64;c.height=36;const g=c.getContext('2d');g.drawImage(v,0,0,64,36);const a=g.getImageData(0,0,64,36).data;let colored=0;for(let i=0;i<a.length;i+=4)if(Math.max(a[i],a[i+1],a[i+2])-Math.min(a[i],a[i+1],a[i+2])>18)colored++;return colored>a.length/4*.08;}"""),'sample video lacks real color'
 page.wait_for_function('()=>document.querySelector("#demoVideo").ended',timeout=20000)
 assert 'Playback complete.' in page.locator('#demoStatus').inner_text()
 assert v.get_attribute('src')=='demo/horizon.webm'
 page.screenshot(path=str(out/'Zacte-Front-Demo.png'),animations='disabled')
 page.locator('.demo-next a[href="player.html"]').click()
 page.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert page.evaluate('()=>!demoMode&&cfg.channels.length===0&&ZSources.ch.length===0')
 assert not errors,errors
 # Touch-specific landing & actual Player checks on a fresh mobile browser context.
 mobile=browser.new_context(viewport={'width':390,'height':844},has_touch=True,is_mobile=True,reduced_motion='no-preference')
 m=mobile.new_page();m.route('**/*',route);m.on('pageerror',lambda e:errors.append(str(e)));m.goto('https://zacte.test/zacte/')
 m.locator('#language').tap()
 # Drag starts on the header, never on its buttons or language rows.
 def swipe(page,locator,dx,dy,observe=None):
  # Real Chromium touch input via CDP, not a synthetic DOM pointer event.
  box=locator.bounding_box();assert box
  x=box['x']+box['width']*.5;y=box['y']+box['height']*.5
  c=page.context.new_cdp_session(page)
  def send(kind,px=None,py=None):
   c.send('Input.dispatchTouchEvent',{'type':kind,'touchPoints':[] if px is None else [{'x':px,'y':py,'id':1}]})
  try:
   send('touchStart',x,y)
   for i in range(1,7):
    send('touchMove',x+dx*i/6,y+dy*i/6);page.wait_for_timeout(24)
   if observe:observe()
   send('touchEnd')
  finally:c.detach()
 header=m.locator('#languagePanel .panel-heading')
 swipe(m,header,0,32,lambda: m.locator('#languagePanel').evaluate("(d)=>d.classList.contains('touch-dragging')") or (_ for _ in ()).throw(AssertionError('no finger-follow')))
 assert m.locator('#languagePanel').is_visible()
 swipe(m,header,0,110)
 m.locator('#languagePanel').wait_for(state='hidden')
 m.locator('#menu').tap();m.locator('#menuPanel [data-close-panel]').tap();m.locator('#menuPanel').wait_for(state='hidden')
 m.emulate_media(reduced_motion='reduce')
 m.locator('#story-1').scroll_into_view_if_needed()
 stage=m.locator('.story-stage')
 stage.locator('[data-story-pick="1"]').tap()
 m.wait_for_function("()=>document.querySelector('.story-stage').dataset.scene==='1'")
 swipe(m,stage.locator('.story-art'),-100,0)
 m.wait_for_function("()=>document.querySelector('.story-stage').dataset.scene==='2'")
 swipe(m,stage.locator('.story-art'),100,0)
 m.wait_for_function("()=>document.querySelector('.story-stage').dataset.scene==='1'")
 m.screenshot(path=str(out/'Zacte-Story-Touch.png'),animations='disabled')
 m.goto('https://zacte.test/zacte/player.html?showcase=1')
 m.wait_for_function("()=>demoMode&&showcaseMode&&cfg.channels.length===17")
 assert m.locator('.media-shelf').count()==5
 m.screenshot(path=str(out/'Zacte-Demo-Color-Mobile.png'),animations='disabled',full_page=True)
 m.get_by_role('button',name='Watch now').tap()
 m.wait_for_function("()=>document.querySelector('#video').currentTime>.2",timeout=12000)
 m.locator('#channelDrawerBtn').tap()
 drawer=m.locator('#webChannelsDialog')
 assert drawer.is_visible()
 drawer.locator('#drawerGroup').tap()
 assert drawer.locator('#drawerFilter').get_attribute('open') is not None
 drawer.locator('[data-group-choice]').first.tap()
 assert drawer.locator('#drawerFilter').get_attribute('open') is None
 swipe(m,drawer.locator('.drawer-heading'),-100,0)
 drawer.wait_for(state='hidden')
 assert m.locator('#player').is_visible()
 # In-app browsers may prohibit native fullscreen. Exercise the denied path explicitly.
 m.evaluate("()=>{document.documentElement.requestFullscreen=()=>Promise.reject(new Error('test denied'));}")
 m.locator('#full').tap()
 m.wait_for_function("()=>document.querySelector('#player').dataset.fullscreenMode==='viewport'")
 assert m.locator('#player').evaluate("""p=>{const r=p.getBoundingClientRect(),s=p.querySelector('#wallStage').getBoundingClientRect();return r.width>=innerWidth-2&&r.height>=innerHeight-2&&s.height>=r.height-2}""")
 m.screenshot(path=str(out/'Zacte-Mobile-Immersive-Fallback.png'),animations='disabled')
 m.locator('#full').tap()
 assert not m.locator('#player').evaluate("p=>p.classList.contains('player-expanded')")
 assert m.locator('#player .playerbar').evaluate('(el)=>el.scrollWidth<=el.clientWidth')
 m.screenshot(path=str(out/'Zacte-Mobile-Playback.png'),animations='disabled')
 m.locator('#closePlayer').tap()
 m.get_by_role('button',name='Exit demo').tap()
 # Real locally synthesized audio fixture; no public station or content provider.
 import io,wave,math,struct
 buf=io.BytesIO()
 with wave.open(buf,'wb') as wav:
  wav.setnchannels(1);wav.setsampwidth(2);wav.setframerate(8000)
  wav.writeframes(b''.join(struct.pack('<h',int(500*math.sin(i*2*math.pi*440/8000))) for i in range(8000*18)))
 m.route('**/radio-fixture.wav',lambda route:route.fulfill(status=200,body=buf.getvalue(),content_type='audio/wav'))
 m.evaluate("()=>{addM3u('#EXTM3U\\n#EXTINF:-1 group-title=\"Radio\",Test radio\\nhttps://zacte.test/zacte/radio-fixture.wav','Local audio fixture','','',true);nav('radio')}")
 m.locator('.tile').first.tap()
 m.wait_for_function("()=>document.querySelector('#video').currentTime>.15",timeout=15000)
 assert m.locator('#radioStage').is_visible()
 assert not m.locator('#video').evaluate('(v)=>v.controls')
 assert m.locator('#radioPlay svg').get_attribute('data-form-icon')=='pause'
 m.locator('#radioMute').tap()
 assert m.locator('#video').evaluate('(v)=>v.muted')
 assert m.locator('#radioMute svg').get_attribute('data-form-icon')=='mute'
 m.locator('#radioMute').tap()
 assert not m.locator('#video').evaluate('(v)=>v.muted')
 m.locator('#radioPlay').tap()
 assert m.locator('#video').evaluate('(v)=>v.paused')
 assert m.locator('#radioPlay svg').get_attribute('data-form-icon')=='play'
 assert m.locator('#radioPlay').get_attribute('aria-pressed')=='false'
 assert m.locator('#radioStage .radio-rhythm').get_attribute('data-playing')=='false'
 m.locator('#radioPlay').tap()
 m.wait_for_function("()=>!document.querySelector('#video').paused&&document.querySelector('#radioPlay svg').dataset.formIcon==='pause'")
 # A native media event (rather than the button) must also synchronize.
 m.locator('#video').evaluate('(v)=>v.pause()')
 m.wait_for_function("()=>document.querySelector('#radioPlay svg').dataset.formIcon==='play'")
 m.locator('#video').evaluate('(v)=>{v.volume=0}')
 m.wait_for_function("()=>document.querySelector('#radioMute svg').dataset.formIcon==='mute'")
 m.locator('#radioMute').tap()
 assert m.locator('#video').evaluate('(v)=>!v.muted&&v.volume>0')
 assert m.locator('#radioMute svg').get_attribute('data-form-icon')=='volume'
 m.screenshot(path=str(out/'Zacte-Mobile-Radio.png'),animations='disabled')
 m.locator('#closePlayer').tap()
 m.locator('nav [data-action=podcasts]').tap()
 rss='<rss version="2.0"><channel><title>Quiet science</title><item><title>One chosen episode</title><enclosure url="https://zacte.test/zacte/radio-fixture.wav" type="audio/wav" length="288000"/></item><item><title>Other episode</title><enclosure url="https://zacte.test/zacte/other.mp3" type="audio/mpeg" length="1"/></item><item><title>Rejected URL</title><enclosure url="javascript:alert(1)" type="audio/mpeg" length="1"/></item></channel></rss>'
 m.route('**/quiet.xml',lambda route:route.fulfill(status=200,body=rss,content_type='application/rss+xml'))
 m.locator('.podcast-source-panel summary').first.tap()
 m.locator('#podcastFeedUrl').fill('https://zacte.test/zacte/quiet.xml')
 m.locator('#podcastFeedForm button').tap()
 m.locator('#podcastSelectForm').wait_for()
 assert m.locator('#podcastSelectForm input[name=episode]').count()==2
 m.locator('#podcastSelectForm input[name=episode]').first.check()
 m.locator('#podcastSelectForm button[type=submit]').tap()
 m.wait_for_function("()=>cfg.channels.filter(c=>c.media==='podcast').length===1&&cfg.podcastFeeds.length===1")
 assert m.locator('.podcast-row').count()==1
 assert m.locator('.podcast-row .podcast-show').inner_text()=='Quiet science'
 assert m.locator('.podcast-library').evaluate("(el)=>Boolean(el.compareDocumentPosition(document.querySelector('.podcast-source-tools'))&Node.DOCUMENT_POSITION_FOLLOWING)")
 search=m.locator('#podcastSearch')
 requests=[]
 def track_request(req):requests.append(req.url)
 m.on('request',track_request)
 search.fill('QUIET SCIENCE')
 assert m.locator('.podcast-row:visible').count()==1
 search.fill('unmatched topic')
 assert m.locator('.podcast-row:visible').count()==0
 assert m.locator('#podcastNoMatches').is_visible()
 assert m.locator('#podcastSearchStatus').inner_text()=='0 / 1'
 m.locator('#podcastClearSearch').tap()
 assert search.input_value()==''
 assert m.locator('.podcast-row:visible').count()==1
 assert not requests,requests
 m.remove_listener('request',track_request)
 m.locator('.podcast-source-panel summary').nth(1).tap()
 m.locator('#podcastReferenceName').fill('Chosen video')
 m.locator('#podcastReferenceUrl').fill('https://youtu.be/dQw4w9WgXcQ?si=tracking')
 m.locator('#podcastReferenceForm button').tap()
 m.wait_for_function("()=>cfg.podcastReferences.length===1")
 assert m.evaluate("()=>cfg.podcastReferences[0].url==='https://www.youtube.com/watch?v=dQw4w9WgXcQ'")
 m.reload();m.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 m.locator('nav [data-action=podcasts]').tap()
 assert m.locator('.podcast-row').count()==1
 m.locator('.podcast-row [data-action=play]').tap()
 m.wait_for_function("()=>document.querySelector('#video').currentTime>.15")
 assert m.locator('#radioTimeline').is_visible()
 m.locator('#closePlayer').tap()
 # Versioned encrypted recovery preserves public library and preferences without leaking private credentials.
 m.evaluate("""async()=>{const publicUrl='https://example.test/public.mp3',secretUrl='https://example.test/secret?token=fixture';
 const raw={channels:[{source:'public',name:'Public',url:publicUrl,media:'podcast'},{source:'private',name:'Private',url:secretUrl}],sources:[],favorites:[C.hash('public|'+publicUrl)]};
 const clean=C.cleanConfig(raw),payload={recoveryVersion:2,cfg:clean,privateSources:[],privateEpg:false,preferences:{theme:'mist',sound:false,arbitrary:'ignored'}};
 const seal=await C.sealVault(payload,'fixture recovery passphrase');window.recoveryFixture=seal;
 const opened=await C.openVault(seal,'fixture recovery passphrase');const privacy=C.recoveryPrivacy(clean,opened);
 if(privacy.privateIds.has('public')||!privacy.privateIds.has('private')||C.recoveryPrefs(opened.preferences).arbitrary)throw Error('privacy');
 if(!C.recoveryPrivacy(clean,{cfg:clean}).privateIds.has('public'))throw Error('legacy privacy');
 }""")
 recovery=m.evaluate("()=>recoveryFixture")
 restored=browser.new_context(viewport={'width':390,'height':844},reduced_motion='reduce')
 rp=restored.new_page();rp.route('**/*',choice_route if 'choice_route' in locals() else route)
 rp.goto('https://zacte.test/zacte/player.html')
 rp.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 rp.on('dialog',lambda dialog:dialog.accept())
 rp.evaluate("async x=>restoreVault(await C.openVault(x,'fixture recovery passphrase'))",recovery)
 assert rp.evaluate("()=>cfg.channels.length===2&&prefs.theme==='mist'&&cfg.favorites.length===1")
 assert rp.evaluate("()=>JSON.parse(localStorage.getItem('zapnoria-v1')).channels.length===1")
 rp.reload();rp.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert rp.evaluate("()=>cfg.channels.length===1&&cfg.favorites.length===1&&prefs.theme==='mist'")
 restored.close()
 m.screenshot(path=str(out/'Zacte-Mobile-Podcasts.png'),animations='disabled')
 # Real Player adapter: only finite stable podcast entries with measured durations can sync.
 # Seed duration via the same playback capture path, then verify import and local resume.
 m.evaluate("""()=>{window.podcastSyncId=cfg.channels.find(c=>c.media==='podcast').id;
 const original=window.ZactePlaybackSync;window.ZactePlaybackSync={open:adapter=>{window.podcastSyncAdapter=adapter}};openPlaybackSync();window.ZactePlaybackSync=original;}""")
 assert m.evaluate("()=>podcastSyncAdapter.media().some(x=>x.id===podcastSyncId)")
 m.evaluate("()=>savePodcastPosition(podcastSyncId,7,30)")
 assert m.evaluate("()=>podcastSyncAdapter.snapshot(podcastSyncId)") == {'state':'position','atMs':7000,'durationMs':30000}
 m.evaluate("""()=>podcastSyncAdapter.apply(podcastSyncId,{v:1,key:'a'.repeat(32),writer:'b'.repeat(32),seq:1,state:'position',atMs:12000,durationMs:30000})""")
 assert m.evaluate("()=>podcastPosition(podcastSyncId)") == 12
 m.reload();m.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert m.evaluate("()=>{const c=cfg.channels.find(c=>c.media==='podcast');return podcastSyncPosition(c).durationMs}") == 30000
 m.evaluate("()=>{const c=cfg.channels.find(c=>c.media==='podcast');savePodcastPosition(c.id,7);flushPodcastMarks()}")
 assert m.evaluate("()=>podcastSyncPosition(cfg.channels.find(c=>c.media==='podcast'))===null")
 mobile.close()
 # Fresh Web setup: optional sounds off, equal choices and local persistence.
 setup=browser.new_context(viewport={'width':390,'height':844})
 sp=setup.new_page();sp.route('**/*',route);sp.goto('https://zacte.test/zacte/player.html')
 sp.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert sp.locator('.choice-setup').is_visible()
 assert not sp.locator('#choiceUiSound').is_checked() and not sp.locator('#choiceIntroSound').is_checked()
 sp.locator('#choiceUiSound').check();sp.locator('[data-action=choiceSave]').click()
 assert sp.evaluate("()=>prefs.sound&&!prefs.introSound")
 # A trusted click triggers the optional interface sound; disable stops active cues.
 sp.evaluate("()=>{document.addEventListener('click',()=>chime('transition'),{once:true})}")
 sp.locator('nav [data-action=home]').click()
 sp.wait_for_function("()=>Number.isFinite(lastChime)&&audioCtx?.state==='running'")
 sp.evaluate("()=>{prefs.sound=false;stopUiTones();window.cueBefore=lastChime;chime('close')}")
 assert sp.evaluate("()=>lastChime===window.cueBefore&&activeUiTones.size===0")
 sp.evaluate("()=>{prefs.sound=true;savePrefs()}")
 sp.reload();sp.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert sp.locator('.choice-setup').count()==0 and sp.evaluate("()=>prefs.sound&&!prefs.introSound")
 setup.close()
 for action,expected in [('choiceAll',True),('choiceNone',False)]:
  setup=browser.new_context();sp=setup.new_page();sp.route('**/*',route);sp.goto('https://zacte.test/zacte/player.html')
  sp.locator('[data-action='+action+']').click()
  assert sp.evaluate('()=>prefs.sound===prefs.introSound&&prefs.sound')==expected
  assert sp.evaluate("()=>localStorage.getItem('zacte-choice-setup-v1')==='1'")
  setup.close()
 # Record actual user journeys using a new isolated library and local original media.
 # No live provider, account, physical-device or cross-device-sync claim.
 fixtures=[
  ('TV','live','Selected channel','demo/aurora.webm',{'width':960,'height':600}),
  ('Radio','radio','Selected radio','radio-fixture.wav',{'width':390,'height':844}),
  ('Video','movie','Selected video','demo/horizon.webm',{'width':390,'height':844}),
 ]
 def choice_route(r):
  if urlparse(r.request.url).path.endswith('/radio-fixture.wav'):
   r.fulfill(status=200,body=buf.getvalue(),content_type='audio/wav')
  else:route(r)
 for label,kind,title,media,viewport in fixtures:
  touch=viewport['width']<500
  seed=browser.new_context(viewport=viewport,has_touch=touch,is_mobile=touch)
  p0=seed.new_page();p0.route('**/*',choice_route);p0.goto('https://zacte.test/zacte/player.html')
  p0.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
  # Explicitly decline optional sounds in the isolated setup before recording.
  p0.locator('[data-action=choiceNone]').click()
  assert p0.evaluate("()=>localStorage.getItem('zacte-choice-setup-v1')==='1'&&!prefs.sound&&!prefs.introSound")
  # Seed only the example source; all navigation, playback and favorite actions in the film use actual controls.
  p0.evaluate("""([title,media,kind])=>{addM3u('#EXTM3U\\n#EXTINF:-1 group-title="Example",'+title+'\\nhttps://zacte.test/zacte/'+media,'Example','','',true,'m3u',kind);persist()}""",[title,media,kind])
  saved=seed.storage_state();seed.close()
  with tempfile.TemporaryDirectory() as rec:
   ctx=browser.new_context(viewport=viewport,has_touch=touch,is_mobile=touch,storage_state=saved,record_video_dir=rec,record_video_size=viewport,reduced_motion='reduce')
   p1=ctx.new_page();p1.route('**/*',choice_route);p1.on('pageerror',lambda e:errors.append(str(e)))
   recording=p1.video
   p1.goto('https://zacte.test/zacte/player.html')
   p1.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
   p1.wait_for_timeout(700)
   action={'live':'live','radio':'radio','movie':'movies'}[kind]
   target=p1.locator('nav button[data-action='+action+']')
   if target.count():target.click()
   else:p1.locator('nav [data-action=more]').click();p1.locator('[data-more-page='+action+']').click()
   row=p1.locator('.tile[data-action=play]').first
   row.wait_for();assert title in row.inner_text()
   p1.wait_for_timeout(650)
   row.click()
   p1.wait_for_function("()=>document.querySelector('#video').currentTime>.25",timeout=12000)
   if kind=='radio':assert p1.locator('#radioStage').is_visible()
   p1.screenshot(path=str(out/f'Zacte-Choice-{label}.png'),animations='disabled')
   p1.wait_for_timeout(1400)
   p1.locator('#closePlayer').click()
   p1.locator('.favbtn').first.click()
   assert p1.evaluate("()=>cfg.favorites.length===1")
   p1.wait_for_timeout(500)
   if p1.locator('nav [data-action=favorites]').count():p1.locator('nav [data-action=favorites]').click()
   else:p1.locator('nav [data-action=more]').click();p1.locator('[data-more-page=favorites]').click()
   assert title in p1.locator('.tile[data-action=play]').first.inner_text()
   p1.wait_for_timeout(1600)
   favorite_state=ctx.storage_state()
   ctx.close();recording.save_as(str(out/f'Zacte-Choice-{label}.webm'))
   # Verify persistence separately: the film ends on the completed user action.
   verify=browser.new_context(viewport=viewport,has_touch=touch,is_mobile=touch,storage_state=favorite_state,reduced_motion='reduce')
   pv=verify.new_page();pv.route('**/*',choice_route);pv.goto('https://zacte.test/zacte/player.html')
   pv.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&cfg.favorites.length===1")
   if pv.locator('nav [data-action=favorites]').count():pv.locator('nav [data-action=favorites]').click()
   else:pv.locator('nav [data-action=more]').click();pv.locator('[data-more-page=favorites]').click()
   assert title in pv.locator('.tile[data-action=play]').first.inner_text()
   verify.close()
   assert (out/f'Zacte-Choice-{label}.webm').stat().st_size>10000
 # Exercise the actual staging script, not an artificial manual copy.
 env={**os.environ,'ZAP_OUT':str(out)}
 subprocess.run(['node',str(root/'scripts/site.cjs')],env=env,check=True)
 for label,_,_,_,_ in fixtures:
  for ext in ('png','webm'):
   staged=site/'demo'/f'Zacte-Choice-{label}.{ext}'
   assert staged.read_bytes()==(out/staged.name).read_bytes(),str(staged)
 # Reproduce the separate CI step without ZAP_OUT on a clean runner-like directory.
 if os.environ.get('RUNNER_TEMP') and out==Path(os.environ['RUNNER_TEMP'])/'zacte-pulse':
  env.pop('ZAP_OUT',None)
  subprocess.run(['node',str(root/'scripts/site.cjs')],env=env,check=True)
  for label,_,_,_,_ in fixtures:
   for ext in ('png','webm'):
    staged=site/'demo'/f'Zacte-Choice-{label}.{ext}'
    assert staged.read_bytes()==(out/staged.name).read_bytes(),str(staged)
 page.set_viewport_size({'width':1440,'height':900})
 page.goto('https://zacte.test/zacte/')
 films=page.locator('#examples video')
 assert films.count()==3
 for film in films.all():
  assert film.evaluate('(v)=>!v.autoplay&&!v.loop&&v.paused')
  film.evaluate('(v)=>{v.muted=true;return v.play()}')
  page.wait_for_function('(v)=>v.currentTime>.15',arg=film.element_handle(),timeout=15000)
  film.evaluate('(v)=>v.pause()')
 # Dedicated culture page: same locale, exact definition, all 12 languages and responsive layout.
 page.goto('https://zacte.test/zacte/zacte.html')
 for language in ['en','fr','ar','es','de','pt','ja','ru','it','zh','id','hi']:
  choose_language(language)
  assert page.locator('#culture h1').inner_text()==('Zactez-le.' if language=='fr' else 'GO ZACTE.')
  assert page.locator('#culture .culture-decision').count()==3
  assert page.locator('.zact-definition').inner_text().strip()
  if language=='fr':
   assert page.locator('.zact-verb').inner_text().startswith('zacter')
   assert page.locator('.zact-definition').inner_text()=='Prendre le flux qu’on a choisi, sans subir ce qu’il y a autour.'
  if language=='en':
   assert page.locator('.zact-definition').inner_text()=='Take the stream you choose, without having to put up with everything around it.'
   assert 'where the tools allow it' in page.locator('.zact-respect').inner_text()
  for width in [320,390,768,1440]:
   page.set_viewport_size({'width':width,'height':900})
   assert_layout(f'culture-{language}-{width}')
 choose_language('en')
 page.screenshot(path=str(out/'Zacte-Story-Culture.png'),animations='disabled',full_page=True)
 page.goto('https://zacte.test/zacte/')
 assert page.locator('.hero a[href="zacte.html"]').is_visible()
 assert page.locator('.zact-definition').count()==0
 # Retake the visual evidence only after the actual posters and recordings exist.
 page.goto('https://zacte.test/zacte/')
 choose_language('en')
 page.screenshot(path=str(out/'Zacte-Front-en-1440.png'),animations='disabled',full_page=True)
 page.set_viewport_size({'width':390,'height':844})
 choose_language('fr')
 assert page.locator('.choice-tabs').is_visible()
 assert page.locator('.choice-film:visible').count()==1
 for label in ['Radio','Video','TV']:
  page.locator('[data-choice='+label+']').click()
  assert page.locator('#choice-'+label).is_visible()
  assert page.locator('.choice-film:visible').count()==1
  assert page.locator('[data-choice='+label+']').get_attribute('aria-pressed')=='true'
 assert_layout('fr-choice-mobile')
 page.evaluate('()=>scrollTo(0,0)')
 page.screenshot(path=str(out/'Zacte-Front-fr-390.png'),animations='disabled',full_page=True)
 assert not errors,errors
 browser.close()
print('PASS: new landing, responsive layout, themes, FR/AR, real finite demo and clean personal Player')
