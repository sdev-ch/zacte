"""Three real isolated browser stores; no production network or source import."""
from pathlib import Path
from playwright.sync_api import sync_playwright
from http.server import SimpleHTTPRequestHandler,ThreadingHTTPServer
from functools import partial
from threading import Thread
root=Path(__file__).resolve().parents[1]
server=ThreadingHTTPServer(('127.0.0.1',0),partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
url=f'http://127.0.0.1:{server.server_port}/'
password='fixture only library password'
group='a'*32
list_id='1'*32
media='2'*32
def setup(p):
 p.route(url+'library-fixture.html',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body></body></html>'))
 p.goto(url+'library-fixture.html')
 for name in ('web/connect-checkpoint-register.js','web/connect-vault.js','web/connect-store.js','lab/connect-library-replica.js','lab/connect-library-store.js'):
  p.add_script_tag(url=url+name)
def reject(p,fn,arg=None):
 assert p.evaluate("async arg=>{try{await ("+fn+")(arg);return false}catch{return true}}",arg)
def change(kind,item,label='',media='',deleted=False):
 return dict(kind=kind,item=item,media=media,deleted=deleted,label=label)
try:
 with sync_playwright() as pw:
  for engine in (pw.chromium,pw.firefox):
   browser=engine.launch(headless=True)
   contexts=[browser.new_context() for _ in range(3)]
   pages=[c.new_page() for c in contexts]
   for p in pages:
    setup(p);p.evaluate("async pass=>{window.connect=await ZacteConnectStore.create(pass)}",password)
   identities=[p.evaluate('connect.publicIdentity()') for p in pages]
   ids=[i['id'] for i in identities]
   for p,own in zip(pages,identities):
    for other in identities:
     if other!=own:p.evaluate("x=>connect.pinPeer(x.publicKey,x.fingerprint)",other)
    p.evaluate("async ([g,ids,pass])=>{window.library=await ZacteLibraryStoreLab.create(connect,g,ids,pass)}",[group,ids,password])
   a,b,c=pages
   a.evaluate('x=>library.write(x)',change('list',list_id,'Cinema private label'))
   base=a.evaluate('library.snapshot()')
   for p in (b,c):p.evaluate('x=>library.merge(x)',base)
   b.evaluate('x=>library.write(x)',change('favorite',media))
   c.evaluate('x=>library.write(x)',change('member',list_id,media=media))
   snapshots=[p.evaluate('library.snapshot()') for p in pages]
   for p in pages:
    for snap in snapshots:p.evaluate('x=>library.merge(x)',snap)
   expected={'lists':[{'id':list_id,'label':'Cinema private label'}],'favorites':[media],'members':[{'list':list_id,'media':media}]}
   for p in pages:assert p.evaluate('library.view()')==expected
   raw=a.evaluate("""()=>new Promise((ok,bad)=>{const r=indexedDB.open('zacte-library-lab-v1',1);r.onsuccess=()=>{const db=r.result,t=db.transaction('groups'),q=t.objectStore('groups').get('a'.repeat(32));t.oncomplete=()=>{db.close();ok(JSON.stringify(q.result))};t.onerror=bad;};r.onerror=bad;})""")
   assert 'Cinema private label' not in raw and 'ciphertext' in raw
   a.evaluate('library.lock()')
   reject(a,"g=>ZacteLibraryStoreLab.unlock(connect,g,'incorrect passphrase')",group)
   a.evaluate("async ([g,p])=>{window.library=await ZacteLibraryStoreLab.unlock(connect,g,p);window.stale=await ZacteLibraryStoreLab.unlock(connect,g,p)}",[group,password])
   assert a.evaluate('library.view()')==expected
   a.evaluate('x=>library.write(x)',change('list',list_id,'Renamed'))
   reject(a,'x=>stale.write(x)',change('list',list_id,'Stale overwrite'))
   altered=a.evaluate('library.snapshot()');altered[0]['record']['seq']+=1
   reject(a,'x=>library.merge(x)',altered)
   assert a.evaluate('library.view()')['lists'][0]['label']=='Renamed'
   a.evaluate('id=>connect.revoke(id)',ids[1])
   reject(a,'()=>library.view()')
   reject(a,'x=>library.write(x)',change('favorite',media,deleted=True))
   a.evaluate('stale.lock()')
   for p in pages:p.evaluate('async()=>{await library.lock();await connect.lock()}')
   for ctx in contexts:ctx.close()
   browser.close()
   print('PASS '+engine.name+': three encrypted library stores, pinned identity signatures, CAS, reopen, wrong password, tamper and revocation',flush=True)
finally:server.shutdown()
