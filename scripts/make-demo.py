"""Prepare an attributed, photographic media pack. No placeholder fallback.
Generate once for shared native builds; independent Web validation uses the same manifest.
Respect Commons throttling; do not retry a 429 aggressively.
"""
import hashlib,json,pathlib,subprocess,tempfile,time,urllib.request,urllib.parse,urllib.error,sys,math,wave,array,shutil
from demo_sound import write_score,write_cues
root=pathlib.Path(__file__).resolve().parents[1]
out=root/'web'/'demo';art=out/'art';art.mkdir(parents=True,exist_ok=True)
manifest=json.loads((out/'media-sources.json').read_text(encoding='utf-8'))
ua='ZacteDemo/0.1.5 (https://github.com/sdev-ch/zacte; licensed media build)'
def fetch(item,cache):
 name=item['file'].replace(' ','_');h=hashlib.md5(name.encode()).hexdigest()
 dst=cache/(h+pathlib.Path(name).suffix)
 if dst.exists():return dst
 url='https://upload.wikimedia.org/wikipedia/commons/'+h[0]+'/'+h[:2]+'/'+urllib.parse.quote(name)
 for attempt in range(3):
  time.sleep(2)
  try:
   with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':ua}),timeout=90) as r, dst.open('wb') as f:
    size=0
    while True:
     chunk=r.read(1024*1024)
     if not chunk:break
     size+=len(chunk)
     if size>160*1024*1024:raise ValueError('source exceeds size limit')
     f.write(chunk)
   if dst.stat().st_size<1024:raise ValueError('source too small')
   return dst
  except Exception as e:
   print('Source retrieval failed:',item['file'],attempt+1,e,flush=True)
   dst.unlink(missing_ok=True)
   if attempt==2:raise
   if isinstance(e,urllib.error.HTTPError) and e.code==429:
    retry=e.headers.get('Retry-After','')
    delay=int(retry) if retry.isdigit() else 65
    if delay>180:raise RuntimeError('Remote server requests longer cooldown; stop build') from e
    time.sleep(max(65,delay))
   else:time.sleep(5*(attempt+1))
def ff(*args):
 subprocess.run(['ffmpeg','-nostdin','-hide_banner','-loglevel','error','-y',*map(str,args)],check=True)
scale='scale=640:360:force_original_aspect_ratio=increase,crop=640:360,setsar=1'
def cover(src,idx,at=None):
 dst=art/('showcase'+str(idx)+'.jpg')
 dst.unlink(missing_ok=True)
 ff(*(['-ss',at] if at is not None else []),'-i',src,'-vf',scale,'-frames:v','1','-update','1','-q:v','3',dst)
 if not dst.is_file() or dst.stat().st_size<2048:raise RuntimeError('No decoded cover: '+str(src))
def clip(src,name,start,duration):
 dst=out/(name+'.webm')
 with tempfile.TemporaryDirectory(prefix='zacte-score-') as temp:
  audio=pathlib.Path(temp)/'score.wav';write_score(audio,name,duration)
  ff('-ss',start,'-i',src,'-i',audio,'-map','0:v:0','-map','1:a:0','-t',duration,'-shortest','-vf',scale+',fps=24','-c:v','libvpx-vp9','-b:v','0','-crf','30','-deadline','good','-cpu-used','4','-pix_fmt','yuv420p','-c:a','libopus','-b:a','80k',dst)
  proof=subprocess.check_output(['ffprobe','-v','error','-select_streams','a:0','-show_entries','stream=codec_name,channels','-of','json',str(dst)],text=True)
  streams=json.loads(proof)['streams'];assert streams and streams[0]['codec_name']=='opus' and streams[0]['channels']==2,dst
  # Decode the actual compressed soundtrack, not just its stream metadata.
  pcm=subprocess.check_output(['ffmpeg','-v','error','-i',str(dst),'-map','0:a:0','-f','s16le','-ac','1','-ar','16000','-']);samples=array.array('h');samples.frombytes(pcm)
  assert len(samples)>16000 and max(abs(v) for v in samples)>400,dst
  print('PASS: decoded stereo audio',name,flush=True)
 return dst
def verify():
 for i in range(17):
  f=art/('showcase'+str(i)+'.jpg')
  assert f.stat().st_size>2048 and f.read_bytes()[:2]==b'\xff\xd8',f
 for name in ['aurora','horizon','orbit','city']+[d['output'] for d in manifest['documentaries']]:
  f=out/(name+'.webm');assert f.stat().st_size>4096 and f.read_bytes()[:4]==bytes.fromhex('1a45dfa3'),f
if '--verify' not in sys.argv:
 write_cues(out/'sounds')
 with tempfile.TemporaryDirectory(prefix='zacte-demo-') as tmp:
  cache=pathlib.Path(tmp)
  for i,item in enumerate(manifest['video']):
   src=fetch(item,cache);dst=clip(src,item['output'],item['start'],6)
   cover(dst,i,2)
   if i in (2,3):cover(dst,i+13,4)
   for d in manifest['documentaries']:
    if d['source']==i:cover(clip(src,d['output'],d['start'],18),d['id'],8)
  for item in manifest['covers']:
   cover(fetch(item,cache),int(item['id'].removeprefix('showcase')),item.get('start'))
if '--verify' not in sys.argv:
 for name,source in [('coast-radio','aurora'),('alpine-radio','horizon')]:
  with tempfile.TemporaryDirectory(prefix='zacte-radio-') as temp:
   wav=pathlib.Path(temp)/'radio.wav';write_score(wav,source,18)
   ff('-i',wav,'-c:a','libopus','-b:a','80k',out/(name+'.ogg'))
verify()
for name in ('coast-radio','alpine-radio'):
 f=out/(name+'.ogg');assert f.stat().st_size>4096 and f.read_bytes()[:4]==b'OggS',f
for name in ('open','close','transition'):
 with wave.open(str(out/'sounds'/(name+'.wav')),'rb') as w:
  assert w.getframerate()==48000 and w.getnchannels()==1 and w.getnframes()>1000
print('PASS: 17 photographic covers, seven audiovisual clips and three interface cues')
