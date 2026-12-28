"""Isolated Chromium lab: synthetic independent media, aggregate response evidence only."""
import http.server
import json
import os
import shutil
import subprocess
import tempfile
import threading
from pathlib import Path
from playwright.sync_api import sync_playwright

class Audit:
    def __init__(self):
        self.counts = dict(requests=0, redirects=0, media_responses=0, range_responses=0,
                           http_errors=0, network_failures=0, received_bytes=0)
    def bind(self, session):
        def request(event):
            self.counts['requests'] += 1
            self.counts['redirects'] += int('redirectResponse' in event)
        def response(event):
            response = event['response']
            mime = response.get('mimeType', '').lower().split(';')[0]
            status = response.get('status', 0)
            self.counts['http_errors'] += int(status >= 400)
            if 200 <= status < 300 and (mime.startswith(('video/', 'audio/')) or mime in ('application/dash+xml','application/vnd.apple.mpegurl','application/x-mpegurl')):
                self.counts['media_responses'] += 1
                self.counts['range_responses'] += int(status == 206)
        session.on('Network.requestWillBeSent', request)
        session.on('Network.responseReceived', response)
        session.on('Network.loadingFailed', lambda _: self.inc('network_failures', 1))
        session.on('Network.dataReceived', lambda e: self.inc('received_bytes', max(0, int(e.get('encodedDataLength', 0)))))
        session.send('Network.enable')
    def inc(self, key, value):
        self.counts[key] += value

class Fixture(http.server.BaseHTTPRequestHandler):
    def log_message(self, *_): pass
    def do_GET(self):
        if self.path == '/':
            self.reply(200, 'text/html', b'<button onclick="go()">Play</button><iframe id="child" src="/frame"></iframe><script>function go(){document.querySelector("iframe").contentWindow.postMessage("play",location.origin)}</script>')
        elif self.path == '/frame':
            self.reply(200, 'text/html', b'<video muted playsinline></video><script>addEventListener("message",e=>{if(e.origin!==location.origin)return;let v=document.querySelector("video");v.src="/redirect";v.play();fetch("/bad").catch(()=>{})})</script>')
        elif self.path == '/redirect':
            self.send_response(302); self.send_header('Location', '/opaque'); self.send_header('Content-Length','0'); self.end_headers()
        elif self.path == '/opaque':
            data = self.server.media
            start, end = 0, len(data)-1
            value = self.headers.get('Range', '')
            if value.startswith('bytes='):
                try:
                    a,b = value[6:].split('-',1); start=int(a); end=min(end,int(b)) if b else end
                    if not 0<=start<=end<len(data): raise ValueError()
                except ValueError:
                    self.reply(416,'text/plain',b''); return
                self.reply(206, 'video/webm', data[start:end+1], {'Content-Range':f'bytes {start}-{end}/{len(data)}','Accept-Ranges':'bytes'})
            else: self.reply(200,'video/webm',data,{'Accept-Ranges':'bytes'})
        else: self.reply(404,'text/plain',b'missing')
    def reply(self, status, mime, data, extra=None):
        self.send_response(status); self.send_header('Content-Type',mime); self.send_header('Content-Length',str(len(data)))
        for k,v in (extra or {}).items(): self.send_header(k,v)
        self.end_headers()
        try: self.wfile.write(data)
        except (BrokenPipeError, ConnectionResetError): pass

def main():
    with tempfile.TemporaryDirectory() as tmp:
        video=Path(tmp)/'fixture.webm'
        subprocess.run(['ffmpeg','-nostdin','-hide_banner','-loglevel','error','-y','-f','lavfi','-i','testsrc2=size=320x180:rate=25','-t','6','-c:v','libvpx','-deadline','realtime','-cpu-used','4','-pix_fmt','yuv420p',str(video)],check=True)
        server=http.server.ThreadingHTTPServer(('127.0.0.1',0),Fixture); server.media=video.read_bytes()
        thread=threading.Thread(target=server.serve_forever,daemon=True);thread.start()
        try:
            with sync_playwright() as p:
                binary=os.environ.get('CHROMIUM_BINARY')
                browser=p.chromium.launch(executable_path=binary,headless=True,chromium_sandbox=True)
                context=browser.new_context(); page=context.new_page(); audit=Audit(); session=context.new_cdp_session(page); audit.bind(session)
                page.goto(f'http://127.0.0.1:{server.server_port}/'); page.get_by_role('button',name='Play').click()
                frame=page.frame_locator('#child')
                frame.locator('video').evaluate("""(v) => new Promise((resolve,reject)=>{let end=Date.now()+12000;let timer=setInterval(()=>{if(v.videoWidth>0&&v.currentTime>1){clearInterval(timer);resolve(true)}else if(Date.now()>end||v.error){clearInterval(timer);reject(Error(JSON.stringify({reason:"decode failed",code:v.error?.code||0,message:v.error?.message||"",ready:v.readyState,position:v.currentTime,webm:v.canPlayType('video/webm; codecs=vp8'),mp4:v.canPlayType('video/mp4; codecs=avc1.42E01E')}))) }},100)})""")
                page.wait_for_timeout(300)
                result={'chromium':browser.version,'fixture':'WebM VP8','decoded':True,'mp4_support_hint':frame.locator('video').evaluate("v=>v.canPlayType('video/mp4; codecs=avc1.42E01E')"),**audit.counts}
                assert result['media_responses']>0 and result['redirects']>0 and result['http_errors']>0 and result['received_bytes']>0, result
                print(json.dumps(result,indent=2));browser.close()
        finally: server.shutdown();server.server_close();thread.join(timeout=3)

if __name__=='__main__':main()
