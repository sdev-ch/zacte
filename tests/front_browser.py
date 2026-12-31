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
 assert page.locator('.hero h1').inner_text().replace('\n',' ')=='The end of endless.'
 assert page.locator('.hero-mark').get_attribute('src')=='brand/startup.svg'
 assert page.locator('#suite article').count()==4
 for width in [320,390,768,1440]:
  page.set_viewport_size({'width':width,'height':900})
  assert page.evaluate('()=>document.documentElement.scrollWidth<=innerWidth'),width
  page.screenshot(path=str(out/f'Zacte-Front-{width}.png'),animations='disabled',full_page=True)
 for mode in ['light','mist','dark']:
  page.locator('#theme').select_option(mode)
  assert page.locator('html').get_attribute('data-theme')==mode
 page.locator('#language').select_option('fr')
 assert 'La fin de' in page.locator('h1').inner_text()
 page.locator('#language').select_option('ar')
 assert page.locator('html').get_attribute('dir')=='rtl'
 assert page.evaluate('()=>document.documentElement.scrollWidth<=innerWidth')
 page.locator('#language').select_option('en')
 page.locator('.hero a[href="demo.html"]').click()
 v=page.locator('#demoVideo');assert v.evaluate('(v)=>v.paused&&!v.loop&&!v.autoplay')
 v.evaluate('(v)=>v.play()')
 page.wait_for_function('()=>document.querySelector("#demoVideo").currentTime>.2',timeout=12000)
 v.evaluate('(v)=>v.pause()')
 assert v.evaluate('(v)=>v.paused')
 page.locator('[data-clip="1"]').click()
 assert v.get_attribute('src')=='demo/horizon.webm'
 assert v.evaluate('(v)=>v.paused')
 page.locator('#replay').click()
 page.wait_for_function('()=>document.querySelector("#demoVideo").currentTime>.2',timeout=12000)
 page.wait_for_function('()=>document.querySelector("#demoVideo").ended',timeout=20000)
 assert 'End of selection' in page.locator('#demoStatus').inner_text()
 assert v.get_attribute('src')=='demo/horizon.webm'
 page.screenshot(path=str(out/'Zacte-Front-Demo.png'),animations='disabled')
 page.locator('.demo-next a[href="player.html"]').click()
 page.wait_for_function("()=>document.documentElement.dataset.ready==='true'")
 assert page.evaluate('()=>!demoMode&&cfg.channels.length===0&&ZSources.ch.length===0')
 assert not errors,errors
 browser.close()
print('PASS: new landing, responsive layout, themes, FR/AR, real finite demo and clean personal Player')
