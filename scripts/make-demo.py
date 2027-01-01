"""Build finite photographic demo assets from explicitly licensed, attributed Commons sources.
No downloader runs on end-user devices. Fail closed rather than publish placeholder art.
Requires Python 3 and FFmpeg. Download originals from Commons, create short silent clips
and JPEG covers. See web/demo/credits.html and media-sources.json for licenses.
"""
import hashlib,json,pathlib,subprocess,tempfile,time,urllib.request,urllib.parse
from concurrent.futures import ThreadPoolExecutor
root=pathlib.Path(__file__).resolve().parents[1]
out=root/'web'/'demo'
art=out/'art';art.mkdir(parents=True,exist_ok=True)
manifest=json.loads((out/'media-sources.json').read_text(encoding='utf-8'))
ua='ZacteDemo/0.1.5 (https://github.com/sdev-ch/zacte; licensed media build)'
def fetch(item,cache):
 name=item['file'].replace(' ','_');h=hashlib.md5(name.encode()).hexdigest()
 dst=cache/(h+pathlib.Path(name).suffix)
 url='https://upload.wikimedia.org/wikipedia/commons/'+h[0]+'/'+h[:2]+'/'+urllib.parse.quote(name)
 for attempt in range(3):
  try:
   with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':ua}),timeout=75) as r, dst.open('wb') as f:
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
   time.sleep(3*(attempt+1))
def ff(*args):
 subprocess.run(['ffmpeg','-nostdin','-hide_banner','-loglevel','error','-y',*map(str,args)],check=True)
scale='scale=640:360:force_original_aspect_ratio=increase,crop=640:360,setsar=1'
def cover(src,idx,at=0):
 ff('-ss',at,'-i',src,'-vf',scale,'-frames:v','1','-q:v','3',art/('showcase'+str(idx)+'.jpg'))
def video(item,idx,cache):
 src=fetch(item,cache);dst=out/(item['output']+'.webm')
 ff('-ss',item['start'],'-i',src,'-t','6','-an','-vf',scale+',fps=24','-c:v','libvpx-vp9','-b:v','0','-crf','30','-deadline','good','-cpu-used','4','-pix_fmt','yuv420p',dst)
 cover(dst,idx,2)
 if idx in (2,3):cover(dst,idx+13,4)
 return dst
def photo(item,cache):
 src=fetch(item,cache);cover(src,int(item['id'].removeprefix('showcase')),item.get('start',0))
with tempfile.TemporaryDirectory(prefix='zacte-demo-') as tmp:
 cache=pathlib.Path(tmp)
 with ThreadPoolExecutor(max_workers=3) as pool:
  jobs=[pool.submit(video,item,i,cache) for i,item in enumerate(manifest['video'])]+[pool.submit(photo,item,cache) for item in manifest['covers']]
  for j in jobs:j.result()
for i in range(17):
 f=art/('showcase'+str(i)+'.jpg')
 assert f.stat().st_size>2048 and f.read_bytes()[:2]==b'\xff\xd8',f
for name in ('aurora','horizon','orbit','city'):
 assert (out/(name+'.webm')).stat().st_size>4096
print('PASS: 17 photographic covers and four finite licensed footage clips')
