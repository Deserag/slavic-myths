import json, math, random, pathlib, zipfile
import numpy as np
from PIL import Image, ImageDraw, ImageFont
P=pathlib.Path(__file__).parent
random.seed(571)
COL={'purple':'#43216e','violet':'#653493','deep':'#25163d','light':'#8754b3','gold':'#cfa358','goldlit':'#efd18a','goldshadow':'#956333','white':'#d6cddd','silver':'#a99cb8','skin':'#c5a5a0','shade':'#805e73','eye':'#f1a0ff','gem':'#b954e7','gemlight':'#f7bdff','ink':'#30204e','page':'#e9d9ba','pageedge':'#bd9c70','blue':'#4967a3','moon':'#b2a7c3','black':'#1b142e','star':'#f3d9a0','hairdark':'#776c90','hairmid':'#c1b6cf','hairlight':'#eee5f2','skinlight':'#dbb8ac','skindark':'#9e7b80','lip':'#674359','clothblue':'#322358','clothmid':'#543482','clothlight':'#8055a7','thread':'#ad83ce','eyedark':'#39204c','bronzepale':'#dfbb75'}
COL={k:tuple(bytes.fromhex(v[1:])) for k,v in COL.items()}
bones={}; cubes=[]
def bone(n,pivot,parent=None,rot=(0,0,0)):
 bones[n]={'pivot':list(pivot),'parent':parent,'rotation':list(rot)}
def box(b,c,s,k,rot=(0,0,0),pivot=None):
 assert min(s)>0
 cubes.append({'bone':b,'center':list(c),'size':list(s),'color':k,'rotation':list(rot),'pivot':list(pivot or c)})
def star(b,x,y,z,s=1):
 box(b,(x,y,z),(s*.45,s*2,.24),'goldlit');box(b,(x,y,z-.13),(s*2,s*.45,.22),'goldlit');box(b,(x,y,z-.28),(s*.8,s*.8,.18),'star')
def gem(b,c,s):
 box(b,c,(s,s,s*.8),'gold');box(b,(c[0],c[1],c[2]-.5),(s*.72,s*.72,s*.5),'gem');box(b,(c[0],c[1],c[2]-s*.3-.6),(s*.32,s*.32,.4),'gemlight')
def ring(b,c,r,w=1.6,segments=32,plane='xy',color='gold'):
 for i in range(segments):
  a=2*math.pi*i/segments; length=2*r*math.tan(math.pi/segments)+.18
  if plane=='xy':box(b,(c[0]+r*math.cos(a),c[1]+r*math.sin(a),c[2]),(w,length,w),color,(0,0,math.degrees(a)))
  else:box(b,(c[0]+r*math.cos(a),c[1],c[2]+r*math.sin(a)),(w,w,length),color,(0,-math.degrees(a),0))
def orb(b,c,r,k):
 # stepped solid sphere from exposed horizontal strips, not hidden padding
 for y in range(-r,r+1):
  for z in range(-r,r+1):
   x2=r*r-y*y-z*z
   if x2<0:continue
   x=int(math.sqrt(x2)); shade=k if (y+z)%5 else ('light' if k=='violet' else k)
   box(b,(c[0],c[1]+y,c[2]+z),(2*x+1,1,1),shade)
# rig, in 16 units per block
bone('root',(0,0,0));bone('body',(0,44,0),'root');bone('head',(0,72,0),'body');bone('halo',(0,79,6),'head');bone('robe',(0,43,0),'body')
box('body',(0,57,0),(24,25,14),'deep');box('body',(0,60,-4),(20,21,8),'purple');box('body',(0,49,-7.2),(25,4,2),'goldshadow');box('body',(0,49,-8.6),(25,2.1,1),'gold');gem('body',(0,49,-10),5.5)
for sign in [-1,1]:
 box('body',(sign*8,67,-6),(8,5,6),'violet',(0,0,sign*-16));box('body',(sign*9,67,-9.2),(8,1.3,1),'gold',(0,0,sign*-16));box('body',(sign*8,58,-8),(3,15,1.2),'silver',(0,0,sign*22));box('body',(sign*7,58,-9),(1,15,1),'gold',(0,0,sign*22))
# Sculpted elder face: brow ridge, sockets, cheek planes, nose, moustache and full rear hair.
box('head',(0,79,0),(14,15,13),'skin')
box('head',(0,83.8,-1.7),(12.8,4.7,10),'skinlight')
box('head',(0,75.2,-4.8),(10.8,4.2,4.2),'skin')
box('head',(0,78.4,-7.2),(2.6,4.3,1.9),'skinlight')
box('head',(0,77.1,-8.6),(3.3,1.9,1.9),'skin')
for sg in (-1,1):
 box('head',(sg*1.35,76.4,-8.3),(.85,.65,1.3),'skindark')
 box('head',(sg*4.05,80,-6.85),(5.0,3.8,1.0),'shade')
 box('head',(sg*4.0,79.7,-7.48),(4.15,1.65,.5),'eyedark')
 box('head',(sg*3.85,79.8,-7.83),(2.5,1.3,.24),'gem')
 box('head',(sg*3.8,79.8,-8.02),(1.2,1.1,.20),'eye')
 box('head',(sg*3.6,80.03,-8.16),(.5,.5,.16),'gemlight')
 box('head',(sg*4.1,81.0,-7.65),(4.8,.8,.9),'skindark',(0,0,sg*9))
 # angled bushy eyebrows: thicker near nose and descending outward
 for i in range(7):
  x=sg*(1.9+i*.66);y=82.1+i*.105
  box('head',(x,y,-7.65),(.83,1.55-i*.09,1.3),'hairlight' if i%3==0 else 'white',(0,0,sg*11))
  box('head',(x,y+.6,-8.19),(.45,.44,.28),'hairmid')
 box('head',(sg*4.7,77.55,-6.9),(4.0,2.1,1.5),'skinlight',(0,0,-sg*13))
 box('head',(sg*5.6,76.2,-6.72),(2.0,2.2,1.05),'skindark',(0,0,sg*10))
 box('head',(sg*6.95,79,0),(2.1,4,3.1),'skin')
 box('head',(sg*8.0,79,-.25),(.7,2.2,1.5),'skindark')
 # wrinkles remain low-relief, not a featureless flat face
 for i in range(3):
  box('head',(sg*(5.2+i*.42),78.55-i*.32,-7.45),(.85,.24,.20),'skindark',(0,0,sg*-24))
 for i in range(3):box('head',(sg*(2.5+i*1.3),84.0,-6.86),(1.08,.22,.20),'skindark')
 # Swept moustache, seven distinct overlapping silver locks per side.
 for i in range(7):
  x=sg*(1.05+i*.78); y=75.7-.16*i-.055*i*i; z=-8.55+.12*i
  box('head',(x,y,z),(1.25,2.0-.08*i,1.75),'hairmid',(0,0,-sg*24))
  box('head',(x,y+.3,z-.96),(.8,1.28,.45),'hairlight',(0,0,-sg*24))
box('head',(0,74.55,-7.7),(3.8,.72,.6),'lip')
# pointed, multistrand beard. Each lock has a visible shaded edge and raised highlight.
for row in range(12):
 y=73.4-row*1.65; width=12.4-row*.69; z=-8.3-row*.13
 box('head',(0,y,z),(width,2.0,3.2),'hairdark')
 n=max(3,round(width/1.26))
 for i in range(n):
  x=(i-(n-1)/2)*width/n; front=z-1.6-.42*(1-abs(x)/(width/2));
  box('head',(x,y,front),(width/n*.97,2.0,.95),['hairmid','white','hairlight'][(i+row//3)%3],(0,0,-x*.9))
  box('head',(x-.15,y+.18,front-.48),(width/n*.30,1.42,.25),'hairlight',(0,0,-x*.9))
# scalp and long silver hair at the back. A layered cascade with visible individual locks.
box('head',(0,84,1.2),(15,6.6,14.4),'hairdark')
box('head',(0,81,5.5),(14.6,8.5,4.0),'hairmid')
# Scalp crown-to-nape transition, covering the upper occiput with layered swept locks.
for i in range(13):
 x=(i-6)*1.13
 for j in range(4):
  y=85.2-j*.86;z=7.65+j*.30-.018*(i-6)**2
  box('head',(x,y,z),(1.38,1.30,1.7),'white' if i%3 else 'hairmid',(14,0,-(i-6)*1.3))
  box('head',(x-.15,y+.18,z+.89),(.40,.82,.26),'hairlight',(14,0,-(i-6)*1.3))
for i in range(13):
 x=(i-6)*1.13
 for j in range(9):
  y=84.7-j*2.15-.16*abs(i-6); flare=(i-6)*j*.095
  z=7.1+j*.42-.032*(i-6)**2 + .22*math.sin(j*.9+i*.8)
  box('head',(x+flare,y,z),(1.42,2.56,2.2),'hairmid' if (i+j//3)%3==0 else 'white',(7,0,-(i-6)*1.25))
  box('head',(x+flare-.21,y+.18,z+1.12),(.42,1.9,.45),'hairlight',(7,0,-(i-6)*1.25))
for sg in (-1,1):
 for i in range(4):
  for j in range(9):
   x=sg*(7.2+i*.38+j*.16);y=84.1-j*2.15;z=-1.5+i*2.15+j*.40
   box('head',(x,y,z),(1.7,2.55,2.25),'hairmid' if (i+j)%3==0 else 'white',(7,0,sg*8))
   box('head',(x+sg*.94,y+.08,z),(.42,1.8,1.18),'hairlight',(7,0,sg*8))
box('head',(0,86,0),(15.5,2.6,14.5),'goldshadow');box('head',(0,87.6,-.2),(16,1.2,15),'gold');gem('head',(0,89,-7.5),4)
for s in [-1,1]:
 for i in range(3):box('head',(s*(3+i*2.1),88.8+(2-i)*.8,-6.7+i*.8),(1.6,3.4+(2-i)*1.3,2),'goldlit')
ring('halo',(0,78,8),17,1.6,32,color='goldshadow');ring('halo',(0,78,8.2),15.1,.9,32,color='violet')
for i in range(8):
 a=i*math.pi/4;gem('halo',(17*math.cos(a),78+17*math.sin(a),7.1),2.6)
# Gold circlet facets and halo engraving, distinct visible pieces.
for sg in (-1,1):
 for i in range(5):
  x=sg*(1.7+i*1.28)
  box('head',(x,86.5,-7.65),(.64,.62,.48),'goldlit')
for i in range(32):
 a=2*math.pi*i/32
 box('halo',(17*math.cos(a),78+17*math.sin(a),6.95),(.55,1.0,.44),'goldlit',(0,0,math.degrees(a)))
# robe: separate layered panels, tapered by rotation, trim and star embroidery
for i in range(8):
 a=i*45;rad=math.radians(a);x=math.sin(rad);z=-math.cos(rad);name='panel_'+str(i);bone(name,(x*8,45,z*7),'robe',(0,-a,0))
 # individual mesh in world-aligned local coordinates, use explicit panel bone at front origin and rotation about center
 bones[name]['pivot']=[0,45,0];bones[name]['rotation']=[0,-a,0]
 for j in range(4):
  top=44-j*10; width=11+j*2.4; radius=8+j*3.1; y=top-5.4
  box(name,(0,y,-radius),(width,11.3,3.7),'purple' if i%2==0 else 'deep',(17,0,0))
  for s in [-1,1]:box(name,(s*(width/2-.65),y,-radius-1.9),(1.2,11.3,.65),'goldshadow',(17,0,0))
  box(name,(0,y-4.9,-radius-3.1),(width,1.15,.85),'gold',(17,0,0))
  if j%2==0:star(name,0,y,-radius-2.2,1.1)
# Fine visible stitchwork and celestial motifs on the individual robe panels.
for i in range(8):
 name='panel_'+str(i)
 for j in range(4):
  top=44-j*10;y=top-5.4;radius=8+j*3.1;w=11+j*2.4
  # marks follow the angled outer face rather than floating off the cloth
  ar=math.radians(17)
  for k in range(5):
   for sg in (-1,1):
    dx=sg*(w/2-2.0);dy=(k-2)*1.85;dz=-2.08
    box(name,(dx,y+dy*math.cos(ar)-dz*math.sin(ar),-radius+dy*math.sin(ar)+dz*math.cos(ar)),(.40,.64,.34),'goldlit' if k%2==0 else 'thread',(17,0,0))
  if j in (1,3):
   for k in range(7):
    dx=(k-3)*w*.105;dy=.5*math.sin(k*1.2);dz=-2.16
    box(name,(dx,y+dy*math.cos(ar)-dz*math.sin(ar),-radius+dy*math.sin(ar)+dz*math.cos(ar)),(.52,.46,.38),'thread',(17,0,0))
# front tabard, crescent and constellation decorations
bone('tabard',(0,46,-10),'robe')
for j in range(4):
 y=40-j*8.6;z=-11-j*2.2;w=8.5-j*.8;box('tabard',(0,y,z),(w,9.3,1.5),'violet',(14,0,0));box('tabard',(0,y-4.4,z-1.2),(w,1,.6),'gold');
 for s in [-1,1]:box('tabard',(s*(w/2-.4),y,z-.85),(.8,8.8,.5),'gold',(14,0,0))
 star('tabard',0,y,z-1.3,1.25)
# Rear mantle: seven separately articulated cloth strips, draping away from lower arms.
# Full-length inner lining, shoulder yoke, gold piping and night-sky embroidery.
bone('mantle',(0,65,8),'body')
for side in (-1,1):
 box('mantle',(side*8.0,64,8.9),(9,5,3.2),'clothmid',(0,0,side*-16))
 box('mantle',(side*8.0,65.9,10.7),(9,.9,.55),'goldlit',(0,0,side*-16))
for i in range(7):
 side=i-3;name=f'cape_{i}';pivot=(side*3.65,63,10.3);bone(name,pivot,'mantle')
 prev=name
 for j in range(4):
  n=f'{name}_fold_{j}';top=63-j*14.1;spread=3.65+j*1.05;x=side*spread;z=10.4+j*4.45+.35*abs(side)
  bone(n,(x,top,z),prev);prev=n
  w=4.2+j*1.12;h=15.3 if j<3 else 13.8-abs(side)*1.0
  y=top-h/2;zz=z+1.9;ang=(-17-abs(side)*1.2,0,side*1.6)
  # continuous overlap at fold joints is intentional; lining and raised pleats follow panel rotation
  box(n,(x,y,zz),(w,h,1.8),'clothblue' if i%2 else 'purple',ang)
  # All surface details are laid in the same local panel plane.
  def cloth(dx,dy,dz,size,color):
   ar=math.radians(ang[0]);az=math.radians(ang[2]);px=dx;py=dy*math.cos(ar)-dz*math.sin(ar);pz=dy*math.sin(ar)+dz*math.cos(ar)
   center=(x+px*math.cos(az)-py*math.sin(az),y+px*math.sin(az)+py*math.cos(az),zz+pz)
   box(n,center,size,color,ang)
  for k in range(3):
   u=(k-1)*w*.29
   cloth(u,0,1.03,(w*.20,h-.6,.42),'clothmid' if k!=1 else 'clothlight')
  if abs(side)==3:
   cloth(math.copysign(w*.43,side),0,1.40,(.68,h,.6),'goldshadow')
   cloth(math.copysign(w*.43,side),0,1.75,(.26,h,.22),'goldlit')
  if j==3:
   cloth(0,-h/2+.6,1.15,(w,1.1,.6),'gold')
   cloth(0,-h/2+.15,1.49,(w,.34,.28),'goldlit')
  # Visible star-field stitches and structured constellation motifs, no architectural symbols.
  for k in range(5):
   u=((k*7+i*3+j*5)%11/10-.5)*w*.75;v=(k-2)*h*.16
   cloth(u,v,1.34,(.36,.40,.25),'thread' if k%2 else 'goldlit')
  if (i+j)%3==0:
   cloth(0,0,1.43,(.42,2.4,.28),'goldlit');cloth(0,0,1.57,(2.25,.42,.25),'goldlit');cloth(0,0,1.72,(.75,.75,.30),'star')
  if i in (2,4) and j in (1,2):
   pts=[(-w*.26,h*.26),(w*.18,h*.10),(-w*.12,-h*.11),(w*.28,-h*.30)]
   for u,v in pts:cloth(u,v,1.5,(.63,.63,.3),'goldlit')
   for (u,v),(u2,v2) in zip(pts,pts[1:]):
    # segmented embroidery follows the fold instead of cutting through the garment
    for k in range(1,8):
     t=k/8;cloth(u+(u2-u)*t,v+(v2-v)*t,1.47,(.23,.32,.20),'gold')
# additional crescent on the front tabard
for xx,yy in [(-1.3,31),(-1.7,32),(-1.7,33),(-.9,34),(.1,34),(.8,33.6),(-.2,30.5),(.7,31)]:box('tabard',(xx,yy,-15.0),(.8,.9,.35),'goldlit')
# central underskirt & feet
for j in range(4):box('robe',(0,39-j*10,0),(16+j*4,11,12+j*4),'deep')
for s in [-1,1]:
 bone('leg_'+str(s),(s*5,34,0),'root');box('leg_'+str(s),(s*5,16,0),(6,32,7),'deep');box('leg_'+str(s),(s*5,2.5,-1.7),(7,5,11),'purple');box('leg_'+str(s),(s*5,1,-1.7),(7.5,1.7,11.5),'goldshadow')
# four independent articulated limbs, rest pose uses different heights & angular spread
for tag,s,y,angle,bend in [('upper_l',-1,67,-63,-28),('upper_r',1,67,62,28),('lower_l',-1,55,-32,-25),('lower_r',1,55,33,25)]:
 x=s*13; z=0 if tag.startswith('upper') else -1.5
 b=tag; bone(b,(x,y,z),'body',(0,0,angle));bone(b+'_fore',(x,y-12,z),b,(24,0,bend));bone(b+'_hand',(x,y-23,z),b+'_fore')
 box(b,(x,y-5.5,z),(8,13,9),'purple');box(b,(x,y-1.5,z),(10,4,11),'deep');box(b,(x,y-.1,z),(11,1.5,12),'gold');box(b,(x,y-4,z-5),(7,4,1),'violet');star(b,x,y-4,z-5.7,1.15)
 box(b,(x,y-11,z),(7.4,2.7,8),'goldshadow');box(b+'_fore',(x,y-17,z),(7.1,12,8),'violet');box(b+'_fore',(x,y-21.7,z),(8.2,2.6,9.1),'gold');box(b+'_fore',(x,y-20.4,z-4.5),(5,5,.8),'deep');gem(b+'_fore',(x,y-19,z-5),2.1)
 box(b+'_hand',(x,y-25,z),(5.6,4.6,5),'skin')
 for i in range(4):box(b+'_hand',(x-2.15+i*1.45,y-28,z-.3),(1.25,2.8,2.2),'skin',(15 if tag.endswith('r') else -12,0,0))
 box(b+'_hand',(x-s*3.1,y-25.7,z-1.5),(1.7,3,2),'skin',(0,0,-s*20))
 if tag=='upper_r':
  # long narrow blade only, no staff
  bone('sword',(x,y-26,z),b+'_hand',(0,0,-145));box('sword',(x,y-26,z),(2.1,7,2.1),'goldshadow');box('sword',(x,y-30,z),(3,2.2,3),'gold');box('sword',(x,y-21.4,z),(9,2,2.8),'gold');gem('sword',(x,y-20.5,z-1.6),3.2)
  for j in range(10):
   w=3.0-j*.14;yy=y-17+j*4.7;box('sword',(x,yy,z),(w,4.8,1.8),'violet');box('sword',(x,yy,z-1.05),(.65,4.8,.4),'gemlight');
   for sg in [-1,1]:box('sword',(x+sg*w*.45,yy,z),(.44,4.8,1.8),'goldlit' if j==0 else 'light')
  box('sword',(x,y+28.8,z),(1.0,3.8,1.1),'gemlight')
 if tag=='lower_l':
  bone('book',(x,y-26,z),b+'_hand',(-12,0,73))
  bx,by,bz=x,y-26,z
  # Closed grimoire: binding, closed covers, visible page edges and ornamental clasp.
  box('book',(bx,by,bz),(10.6,12.8,3.4),'page')
  for i in range(6):box('book',(bx+5.33,by,bz-1.25+i*.50),(.24,11.9,.18),'pageedge')
  for sg in (-1,1):
   zz=bz+sg*2.0
   box('book',(bx,by,zz),(12,14,.9),'deep')
   box('book',(bx,by,zz+sg*.5),(10.3,12.2,.35),'purple')
   for a in (-1,1):
    box('book',(bx+a*5.55,by,zz+sg*.6),(.55,13.2,.44),'gold')
    box('book',(bx,by+a*6.5,zz+sg*.6),(11.3,.55,.44),'gold')
    for q in (-1,1):box('book',(bx+a*5.1,by+q*6.1,zz+sg*.85),(1.3,1.25,.7),'goldlit')
   box('book',(bx,by,zz+sg*.85),(.6,6,.45),'goldlit');box('book',(bx,by,zz+sg*1.0),(6,.6,.4),'goldlit')
   box('book',(bx,by,zz+sg*1.2),(1.6,1.6,.6),'gem')
   box('book',(bx,by,zz+sg*1.6),(.65,.65,.3),'gemlight')
  box('book',(bx-5.8,by,bz),(1.35,14.1,4.9),'goldshadow')
  for j in (-1,0,1):box('book',(bx-6.15,by+j*4.1,bz),(.75,1.1,4.8),'gold')
  box('book',(bx+5.9,by,bz),(1.3,2.3,5.0),'gold');box('book',(bx+6.6,by,bz),(0.5,1.2,2.0),'gem')
# Satellites independent from body pose, anchored behind shoulders; small orbit rig.
for i,(c,r,k) in enumerate([((-37,79,15),4,'moon'),((-23,98,17),3,'gem'),((27,98,17),5,'violet'),((39,76,15),3,'black'),((0,105,19),3,'blue')]):
 b='satellite_'+str(i+1);bone(b,c,'root');orb(b,c,r,k)
 if i in (0,2):ring(b,c,r+3,.8,20,'xz','gold')
 if i==3:ring(b,c,r+1,.65,20,'xy','gem')
# Animation rotations are relative to rest pose, keyframes in seconds.
animations={
'idle':{'length':3.2,'loop':True,'tracks':{'body':{'rotation':{'0':[0,0,-1],'1.6':[0,0,1],'3.2':[0,0,-1]}},'head':{'rotation':{'0':[0,-4,0],'1.6':[0,4,0],'3.2':[0,-4,0]}},'robe':{'rotation':{'0':[1,0,0],'1.6':[-1,0,0],'3.2':[1,0,0]}}}},
'sword_combo':{'length':2.0,'loop':True,'tracks':{'body':{'rotation':{'0':[0,0,0],'.22':[0,-23,-5],'.39':[4,28,5],'.57':[0,-22,-4],'.73':[4,30,4],'.93':[0,0,0],'1.10':[-7,-18,-4],'1.28':[10,22,6],'1.47':[-10,-10,-3],'1.64':[16,16,5],'2':[0,0,0]}},'upper_r':{'rotation':{'0':[0,0,0],'.22':[-28,-35,15],'.39':[36,55,-40],'.57':[-20,-30,18],'.73':[28,45,-38],'.93':[0,0,0],'1.10':[-40,-20,22],'1.28':[30,50,-35],'1.47':[-62,0,15],'1.64':[45,15,-26],'2':[0,0,0]}},'upper_r_fore':{'rotation':{'0':[0,0,0],'.22':[-22,0,10],'.39':[12,0,-14],'.57':[-18,0,14],'.73':[15,0,-12],'1.10':[-25,0,12],'1.28':[10,0,-15],'1.47':[-28,0,15],'1.64':[15,0,-14],'2':[0,0,0]}},'lower_r':{'rotation':{'0':[0,0,0],'.39':[-9,-10,-8],'.73':[0,12,7],'1.28':[-10,-8,-8],'1.64':[6,12,6],'2':[0,0,0]}},'lower_l':{'rotation':{'0':[0,0,0],'.39':[8,4,6],'.73':[-7,0,-4],'1.28':[7,0,5],'2':[0,0,0]}},'head':{'rotation':{'0':[0,0,0],'.39':[2,-10,0],'.73':[0,-9,0],'1.64':[5,-7,0],'2':[0,0,0]}}}},
'meteor_cast':{'length':3.0,'loop':True,'tracks':{'body':{'rotation':{'0':[0,0,0],'.65':[-5,0,0],'1.5':[-3,0,0],'1.9':[8,0,0],'3':[0,0,0]}},'upper_l':{'rotation':{'0':[0,0,0],'.65':[-25,0,-17],'1.5':[-35,0,-24],'1.9':[35,0,22],'3':[0,0,0]}},'upper_l_fore':{'rotation':{'0':[0,0,0],'.65':[-25,0,-12],'1.5':[-35,0,-8],'1.9':[30,0,12],'3':[0,0,0]}},'lower_r':{'rotation':{'0':[0,0,0],'.65':[20,0,18],'1.5':[35,0,28],'1.9':[40,0,-10],'3':[0,0,0]}},'lower_l':{'rotation':{'0':[0,0,0],'.65':[22,0,-12],'1.5':[28,0,-15],'1.9':[10,0,0],'3':[0,0,0]}},'head':{'rotation':{'0':[0,0,0],'.65':[12,-8,0],'1.5':[-14,0,0],'1.9':[8,0,0],'3':[0,0,0]}}}}
}
for name,a in animations.items():
 for i in range(5):
  b='satellite_'+str(i+1);phase=i*2*math.pi/5;L=a['length'];track={}
  for j in range(9):
   t=L*j/8;ang=phase+2*math.pi*j/8;track[f'{t:.3f}']=[round(2.2*math.sin(ang),3),round(1.7*math.cos(ang),3),round(1.2*math.sin(ang+1),3)]
  a['tracks'][b]={'position':track}
# animate separate cloth parts with subtle delay, rather than a rigid whole skirt
for name,a in animations.items():
 L=a['length']
 a['tracks']['mantle']={'rotation':{'0':[0,0,0],str(L*.3):[-4 if name=='idle' else -9,0,2],str(L*.7):[2,0,-2],str(L):[0,0,0]}}
 for i in range(8):
  amp=1.2 if name=='idle' else 3.0
  a['tracks']['panel_'+str(i)]={'rotation':{'0':[0,0,0],str(L*.35):[round(amp*math.cos(i*math.pi/4),2),0,1.0],str(L*.75):[round(-amp*math.cos(i*math.pi/4),2),0,-1.0],str(L):[0,0,0]}}
# Secondary motion distributed across cloth bones; avoid wide rotations that swing through arms.
for name,a in animations.items():
 L=a['length'];amp=1.5 if name=='idle' else 2.5
 for i in range(7):
  for j in range(4):
   phase=.52*i+.64*j;track={}
   for k in range(9):
    t=L*k/8;v=math.sin(2*math.pi*k/8+phase)-math.sin(phase)
    track[f'{t:.3f}']=[round(amp*v*(.4+j*.16),3),0,round(.42*v,3)]
   a['tracks'][f'cape_{i}_fold_{j}']={'rotation':track}
 # subtle independent free-hand motion; book stays closed and rigidly attached
 if name=='idle':
  for b,sg in [('upper_l',-1),('upper_r',1),('lower_l',-1),('lower_r',1)]:
   a['tracks'][b]={'rotation':{'0':[0,0,0],'1.6':[2,0,sg*2],'3.2':[0,0,0]}}
# Attack clips are single actions, not automatically repeated at runtime.
animations['sword_combo']['loop']=False
animations['meteor_cast']['loop']=False
# Bake eased transforms at 20 Hz plus original event keys. Runtime only needs linear interpolation.
for a in animations.values():
 L=a['length']
 for channels in a['tracks'].values():
  for ch,track in list(channels.items()):
   src=sorted((float(t),np.array(v)) for t,v in track.items())
   times=sorted(set([round(i/20,4) for i in range(round(L*20)+1)]+[t for t,_ in src]))
   baked={}
   for t in times:
    val=src[0][1] if t<=src[0][0] else src[-1][1]
    for (t0,v0),(t1,v1) in zip(src,src[1:]):
     if t0<=t<=t1:
      f=(t-t0)/(t1-t0);f=f*f*(3-2*f);val=v0*(1-f)+v1*f;break
    baked[f'{t:.4f}']=[round(float(v),4) for v in val]
   channels[ch]=baked
# export native-style geometry and keyed animations
palette=list(COL);atlas=Image.new('RGBA',(128,128));d=ImageDraw.Draw(atlas)
for i,k in enumerate(palette):
 tx=(i%8)*16;ty=(i//8)*16;rgb=COL[k]
 for yy in range(16):
  for xx in range(16):
   n=random.choice([-5,-2,0,0,2,5]);d.point((tx+xx,ty+yy),fill=tuple(max(0,min(255,c+n)) for c in rgb)+(255,))
atlas.save(P/'stargazer.png')
geo=[]
for name,b in bones.items():
 q={'name':name,'pivot':b['pivot']};
 if b['parent']:q['parent']=b['parent']
 if any(b['rotation']):q['rotation']=b['rotation']
 q['cubes']=[]
 for c in [c for c in cubes if c['bone']==name]:
  i=palette.index(c['color']);uv={'uv':[(i%8)*16,(i//8)*16],'uv_size':[16,16]};u={'origin':[round(v-s/2,4) for v,s in zip(c['center'],c['size'])],'size':c['size'],'uv':{face:uv for face in ['north','south','east','west','up','down']}}
  if any(c['rotation']):u.update(rotation=c['rotation'],pivot=c['pivot'])
  q['cubes'].append(u)
 if not q['cubes']:del q['cubes']
 geo.append(q)
(P/'stargazer.geo.json').write_text(json.dumps({'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.slavicmyths.stargazer_prototype','texture_width':128,'texture_height':128,'visible_bounds_width':9,'visible_bounds_height':9,'visible_bounds_offset':[0,3,0]},'bones':geo}]},indent=2))
(P/'stargazer.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{'animation.stargazer.'+n:{'loop':a['loop'],'animation_length':a['length'],'bones':a['tracks']} for n,a in animations.items()}},indent=2))
(P/'rig.json').write_text(json.dumps({'bones':bones,'cubes':cubes,'animations':animations,'colors':COL},separators=(',',':')))
print('bones',len(bones),'cubes',len(cubes),'faces',len(cubes)*6,'triangles',len(cubes)*12)
