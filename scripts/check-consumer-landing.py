"""Consumer-only landing: test the actual staged site, all locales, geometry and motion."""
import functools, http.server, pathlib, sys, threading
from playwright.sync_api import sync_playwright
root=pathlib.Path(sys.argv[1])
server=http.server.ThreadingHTTPServer(('127.0.0.1',0),functools.partial(http.server.SimpleHTTPRequestHandler,directory=str(root)))
threading.Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
geometry="""els=>els.every(e=>{const r=e.getBoundingClientRect(),parts=[...e.children].map(x=>x.getBoundingClientRect());return r.height>=44&&r.left>=-1&&r.right<=innerWidth+1&&parts.every(x=>x.left>=r.left-1&&x.right<=r.right+1&&x.top>=r.top-1&&x.bottom<=r.bottom+1)&&parts.every((a,i)=>parts.slice(i+1).every(b=>Math.min(a.right,b.right)-Math.max(a.left,b.left)<=1||Math.min(a.bottom,b.bottom)-Math.max(a.top,b.top)<=1))})"""
with sync_playwright() as pw:
 b=pw.chromium.launch(headless=True)
 page=b.new_page(reduced_motion='reduce',viewport={'width':1440,'height':900})
 page.goto(url,wait_until='domcontentloaded')
 assert page.locator('#download [data-release-asset]').count()==8
 assert page.locator('#download a[href$=".zip"],#download a[href*="SHA256SUMS"],#download a[href*="PROVENANCE"]').count()==0
 assert page.locator('#download .platform-choice[open]').count()==0
 assert page.locator('.footer-copyright').count()==1
 assert page.locator('footer a[href="engineering.html"],footer a[href="docs/"]').count()==0
 assert page.locator('#download .web-demo[href="player.html?showcase=1"]').count()==1
 assert page.locator('#download .web-launch[href="player.html"]').is_visible()
 assert page.locator('#attention svg circle[cx="363"]').count()==0
 locales=('en','fr','ar','de','es','pt','ja','ru','it','zh','id','hi')
 for lang in locales:
  page.locator('#language').click();page.locator('[data-language-choice='+lang+']').click()
  assert page.locator('[data-copy=installZacte]').inner_text()
  assert page.locator('[data-copy=quietCaption]').inner_text()
  assert page.locator('[data-copy=downloadDemo]').inner_text()
  if lang!='en':assert page.locator('[data-copy=downloadDemo]').inner_text()!='Try the demo'
  if lang!='en':
   assert page.locator('[data-copy=installZacte]').inner_text()!='Install Zacte'
   assert page.locator('[data-copy=quietCaption]').inner_text()!='Your choice. At your own pace.'
  for theme in ('dark','mist','light'):
   page.locator('#theme').click();page.locator('[data-theme-choice='+theme+']').click()
   for w in (320,390,768,1440):
    page.set_viewport_size({'width':w,'height':900})
    page.locator('#download').scroll_into_view_if_needed()
    assert page.evaluate('()=>document.documentElement.scrollWidth<=innerWidth'),(lang,theme,w)
    assert page.locator('#download .platform-choice summary,#download .web-launch').evaluate_all(geometry),(lang,theme,w,'selector')
    for platform,count in [('android',6),('windows',2)]:
     d=page.locator('#download [data-platform='+platform+']')
     d.locator('summary').click()
     assert d.locator('.preview-download:visible').count()==count
     assert page.locator('#download .platform-choice[open]').count()==1
     assert d.locator('.preview-download').evaluate_all(geometry),(lang,theme,w,platform)
     d.locator('summary').click()
    if lang in ('fr','en','ar') and theme=='dark' and w in (390,1440):
     page.locator('#download').screenshot(path=f'Zacte-Downloads-{lang}-{theme}-{w}.png',animations='disabled')
     page.locator('#attention').screenshot(path=f'Zacte-Downloads-Attention-{lang}-{w}.png',animations='disabled')
 # Real animation on a fresh page; not a fake progress/completion indication.
 motion=b.new_page(reduced_motion='no-preference',viewport={'width':1280,'height':900})
 motion.goto(url,wait_until='domcontentloaded')
 motion.locator('#attention').scroll_into_view_if_needed()
 motion.wait_for_function("()=>document.querySelector('#attention').classList.contains('entered')")
 motion.wait_for_function("""()=>[...document.querySelectorAll('.quiet-notice,.quiet-library')].every(e=>e.getAnimations().length>0&&e.getAnimations().every(a=>a.playState==='finished'))""",timeout=8000)
 assert motion.locator('.quiet-notice').evaluate_all("els=>els.every(e=>Number(getComputedStyle(e).opacity)===0)")
 assert motion.locator('.quiet-library').evaluate("e=>Number(getComputedStyle(e).opacity)===1")
 motion.locator('#attention').screenshot(path='Zacte-Downloads-Attention-Final.png',animations='disabled')
 motion.locator('#download').scroll_into_view_if_needed()
 motion.wait_for_function("()=>document.querySelector('#download').classList.contains('download-entered')")
 motion.wait_for_function("""()=>[...document.querySelectorAll('.package-mark,.package-lid')].every(e=>e.getAnimations().length>0&&e.getAnimations().every(a=>a.playState==='finished'))""",timeout=8000)
 assert motion.locator('.package-mark').evaluate("e=>Number(getComputedStyle(e).opacity)===1")
 motion.locator('#download').screenshot(path='Zacte-Downloads-Package-Final.png',animations='disabled')
 b.close()
server.shutdown()
print('PASS: 144 locale/theme/viewport cases; both platform menus, direct Web, no archive links; reduced and normal motion')
