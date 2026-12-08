"""Dead Bog V2: deterministic cuboid concepts, not Minecraft runtime assets.
Run: python prototype.py [output directory]. Requires numpy and Pillow.
Coordinates are Y-up, in normalized model units; JSON includes block scale.
"""
import json, math, random, sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

V=np.array
PALETTE={'bark':(91,66,48),'dark':(61,45,34),'wood':(130,100,66),'moss':(97,108,52),'leaf':(67,83,43),'lightleaf':(91,111,52),'vine':(76,92,42),'hollow':(26,21,17),'eye':(218,228,104),'heart':(239,49,94),'rim':(132,35,55),'fungus':(157,122,79),'cap':(144,58,40)}
SPECS={'cursed':(5,4,1.42,80,173),'willow':(9,6,1.52,120,230),'boss':(20,8,2.95,1300,719)}
def vec(x): return V(x,dtype=float)
def build(kind):
    height,n,w,hp,seed=SPECS[kind]; r=random.Random(seed); boss=kind=='boss'; willow=kind=='willow'; parts=[]
    def box(name,s,a,size,mat,awake=False):
        parts.append(dict(name=name,s=list(s),a=list(a),size=list(size),mat=mat,awake=awake))
    def rod(name,s,e,a,b,width,mat='bark',depth=None):
        parts.append(dict(name=name,s=[list(s),list(e)],a=[list(a),list(b)],width=width,depth=depth or width*.86,mat=mat,awake=False))
    def chain(name,s,a,ws,mat='bark'):
        for i,width in enumerate(ws): rod(f'{name}.{i}',s[i],s[i+1],a[i],a[i+1],width,mat)
    def foliage(name,s,a,k,count,fringe):
        for j in range(count):
            o=vec((r.uniform(-1,1)*k,r.uniform(-.3,.5)*k,r.uniform(-.8,.8)*k)); size=(r.uniform(.37,.84)*k,r.uniform(.36,.65)*k,r.uniform(.4,.85)*k)
            box(f'{name}.leaf{j}',s+o,a+o,size,r.choice(['leaf','leaf','lightleaf']))
        for j in range(fringe):
            o=vec((r.uniform(-.9,.9)*k,-.3*k,r.uniform(-.7,.7)*k)); length=r.uniform(.8,2.25 if willow else 1.65)*k
            o[1]-=length/2; box(f'{name}.vine{j}',s+o,a+o,(r.uniform(.10,.19)*k,length,.14*k),r.choice(['vine','lightleaf','leaf']))
    def rib(name,s,e,a,b,width,count):
        # Narrow longitudinal bark ridges on every side of a moving limb.
        s,e,a,b=map(vec,(s,e,a,b))
        for j in range(count):
            theta=2*math.pi*j/count; d=vec((math.sin(theta),0,math.cos(theta))); off=d*width*.43
            t=r.uniform(.04,.18); u=r.uniform(.76,.98); mat=r.choice(['bark','dark','wood','moss'])
            rod(f'{name}.rib{j}',s+(e-s)*t+off,s+(e-s)*u+off,a+(b-a)*t+off,a+(b-a)*u+off,width*r.uniform(.09,.18),mat)
    S=list(map(vec,[(0,.25,0),(-.20,2.2,0),(.18,4.2,.06),(-.36,6.2,.12),(-.10,8.1,.16)]))
    A=[p+vec((.07,dy,0)) for p,dy in zip(S,[1.45,1.10,.77,.62,.48])]
    widths=[w*1.35,w*1.16,w*.91,w*.62]; chain('trunk',S,A,widths)
    for i,wi in enumerate(widths): rib(f'trunk{i}',S[i],S[i+1],A[i],A[i+1],wi,14 if boss else 9)
    # Broad uneven buttresses and root joints, grounded when asleep.
    for i in range(n):
        theta=2*math.pi*i/n+.25; d=vec((math.sin(theta),0,math.cos(theta))); cross=vec((d[2],0,-d[0])); reach=r.uniform(2.4,3.15)*(1.36 if boss else 1)
        ss=[d*w*.42+vec((0,.48,0)),d*reach*.44+vec((0,.39,0)),d*reach*.77+vec((0,.14,0)),d*reach+vec((0,.08,0))]
        aa=[d*w*.46+vec((0,1.98,0)),d*reach*.54+vec((0,1.98+r.uniform(-.14,.28),0)),d*reach*.86+vec((0,.96,0)),d*reach*1.12+vec((0,.13,0))]
        ws=[w*.66,w*.53,w*.37]; chain(f'root{i}',ss,aa,ws)
        for j,wi in enumerate(ws): rib(f'root{i}.{j}',ss[j],ss[j+1],aa[j],aa[j+1],wi,5 if boss else 3)
        for j in range(3):
            ds=ss[-1]+d*(.45+.13*j)+cross*(j-1)*.38; da=aa[-1]+d*(.42+.13*j)+cross*(j-1)*.38
            chain(f'root{i}.toe{j}',[ss[-2]*.18+ss[-1]*.82,ss[-1],ds],[aa[-2]*.18+aa[-1]*.82,aa[-1],da],[w*.20,w*.12])
        rod(f'buttress{i}',S[1]+d*w*.26,ss[1],A[1]+d*w*.26,aa[1],w*.25,'dark')
        box(f'root{i}.moss',ss[1]+vec((0,w*.27,0)),aa[1]+vec((0,w*.27,0)),(w*.39,.17,w*.40),'moss')
    # Branch arms fold into the natural crown in camouflage.
    for sign in (-1,1):
        k=1.28 if boss else 1.16 if willow else 1.; p=sign
        ss=list(map(vec,[(p*w*.21,4.5,.04),(p*1.55*k,5.75,.03),(p*2.7*k,6.95,.10),(p*3.25*k,7.36,.06)]))
        aa=list(map(vec,[(p*w*.31,5.15,.04),(p*1.8*k,4.97,.10),(p*2.9*k,3.85 if not willow else 5.0,-.27),(p*3.72*k,3.26 if not willow else 3.8,.15)]))
        ws=[w*.61,w*.45,w*.31]; chain(f'arm{p}',ss,aa,ws)
        for j,wi in enumerate(ws): rib(f'arm{p}.{j}',ss[j],ss[j+1],aa[j],aa[j+1],wi,7 if boss else 4)
        for j in range(4 if boss else 3):
            q=j-1; se=ss[-1]+vec((p*(.52+.17*j),.65+q*.16,q*.36)); ae=aa[-1]+vec((p*(.28+.12*j),-.82-abs(q)*.09,q*.38)); chain(f'claw{p}.{j}',[ss[-1],(ss[-1]+se)*.5,se],[aa[-1],(aa[-1]+ae)*.5,ae],[w*.19,w*.11])
        if willow or boss: foliage(f'arm{p}',ss[-2],aa[-2],1.2 if willow else 1.,10 if willow else 7,19 if willow else 9)
    crown=10 if boss else 8 if willow else 7
    for i in range(crown):
        theta=i*2*math.pi/crown+.37; d=vec((math.sin(theta),0,math.cos(theta))); cross=vec((d[2],0,-d[0])); base=S[2 if i%3==0 else 3]+d*w*.18; ba=A[2 if i%3==0 else 3]+d*w*.18
        rad=r.uniform(1.7,3.05)*(1.40 if boss else 1.16 if willow else 1.); tip=d*rad+vec((0,r.uniform(7.0,9.3),0)); ta=tip+vec((.07,.57,0)); mid=(base+tip)*.5+vec((0,.43,0)); ma=(ba+ta)*.5+vec((0,.43,0)); chain(f'crown{i}',[base,mid,tip],[ba,ma,ta],[w*.35,w*.23])
        for j in range(3):
            end=tip+d*r.uniform(.22,.62)+cross*(j-1)*.62+vec((0,r.uniform(.35,.95),0)); rod(f'twig{i}.{j}',mid+(tip-mid)*(.42+j*.23),end,ma+(ta-ma)*(.42+j*.23),end+vec((.07,.57,0)),w*.10)
        if boss or willow: foliage(f'canopy{i}',tip,ta,1.56 if boss else 1.4,19 if boss else 17,17 if boss else 29)
        else:
            for j in range(5):
                o=mid+(tip-mid)*r.random()+cross*r.uniform(-.2,.2); box(f'deadmoss{i}.{j}',o-vec((0,.28,0)),o+vec((.07,.29,0)),(.18,r.uniform(.34,.72),.16),'vine')
    # A true dormant trunk: glowing features are absent, moving bark plates conceal them.
    fy=4.5 if willow else 4.0; z=w*.73
    box('face',(0,fy-.65,z),(0,fy,z),(w*.74,.78,.14),'hollow',True)
    for p in (-1,1):
        box(f'eye{p}',(p*w*.21,fy-.55,z+.12),(p*w*.21,fy+.12,z+.12),(w*.18,.14,.08),'eye',True)
        box(f'brow{p}',(p*w*.21,fy-.39,z+.14),(p*w*.21,fy+.31,z+.18),(w*.32,.23,.22),'dark',True)
        box(f'shutter{p}',(p*w*.19,fy-.65,z+.10),(p*w*.52,fy,z+.04),(w*.42,.97,.22),'bark')
    box('mouth',(0,fy-.9,z),(0,fy-.29,z+.08),(w*.28,.14,.08),'hollow',True)
    if boss:
        y=2.62; z=w*.82
        box('heart cavity',(0,y-1,z),(0,y,z),(1.54,1.72,.24),'hollow',True)
        for j,(x,dy,sz) in enumerate([(0,.08,.72),(-.35,.35,.55),(.35,.35,.55),(0,-.37,.47),(-.20,-.16,.46),(.22,-.16,.46)]):
            box(f'heart{j}',(x,y+dy-1,z),(x,y+dy,z+.22),(sz,sz,.30),'heart' if j<4 else 'rim',True)
        for p in (-1,1):
            box(f'heart bark{p}',(p*.40,y-1,z+.13),(p*.91,y+.02,z+.14),(.83,1.85,.30),'bark')
            ss=[(p*.73,y-1.6,z),(p*.77,y-.30,z),(p*.40,y+.10,z)]; aa=[(p*.55,y-.85,z+.29),(p*.83,y+.22,z+.28),(p*.38,y+.88,z+.29)]; chain(f'heart rim{p}',ss,aa,[.21,.17],'wood')
    for i in range(23 if boss else 9):
        y=r.uniform(.70,3.50); p=r.choice([-1,1]); x=p*w*.60; z=r.uniform(.12,.48)*w; dy=float(np.interp(y,[.25,2.2,4.2],[1.45,1.1,.77])); size=r.uniform(.22,.47)*(1.22 if boss else 1)
        box(f'fungus{i}.stem',(x,y,z),(x,y+dy,z),(size*.4,.16,size*.42),'fungus'); box(f'fungus{i}.cap',(x,y+.12,z),(x,y+dy+.12,z),(size,.12,size*.80),'cap' if i%4==0 else 'fungus')
    return parts

CORNERS=vec([[-1,-1,-1],[1,-1,-1],[1,1,-1],[-1,1,-1],[-1,-1,1],[1,-1,1],[1,1,1],[-1,1,1]])*.5
FACES=[(0,3,2,1),(4,5,6,7),(0,4,7,3),(1,2,6,5),(0,1,5,4),(3,7,6,2)]
def unit(x): return x/np.linalg.norm(x)
def cube(p,t):
    if p['awake'] and t<.58: return None
    a=vec(p['s'])*(1-t)+vec(p['a'])*t
    if 'size' in p: return CORNERS*vec(p['size'])+a
    y=unit(a[1]-a[0]); x=np.cross(y,vec((0,0,1)))
    if np.linalg.norm(x)<.01: x=np.cross(y,vec((1,0,0)))
    x=unit(x); z=np.cross(x,y); basis=np.stack([x,y,z],axis=1)
    return (CORNERS*vec((p['width'],np.linalg.norm(a[1]-a[0])+.055,p['depth'])))@basis.T+a.mean(0)
def render(parts,t,W=620,H=710):
    cam=unit(vec((.40,.23,1))); right=unit(np.cross(vec((0,1,0)),cam)); up=np.cross(cam,right); light=unit(vec((-.45,.85,.7))); axes=np.stack([right,up],axis=1)
    allg=np.concatenate([g for q in (0,1) for p in parts if (g:=cube(p,q)) is not None]); xy=allg@axes; lo=xy.min(0); hi=xy.max(0); k=min((W-44)/(hi-lo)[0],(H-38)/(hi-lo)[1]); center=(lo+hi)/2
    buf=np.zeros((H,W,4),np.uint8); depth=np.full((H,W),-1e9,np.float32)
    for idx,p in enumerate(parts):
        g=cube(p,t)
        if g is None: continue
        screen=np.stack([(g@right-center[0])*k+W/2,-(g@up-center[1])*k+H/2],axis=1); zz=g@cam; base=vec(PALETTE[p['mat']])
        for fi,inds in enumerate(FACES):
            a,b,c,d=g[list(inds)]; normal=unit(np.cross(b-a,c-a))
            if normal@cam<=.001: continue
            q=screen[list(inds)]; z=zz[list(inds)]; x0=max(0,int(np.floor(q[:,0].min()))); x1=min(W-1,int(np.ceil(q[:,0].max()))); y0=max(0,int(np.floor(q[:,1].min()))); y1=min(H-1,int(np.ceil(q[:,1].max())))
            if x0>=x1 or y0>=y1: continue
            yy,xx=np.mgrid[y0:y1+1,x0:x1+1]; uvec=q[1]-q[0]; vvec=q[3]-q[0]; det=uvec[0]*vvec[1]-uvec[1]*vvec[0]
            if abs(det)<.001: continue
            dx=xx+.5-q[0,0]; dy=yy+.5-q[0,1]; u=(dx*vvec[1]-dy*vvec[0])/det; v=(uvec[0]*dy-uvec[1]*dx)/det; dep=z[0]+u*(z[1]-z[0])+v*(z[3]-z[0]); db=depth[y0:y1+1,x0:x1+1]; mask=(u>=0)&(u<=1)&(v>=0)&(v<=1)&(dep>db)
            if not mask.any(): continue
            nu=max(1,int(np.linalg.norm(b-a)*10)); nv=max(1,int(np.linalg.norm(d-a)*10)); iu=np.floor(u*nu).astype(np.int64); iv=np.floor(v*nv).astype(np.int64); noise=(((iu*73856093)^(iv*19349663)^((idx+1)*83492791)^fi*193)%29-14)*.009
            if p['mat'] in ('bark','dark','wood'): noise+=(((iu if fi%2 else iv)*17+idx)%7-3)*.035
            shade=.70+.30*max(0,normal@light)+.10*max(0,normal[1]); edge=np.minimum(np.minimum(u,1-u),np.minimum(v,1-v))<.018
            if p['mat'] in ('eye','heart'): shade=1.08; noise*=.3
            colors=np.clip(base[None,None,:]*(shade+noise-edge*.075)[:,:,None],0,255).astype(np.uint8); bb=buf[y0:y1+1,x0:x1+1]; bb[mask,:3]=colors[mask]; bb[mask,3]=255; db[mask]=dep[mask]
    return Image.fromarray(buf)
def main():
    out=Path(sys.argv[1]) if len(sys.argv)>1 else Path(__file__).parent/'renders'; out.mkdir(parents=True,exist_ok=True); sheet=Image.new('RGB',(1240,3*760),(30,36,32)); draw=ImageDraw.Draw(sheet)
    for row,(kind,(height,n,w,hp,seed)) in enumerate(SPECS.items()):
        parts=build(kind); vertices=np.concatenate([cube(p,1) for p in parts]); scale=height/float(np.ptp(vertices[:,1])); assert np.isfinite(vertices).all(); assert not any(cube(p,0) is not None for p in parts if p['awake'])
        (out/f'{kind}_geometry.json').write_text(json.dumps(dict(name=kind,block_scale=scale,parts=parts),indent=2),encoding='utf8')
        for col,t in enumerate((0,1)):
            im=render(parts,t); im.save(out/f'{kind}_{"awake" if t else "sleep"}.png'); sheet.paste(im,(col*620,row*760+40),im); draw.text((col*620+20,row*760+14),f'{kind.upper()} | {"AWAKE" if t else "DORMANT"} | {len(parts)} cuboids',fill=(222,231,211))
        frames=[]
        for t in (0,.12,.25,.38,.50,.62,.75,.88,1,1):
            im=render(parts,t*t*(3-2*t),430,490); frame=Image.new('RGB',im.size,(30,36,32)); frame.paste(im,(0,0),im); frames.append(frame)
        frames[0].save(out/f'{kind}_awakening.gif',save_all=True,append_images=frames[1:],duration=[650]+[140]*8+[750],loop=0,disposal=2)
        print(kind,len(parts),flush=True)
    sheet.save(out/'all_prototypes.png')
if __name__=='__main__': main()
