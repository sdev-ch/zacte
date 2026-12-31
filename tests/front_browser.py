"""Public landing and finite demo acceptance; actual WebM, no fake UI."""
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright
import os, subprocess, tempfile
root=Path(__file__).resolve().parents[1]
out=Path(os.environ.get('ZAP_OUT',tempfile.gettempdir()));out.mkdir(parents=True,exist_ok=True)
subprocess.run(['node',str(root/'scripts/site.cjs')],check=True)
site=root/'public-site'
with sync_playwright() as p:
 browser=p.chromium.launch(headless=True,args=['--no-sandbox','--disable-dev-shm-usage'])
 page=browser.new_page(viewport={'width':1440,'height':900},reduced_motion='reduce')
 errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
 def route(r):
  u=urlparse(r.request.url);f=site/(u.path.removeprefix('/zacte/').lstrip('/') or 'index.html')
  types={'.html':'text/html','.css':'text/css','.js':'application/javascript','.svg':'image/svg+xml','.webm':'video/webm','.json':'application/json'}
  if u.hostname=='zacte.test' and f.is_file():r.fulfill(status=200,path=str(f),content_type=types.get(f.suffix,'application/octet-stream'))
  else:r.abort()
 page.route('**/*',route)
 page.goto('https://zacte.test/zacte/')
 page.locator('h1').wait_for()
 assert page.locator('.hero h1').inner_text().replace('\n',' ')=='Your entertainment. Your freedom.'
 assert page.locator('svg.hero-mark path').count()==2
 assert page.locator('header .brand img').get_attribute('src')=='brand/form-mark-2.svg'
 assert page.locator('#suite article').count()==4
 assert page.locator('#philosophy h2').inner_text().replace('\n',' ')=='THE END OF ENDLESS SCROLLING.'
 assert page.locator('main #aio').count()==0
 assert not page.locator('#aio').is_visible()
 page.locator('#aioTrigger').click()
 assert 'AI-assisted engineering' in page.locator('#aioTitle').inner_text()
 page.keyboard.press('Escape')
 page.locator('#aio').wait_for(state='hidden')
 for im in page.locator('img.product-capture').all():
  im.scroll_into_view_if_needed();page.wait_for_function('(im)=>im.complete&&im.naturalWidth>0',arg=im.element_handle(),timeout=10000)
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
   assert page.locator('.hero h1').inner_text().replace('\n',' ')!='Your entertainment. Your freedom.'
  assert page.locator('html').get_attribute('dir')==('rtl' if language=='ar' else 'ltr')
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
 assert page.locator('#menuPanel a').count()==6
 page.screenshot(path=str(out/'Zacte-Menu-Mobile.png'),animations='disabled')
 page.keyboard.press('Escape')
 page.locator('#menuPanel').wait_for(state='hidden')
 choose_language('fr')
 assert 'Votre divertissement.' in page.locator('h1').inner_text()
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
 page.screenshot(path=str(out/'Zacte-Story-Control.png'),animations='allow')
 page.emulate_media(reduced_motion='reduce')
 story.locator('[data-story-pick="2"]').click()
 page.wait_for_function("()=>document.querySelector('.story-stage').dataset.scene==='2'")
 page.locator('#brandSound').click()
 assert page.locator('#brandSound').get_attribute('aria-pressed')=='true'
 assert page.evaluate("()=>localStorage.getItem('zacte-brand-sound')==='true'")
 page.locator('#brandReplay').click()
 page.locator('#brandSound').click()
 assert page.locator('#brandSound').get_attribute('aria-pressed')=='false'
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
 page.get_by_role('button',name='Watch now').click()
 page.wait_for_function('()=>document.querySelector("#video").currentTime>.2',timeout=12000)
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
 assert v.evaluate("""v=>{const c=document.createElement('canvas');c.width=64;c.height=36;const g=c.getContext('2d');g.drawImage(v,0,0,64,36);const a=g.getImageData(0,0,64,36).data;for(let i=0;i<a.length;i+=4)if(Math.max(a[i],a[i+1],a[i+2])-Math.min(a[i],a[i+1],a[i+2])>4)return false;return true;}"""),'sample video is chromatic'
 page.locator('#playPause').click()
 assert v.evaluate('(v)=>v.paused')
 page.locator('#stop').click()
 assert v.evaluate('(v)=>v.currentTime<.1')
 page.locator('[data-clip="1"]').click()
 assert v.get_attribute('src')=='demo/horizon.webm'
 assert v.evaluate('(v)=>v.paused')
 page.locator('#replay').click()
 page.wait_for_function('()=>document.querySelector("#demoVideo").currentTime>.2',timeout=12000)
 assert v.evaluate("""v=>{const c=document.createElement('canvas');c.width=64;c.height=36;const g=c.getContext('2d');g.drawImage(v,0,0,64,36);const a=g.getImageData(0,0,64,36).data;for(let i=0;i<a.length;i+=4)if(Math.max(a[i],a[i+1],a[i+2])-Math.min(a[i],a[i+1],a[i+2])>4)return false;return true;}"""),'sample video is chromatic'
 page.wait_for_function('()=>document.querySelector("#demoVideo").ended',timeout=20000)
 assert 'Playback complete.' in page.locator('#demoStatus').inner_text()
 assert v.get_attribute('src')=='demo/horizon.webm'
 page.screenshot(path=str(out/'Zacte-Front-Demo.png'),animations='disabled')
 page.locator('.demo-next a[href="player.html"]').click()
 page.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert page.evaluate('()=>!demoMode&&cfg.channels.length===0&&ZSources.ch.length===0')
 assert not errors,errors
 browser.close()
print('PASS: new landing, responsive layout, themes, FR/AR, real finite demo and clean personal Player')
