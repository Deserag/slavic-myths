package org.slavicmyths.client;
import org.slavicmyths.entity.boss.hunt.ElementHuntMob;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Mob;
import org.slavicmyths.hunt.*;
/** Authored 5.7-block plated serpent and 2.6-block masked, legless wind spirit. */
public final class ElementModel<T extends Mob> extends EntityModel<T> {
 private int texWidth=64,texHeight=32;
 private final FolkModelGeometry geometry=new FolkModelGeometry();
 private final boolean fire;private final ModelPart root,glow,head,jaw,left,right;private final List<ModelPart> segments=new ArrayList<>(),bands=new ArrayList<>(),cloth=new ArrayList<>();private final Map<ModelPart,ModelPart> lights=new LinkedHashMap<>();
 private final boolean mor;
 public ElementModel(boolean fire){this(fire,false);}
 public ElementModel(boolean fire,boolean mor){this.mor=mor;this.fire=fire;texWidth=512;texHeight=512;root=part(null,0,24,0);glow=part(null,0,24,0);lights.put(root,glow);
  if(fire){root.y=10;glow.y=10;box(root,0,-5.5F,-5,-6,11,10,14);head=part(root,0,-1,-16);box(head,0,-6,-5,-10,12,8,12);box(head,mor?0:1,-5,-4,-13,10,5,5);jaw=part(head,0,3,-1);box(jaw,2,-5.5F,0,-12,11,2.5F,13);box(head,0,-7,-7,0,2,3,8);box(head,0,5,-7,0,2,3,8);bright(head,4,-6.1F,-3,-8,1,1.5F,3);bright(head,4,5.1F,-3,-8,1,1.5F,3);bright(jaw,3,-4.5F,-.5F,-10,9,.6F,10);
   ModelPart neck=part(root,0,0,-8);box(neck,1,-4,-4,-8,8,8,8);segments.add(neck);ModelPart neck2=part(root,0,0,-15);box(neck2,1,-3,-3,-6,6,6,6);segments.add(neck2);ModelPart prev=root;float z=8;for(int i=0;i<7;i++){ModelPart s=part(prev,0,0,z);segments.add(s);float w=10-i*1.05F,h=9-i*.95F,length=i<3?10:8;box(s,0,-w/2,-h/2,0,w,h,length);bright(s,3,-w*.4F,-h*.4F,-.3F,w*.8F,h*.8F,1);box(s,mor?3:1,-1,-h/2-2,2,2,3,5);if(mor)box(s,1,-w*.38F,h/2-.3F,1,w*.76F,1,length*.8F);prev=s;z=length-.5F;}bright(root,3,-4.5F,-4.5F,-6.5F,9,9,1);left=right=null;
  }else{head=part(root,0,-31,0);box(head,5,-3.3F,-8,-3.5F,6.6F,9,5);box(head,6,-1.2F,-6,-4,2.4F,9,1.5F);box(head,6,-5,-9,0,2,7,3);box(head,6,3,-9,0,2,7,3);box(head,7,-6.5F,-11,1,2,4,4);box(head,7,4.5F,-11,1,2,4,4);bright(head,8,-2.6F,-4,-4.1F,1.4F,.8F,.3F);bright(head,8,1.2F,-4,-4.1F,1.4F,.8F,.3F);jaw=null;
   box(root,7,-4,-29,-2.5F,8,12,5);for(int i=0;i<3;i++){ModelPart rib=part(root,0,-28+i*3,0);box(rib,6,-5,-.6F,-3,10,1.2F,6);rib.zRot=i%2==0?.13F:-.13F;}
   left=arm(-1);right=arm(1);for(int i=0;i<5;i++){ModelPart ring=part(root,0,-16+i*3.4F,0);bands.add(ring);float rad=5.5F-i*.9F;box(ring,5,-rad,-.8F,-rad,rad*2,1.6F,1.5F);box(ring,6,-rad,-.2F,rad-1.5F,rad*2,1.5F,1.5F);box(ring,5,-rad,0,-rad,1.5F,1.5F,rad*2);box(ring,6,rad-1.5F,.4F,-rad,1.5F,1.5F,rad*2);}
   for(int i=0;i<4;i++){ModelPart strip=part(i<2?root:i==2?left:right,i<2?(i==0?-4:4):0,i<2?-28:8,0);cloth.add(strip);box(strip,9,-1,0,-3,2,10+i,1);box(strip,9,-.6F,10+i,-3,1.2F,3,1);}
  }
 if(mor&&fire)morParts();
 }
 private void morParts(){
    for(int sign:new int[]{-1,1}){box(head,0,sign<0?-7:5,-8,-2,2,3.5F,2);box(head,0,sign<0?-9:7,-6,1,2,3,2);for(int i=0;i<3;i++){box(head,1,sign<0?-4:3,-1,-10+i*3,1,3,1);box(jaw,1,sign<0?-4:3,-2,-10+i*3,1,2,1);}}
    bright(head,4,-4,-3,-13.15F,2,2,.2F);bright(head,4,2,-3,-13.15F,2,2,.2F);
    box(head,4,-4,-3,-13.15F,2,2,.2F);box(head,4,2,-3,-13.15F,2,2,.2F);
    for(int i=0;i<segments.size();i++){ModelPart s=segments.get(i);box(s,3,-.7F,-6+i*.25F,2,1.4F,3,4);box(s,0,-1,-4+i*.2F,4,2,2,4);}
    ModelPart tail=segments.getLast();for(int i=-1;i<=1;i++){box(tail,3,i*2,-2,5,1,2,8);box(tail,3,i*2,-3,11,1,3,3);}
 }
 private ModelPart part(ModelPart parent,float x,float y,float z){ModelPart p=geometry.part(texWidth,texHeight);p.setPos(x,y,z);if(parent!=null){geometry.attach(parent,p);ModelPart g=geometry.part(texWidth,texHeight);g.setPos(x,y,z);geometry.attach(lights.get(parent),g);lights.put(p,g);}return p;}
 private void box(ModelPart p,int material,float x,float y,float z,float w,float h,float d){geometry.box(p,material%4*128,material/4*128,x,y,z,w,h,d);}
 private void bright(ModelPart p,int m,float x,float y,float z,float w,float h,float d){box(lights.get(p),m,x,y,z,w,h,d);}
 private ModelPart arm(int sign){ModelPart a=part(root,sign*5,-28,0);box(a,7,sign<0?-4:0,0,-2,4,10,4);ModelPart fore=part(a,sign*1.5F,9,0);box(fore,7,sign<0?-3:0,0,-2,3,10,4);for(int i=0;i<3;i++){box(fore,7,(sign<0?-3:0)+i,9,-3,1,5,1);box(fore,7,(sign<0?-3:0)+i,13,-4.5F,1,1.5F,2);}return a;}
 @Override public void setupAnim(T e,float stride,float amount,float age,float yaw,float pitch){ElementHuntMob mob=e instanceof ElementHuntMob?(ElementHuntMob)e:null;ElementRules.State action=mob==null?ElementRules.State.ORBIT:mob.move();float elapsed=mob==null?e.tickCount:mob.moveElapsed(age-e.tickCount),death=e.deathTime/20F;
  root.xRot=root.zRot=0;root.y=fire?10:24+(float)Math.sin(age*.08)*2;head.yRot=yaw*(float)Math.PI/180*.3F;head.xRot=pitch*(float)Math.PI/180*.25F;
  if(fire){boolean dash=action==ElementRules.State.FIRE_DASH||action==ElementRules.State.ALIGN_DASH;for(int i=0;i<segments.size();i++){ModelPart s=segments.get(i);s.yRot=dash?0:(float)Math.sin(age*(action==ElementRules.State.WATER_STUN?.035:.12)-i*.7)*(.20F+i*.008F);s.xRot=dash?0:(float)Math.cos(age*.09-i*.7)*.09F;}jaw.xRot=.09F+(float)Math.sin(age*.07)*.04F;if(action==ElementRules.State.MELEE_SNAP){head.xRot=-.3F;jaw.xRot=elapsed<7?.7F:.05F;}if(action==ElementRules.State.ALIGN_DIVE){head.xRot=.55F;for(ModelPart s:segments)s.yRot=.25F;}if(action==ElementRules.State.STAR_DIVE)root.xRot=-.8F;if(action==ElementRules.State.DECOY_CAST)for(ModelPart s:segments)s.yRot=.45F;if(action==ElementRules.State.WATER_STUN){root.zRot=.12F;root.y+=2;head.xRot=.3F;}if(death>0){root.zRot=death*.6F;jaw.xRot=.3F;for(ModelPart s:segments)s.yRot=death*.3F;}}
  else{float spin=action==ElementRules.State.VORTEX_ACTIVE?.4F:action==ElementRules.State.RECOVERY?.025F:.09F;for(int i=0;i<bands.size();i++){ModelPart b=bands.get(i);b.yRot=age*spin+i*.7F;b.xRot=.12F;b.zRot=.08F;b.y=-16+i*3.4F-death*i;}
   left.zRot=.15F;right.zRot=-.15F;left.xRot=right.xRot=0;boolean vortex=action==ElementRules.State.VORTEX_ACTIVE||action==ElementRules.State.VORTEX_CHARGE;if(vortex){left.zRot=.9F;right.zRot=-.9F;root.y-=2;}if(action==ElementRules.State.MELEE_SNAP)right.xRot=elapsed<8?-1.2F:.7F;if(action==ElementRules.State.GUST_CHARGE)right.xRot=-.9F;if(action==ElementRules.State.GUST_RELEASE)right.xRot=-1.6F;if(action==ElementRules.State.BROKEN_PATH_DASH)root.xRot=.55F;for(int i=0;i<cloth.size();i++){cloth.get(i).xRot=(float)Math.sin(age*.15+i)*.2F;cloth.get(i).zRot=(float)Math.cos(age*.12+i)*.18F;}if(death>0){left.zRot=.15F+death;right.zRot=-.15F-death;root.y+=death*6;}}
  if(!mor&&mob!=null&&mob.morState()==1){jaw.xRot=.3F;head.xRot=(float)Math.sin(age*1.3F)*.12F;for(var segment:segments)segment.yRot=.1F;}
  if(mor&&mob!=null)poseMor(age,mob.morSkill(),mob.morElapsed(age-mob.tickCount),MorVisual.transform(mob));
  for(Map.Entry<ModelPart,ModelPart> entry:lights.entrySet())entry.getValue().copyFrom(entry.getKey());
 }
 public void poseMor(float age,int skill,float elapsed,float transform){float t=elapsed;root.xRot=.08F;root.zRot=0;head.xRot=-.08F;jaw.xRot=.12F+net.minecraft.util.Mth.sin(attackTime*3.14159F)*.45F;for(int i=0;i<segments.size();i++){var s=segments.get(i);s.yRot=(float)Math.sin(age*.12-i*.7)*(.26F+i*.012F);s.xRot=(float)Math.cos(age*.09-i*.7)*.12F;}if(transform>0){jaw.xRot=.2F+transform*.5F;head.xRot=-.15F;}else if(skill==7){jaw.xRot=.7F;head.xRot=-.26F;}else if(skill==8){root.xRot=t<18?.35F:t<29?-.8F:0;for(var s:segments)s.yRot=.03F;}else if(skill==9){for(var s:segments)s.yRot=.4F;}}
 @Override public void renderToBuffer(PoseStack pose,VertexConsumer b,int light,int overlay,int color){root.render(pose,b,light,overlay,color);}
 public void glow(PoseStack p,VertexConsumer b,T e){float brightness=e.deathTime>0?1-e.deathTime/20F:e instanceof ElementHuntMob&&((ElementHuntMob)e).move()==ElementRules.State.WATER_STUN?.25F:1;glow.render(p,b,15728880,OverlayTexture.NO_OVERLAY,net.minecraft.util.FastColor.ARGB32.color(255,(int)(brightness*255),(int)(brightness*255),(int)(brightness*255)));}
}
