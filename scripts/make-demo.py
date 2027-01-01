"""Original six-second colour animations for the isolated Zacte demo."""
import numpy as np, subprocess, pathlib
W,H=640,360
X,Y=np.meshgrid(np.linspace(0,1,W),np.linspace(0,1,H))
out=pathlib.Path(__file__).resolve().parents[1]/'web'/'demo';out.mkdir(exist_ok=True)
def mix(a,b,w):return np.asarray(a)*(1-w[...,None])+np.asarray(b)*w[...,None]
def layer(f,c,m):return np.where(m[...,None],np.asarray(c),f)
def sun(f,x,y,r,col):
 d=np.sqrt((X-x)**2+((Y-y)*H/W)**2)
 return layer(mix(f,col,np.exp(-(d/r)**2)*.5),col,d<r*.36)
def ridge(t,s,h,k):return h+k*(.58*np.sin(X*9+s+t*.16)+.24*np.sin(X*23+s*2)+.15*np.cos(X*47+s))
def frame(name,t):
 if name=='aurora':
  f=sun(mix([18,78,133],[248,188,119],np.clip(Y*1.4,0,1)),.72,.35,.09,[255,229,162])
  for s,h,c in [(1,.50,[78,113,143]),(3,.57,[35,89,113]),(5,.65,[17,67,76])]:f=layer(f,c,Y>ridge(t,s,h,.095))
  w=mix([33,155,158],[8,70,100],np.clip((Y-.68)*3.5,0,1))
  w=layer(w,[159,225,209],(np.sin(110*Y+6*np.sin(X*7+t*4)-t*13)>.95)&(Y>.72))
  f=np.where((Y>.69)[...,None],w,f)
  f=layer(f,[248,198,125],Y>.96+.018*np.sin(X*20+t*3))
  bx=.28+.09*t;by=.80+.006*np.sin(t*12)
  f=layer(f,[234,236,221],(X>bx)&(X<bx+.035)&(Y>by-.12)&(Y<by-(X-bx)*2.7))
  f=layer(f,[221,76,56],(X<bx)&(X>bx-.028)&(Y>by-.10)&(Y<by-(bx-X)*3.3))
  f=layer(f,[55,32,31],(abs(X-bx)<.043)&(abs(Y-by)<.008))
 elif name=='horizon':
  f=sun(mix([52,104,174],[246,184,155],np.clip(Y*1.4,0,1)),.25,.28,.08,[255,220,150])
  for s,h,c in [(2,.49,[130,141,179]),(5,.57,[79,111,146]),(9,.68,[42,96,110]),(4,.81,[23,76,64])]:
   r=ridge(t,s,h,.16);f=layer(f,c,Y>r)
   if s==5:f=layer(f,[234,244,247],(Y>r)&(Y<r+.035)&(r<.54))
  f=layer(f,[101,200,209],(np.abs(X-(.49+.10*np.sin(Y*16+t*.4)))<(.006+np.clip(Y-.72,0,1)*.23))&(Y>.73))
 elif name=='orbit':
  f=layer(mix([9,20,53],[37,18,66],Y),[218,232,255],np.sin(X*1271+Y*2433)*np.sin(X*3111-Y*1911)>.997)
  dx=(X-.51-.025*np.sin(t*3))*W/H;dy=Y-.48;r=np.sqrt(dx*dx+dy*dy)
  s=np.sin(dx*16+t*2)*np.cos(dy*19)+.35*np.sin(dx*34+dy*24)
  planet=mix([32,103,180],[96,174,95],np.clip((s+.1)*1.4,0,1))
  planet=planet*np.clip(.30+1.1*np.sqrt(np.clip(1-(r/.31)**2,0,1))-.65*dx,0,1)[...,None]
  f=np.where((r<.31)[...,None],planet,f)
  f=layer(f,[117,206,249],(r>.306)&(r<.317))
  f=layer(f,[188,181,199],np.sqrt(((X-(.15+.06*t))*W/H)**2+(Y-.21)**2)<.046)
 else:
  f=sun(mix([50,36,112],[248,147,93],Y),.72,.32,.12,[255,196,115])
  for j,c in enumerate(([76,65,126],[43,51,88],[24,35,61])):
   grid=X*(18+9*j)+.15*t*(j+1);idx=np.floor(grid);top=.42+j*.13+.12*np.sin(idx*2.4+j*3);body=(Y>top)&(np.mod(grid,1)<.80)
   f=layer(f,c,body)
   f=layer(f,[250,199,106],(np.mod(grid*4,1)<.28)&(np.mod(Y*29,1)<.25)&body&(np.sin(idx*12+np.floor(Y*29))>.1))
  f=layer(f,[34,61,94],Y>.86)
  f=layer(f,[245,180,105],(Y>.86)&(np.sin(190*X+Y*50+t*4)>.96))
 return np.clip(f,0,255).astype(np.uint8)
for name in ('aurora','horizon','orbit','city'):
 p=subprocess.Popen(['ffmpeg','-hide_banner','-loglevel','error','-y','-f','rawvideo','-pixel_format','rgb24','-video_size',f'{W}x{H}','-framerate','24','-i','-','-c:v','libvpx-vp9','-b:v','0','-crf','28','-deadline','good','-cpu-used','4','-pix_fmt','yuv420p',str(out/(name+'.webm'))],stdin=subprocess.PIPE)
 for i in range(144):p.stdin.write(frame(name,i/143).tobytes())
 p.stdin.close();assert p.wait()==0
