"""Generate the three original, physically modeled musical instrument samples.
No external recordings, copyrighted songs, or sample libraries. Requires numpy, ffmpeg.
Audio is a digitally modeled folk-pluck timbre, NOT a recording of an acoustic balalaika.
Original melodic arrangement is in MaslenitsaScore.java.
"""
import numpy as np, wave, subprocess, pathlib
from math import pi
import tempfile
OUT=pathlib.Path(__file__).resolve().parents[3]/'src/main/resources/assets/slavicmyths/sounds/maslenitsa'
SR=16000
def pluck(note,duration=.75,vel=1):
    n=int(SR*duration);t=np.arange(n)/SR;f=440*2**((note-69)/12);x=np.zeros(n)
    for detune,weight in [(0,1),(-.003,.43),(.002,.34)]:
        for h in range(1,min(26,int(SR*.46/f))+1):
            fh=h*f*(1+detune)*np.sqrt(1+.000055*h*h)
            if fh>=SR*.47:break
            gain=np.sin(pi*h*.19)/h**.95
            x+=weight*gain*np.sin(2*pi*fh*t+0.12*h)*np.exp(-t*(4.4+.55*h**1.05))
    x*=np.minimum(1,t/.004)*np.minimum(1,(duration-t)/.025)
    return .28*vel*x/max(1,np.max(np.abs(x)))
def drum(duration=.28):
    t=np.arange(int(SR*duration))/SR
    y=sum(a*np.sin(2*pi*f*t)*np.exp(-d*t) for a,f,d in [(1,105,19),(.5,171,31),(.28,260,40),(.18,411,65),(.12,680,80)])
    return .21*y*np.minimum(1,t/.004)
def write(name,y):
    OUT.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory() as d:
        p=pathlib.Path(d)/(name+'.wav');y=np.asarray(y);y=y/max(1,np.max(abs(y))/.92)
        with wave.open(str(p),'wb') as w:w.setparams((1,2,SR,0,'NONE','not compressed'));w.writeframes((y*32767).astype('<i2').tobytes())
        # Match the two-stage conversion used for the committed samples (OGG serial varies).
        subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(p),'-ar','12000','-c:a','libvorbis','-q:a','-1',str(OUT/(name+'.ogg'))],check=True)
write('string',pluck(64,.63));write('bass',pluck(48,.78));write('drum',drum(.30))
