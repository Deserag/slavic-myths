import math, json, sys
from pathlib import Path
import numpy as np
from matplotlib.path import Path as Poly
O=Path(__file__).parent
B=(194,173,138); V=(231,216,183); S=(112,95,78); D=(38,35,41); M=(72,66,69); E=(108,97,91); K=(19,18,23); R=(118,23,36); W=(65,13,26); C=(183,36,47); G=(255,74,57); H=(76,48,38)
I=np.eye(3); v=lambda *x:np.array(x,float)
def unit(x):return x/max(np.linalg.norm(x),1e-8)
def rot(x=0,y=0,z=0):
 a,b,c=np.radians([x,y,z]); u,w=np.cos(a),np.sin(a); f,g=np.cos(b),np.sin(b); j,k=np.cos(c),np.sin(c)
 return np.array([[j,-k,0],[k,j,0],[0,0,1]])@np.array([[f,0,g],[0,1,0],[-g,0,f]])@np.array([[1,0,0],[0,u,-w],[0,w,u]])
def basis(d):
 y=-unit(d); x=unit(np.cross(y,v(0,0,1))); z=np.cross(x,y);return np.column_stack((x,y,z))
def shade(c,k):return tuple(np.clip(np.array(c)*k,0,255).astype(int))
class Mesh:
 def __init__(self):self.a=[]
 def box(self,x,y,z,w,h,d,c,r=I):
  if min(w,h,d)>0:self.a.append((v(x,y,z),v(w,h,d),c,r))
 def add(self,m,r=I,t=(0,0,0)):
  t=np.asarray(t);self.a.extend((r@p+t,s,c,r@q) for p,s,c,q in m.a)
 def embroidery(self,x,y,z,w,h,step=.48):
  for s in (-1,1):
   for j in range(int(h/step)):
    if j%2==0:self.box(x+s*(w/2-step/2),y-h/2+(j+.5)*step,z,step,step,.16,B)
  for yy in np.arange(y-h/2+step*2,y+h/2-step,step*5):
   for dx,dy in [(0,2),(1,1),(2,0),(1,-1),(0,-2),(-1,-1),(-2,0),(-1,1),(0,0)]:
    if abs(dx*step)<w/2-step:self.box(x+dx*step,yy+dy*step,z,step*.94,step*.94,.18,V)
 def pixels(self,x,y,z,w,h,c,step=.6):
  for i in range(int(w/step)):
   for j in range(int(h/step)):
    k=(i*17+j*11+i*j*3)%19
    if k<6:self.box(x-w/2+(i+.5)*step,y-h/2+(j+.5)*step,z,step*.94,step*.94,.05,shade(c,.78+k*.09))
def gem(m,x,y,z,r=1):
 for w,d,c,zz in [(2.6,.4,S,0),(2.1,.38,B,.25),(1.3,.35,C,.5),(.6,.15,G,.74)]:m.box(x,y,z+zz,w*r,w*r,d,c,rot(z=45))
def head(p):
 m=Mesh();m.box(0,4,0,8,8,8,K);m.box(0,4,4,7.2,7.25,.55,B);m.pixels(0,4,4.3,7,7,B)
 m.box(0,6.65,4.35,6.5,.9,.55,V)
 for s in (-1,1):
  m.box(s*1.95,4.9,4.34,2.4,1.35,.4,K);m.box(s*1.95,4.9,4.57,.82,.52,.15,G);m.box(s*2.0,5.75,4.54,2.7,.6,.35,S,rot(z=s*11));m.box(s*2.85,3.55,4.4,1.0,1.8,.65,V);m.box(s*3.58,3.7,2.9,.9,6.9,2.4,D);m.box(s*4.05,4.2,0,.4,5.9,4.6,M);m.box(s*4.28,5.2,1.5,.23,2.8,.45,B)
 m.box(0,3.9,4.45,.8,1.4,.4,K);m.box(0,2.1,4.42,4.8,1.3,.5,S);m.box(0,1.05,4.5,4.6,.55,.65,B)
 for i in range(6):m.box(-1.85+i*.74,1.98,4.75,.57,.72,.24,V)
 if p==3:
  m.box(0,7.5,0,8.8,2.4,8.9,M);m.box(0,8.9,0,7.1,1.5,7.3,D);m.box(0,6.35,4.73,8.6,.7,.5,B);m.box(0,6.4,4.8,.83,5.8,.65,V)
  for s in (-1,1):m.box(s*4.05,4.7,1.2,1.0,4.9,6.6,M);m.box(s*3.95,4.5,4.6,1,4.8,.6,B)
  for i in range(9):m.box(0,10.4+1.5*math.sin(i/8*math.pi),-3.8+i*.85,1.8,2.4,.95,shade(R,.8+i%3*.15))
 else:
  for s in (-1,1):m.box(s*4.17,7.65,0,.7,1.55,8.85,B);m.box(0,7.65,s*4.17,8.85,1.55,.7,B);m.box(0,8.28,s*4.25,8.9,.36,.6,V)
  for i in range(7):
   h=({1:2.6,2:1.0,4:4.0}[p])+(1 if i in (0,3,6) else 0);x=(i-3)*1.17
   m.box(x,8.15+h/2,4.16,.85,h,.98,B);m.box(x,8.15+h,4.2,.43,.65,.7,V);m.box(x,8.9,4.72,.47,.6,.25,S)
  for s in (-1,1):
   for j in (-1,0,1):m.box(s*4.2,9+(p==4)*.7,j*2.6,.85,1.9+(p==4)*1.4,.77,B)
  gem(m,0,8.0,4.65,.8)
  for s in (-1,1):
   for j in range(5):m.box(s*4.63,7.65,-3.0+j*1.5,.22,.52,.52,S);m.box(-3+j*1.5,7.65,-4.63,.52,.52,.22,S)
  if p==4:m.box(0,4.9,4.95,.7,3.5,.6,V);m.box(0,6.2,4.91,5.6,.7,.5,B)
  if p==2:
   m.box(0,4.8,-3.3,9,7,2.4,W)
   for j in range(5):m.box((j-2)*.72,.1+abs(j-2)*.45,4.55,.63,3.9-abs(j-2)*.7,.85,V)
 return m
def torso(p):
 m=Mesh();m.box(0,-6,0,8.2,12,4.2,D);m.pixels(0,-6,2.14,8,11,D)
 if p==2:
  m.box(0,-6,2.32,4.5,11.8,.65,R);m.embroidery(0,-6,2.73,4.2,11.3)
  for s in (-1,1):m.box(s*3.25,-5,2.5,1.0,8.5,.7,W);m.box(s*2.8,-1.7,2.9,1,2.1,.6,B,rot(z=s*28));gem(m,s*2.8,-2.5,3,.48)
 else:
  for row in range(5):
   for j in range(5):
    x=(j-2)*1.46;y=-1.85-row*1.52
    m.box(x,y,2.37,1.42,1.49,.7,shade(M if p==3 else D,.87+(row+j)%4*.12));m.box(x,y-.56,2.77,1.4,.25,.19,E)
    if p!=3:m.box(x,y+.49,2.79,.27,.25,.18,B)
  if p in (1,4):
   for s in (-1,1):
    for j in range(4):m.box(s*(1.0+j*.76),-2.0-j*.56,3.0,.95,.67,.67,B,rot(z=-s*25));m.box(s*(1.1+j*.68),-5.8+j*.42,2.93,.89,.53,.45,S,rot(z=s*22))
   gem(m,0,-3.3,3.2,1.04 if p==4 else .75)
  else:m.box(0,-.8,2.6,7.8,.85,.55,R)
 for s in (-1,1):m.box(s*2.4,-.3,2.05,3.1,.85,1.1,B,rot(z=s*12))
 m.box(0,-9.6,0,9,1.4,4.9,H);m.box(0,-9.6,2.7,8.9,.3,.3,B);gem(m,0,-9.65,2.98,.88)
 h=10 if p in (1,2,4) else 7
 m.box(0,-11-h/2,2.8,3.85,h,.64,W);m.box(0,-11-h/2,3.18,3.15,h-.5,.2,R);m.embroidery(0,-11-h/2,3.33,3.6,h-.25)
 for s in (-1,1):
  m.box(s*3.9,-12.1,1.4,1.6,4,3.3,D if p==2 else M,rot(z=s*9));m.box(s*4.0,-13.7,3,1.4,.42,.3,B)
  if p in (1,4):m.box(s*3.3,-11.8,2.85,1.5,.55,.65,B,rot(z=s*28))
 # Three articulated-looking skirt panels, attached to waist, leaving leg clearance.
 for s in (-1,1):
  if p in (1,2,4):
   length=10.4 if p==2 else 8.5
   for j in range(3):
    xx=s*(2.5+j*.87);zz=2.25-j*.48;rr=rot(z=s*(4+j*4))
    m.box(xx,-11-length/2,zz,1.25,length,.58,shade(W if j%2==0 else R,1.1),rr)
    m.box(xx+s*.28,-11-length+.55,zz+.34,1.3,.65,.25,B,rr)
    for k in range(4):m.box(xx+s*.13,-12-k*1.65,zz+.34,.23,.7,.15,shade(R,1.55),rr)
  if p==3:
   for j in range(3):m.box(s*3.2,-12-j*1.0,2.45,2.5,.85,.66,M);m.box(s*3.2,-12.4-j,2.85,2.45,.25,.25,B)
 return m
def arm(p,s,upper):
 m=Mesh();m.box(0,-3 if upper else -2.4,0,3.55,6 if upper else 4.8,3.7,W if p==2 else D)
 if upper:
  for j in range(3 if p in (3,4) else 2):
   y=-.9-j*1.45;w=4.8-j*.38+(p==4)*.6
   m.box(s*.35,y,0,w,1.55,4.6-j*.25,M if p==3 else D,rot(z=s*(8+j*4)));m.box(s*.35,y+.5,2.35-j*.12,w,.43,.45,B,rot(z=s*(8+j*4)));m.box(s*(w/2+.24),y,0,.42,1.1,4.2-j*.25,B if p in (1,4) else E)
   for k in (-1,0,1):m.box(s*.35+k*1.3,y-.25,2.36-j*.12,.3,.28,.18,S)
  if p in (1,4):
   for j in range(4):
    xx=s*(.4+j*.65);yy=.15-j*.46;zz=2.38-j*.08
    m.box(xx,yy,zz,1.03,.86,.75,B,rot(z=s*24));m.box(xx,yy+.31,zz+.3,.66,.28,.3,V,rot(z=s*24))
   m.box(s*2.35,-1.7,1.9,.8,1.7,.8,B,rot(z=s*15))
  if p==2:m.box(0,-4.2,2.02,3.4,.65,.35,R);m.embroidery(0,-3.9,2.25,3.2,2)
 else:
  if p==2:m.box(0,-2,0,4.2,4.1,4.3,W);m.box(0,-3.6,0,4.5,.65,4.55,R);m.embroidery(0,-2.35,2.25,3.8,3.4)
  else:
   for j in range(3):m.box(0,-1.3-j*1.3,0,3.8,1.1,4,M);m.box(0,-1.7-j*1.3,2.12,3.7,.34,.3,B if p!=3 or j==2 else E)
   if p==4:m.box(0,-2,2.3,.65,3.5,.3,B)
  m.box(0,-4.55,0,3.85,.65,4.0,B if p!=3 else E)
 return m
def fist(p):
 m=Mesh();m.box(0,0,0,3.25,2.75,3.25,D if p in (1,3,4) else B)
 if p in (1,3,4):m.box(0,0,1.65,2.8,2.2,.22,M);m.box(0,.84,1.8,2.7,.45,.2,B)
 else:m.pixels(0,0,1.64,3,2.5,B,.55)
 return m
FISTS={p:fist(p) for p in range(1,5)}
def leg(p,s,upper):
 m=Mesh();m.box(0,-3,0,3.8,6,4,D)
 if upper:
  for j in range(3):m.box(0,-1.1-j*1.65,2.1,3.9,1.47,.65,M if p==3 else W if p==2 else D);m.box(0,-1.6-j*1.65,2.45,3.9,.31,.25,B if p in (3,4) else E)
  if p in (1,2,4):m.box(s*1.75,-2.8,-.4,.7,5.3,4.8,W,rot(z=s*5))
 else:
  m.box(0,-2.3,2.1,3.8,3.4,.6,M);m.box(0,-1,2.5,3.5,1,.65,B,rot(z=s*8));m.box(0,-3.75,2.5,3.5,.4,.5,E);m.box(0,-5.4,.67,4.1,1.55,5.4,K);m.box(0,-4.75,3.1,3.7,.5,.5,M)
 return m
def cape(p,i):
 m=Mesh();w=2.5+(p==4)*.2;h=22 if p!=3 else 17;c=[W,R,shade(R,.75),W,R][i%5]
 m.box(0,-h/2,0,w,h,.55,c);m.box(0,-h+.55,-.33,w,1,.16,B);m.box(0,-h+1.4,-.34,w,.45,.14,C)
 for j in range(0,int(h-3),2):m.box(-w*.33,-j-1,-.31,.23,1.3,.1,shade(c,.66));m.box(w*.26,-j-1,-.31,.26,1.3,.1,shade(c,1.4))
 if i in (0,4):
  for j in range(2,int(h-2),2):m.box((-1 if i==0 else 1)*w*.36,-j,-.36,.4,.55,.2,B)
 return m
def shaft(m,lo,hi,r=.62):
 m.box(0,(lo+hi)/2,0,2*r,hi-lo,2*r,H)
 for y in np.arange(lo+.5,hi,.95):m.box(0,y,0,2*r+.06,.22,2*r+.06,shade(H,1.4 if int(y*4)%2 else .65))
 for y in (lo+.6,hi-.6,-2,2):
  if lo<=y<=hi:m.box(0,y,0,2*r+.4,.5,2*r+.4,B)
def shape(m,pts,step,depth,base,glow=True):
 p=Poly(pts);a=np.array(pts);xs=np.arange(math.floor(a[:,0].min()/step)*step,a[:,0].max()+step,step);ys=np.arange(math.floor(a[:,1].min()/step)*step,a[:,1].max()+step,step)
 cells={(i,j) for i,x in enumerate(xs) for j,y in enumerate(ys) if p.contains_point((x,y),radius=.0001)}
 def edge(i,j):return any(k not in cells for k in ((i+1,j),(i-1,j),(i,j+1),(i,j-1)))
 for i,j in sorted(cells):
  x,y=xs[i],ys[j];boundary=edge(i,j);col=V if boundary else shade(base,.84+(i*7+j*3)%4*.12)
  m.box(x,y,0,step+.009,step+.009,depth*(.72 if boundary else 1),col)
  if glow and not boundary and any(edge(*k) for k in ((i+1,j),(i-1,j),(i,j+1),(i,j-1))) and (i+j)%3!=0:
   for s in (-1,1):m.box(x,y,s*(depth/2+.06),step*.91,step*.91,.12,C if (i+j)%3==1 else G)
def weapon(n):
 m=Mesh()
 if n=='scythe':
  shaft(m,-14,19);m.box(-.65,18,0,3.3,3,2.3,M);gem(m,-.6,18,1.3,.75)
  shape(m,[(1,19),(0,22),(-4,23),(-9,22),(-14,19),(-17,15),(-18,10),(-15,13),(-12,16),(-8,18),(-4,18),(-1,16)],.59,1.45,D)
 elif n=='staff':
  shaft(m,-14,16,.67)
  for j in range(12):
   t=j*math.tau/12;x=math.cos(t)*3.25;y=17.7+math.sin(t)*3.25;m.box(x,y,0,1.45,1.6,2,B,rot(z=math.degrees(t)-90));m.box(x*1.19,17.7+(y-17.7)*1.19,0,.7,1.4,1.1,V,rot(z=math.degrees(t)-90))
  m.box(0,17.7,0,3.8,3.8,3.1,R,rot(z=45));m.box(0,17.7,1.7,2.15,2.15,.85,G,rot(z=45));m.box(-.4,18.1,2.2,.72,.72,.3,V,rot(z=45))
  for s in (-1,1):m.box(s*2.4,12.6,0,1,5.8,.3,R);m.embroidery(s*2.4,12.5,.22,1.1,5.3,.34)
 elif n in ('axe','chainaxe'):
  shaft(m,-6.8,9.0,.72);m.box(0,7.0,0,3.6,3.0,2.7,M);gem(m,0,7.0,1.5,.76)
  shape(m,[(-.5,9),(3,11),(6,10.5),(9,8),(10,4),(9,0),(6,-2),(4.5,-1),(6.4,1.2),(6,3.5),(2,4.4),(-.5,4)] if n=='chainaxe' else [(-.5,9),(3.5,11),(7,10),(10,7),(10.5,4),(9,1),(6,0),(3.2,2.6),(-.5,4.4)],.45,1.9,M)
  m.box(-2.4,7,0,2.4,1.9,2.2,B)
  for side in (-1,1):
   for j in range(5):m.box(1.7+j*.8,7.8-j*.65,side*1.04,.55,.42,.18,B,rot(z=-28))
  if n=='chainaxe':m.box(0,-7.1,0,1.7,.7,1.7,E)
 elif n=='sword':
  shaft(m,-4.5,2);m.box(0,-4.5,0,2.1,1.15,2,B);m.box(0,2,0,7.3,1.25,1.65,B);gem(m,0,2,1,.7);shape(m,[(-2.2,3),(2.2,3),(2.05,15),(1.6,18),(0,22),(-1.6,18),(-2.05,15)],.48,1.35,D)
  for y in np.arange(4,17,.75):m.box(0,y,.76,.62,.74,.15,G if int(y)%3==0 else C)
 elif n=='shield':
  shape(m,[(-5,5),(-3,7),(0,8),(3,7),(5,5),(5,-1),(3,-5),(0,-8),(-3,-5),(-5,-1)],.5,1.35,W,False);m.box(0,0,.78,.85,11.3,.27,B);m.box(0,1,.8,6.5,.85,.25,B);gem(m,0,1,1.1,1.15)
  for s in (-1,1):
   for j in range(4):m.box(s*(1.1+j*.68),-2-j*.58,.9,.52,.52,.2,B)
  m.box(0,0,-1.8,2.2,.9,1.5,H)
 return m
Q={p:(head(p),torso(p),{(s,u):arm(p,s,u) for s in (-1,1) for u in (True,False)},{(s,u):leg(p,s,u) for s in (-1,1) for u in (True,False)},[cape(p,i) for i in range(5)]) for p in range(1,5)}
WP={n:weapon(n) for n in ('scythe','staff','axe','chainaxe','sword','shield')}
def ik(a,b,s,back=False):
 d=b-a;l=min(np.linalg.norm(d),11.95);d=unit(d);b=a+d*l;q=v(s*.8,-.3,-1 if back else 1);q=unit(q-d*np.dot(q,d));return a+d*l/2+q*math.sqrt(36-l*l/4),b
LINK=Mesh()
for x in (-.26,.26):LINK.box(x,0,0,.15,.85,.20,E)
for y in (-.36,.36):LINK.box(0,y,0,.65,.15,.20,B)
def chain(m,a,b,sag,bulge=None):
 n=max(3,int(np.linalg.norm(b-a)/.76));pts=[a+(b-a)*t+math.sin(t*math.pi)*(v(0,-sag,0)+(v(0,0,0) if bulge is None else bulge)) for t in np.linspace(0,1,n+1)]
 for i in range(n):
  p,q=pts[i],pts[i+1];r=basis(q-p)@rot(y=90*(i%2));c=(p+q)/2
  m.add(LINK,r,c)
def axe_grip(side,forearm,preferred,body):
 f=unit(forearm); y=unit(preferred-f*np.dot(preferred,f))
 forward=body@v(0,0,1); x=unit(forward-y*np.dot(forward,y)); z=unit(np.cross(x,y)); x=np.cross(y,z)
 return np.column_stack((x,y,z))
SKILL_CLIPS={
 'harvest':(1,'attack',17/34,12,0,0),
 'reaper_sweep':(1,'attack',23/44,35,0,8),
 'blood_crescent':(1,'attack',20/44,-22,0,4),
 'raise_skeletons':(1,'special',27/50,0,30,0),
 'blood_volley':(1,'attack',20/57,15,10,8),
 'blood_spikes':(1,'special',30/47,0,-25,0),
 'blood_circle':(1,'special',30/60,28,20,0),
 'great_harvest':(1,'attack',36/64,48,-10,12),
 'raise_giants':(2,'special',32/60,0,34,0),
 'dark_orb':(2,'special',20/39,-12,0,8),
 'dark_barrage':(2,'special',20/62,20,12,10),
 'poison_blight':(2,'special',28/50,0,-25,5),
 'dark_veil':(2,'special',24/45,0,18,-5),
 'necromancer_beam':(2,'attack',34/58,10,0,15),
 'dark_gates':(2,'special',30/65,30,22,0),
 'command_giants':(2,'special',26/44,-25,12,0),
 'chain_axe':(3,'chain_ready',24/58,0,0,0),
 'axe_combo':(3,'attack',20/64,32,0,10),
 'bone_crush':(3,'attack',26/46,-18,-20,0),
 'axe_whirl':(3,'attack',24/58,65,0,8),
 'space_cut':(3,'attack',23/44,30,12,0),
 'earth_rift':(3,'attack',33/55,-25,-15,0),
 'space_dash':(3,'attack',20/42,10,0,20),
 'reality_rupture':(3,'special',34/66,45,22,0),
 'raise_warriors':(3,'special',30/52,0,32,0),
 'defiled_strike':(4,'attack',19/36,15,0,8),
 'royal_guard':(4,'special',10/80,0,20,0),
 'counter':(4,'attack',22/42,-35,0,10),
 'shield_bash':(4,'special',22/42,0,-18,14),
 'crimson_cut':(4,'attack',25/45,30,0,0),
 'dark_cut':(4,'attack',25/48,-25,12,8),
 'space_split':(4,'attack',30/52,45,-8,0),
 'verdict':(4,'attack',36/68,55,20,12),
 'raise_host':(4,'special',34/62,0,35,0),
}
def pose(p,act,t):
 profile=SKILL_CLIPS.get(act)
 if profile:
  _,act,impact,turn,lift,reach=profile
  t=.5*t/impact if t<=impact else .5+.5*(t-impact)/(1-impact)
 else:turn=lift=reach=0
 hd,tor,arms,legs,cap=Q[p];m=Capture();walk=act=='walk';atk=act=='attack';sp=act in ('special','chain_ready');punch=act=='punch';wave=math.sin(t*math.tau);a=max(0,math.sin(t*math.pi))**1.5
 r=rot(x=4 if walk else 0,y=16*wave if atk else 0,z=3*wave if walk else -6*a if atk else 0);T=v(0,24+(.3*abs(wave) if walk else .07*wave)+(3*a if p==2 and sp else 0),0)
 r=r@rot(y=turn*a);world=lambda x:T+r@np.array(x);m.add(tor,r,T);m.add(hd,r@rot(y=5*wave if walk else 6*a),T)
 for s in (-1,1):
  hip=world((s*2.15,-11.7,0));ang=s*wave*31 if walk else s*9*a if atk else 0;r1=rot(x=ang,z=s*3);knee=hip+r1@v(0,-6,0);r2=r1@rot(x=-max(0,-ang)*.65-(12*a if atk else 0));m.add(legs[s,True],r1,hip);m.add(legs[s,False],r2,knee)
 for i,cp in enumerate(cap):m.add(cp,r@rot(x=13+12*abs(wave) if walk else 12+18*a if atk else 11+6*wave,y=(i-2)*5,z=(i-2)*2+3*wave),world(((i-2)*2.38,-1,-2.85)))
 hr=v(-6.8,-10.7,1.3);hl=v(6.8,-10.7,1.3);wr=rot(z=10,x=-8);wl=rot(z=-10)
 if p==1:
  theta=24+5*wave if walk else 24
  if atk or sp:theta=24+86*a+18*wave*a
  wr=rot(z=theta)
  center=v(-.5,-4.6+(.55*wave if walk else 1.0*a if atk or sp else 0),8.0)
  hr=center+wr@v(0,2.5,0);hl=center+wr@v(0,-2.5,0)
 elif p==2:
  hr=v(-6,-6.6,3.6);wr=rot(z=8,x=-7)
  if walk:wr=rot(z=12,x=14*wave);hl+=v(0,0,2*wave)
  if atk or sp:hr+=v(0,3.5*a,2.4*a);wr=rot(z=-15*a,x=-44*a);hl=v(5.8,-6+4*a,2+6*a)
 elif p==3:
  hr=v(-8.1,-8.7,5.0);hl=v(8.1,-8.7,5.0)
  if walk:
   hr+=v(0,0,1.4*wave);hl-=v(0,0,1.4*wave)
  if atk:
   hr=v(-7.3,-8.2+5.9*a,5.2+2*a);hl=v(7.3,-8.2+3.4*a,5.2+2*a)
  if sp:
   hl=v(7.5,-7.2+2*a,5.1+3*a)
 else:
  hr=v(-7,-10.1,1.8);hl=v(6.9,-8.5,2.6);wr=rot(z=125,x=-6);wl=rot(y=-9,z=-6)
  if walk:hr+=v(0,0,2*wave);wr=rot(z=125,x=18*wave);hl+=v(0,0,-.7*wave)
  if atk:hr=v(-6,-8+8*a,2+4.4*a);wr=rot(z=125-118*a,x=-43*a);hl=v(6,-6,4)
  if sp:hl=v(2.4,-3.9,7.1);wl=rot(y=-10);hr=v(-6,-6,3.5);wr=rot(z=100,x=-35)
 if punch:hr=v(-5.4,-7+5*a,2+9*a);hl=v(5.5,-8,2)
 if profile:
  hr+=v(0,lift*.08*a,reach*.12*a);hl+=v(0,lift*.08*a,reach*.12*a)
 hands={};handframes={}
 for side,h in ((-1,hr),(1,hl)):
  shoulder=world((side*6.05,-.8,0));elbow,hand=ik(shoulder,world(h),side,(p==3 or p==4 and side==1) and not punch)
  upper=basis(elbow-shoulder);lower=basis(hand-elbow)
  m.add(arms[side,True],upper,shoulder);m.add(arms[side,False],lower,elbow)
  hands[side]=hand;handframes[side]=lower
  if not punch and p==1:handframes[side]=r@wr
  elif not punch and p==3:
   desired=r@v(side*(.28+.65*a if atk else .28),1.0-.45*a if atk else 1.0,.22+.45*a if atk else .22)
   handframes[side]=axe_grip(side,hand-elbow,desired,r)
   assert np.dot(handframes[side][:,0],r@v(0,0,1))>.25
  elif not punch and (p==4 or (p==2 and side==-1)):handframes[side]=r@(wr if side==-1 else wl)
  m.add(FISTS[p],handframes[side],hand)
 if not punch:
  if p==1:
   axis=unit(hands[-1]-hands[1]);z=r@v(0,0,1);x=unit(np.cross(axis,z));z=unit(np.cross(x,axis));rw=np.column_stack((x,axis,z))
   m.add(WP['scythe'],rw,(hands[-1]+hands[1])/2)
  elif p==2:m.add(WP['staff'],handframes[-1],hands[-1])
  elif p==3:
   m.add(WP['axe'],handframes[-1],hands[-1]);rw=handframes[1]
   ax=hands[1]+(r@v(8*a,2*a,14*a) if act=='special' else v(0,0,0))
   m.add(WP['chainaxe'],rw,ax)
   chain(m,hands[1]+r@v(1.4,-.2,1.2),ax+rw@v(0,-7.1,0),2.5,r@v(1.0,0,2.7))
  else:m.add(WP['sword'],handframes[-1],hands[-1]);m.add(WP['shield'],handframes[1],hands[1]+handframes[1]@v(0,0,1.8))
 return m

# Export rigid local meshes once; clips contain only transforms, not duplicated geometry.
# Coordinate system: +Y up, +Z forward. Native block units = 1/16.
def rounded(a):
 return np.round(a,5).tolist()
parts=[];ids={}
class Capture:
 def __init__(self):self.a=[]
 def add(self,m,r=I,t=(0,0,0)):
  k=id(m)
  if k not in ids:
   ids[k]=len(parts)
   parts.append([[*rounded(p),*rounded(size),*map(int,color),*rounded(q.flatten())] for p,size,color,q in m.a])
  self.a.append([ids[k],*rounded(np.asarray(t)),*rounded(r.flatten())])

def export(dest):
 from PIL import Image
 dest=Path(dest);dest.mkdir(parents=True,exist_ok=True)
 phases=[]
 for phase in range(1,5):
  clips={}
  for name in ('idle','walk','punch','attack','special','chain_ready'):
   clips[name]=[pose(phase,name,i/40).a for i in range(41)]
  for name,profile in SKILL_CLIPS.items():
   if profile[0]==phase:clips[name]=[pose(phase,name,i/40).a for i in range(41)]
  phases.append(clips)
 # Finite data, stable handedness and real cuboid geometry.
 assert len(parts)>60 and all(len(m)>0 for m in parts)
 assert all(len(c)==18 and min(c[3:6])>0 for part in parts for c in part)
 (dest/'rig.json').write_text(json.dumps({'version':2,'parts':parts,'phases':phases,'chainPart':ids[id(LINK)],'axePart':ids[id(WP['chainaxe'])],'fistPart':ids[id(FISTS[3])]},separators=(',',':'),allow_nan=False),encoding='utf-8')
 texture=Image.new('RGBA',(16,16))
 for y in range(16):
  for x in range(16):
   n=220+(x*71+y*113+x*y*29)%36
   texture.putpixel((x,y),(n,n,n,255))
 texture.save(dest/'surface.png')
 # Generated quest component sprite. Keep texture creation deterministic.
 items=dest.parent/'textures'/'item';items.mkdir(parents=True,exist_ok=True)
 fragment=Image.new('RGBA',(16,16))
 for y in range(2,14):
  x=10-(y-2)//2
  for dx in range(-1,2):
   col=(224,204,164,255) if dx==0 else (119,95,84,255)
   fragment.putpixel((x+dx,y),col)
  if y%3==0:fragment.putpixel((x+1,y),(168,55,61,255))
 fragment.save(items/'koschei_primordial_dragon_fragment.png')
 print('Koschei exact Python mesh export:',len(parts),'parts;',sum(map(len,parts)),'cuboids;',sum(len(c) for p in phases for c in p.values()),'pose samples')
if __name__=='__main__':export(sys.argv[1])
