"""Three real isolated browser profiles. Explicit staging, offline restart and automatic per-screen delivery.
Adapter fixtures stand in for local media libraries; no physical TV acceptance."""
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
password='fixture-only multiscreen vault password'
key_ab='a'*32
key_ac='b'*32
refs=['1'*64,'2'*64,'3'*64]
def page(ctx,i):
 p=ctx.new_page()
 p.route(url+'multi-test.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body></body></html>'))
 p.goto(url+'multi-test.html')
 for name in ('connect-checkpoint-register.js','connect-vault.js','connect-store.js','connect-web.js','connect-playback-sync.js'):
  p.add_script_tag(url=url+name)
 p.evaluate("""([i,ref])=>{window.applied=[];window.openSync=()=>ZactePlaybackSync.open({fr:false,media:()=>[{id:'movie-'+i,name:'Same film'}],binding:async()=>ref,snapshot:()=>({state:'position',atMs:12000,durationMs:30000}),apply:(id,record)=>applied.push({id,record})});}""",[i,refs[i]])
 return p
def seed(p):
 return p.evaluate("async pass=>{window.store=await ZacteConnectStore.create(pass);return store.publicIdentity()}",password)
def bind(p,identity,key,ref):
 p.evaluate("async ([x,k,r])=>{await store.pinPeer(x.publicKey,x.fingerprint);await store.bindMedia(x.id,k,r)}",[identity,key,ref])
def open_ui(p,identity):
 p.evaluate('openSync()')
 p.locator('#syncPass').fill(password);p.locator('#syncUnlock').click()
 p.wait_for_function("document.querySelector('#syncPeer').options.length>0&&!document.querySelector('#syncPeer').disabled")
 p.locator('#syncPeer').select_option(identity['id'])
 p.wait_for_function("document.querySelector('#syncKey').disabled&&document.querySelector('#syncKey').value.length===32")
def connect(a,b):
 a.locator('#syncCreate').click()
 a.wait_for_function("document.querySelector('#syncOutput').value.length>0")
 b.locator('#syncExchange').fill(a.locator('#syncOutput').input_value())
 b.locator('#syncAccept').click()
 b.wait_for_function("document.querySelector('#syncOutput').value.length>0")
 a.locator('#syncExchange').fill(b.locator('#syncOutput').input_value())
 a.locator('#syncFinish').click()
 for p in (a,b):p.wait_for_function("document.querySelector('#playbackSyncDialog').dataset.syncPhase==='ready'",timeout=25000)
def close_ui(p):
 p.locator('#syncClose').click()
 p.wait_for_function("!document.querySelector('#playbackSyncDialog').open&&document.querySelector('#playbackSyncDialog').children.length===0")
def pending(p,identity,key):
 return p.evaluate("async ([pass,id,k])=>{const s=await ZacteConnectStore.unlock(pass);try{return await s.pendingCheckpoint(id,k)}finally{await s.lock()}}",[password,identity['id'],key])
try:
 with sync_playwright() as pw:
  for engine in (pw.chromium,pw.firefox):
   browser=engine.launch(headless=True)
   contexts=[browser.new_context() for _ in range(3)]
   a,b,c=[page(ctx,i) for i,ctx in enumerate(contexts)]
   ai,bi,ci=[seed(p) for p in (a,b,c)]
   bind(a,bi,key_ab,refs[0]);bind(a,ci,key_ac,refs[0])
   bind(b,ai,key_ab,refs[1]);bind(c,ai,key_ac,refs[2])
   for p in (a,b,c):p.evaluate('store.lock()')
   c.close()
   open_ui(a,bi)
   a.locator('#syncStageAll').click()
   a.wait_for_function("document.querySelector('#syncStatus').textContent.includes('2 associated screens')")
   close_ui(a);a.close()
   a=page(contexts[0],0)
   assert pending(a,bi,key_ab)['atMs']==12000
   assert pending(a,ci,key_ac)['atMs']==12000
   open_ui(a,bi);open_ui(b,ai);connect(a,b)
   a.wait_for_function("document.querySelector('#syncStatus').textContent.includes('Confirmed by')")
   b.wait_for_function("document.querySelector('#syncPosition').textContent.includes('0:12')")
   assert b.evaluate('applied.length')==0
   b.locator('#syncApply').click();b.wait_for_function('applied.length===1')
   assert b.evaluate('applied[0].record.key')==key_ab
   assert pending(a,bi,key_ab) is None
   assert pending(a,ci,key_ac)['atMs']==12000
   a.locator('#syncSwitchScreen').click()
   a.wait_for_function("document.querySelector('#playbackSyncDialog').dataset.syncPhase==='idle'&&!document.querySelector('#syncPeer').disabled")
   a.locator('#syncPeer').select_option(ci['id'])
   a.wait_for_function("document.querySelector('#syncKey').value==='"+key_ac+"'")
   c=page(contexts[2],2);open_ui(c,ai);connect(a,c)
   a.wait_for_function("document.querySelector('#syncStatus').textContent.includes('Confirmed by')")
   c.wait_for_function("document.querySelector('#syncPosition').textContent.includes('0:12')")
   c.locator('#syncApply').click();c.wait_for_function('applied.length===1')
   assert c.evaluate('applied[0].record.key')==key_ac
   assert pending(a,ci,key_ac) is None
   for p in (a,b,c):close_ui(p)
   for ctx in contexts:ctx.close()
   browser.close()
   print('PASS '+engine.name+': three profiles, encrypted offline queue, restart, independent receipts, screen switch, explicit import',flush=True)
finally:server.shutdown()
