"""Real RTCDataChannel test on loopback; not cross-device or physical acceptance."""
from pathlib import Path
from playwright.sync_api import sync_playwright
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from functools import partial
from threading import Thread
root=Path(__file__).resolve().parents[1]/'web'
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
setup="""()=>{window.events=[];window.peer=new ZacteLocalConnect.Peer({onState:s=>window.state=s,onRequest:r=>events.push(r),onReceipt:r=>events.push(r)});peer.emit()}"""
try:
 with sync_playwright() as p:
  for engine in [p.chromium,p.firefox]:
   browser=engine.launch(headless=True)
   a,b=browser.new_page(),browser.new_page()
   for page in [a,b]:
    page.goto(url+'connect-web.js')
    page.set_content('<html><body>Connect test</body></html>')
    page.add_script_tag(url=url+'connect-web.js')
    assert page.evaluate('ZacteLocalConnect.available()')
    page.evaluate(setup)
   offer=a.evaluate('peer.makeOffer()')
   answer=b.evaluate('(o)=>peer.acceptOffer(o)',offer)
   a.evaluate('(o)=>peer.acceptAnswer(o)',answer)
   for page in [a,b]:page.wait_for_function('state.connected && state.code',timeout=25000)
   assert a.evaluate('state.code')==b.evaluate('state.code')
   assert a.evaluate("()=>{try{peer.sendMedia('https://example.test/a.mp4');return false}catch{return true}}")
   a.evaluate('peer.confirm()')
   assert not a.evaluate('peer.ready()')
   b.evaluate('peer.confirm()')
   for page in [a,b]:page.wait_for_function('state.ready',timeout=8000)
   for bad in ['http://example.test/a','https://a:b@example.test/a','javascript:alert(1)']:
    assert a.evaluate('(u)=>{try{peer.sendMedia(u);return false}catch{return true}}',bad)
   ident=a.evaluate("peer.sendMedia('https://example.test/movie.mp4?token=fixture')")
   b.wait_for_function('events.length===1')
   assert b.evaluate('events[0].url')=='https://example.test/movie.mp4?token=fixture'
   b.evaluate('(id)=>peer.respond(id,false)',ident)
   a.wait_for_function("events[0]?.state==='declined'")
   ident=a.evaluate("peer.sendMedia('https://example.test/radio.mp3')")
   b.wait_for_function('events.length===2')
   b.evaluate('(id)=>peer.respond(id,true)',ident)
   a.wait_for_function("events[1]?.state==='accepted'")
   a.evaluate('peer.close()');b.wait_for_function('state.closed',timeout=10000)
   browser.close()
   print('PASS: '+engine.name+' real WebRTC, mutual confirmation, exact URL, refusal, receipt and close')
finally:server.shutdown()
