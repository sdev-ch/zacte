"""Generate two original silent, finite, strictly neutral optical studies. Requires numpy/FFmpeg."""
import numpy as np, subprocess, pathlib
W,H=640,360
x,y=np.meshgrid(np.linspace(-1.78,1.78,W),np.linspace(-1,1,H))
out=pathlib.Path(__file__).resolve().parents[1]/'web'/'demo';out.mkdir(exist_ok=True)
for name in ('aurora','horizon'):
 p=subprocess.Popen(['ffmpeg','-hide_banner','-loglevel','error','-y','-f','rawvideo','-pixel_format','gray','-video_size',f'{W}x{H}','-framerate','24','-i','-','-c:v','libvpx-vp9','-b:v','0','-crf','30','-deadline','good','-cpu-used','4','-pix_fmt','yuv420p',str(out/(name+'.webm'))],stdin=subprocess.PIPE)
 for i in range(144):
  t=i/143
  a=(t-.5)*.8
  u=x*np.cos(a)+y*np.sin(a);v=-x*np.sin(a)+y*np.cos(a)
  if name=='aurora':
   r=np.sqrt((u-.08*np.sin(t*np.pi))**2+v*v)
   angle=np.arctan2(v,u)
   rim=np.exp(-((r-.56)/.022)**2)*(.28+.72*(.5+.5*np.cos(angle-3*t))**2)
   glow=np.exp(-((r-.56)/.105)**2)*.08
   value=.018+.75*rim+glow
  else:
   b=np.sqrt((u*.73)**2+((v+.1*np.sin(t*np.pi))*1.6)**2)
   line=np.exp(-((b-.57)/.018)**2)*(.35+.65*(.5+.5*np.sin(u*2+3*t))**2)
   edge=np.exp(-((v-.14*u-.12*np.sin(t*np.pi))/.024)**2)*np.exp(-(u/.82)**4)*.37
   value=.018+.62*line+edge
  p.stdin.write(np.clip(value*255,0,255).astype(np.uint8).tobytes())
 p.stdin.close();assert p.wait()==0
