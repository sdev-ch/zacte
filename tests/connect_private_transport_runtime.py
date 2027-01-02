"""Real DTLS/SCTP channel with separate encrypted browser stores.
Host-only test path; no external STUN service or independently routed WAN proof."""
from pathlib import Path
from playwright.sync_api import sync_playwright
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from functools import partial
from threading import Thread
import json

root=Path(__file__).resolve().parents[1]
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
password='fixture only private transport password'
key='a'*32

def page(ctx):
 p=ctx.new_page()
 p.route(url+'lab-fixture.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body>Private transport lab</body></html>'))
 p.goto(url+'lab-fixture.html')
 for name in ('web/connect-checkpoint-register.js','web/connect-vault.js','web/connect-store.js','web/connect-remote-policy.js','lab/connect-private-transport.js','lab/connect-private-signaling.js'):
  p.add_script_tag(url=url+name)
 p.evaluate("async pass=>{window.store=await ZacteConnectStore.create(pass);window.receipts=[]}",password)
 return p
def reject(p,fn,arg):
 assert p.evaluate("async arg=>{try{await ("+fn+")(arg);return false}catch{return true}}",arg)
def prepare(p,peer,role,auto=False):
 p.evaluate("async ([peerId,key,role,deliverPending])=>{window.link=await ZactePrivateTransportLab.open({store,peerId,key,role,deliverPending,onReceipt:r=>receipts.push(r)})}",[peer,key,role,auto])
def connect(a,b,ai,bi,auto=False):
 prepare(a,bi,'sender',auto);prepare(b,ai,'receiver')
 ticket=b.evaluate("async ([id,k])=>{window.signal=await ZactePrivateSignalLab.receiver(store,id,k);return signal.ticket}",[ai,key])
 # Wrong destination, changed signed prekey and wrong proof fail before SDP.
 reject(a,"([id,k,t])=>ZactePrivateSignalLab.sender(store,id,k,t)",[ai,key,ticket])
 wrong=dict(ticket,nonce='f'*32 if ticket['nonce']!='f'*32 else 'e'*32)
 reject(a,"([id,k,t])=>ZactePrivateSignalLab.sender(store,id,k,t)",[bi,key,wrong])
 a.evaluate("async ([id,k,t])=>{window.signal=await ZactePrivateSignalLab.sender(store,id,k,t)}",[bi,key,ticket])
 envelope=a.evaluate("async()=>signal.sealOffer(await link.makeOffer())")
 assert 'sdp' not in envelope and 'candidate:' not in json.dumps(envelope)
 answer=b.evaluate("async x=>signal.sealAnswer(await link.acceptOffer(await signal.openOffer(x)))",envelope)
 reject(b,'x=>signal.openOffer(x)',envelope)
 a.evaluate("async x=>link.acceptAnswer(await signal.openAnswer(x))",answer)
 reject(a,'x=>signal.openAnswer(x)',answer)
 for p in (a,b):p.wait_for_function("link.state().phase==='ready'",timeout=25000)
try:
 with sync_playwright() as pw:
  for engine in (pw.chromium,pw.firefox):
   browser=engine.launch(headless=True)
   ca,cb=browser.new_context(),browser.new_context()
   a,b=page(ca),page(cb)
   ai,bi=a.evaluate('store.publicIdentity()'),b.evaluate('store.publicIdentity()')
   for p,r,ref in ((a,bi,'c'*64),(b,ai,'d'*64)):
    p.evaluate("async ([r,k,ref])=>{await store.pinPeer(r.publicKey,r.fingerprint);await store.bindMedia(r.id,k,ref)}",[r,key,ref])
   reject(b,"([peerId,key])=>ZactePrivateTransportLab.open({store,peerId,key,role:'receiver'})",[ai['id'],key])
   b.evaluate("([id,k])=>store.grantRemote(id,k,3600)",[ai['id'],key])
   reject(b,"([peerId,key])=>ZactePrivateTransportLab.open({store,peerId,key,role:'receiver',stun:'turn:example.invalid'})",[ai['id'],key])
   # Corrupt a ciphertext on a disposable ticket; it cannot be retried.
   ticket=b.evaluate("async ([id,k])=>{window.badSignal=await ZactePrivateSignalLab.receiver(store,id,k);return badSignal.ticket}",[ai['id'],key])
   a.evaluate("async ([id,k,t])=>{window.badSignal=await ZactePrivateSignalLab.sender(store,id,k,t)}",[bi['id'],key,ticket])
   msg=a.evaluate("badSignal.sealOffer('synthetic private invitation')")
   bad=dict(msg,data=('0' if msg['data'][0]!='0' else '1')+msg['data'][1:])
   reject(b,'x=>badSignal.openOffer(x)',bad)
   reject(b,'x=>badSignal.openOffer(x)',msg)
   connect(a,b,ai['id'],bi['id'])
   record=a.evaluate("([id,k])=>store.localWrite(id,k,{state:'position',atMs:7000,durationMs:20000})",[bi['id'],key])
   assert a.evaluate('link.sendStored()')==record
   a.wait_for_function('receipts.length===1')
   assert a.evaluate('receipts[0]')=={'seq':1,'status':'stored'}
   assert b.evaluate("([id,k])=>store.checkpoint(id,k)",[ai['id'],key])==record
   # A new authenticated session must not automatically send an ordinary saved
   # position. Explicitly staged records, however, survive disconnect and send.
   for p in (a,b):p.evaluate('link.close()')
   connect(a,b,ai['id'],bi['id'],True)
   assert a.evaluate('link.sendPending()') is None
   assert a.evaluate('receipts.length')==1
   for p in (a,b):p.evaluate('link.close()')
   a.evaluate("()=>store.stageMedia('c'.repeat(64),{state:'position',atMs:9000,durationMs:20000})")
   record=a.evaluate("([id,k])=>store.pendingCheckpoint(id,k)",[bi['id'],key])
   assert record['atMs']==9000
   # Close/reopen the sender's encrypted store before reconnect.
   a.evaluate('store.lock()')
   a.evaluate("async pass=>{window.store=await ZacteConnectStore.unlock(pass)}",password)
   connect(a,b,ai['id'],bi['id'],True)
   a.wait_for_function('receipts.length===2')
   assert a.evaluate("([id,k])=>store.pendingCheckpoint(id,k)",[bi['id'],key]) is None
   assert b.evaluate("([id,k])=>store.checkpoint(id,k)",[ai['id'],key])==record
   assert a.evaluate('link.sendPending()') is None
   # Revocation from an independent tab invalidates the established receiver.
   other=cb.new_page();other.goto(url+'lab-fixture.html')
   for name in ('web/connect-checkpoint-register.js','web/connect-vault.js','web/connect-store.js'):
    other.add_script_tag(url=url+name)
   other.evaluate("async pass=>{window.store=await ZacteConnectStore.unlock(pass)}",password)
   other.evaluate("([id,k])=>store.revokeRemote(id,k)",[ai['id'],key])
   a.evaluate("([id,k])=>store.localWrite(id,k,{state:'cleared'})",[bi['id'],key])
   a.evaluate('link.sendStored()')
   b.wait_for_function('link.state().closed')
   assert a.evaluate('receipts.length')==2
   assert other.evaluate("([id,k])=>store.checkpoint(id,k)",[ai['id'],key])==record
   # LAN association is unaffected by WAN revocation.
   assert other.evaluate('store.status()')['peers'][0]['id']==ai['id']
   for p in (a,b):p.evaluate('link.close()')
   for p in (a,b,other):p.evaluate('store.lock()')
   ca.close();cb.close();browser.close()
   print('PASS '+engine.name+': encrypted signaling, authenticated reconnect, staged-only delivery, persistent queue, committed receipts and cross-tab revocation',flush=True)
finally:server.shutdown()
