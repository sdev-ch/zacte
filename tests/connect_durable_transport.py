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
other='d'*32
password='test only durable transport phrase 2027'

def page(ctx):
    p=ctx.new_page()
    p.route(url+'durable.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body>Durable checkpoint test</body></html>'))
    p.goto(url+'durable.html')
    for name in ('connect-checkpoint-register.js','connect-vault.js','connect-store.js','connect-web.js'):
        p.add_script_tag(url=url+name)
    return p

def prepare(a,b,aid,bid,ka=key,kb=key):
    for p,rid,k in ((a,bid,ka),(b,aid,kb)):
        p.evaluate("async ([id,k])=>{window.events=[];window.receipts=[];window.peer=await ZacteLocalConnect.fromStore(store,id,{mediaKey:k,onState:s=>window.state=s,onCheckpoint:r=>events.push(r),onCheckpointReceipt:r=>receipts.push(r)});peer.emit()}",[rid,k])

def pair(a,b,aid,bid):
    prepare(a,b,aid,bid)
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
   for p,r in ((a,bi),(b,ai)):
    p.evaluate("([id,k])=>store.authorize(id,k)",[r['id'],other])
   prepare(a,b,ai['id'],bi['id'],key,other)
   offer=a.evaluate('peer.makeOffer()')
   assert b.evaluate("async o=>{try{await peer.acceptOffer(o);return false}catch{return true}}",offer)
   for p in (a,b):p.evaluate('peer.close()')
   pair(a,b,ai['id'],bi['id'])
   assert a.evaluate("k=>{try{peer.checkpointState(k);return false}catch{return true}}",other)
   assert a.evaluate("async k=>{try{await peer.sendStoredCheckpoint(k,{state:'position',atMs:3000,durationMs:20000});return false}catch{return true}}",other)
   assert a.evaluate("([id,k])=>store.checkpoint(id,k)",[bi['id'],other]) is None
   rec=a.evaluate("k=>peer.sendStoredCheckpoint(k,{state:'position',atMs:7000,durationMs:20000})",key)
   b.wait_for_function('events.length===1')
   a.wait_for_function('receipts.length===1')
   assert a.evaluate('receipts[0].status')=='stored'
   assert a.evaluate('receipts[0].record')==rec
   assert a.evaluate('k=>peer.sendPendingCheckpoint(k)',key) is None
   assert a.evaluate('receipts.length')==1
   assert b.evaluate("([id,k])=>store.checkpoint(id,k)",[ai['id'],key])==rec
   for p in (a,b):
    p.evaluate("async()=>{peer.close();await store.lock()}")
    p.close()
   a,b=page(ca),page(cb)
   for p in (a,b):p.evaluate("async pass=>{window.store=await ZacteConnectStore.unlock(pass)}",password)
   # A local playback update while disconnected remains local until a peer
   # confirms it, and is retransmitted with the original logical counter.
   offline=a.evaluate("([id,k])=>store.localWrite(id,k,{state:'position',atMs:9000,durationMs:20000})",[bi['id'],key])
   pair(a,b,ai['id'],bi['id'])
   assert a.evaluate('k=>peer.checkpointState(k)',key)==offline
   assert b.evaluate('k=>peer.checkpointState(k)',key)==rec
   assert a.evaluate('k=>peer.resendStoredCheckpoint(k)',key)==offline
   a.wait_for_function("receipts.length===1&&receipts[0].status==='stored'")
   b.wait_for_function('events.length===1')
   assert b.evaluate("([id,k])=>store.checkpoint(id,k)",[ai['id'],key])==offline
   assert a.evaluate('k=>peer.resendStoredCheckpoint(k)',key)==offline
   a.wait_for_function('receipts.length===2')
   assert b.evaluate('events.length')==1
   assert b.evaluate('k=>peer.resendStoredCheckpoint(k)',key) is None
   cleared=b.evaluate("k=>peer.sendStoredCheckpoint(k,{state:'cleared'})",key)
   a.wait_for_function('events.length===1')
   b.wait_for_function("receipts.length===1&&receipts[0].status==='stored'")
   assert cleared['seq']==3 and a.evaluate("([id,k])=>store.checkpoint(id,k)",[bi['id'],key])==cleared
   # Existing authenticated session cannot accept another checkpoint after revoke.
   a.evaluate("id=>store.revoke(id)",bi['id'])
   b.evaluate("k=>peer.sendStoredCheckpoint(k,{state:'position',atMs:4000,durationMs:20000})",key)
   a.wait_for_function('state.closed',timeout=10000)
   assert a.evaluate('events.length')==1
   b.wait_for_function("receipts.length===2&&receipts[1].status==='unconfirmed'")
   assert a.evaluate('store.status()')['peers']==[]
   for p in (a,b):p.evaluate("async()=>{peer.close();await store.lock()}")
   ca.close();cb.close();browser.close()
   print('PASS '+engine.name+': persisted transport, offline retry with receipt, duplicate suppression, clear and revocation rejection',flush=True)
finally:
 server.shutdown()
