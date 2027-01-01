"""Original procedural instrumental music and short interface cues for Zacte.
These generated compositions and recordings are offered under CC0 1.0 to the
extent rights exist. No external recordings, samples or existing melodies.
"""
import math, wave, array, sys
RATE=48000
TAU=math.tau
def hz(note):return 440*2**((note-69)/12)
def write_pcm(path,samples,channels):
    data=array.array('h',samples)
    if sys.byteorder!='little':data.byteswap()
    with wave.open(str(path),'wb') as w:
        w.setnchannels(channels);w.setsampwidth(2);w.setframerate(RATE);w.writeframes(data.tobytes())
def write_score(path,name,duration):
    # Slow original ambient voicings and plucked keys; distinct timbres and
    # tempo for coast, alpine, orbit and city footage.
    style=next((x for x in ('coast','alpine','city') if name.startswith(x)),name)
    configs={
      'coast':(0.64,[(48,55,62,67),(45,52,60,64),(41,48,55,60),(43,50,57,62)],.23),
      'aurora':(0.64,[(48,55,62,67),(45,52,60,64),(41,48,55,60),(43,50,57,62)],.23),
      'alpine':(.74,[(50,57,64,69),(47,54,62,66),(43,50,57,62),(45,52,59,64)],.18),
      'horizon':(.74,[(50,57,64,69),(47,54,62,66),(43,50,57,62),(45,52,59,64)],.18),
      'orbit':(.86,[(45,52,59,64),(41,48,55,60),(48,55,62,67),(43,50,58,62)],.13),
      'city':(.46,[(48,55,58,62),(46,53,57,60),(43,50,55,58),(45,52,57,60)],.32)}
    beat,chords,brightness=configs.get(style,configs['orbit'])
    frames=int(RATE*duration);left=array.array('f',[0])*frames;right=array.array('f',[0])*frames
    def voice(note,start,length,amp,pan,pluck):
        f=hz(note);n0=int(start*RATE);n=min(int(length*RATE),frames-n0)
        if n<=0:return
        l=math.sqrt((1-pan)/2);r=math.sqrt((1+pan)/2)
        for j in range(n):
            t=j/RATE
            env=min(1,t/.025,max(0,(n-j)/(RATE*.15)))*math.exp(-t*(3.6 if pluck else .48))
            x=amp*env*(math.sin(TAU*f*t)+brightness*.36*math.sin(TAU*2*f*t)+brightness*.12*math.sin(TAU*3*f*t))
            left[n0+j]+=x*l;right[n0+j]+=x*r
    bars=math.ceil(duration/(4*beat))
    for bar in range(bars):
        chord=chords[bar%len(chords)];base=bar*4*beat
        for j,note in enumerate(chord[:3]):voice(note,base,4*beat+.3,.042,(-.4,0,.4)[j],False)
        for k,j in enumerate((2,0,3,1,2,3,1,2)):
            voice(chord[j]+12,base+k*beat/2,beat*.93,.054,(-.38,.24,.06,-.17)[k%4],True)
        voice(chord[0]-12,base,beat*2,.038,0,False)
    def samples():
        for i in range(frames):
            # Smooth fades and moderate volume; protect against clipping.
            gain=min(1,i/(RATE*.22),(frames-i)/(RATE*.48))
            for v in (left[i],right[i]):
                yield int(max(-.8,min(.8,v*gain))*32767)
    write_pcm(path,samples(),2)
CUES={'open':[(587.33,0,.10),(783.99,.055,.13)],
      'close':[(659.25,0,.095),(440,.05,.14)],
      'transition':[(523.25,0,.065),(659.25,.035,.075)]}
def write_cues(directory):
    directory.mkdir(parents=True,exist_ok=True)
    for name,notes in CUES.items():
        n=int(RATE*(max(s+d for f,s,d in notes)+.012))
        def samples():
            for i in range(n):
                t=i/RATE;value=0
                for f,s,d in notes:
                    x=t-s
                    if 0<=x<d:
                        gain=min(1,x/.009)*max(0,1-x/d)**2
                        value+=.10*gain*math.sin(TAU*f*x)
                yield int(value*32767)
        write_pcm(directory/(name+'.wav'),samples(),1)
