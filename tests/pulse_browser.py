"""PULSE acceptance: browser/WebView bridge simulation, not native device playback."""
from pathlib import Path
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright
import os, tempfile, json, base64

WEB=Path(__file__).resolve().parents[1]/'web'
OUT=Path(os.environ.get('ZAP_OUT',tempfile.gettempdir()))
OUT.mkdir(parents=True,exist_ok=True)
M3U="#EXTM3U\n#EXTINF:-1 group-title=\"News\",News One\nhttps://example.test/news.m3u8\n#EXTINF:-1 group-title=\"Radio\",Radio One\nhttps://example.test/radio.mp3"
PRIVATE="#EXTM3U\n#EXTINF:-1,Private One\nhttps://example.test/live/user/password/7.m3u8"
BRIDGE="""(tv)=>{window.ZapnoriaNative={isTelevision:()=>tv,
 testSourceCatalog:()=>JSON.stringify(window.__androidTestSources),
 loadLibrary:()=>localStorage.getItem('test-native-library')||'',
 saveLibrary:s=>{localStorage.setItem('test-native-library',s);return true;},
 setLanguage:()=>{},setTheme:()=>{},remotePairing:()=>{window.remotePairRequested=true;},openMedia:()=>{window.mediaOpened=true;},
 play:(json,index)=>{window.nativePlayback={rows:JSON.parse(json),index};}};}"""
with sync_playwright() as pw:
 browser=pw.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH') or ('/usr/bin/chromium' if Path('/usr/bin/chromium').exists() else None),headless=True,args=['--no-sandbox','--disable-dev-shm-usage'])
 def make(tv,viewport):
  ctx=browser.new_context(viewport=viewport,has_touch=not tv,is_mobile=not tv)
  ctx.add_init_script(script='window.__androidTestSources='+json.dumps(json.loads((WEB.parent/'android/app/src/main/assets/android-test-sources.json').read_text()))+';('+BRIDGE+')('+json.dumps(tv)+')')
  page=ctx.new_page();errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
  def route(r):
   u=urlparse(r.request.url);f=WEB/(u.path.lstrip('/') or 'index.html')
   if u.hostname=='zapnoria.test' and f.is_file():
    r.fulfill(status=200,path=str(f),content_type={'.html':'text/html','.js':'application/javascript','.css':'text/css','.svg':'image/svg+xml','.webm':'video/webm'}.get(f.suffix,'application/octet-stream'))
   else:r.abort()
  page.route('**/*',route);page.goto('https://zapnoria.test/',wait_until='domcontentloaded')
  return ctx,page,errors
 ctx,p,errors=make(True,{'width':1280,'height':720})
 assert p.locator('html').get_attribute('data-device')=='tv'
 p.wait_for_function("()=>(document.documentElement.dataset.ready==='true')");p.locator('#startup').wait_for(state='detached');assert p.evaluate("performance.getEntriesByName('zapnoria:first-render').length===1")
 assert p.locator('nav .navbtn svg').count()>=8
 # Visual signature stays subordinate to its control, retaining the original SVG aspect ratio.
 for theme in ['aurora','light','mist']:
  p.evaluate("(theme)=>document.documentElement.dataset.theme=theme",theme)
  proportions=p.locator('.topbar .aio-label').evaluate("""el=>{const b=el.getBoundingClientRect(),v=el.querySelector('svg').getBoundingClientRect();return {w:v.width/b.width,h:v.height/b.height,ratio:v.width/v.height}}""")
  assert proportions['w']<=.65 and proportions['h']<=.5 and 1.4<proportions['ratio']<1.7,proportions
 p.evaluate("document.documentElement.dataset.theme='aurora'")

 assert p.locator('nav [data-action=live]').get_attribute('aria-current')=='page'
 p.locator('nav [data-action=settings]').click()
 assert set(p.locator('.settings-tab').evaluate_all('els=>els.map(e=>e.dataset.tab)'))=={'devices','sources','accounts','guide','appearance','security','channels','transfer'}
 assert p.locator('[data-settings-page]:visible').count()==1
 assert p.locator('[data-settings-page=devices]').is_visible()
 assert p.locator('.settings-tabs').get_attribute('aria-orientation')=='vertical'
 assert p.locator('[data-tab=devices] svg').get_attribute('data-form-icon')=='connect'
 p.locator('[data-tab=appearance]').click()
 sound=p.locator('[data-settings-page=appearance] [data-action=sound]')
 assert sound.get_attribute('aria-pressed')=='false'
 assert sound.locator('svg').get_attribute('data-form-icon')=='mute'
 sound.click()
 assert sound.get_attribute('aria-pressed')=='true'
 assert sound.locator('svg').get_attribute('data-form-icon')=='volume'
 sound.click()
 assert sound.get_attribute('aria-pressed')=='false'
 layout=p.locator('[data-settings-page=appearance] [data-action=layout]')
 original=layout.locator('svg').get_attribute('data-form-icon')
 assert original in ['grid','list']
 layout.click()
 assert layout.locator('svg').get_attribute('data-form-icon')==('list' if original=='grid' else 'grid')
 layout.click()
 p.locator('[data-action=theme][data-theme=mist]').focus();p.keyboard.press('Enter')
 assert p.locator('[data-action=theme][data-theme=mist]').evaluate('(el)=>el===document.activeElement')
 assert p.locator('[data-action=theme][aria-pressed=true]').get_attribute('data-theme')=='mist'
 p.locator('[data-action=theme][data-theme=aurora]').click()
 p.locator('[data-tab=sources]').click()
 assert p.locator('[data-settings-page=sources]').is_visible()
 # Three-theme evidence: actual simulated WebView, not physical TV.
 baseline=json.loads((WEB.parent/'quality/ux-preservation-015.json').read_text())
 assert set(p.locator('.settings-tab').evaluate_all('els=>els.map(e=>e.dataset.tab)'))==set(baseline['settingsTabs'])
 captures=[]
 for theme,label,rgb in [('aurora','Dark','rgb(28, 28, 30)'),('mist','Intermediate','rgb(245, 245, 247)'),('light','Light','rgb(245, 245, 247)')]:
  p.evaluate('(theme)=>document.documentElement.dataset.theme=theme',theme)
  p.locator('#swissPreset').focus();p.keyboard.press('Enter');p.locator('#tvPicker').wait_for(state='visible')
  assert p.locator('#tvPicker').evaluate('(el)=>getComputedStyle(el).backgroundColor')==rgb,theme
  assert p.locator('#tvPicker .picker-close').is_visible()
  path=OUT/('Zacte-Form-TV-Picker-'+label+'.png');p.screenshot(path=str(path),animations='disabled');captures.append((label,path))
  p.evaluate('zapBack()');assert not p.locator('#tvPicker').is_visible()
 compare=browser.new_page(viewport={'width':1920,'height':405})
 compare.set_content('<body style="margin:0;background:#111;color:white;font:16px system-ui;display:flex;gap:0">'+''.join('<section style="width:640px"><div style="height:40px;padding:8px;box-sizing:border-box">'+label+' — TV picker / simulated WebView</div><img width="640" height="360" src="data:image/png;base64,'+base64.b64encode(path.read_bytes()).decode()+'"></section>' for label,path in captures)+'</body>')
 compare.screenshot(path=str(OUT/'Zacte-Form-TV-Picker-Comparison.png'),animations='disabled');compare.close()
 p.evaluate("document.documentElement.dataset.theme='aurora'")
 p.locator('#swissPreset').focus();p.keyboard.press('Enter');assert p.locator('#tvPicker').is_visible()
 p.keyboard.press('ArrowDown');p.keyboard.press('Enter');assert not p.locator('#tvPicker').is_visible()
 assert 'init7.net' in p.locator('#sourceUrl').input_value()
 p.locator('#swissPreset').focus();p.evaluate("zapRemoteKey('Enter')");assert p.locator('#tvPicker').is_visible();p.evaluate("zapRemoteKey('ArrowRight')");assert p.locator('#tvPicker .picker-close').evaluate('(el)=>el===document.activeElement');p.evaluate("zapRemoteKey('Enter')");assert not p.locator('#tvPicker').is_visible();assert p.locator('#swissPreset').evaluate('(el)=>el===document.activeElement')
 p.evaluate("zapRemoteKey('Enter')");assert p.locator('#tvPicker').is_visible();p.evaluate('zapBack()');assert not p.locator('#tvPicker').is_visible()
 p.locator('#m3uText').fill(M3U);p.locator('#m3uText').focus();p.evaluate("zapRemoteKey('ArrowDown')");assert p.get_by_role('button',name='Import text').evaluate('(el)=>el===document.activeElement');p.evaluate("zapRemoteKey('ArrowUp')");assert p.locator('#m3uText').evaluate('(el)=>el===document.activeElement');p.evaluate("zapRemoteKey('ArrowDown')");p.evaluate("zapRemoteKey('Enter')")
 p.wait_for_function('()=>(cfg.channels.length===2)')
 p.locator('#sourceRemember').focus();p.evaluate("zapRemoteKey('ArrowDown')");assert p.locator('#sourceForm button[type=submit]').evaluate('(el)=>el===document.activeElement')
 p.locator('#m3uText').fill(PRIVATE);p.get_by_role('button',name='Import text').click()
 p.wait_for_function('()=>(cfg.channels.length===3)')
 assert p.evaluate('publicConfig().channels.length===2')
 p.locator('#sourceMediaKind').select_option('radio');p.locator('#m3uText').fill('#EXTM3U\n#EXTINF:-1,Radio explicit\nhttps://example.test/audio-stream');p.get_by_role('button',name='Import text').click();p.wait_for_function("()=>cfg.channels.some(c=>c.name==='Radio explicit'&&c.media==='radio')");assert p.evaluate("cfg.sources.some(s=>s.mediaKind==='radio')");p.locator('#directName').fill('Personal video');p.locator('#directUrl').fill('https://example.test/private-video.mp4');p.locator('#directMediaKind').select_option('movie');p.locator('#directSourceForm button[type=submit]').click();p.wait_for_function("()=>cfg.channels.some(c=>c.name==='Personal video'&&c.media==='movie')")
 p.reload();p.wait_for_function('()=>(cfg.channels.length===5)');assert p.evaluate("cfg.channels.some(c=>c.name==='Personal video'&&c.media==='movie')&&cfg.sources.some(s=>s.mediaKind==='radio')")
 assert p.locator('nav [data-action=live]').get_attribute('aria-current')=='page'
 p.locator('nav [data-action=radio]').click();p.get_by_role('button',name='Watch Radio One').wait_for()
 p.locator('nav [data-action=live]').click();p.get_by_role('button',name='Watch News One').click()
 assert p.evaluate('nativePlayback.rows.some(c=>c.name==="News One")')
 assert p.evaluate('nativePlayback.rows.every(c=>c.group&&c.id)')
 p.locator('nav [data-action=media]').click();p.get_by_role('button',name='Browse files').click();assert p.evaluate('mediaOpened')
 p.locator('nav [data-action=settings]').click();p.locator('[data-tab=devices]').click();p.locator('[data-action=remotePair]').click();assert p.evaluate('remotePairRequested')
 p.locator('[data-tab=security]').click();assert p.locator('[data-settings-page=security]').is_visible()
 p.get_by_role('button',name='Set PIN').click();p.locator('#pinNew').fill('482716');p.locator('#pinConfirm').fill('482716');p.locator('#pinForm [type=submit]').click();p.locator('#pinDialog').wait_for(state='hidden')
 p.get_by_role('button',name='Lock now').click();p.locator('nav [data-action=settings]').click();assert p.locator('#pinDialog').is_visible()
 p.locator('#pinOld').fill('111111');p.locator('#pinForm [type=submit]').click();p.get_by_text('Incorrect PIN',exact=True).wait_for()
 p.locator('#pinOld').fill('482716');p.locator('#pinForm [type=submit]').click();p.locator('#pinDialog').wait_for(state='hidden')
 p.locator('[data-tab=sources]').click();p.locator('#sourceName').fill('Unsaved form');p.locator('[data-tab=guide]').click();p.locator('[data-tab=sources]').click();assert p.locator('#sourceName').input_value()=='Unsaved form';p.screenshot(path=str(OUT/'Zacte-Pulse-TV-Settings.png'),animations='disabled')
 # Check remembered PIN after a reload; source data must remain available.
 p.reload();p.wait_for_function('()=>(cfg.channels.length===5)');p.locator('nav [data-action=settings]').click();assert p.locator('#pinDialog').is_visible();p.locator('#pinCancel').click();assert not p.locator('#pinDialog').is_visible()
 # Large provider library: page size is bounded, all groups remain reachable from the player bridge.
 p.evaluate('''()=>{const large=['#EXTM3U',...Array.from({length:1200},(_,i)=>'#EXTINF:-1 group-title="Group '+(i%8)+'",Stress '+i+'\\nhttps://example.test/live-test/'+i+'.m3u8')].join('\\n');addM3u(large,'Stress test','', '',true);nav('live','Group 0')}''')
 assert p.locator('.tile').count()<=24
 p.locator('.tile').first.focus();assert p.locator('#spotName').inner_text()==p.locator('.tile').first.locator('.tiletitle').inner_text();assert p.locator('.channel-spotlight').is_visible()
 p.locator('.tile').first.click();assert p.evaluate('nativePlayback.rows.length>=1200')
 p.screenshot(path=str(OUT/'Zacte-Pulse-TV-Library.png'),animations='disabled')
 assert not errors,errors
 ctx.close()
 ctx,p,errors=make(False,{'width':390,'height':844})
 assert p.locator('html').get_attribute('data-device')=='mobile'
 assert p.locator('nav .navbtn').count()==5
 assert p.locator('.mobile-destination').count()==7
 assert p.locator('.mobile-destination[data-action=podcasts]').is_visible()
 p.locator('nav [data-action=podcasts]').tap();assert p.locator('#podcastFeedForm').count()==1;p.locator('nav [data-action=home]').tap()
 assert p.locator('.channel-spotlight').count()==0
 p.locator('.mobile-destination[data-action=radio]').tap();assert p.locator('nav [data-action=radio]').get_attribute('aria-current')=='page'
 p.locator('nav [data-action=home]').tap();assert p.locator('.mobile-start').is_visible()
 assert p.locator('nav').evaluate('(el)=>el.scrollWidth<=el.clientWidth')
 p.locator('nav [data-action=more]').tap();assert p.locator('#moreNavigation').is_visible();assert p.locator('nav [data-action=more]').get_attribute('aria-expanded')=='true'
 assert set(p.locator('[data-more-page]').evaluate_all('els=>els.map(e=>e.dataset.morePage)'))=={'movies','media','guide','favorites','search','settings'}
 # Verify a short cancelled drag and a committed touch dismissal on the actual sheet.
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
 sheet=p.locator('#moreNavigation')
 swipe(p,sheet.locator('.drawer-heading'),0,28)
 assert sheet.is_visible()
 swipe(p,sheet.locator('.drawer-heading'),0,115)
 sheet.wait_for(state='hidden')
 p.wait_for_function("()=>document.querySelector('nav [data-action=more]').getAttribute('aria-expanded')==='false'")
 p.evaluate("""()=>{window.__reopenEvents=[];for(const type of ['pointerdown','pointerup','touchstart','touchend','click','close'])document.addEventListener(type,e=>{if(window.__reopenEvents.length<100)window.__reopenEvents.push({type,target:e.target.id||e.target.closest('[data-action]')?.dataset.action||e.target.tagName,open:document.querySelector('#moreNavigation').open,prevented:e.defaultPrevented});},true)}""")
 p.locator('nav [data-action=more]').tap()
 try:
  p.locator('#moreNavigation').wait_for(state='visible',timeout=5000)
 except Exception:
  print('Immediate reopen diagnostic:',p.evaluate("()=>window.__reopenEvents"))
  raise
 p.locator('#moreClose').tap();assert not p.locator('#moreNavigation').is_visible();p.wait_for_function("()=>document.querySelector('nav [data-action=more]').getAttribute('aria-expanded')==='false'")
 p.locator('nav [data-action=more]').tap();p.locator('[data-more-page=guide]').tap();assert not p.locator('#moreNavigation').is_visible()
 p.locator('nav [data-action=more]').tap();p.locator('[data-more-page=settings]').tap();p.locator('[data-tab=appearance]').click()
 p.get_by_role('button',name='Light',exact=True).click()
 assert p.locator('html').get_attribute('data-theme')=='light'
 assert p.locator('[data-action=theme][aria-pressed=true]').count()==1
 assert p.locator('[data-action=theme][data-theme=light]').get_attribute('aria-pressed')=='true'
 assert p.locator('[data-action=theme][data-theme=light]').evaluate('(el)=>el===document.activeElement')
 assert p.locator('.settings-tab').count()==8
 assert p.locator('[data-tab=devices] svg').get_attribute('data-form-icon')=='connect'
 assert p.evaluate("getComputedStyle(document.documentElement).colorScheme==='light'")
 assert p.locator('.wordmark span').text_content()=='Zacte'
 assert p.locator('.wordmark .header-brand').get_attribute('src')=='icon.svg'
 assert 'Zapnoria' not in p.locator('body').inner_text()
 p.screenshot(path=str(OUT/'Zacte-Player-Light.png'),animations='disabled')
 p.get_by_role('button',name='Dark',exact=True).click()
 p.screenshot(path=str(OUT/'Zacte-Player-Dark.png'),animations='disabled')
 p.get_by_role('button',name='Mist').click()
 assert p.locator('[data-action=theme][data-theme=mist]').get_attribute('aria-pressed')=='true'
 assert p.locator('[data-action=theme][data-theme=mist]').evaluate('(el)=>el===document.activeElement')
 assert p.evaluate('document.documentElement.scrollWidth<=innerWidth')
 p.screenshot(path=str(OUT/'Zacte-Pulse-Mobile-Portrait.png'),animations='disabled')
 p.set_viewport_size({'width':844,'height':390});p.locator('[data-tab=sources]').click()
 assert p.locator('#sourceForm').is_visible()
 assert p.evaluate('document.documentElement.scrollWidth<=innerWidth')
 p.screenshot(path=str(OUT/'Zacte-Pulse-Mobile-Landscape.png'),animations='disabled')
 p.locator('nav [data-action=more]').tap();p.locator('[data-more-page=media]').tap();p.get_by_role('button',name='Browse files').click();assert p.evaluate('mediaOpened');p.locator('#mediaAddress').fill('https://example.test/clip.mp4');p.locator('#mediaAddressForm button').click();p.wait_for_function("()=>window.nativePlayback?.rows?.[0]?.url==='https://example.test/clip.mp4'")
 assert not errors,errors
 browser.close()
 print('PASS: TV profile, eight tabs, connected devices, remote-style select, retained playlists after reload, radio, bridge payload, local picker, PIN, mobile portrait and landscape (simulated Android bridge)')
