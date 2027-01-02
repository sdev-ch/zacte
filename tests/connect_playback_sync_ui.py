"""Real browser UI / WebRTC / encrypted IndexedDB. Adapter fixture is not physical Player acceptance."""
from pathlib import Path
from playwright.sync_api import sync_playwright
from http.server import SimpleHTTPRequestHandler,ThreadingHTTPServer
from functools import partial
from threading import Thread
import json
root=Path(__file__).resolve().parents[1]/'web'
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
password='fixture-only playback sync password'
def make_page(ctx,id):
 p=ctx.new_page()
 p.route(url+'sync-test.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body></body></html>'))
 p.goto(url+'sync-test.html')
 for name in ('connect-checkpoint-register.js','connect-vault.js','connect-store.js','connect-web.js','connect-playback-sync.js'):
  p.add_script_tag(url=url+name)
 p.evaluate("""id=>{window.applied=[];window.openSync=()=>ZactePlaybackSync.open({fr:false,media:()=>[{id,name:'Same film'}],binding:async x=>{if(x!==id)throw Error();return (id==='local-a'?'a':'b').repeat(64)},snapshot:x=>x===id?{state:'position',atMs:7000,durationMs:20000}:null,apply:(x,r)=>applied.push({id:x,record:r})});openSync()}""",id)
 return p
def unlock(p):
 p.locator('#syncPass').fill(password)
 p.locator('#syncUnlock').click()
 p.wait_for_function("document.querySelector('#syncOwnIdentity').value.length>0")
 return json.loads(p.locator('#syncOwnIdentity').input_value())
def connect(a,b,key=None):
 if key is not None:
  a.locator('#syncKey').fill(key)
 a.locator('#syncCreate').click()
 a.wait_for_function("document.querySelector('#syncOutput').value.length>0")
 invitation=a.locator('#syncOutput').input_value()
 wrapped=json.loads(invitation)
 assert wrapped['type']=='zacte-playback-invitation'
 # Corrupted key must fail before the receiving screen opens a session.
 wrong=dict(wrapped,key=('0' if wrapped['key'][0]!='0' else '1')+wrapped['key'][1:])
 b.locator('#syncExchange').fill(json.dumps(wrong))
 b.locator('#syncAccept').click()
 b.wait_for_function("document.querySelector('#syncStatus').textContent.includes('unavailable')")
 assert b.locator('#playbackSyncDialog').get_attribute('data-sync-phase')=='idle'
 b.locator('#syncExchange').fill(invitation)
 b.locator('#syncAccept').click()
 b.wait_for_function("document.querySelector('#syncOutput').value.length>0")
 a.locator('#syncExchange').fill(b.locator('#syncOutput').input_value())
 a.locator('#syncFinish').click()
 for p in (a,b):p.wait_for_function("document.querySelector('#playbackSyncDialog').dataset.syncPhase==='ready'",timeout=25000)
try:
 with sync_playwright() as pw:
  for engine in (pw.chromium,pw.firefox):
   browser=engine.launch(headless=True)
   ca,cb=browser.new_context(viewport={'width':390,'height':844}),browser.new_context(viewport={'width':1280,'height':900})
   a,b=make_page(ca,'local-a'),make_page(cb,'local-b')
   ai,bi=unlock(a),unlock(b)
   for p,x in ((a,bi),(b,ai)):
    p.locator('#syncRemoteIdentity').fill(json.dumps(x))
    p.locator('#syncFingerprint').fill('0'*64)
    p.locator('#syncPin').click()
    p.wait_for_function("document.querySelector('#syncStatus').textContent.includes('unavailable')")
    assert p.locator('#syncPeer option').count()==0
    p.locator('#syncFingerprint').fill(x['fingerprint'])
    p.locator('#syncPin').click()
    p.wait_for_function("document.querySelector('#syncPeer').options.length===1")
   # The invitation now includes a generated opaque key. No second copy step.
   assert not a.locator('#syncKey').input_value() and not b.locator('#syncKey').input_value()
   a.locator('#syncScreenName').fill('Living room')
   a.locator('#syncRenameScreen').click()
   a.wait_for_function("document.querySelector('#syncPeer').selectedOptions[0].textContent.startsWith('Living room')")
   connect(a,b)
   key=a.locator('#syncKey').input_value()
   assert len(key)==32 and b.locator('#syncKey').input_value()==key
   a.locator('#syncSave').click()
   a.wait_for_function("document.querySelector('#syncStatus').textContent.includes('Confirmed by')")
   b.wait_for_function("document.querySelector('#syncPosition').textContent.includes('0:07')")
   assert b.evaluate('applied.length')==0
   b.locator('#syncApply').click()
   b.wait_for_function('applied.length===1')
   assert b.evaluate('applied[0].id')=='local-b'
   assert b.evaluate('applied[0].record.atMs')==7000
   a.locator('#syncClose').click();b.locator('#syncClose').click()
   for p in (a,b):
    p.wait_for_function("!document.querySelector('#playbackSyncDialog').open&&document.querySelector('#playbackSyncDialog').children.length===0")
    p.evaluate('openSync()');unlock(p)
    p.wait_for_function("document.querySelector('#syncPeer').options.length===1")
   for page in (a,b):
    page.wait_for_function("document.querySelector('#syncKey').disabled&&document.querySelector('#syncKey').value.length===32")
    assert page.locator('#syncKey').input_value()==key
   assert a.locator('#syncScreenName').input_value()=='Living room'
   assert '0:07' in b.locator('#syncPosition').inner_text()
   # Import the committed position while no WebRTC session exists.
   b.locator('#syncApply').click()
   b.wait_for_function('applied.length===2')
   assert b.evaluate('applied[1].record.atMs')==7000
   connect(a,b)
   assert '0:07' in b.locator('#syncPosition').inner_text()
   b.locator('#syncClear').click()
   a.wait_for_function("document.querySelector('#syncPosition').textContent.includes('cleared')")
   a.locator('#syncApply').click()
   a.wait_for_function('applied.length===1')
   assert a.evaluate('applied[0].record.state')=='cleared'
   # Another unlocked handle revokes the peer. The UI must not import a cached record.
   a.locator('#syncSave').click()
   b.wait_for_function("document.querySelector('#syncPosition').textContent.includes('0:07')")
   before=b.evaluate('applied.length')
   b.evaluate("async ([pass,id])=>{const other=await ZacteConnectStore.unlock(pass);await other.revoke(id);await other.lock()}",[password,ai['id']])
   b.locator('#syncApply').click()
   b.wait_for_function("document.querySelector('#syncStatus').textContent.includes('unavailable')")
   assert b.evaluate('applied.length')==before
   for p in (a,b):p.locator('#syncClose').click()
   ca.close();cb.close();browser.close()
   print('PASS '+engine.name+': explicit pairing, stored receipt, separate local media IDs, reopening, clear')
finally:server.shutdown()
