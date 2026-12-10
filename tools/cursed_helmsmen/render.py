import json, pathlib, numpy as np, math
from PIL import Image,ImageDraw,ImageFont
P=pathlib.Path(__file__).parent
U=np.array([[x,y,z] for x in (-.5,.5) for y in (-.5,.5) for z in (-.5,.5)])
F=((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3))
def rot(a):
 x,y,z=np.radians(a);cx,cy,cz=np.cos([x,y,z]);sx,sy,sz=np.sin([x,y,z]);return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
def render(name,angle=0,w=720,h=1080):
 rig=json.loads((P/(name+'.json')).read_text()); rgba=np.zeros((h,w,4),np.uint8);depth=np.full((h,w),-np.inf,np.float32);a=math.radians(angle);cam=np.array([math.sin(a)*.985,.17,-math.cos(a)*.985]);cam/=np.linalg.norm(cam);right=np.cross(cam,[0,1,0]);right/=np.linalg.norm(right);up=np.cross(right,cam); M=np.array([right,up,cam]); meshes=[]
 poses=rig['metadata'].get('preview_pose',{});transforms={}
 for n,b in rig['bones'].items():
  R=rot(np.array(b['rotation'])+np.array(poses.get(n,[0,0,0])));p=np.array(b['pivot']);t=p-R@p
  if b['parent'] is not None:
   pr,pt=transforms[b['parent']];t=pr@t+pt;R=pr@R
  transforms[n]=(R,t)
 for c in rig['cubes']:
  v=(U*np.array(c['size']))@rot(c['rotation']).T+np.array(c['center']);R,t=transforms[c['bone']];v=v@R.T+t;q=v@M.T;meshes.append((c,q,v))
 allv=np.concatenate([q for c,q,v in meshes]); lo=allv.min(0);hi=allv.max(0);s=23.0; mid=(hi+lo)/2; mid[1]=18.4
 light=np.array([-.45,.85,-.55]);light/=np.linalg.norm(light)
 for c,q,v in meshes:
  pp=np.column_stack(((q[:,0]-mid[0])*s+w/2,h/2-(q[:,1]-mid[1])*s,q[:,2]))
  base=np.array(bytes.fromhex(rig['colors'][c['color']][1:]).hex() and list(bytes.fromhex(rig['colors'][c['color']][1:])))
  for f in F:
   idx=list(f);norm=np.cross(v[idx[1]]-v[idx[0]],v[idx[2]]-v[idx[0]]);norm/=np.linalg.norm(norm)
   if np.dot(norm,v[idx].mean(0)-v.mean(0))<0:norm=-norm
   if np.dot(norm,cam)<=0:continue
   fac=1.0 if c['color'] in ('eye','glow') else .61+.39*max(0,np.dot(norm,light)); color=np.clip(base*fac,0,255).astype(np.uint8)
   for tri in ((0,1,2),(0,2,3)):
    p=pp[[idx[t] for t in tri]];x0=max(0,int(np.floor(p[:,0].min())));x1=min(w-1,int(np.ceil(p[:,0].max())));y0=max(0,int(np.floor(p[:,1].min())));y1=min(h-1,int(np.ceil(p[:,1].max())))
    if x0>x1 or y0>y1:continue
    xx,yy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5); a0,b0,c0=p;den=(b0[1]-c0[1])*(a0[0]-c0[0])+(c0[0]-b0[0])*(a0[1]-c0[1]);
    if abs(den)<1e-8:continue
    aa=((b0[1]-c0[1])*(xx-c0[0])+(c0[0]-b0[0])*(yy-c0[1]))/den;bb=((c0[1]-a0[1])*(xx-c0[0])+(a0[0]-c0[0])*(yy-c0[1]))/den;cc=1-aa-bb;dd=aa*a0[2]+bb*b0[2]+cc*c0[2]; dep=depth[y0:y1+1,x0:x1+1];mask=(aa>=-1e-6)&(bb>=-1e-6)&(cc>=-1e-6)&(dd>dep);dep[mask]=dd[mask];tile=rgba[y0:y1+1,x0:x1+1];# Preview texture: reproducible subtle square-pixel shade on face surfaces.
    if c['color'] not in ('eye','glow'):
     worldp=aa[...,None]*v[idx[tri[0]]]+bb[...,None]*v[idx[tri[1]]]+cc[...,None]*v[idx[tri[2]]]
     cell=np.floor(worldp*2.7).astype(np.int32);noise=((cell[...,0]*17+cell[...,1]*31+cell[...,2]*43)%11-5)*.016
     shaded=np.clip(color[None,:]*(1+noise[mask,None]),0,255).astype(np.uint8);tile[mask,:3]=shaded
    else:tile[mask,:3]=color
    tile[mask,3]=255
 return Image.fromarray(rgba)
if __name__=='__main__':
 for name in ('captain','navigator'):
  views=[]
  for ang in (20,-35,160):
   im=render(name,ang); im.save(P/f'{name}_{ang}.png');views.append(im)
  sheet=Image.new('RGBA',(2160,1080));
  for i,im in enumerate(views):sheet.alpha_composite(im,(i*720,0))
  sheet.save(P/f'{name}_views.png')
 im=Image.new('RGBA',(1440,1080));im.alpha_composite(Image.open(P/'captain_20.png'),(0,0));im.alpha_composite(Image.open(P/'navigator_20.png'),(720,0));im.save(P/'pair.png')
