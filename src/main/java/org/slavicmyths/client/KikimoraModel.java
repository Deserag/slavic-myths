package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.creatures.spirits.KikimoraEntity;
public final class KikimoraModel extends EntityModel<KikimoraEntity>{
 private int texWidth=64,texHeight=32;
 private final FolkModelGeometry geometry=new FolkModelGeometry();
 private final ModelPart root,body,head,nose,hair0,hair1,hair2,hair3,bonnet,cap,LeftArm,LeftFore,LeftHand,LeftFinger0,LeftFinger1,LeftFinger2,LeftLeg,LeftShin,LeftFoot,LeftToe0,LeftToe1,LeftToe2,RightArm,RightFore,RightHand,RightFinger0,RightFinger1,RightFinger2,RightLeg,RightShin,RightFoot,RightToe0,RightToe1,RightToe2;
 private final boolean mor;
 public KikimoraModel(){this(false);}
 public KikimoraModel(boolean mor){this.mor=mor;texWidth=256;texHeight=256;
 root=geometry.part(texWidth,texHeight);root.setPos(0.0F,0.0F,0.0F);
 body=geometry.part(texWidth,texHeight);body.setPos(0.0F,-3.0F,0.0F);
 geometry.attach(root,body);
 geometry.box(body,0,0,-2.1F,0.0F,-1.7F,4.2F,8.0F,3.4F);
 geometry.box(body,20,0,-1.8F,-0.7F,0.7F,3.6F,3.0F,2.0F);
 geometry.box(body,34,0,-2.3F,7.0F,-1.8F,1.5F,3.5F,3.6F);
 geometry.box(body,48,0,-0.8F,7.0F,-1.8F,1.5F,2.3F,3.6F);
 geometry.box(body,62,0,0.7F,7.0F,-1.8F,1.5F,4.0F,3.6F);
 head=geometry.part(texWidth,texHeight);head.setPos(0.0F,-1.5F,-2.0F);
 geometry.attach(body,head);
 geometry.box(head,76,0,-1.9F,-6.5F,-1.8F,3.8F,6.5F,3.6F);
 geometry.box(head,94,0,-1.0F,-0.3F,-2.1F,2.0F,1.2F,2.9F);
 // Separate opaque facial features remain readable on every cloth/skin variant.
 for(int side:new int[]{-1,1}){
  float eye=side*1.05F;
  geometry.box(head,0,224,eye-.62F,-4.65F,-1.94F,1.24F,.85F,.20F);
  geometry.box(head,16,224,eye-.37F,-4.45F,-2.08F,.74F,.48F,.18F);
  geometry.box(head,32,224,eye-.12F,-4.40F,-2.20F,.22F,.31F,.14F);
  geometry.box(head,48,224,eye-.66F,-5.05F,-2.03F,1.32F,.33F,.28F);
 }
 geometry.box(head,0,224,-.72F,-1.15F,-1.96F,1.44F,.24F,.22F);
 nose=geometry.part(texWidth,texHeight);nose.setPos(0.0F,-3.5F,-1.8F);
 geometry.attach(head,nose);
 geometry.box(nose,106,0,-0.4F,0.0F,-1.8F,0.8F,2.4F,2.0F);
 geometry.box(nose,114,0,-0.3F,1.8F,-2.1F,0.6F,1.0F,1.0F);
 hair0=geometry.part(texWidth,texHeight);hair0.setPos(-2.0F,-5.3F,-1.0F);
 geometry.attach(head,hair0);
 geometry.box(hair0,120,0,-0.35F,0.0F,-0.3F,0.7F,6.0F,0.6F);
 hair1=geometry.part(texWidth,texHeight);hair1.setPos(1.7F,-5.3F,-1.3F);
 geometry.attach(head,hair1);
 geometry.box(hair1,126,0,-0.35F,0.0F,-0.3F,0.7F,8.0F,0.6F);
 hair2=geometry.part(texWidth,texHeight);hair2.setPos(-1.5F,-5.3F,1.5F);
 geometry.attach(head,hair2);
 geometry.box(hair2,132,0,-0.35F,0.0F,-0.3F,0.7F,9.0F,0.6F);
 hair3=geometry.part(texWidth,texHeight);hair3.setPos(0.8F,-5.3F,1.7F);
 geometry.attach(head,hair3);
 geometry.box(hair3,138,0,-0.35F,0.0F,-0.3F,0.7F,10.0F,0.6F);
 bonnet=geometry.part(texWidth,texHeight);bonnet.setPos(0.0F,-6.4F,0.0F);
 geometry.attach(head,bonnet);
 geometry.box(bonnet,144,0,-2.3F,-0.8F,-2.1F,4.6F,1.5F,4.2F);
 geometry.box(bonnet,166,0,-2.4F,0.5F,0.8F,4.8F,2.0F,1.5F);
 geometry.box(bonnet,182,0,-2.5F,0.4F,-0.3F,0.8F,2.0F,1.0F);
 geometry.box(bonnet,188,0,1.8F,0.4F,-0.3F,0.8F,2.5F,1.0F);
 cap=geometry.part(texWidth,texHeight);cap.setPos(0.0F,-6.5F,0.0F);
 geometry.attach(head,cap);
 geometry.box(cap,194,0,-2.1F,-0.4F,-2.0F,4.2F,1.2F,4.0F);
 LeftArm=geometry.part(texWidth,texHeight);LeftArm.setPos(2.9F,0.8F,0.0F);
 geometry.attach(body,LeftArm);
 geometry.box(LeftArm,214,0,-0.55F,0.0F,-0.6F,1.1F,7.0F,1.2F);
 LeftFore=geometry.part(texWidth,texHeight);LeftFore.setPos(0.0F,7.0F,0.0F);
 geometry.attach(LeftArm,LeftFore);
 geometry.box(LeftFore,224,0,-0.425F,0.0F,-0.5F,0.85F,7.0F,1.0F);
 LeftHand=geometry.part(texWidth,texHeight);LeftHand.setPos(0.0F,7.0F,0.0F);
 geometry.attach(LeftFore,LeftHand);
 geometry.box(LeftHand,230,0,-1.0F,0.0F,-0.75F,2.0F,2.7F,1.5F);
 LeftFinger0=geometry.part(texWidth,texHeight);LeftFinger0.setPos(-0.8F,2.2F,-0.3F);
 geometry.attach(LeftHand,LeftFinger0);
 geometry.box(LeftFinger0,240,0,-0.225F,0.0F,-0.25F,0.45F,2.5F,0.5F);
 LeftFinger1=geometry.part(texWidth,texHeight);LeftFinger1.setPos(0.0F,2.2F,-0.3F);
 geometry.attach(LeftHand,LeftFinger1);
 geometry.box(LeftFinger1,246,0,-0.225F,0.0F,-0.25F,0.45F,3.4F,0.5F);
 LeftFinger2=geometry.part(texWidth,texHeight);LeftFinger2.setPos(0.8F,2.2F,-0.3F);
 geometry.attach(LeftHand,LeftFinger2);
 geometry.box(LeftFinger2,0,14,-0.225F,0.0F,-0.25F,0.45F,2.8F,0.5F);
 LeftLeg=geometry.part(texWidth,texHeight);LeftLeg.setPos(1.4F,6.0F,0.0F);
 geometry.attach(root,LeftLeg);
 geometry.box(LeftLeg,6,14,-0.65F,0.0F,-0.75F,1.3F,7.0F,1.5F);
 LeftShin=geometry.part(texWidth,texHeight);LeftShin.setPos(0.0F,7.0F,-0.5F);
 geometry.attach(LeftLeg,LeftShin);
 geometry.box(LeftShin,16,14,-0.4F,0.0F,-0.5F,0.8F,9.0F,1.0F);
 geometry.box(LeftShin,22,14,-0.6F,8.0F,-0.3F,1.2F,1.3F,1.4F);
 LeftFoot=geometry.part(texWidth,texHeight);LeftFoot.setPos(0.0F,9.0F,0.0F);
 geometry.attach(LeftShin,LeftFoot);
 geometry.box(LeftFoot,32,14,-0.2F,0.0F,0.4F,0.4F,0.6F,1.5F);
 LeftToe0=geometry.part(texWidth,texHeight);LeftToe0.setPos(-0.65F,0.0F,0.0F);
 geometry.attach(LeftFoot,LeftToe0);
 geometry.box(LeftToe0,40,14,-0.2F,0.0F,-3.1F,0.4F,0.65F,3.6F);
 LeftToe1=geometry.part(texWidth,texHeight);LeftToe1.setPos(0.0F,0.0F,0.0F);
 geometry.attach(LeftFoot,LeftToe1);
 geometry.box(LeftToe1,52,14,-0.2F,0.0F,-3.1F,0.4F,0.65F,3.6F);
 LeftToe2=geometry.part(texWidth,texHeight);LeftToe2.setPos(0.65F,0.0F,0.0F);
 geometry.attach(LeftFoot,LeftToe2);
 geometry.box(LeftToe2,64,14,-0.2F,0.0F,-3.1F,0.4F,0.65F,3.6F);
 RightArm=geometry.part(texWidth,texHeight);RightArm.setPos(-2.9F,0.8F,0.0F);
 geometry.attach(body,RightArm);
 geometry.box(RightArm,76,14,-0.55F,0.0F,-0.6F,1.1F,7.0F,1.2F);
 RightFore=geometry.part(texWidth,texHeight);RightFore.setPos(0.0F,7.0F,0.0F);
 geometry.attach(RightArm,RightFore);
 geometry.box(RightFore,86,14,-0.425F,0.0F,-0.5F,0.85F,7.0F,1.0F);
 RightHand=geometry.part(texWidth,texHeight);RightHand.setPos(0.0F,7.0F,0.0F);
 geometry.attach(RightFore,RightHand);
 geometry.box(RightHand,92,14,-1.0F,0.0F,-0.75F,2.0F,2.7F,1.5F);
 RightFinger0=geometry.part(texWidth,texHeight);RightFinger0.setPos(-0.8F,2.2F,-0.3F);
 geometry.attach(RightHand,RightFinger0);
 geometry.box(RightFinger0,102,14,-0.225F,0.0F,-0.25F,0.45F,2.5F,0.5F);
 RightFinger1=geometry.part(texWidth,texHeight);RightFinger1.setPos(0.0F,2.2F,-0.3F);
 geometry.attach(RightHand,RightFinger1);
 geometry.box(RightFinger1,108,14,-0.225F,0.0F,-0.25F,0.45F,3.4F,0.5F);
 RightFinger2=geometry.part(texWidth,texHeight);RightFinger2.setPos(0.8F,2.2F,-0.3F);
 geometry.attach(RightHand,RightFinger2);
 geometry.box(RightFinger2,114,14,-0.225F,0.0F,-0.25F,0.45F,2.8F,0.5F);
 RightLeg=geometry.part(texWidth,texHeight);RightLeg.setPos(-1.4F,6.0F,0.0F);
 geometry.attach(root,RightLeg);
 geometry.box(RightLeg,120,14,-0.65F,0.0F,-0.75F,1.3F,7.0F,1.5F);
 RightShin=geometry.part(texWidth,texHeight);RightShin.setPos(0.0F,7.0F,-0.5F);
 geometry.attach(RightLeg,RightShin);
 geometry.box(RightShin,130,14,-0.4F,0.0F,-0.5F,0.8F,9.0F,1.0F);
 geometry.box(RightShin,136,14,-0.6F,8.0F,-0.3F,1.2F,1.3F,1.4F);
 RightFoot=geometry.part(texWidth,texHeight);RightFoot.setPos(0.0F,9.0F,0.0F);
 geometry.attach(RightShin,RightFoot);
 geometry.box(RightFoot,146,14,-0.2F,0.0F,0.4F,0.4F,0.6F,1.5F);
 RightToe0=geometry.part(texWidth,texHeight);RightToe0.setPos(-0.65F,0.0F,0.0F);
 geometry.attach(RightFoot,RightToe0);
 geometry.box(RightToe0,154,14,-0.2F,0.0F,-3.1F,0.4F,0.65F,3.6F);
 RightToe1=geometry.part(texWidth,texHeight);RightToe1.setPos(0.0F,0.0F,0.0F);
 geometry.attach(RightFoot,RightToe1);
 geometry.box(RightToe1,166,14,-0.2F,0.0F,-3.1F,0.4F,0.65F,3.6F);
 RightToe2=geometry.part(texWidth,texHeight);RightToe2.setPos(0.65F,0.0F,0.0F);
 geometry.attach(RightFoot,RightToe2);
 geometry.box(RightToe2,178,14,-0.2F,0.0F,-3.1F,0.4F,0.65F,3.6F);
 if(mor)morParts();
 }
 private void morParts(){
    for(int i=0;i<8;i++){float x=(i-3.5F)*.65F;if(i<2||i>5)geometry.box(head,224,224,x,-7,-2.2F,.5F,9+i%4,.7F);geometry.box(head,224,224,x,-7,1.6F,.5F,11+i%3,1);}
    geometry.box(head,216,244,-1.2F,-4.5F,-2.05F,.7F,.8F,.2F);geometry.box(head,216,244,.5F,-4.5F,-2.05F,.7F,.8F,.2F);
    for(int i=0;i<5;i++){float x=-1.7F+i*.7F;geometry.box(body,216,244,x,1+i*.7F,-1.95F,.75F,.5F,.15F);geometry.box(body,216,244,-x,1+i*.7F,-1.95F,.75F,.5F,.15F);geometry.box(body,216,244,x,1+i*.7F,3.85F,.75F,.5F,.15F);geometry.box(body,216,244,-x,1+i*.7F,3.85F,.75F,.5F,.15F);}
    geometry.box(body,192,224,-2.5F,1,1,5,4,3);
    for(int i=0;i<3;i++){geometry.box(LeftHand,192,240,-1.5F+i,1,-1,1,5,1);geometry.box(RightHand,192,240,-1.5F+i,1,-1,1,5,1);}
    for(int i=0;i<5;i++)geometry.box(body,208,224,-2.5F+i,7+i%2,-2,1,6-i%3,1);
 }
 @Override public void setupAnim(KikimoraEntity e,float walk,float amount,float age,float yaw,float pitch){
 root.setPos(0.0F,0.0F,0.0F);root.xRot=0.0F;root.yRot=0.0F;root.zRot=0.0F;
 body.setPos(0.0F,-3.0F,0.0F);body.xRot=0.22F;body.yRot=0.0F;body.zRot=-0.025F;
 head.setPos(0.0F,-1.5F,-2.0F);head.xRot=0.11F;head.yRot=0.0F;head.zRot=0.0F;
 nose.setPos(0.0F,-3.5F,-1.8F);nose.xRot=0.3F;nose.yRot=0.0F;nose.zRot=0.0F;
 hair0.setPos(-2.0F,-5.3F,-1.0F);hair0.xRot=0.05F;hair0.yRot=0.0F;hair0.zRot=0.08F;
 hair1.setPos(1.7F,-5.3F,-1.3F);hair1.xRot=0.05F;hair1.yRot=0.0F;hair1.zRot=-0.08F;
 hair2.setPos(-1.5F,-5.3F,1.5F);hair2.xRot=0.05F;hair2.yRot=0.0F;hair2.zRot=0.1F;
 hair3.setPos(0.8F,-5.3F,1.7F);hair3.xRot=0.05F;hair3.yRot=0.0F;hair3.zRot=-0.09F;
 bonnet.setPos(0.0F,-6.4F,0.0F);bonnet.xRot=0.03F;bonnet.yRot=0.0F;bonnet.zRot=0.04F;
 cap.setPos(0.0F,-6.5F,0.0F);cap.xRot=0.02F;cap.yRot=0.0F;cap.zRot=-0.04F;
 LeftArm.setPos(2.9F,0.8F,0.0F);LeftArm.xRot=0.0F;LeftArm.yRot=0.0F;LeftArm.zRot=0.065F;
 LeftFore.setPos(0.0F,7.0F,0.0F);LeftFore.xRot=-0.35F;LeftFore.yRot=0.0F;LeftFore.zRot=0.0F;
 LeftHand.setPos(0.0F,7.0F,0.0F);LeftHand.xRot=0.0F;LeftHand.yRot=0.0F;LeftHand.zRot=0.0F;
 LeftFinger0.setPos(-0.8F,2.2F,-0.3F);LeftFinger0.xRot=0.12F;LeftFinger0.yRot=0.0F;LeftFinger0.zRot=-0.1F;
 LeftFinger1.setPos(0.0F,2.2F,-0.3F);LeftFinger1.xRot=0.19F;LeftFinger1.yRot=0.0F;LeftFinger1.zRot=0.0F;
 LeftFinger2.setPos(0.8F,2.2F,-0.3F);LeftFinger2.xRot=0.26F;LeftFinger2.yRot=0.0F;LeftFinger2.zRot=0.1F;
 LeftLeg.setPos(1.4F,6.0F,0.0F);LeftLeg.xRot=-0.12F;LeftLeg.yRot=0.0F;LeftLeg.zRot=0.025F;
 LeftShin.setPos(0.0F,7.0F,-0.5F);LeftShin.xRot=0.17F;LeftShin.yRot=0.0F;LeftShin.zRot=0.0F;
 LeftFoot.setPos(0.0F,9.0F,0.0F);LeftFoot.xRot=-0.05F;LeftFoot.yRot=0.0F;LeftFoot.zRot=0.0F;
 LeftToe0.setPos(-0.65F,0.0F,0.0F);LeftToe0.xRot=0.0F;LeftToe0.yRot=-0.23F;LeftToe0.zRot=0.0F;
 LeftToe1.setPos(0.0F,0.0F,0.0F);LeftToe1.xRot=0.0F;LeftToe1.yRot=0.0F;LeftToe1.zRot=0.0F;
 LeftToe2.setPos(0.65F,0.0F,0.0F);LeftToe2.xRot=0.0F;LeftToe2.yRot=0.23F;LeftToe2.zRot=0.0F;
 RightArm.setPos(-2.9F,0.8F,0.0F);RightArm.xRot=0.0F;RightArm.yRot=0.0F;RightArm.zRot=-0.065F;
 RightFore.setPos(0.0F,7.0F,0.0F);RightFore.xRot=-0.35F;RightFore.yRot=0.0F;RightFore.zRot=0.0F;
 RightHand.setPos(0.0F,7.0F,0.0F);RightHand.xRot=0.0F;RightHand.yRot=0.0F;RightHand.zRot=0.0F;
 RightFinger0.setPos(-0.8F,2.2F,-0.3F);RightFinger0.xRot=0.12F;RightFinger0.yRot=0.0F;RightFinger0.zRot=-0.1F;
 RightFinger1.setPos(0.0F,2.2F,-0.3F);RightFinger1.xRot=0.19F;RightFinger1.yRot=0.0F;RightFinger1.zRot=0.0F;
 RightFinger2.setPos(0.8F,2.2F,-0.3F);RightFinger2.xRot=0.26F;RightFinger2.yRot=0.0F;RightFinger2.zRot=0.1F;
 RightLeg.setPos(-1.4F,6.0F,0.0F);RightLeg.xRot=-0.12F;RightLeg.yRot=0.0F;RightLeg.zRot=-0.025F;
 RightShin.setPos(0.0F,7.0F,-0.5F);RightShin.xRot=0.17F;RightShin.yRot=0.0F;RightShin.zRot=0.0F;
 RightFoot.setPos(0.0F,9.0F,0.0F);RightFoot.xRot=-0.05F;RightFoot.yRot=0.0F;RightFoot.zRot=0.0F;
 RightToe0.setPos(-0.65F,0.0F,0.0F);RightToe0.xRot=0.0F;RightToe0.yRot=-0.23F;RightToe0.zRot=0.0F;
 RightToe1.setPos(0.0F,0.0F,0.0F);RightToe1.xRot=0.0F;RightToe1.yRot=0.0F;RightToe1.zRot=0.0F;
 RightToe2.setPos(0.65F,0.0F,0.0F);RightToe2.xRot=0.0F;RightToe2.yRot=0.23F;RightToe2.zRot=0.0F;
 head.yRot=yaw*.0174533F;head.xRot+=pitch*.0174533F;bonnet.visible=!mor&&e.variant()<4;cap.visible=!mor&&!bonnet.visible;
 float run=e.state()==4?1:0;body.xRot=.22F+run*.14F;float step=Mth.cos(walk*(1.05F+run*.35F))*amount*.42F;
 LeftLeg.xRot=-.12F+step;RightLeg.xRot=-.12F-step;LeftShin.xRot=.17F+Math.max(0,-step)*.5F;RightShin.xRot=.17F+Math.max(0,step)*.5F;
 LeftArm.xRot=run*.12F-step*.12F;RightArm.xRot=run*.12F+step*.12F-Mth.sin(attackTime*3.14159F)*1.6F;RightFore.xRot-=Mth.sin(attackTime*3.14159F)*.45F;
 if(((int)age+e.getId()*17)%230<7)head.zRot=.09F*Mth.sin(age*1.7F);
 LeftHand.zRot=Mth.sin(age*.018F)*.025F;if(e.state()==1){LeftLeg.xRot=RightLeg.xRot=-.12F;}
 if(!mor&&e.morState()==1){body.xRot=.4F;head.xRot=.1F;LeftHand.xRot=RightHand.xRot=-.2F;return;}
 if(mor){poseMor(age,e.morSkill(),e.morElapsed(age-e.tickCount),MorVisual.transform(e));return;}
 switch(e.attackPhase()){case TELEGRAPH->{RightArm.xRot=-1.4F;LeftArm.xRot=-.6F;body.xRot=.4F;}case ACTIVE->{float claw=Mth.sin(e.attackVisualTime(age)*.6F);RightArm.xRot=-.9F-claw*.8F;LeftArm.xRot=-.9F+claw*.8F;}case RECOVERY->{body.xRot=.5F;RightArm.xRot=.3F;}default->{}}
 }
 public void poseMor(float age,int skill,float elapsed,float transform){bonnet.visible=cap.visible=false;LeftArm.zRot=.08F;RightArm.zRot=-.08F;body.xRot=.24F;head.yRot+=Mth.sin(age*.52F)*.08F;if(transform>0){body.xRot+=transform*.2F;LeftHand.xRot=RightHand.xRot=-.3F;}else if(skill==5){LeftLeg.xRot=RightLeg.xRot=elapsed<22?-.5F:-.1F;LeftArm.xRot=RightArm.xRot=elapsed>=32?-1.4F:-.6F;}else if(skill==6){LeftArm.xRot=RightArm.xRot=-1.1F;LeftHand.yRot=-.4F;RightHand.yRot=.4F;}}
 @Override public void renderToBuffer(PoseStack p,VertexConsumer b,int l,int o,int color){root.render(p,b,l,o,color);}
}
