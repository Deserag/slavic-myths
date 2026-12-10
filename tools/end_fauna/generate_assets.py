"""Deterministic original artwork and synthesized calls, using existing project build dependencies."""
from pathlib import Path
import json
import math
import sys
import hashlib
import random
import copy

import numpy as np
from PIL import Image, ImageDraw, ImageColor
import soundfile as sf

SOURCE = Path(__file__).with_name("layout.json")
OUTPUT = Path(sys.argv[1]) / "assets/slavicmyths"
SAMPLE_RATE = 24000

def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

def texture(spec, ident):
    width, height = spec["width"], spec["height"]
    base = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    glow = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    pixels, lights = base.load(), glow.load()
    palette = spec["palette"]
    rng = random.Random(ident)
    seen = set()
    occupied = set()
    positions = {}
    lows = [float("inf")]*3
    highs = [-float("inf")]*3
    for part in spec["parts"]:
        parent = part["parent"]
        assert part["name"] not in seen and (parent is None or parent in seen)
        seen.add(part["name"])
        position = [a+b for a,b in zip(part["pos"],positions.get(parent,[0,0,0]))]
        positions[part["name"]]=position
        for cube in part["boxes"]:
            u, v = cube["uv"]
            cx,cy,cz,wf,hf,df = cube["box"]
            for i,(start,size) in enumerate(zip((cx,cy,cz),(wf,hf,df))):
                lows[i]=min(lows[i],position[i]+start)
                highs[i]=max(highs[i],position[i]+start+size)
            assert min(wf, hf, df) > 0
            w, h, d = (max(1, math.ceil(i)) for i in (wf, hf, df))
            assert u + 2 * (w+d) <= width and v + h + d <= height
            footprint={(xx,yy) for xx in range(u,u+2*(w+d)) for yy in range(v,v+h+d)}
            assert not (footprint & occupied), f"overlapping UV: {ident}"
            occupied.update(footprint)
            rgb = ImageColor.getrgb(palette[cube["material"]])
            pattern = cube["pattern"]
            # Vanilla box UV faces: top/bottom plus the four sides.
            faces = [(u+d,v,w,d,1.08),(u+d+w,v,w,d,.72),
                     (u,v+d,d,h,.78),(u+d,v+d,w,h,.97),
                     (u+d+w,v+d,d,h,.87),(u+2*d+w,v+d,w,h,.92)]
            for fx,fy,fw,fh,shade in faces:
                for yy in range(fh):
                    for xx in range(fw):
                        grain = rng.randint(-10,10)
                        if pattern == "mottled": grain += int(8*math.sin(xx*.7+yy*.6))
                        if pattern == "feather": grain += 9 if yy%3 == 0 else -2
                        color = tuple(int(max(0,min(255,c*shade+grain))) for c in rgb)
                        luminous = False
                        if pattern == "glow":
                            luminous = True
                            color = rgb
                        elif pattern == "glow_tip":
                            luminous = (xx+yy)%4 != 0
                        elif pattern == "crystal":
                            luminous = (xx==fw//2 or yy==0)
                        elif pattern == "rune":
                            # Broken square glyph and seam instead of a uniform neon grid.
                            a,b=fw//2,fh//2
                            if fw>=5 and fh>=4:
                                luminous = (abs(xx-a)==2 and abs(yy-b)<=1) or (abs(yy-b)==2 and abs(xx-a)<=1) or (xx==a and yy==b)
                            else:
                                luminous = (xx+yy)%7==0
                            if luminous: color=(83,217,225)
                        elif pattern == "whale_skin":
                            if fh>=8 and fw>=10:
                                wave_y=fh*.55+math.sin(xx*.29)*fh*.18
                                luminous=abs(yy-wave_y)<.65
                                if luminous: color=(105,216,239)
                                elif abs(yy-wave_y)<1.8: color=(72,111,163)
                        elif pattern == "whale_belly":
                            shade2=20 if xx%3==0 else -12 if xx%3==1 else 0
                            color=tuple(max(0,min(255,c+shade2)) for c in color)
                        elif pattern == "stripe":
                            luminous = fw>=5 and (xx==fw//2 or yy==fh//2) and (xx+yy)%3!=0
                            if luminous: color=(65,193,201)
                        pos=(fx+xx,fy+yy)
                        pixels[pos]=(*color,155 if ident=="void_spirit" and not luminous else 255)
                        if luminous: lights[pos]=(*color,255)
    assert base.getbbox() and glow.getbbox()
    limits={"silverwing":(.5,1.0),"void_ray":(3,5),"void_turtle":(12,15),"air_serpent":(6,10),"void_spirit":(.4,.65),"sky_whale":(20,35),"stonewalker":(1.5,2),"rocktooth":(1.625,4),"forgotten_wanderer":(0.65,1.6),"celestial_deer":(1.4300000000000002,3.5200000000000005),"azure_fish":(0.52,1.2800000000000002),"crimson_pollinator":(0.78,1.92),"void_angler":(2.08,5.120000000000001)}
    dims=[(hi-lo)*spec["scale"]/16 for lo,hi in zip(lows,highs)]
    limits["great_sky_whale"]=(120,135)
    measure=dims[0] if ident=="void_ray" else dims[2]
    assert limits[ident][0]<=measure<=limits[ident][1], f"wrong model scale: {ident}: {dims}"
    print(f"{ident} rest width/height/length: "+"/".join(f"{d:.2f}" for d in dims))
    target=OUTPUT/"textures/entity/end_fauna"
    target.mkdir(parents=True,exist_ok=True)
    base.save(target/(ident+".png"))
    glow.save(target/(ident+"_emissive.png"))

VOICES = {
    # root Hz, duration, timbre; distinct calls rather than pitched vanilla assets.
    "silverwing": (1220, .66, "chirp"),
    "void_ray": (235, 1.24, "ray"),
    "void_turtle": (69, 2.45, "turtle"),
    "air_serpent": (176, 1.42, "serpent"),
    "void_spirit": (630, 1.8, "spirit"),
    "sky_whale": (42, 4.2, "whale"),
    "stonewalker": (105, 1.1, "stone"),
    "rocktooth": (96, 1.3, "stone"),
    "forgotten_wanderer": (142, 1.9, "wanderer"),
    "celestial_deer": (420, 1.1, "deer"),
    "azure_fish": (540, 0.5, "ray"),
    "crimson_pollinator": (310, 0.8, "buzz"),
    "void_angler": (82, 1.8, "angler"),
}

def voice(ident, cue):
    root, duration, timbre = VOICES[ident]
    if cue == "hurt": duration *= .48; root *= 1.28
    elif cue == "death": duration *= 1.30; root *= .65
    elif cue == "attack": duration *= .72; root *= 1.16
    seed=int.from_bytes(hashlib.sha256((ident+"/"+cue).encode()).digest()[:8],"big")
    rng=np.random.default_rng(seed)
    t=np.arange(int(SAMPLE_RATE*duration),dtype=np.float64)/SAMPLE_RATE
    u=t/duration
    if timbre == "chirp":
        frequency=root*(1+.35*np.sin(2*np.pi*3.2*u)-.12*u)
        envelope=np.maximum(0,np.sin(2*np.pi*(2.5*u+.07)))**1.5
        harmonics=(1,.34,.12)
        noise_mix=.018
    elif timbre == "ray":
        frequency=root*(1+.11*np.sin(2*np.pi*1.6*u)-.20*u)
        envelope=.65+.35*np.sin(np.pi*u)
        harmonics=(1,.19,.28,.09)
        noise_mix=.045
    elif timbre == "turtle":
        frequency=root*(1-.18*u+.065*np.sin(2*np.pi*2*u))
        envelope=.7+.3*np.sin(np.pi*u)
        harmonics=(1,.65,.31,.16,.08)
        noise_mix=.07
    elif timbre == "spirit":
        frequency=root*(1+.05*np.sin(2*np.pi*2*u)+.18*u)
        envelope=np.sin(np.pi*u)**2
        harmonics=(1,.1,.35)
        noise_mix=.025
    elif timbre == "whale":
        frequency=root*(1+.5*np.sin(np.pi*u)-.12*u)
        envelope=np.sin(np.pi*u)**.6
        harmonics=(1,.7,.42,.18,.09)
        noise_mix=.035
    elif timbre == "stone":
        frequency=root*(1-.35*u)
        envelope=np.exp(-3*u)*(.65+.35*np.sin(2*np.pi*3*u)**2)
        harmonics=(1,.24,.1)
        noise_mix=.45
    elif timbre == "buzz":
        frequency=root*(1+.08*np.sin(2*np.pi*12*u))
        envelope=.6+.4*np.sin(np.pi*u)
        harmonics=(1,.7,.5,.3,.2)
        noise_mix=.12
    elif timbre in ("wanderer","deer","angler"):
        frequency=root*(1+.19*np.sin(2*np.pi*2*u)-.18*u)
        envelope=np.sin(np.pi*u)**.8
        harmonics=(1,.35,.2,.08)
        noise_mix=.06 if timbre=="deer" else .18
    else:
        frequency=root*(1+.20*np.sin(2*np.pi*4*u)-.25*u)
        envelope=.6+.4*np.sin(np.pi*u)
        harmonics=(1,.54,.33,.23,.13)
        noise_mix=.24
    if cue=="death": frequency*=1-.4*u
    if cue=="hurt": envelope*=np.exp(-2.2*u)
    if cue=="attack": envelope*=.6+.4*np.sin(np.pi*u)
    phase=2*np.pi*np.cumsum(frequency)/SAMPLE_RATE
    signal=sum(amp*np.sin((i+1)*phase+.16*np.sin(phase*.17)) for i,amp in enumerate(harmonics))
    noise=rng.normal(0,1,len(t))
    noise=np.convolve(noise,np.ones(5)/5,mode="same")
    signal=(signal+noise_mix*noise)*envelope
    fade=np.minimum(1,t/.045)*np.minimum(1,(duration-t)/.10)
    signal*=np.clip(fade,0,1)
    signal/=max(.001,np.max(np.abs(signal)))
    signal*=.68 if cue=="attack" else .56
    path=OUTPUT/"sounds/end_fauna"/ident/(cue+".ogg")
    path.parent.mkdir(parents=True,exist_ok=True)
    sf.write(path,signal.astype(np.float32),SAMPLE_RATE,format="OGG",subtype="VORBIS")
    info=sf.info(path)
    assert info.channels==1 and info.frames>0 and info.format=="OGG"
    return path

layout=json.loads(SOURCE.read_text(encoding="utf-8"))
files=[]
for ident,spec in layout.items():
    write(OUTPUT/"end_fauna"/(ident+".json"),spec)
    texture(spec,ident)
    for cue in ("ambient","hurt","death",*(("attack",) if ident in ("void_ray","air_serpent","rocktooth","forgotten_wanderer","void_angler") else ())):
        files.append(voice(ident,cue))
assert len(files)==44 and len({hashlib.sha256(p.read_bytes()).digest() for p in files})==44
print("PASS End fauna generated: 13 models, 26 PNG atlases, 44 original OGG calls")

# Boss-only materials derived from the ordinary whale, with no change to its resources.
def great_whale_materials():
    entity = OUTPUT / "textures/entity/end_fauna"
    spec=copy.deepcopy(layout["sky_whale"])
    spec["scale"]=32
    spec["width"]=spec["height"]=512
    head=json.loads(SOURCE.with_name("great_whale_head.json").read_text(encoding="utf-8"))
    for part in spec["parts"]:
        if part["name"]=="body": part["boxes"]=head
    x=y=row=0
    for part in spec["parts"]:
        for box in part["boxes"]:
            w,h,d=(max(1,math.ceil(i)) for i in box["box"][3:])
            width,height=2*(w+d),h+d
            if x+width>512:
                x=0
                y+=row+1
                row=0
            assert y+height<=512
            box["uv"]=[x,y]
            x+=width+1
            row=max(row,height)
    write(OUTPUT/"end_fauna"/"great_sky_whale.json",spec)
    texture(spec,"great_sky_whale")
    # Pixel-art mineral atlas, with alternating violet facets and subtle highlights.
    crystal = Image.new("RGBA",(64,64))
    light = Image.new("RGBA",(64,64))
    rng = random.Random(573)
    for y in range(64):
        for x in range(64):
            facet = (x + (y//5)) % 8
            c = (119,65,194) if facet<2 else (176,108,235) if facet<5 else (216,170,255)
            grain = rng.randint(-7,7)
            crystal.putpixel((x,y),tuple(max(0,min(255,v+grain)) for v in c)+(255,))
            if facet==6 and y%4!=0:
                light.putpixel((x,y),(183,112,249,210))
    crystal.save(entity/"great_sky_whale_crystals.png")
    light.save(entity/"great_sky_whale_crystals_emissive.png")
    # Status icon: pixelated cyan/violet sound waves around a stunned face.
    icon = Image.new("RGBA",(18,18))
    d = ImageDraw.Draw(icon)
    d.rectangle((5,5,12,12),fill=(59,41,97,255))
    d.rectangle((6,6,11,11),fill=(171,136,219,255))
    d.point((7,8),fill=(36,24,60,255))
    d.point((10,8),fill=(36,24,60,255))
    d.line([(7,10),(10,10)],fill=(36,24,60,255))
    for points in ([(3,5),(2,7),(2,10),(3,12)],[(14,5),(15,7),(15,10),(14,12)],[(1,3),(0,5),(0,12),(1,14)],[(16,3),(17,5),(17,12),(16,14)]):
        d.line(points,fill=(107,218,237,255),width=1)
    target=OUTPUT/"textures/mob_effect"/"whale_stun.png"
    target.parent.mkdir(parents=True,exist_ok=True)
    icon.save(target)
great_whale_materials()

# Dedicated whale-boss audio. A fundamental plus strong audible harmonics,
# rather than sub-bass alone, keeps the voice perceptible on laptop speakers.
def great_whale_voices():
    specs = {
        "ambient": (6.4, 115, .45, .05),
        "warning": (2.4, 145, .70, .10),
        "song": (1.45, 98, .55, .12),
        "resonance": (1.1, 84, .80, .20),
        "fin": (1.15, 170, .65, .60),
        "tail": (1.35, 92, .75, .50),
        "breath": (1.9, 155, .45, .66),
        "net": (2.7, 136, .50, .58),
        "roll": (2.2, 101, .47, .39),
        "breach": (2.5, 120, .50, .55),
        "teleport": (2.15, 195, .85, .22),
        "hurt": (.7, 175, .38, .20),
        "death": (7.5, 105, .52, .12),
    }
    directory=OUTPUT/"sounds/great_sky_whale"
    directory.mkdir(parents=True,exist_ok=True)
    digests=set()
    for cue,(duration,root,sweep,noise_amount) in specs.items():
        rng=np.random.default_rng(int.from_bytes(hashlib.sha256(("great_whale/"+cue).encode()).digest()[:8],"big"))
        t=np.arange(int(SAMPLE_RATE*duration),dtype=np.float64)/SAMPLE_RATE
        u=t/duration
        if cue=="warning":
            pitch=root*(.72+sweep*u+.10*np.sin(2*np.pi*2*u))
            env=np.sin(np.pi*u)**.6
        elif cue in ("ambient","death"):
            pitch=root*(1+sweep*np.sin(np.pi*u)-(.55 if cue=="death" else .18)*u)
            env=np.sin(np.pi*u)**.7*(.82+.18*np.sin(2*np.pi*2*u)**2)
        elif cue=="teleport":
            pitch=root*(.55+1.25*u+.12*np.sin(2*np.pi*5*u))
            env=np.sin(np.pi*u)**.8
        elif cue in ("song","resonance","hurt","tail"):
            pitch=root*(1+sweep*np.exp(-4*u)-.20*u+.045*np.sin(2*np.pi*7*t))
            env=np.minimum(1,u*22)*np.exp(-2.2*u)
        else:
            pitch=root*(.75+sweep*np.sin(np.pi*u))
            env=np.sin(np.pi*u)**.65
        phase=2*np.pi*np.cumsum(pitch)/SAMPLE_RATE
        tone=sum(a*np.sin((i+1)*phase+.13*np.sin(phase*.23)) for i,a in enumerate((.66,1,.75,.43,.22,.11)))
        if cue in ("song","resonance"):
            tone*=.80+.20*np.cos(2*np.pi*(7 if cue=="song" else 12)*t)
        noise=np.convolve(rng.normal(0,1,len(t)),np.ones(7)/7,mode="same")
        signal=(tone*(1-noise_amount*.6)+noise*noise_amount*1.6)*env
        if cue in ("fin","breath","net","roll","breach"):
            signal+=noise*noise_amount*.4*np.sin(np.pi*u)
        fade=np.minimum(1,t/.025)*np.minimum(1,(duration-t)/.075)
        signal*=np.clip(fade,0,1)
        signal*=.88/max(.001,np.max(np.abs(signal)))
        path=directory/(cue+".ogg")
        sf.write(path,signal.astype(np.float32),SAMPLE_RATE,format="OGG",subtype="VORBIS")
        info=sf.info(path)
        assert info.channels==1 and info.frames==len(t) and info.format=="OGG"
        assert np.sqrt(np.mean(signal**2))>.035
        digests.add(hashlib.sha256(path.read_bytes()).digest())
    assert len(digests)==len(specs)
    print("PASS Great sky whale: 13 distinct audible OGG voice and attack cues")
great_whale_voices()
