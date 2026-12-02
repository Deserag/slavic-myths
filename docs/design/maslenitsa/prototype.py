"""Maslenitsa #551: cuboid-only prototype, shared hierarchical rig. Units: 16/block."""
import math, json, pathlib
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d.art3d import Poly3DCollection
from matplotlib.colors import to_rgb
from PIL import Image

OUT=pathlib.Path(__file__).parent
B={}; C=[]
FACES=((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3))
UNIT=np.array([[x,y,z] for x in (-.5,.5) for y in (-.5,.5) for z in (-.5,.5)])
def bone(n,p,xyz): B[n]=(p,np.array(xyz,float)); return n
def box(b,x,y,z,w,h,d,c,ry=0): C.append((b,np.array([x,y,z]),np.array([w,h,d]),c,ry))
def rot(x=0,y=0,z=0):
    x,y,z=np.radians([x,y,z]); a,b,c=np.cos([x,y,z]); u,v,w=np.sin([x,y,z])
    return np.array([[c,-w,0],[w,c,0],[0,0,1]])@np.array([[b,0,v],[0,1,0],[-v,0,b]])@np.array([[1,0,0],[0,a,-u],[0,u,a]])
def model(form=1,clothed=True):
    B.clear();C.clear()
    skin=['#d9b78a','#815141','#3a343b'][form-1]; shade=['#ba9264','#5b382e','#29262d'][form-1]
    red=['#a72c2e','#692529','#4a3339'][form-1]; light=['#d54736','#a33d2a','#73504a'][form-1]
    white=['#e8dbc1','#a18c72','#645b56'][form-1]; gold=['#dab153','#f5a441','#ef8b38'][form-1]
    hair=['#bd8b46','#7d492e','#39343e'][form-1]; hi=['#e5bf75','#e78e41','#71534c'][form-1]
    bone('root',None,(0,0,0));bone('pelvis','root',(0,52,0));bone('spine','pelvis',(0,60,0));bone('spine_mid','spine',(0,65,0));bone('chest','spine_mid',(0,70,0));bone('neck','chest',(0,85,0));bone('head','neck',(0,90,0));bone('jaw','head',(0,93,0))
    for y,w,d,b in [(52,21,13,'pelvis'),(57,18,12,'pelvis'),(62,15,10,'spine'),(67,17,11,'spine_mid'),(72,21,13,'chest'),(78,24,14,'chest'),(82,22,12,'chest')]:box(b,0,y,0,w,5.5,d,skin if not clothed else red)
    if not clothed:
        box('chest',0,77,5.2,17.5,6.8,5.5,skin);box('chest',0,72.7,4.7,15.3,3.8,4.5,skin)
        box('pelvis',0,51,-3.9,19.5,7.1,7,skin)
    box('neck',0,87,0,5.5,6,5.7,skin)
    for y,w,d in [(91,8,8),(94,11,10),(98,12.5,11),(102,11.5,10)]:box('jaw' if y==91 else 'head',0,y,0,w,4.2,d,skin)
    box('head',0,96,5.8,1.5,3.4,1.6,shade);box('jaw',0,92.5,4.95,4,0.65,.5,'#863d36' if form==1 else gold)
    for s in (-1,1):
        eye=bone('eye'+str(s),'head',(s*3,98,5.6));lid=bone('lid'+str(s),'head',(s*3,99,5.9));
        box('head',s*3,98,5.65,3.4,1.85,.45,'#3b2928');box('head',s*3,98,5.98,2.1,1.25,.25,'#f3d9a1' if form==1 else '#fff0b0');box(eye,s*3,98,6.17,.85,1.25,.2,gold);box(lid,s*3,100,5.4,3.6,.6,.5,shade);box('head',s*6.4,96,0,1.1,3,2.1,skin)
        n='L' if s<0 else 'R';cl=bone(n+'cl','chest',(s*7,82,0));up=bone(n+'upper',cl,(s*13,81,0));lo=bone(n+'elbow',up,(s*15.5,63,0));tw=bone(n+'twist',lo,(s*17,54,0));ha=bone(n+'hand',tw,(s*18,46,0))
        box(up,s*13.8,77,0,7.3,9,8,white if clothed else skin);box(up,s*15,68,0,6.2,10,6.9,white if clothed else skin)
        box(lo,s*15.8,62.5,0,5.7,6,6,skin if form>1 or not clothed else white);box(lo,s*16.5,57,0,5.4,7,5.7,skin if form>1 or not clothed else white);box(tw,s*17.4,50,0,4.6,8,4.8,skin if form>1 or not clothed else white)
        box(ha,s*18,43.8,0,4.7,5,3.3,skin)
        for k in range(4):
            x=s*18+(k-1.5)*1.12;f=bone(n+'finger'+str(k),ha,(x,41.5,0));g=bone(n+'tip'+str(k),f,(x,39.4,0));box(f,x,40.5,0,1.03,2.1,1.5,skin);box(g,x,38.7,0,.92,1.55,1.35,skin);tip=bone(n+'end'+str(k),g,(x,38,0));box(tip,x,37.4,0,.83,1.3,1.2,skin)
        th=bone(n+'thumb',ha,(s*15.6,44,0));box(th,s*15.2,43.2,.5,1.3,2,1.7,skin);tt=bone(n+'thumbtip',th,(s*15.2,42.2,.5));box(tt,s*15.2,41.4,.5,1.15,1.8,1.5,skin)
        thigh=bone(n+'thigh','pelvis',(s*5.7,49,0));shin=bone(n+'knee',thigh,(s*6.3,27,0));foot=bone(n+'foot',shin,(s*6.6,6,0))
        leg=skin if not clothed or form>1 else '#6f4033';box(thigh,s*5.8,43,0,9,13,10,leg);box(thigh,s*6,33,0,7.8,11,8.5,leg);box(shin,s*6.3,27,0,7.1,6.5,7.5,leg);box(shin,s*6.4,21,-.5,7.2,8,7.6,leg);box(shin,s*6.5,12,0,5.8,12,6,leg);box(foot,s*6.6,6,0,5.8,4.8,6.2,leg);box(foot,s*6.6,3,2,7.7,6,12,'#4c2929' if clothed and form==1 else shade)
        if clothed:
            for yy,ww,dd,bb in [(76,8.2,8.8,up),(68,8.7,9,up),(60,9.3,10,lo)] if form==1 else [(77,8.4,9,up),(70,7.4,8,up)] if form==2 else []:
                xx=s*(14+(81-yy)*.12);box(bb,xx,yy,0,ww,7.5,dd,white);box(bb,xx,yy-3.1,0,ww+.2,1.5,dd+.2,light)
                for z in (-1,1):box(bb,xx,yy,z*(dd/2+.1),2.2,1.6,.4,gold)
            if form<3:box(tw,s*17.6,47.5,0,5.1,2.2,5.2,red);box(tw,s*17.6,48.2,0,5.3,.7,5.4,gold)
    if not clothed:return
    # Fitted bodice, collar, trim and embroidery.
    box('chest',0,83,4.8,11,3.8,5.6,white if form==1 else shade)
    box('chest',0,77,5.3,16,6.1,5,red)
    box('chest',0,72,5.2,15,4.1,3.7,red)
    box('spine',0,63,0,16.3,4,11.3,gold);box('spine',0,63,6.0,5,3.1,1.1,light)
    for s in (-1,1):
        for j in range(5):box('chest',s*(4+j*.65),80-j*2.7,7.1,2.4,2.9,.65,gold if j%2==0 else light)
        box('chest',s*9,82,0,4,5,13,white if form==1 else shade)
    for j in range(3):box('chest',0,76-j*3.1,7.25,1.5,1.5,.7,gold,45)
    if form>1:
        box('chest',0,75,7.6,4.7 if form==2 else 3.8,7.4,1.1,'#ffb84e');box('chest',0,75,8.3,2.0,4,0.5,'#fff0b0')
        for s in (-1,1):
            for j in range(4):box('chest',s*(4+j*1.5),78-j*2,7.5-j*.1,1.1,2.1,.55,'#ee6d35')
    # 12 individually articulated skirt panels, five overlapping bands, elliptical silhouette.
    for i in range(12):
        a=i*math.tau/12; sx,sz=math.sin(a),math.cos(a);p=bone('skirt'+str(i),'pelvis',(sx*10,52,sz*7))
        count=10 if form==1 else 6+(i%3==0)*2 if form==2 else 3+(i%4==0)*3
        for j in range(10):
            y=50-j*4.65;rx=10.4+j*1.23;rz=7.5+j*.77;x,z=sx*rx,sz*rz
            w=math.tau*math.hypot(rx*sz,rz*sx)/12*1.16
            b=bone('skirt'+str(i)+'_'+str(j),p,(x,y+2.5,z));p=b
            if j>=count:continue
            col=red if i%2 else light
            box(b,x,y,z,w,5.5,3.4,col,math.degrees(a))
            if j in (0,count-1):box(b,x,y+(1.9 if j==0 else -1.7),z,w+.1,1.2,3.65,gold if form==1 else shade,math.degrees(a))
            if i%2==0 and j%2==1:
                for dx in (-.7,.7):box(b,x+sx*1.75+sz*dx,y,z+sz*1.75-sx*dx,1.2,1.45,.45,gold,math.degrees(a))
            if form==1 and j==count-2:box(b,x,y,z,w,1.0,3.7,gold,math.degrees(a))
    if form>1:
        for s,n in [(-1,'L'),(1,'R')]:
            for k in range(3):
                box(n+'elbow',s*(15.9+k*.45),63-k*3.1,3.12,.8,2.2,.35,'#eb783a')
                box(n+'knee',s*(6.4+k*.35),25-k*5,3.82,.8,2.7,.4,'#e46d34')
            box(n+'upper',s*14.1,79,-3.9,2,4.5,1.5,'#b8492a')
        for i in range(7):
            a=i*math.tau/7; x=math.sin(a)*8; z=-5+math.cos(a)*2
            box('chest',x,78+i%3*3,z,1.4,6+i%3,1.4,'#d15b29' if form==2 else '#b57240',i*15)
    # Hair cap, seven rear and two front chains, all segmented.
    box('head',0,103,-.8,13.2,3.9,11.2,hair);box('head',0,98,-4.8,12.4,8,3,hair)
    for i in range(9):
        a=math.pi*(.05+.90*i/8);x=math.cos(a)*6.7;z=-math.sin(a)*5.8;front=i in (0,8)
        if front:z=4.5
        p='head'
        for j in range(5):
            y=99-j*8.6;xj=x*(1+.18*j);zj=z-(0 if front else j*1.25);n=bone('hair'+str(i)+'_'+str(j),p,(xj,y+4,zj));p=n
            if form==2 and j>=4:continue
            box(n,xj,y,zj,2.9-.35*j,9.3,3.2-.35*j,hair);box(n,xj,y,zj+1.55,1.1,8.7,.65,hi);
            if form>1 and j>=2:box(n,xj,y-2,zj,1.25,4.2,1.1,gold if form==2 else '#975c43')
    if form<3:
        # Stepped semicircular kokoshnik, red enamel cloth, gold outline, pearls.
        for i in range(-5,6):
            if form==2 and i in (-5,-4,4,5):continue
            x=i*1.85;y=106+7*math.sqrt(max(0,1-(i/5.8)**2));box('head',x,(104+y)/2,1.0,2.1,y-104+1.8,4.3,red);box('head',x,y+.8,1,2.25,1.6,4.6,gold);box('head',x,106.7,3.3,1.2,1.2,1.1,'#f1dfb6')
    if form==3:
        for i in range(8):
            a=i*math.tau/8;box('head',math.sin(a)*8,108,math.cos(a)*5,1.5,3,1.5,gold)
    for s in (-1,1):
        p='head'
        for j in range(4):
            x=s*(7.4+j*.35);y=103-j*6;n=bone('ribbon'+str(s)+'_'+str(j),p,(x,y+3,-1));p=n
            if form==1 or (form==2 and j<2):box(n,x,y,-1,1.6,6.5,1.1,red if j%2 else gold)

def pose(t=0,strike=False):
    p={'chest':(1.6*math.sin(t),0,1.2*math.sin(t)), 'head':(0,4*math.sin(t),0),'pelvis':(0,0,1.2*math.sin(t))}
    for s,n in [(-1,'L'),(1,'R')]:
        p[n+'upper']=(2*math.sin(t+s),0,s*7);p[n+'elbow']=(-9,0,0);p[n+'hand']=(0,0,s*3)
        for k in range(4):p[n+'finger'+str(k)]=(-9-5*math.sin(t+k*.3),0,0);p[n+'tip'+str(k)]=(-10,0,0);p[n+'end'+str(k)]=(-8,0,0)
    for n in B:
        if n.startswith('hair') or n.startswith('ribbon'):p[n]=(2.4*math.sin(t-int(n.split('_')[-1])*.6),0,2*math.cos(t))
        if n.startswith('skirt') and '_' not in n:p[n]=(1.6*math.sin(t+int(n[5:])),0,1.2*math.cos(t+int(n[5:])))
    if strike:
        # Key poses: settle, wind-up, contact, follow-through, recover.
        keys=[(0,0,0,-9,7,0),(0.28,-24,-30,-90,26,10),(0.47,28,-82,-12,8,-9),(0.65,38,-62,-28,-18,-13),(1,0,0,-9,7,0)]
        u=max(0,min(1,t/math.tau))
        for i in range(len(keys)-1):
            k,l=keys[i:i+2]
            if u<=l[0]:
                f=(u-k[0])/(l[0]-k[0]);f=f*f*(3-2*f);v=[a+(b-a)*f for a,b in zip(k[1:],l[1:])];break
        yaw,arm,elbow,side,lean=v;w=math.sin(math.pi*u)**2
        p.update({'pelvis':(2*w,yaw*.45,-3*w),'spine':(lean*.22,yaw*.18,0),'spine_mid':(lean*.2,yaw*.15,0),'chest':(lean*.58,yaw*.42,-4*w),'head':(-lean*.4,-yaw*.48,0),'Rcl':(0,yaw*.25,-7*w),'Rupper':(arm,yaw*.2,side),'Relbow':(elbow,0,0),'Rtwist':(0,yaw*.6,0),'Rhand':(-10*w,0,8*w),'Lupper':(-25*w,0,-25*w),'Lelbow':(-58*w-9,0,0),'Rthigh':(-10*w,0,0),'Rknee':(15*w,0,0),'Rfoot':(-5*w,0,0),'Lthigh':(8*w,0,0),'Lknee':(5*w,0,0)})
    return p

def geometry(p):
    T={};polys=[];colors=[];light=np.array([.4,.8,.65]);light/=np.linalg.norm(light)
    for n,(parent,pivot) in B.items():
        pr,pt=(np.eye(3),np.zeros(3)) if parent is None else T[parent];off=pivot if parent is None else pivot-B[parent][1];T[n]=(pr@rot(*p.get(n,(0,0,0))),pt+pr@off)
    feet=[]
    for b,c,size,col,ry in C:
        if b.endswith('foot'):
            r,t=T[b];v=((UNIT*size)@rot(0,ry,0).T+c-B[b][1])@r.T+t;feet.extend(v[:,1])
    ground=min(feet) if feet else 0
    for b,c,size,col,ry in C:
        r,t=T[b];v=(UNIT*size)@rot(0,ry,0).T+c-B[b][1];v=v@r.T+t;v[:,1]-=ground
        for f in FACES:
            vs=v[list(f)];normal=np.cross(vs[1]-vs[0],vs[2]-vs[0]);normal/=max(np.linalg.norm(normal),1e-8);k=.75+.25*abs(normal@light);colors.append(np.clip(np.array(to_rgb(col))*k,0,1));polys.append(vs[:,[0,2,1]])
    return polys,colors

def render(ax,p,az=90,el=4):
    faces,cols=geometry(p);ax.add_collection3d(Poly3DCollection(faces,facecolors=cols,edgecolors='none',zsort='average'));ax.set(xlim=(-42,42),ylim=(-32,32),zlim=(0,122),xlabel='X',ylabel='Z',zlabel='Y');ax.set_box_aspect((84,64,122));ax.set_proj_type('ortho');ax.view_init(el,az);ax.set_xticks([-32,0,32]);ax.set_yticks([-16,0,16]);ax.set_zticks(range(0,113,16));ax.tick_params(labelsize=6,pad=-2);ax.grid(True,alpha=.3)
def sheet(name,views,forms,clothed=True):
    fig=plt.figure(figsize=(3.25*len(views),5.0),facecolor='#f6f3eb');
    for i,(az,el,title) in enumerate(views):
        model(forms[i],clothed);ax=fig.add_subplot(1,len(views),i+1,projection='3d');render(ax,pose(),az,el);ax.set_title(title,fontsize=12,pad=2)
    fig.subplots_adjust(left=0,right=.99,top=.95,bottom=.04,wspace=-.08);fig.savefig(OUT/name,dpi=130);plt.close(fig)
if __name__=='__main__':
    sheet('form1_views.png',[(90,2,'FRONT'),(0,2,'SIDE'),(-90,2,'BACK'),(55,8,'3/4')],[1]*4)
    sheet('forms.png',[(60,5,'I — Ritual'),(60,5,'II — Burning'),(60,5,'III — Ash')],[1,2,3])
    sheet('anatomy.png',[(90,2,'FRONT'),(0,2,'SIDE'),(55,8,'3/4')],[1]*3,False)
    model(1);frames=[]
    for i in range(28):
        fig=plt.figure(figsize=(4.4,5.5),facecolor='#f6f3eb');ax=fig.add_subplot(projection='3d');render(ax,pose(i/27*math.tau,True),65,7);ax.set_title('Rig motion test — wind-up / strike / recovery');fig.subplots_adjust(left=0,right=1,top=.95,bottom=.01);fig.canvas.draw();frames.append(Image.fromarray(np.asarray(fig.canvas.buffer_rgba()).copy()).convert('RGB'));plt.close(fig)
    frames[0].save(OUT/'rig_motion.gif',save_all=True,append_images=frames[1:],duration=100,loop=0)
    frames=[]
    for i in range(24):
        fig=plt.figure(figsize=(4.4,5.5),facecolor='#f6f3eb');ax=fig.add_subplot(projection='3d');render(ax,pose(i/24*math.tau),65,7);ax.set_title('Idle — breathing / hair / cloth');fig.subplots_adjust(left=0,right=1,top=.95,bottom=.01);fig.canvas.draw();frames.append(Image.fromarray(np.asarray(fig.canvas.buffer_rgba()).copy()).convert('RGB'));plt.close(fig)
    frames[0].save(OUT/'idle_motion.gif',save_all=True,append_images=frames[1:],duration=140,loop=0)
    states={};rig=None
    for f in (1,2,3):
        model(f);current={k:{'parent':v[0],'pivot':v[1].tolist()} for k,v in B.items()}
        if rig is None:rig=current
        assert rig==current, 'Rig must be identical across all forms'
        states[str(f)]=[{'bone':b,'center':c.tolist(),'size':s.tolist(),'color':col,'yaw':ry} for b,c,s,col,ry in C]
    (OUT/'rig.json').write_text(json.dumps({'bones':rig,'forms':states},indent=2))
