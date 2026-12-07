package org.slavicmyths.client;

import org.slavicmyths.entity.boss.bogatyr.finist.FalconActor;
import org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity;
import org.slavicmyths.entity.boss.bogatyr.kalin.KalinSoldier;
import org.slavicmyths.entity.boss.bogatyr.kalin.WarHorse;

import java.util.*;import com.mojang.blaze3d.vertex.*;import net.minecraft.client.model.EntityModel;import net.minecraft.client.model.geom.ModelPart;import net.minecraft.util.Mth;import net.minecraft.world.entity.LivingEntity;import org.slavicmyths.kalin.*;import org.slavicmyths.finist.*;
public final class KalinModel<T extends LivingEntity> extends EntityModel<T>{
 public final ModelPart root;public final Map<String,ModelPart> nodes=new LinkedHashMap<>();private final boolean horse;
 public KalinModel(ModelPart p,boolean horse){root=p;this.horse=horse;index("root",p);}
 private void index(String n,ModelPart p){nodes.put(n,p);for(var k:List.of("hips","body","head","neck","right_arm","left_arm","right_hand","left_hand","right_leg","left_leg","right_tasset","left_tasset","cape_0","cape_1","cape_2","weapon","shield","spear","mace","bow","quiver","hood","axe","left_front","right_front","left_back","right_back","left_front_hoof","right_front_hoof","left_back_hoof","right_back_hoof","left_barding","right_barding","tail"))if(p.hasChild(k))index(k,p.getChild(k));}
 private void show(String n,boolean visible){if(nodes.containsKey(n))nodes.get(n).visible=visible;}
 private void x(String n,float v){if(nodes.containsKey(n))nodes.get(n).xRot=v*Mth.DEG_TO_RAD;}private void y(String n,float v){if(nodes.containsKey(n))nodes.get(n).yRot=v*Mth.DEG_TO_RAD;}private void z(String n,float v){if(nodes.containsKey(n))nodes.get(n).zRot=v*Mth.DEG_TO_RAD;}
 private static float ramp(float t,float a,float b){float f=Math.clamp((t-a)/(b-a),0,1);return f*f*(3-2*f);}
 @Override public void setupAnim(T e,float swing,float amount,float age,float yaw,float pitch){var a=e instanceof FalconActor f?f.action():FalconAction.IDLE;float t=e instanceof FalconActor f?f.clipAge(age-e.tickCount):0;boolean mounted=e instanceof KalinEntity k&&k.mounted();pose(a,t,swing,amount,age,yaw,pitch,mounted);if(e instanceof KalinSoldier s){show("weapon",!s.archer()&&!s.spear()&&!s.elite());show("spear",s.spear());show("bow",s.archer());show("hood",s.archer());show("quiver",s.archer());show("axe",s.elite());show("shield",s.shieldBearer());if(s.archer()){float draw=s.aiming()?1:0;x("left_arm",-35-50*draw);x("right_arm",-30-65*draw);y("right_arm",-30*draw);y("left_arm",20*draw);x("right_hand",30*draw);}else if(s.spear()){z("spear",0);float jab=s.aiming()?1:0;x("right_arm",-35-50*jab);x("right_hand",25*jab);y("body",-12*jab);}else if(s.swinging)x("right_arm",-80*Mth.sin(e.getAttackAnim(age-e.tickCount)*Mth.PI));if(s.shieldBearer()){x("left_arm",-50);y("left_arm",-12);}if(s.elite()&&s.swinging){float f=Mth.sin(e.getAttackAnim(age-e.tickCount)*Mth.PI);x("right_arm",-145*f);y("body",24*f);}}if(e instanceof KalinEntity k){boolean throwing=a==FalconAction.MARK;show("weapon",!throwing&&!mounted&&k.phase()<3);show("spear",(mounted||throwing)&&(!throwing||t<16));show("mace",!throwing&&!mounted&&k.phase()>=3);z("spear",a==FalconAction.DIVE||throwing?0:30);z("mace",a==FalconAction.EYE?0:35);}if(e instanceof WarHorse&&a==FalconAction.RECALL)x("body",-8);}
 public void pose(FalconAction a,float t,float swing,float amount,float age,float yaw,float pitch,boolean mounted){root.getAllParts().forEach(ModelPart::resetPose);float gait=Mth.cos(swing*.65F)*Math.clamp(amount,0,1);y("head",Math.clamp(yaw,-35,35));x("head",Math.clamp(pitch,-18,18));if(horse){for(var n:List.of("left_front","right_back"))x(n,gait*27);for(var n:List.of("right_front","left_back"))x(n,-gait*27);x("tail",Mth.sin(age*.08F)*7);for(var n:List.of("left_front_hoof","right_back_hoof"))x(n,-Math.max(0,gait)*22);for(var n:List.of("right_front_hoof","left_back_hoof"))x(n,-Math.max(0,-gait)*22);x("neck",Mth.sin(swing*.65F)*amount*6);if(a==FalconAction.DIVE||a==FalconAction.DASH)x("neck",18*(ramp(t,0,8)-ramp(t,18,26)));if(a==FalconAction.BANNER||a==FalconAction.MORPH){float f=ramp(t,0,10)-ramp(t,22,36);x("body",-12*f);x("left_front",-35*f);x("right_front",-35*f);}return;}
 x("right_leg",mounted?-65:gait*22);x("left_leg",mounted?-65:-gait*22);z("right_leg",mounted?18:0);z("left_leg",mounted?-18:0);for(int i=0;i<3;i++)x("cape_"+i,Mth.sin(age*.09F-i*.5F)*3-amount*8);z("weapon",52);x("left_arm",-gait*8);
 switch(a){case DIVE->{float f=ramp(t,0,10)-ramp(t,14,26);x("body",25*f);x("right_arm",-95*f);x("right_hand",25*f);x("left_arm",-30*f);}
 case MARK->{float wind=ramp(t,0,11)-ramp(t,11,16),hit=ramp(t,11,16)-ramp(t,16,24);x("right_arm",70*wind-120*hit);y("body",-30*wind+35*hit);x("left_arm",-45*wind);}
 case CHAINS->{float f=ramp(t,0,10)-ramp(t,36,44);float wave=Mth.sin(t*.48F);x("right_arm",-75*f+55*wave*f);y("body",45*wave*f);z("weapon",55+25*wave*f);}
 case EYE->{float wind=ramp(t,0,18)-ramp(t,21,25),hit=ramp(t,21,25)-ramp(t,35,67);x("right_arm",-170*wind-45*hit);x("body",-12*wind+38*hit);x("right_leg",-15*hit);x("left_leg",-15*hit);if(nodes.containsKey("hips"))nodes.get("hips").y+=3*hit;}
 case INSPIRE->{float f=ramp(t,0,12)-ramp(t,22,30);x("right_arm",-155*f);z("left_arm",35*f);x("head",-12*f);}
 case SWORD->{float f=ramp(t,0,8)-ramp(t,13,16);x("right_arm",-145*f);y("body",-20*f+35*ramp(t,10,12)*(1-ramp(t,13,16)));}
 case WAVE->{float f=ramp(t,0,10)-ramp(t,39,49);z("right_arm",-75*f);y("body",(t<12?0:Math.min(3,(t-12)/12))*360*f);x("right_arm",-35*f);}
 case DASH->{x("body",28*(ramp(t,0,8)-ramp(t,21,26)));x("right_arm",-75);for(int i=0;i<3;i++)x("cape_"+i,-28);}
 case GUARDS->{float f=ramp(t,0,10)-ramp(t,28,42);x("right_arm",-145*f);x("left_arm",-75*f);z("weapon",0);}
 case INTERCEPT->{x("right_arm",-65*(ramp(t,0,3)-ramp(t,14,25)));z("right_arm",-30);y("weapon",75);x("left_arm",-35);}
 case MORPH->{x("body",25*(ramp(t,0,12)-ramp(t,25,36)));x("left_arm",-65);}
 case BANNER->{x("right_arm",-105*(ramp(t,0,10)-ramp(t,30,56)));}
 case STAGGER->{x("body",25);x("head",18);}
 case DEATH->{float f=ramp(t,0,30);nodes.get("hips").y+=9*f;x("left_leg",-85*f);x("right_leg",30*f);x("body",18*f);x("head",25*f);z("weapon",-15*f);}
 default->{} }
 }
 @Override public void renderToBuffer(PoseStack p,VertexConsumer v,int light,int overlay,int color){root.render(p,v,light,overlay,color);}
}
