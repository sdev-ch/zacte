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
 assert 'AI-assisted engineering' in page.locator('#aio h2').inner_text()
 for im in page.locator('img.product-capture').all():
  im.scroll_into_view_if_needed();page.wait_for_function('(im)=>im.complete&&im.naturalWidth>0',arg=im.element_handle(),timeout=10000)
 page.evaluate('()=>window.scrollTo(0,0)')
 def assert_layout(label):
  # Capture the actual failing layout and identify overflowing elements; no hidden overflow fix.
  report=page.evaluate("""()=>({width:innerWidth,document:document.documentElement.scrollWidth,overflow:[...document.querySelectorAll('body *')].filter(e=>{const r=e.getBoundingClientRect();return r.width>0&&(r.right>innerWidth+1||r.left< -1)&&getComputedStyle(e).position!=='absolute'}).slice(0,20).map(e=>({tag:e.tagName,cls:String(e.className),text:(e.textContent||'').trim().slice(0,60),left:e.getBoundingClientRect().left,right:e.getBoundingClientRect().right}))})""")
  if report['document']>report['width']:
   page.screenshot(path=str(out/f'Zacte-Layout-Failure-{label}.png'),animations='disabled',full_page=True)
   raise AssertionError(f'{label}: {report}')
 for language in ['en','fr','ar']:
  page.locator('#language').select_option(language)
  assert page.locator('html').get_attribute('dir')==('rtl' if language=='ar' else 'ltr')
  for width in [320,390,768,1024,1440]:
   page.set_viewport_size({'width':width,'height':900})
   assert_layout(f'{language}-{width}')
   if width in [320,390,1440]:
    page.screenshot(path=str(out/f'Zacte-Front-{language}-{width}.png'),animations='disabled',full_page=True)
 page.locator('#language').select_option('fr')
 assert 'Votre divertissement.' in page.locator('h1').inner_text()
 assert 'Ingénierie assistée par l’IA' in page.locator('#aio h2').inner_text()
 for mode in ['light','mist','dark']:
  page.locator('#theme').select_option(mode)
  assert page.locator('html').get_attribute('data-theme')==mode
  assert_layout(f'fr-{mode}')
  page.screenshot(path=str(out/f'Zacte-Front-Theme-{mode}.png'),animations='disabled')
 page.locator('#language').select_option('en')
 page.locator('.hero a[href="demo.html"]').click()
 assert page.locator('.demo-experiences a').count()==3
 assert page.locator('.demo-experiences a').first.get_attribute('href')=='player.html?showcase=1'
 page.locator('.demo-experiences a').first.click()
 page.wait_for_function("()=>document.documentElement.dataset.ready==='true'&&demoMode&&showcaseMode")
 page.get_by_role('button',name='Watch now').click()
 page.wait_for_function('()=>document.querySelector("#video").currentTime>.2',timeout=12000)
 page.go_back(wait_until='domcontentloaded')
 v=page.locator('#demoVideo');assert v.evaluate('(v)=>v.paused&&!v.loop&&!v.autoplay')
 for language in ['en','fr','ar']:
  page.locator('#language').select_option(language)
  for width in [320,390,768,1024,1440]:
   page.set_viewport_size({'width':width,'height':900})
   assert_layout(f'demo-{language}-{width}')
 page.locator('#language').select_option('en')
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
