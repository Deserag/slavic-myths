package org.slavicmyths.client;
import org.slavicmyths.entity.creatures.water.RusalkaEntity;

import java.util.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.slavicmyths.water.*;

/** Dedicated tailless linen/hair rig; Vodyanoy keeps the original WaterSpiritModel. */
public final class RusalkaModel extends EntityModel<RusalkaEntity> {
 public static final int WIDTH=128,HEIGHT=64;
 private final FolkModelGeometry geometry=new FolkModelGeometry();
 public final Map<String,ModelPart> parts=new LinkedHashMap<>();
 private static final class Blend {int action=-1;float changedAt;final float[] last,from;Blend(int count){last=new float[count*6];from=new float[count*6];}}
 private final Map<UUID,Blend> blends=new LinkedHashMap<>(64,.75F,true);
 private ModelPart add(String name,String parent,int u,int v,float px,float py,float pz,float x,float y,float z,float w,float h,float d){
  ModelPart part=geometry.part(WIDTH,HEIGHT,u,v);geometry.box(part,x,y,z,w,h,d);part.setPos(px,py,pz);part.setInitialPose(PartPose.offset(px,py,pz));
  parts.put(name,part);if(parent!=null)geometry.attach(parts.get(parent),part);return part;
 }
 private final boolean mor;
 public RusalkaModel(){this(false);}
 public RusalkaModel(boolean mor){
  this.mor=mor;
  add("body",null,32,0,0,0,0,-2.8F,0,-2,5.6F,11,4);
  geometry.box(parts.get("body"),32,0,-3.5F,0,-2,7,3,4);
  geometry.box(parts.get("body"),32,0,-3.2F,3,-2.15F,6.4F,3,4.3F);
  add("head","body",0,0,0,0,0,-3.1F,-8,-3.15F,6.2F,7.6F,6.3F);
  geometry.box(parts.get("head"),0,0,-2.5F,-1.5F,-2.85F,5,1.5F,5.7F);
  // Facial features use dedicated opaque atlas swatches and move with the head.
  ModelPart face=parts.get("head");
  for(int side:new int[]{-1,1}){
   float eye=side*1.5F;
   geometry.box(face,112,32,eye-.65F,-5.15F,-3.23F,1.3F,.65F,.12F);
   geometry.box(face,120,32,eye-.25F,-5.12F,-3.32F,.5F,.58F,.12F);
   geometry.box(face,112,40,eye-.11F,-5.07F,-3.40F,.22F,.43F,.10F);
   geometry.box(face,112,40,eye-.72F,-5.65F,-3.22F,1.4F,.20F,.12F);
  }
  geometry.box(face,120,48,-.32F,-4.5F,-3.5F,.64F,1.15F,.4F);
  geometry.box(face,120,40,-.65F,-2.3F,-3.22F,1.3F,.22F,.12F);
  add("cap","head",0,18,0,-8,0,-4,-1,-4,8,2,8);
  add("hairBack","head",0,30,0,-7,2,-4,0,0,8,9,2);
  add("hairMid","hairBack",22,30,0,8,0,-3.5F,0,.25F,7,6,2);
  add("hairTip","hairMid",42,30,0,5,0,-3.5F,0,.25F,7,5,2);
  add("hairL","head",62,18,3.1F,-7,-2.6F,-.2F,0,0,2,9,2);
  add("hairR","head",62,18,-3.1F,-7,-2.6F,-1.8F,0,0,2,10,2);
  add("hairLTip","hairL",72,18,0,8,0,-.2F,0,0,2,7,2);
  add("hairRTip","hairR",72,18,0,9,0,-1.8F,0,0,2,6,2);
  add("crown","head",84,18,0,-8,-3.6F,-3.5F,0,0,7,1,1);
  add("flowerL","crown",104,18,-2,-.5F,-.1F,-.5F,0,0,1,1,1);
  add("flowerR","crown",104,18,2,0,-.1F,-.5F,0,0,1,1,1);
  add("armL","body",56,0,3.5F,.3F,0,0,0,-1.5F,2.5F,7,3);
  add("armR","body",56,0,-3.5F,.3F,0,-2.5F,0,-1.5F,2.5F,7,3);
  add("foreL","armL",68,0,0,7,0,0,0,-1.5F,2.5F,5,3);
  add("foreR","armR",68,0,0,7,0,-2.5F,0,-1.5F,2.5F,5,3);
  add("handL","foreL",80,0,0,5,0,0,0,-1.5F,2.5F,2,3);
  add("handR","foreR",80,0,0,5,0,-2.5F,0,-1.5F,2.5F,2,3);
  add("legL","body",92,0,1.8F,11,0,-1.5F,0,-1.5F,3,11,3);
  add("legR","body",92,0,-1.8F,11,0,-1.5F,0,-1.5F,3,11,3);
  add("footL","legL",106,0,0,10,0,-1.5F,0,-3,3,3,5);
  add("footR","legR",106,0,0,10,0,-1.5F,0,-3,3,3,5);
  add("skirtFrontL","body",0,45,1.9F,10,-2.4F,-2.2F,0,-.4F,4.4F,10,1);
  add("skirtFrontR","body",12,45,-1.9F,10,-2.4F,-2.2F,0,-.4F,4.4F,9,1);
  add("skirtBackL","body",24,45,1.9F,10,2.4F,-2.2F,0,-.6F,4.4F,9,1);
  add("skirtBackR","body",36,45,-1.9F,10,2.4F,-2.2F,0,-.6F,4.4F,10,1);
  add("skirtSideL","body",58,45,3.6F,10,0,-.5F,0,-2.4F,1,9,4.8F);
  add("skirtSideR","body",72,45,-3.6F,10,0,-.5F,0,-2.4F,1,10,4.8F);
  add("hemL","skirtFrontL",48,45,0,9,0,-1.9F,0,-.4F,2.8F,1,1);
  add("hemR","skirtBackR",48,45,0,9,0,-.8F,0,-.6F,2.7F,1,1);
  if(mor){
   add("tail","body",84,29,0,10.5F,0,-2.5F,0,-2,5,5,4);
   add("tailMid","tail",84,41,0,5,0,-2,0,-1.5F,4,4,3);
   add("tailTip","tailMid",84,51,0,4,0,-1.5F,0,-1,3,3,2);
   add("finL","tailTip",99,41,.65F,2.5F,0,0,0,-.5F,5,3,1);
   add("finR","tailTip",99,49,-.65F,2.5F,0,-5,0,-.5F,5,3,1);
   add("coralL","head",104,18,2.8F,-8,0,-.65F,-2,0,1.3F,2,1.3F);
   add("coralR","head",104,18,-2.8F,-8,0,-.65F,-2.6F,0,1.3F,2.6F,1.3F);
   add("coralC","head",104,18,0,-8,1,-.65F,-3.3F,0,1.3F,3.3F,1.3F);
   add("shellL","body",104,18,3,-.15F,-1.8F,-.5F,0,-.4F,1.4F,1.5F,1);
   add("shellR","body",104,18,-3,-.15F,-1.8F,-.9F,0,-.4F,1.4F,1.5F,1);
  }
 }
 private ModelPart p(String name){return parts.get(name);}
 private static float sin(float v){return (float)Math.sin(v);}
 private static float ease(float v){v=Math.clamp(v,0,1);return v*v*(3-2*v);}
 /** Pure pose input, also exercised/exported by the offline native ModelPart fixture. */
 public void sample(int action,float time,float walk,float amount,float age,float yaw,float pitch,boolean water,float hurt,float death){
  parts.values().forEach(p->{p.resetPose();p.visible=true;p.skipDraw=false;});
  float wave=sin(age*.065F),stride=sin(walk*.5F)*Math.min(1,amount);
  p("body").y=wave*.08F;p("head").yRot=Math.clamp(yaw,-65,65)*.0174533F;p("head").xRot=Math.clamp(pitch,-45,45)*.0174533F;
  p("legL").xRot=stride*.38F;p("legR").xRot=-stride*.38F;
  p("armL").xRot=-stride*.12F;p("armR").xRot=stride*.12F;p("armL").zRot=.06F;p("armR").zRot=-.06F;
  if(water){p("body").xRot=1.18F;p("body").y=5+wave*.15F;p("legL").xRot=stride*.22F;p("legR").xRot=-stride*.22F;p("armL").xRot=-.5F+stride*.22F;p("armR").xRot=-.5F-stride*.22F;}
  switch(action){
   case RusalkaActions.OBSERVE -> {p("head").zRot=.14F+wave*.015F;p("armR").zRot=-.12F;}
   case RusalkaActions.SONG_START,RusalkaActions.LURE,RusalkaActions.INTENSE,RusalkaActions.WARNING -> {float w=action==RusalkaActions.SONG_START?ease(time/24):1;p("head").xRot-=w*.18F;p("head").zRot=.07F*w;p("armR").xRot=-.95F*w;p("armR").yRot=-.18F*w;p("foreR").xRot=-.25F*w;p("armL").xRot=-.15F*w;p("handR").zRot=-.1F+wave*.03F;}
   case RusalkaActions.BREAK -> {float w=ease(time/12);p("head").xRot=.28F*w;p("head").zRot=-.12F*w;p("armR").xRot=-.8F*(1-w);p("body").zRot=.025F;}
   case RusalkaActions.WINDUP -> {float w=ease(time/12);p("body").yRot=-.22F*w;p("armL").xRot=.55F*w;p("armR").xRot=.7F*w;p("foreL").xRot=-.8F*w;p("foreR").xRot=-.65F*w;p("head").xRot=.1F;}
   case RusalkaActions.GRAB -> {p("body").xRot-=.22F;p("body").yRot=.12F;p("armL").xRot=p("armR").xRot=-1.45F;p("armL").yRot=.12F;p("armR").yRot=-.12F;p("foreL").xRot=p("foreR").xRot=-.12F;}
   case RusalkaActions.RECOVERY -> {float w=1-ease(time/7);p("armL").xRot=-1.45F*w;p("armR").xRot=-1.45F*w;p("body").xRot-=.22F*w;}
   case RusalkaActions.DIVE -> {float w=ease(time/8);p("body").xRot=1.18F+.22F*w;p("armL").xRot=.35F;p("armR").xRot=.35F;p("legL").xRot=.12F;p("legR").xRot=-.12F;}
   default -> { }
  }
  if(action==RusalkaActions.INTENSE||action==RusalkaActions.WARNING){p("head").zRot=-.11F;p("armL").xRot=-.55F;p("foreL").xRot=-.35F;p("head").xRot+=sin(age*.11F)*.025F;}
  if(action==RusalkaActions.WARNING){p("head").xRot=.2F;p("armR").xRot=-1.25F;p("handR").xRot=.35F;}
  // Separate hinges and delayed phases give heavy hair and linen rather than rigid sleeves.
  p("hairBack").xRot=.04F+sin(age*.055F)*.025F-p("body").xRot*.22F;
  p("hairMid").xRot=.035F+sin(age*.055F-.6F)*.04F;p("hairTip").xRot=sin(age*.055F-1.2F)*.055F;
  p("hairL").zRot=.04F+wave*.02F;p("hairR").zRot=-.04F-wave*.02F;
  p("hairLTip").xRot=sin(age*.06F-.5F)*.04F;p("hairRTip").xRot=sin(age*.06F-1)*.04F;
  for(String n:List.of("skirtFrontL","skirtFrontR","skirtBackL","skirtBackR")){p(n).xRot=p("legL").xRot*.12F+sin(age*.06F+(n.endsWith("L")?0:1))*.025F;}
  p("skirtFrontL").zRot=-.025F;p("skirtFrontR").zRot=.025F;p("skirtBackL").zRot=-.025F;p("skirtBackR").zRot=.025F;
  p("skirtSideL").zRot=-.025F;p("skirtSideR").zRot=.025F;
  if(water||action==RusalkaActions.DIVE)p("head").xRot-=p("body").xRot*.8F;
  if(mor){
   float swim=water?1:.45F;
   p("tail").xRot=sin(age*.15F)*.20F*swim;
   p("tailMid").xRot=sin(age*.15F-.7F)*.30F*swim;
   p("tailTip").xRot=sin(age*.15F-1.4F)*.40F*swim;
   p("finL").zRot=-.45F+sin(age*.16F)*.12F;
   p("finR").zRot=.45F-sin(age*.16F)*.12F;
   p("coralL").zRot=.35F;p("coralR").zRot=-.35F;
  }
  if(hurt>0){p("body").zRot+=sin(hurt*.6F)*.14F;p("head").xRot+=.15F;}
  if(death>0){float w=ease(death/20);p("body").zRot=.5F*w;p("body").y+=5*w;p("head").xRot=.4F*w;p("armL").xRot=.3F*w;p("armR").xRot=.3F*w;}
 }
 /** Per-entity, bounded transition memory: a shared renderer must never reuse another singer's pose. */
 public void animate(UUID id,int action,float time,float walk,float amount,float age,float yaw,float pitch,boolean water,float hurt,float death){
  Blend state=blends.get(id);
  if(state==null){if(blends.size()>=64)blends.remove(blends.keySet().iterator().next());state=new Blend(parts.size());blends.put(id,state);}
  boolean first=state.action==-1;
  if(state.action!=action){System.arraycopy(state.last,0,state.from,0,state.last.length);state.changedAt=first?age-5:age;}
  sample(action,time,walk,amount,age,yaw,pitch,water,hurt,death);
  float blend=first||action==RusalkaActions.GRAB||action==RusalkaActions.BREAK?1:ease((age-state.changedAt)/5);
  int i=0;
  for(var p:parts.values()){
   p.x=state.from[i]+(p.x-state.from[i])*blend;state.last[i++]=p.x;
   p.y=state.from[i]+(p.y-state.from[i])*blend;state.last[i++]=p.y;
   p.z=state.from[i]+(p.z-state.from[i])*blend;state.last[i++]=p.z;
   p.xRot=state.from[i]+(p.xRot-state.from[i])*blend;state.last[i++]=p.xRot;
   p.yRot=state.from[i]+(p.yRot-state.from[i])*blend;state.last[i++]=p.yRot;
   p.zRot=state.from[i]+(p.zRot-state.from[i])*blend;state.last[i++]=p.zRot;
  }
  state.action=action;
 }
 @Override public void setupAnim(RusalkaEntity e,float walk,float amount,float age,float yaw,float pitch){
  animate(e.getUUID(),e.visualAction(),e.actionTime(age),walk,amount,age,yaw,pitch,e.isInWater(),e.hurtTime,e.deathTime);
  if(mor&&e instanceof org.slavicmyths.entity.creatures.water.MorRusalkaEntity infected){
   int variant=infected.morph().ordinal();boolean tailed=variant>0;
   p("tail").visible=tailed;
   for(String n:List.of("legL","legR","skirtFrontL","skirtFrontR","skirtBackL","skirtBackR","skirtSideL","skirtSideR"))p(n).visible=!tailed;
   for(String n:List.of("coralL","coralR","shellL","shellR"))p(n).visible=tailed;
   p("coralC").visible=variant==2;
  }
 }
 @Override public void renderToBuffer(PoseStack pose,VertexConsumer vertex,int light,int overlay,int color){p("body").render(pose,vertex,light,overlay,color);}
}
