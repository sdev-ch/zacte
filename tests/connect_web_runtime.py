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
    page.route(url+'connect-test.html',lambda route:route.fulfill(status=200,content_type='text/html',body='<html><body>Connect test</body></html>'))
    page.goto(url+'connect-test.html')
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
   # Both directions, exact query, one pending request and receiver refusal.
   ident=b.evaluate("peer.sendMedia('https://example.test/reverse.mp4?x=1&y=2')")
   a.wait_for_function('events.length===3')
   assert a.evaluate('events[2].url')=='https://example.test/reverse.mp4?x=1&y=2'
   assert b.evaluate("()=>{try{peer.sendMedia('https://example.test/second.mp4');return false}catch{return true}}")
   a.evaluate('(id)=>peer.respond(id,false)',ident)
   b.wait_for_function("events[2]?.state==='declined'")
   a.evaluate('peer.close()');b.wait_for_function('state.closed',timeout=10000)
   # Actual Connect dialog and transport, isolated UI harness; playback is stubbed.
   x,y=browser.new_page(),browser.new_page()
   for page in [x,y]:
    page.route(url+'connect-ui-test.html',lambda route:route.fulfill(status=200,content_type='text/html',body='<html><body><button id="launch">Launch</button></body></html>'))
    page.goto(url+'connect-ui-test.html')
    page.add_script_tag(url=url+'connect-web.js')
    page.add_script_tag(content="""window.ZI18n={language:()=> 'en'};window.toast=()=>{};window.dialog={open:false};window.demoMode=false;window.playMediaAddress=u=>window.openedMedia=u;window.ensureDialog=id=>{let d=document.getElementById(id);if(!d){d=document.createElement('dialog');d.id=id;document.body.append(d)}return d}""")
    page.add_script_tag(url=url+'connect-web-ui.js')
    # A bare assignment evaluates to a function that Playwright may invoke.
    page.evaluate("() => { document.querySelector('#launch').onclick=openLocalConnect; }")
    assert page.locator('#localConnectDialog[open]').count()==0
    page.locator('#launch').click()
    assert page.locator('#localConnectDialog[open]').count()==1
    assert page.locator('#connectCreate').is_enabled()
    assert page.locator('#connectAccept').is_disabled()
    assert page.locator('#connectFinish').is_disabled()
    assert page.locator('#connectSend').is_disabled()
   y.locator('#connectExchange').fill('invalid invitation')
   y.locator('#connectAccept').click()
   y.wait_for_function("document.querySelector('#connectStatus').textContent.includes('unavailable')")
   assert y.locator('#connectCreate').is_enabled()
   assert y.locator('#connectAccept').is_enabled()
   x.locator('#connectCreate').click()
   x.wait_for_function("document.querySelector('#localConnectDialog').dataset.connectPhase==='offer'")
   y.locator('#connectExchange').fill(x.locator('#connectOutput').input_value())
   y.locator('#connectAccept').click()
   y.wait_for_function("document.querySelector('#localConnectDialog').dataset.connectPhase==='exchange'")
   x.locator('#connectExchange').fill(y.locator('#connectOutput').input_value())
   x.locator('#connectFinish').click()
   for page in [x,y]:page.wait_for_function("!document.querySelector('#connectVerify').disabled",timeout=25000)
   assert x.locator('#connectCode').inner_text()==y.locator('#connectCode').inner_text()
   x.locator('#connectVerify').click();y.locator('#connectVerify').click()
   for page in [x,y]:page.wait_for_function("!document.querySelector('#connectMediaAddress').disabled")
   x.locator('#connectMediaAddress').fill('https://example.test/ui.mp4?token=fixture')
   x.locator('#connectSend').click()
   y.locator('#connectDecline').click()
   x.wait_for_function("document.querySelector('#connectStatus').textContent==='Declined.'")
   x.locator('#connectMediaAddress').fill('https://example.test/ui.mp4?token=second')
   x.locator('#connectSend').click();y.locator('#connectPlay').click()
   x.wait_for_function("document.querySelector('#connectStatus').textContent.includes('playback not yet verified')")
   assert y.evaluate('window.openedMedia')=='https://example.test/ui.mp4?token=second'
   x.locator('#connectRestart').click()
   y.wait_for_function("document.querySelector('#localConnectDialog').dataset.connectPhase==='closed'")
   assert x.locator('#connectCreate').is_enabled()
   assert x.locator('#connectOutput').input_value()==''
   y.locator('#connectClose').click()
   assert y.locator('#launch').evaluate('(el)=>document.activeElement===el')
   x.locator('#connectClose').click();x.close();y.close()
   # Experimental session-only checkpoint transport. Explicit opaque media key
   # supplied independently to both peers, never a URL or provider identifier.
   key='a'*32
   def checkpoint_pair(left=True,right=True):
    pages=[browser.new_page(),browser.new_page()]
    for page,enabled in zip(pages,(left,right)):
     page.route(url+'checkpoint-test.html',lambda route:route.fulfill(status=200,content_type='text/html',body='<html><body>Checkpoint test</body></html>'))
     page.goto(url+'checkpoint-test.html')
     page.add_script_tag(url=url+'connect-checkpoint-register.js')
     page.add_script_tag(url=url+'connect-web.js')
     page.evaluate("""keys=>{window.events=[];window.peer=new ZacteLocalConnect.Peer({checkpointKeys:keys,onState:s=>window.state=s,onCheckpoint:r=>events.push(r)});peer.emit()}""",[key] if enabled else [])
    x,y=pages
    invitation=x.evaluate('peer.makeOffer()')
    answer=y.evaluate('(o)=>peer.acceptOffer(o)',invitation)
    x.evaluate('(o)=>peer.acceptAnswer(o)',answer)
    for page in pages:page.wait_for_function('state.connected && state.code',timeout=25000)
    assert x.evaluate('state.code')==y.evaluate('state.code')
    assert x.evaluate("(k)=>{try{peer.sendCheckpoint(k,{state:'position',atMs:6000,durationMs:18000});return false}catch{return true}}",key)
    x.evaluate('peer.confirm()');y.evaluate('peer.confirm()')
    for page in pages:page.wait_for_function('state.ready',timeout=8000)
    return x,y
   x,y=checkpoint_pair()
   assert x.evaluate('peer.checkpointReady()') and y.evaluate('peer.checkpointReady()')
   x.evaluate("(k)=>peer.sendCheckpoint(k,{state:'position',atMs:6000,durationMs:18000})",key)
   y.wait_for_function('events.length===1')
   assert y.evaluate('events[0].atMs')==6000
   assert set(y.evaluate('Object.keys(events[0])'))=={'v','key','writer','seq','state','atMs','durationMs'}
   y.evaluate("(k)=>peer.sendCheckpoint(k,{state:'position',atMs:3000,durationMs:18000})",key)
   x.wait_for_function('events.length===1')
   assert x.evaluate('events[0].atMs')==3000
   x.evaluate("(k)=>peer.sendCheckpoint(k,{state:'cleared'})",key)
   y.wait_for_function('events.length===2')
   assert y.evaluate('events[1].state')=='cleared'
   assert x.evaluate("(k)=>{try{peer.sendCheckpoint(k,{state:'cleared'});return false}catch{return true}}",'b'*32)
   # Reject an attempted replay of stale positions; no callback or resurrection.
   x.evaluate("""k=>peer.write({type:'checkpoint',id:'1'.repeat(32),record:{v:1,key:k,writer:peer.checkpointWriter,seq:1,state:'position',atMs:6000,durationMs:18000}})""",key)
   y.wait_for_function('peer.seen.has("1".repeat(32))')
   assert y.evaluate('events.length')==2 and y.evaluate('(k)=>peer.checkpointState(k).state',key)=='cleared'
   # A malicious peer cannot exhaust the logical counter or impersonate a writer.
   x.evaluate("""k=>peer.write({type:'checkpoint',id:'2'.repeat(32),record:{v:1,key:k,writer:peer.checkpointWriter,seq:2147483647,state:'cleared',atMs:0,durationMs:0}})""",key)
   y.wait_for_function('state.closed',timeout=10000)
   x.close();y.close()
   for flags in [(True,False),(False,True)]:
    x,y=checkpoint_pair(*flags)
    assert not x.evaluate('peer.checkpointReady()') and not y.evaluate('peer.checkpointReady()')
    assert x.evaluate("(k)=>{try{peer.sendCheckpoint(k,{state:'cleared'});return false}catch{return true}}",key)
    x.close();y.close()
   print('PASS: '+engine.name+' negotiated checkpoint transfer, clear, stale event, counter rejection and legacy fallback')
   # Persistent identity proof over fresh real WebRTC sessions.
   # Vaults are provisioned explicitly by the harness; no production pairing UI.
   def proof_page():
    page=browser.new_page()
    page.route(url+'proof-test.html',lambda route:route.fulfill(status=200,content_type='text/html',body='<html><body>Proof test</body></html>'))
    page.goto(url+'proof-test.html')
    for name in ('connect-checkpoint-register.js','connect-vault.js','connect-web.js'):page.add_script_tag(url=url+name)
    return page
   x,y=proof_page(),proof_page()
   a=x.evaluate('ZacteConnectVault.create()');b=y.evaluate('ZacteConnectVault.create()')
   def prepare(page,local,remote):
    return page.evaluate("""async ([a,b,k])=>{const V=ZacteConnectVault;a=await V.pinPeer(a,b.identity.publicKey,await V.fingerprint(b.identity.publicKey));a=await V.authorize(a,b.identity.id,k);a=await V.localWrite(a,b.identity.id,k,{state:'cleared'});return V.seal(a,'test only passphrase 2027')}""",[local,remote,key])
   ax=prepare(x,a,b);by=prepare(y,b,a)
   x.close();y.close()
   def restored(blob,remote):
    page=proof_page()
    page.evaluate("""async ([blob,id])=>{const vault=await ZacteConnectVault.open(blob,'test only passphrase 2027');window.events=[];window.peer=new ZacteLocalConnect.Peer({paired:{vault,peerId:id},onState:s=>window.state=s,onCheckpoint:r=>events.push(r)});peer.emit()}""",[blob,remote])
    return page
   def exchange(x,y):
    invitation=x.evaluate('peer.makeOffer()')
    answer=y.evaluate('(o)=>peer.acceptOffer(o)',invitation)
    x.evaluate('(o)=>peer.acceptAnswer(o)',answer)
    return invitation,answer
   x,y=restored(ax,b['identity']['id']),restored(by,a['identity']['id'])
   invitation,answer=exchange(x,y)
   for page in (x,y):page.wait_for_function('state.pairedAuthenticated && state.checkpointReady',timeout=25000)
   assert x.evaluate('state.code')==y.evaluate('state.code')
   assert x.evaluate("()=>{try{peer.confirm();return false}catch{return true}}")
   assert x.evaluate('(k)=>peer.checkpointState(k).state',key)=='cleared'
   x.evaluate("(k)=>peer.sendCheckpoint(k,{state:'position',atMs:7000,durationMs:18000})",key)
   y.wait_for_function('events.length===1')
   assert y.evaluate('events[0].seq')==2
   assert y.evaluate('events[0].writer')==a['identity']['id']
   old_hash=x.evaluate('peer.hash')
   # Capture a legitimate proof for the old transcript; it must fail in a fresh one.
   old_proof=x.evaluate("""async ([blob,id,hash])=>ZacteConnectVault.prove(await ZacteConnectVault.open(blob,'test only passphrase 2027'),id,hash,'offer')""",[ax,b['identity']['id'],old_hash])
   x.close();y.close()
   x,y=restored(ax,b['identity']['id']),restored(by,a['identity']['id'])
   x.evaluate("""proof=>{ZacteLocalConnect.Peer.prototype.tryVerify=function(){if(this.hash&&this.channel?.readyState==='open'&&!this.proofStarted){this.proofStarted=true;this.write({type:'paired-proof',proof});}}}""",old_proof)
   exchange(x,y)
   y.wait_for_function('state.closed',timeout=25000)
   assert not y.evaluate('state.pairedAuthenticated')
   x.close();y.close()
   # A removed paired capability must not silently revert to manual confirmation.
   import json
   x,y=restored(ax,b['identity']['id']),restored(by,a['identity']['id'])
   invitation=x.evaluate('peer.makeOffer()')
   answer=y.evaluate('(o)=>peer.acceptOffer(o)',invitation)
   stripped=json.loads(answer);stripped.pop('paired')
   assert x.evaluate("""async raw=>{try{await peer.acceptAnswer(raw);return false}catch{return true}}""",json.dumps(stripped))
   assert not x.evaluate('state.ready')
   x.close();y.close()
   print('PASS: '+engine.name+' restored identity, fresh mutual proof, prior checkpoint, replay rejection and downgrade rejection')
   browser.close()
   print('PASS: '+engine.name+' real WebRTC, mutual confirmation, exact URL, refusal, receipt and close')
finally:server.shutdown()
