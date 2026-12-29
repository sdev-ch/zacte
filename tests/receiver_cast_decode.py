"""Real Java TCP client -> desktop companion -> production Player renderer.
Controlled original media are delivered by Playwright route; no external provider.
The native Windows shell and physical devices are not exercised here.
"""
import json, pathlib, queue, subprocess, sys, threading, time
from urllib.parse import urlparse
from playwright.sync_api import sync_playwright
root=pathlib.Path(__file__).resolve().parents[1]
mode=sys.argv[2] if len(sys.argv)>2 else "webm"
paths={"webm":"/demo/aurora.webm","hls":"/fixture/hls/list.m3u8","dash":"/fixture/dash/list.mpd","mp4":"/fixture/video.mp4","audio":"/fixture/radio.mp3","hls-opaque":"/fixture/hls/live","dash-opaque":"/fixture/dash/live","audio-opaque":"/fixture/radio","mp4-temporary":"/fixture/video.mp4"}
target="https://receiver.test"+paths[mode]+("?token=fixture&expires=123" if mode=="mp4-temporary" else "")
requests=[]
temporary_requests=[]
evidence=root/"receiver-evidence"
evidence.mkdir(exist_ok=True)
proc=subprocess.Popen(["node",str(root/"tests/receiver-cast-bridge.cjs"),sys.argv[1],target],stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True,bufsize=1)
events=queue.Queue()
def read():
    for line in proc.stdout:
        events.put(json.loads(line))
threading.Thread(target=read,daemon=True).start()
def send(m):
    proc.stdin.write(json.dumps(m)+"\n");proc.stdin.flush()
try:
    assert events.get(timeout=10)["kind"]=="ready"
    with sync_playwright() as p:
        browser=p.chromium.launch(headless=True,args=["--autoplay-policy=no-user-gesture-required"])
        page=browser.new_page(viewport={"width":1280,"height":800},locale="en-US")
        errors=[];page.on("pageerror",lambda e:errors.append(str(e)))
        def route(r):
            u=urlparse(r.request.url)
            aliases={"/fixture/hls/live":"fixture/hls/list.m3u8","/fixture/dash/live":"fixture/dash/list.mpd","/fixture/radio":"fixture/radio.mp3"}
            f=(root/"web"/aliases.get(u.path,u.path.lstrip("/") or "index.html")).resolve()
            if not f.is_relative_to(root/"web"):
                r.abort();return
            if u.hostname!="receiver.test" or not f.is_file():
                r.abort();return
            types={".html":"text/html",".css":"text/css",".js":"application/javascript",".svg":"image/svg+xml",".webm":"video/webm",".mp4":"video/mp4",".mp3":"audio/mpeg",".m3u8":"application/vnd.apple.mpegurl",".mpd":"application/dash+xml",".ts":"video/mp2t",".m4s":"video/iso.segment"}
            if mode=="mp4-temporary" and u.path==paths[mode]:
                if u.query!="token=fixture&expires=123":
                    r.fulfill(status=403,body="Fixture access denied");return
                temporary_requests.append(True)
            requests.append(u.path)
            content_type="application/octet-stream" if u.path in ("/fixture/hls/live","/fixture/dash/live") else types.get(f.suffix,"application/octet-stream")
            r.fulfill(path=str(f),content_type=content_type)
        page.route("**/*",route)
        page.expose_function("testReceipt",lambda id,state:send({"kind":"receipt","id":id,"state":state}))
        page.add_init_script("""window.ZapnoriaDesktop={onCast(fn){window.testCast=fn},castProgress(id,state){window.testReceipt(id,state).catch(()=>{})}};""")
        page.goto("https://receiver.test/",wait_until="domcontentloaded")
        page.wait_for_function("typeof window.testCast==='function'")
        send({"kind":"start"})
        decoded=False;receipts=[];result=None;deadline=time.monotonic()+30;sent_at=time.monotonic();receipt_times={}
        while time.monotonic()<deadline and result is None:
            try:m=events.get_nowait()
            except queue.Empty:page.wait_for_timeout(100);continue
            if m["kind"]=="cast":
                page.evaluate("m=>window.testCast(m.url,m.id)",m)
                page.locator("#castConfirmDialog").get_by_role("button",name="Play",exact=True).click()
                page.wait_for_function("""audio=>{const v=document.querySelector('#video');return v.readyState>=2&&v.currentTime>.35&&!v.paused&&!v.error&&(audio?v.videoWidth===0&&v.webkitAudioDecodedByteCount>0:v.videoWidth>0)}""",arg=mode.startswith("audio"),timeout=12000)
                decoded=True
                print("PASS: production Player decoded actual reference video and advanced")
            elif m["kind"]=="receipt":
                receipts.append(m["state"]);receipt_times.setdefault(m["state"],round((time.monotonic()-sent_at)*1000))
            elif m["kind"]=="result":result=m
            elif m["kind"]=="failure":raise AssertionError(m)
        assert decoded and result and result["code"]==0,result
        assert "loading" in receipts and "playing" in receipts,receipts
        if mode.startswith("audio"):
            assert "frame" not in receipts,receipts
            assert receipts.index("loading")<receipts.index("playing"),receipts
        else:
            assert "frame" in receipts,receipts
            assert receipts.index("loading")<receipts.index("frame")<receipts.index("playing"),receipts
        assert "FINAL playing" in result["output"],result
        print("RECEIPT_TIMING_MS "+mode+" "+json.dumps(receipt_times,sort_keys=True))
        assert not errors,errors
        assert paths[mode] in requests,requests
        if mode=="mp4-temporary":assert temporary_requests,"Receiver must retain the exact temporary URL query"
        if mode.endswith("-opaque"):assert requests.count(paths[mode])>=2,requests
        if mode.startswith("hls"):assert any(x.endswith(".ts") and x.startswith("/fixture/hls/") for x in requests),requests
        if mode.startswith("dash"):assert any(x.endswith(".m4s") and x.startswith("/fixture/dash/") for x in requests),requests
        print("PASS: "+mode+" receiver requested the source and decoded playback; resource requests="+str(len(requests)))
        print(result["output"]);print("PASS: authenticated Java to desktop receiver, explicit receiver consent, actual decoded frame and sustained playback receipt")
        page.screenshot(path=str(evidence/(mode+".png")))
        (evidence/(mode+".json")).write_text(json.dumps({"format":mode,"receipts":receipts,"timings_ms":receipt_times,"requests":requests,"final":"playing"},indent=2))
        browser.close()
finally:
    if proc.poll() is None:
        proc.terminate()
        try:proc.wait(timeout=5)
        except subprocess.TimeoutExpired:proc.kill();proc.wait()
