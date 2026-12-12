"""Original procedural score and abstract voice-like sound design. No recordings, external samples, or note blocks."""
import sys
import threading
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import numpy as np
import soundfile as sf
from PIL import Image, ImageDraw

SR=24000
ROOT=Path(sys.argv[1])/"assets/slavicmyths"
OUT=ROOT/"sounds/academy_dream"
OUT.mkdir(parents=True,exist_ok=True)
rng=np.random.default_rng(593)
tau=2*np.pi
def hz(m): return 440*2**((m-69)/12)
def time(sec): return np.arange(round(sec*SR))/SR
def envelope(t,attack,release):
    return np.sin(np.minimum(1,t/attack)*np.pi/2)**2*np.sin(np.minimum(1,(len(t)/SR-t)/release)*np.pi/2)**2
def voice(note,sec,vowel=0,vibrato=.008):
    t=time(sec);f=hz(note);phase=tau*f*t + f*vibrato/5*(1-np.cos(tau*5*t))
    formants=[(380,960,2500),(550,1350,2600),(300,2300,3100)][vowel%3]
    y=np.zeros_like(t)
    for k in range(1, min(32,int(SR/(2*f)))):
        w=.28/k+sum(g*np.exp(-.5*((k*f-center)/width)**2) for center,width,g in zip(formants,[180,330,500],[.75,.48,.12]))/np.sqrt(k)
        y+=w*np.sin(k*phase+.12*k)
    y+=.035*rng.normal(size=len(t))
    return y*envelope(t,.27,.65)
def airy(sec):
    t=time(sec);n=rng.normal(size=len(t));k=np.hanning(101);k/=k.sum()
    low=np.convolve(n,k,mode="same")
    return (n*.10+low*1.6)*envelope(t,.4,.7)
def drone(note,sec,rough=False):
    t=time(sec);f=hz(note)
    y=np.sin(tau*f*t)+.26*np.sin(tau*(f*2+.6)*t)+.19*np.sin(tau*(f*.5+.35)*t)
    if rough:y+=.35*np.sin(tau*(f*1.059)*t)+.13*np.sin(tau*37*t)
    return y*envelope(t,.5,1.0)*(.77+.23*np.sin(tau*.33*t))
def put(buf,signal,start,vol):
    pos=int(start*SR); n=len(signal)
    if pos>=len(buf):return
    buf[pos:min(len(buf),pos+n)]+=signal[:len(buf)-pos]*vol
def wet(y,amount=.30,loop=False):
    z=y.copy()
    for delay,vol in [(0.117,.25),(.231,.24),(.379,.18),(.613,.13),(.887,.08),(1.173,.05)]:
        n=int(delay*SR)
        if loop:z+=np.roll(y,n)*vol*amount
        elif n<len(y):z[n:]+=y[:-n]*vol*amount
    return z
def save(name,y,peak=.76):
    y=np.tanh(y*.9)
    y=y*peak/max(float(np.max(np.abs(y))),.001)
    args = (OUT / (name + ".ogg"), y.astype(np.float32), SR)
    options = dict(format="OGG", subtype="VORBIS")
    if sys.platform != "win32":
        sf.write(*args, **options)
        return
    # The native Vorbis encoder can exhaust the Windows Python main thread stack.
    previous_stack = threading.stack_size(8 * 1024 * 1024)
    try:
        with ThreadPoolExecutor(max_workers=1) as encoder:
            encoder.submit(sf.write, *args, **options).result()
    finally:
        threading.stack_size(previous_stack)
# Three different arrangements of the same original motif.
melody=[69,72,76,74,72,69,67,64,65,69,72,71,69,67,64,65,67,71,74,72,69,72,67,64,65,69,71,67,64,67,65,64]
for phase,step in enumerate([1.18,.99,.86],1):
    length=32*step; y=np.zeros(round(length*SR))
    roots=[45,41,43,40,45,41,43,40]
    def layer(signal,start,vol):
        i=round(start*SR)%len(y); n=min(len(signal),len(y)-i)
        y[i:i+n]+=signal[:n]*vol
        if n<len(signal):y[:len(signal)-n]+=signal[n:]*vol
    for i,n in enumerate(melody):
        note=n-(12 if phase==3 and i%2==0 else 0)-(1 if phase>=2 and i%4==3 else 0)
        layer(voice(note,step*1.8,i//4),i*step,.22)
        if i%2==0:layer(voice(note-12,step*2.7,(i+1)//4,.004),i*step+.12,.10)
        if i%4==0:
            layer(drone(roots[i//4],step*4.3,phase==3),i*step,.18 if phase==1 else .27)
            layer(voice(roots[i//4]+19,step*3.7,2,.003),i*step+.16,.065)
        if phase>=2 and i%4==2:layer(airy(step*1.9),i*step,.16)
        if phase==3 and i%2==0:
            t=time(.72);layer(np.sin(tau*(47*t+18*(1-np.exp(-6*t))/6))*np.exp(-7*t),i*step,.24)
    save("music_"+str(phase),wet(y,.85 if phase==1 else .65,True),.67)
# Recognizable windup cues with long decay, independent of the score.
y=np.zeros(round(5*SR))
for i,n in enumerate([69,72,76,72]):put(y,voice(n,1.8,2),i*.76,.24)
save("lullaby",wet(y,.85),.67)
t=time(3.2);y=drone(35,3.2,True)*.35+voice(53,3.2,1,.022)*.15+airy(3.2)*.5
y*=.65+.35*np.sin(tau*(2*t+t*t*.6));save("dread",wet(y,.7),.68)
t=time(1.7);y=sum(np.sin(tau*f*t)*np.exp(-t*d)*a for f,d,a in [(580,4,.65),(1027,5,.3),(1789,8,.17),(2837,12,.08)])
save("mirror",wet(y,.7),.48)
save("whisper",wet(airy(2.4)*.75+voice(58,2.4,2,.014)*.075,.8),.43)
t=time(3.4);save("phase",wet(voice(57,3.4,0,.013)*.2+drone(33,3.4,True)*.25+airy(3.4)*.18,.8),.63)
y=np.zeros(round(15*SR))
for i,n in enumerate([69,72,76,74,72,69,67,64]):put(y,voice(n,2.7,2),i*1.5,.20)
put(y,drone(45,14),0,.12);save("end",wet(y,.9)*envelope(time(15),.3,2),.55)
# Original pixel effect icon, closed eye and moon.
folder=ROOT/"textures/mob_effect";folder.mkdir(parents=True,exist_ok=True)
im=Image.new("RGBA",(18,18));d=ImageDraw.Draw(im)
d.ellipse((2,2,15,15),fill=(59,37,89,255),outline=(139,106,194,255))
d.arc((4,5,13,12),0,180,fill=(225,206,255,255),width=2)
for x,y in [(5,10),(8,12),(11,11)]:d.point((x,y),fill=(225,206,255,255))
d.polygon([(12,3),(10,4),(12,6),(15,5),(13,5)],fill=(220,182,251,255))
im.save(folder/"drowsiness.png")
for n in ["music_1","music_2","music_3","lullaby","dread","mirror","whisper","phase","end"]:
    p=OUT/(n+".ogg"); assert p.stat().st_size>1000 and p.open("rb").read(4)==b"OggS"
print("Dream Eater: 3 original scores, 6 distinct cues and status icon")
