"""Render actual Java runtime geometry, not an independent Python approximation."""
import subprocess,struct,numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d.art3d import Poly3DCollection
from PIL import Image
from pathlib import Path
D=Path(__file__).resolve().parent
ROOT=D.parents[2]
OUT=ROOT/'build'/'maslenitsa-preview'
OUT.mkdir(parents=True,exist_ok=True)
subprocess.run(['javac','-d',str(OUT),str(ROOT/'src/main/java/org/slavicmyths/maslenitsa/MaslenitsaMesh.java'),str(ROOT/'src/main/java/org/slavicmyths/maslenitsa/MaslenitsaRules.java'),str(ROOT/'src/main/java/org/slavicmyths/maslenitsa/MaslenitsaScore.java'),str(D/'Dump.java'),str(D/'MaslenitsaMeshCheck.java')],check=True)
subprocess.run(['java','-cp',str(OUT),'org.slavicmyths.maslenitsa.MaslenitsaMeshCheck'],check=True)
DT=np.dtype([('pos','>f4',(4,3)),('color','>u4')])
def frame(form,motion,t):
 raw=subprocess.check_output(['java','-cp',str(OUT),'org.slavicmyths.maslenitsa.Dump',str(form),str(motion),str(t)])
 n=struct.unpack('>i',raw[:4])[0]
 data=np.frombuffer(raw[4:],dtype=DT,count=n)
 vs=data['pos'].astype(float);c=data['color'].astype(np.uint32)
 normals=np.cross(vs[:,1]-vs[:,0],vs[:,2]-vs[:,0]);normals/=np.maximum(np.linalg.norm(normals,axis=1)[:,None],1e-8)
 light=np.array([.4,.8,.65]);light/=np.linalg.norm(light)
 sh=.72+.28*np.maximum(0,normals@light)
 rgb=np.stack([(c>>16)&255,(c>>8)&255,c&255],axis=1)/255
 return vs[:,:,[0,2,1]],np.clip(rgb*sh[:,None],0,1)
def draw(ax,f,m,t,az=65,el=6):
 vs,colors=frame(f,m,t)
 ax.add_collection3d(Poly3DCollection(vs,facecolors=colors,edgecolors='none',zsort='average'))
 ax.set(xlim=(-42,42),ylim=(-32,32),zlim=(0,120),xlabel='X',ylabel='Z',zlabel='Y');ax.set_box_aspect((84,64,120));ax.set_proj_type('ortho');ax.view_init(el,az);ax.set_xticks([-32,0,32]);ax.set_yticks([-16,0,16]);ax.set_zticks(range(0,113,16));ax.tick_params(labelsize=7,pad=-2);ax.grid(True,alpha=.3)
for name,cases,title in [('java_forms.png',[(1,0,0,'I — Ritual'),(2,0,0,'II — Burning'),(3,0,0,'III — Ash')],'Java mesh — same geometry used by the renderer'),('java_cloth_poses.png',[(1,0,0,'Idle'),(1,1,22.4,'90° elbow bend'),(1,2,8,'Walk cycle')],'Java cloth — continuous sleeve and skirt mesh')]:
 fig=plt.figure(figsize=(11,6),facecolor='#f6f3eb')
 for i,(f,m,t,label) in enumerate(cases):
  ax=fig.add_subplot(1,3,i+1,projection='3d');draw(ax,f,m,t);ax.set_title(label)
 fig.suptitle(title,fontsize=15,y=.96);fig.subplots_adjust(left=.01,right=.99,top=.88,bottom=.03,wspace=-.03);fig.savefig(OUT/name,dpi=145);plt.close(fig)
frames=[]
for i in range(24):
 fig=plt.figure(figsize=(4.4,5.5),facecolor='#f6f3eb');ax=fig.add_subplot(projection='3d');draw(ax,1,1,i*80/24,az=60,el=7);ax.set_title('Java mesh • strike / recovery');fig.subplots_adjust(left=0,right=1,top=.95,bottom=.01);fig.canvas.draw();frames.append(Image.fromarray(np.asarray(fig.canvas.buffer_rgba()).copy()).convert('RGB'));plt.close(fig)
frames[0].save(OUT/'java_cloth_motion.gif',save_all=True,append_images=frames[1:],duration=167,loop=0)
print(OUT)
