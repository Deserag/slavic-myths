"""Offline proxy and timing contracts for the exact exported Stargazer clips."""
import re
import numpy as np
from individual import TIMELINES,AUXILIARY
def rot(a):
 x,y,z=np.radians(a).T;cx,sx=np.cos(x),np.sin(x);cy,sy=np.cos(y),np.sin(y);cz,sz=np.cos(z),np.sin(z)
 return np.stack([cz*cy,cz*sy*sx-sz*cx,cz*sy*cx+sz*sx,sz*cy,sz*sy*sx+cz*cx,sz*sy*cx-cz*sx,-sy,cy*sx,cy*cx],axis=-1).reshape(-1,3,3)
BLADE=np.array([[13,y,z] for y in np.linspace(46,97.5,50) for z in [-.8,0,.8]])
BOOK=np.array([[-13+x,29+y,-1.5+z] for x in [-5.5,0,5.5] for y in [-6,0,6] for z in [-2.4,0,2.4]])
PROXIES={'head':([0,79,0],[7,8,6.5]),'body':([0,57,0],[11.5,11,7]),'upper_l':([-13,61.5,0],[3.6,6,4]),'upper_l_fore':([-13,50,0],[3.2,5.6,3.8]),'lower_l':([-13,49.5,-1.5],[3.6,6,4]),'lower_l_fore':([-13,38,-1.5],[3.2,5.6,3.8]),'lower_r':([13,49.5,-1.5],[3.6,6,4]),'lower_r_fore':([13,38,-1.5],[3.2,5.6,3.8]),'upper_r':([13,61.5,0],[3.6,6,4]),'upper_r_fore':([13,50,0],[3.2,5.6,3.8])}
def verify(rig,skill_source):
 declared={name.lower():int(duration) for name,duration in re.findall(r'(?m)^\s*([A-Z_]+)\(\d+,\d+,(\d+),\d+,\d+,(?:true|false)\)',skill_source) if name!='NONE'}
 assert declared=={name:v[0] for name,v in TIMELINES.items()},(declared,TIMELINES)
 count=0
 for name,(duration,events,keys) in (TIMELINES|AUXILIARY).items():
  a=rig['animations'][name];assert a['length']==duration/20 and a['event_ticks']==events;assert a['loop']==(name in ('walk','hover'))
  assert keys[0][0]==0 and keys[-1][0]==duration and all(0<=event<=duration for event in events)
  assert all(b in rig['bones'] for b in a['tracks'])
  t=np.arange(duration*3+1)/60;count+=len(t);tr={}
  for n,b in rig['bones'].items():
   k=a['tracks'].get(n,{})
   def interp(ch):
    if ch not in k:return np.zeros((len(t),3))
    p=sorted((float(x),v) for x,v in k[ch].items());assert len(p)==duration+1 and abs(p[0][0])<1e-8 and abs(p[-1][0]-a['length'])<1e-8;assert np.isfinite(np.array([v for _,v in p])).all()
    if a['loop']:assert np.allclose(p[0][1],p[-1][1])
    return np.stack([np.interp(t,[x for x,_ in p],[v[i] for _,v in p]) for i in range(3)],axis=-1)
   delta=interp('rotation')
   if n=='book':assert np.allclose(delta,0)
   m=rot(delta+b['rotation']);p=np.array(b['pivot']);off=p-np.einsum('tij,j->ti',m,p)+interp('position')
   if b['parent']:
    pm,pt=tr[b['parent']];m,off=pm@m,np.einsum('tij,tj->ti',pm,off)+pt
   tr[n]=(m,off)
  for prop,points,ignore in [('sword',BLADE,['upper_r','upper_r_fore']),('book',BOOK,['lower_l','lower_l_fore'])]:
   m,o=tr[prop];p=np.einsum('tij,kj->tki',m,points)+o[:,None,:]
   for n,(c,s) in PROXIES.items():
    if n in ignore:continue
    m,o=tr[n];q=np.einsum('tki,tij->tkj',p-o[:,None,:],m);mask=np.any(np.all(abs(q-c)<np.array(s)-.4,axis=2),axis=1)
    assert not mask.any(),(name,prop,n,t[mask])
  print('STARGAZER_ANIMATION',name,len(t),'proxy samples PASS')
 print('STARGAZER_ANIMATION_PASS',len(TIMELINES),'attacks',len(AUXILIARY),'auxiliary',count,'poses at 60 Hz')
