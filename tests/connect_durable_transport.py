"""Candidate: actual encrypted storage + real RTCDataChannel, no production UI."""
from pathlib import Path
from playwright.sync_api import sync_playwright
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from functools import partial
from threading import Thread

root=Path(__file__).resolve().parents[1]/'web'
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
key='c'*32
password='test only durable transport phrase 2027'

def page(ctx):
    p=ctx.new_page()
    p.route(url+'durable.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body>Durable checkpoint test</body></html>'))
    p.goto(url+'durable.html')
    for name in ('connect-checkpoint-register.js','connect-vault.js','connect-store.js','connect-web.js'):
        p.add_script_tag(url=url+name)
    return p

def pair(a,b,aid,bid):
    for p,rid in ((a,bid),(b,aid)):
        p.evaluate("async id=>{window.events=[];window.peer=await ZacteLocalConnect.fromStore(store,id,{onState:s=>window.state=s,onCheckpoint:r=>events.push(r)});peer.emit()}",rid)
    offer=a.evaluate('peer.makeOffer()')
    answer=b.evaluate('o=>peer.acceptOffer(o)',offer)
    a.evaluate('o=>peer.acceptAnswer(o)',answer)
    for p in (a,b):p.wait_for_function('state.pairedAuthenticated&&state.checkpointReady',timeout=25000)

try:
 with sync_playwright() as pw:
  for engine in (pw.chromium,pw.firefox):
   browser=engine.launch(headless=True)
   ca,cb=browser.new_context(),browser.new_context()
   a,b=page(ca),page(cb)
   for p in (a,b):p.evaluate("async pass=>{window.store=await ZacteConnectStore.create(pass)}",password)
   ai,bi=a.evaluate('store.publicIdentity()'),b.evaluate('store.publicIdentity()')
   for p,r in ((a,bi),(b,ai)):
    p.evaluate("async ([r,k])=>{await store.pinPeer(r.publicKey,r.fingerprint);await store.authorize(r.id,k)}",[r,key])
   pair(a,b,ai['id'],bi['id'])
   rec=a.evaluate("k=>peer.sendStoredCheckpoint(k,{state:'position',atMs:7000,durationMs:20000})",key)
   b.wait_for_function('events.length===1')
   assert b.evaluate("([id,k])=>store.checkpoint(id,k)",[ai['id'],key])==rec
   for p in (a,b):
    p.evaluate("async()=>{peer.close();await store.lock()}")
    p.close()
   a,b=page(ca),page(cb)
   for p in (a,b):p.evaluate("async pass=>{window.store=await ZacteConnectStore.unlock(pass)}",password)
   pair(a,b,ai['id'],bi['id'])
   for p in (a,b):assert p.evaluate('k=>peer.checkpointState(k)',key)==rec
   cleared=b.evaluate("k=>peer.sendStoredCheckpoint(k,{state:'cleared'})",key)
   a.wait_for_function('events.length===1')
   assert cleared['seq']==2 and a.evaluate("([id,k])=>store.checkpoint(id,k)",[bi['id'],key])==cleared
   # Existing authenticated session cannot accept another checkpoint after revoke.
   a.evaluate("id=>store.revoke(id)",bi['id'])
   b.evaluate("k=>peer.sendStoredCheckpoint(k,{state:'position',atMs:4000,durationMs:20000})",key)
   a.wait_for_function('state.closed',timeout=10000)
   assert a.evaluate('events.length')==1
   assert a.evaluate('store.status()')['peers']==[]
   for p in (a,b):p.evaluate("async()=>{peer.close();await store.lock()}")
   ca.close();cb.close();browser.close()
   print('PASS '+engine.name+': persisted real transport checkpoint, page reload, clear and revocation rejection',flush=True)
finally:
 server.shutdown()
