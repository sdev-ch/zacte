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
 page_errors=[]
 page.on('pageerror',lambda e:page_errors.append(str(e)))
 page.goto(url,wait_until='domcontentloaded')
 assert page.locator('.hero #examples video').count()==3
 assert page.locator('.hero .choice-film:visible').count()==1
 assert page.locator('.hero .zact-definition').is_visible()
 assert page.locator('.hero a[href="status.html"]').is_visible()
 assert page.locator('#suite .connect-continuity [data-copy=syncGuide]').count()==1
 assert page.locator('#continuity .continuity-film svg').count()==1
 assert float(page.locator('.continuity-film').get_attribute('data-progress'))==1
 assert page.locator('.hero-film,.control-section,main .runtime-evidence').count()==0
 for name in ('TV','Radio','Video'):
  page.locator('[data-choice='+name+']').click()
  film=page.locator('#choice-'+name+' video')
  assert film.is_visible() and film.evaluate('(v)=>!v.autoplay&&!v.loop&&v.paused')
  film.evaluate('(v)=>{v.muted=true;return v.play()}')
  page.wait_for_function('(v)=>v.currentTime>.15',arg=film.element_handle(),timeout=15000)
  film.evaluate('(v)=>v.pause()')
 page.locator('[data-choice=TV]').click()
 status=b.new_page(reduced_motion='reduce',viewport={'width':390,'height':844})
 status.on('pageerror',lambda e:page_errors.append(str(e)))
 status.goto(url+'status.html')
 assert status.locator('.status-grid article').count()==4 and status.locator('details.runtime-evidence').is_visible()
 assert status.locator('a[href*="165142896166"]').count()==1
 status.locator('#language').click();status.locator('[data-language-choice=fr]').click()
 assert status.locator('h1').inner_text()=='État du projet'
 assert status.evaluate('()=>document.documentElement.scrollWidth<=innerWidth')
 status.screenshot(path='Zacte-Project-Status-FR.png',full_page=True,animations='disabled')
 status.close()
 assert page.locator('#download [data-release-asset]').count()==8
 assert page.locator('#download a[href$=".zip"],#download a[href*="SHA256SUMS"],#download a[href*="PROVENANCE"]').count()==0
 assert page.locator('#download .platform-choice[open]').count()==0
 assert page.locator('.footer-copyright').count()==1
 assert page.locator('footer a[href="engineering.html"],footer a[href="docs/"]').count()==0
 assert page.locator('#download .web-demo[href="player.html?showcase=1"]').count()==1
 assert page.locator('#download .web-launch[href="player.html"]').is_visible()
 assert page.locator('#attention .quiet-notice').count()==6
 assert page.locator('#download .download-device').count()==4
 assert page.locator('#attention svg circle[cx="363"]').count()==0
 locales=('en','fr','ar','de','es','pt','ja','ru','it','zh','id','hi')
 for lang in locales:
  page.locator('#language').click();page.locator('[data-language-choice='+lang+']').click()
  assert page.locator('.hero [data-copy=editorialHeadline]').inner_text()
  assert page.locator('.hero [data-copy=zactVerb]').inner_text()
  assert page.locator('.hero [data-copy=projectStatus]').inner_text()
  if lang=='fr':assert page.locator('.hero .zact-verb').inner_text()=='zacter · verbe · zap + act'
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
    assert page.locator('.hero .choice-film:visible').count()==1
    assert page.evaluate('()=>document.documentElement.scrollWidth<=innerWidth'),(lang,theme,w,'hero')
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
 # Actual scrolling, not waiting for an animation to run off-screen.
 for width,height in ((390,844),(1280,900)):
  motion=b.new_page(reduced_motion='no-preference',viewport={'width':width,'height':height})
  motion.goto(url,wait_until='domcontentloaded')
  motion.wait_for_function("()=>document.querySelector('.attention-film').dataset.progress!==undefined")
  assert float(motion.locator('.attention-film').get_attribute('data-progress'))==0
  def at(selector,fraction):
   motion.locator(selector).evaluate("(e,f)=>{const r=e.getBoundingClientRect();window.scrollTo({top:scrollY+r.top+r.height/2-innerHeight*f,behavior:'instant'})}",fraction)
   try:
    motion.wait_for_function("([s,f])=>{const r=document.querySelector(s).getBoundingClientRect();return Math.abs(r.top+r.height/2-innerHeight*f)<4}",arg=[selector,fraction],timeout=5000)
   except Exception:
    print('SCENE GEOMETRY',width,height,selector,fraction,motion.locator(selector).evaluate("(e)=>({rect:e.getBoundingClientRect().toJSON(),scrollY,maximum:document.documentElement.scrollHeight-innerHeight})"),flush=True)
    motion.screenshot(path=f'Zacte-Downloads-Scene-FAIL-{width}.png')
    raise
  def progress(selector):
   return float(motion.locator(selector).get_attribute('data-progress'))
  for selector,label in [('.attention-film','Attention'),('.download-film','Devices'),('.continuity-film','Continuity')]:
   at(selector,.84)
   motion.wait_for_function("s=>Number(document.querySelector(s).dataset.progress)<.15",arg=selector)
   p0=progress(selector)
   motion.screenshot(path=f'Zacte-Downloads-{label}-{width}-0.png')
   at(selector,.64)
   motion.wait_for_function("s=>Number(document.querySelector(s).dataset.progress)>.25&&Number(document.querySelector(s).dataset.progress)<.7",arg=selector)
   p1=progress(selector)
   motion.screenshot(path=f'Zacte-Downloads-{label}-{width}-50.png')
   at(selector,.40)
   motion.wait_for_function("s=>Number(document.querySelector(s).dataset.progress)>.95",arg=selector)
   p2=progress(selector)
   motion.screenshot(path=f'Zacte-Downloads-{label}-{width}-100.png')
   assert p0<p1<p2,(selector,width,p0,p1,p2)
   if label=='Attention':
    assert motion.locator('.quiet-notice').evaluate_all("els=>els.every(e=>Number(getComputedStyle(e).opacity)<.01)")
    assert motion.locator('.quiet-essential').is_visible()
   at(selector,.64)
   motion.wait_for_function("s=>Number(document.querySelector(s).dataset.progress)<.7",arg=selector)
   assert abs(progress(selector)-p1)<.04
  for platform in ('android','windows'):
   motion.locator('#download [data-platform='+platform+'] summary').click()
   motion.wait_for_function("p=>document.querySelector('.download-film').dataset.platform===p",arg=platform)
   assert motion.locator('.download-device[data-device='+platform+']').evaluate_all("els=>els.every(e=>Number(e.style.opacity)>.9)")
   assert motion.locator('.download-device:not([data-device='+platform+'])').evaluate_all("els=>els.every(e=>Number(e.style.opacity)<.3)")
   motion.locator('#download [data-platform='+platform+'] summary').click()
  motion.locator('.web-launch').focus()
  motion.wait_for_function("()=>document.querySelector('.download-film').dataset.platform==='web'")
  assert motion.locator('.web-launch').get_attribute('href')=='player.html'
  motion.close()
 assert not page_errors,page_errors
 b.close()
server.shutdown()
print('PASS: 144 locale/theme/viewport cases; both platform menus, direct Web, no archive links; reduced and normal motion')
