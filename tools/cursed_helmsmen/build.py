"""Cursed helmsmen: authored cuboid rigs, 16 units/block, front = -Z."""
import json, math, random, pathlib
from collections import Counter
from refine import refine
OUT=pathlib.Path(__file__).parent
COL=dict(skin='#929b91',shade='#5e706a',bone='#c0c5ae',black='#202c28',mouth='#242623',eye='#75ffc4',hair='#bdc5be',hairdark='#7b8985',hairlight='#e1e2d4',coat='#263f37',coat2='#364e41',coat3='#1b302c',moss='#53673c',weed='#6f783d',gold='#9b8754',goldlight='#b8a16b',goldshadow='#635b3e',leather='#473d32',boot='#303a34',metal='#617774',edge='#a2b9ae',rust='#77594b',rope='#94825c',ropedark='#65583f',shell='#bfb9a0',shellshade='#8c8a73',coral='#9b5b4e',coral2='#b67c65',wood='#4b3b2b',glass='#367965',glow='#76ffd0')

def build(female):
 rng=random.Random(53+female); B={}; C=[]
 def bone(n,p,parent=None): B[n]={'pivot':list(p),'parent':parent,'rotation':[0,0,0]};return n
 def box(b,c,s,k,r=(0,0,0)):
  assert min(s)>0
  C.append(dict(bone=b,center=list(c),size=list(s),color=k,rotation=list(r),pivot=list(c)))
 def line(b,a,c,w,k,d=None):
  dx,dy,dz=[c[i]-a[i] for i in range(3)];length=math.sqrt(dx*dx+dy*dy+dz*dz)
  if length<.001:return
  # Local +Y along segment, Euler Rz Ry Rx.
  rx=math.degrees(math.asin(dz/length));rz=math.degrees(math.atan2(-dx,dy));box(b,tuple((a[i]+c[i])/2 for i in range(3)),(w,length+.10,d or w),k,(rx,0,rz))
 def ring(b,c,r,w,k,plane='xy',n=8):
  for i in range(n):
   a=math.tau*i/n;d=math.tau*(i+1)/n
   def pt(t):return (c[0]+r*math.cos(t),c[1]+r*math.sin(t),c[2]) if plane=='xy' else (c[0],c[1]+r*math.cos(t),c[2]+r*math.sin(t))
   line(b,pt(a),pt(d),w,k)
 def barnacle(b,c,r):
  box(b,c,(r*1.65,r*1.65,.40),'shellshade');ring(b,(c[0],c[1],c[2]-.30),r*.62,r*.40,'shell',n=6)
  box(b,(c[0],c[1],c[2]-.29),(r*.55,r*.55,.18),'black')
 def coral(b,c,h):
  x,y,z=c;line(b,c,(x,y+h,z),.42,'coral');
  for side in (-1,1):
   a=(x,y+h*.38,z);d=(x+side*h*.43,y+h*.68,z-.18);e=(d[0],y+h*.96,z-.22)
   line(b,a,d,.37,'coral');line(b,d,e,.31,'coral2');line(b,e,(e[0]+side*.31,e[1]+.35,e[2]),.24,'coral2')
 def fringe(b,x,y,z,n,length):
  for i in range(n):
   xx=x+(i-(n-1)/2)*.36;ll=length*(.45+rng.random()*.55)
   line(b,(xx,y,z),(xx+rng.uniform(-.17,.17),y-ll,z+.13),.34,rng.choice(['moss','weed','coat2']),.23)
 bone('root',(0,0,0));bone('hips',(0,15,0),'root');bone('body',(0,17,0),'hips');bone('head',(0,28,0),'body');bone('jaw',(0,27,-2),'head')
 # Player-scale skeleton, chunky head and two-segment articulated limbs.
 box('hips',(0,15,0),(7.2,3.8,4.2),'leather');box('body',(0,22.0,0),(8.2 if not female else 7.1,10.4,4.6),'coat3');box('body',(0,27.3,0),(3.3,2.4,3.2),'skin')
 box('head',(0,31.0,0),(7.5,7.4,7.0),'skin');box('head',(0,30.0,-3.45),(6.1,4.4,.75),'bone' if not female else 'skin')
 for s in (-1,1):
  box('head',(s*1.87,31.35,-3.83),(2.65,1.65,.28),'black');box('head',(s*1.87,31.34,-4.0),(1.3,.72,.18),'eye');box('head',(s*1.87,32.35,-3.8),(2.8,.43,.45),'shade',(0,0,s*9));box('head',(s*2.85,29.8,-3.74),(1.1,.9,.42),'shade');box('head',(s*3.86,30.2,.25),(.48,1.7,1.5),'skin')
 box('head',(0,30.15,-3.93),(.8,1.0,.62),'shade')
 if female:box('head',(0,28.85,-3.88),(1.65,.28,.16),'shade')
 else:
  box('head',(0,28.65,-3.88),(3.45,1.8,.25),'mouth');box('jaw',(0,27.7,-3.4),(4.1,.82,1.5),'bone')
  for i in range(5):box('head',((i-2)*.61,29.28,-4.05),(.39,.64,.27),'bone')
  for i in range(4):box('jaw',((i-1.5)*.62,28.04,-4.05),(.42,.52,.24),'bone')
 # Surface pixels are low-relief face patches, not an enlarged realistic head.
 for i in range(28):
  x=rng.uniform(-3.1,3.1);y=rng.uniform(29.3,33.6)
  if y<32.3 and abs(x)<3:continue
  box('head',(x,y,-3.55),(rng.choice([.42,.65]),.42,.10),rng.choice(['skin','shade','bone']))
 box('head',(0,34.4,.2),(7.9,1.8,7.4),'hairdark');box('head',(0,31.1,3.3),(7.7,6.6,1.5),'hairdark')
 for i in range(11):
  x=(i-5)*.68; front=i in (0,1,9,10);z=-3.7 if front else 3.65
  length=(7.1 if female else 3.9)+rng.uniform(-1,1)
  if front:length+=1.3
  parent='head'
  for j in range(4 if female else 3):
   y=33.5-j*length/(4 if female else 3);n=bone(f'hair_{i}_{j}',(x,y,z),parent);parent=n
   xx=x+math.copysign(j*.10,x or 1);zz=z+(j*.14 if not front else -j*.08)
   box(n,(xx,y-.6,zz),(.77,length/(4 if female else 3)+.28,.92),rng.choice(['hair','hairlight','hairdark']))
   box(n,(xx-.16,y-.6,zz+(-.49 if front else .49)),(.23,length/(4 if female else 3),.12),'hairlight')
 # Coat and lapels.
 for s in (-1,1):
  box('body',(s*2.85,22.4,-2.62),(2.7,9.3,.95),'coat',(0,0,s*-7));line('body',(s*3.0,26.8,-3.2),(s*1.2,20.0,-3.2),.36,'gold');box('body',(s*3.4,26.6,-.2),(1.45,3.1,4.7),'coat2',(0,0,s*12))
  for i in range(4):box('body',(s*2.1,24.5-i*1.65,-3.12),(.45,.46,.25),'goldlight')
 if not female:
  box('body',(0,23,-2.48),(3.2,7.2,.45),'shade')
  for j in range(4):
   for s in (-1,1):line('body',(s*.23,25-j*1.45,-2.83),(s*1.45,24.5-j*1.45,-2.85),.47,'bone')
 else:
  box('body',(0,23.1,-2.55),(2.2,6.6,.6),'coat2');line('body',(0,26.4,-2.94),(0,20.2,-2.94),.25,'gold')
 box('hips',(0,17.1,0),(8.15,1.55,5.1),'leather');box('hips',(0,17.1,-2.65),(2.2,1.9,.45),'gold');box('hips',(0,17.1,-2.94),(1.25,1.0,.19),'black')
 for s,side in [(-1,'R'),(1,'L')]:
  ax=s*(5.6 if not female else 5.0);arm=bone(side+'_arm',(ax,26,0),'body');el=bone(side+'_forearm',(ax,21,0),arm);hand=bone(side+'_hand',(ax,16.9,0),el)
  box(arm,(ax,23.5,0),(3.6,5.3,3.8),'coat');box(el,(ax,19.2,0),(3.15,4.6,3.4),'skin' if not female else 'coat2');box(el,(ax,18.1,0),(3.55,2.0,3.65),'leather');box(el,(ax,18.9,0),(3.6,.35,3.7),'goldshadow');box(hand,(ax,16.2,0),(3,2.5,3.1),'skin')
  box(arm,(ax,26.3,0),(4.2,1.7,4.8),'coat2');box(arm,(ax,26.6,0),(4.4,.48,5),'gold')
  for i in range(7):box(arm,(ax+(i-3)*.52,25.25,-2.25),(.38,1.7+(i%2)*.35,.60),'goldlight' if i%2 else 'gold')
  fringe(arm,ax,24.9,-2.25,8,2.8)
  lx=s*2.18;leg=bone(side+'_thigh',(lx,15,0),'hips');shin=bone(side+'_shin',(lx,8,0),leg);foot=bone(side+'_foot',(lx,2,0),shin)
  box(leg,(lx,11.4,0),(3.65,7.4,4),'coat3');box(shin,(lx,5.1,0),(3.65,6.1,3.9),'boot');box(foot,(lx,1.6,-.55),(3.75,3.2,5.0),'boot');box(shin,(lx,7.1,0),(4.05,1.25,4.35),'goldshadow');box(shin,(lx,4.9,-2.04),(2.9,2.4,.48),'coat3')
  for j in range(3):box(shin,(lx,6.7-j*1.55,-2.39),(1.1,.35,.28),'goldshadow')
  for j in range(3):barnacle(shin,(lx+(j-1)*.86,3.3+(j%2)*.9,-2.35),.53)
 # Articulated torn coat: narrow vertical panels with staggered, not flat, silhouettes.
 for i in range(14):
  a=math.tau*i/14; sx,sz=math.sin(a),math.cos(a)
  if sz<-.65 and abs(sx)<.55:continue
  n=bone('coat_panel_'+str(i),(sx*4.0,17,sz*2.55),'hips');parent=n;length=rng.uniform(10.3,15.2) if female else rng.uniform(9.4,13.8)
  for j in range(5):
   y=16.5-(j+.5)*length/5;rx=4.2+j*.25;rz=2.7+j*.20;x=sx*rx;z=sz*rz
   n=bone(f'coat_{i}_{j}',(x,y+length/10,z),parent);parent=n
   w=2.05 if j<4 else rng.uniform(.72,1.7);h=length/5+.3
   box(n,(x,y,z),(w,h,.64),rng.choice(['coat','coat2','coat3']),(0,math.degrees(a),0))
   box(n,(x+sx*.36,y,z+sz*.36),(w*.23,h*.93,.15),'moss' if i%3==0 else 'coat2',(0,math.degrees(a),0))
   if j==4:fringe(n,x,y-h/2,z,3,1.0)
 # Ragged split lapels extend down the front without hiding both legs.
 for side in (-1,1):
  n=bone('front_coat_'+str(side),(side*2.5,16.3,-2.5),'hips')
  for j in range(5):
   x=side*(2.5+j*.29);y=15.4-j*2.15;z=-2.7-j*.08
   box(n,(x,y,z),(1.85-j*.15,2.4,.62),'coat' if j%2 else 'coat2',(0,0,side*3))
   box(n,(x-side*.66,y,z-.33),(.27,2.1,.20),'moss')
   if j==4:fringe(n,x,y-1.0,z-.2,4,1.5)
 # Distinct headwear and marine ornaments.
 if not female:
  box('head',(0,35.9,0),(9.9,2.3,8.0),'black');box('head',(0,36.4,-3.9),(12.4,2.1,1.15),'coat3')
  for s in (-1,1):
   for j in range(5):
    xx=s*(1+j*1.08);yy=36.4+abs(j-2)*.40;box('head',(xx,yy,-4.45),(1.25,1.8,.85),'black');box('head',(xx,yy+.98,-4.5),(1.27,.36,1),'gold')
  coral('head',(-3.7,37.3,-1.7),2.1);coral('R_arm',(-6.3,27.1,-1.2),2.6)
  for i in range(6):barnacle('head',(-4.3+i*.72,35.9+(i%2)*.55,-5.0),.48)
  fringe('head',-3.5,35.4,-4.6,7,2.8)
  for j in range(9):
   c=(-3.7+j*.68,26.1-j*.62,-3.15);line('body',c,(c[0]+.72,c[1]-.65,c[2]),.62,'rope');box('body',(c[0],c[1],c[2]-.36),(.47,.35,.12),'ropedark',(0,0,-40))
  for j in range(7):ring('body',(-.5+j*.16,22.3-j*1.18,-3.65),.58,.22,'metal','xy' if j%2==0 else 'yz')
 else:
  box('head',(0,35.05,.55),(9.15,1.7,8.6),'coat3');box('head',(0,32.0,3.95),(9.0,6.7,1.5),'coat');
  for s in (-1,1):
   box('head',(s*4.1,32.5,-.05),(1.7,6.5,7.7),'coat',(0,0,s*7));line('head',(s*4.25,34.9,-3.97),(s*4.55,29.6,-4.1),.38,'goldshadow');fringe('head',s*4.2,29.4,-3.4,4,2.4)
  for j in range(3):barnacle('head',(-3.6+j*.68,34.0+(j%2)*.65,-4.15),.62)
  wheel=bone('wheel',(0,25.4,4.0),'body');ring(wheel,(0,25.4,4.25),4.3,.66,'wood',n=12)
  for j in range(8):
   a=math.tau*j/8;line(wheel,(0,25.4,4.25),(5.15*math.cos(a),25.4+5.15*math.sin(a),4.25),.57,'wood')
  box(wheel,(0,25.4,4.6),(1.9,1.9,1.1),'goldshadow')
 # Decorative shells/seaweed across coat and limbs.
 for s,side in [(-1,'R'),(1,'L')]:
  ax=s*(5.6 if not female else 5.0)
  for j in range(5 if not female else 3):barnacle(side+'_forearm',(ax+(j%2-.5)*1.0,19.1-j*.48,-1.88),.43)
  fringe(side+'_forearm',ax,18.0,-1.9,5,1.7)
  for j in range(4):barnacle('hips',(s*(3.25+j*.12),15.4-j*.7,-2.7),.45)
 # Weapons: separately detachable bones at the hand grip.
 if not female:
  for side,length,width in [('R',13.5,2.4),('L',6.3,1.1)]:
   ax=(-1 if side=='R' else 1)*5.6;n=bone('sabre' if side=='R' else 'dirk',(ax,16.2,-.25),side+'_hand')
   box(n,(ax,15.9,-.35),(.8,3.0,.8),'leather');box(n,(ax,14.4,-.35),(width+1.6,.62,1.2),'goldshadow');box(n,(ax,17.45,-.35),(1.25,.62,1.1),'gold')
   for j in range(14 if side=='R' else 7):
    count=14 if side=='R' else 7;t=(j+.5)/count;xx=ax-(3.4 if side=='R' else -.4)*t*t;y=14.1-t*length;w=width*(1-.82*t**3);z=-.35
    box(n,(xx,y,z),(w,length/count+.23,.62),'metal',(0,0,-t*19 if side=='R' else 0));box(n,(xx-w*.46,y,z-.18),(.25,length/count+.22,.35),'edge',(0,0,-t*19 if side=='R' else 0))
   if side=='R':coral(n,(ax-.3,9.3,-.6),1.3);barnacle(n,(ax-.8,7.8,-.72),.55);fringe(n,ax-.6,8.4,-.7,4,2.5)
 else:
  # Throwing harpoon (not a crossbow): shaft, wrapped grip, multi-barbed head.
  n=bone('harpoon',(-5,16.2,0),'R_hand');a=(-5,4,-.6);b=(-5,32.1,-.6);line(n,a,b,.65,'wood');line(n,(-5,13,-.6),(-5,19,-.6),.85,'rope')
  for j in range(9):box(n,(-5,13.2+j*.63,-.99),(.91,.18,.20),'ropedark',(0,0,-15))
  line(n,(-5,30.8,-.6),(-5,35.2,-.6),.81,'metal')
  for s in (-1,1):line(n,(-5,34.3,-.6),(-5+s*2.15,30.8,-.6),.55,'edge');line(n,(-5+s*2.15,30.8,-.6),(-5+s*.9,31.2,-.6),.43,'metal')
  box(n,(-5,35.35,-.6),(.35,.8,.42),'glow');ring(n,(-5,5.0,-.6),.8,.27,'metal')
  n=bone('lantern',(4.0,15.5,-2.0),'hips');box(n,(4,11.9,-3.1),(1.8,2.7,1.7),'glass');box(n,(4,11.9,-3.2),(1.25,2.4,1.45),'glow');box(n,(4,11.9,-3.98),(.75,2.1,.3),'glow')
  for x in (2.55,5.45):
   for z in (-4.5,-1.7):box(n,(x,11.9,z),(.34,4.0,.34),'goldshadow')
  for y in (9.85,13.9):box(n,(4,y,-3.1),(3.3,.48,3.15),'goldshadow')
  ring(n,(4,14.65,-3.1),.76,.24,'metal');line(n,(4,15.4,-3.1),(4,16.8,-2.45),.35,'metal')
  fringe(n,4,9.55,-4.3,5,1.2)
 # Relief pixels on exposed clothing and boots; no hidden filler cubes.
 for j in range(22):
  side=rng.choice([-1,1]);x=side*rng.uniform(1.7,3.8);y=rng.uniform(19.2,25.9)
  box('body',(x,y,-3.04),(.32+rng.random()*.42,.29+rng.random()*.5,.13),rng.choice(['coat2','moss','coat3']))
 for i in range(14):
  a=math.tau*i/14;sx,sz=math.sin(a),math.cos(a)
  for j in range(5):
   n=f'coat_{i}_{j}'
   if n not in B:continue
   cs=[c for c in C if c['bone']==n and c['color'] in ('coat','coat2','coat3')]
   if not cs:continue
   c=cs[0];x,y,z=c['center'];w,h,d=c['size']
   for k in range(4):
    tang=rng.uniform(-w*.36,w*.36);yy=y+rng.uniform(-h*.36,h*.36)
    box(n,(x+sx*.36+sz*tang,yy,z+sz*.36-sx*tang),(.33,.40,.13),rng.choice(['moss','coat2','coat3','weed']),(0,math.degrees(a),0))
 for side,s in [('R',-1),('L',1)]:
  for j in range(13):
   x=s*2+rng.uniform(-1.5,1.5);y=rng.uniform(.8,6.0)
   n=side+('_foot' if y<3 else '_shin');z=-3.05 if y<3 else -2.04
   box(n,(x,y,z),(.46,.43,.11),rng.choice(['coat2','moss','boot','goldshadow']))
 if female:
  # More asymmetric long locks and layered hood edge.
  for side in (-1,1):
   for i in range(3):
    x=side*(2.5+i*.63);z=-3.78+i*.15;y=33.2-i*.47
    n=bone(f'frontlock_{side}_{i}',(x,y,z),'head')
    for j in range(4):
     yy=y-j*1.72;xx=x+side*j*.14;box(n,(xx,yy-.5,z),(.68,1.85,.85),'hair' if (j+i)%2 else 'hairlight')
   for j in range(6):
    x=side*(4.25+.17*j);y=34.9-j*.86;box('head',(x,y,-4.05),(.58,.93,.49),'goldshadow' if j%2 else 'coat2')
  for j in range(5):barnacle('hips',(2.8+j*.14,13.2-j*.68,-3.12),.44)
 else:
  # Side wings of a battered tricorn, stepped upward at the ends.
  for side in (-1,1):
   for j in range(5):
    x=side*(4.15+j*.31);y=35.8+j*.36;z=-1.9+j*.63
    box('head',(x,y,z),(1.05,1.75,1.30),'coat3');box('head',(x,y+.86,z),(1.08,.32,1.34),'goldshadow')
  for j in range(12):
   x=-4.5+rng.random()*8.9;y=35.9+rng.random()*.8;box('head',(x,y,-4.92),(.42,.38,.13),rng.choice(['moss','coat2','goldshadow']))
 # Scale BODY + headwear to chosen full height; weapons are independent but scale with rig.
 refine(female,B,C,bone,box,line)
 # Weapons are gripped across the palm; blade/handle axis perpendicular to forearm.
 if not female:
  for n in ('sabre','dirk'):B[n]['rotation']=[90,0,0]
 scale=(31.2 if female else 36.8)/(36.0 if female else 40.1)
 for b in B.values():b['pivot']=[round(v*scale,4) for v in b['pivot']]
 for c in C:
  for k in ('center','size','pivot'):c[k]=[round(v*scale,4) for v in c[k]]
 return dict(format_version=1,units_per_block=16,colors=COL,bones=B,cubes=C,metadata={'height_blocks':1.95 if female else 2.3,'front':'-Z','prototype':False,'weapon_bones':['harpoon','lantern'] if female else ['sabre','dirk'],'preview_pose':({'R_arm':[18,0,-22],'R_forearm':[20,0,0],'harpoon':[-38,0,42],'L_arm':[-9,0,9],'L_forearm':[-15,0,0]} if female else {'R_arm':[-9,0,-11],'L_arm':[-12,0,10],'L_forearm':[-18,0,0],'sabre':[0,0,-7]}),'parry_design':None if female else {'guard_ticks':24,'cooldown_ticks':180,'frontal_only':True,'telegraph_ticks':8,'counterattack_optional':True}})

if __name__=='__main__':
 for female,name in [(False,'captain'),(True,'navigator')]:
  rig=build(female);(OUT/(name+'.json')).write_text(json.dumps(rig,separators=(',',':')))
  print(name,len(rig['bones']),len(rig['cubes']),len(rig['cubes'])*12,'triangles')
