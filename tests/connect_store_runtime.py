"""Real IndexedDB and WebCrypto candidate tests in Chromium and Firefox.
No production UI, transport persistence, physical-device or anti-rollback claim.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from functools import partial
from threading import Thread

root=Path(__file__).resolve().parents[1]/'web'
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
password='test only long vault password 2027'
key='a'*32

def setup(page):
    page.route(url+'store-test.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body>Private store test</body></html>'))
    page.goto(url+'store-test.html')
    for name in ('connect-checkpoint-register.js','connect-vault.js','connect-store.js','connect-remote-policy.js'):
        page.add_script_tag(url=url+name)

def reject(page,body,args):
    assert page.evaluate("async args=>{try{await ("+body+")(args);return false}catch{return true}}",args)

try:
 with sync_playwright() as pw:
  for engine in (pw.chromium,pw.firefox):
   browser=engine.launch(headless=True)
   ctx=browser.new_context()
   a=ctx.new_page();setup(a)
   assert not a.evaluate('ZacteConnectStore.exists()')
   a.evaluate("async p=>{window.store=await ZacteConnectStore.create(p)}",password)
   assert a.evaluate('ZacteConnectStore.exists()')
   reject(a,"p=>ZacteConnectStore.create(p)",password)
   identity=a.evaluate('store.publicIdentity()')
   # Test-only remote identity; no production pairing or key provisioning.
   remote=a.evaluate('ZacteConnectVault.create()')
   rid=remote['identity']['id']
   a.evaluate("async r=>{const fp=await ZacteConnectVault.fingerprint(r.identity.publicKey);await store.pinPeer(r.identity.publicKey,fp)}",remote)
   a.evaluate("([id,k])=>store.bindMedia(id,k,'d'.repeat(64))",[rid,key])
   rec=a.evaluate("([id,k])=>store.localWrite(id,k,{state:'position',atMs:6000,durationMs:18000})",[rid,key])
   assert rec['seq']==1
   row=a.evaluate("""()=>new Promise((resolve,reject)=>{const q=indexedDB.open('zacte-connect-private-v1',1);q.onerror=reject;q.onsuccess=()=>{const db=q.result,tx=db.transaction('vault'),r=tx.objectStore('vault').get('current');r.onsuccess=()=>{resolve(r.result);db.close()};r.onerror=reject}})""")
   assert set(row)=={'revision','blob'}
   import json
   assert set(json.loads(row['blob']))=={'v','salt','iv','ciphertext'}
   assert identity['id'] not in row['blob'] and rid not in row['blob'] and key not in row['blob'] and password not in row['blob']
   # Close/reload actual page, unlock from IndexedDB (no in-memory state transfer).
   a.close();a=ctx.new_page();setup(a)
   reject(a,"p=>ZacteConnectStore.unlock(p)",'wrong passphrase for testing')
   a.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   assert a.evaluate('store.publicIdentity()')==identity
   assert a.evaluate("id=>store.binding(id,'d'.repeat(64))",rid)=={'peerId':rid,'key':key,'localRef':'d'*64}
   assert 'bindings' not in a.evaluate('id=>store.snapshotForPairedTransport(id)',rid)
   assert a.evaluate("([id,k])=>store.checkpoint(id,k)",[rid,key])==rec
   b=ctx.new_page();setup(b)
   b.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   # Independent concurrent handles, actual atomic CAS: exactly one write wins.
   # Start them without awaiting either browser evaluation.
   a.evaluate("([id,k])=>{window.write=store.localWrite(id,k,{state:'cleared'}).then(r=>({ok:true,r}),()=>({ok:false}));return true}",[rid,key])
   b.evaluate("([id,k])=>{window.write=store.localWrite(id,k,{state:'cleared'}).then(r=>({ok:true,r}),()=>({ok:false}));return true}",[rid,key])
   outcomes=[page.evaluate('window.write') for page in (a,b)]
   assert sum(x['ok'] for x in outcomes)==1,outcomes
   winner=a if outcomes[0]['ok'] else b
   loser=b if winner==a else a
   reject(loser,"([id,k])=>store.localWrite(id,k,{state:'position',atMs:9000,durationMs:18000})",[rid,key])
   # Remote record with an old sequence must not resurrect a persisted clear.
   old=dict(rec,writer=rid)
   after=winner.evaluate("([id,r])=>store.receive(id,r)",[rid,old])
   assert after['state']=='cleared' and after['seq']==2
   winner.evaluate("()=>store.lock()")
   reject(winner,"()=>store.status()",None)
   loser.evaluate("()=>store.lock()")
   a.close();b.close()
   a=ctx.new_page();setup(a)
   a.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   assert a.evaluate("([id,k])=>store.checkpoint(id,k)",[rid,key])['state']=='cleared'
   # WAN permission is explicit and receiver-controlled; prove possession of
   # the pinned sender key without ever exporting the receiver signing key.
   reject(a,"([id,k])=>ZacteRemotePolicy.challenge(store,id,k,'b'.repeat(64))",[rid,key])
   a.evaluate("([id,k])=>store.grantRemote(id,k,3600)",[rid,key])
   assert 'remoteGrants' not in a.evaluate('id=>store.snapshotForPairedTransport(id)',rid)
   a.evaluate("store.lock()");a.close();a=ctx.new_page();setup(a)
   a.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   grant=a.evaluate("([id,k])=>store.remoteGrant(id,k)",[rid,key])
   assert grant['peerId']==rid and grant['key']==key
   token=a.evaluate("async ([id,k])=>{window.admission=await ZacteRemotePolicy.challenge(store,id,k,'b'.repeat(64));return {token:admission.token,receiverProof:admission.receiverProof}}",[rid,key])
   proof=a.evaluate("async ([r,identity,k,x])=>{r=await ZacteConnectVault.pinPeer(r,identity.publicKey,identity.fingerprint);r=await ZacteConnectVault.bindMedia(r,identity.id,k,'e'.repeat(64));if(!await ZacteConnectVault.verifyRemoteChallenge(r,x.token,x.receiverProof))throw Error('receiver proof');return ZacteConnectVault.signRemote(r,x.token)}",[remote,identity,key,token])
   a.evaluate("async proof=>{window.session=await admission.admit(proof);await session.assertAllowed(admission.token)}",proof)
   reject(a,"proof=>admission.admit(proof)",proof)
   remote_record=dict(old,seq=3,state='position',atMs=8000,durationMs=18000)
   frame={'seq':1,'session':'b'*64,'record':remote_record}
   assert a.evaluate("frame=>session.receiveCheckpoint(frame)",frame)==remote_record
   # A separate tab must revoke against the just-committed revision.

   reject(a,"()=>session.assertAllowed({...admission.token,transport:'local'})",None)
   other=ctx.new_page();setup(other)
   other.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   other.evaluate("([id,k])=>store.revokeRemote(id,k)",[rid,key])
   reject(a,"()=>session.assertAllowed(admission.token)",None)
   assert other.evaluate("([id,k])=>store.checkpoint(id,k)",[rid,key])==remote_record
   reject(other,"([id,k])=>store.remoteGrant(id,k)",[rid,key])
   other.evaluate("store.lock()");other.close();a.evaluate("store.lock()");a.close()
   a=ctx.new_page();setup(a);a.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   # Revocation is persisted; delayed frames and future transport snapshots fail.
   a.evaluate("id=>store.revoke(id)",rid)
   a.close();a=ctx.new_page();setup(a)
   a.evaluate("async p=>{window.store=await ZacteConnectStore.unlock(p)}",password)
   assert a.evaluate('store.status()')['peers']==[]
   reject(a,"([id,r])=>store.receive(id,r)",[rid,old])
   reject(a,"id=>store.snapshotForPairedTransport(id)",rid)
   a.evaluate('store.lock()')
   ctx.close();browser.close()
   print('PASS '+engine.name+': sealed IndexedDB, reload, wrong passphrase, atomic concurrent write, durable clear and revocation',flush=True)
finally:
 server.shutdown()
