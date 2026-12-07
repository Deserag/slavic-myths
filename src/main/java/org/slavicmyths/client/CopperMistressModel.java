package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress.Skill;

/** Compact authored cuboids: enlarged player silhouette, separate hair, hands, crown and summoned tools. */
public final class CopperMistressModel extends EntityModel<CopperMistress> {
    private static final int SKIN=0,SHADOW=1,HAIR=2,HAIR_LIGHT=3,DRESS=4,FOLD=5,COPPER=6,GOLD=7,GEM=8,BRIGHT=9,WHITE=10,EYE=11,LIP=12,DARK=13;
    private final FolkModelGeometry g=new FolkModelGeometry();
    private final ModelPart root=g.part(256,256);
    private final ModelPart body,head,hair,leftArm,rightArm,leftLeg,rightLeg,skirt,crown,hammerA,hammerB,pick;
    private ModelPart part(ModelPart parent,float x,float y,float z){var p=g.part(256,256);g.attach(parent,p);p.setPos(x,y,z);return p;}
    private void b(ModelPart p,int c,float x,float y,float z,float w,float h,float d){g.box(p,(c%4)*64,(c/4)*64,x,y,z,w,h,d);}
    public CopperMistressModel(){
        root.setPos(0,24,0);
        body=part(root,0,-24,0);
        b(body,DRESS,-6.8F,-17,-3.6F,13.6F,17,7.2F);
        b(body,FOLD,-5.7F,-9,-4,11.4F,9,8);
        // Unified stepped corsage with a forward profile, not a flat skin detail.
        b(body,DRESS,-6.4F,-16,-5.4F,12.8F,9,4);
        b(body,FOLD,-5.8F,-14.5F,-8.7F,11.6F,5,4.2F);
        b(body,DRESS,-5.3F,-15.8F,-7.2F,10.6F,2.4F,3);
        b(body,DRESS,-5.4F,-10,-6.7F,10.8F,2.8F,3);
        b(body,SKIN,-3,-18,-5.2F,6,2.8F,2.2F);
        for(int s:new int[]{-1,1}){
            b(body,GOLD,s<0?-5.5F:4.7F,-16.2F,-6.2F,.8F,3.8F,1);
            b(body,COPPER,s<0?-5.8F:4.8F,-9.6F,-7.2F,1,1.1F,2);
        }
        b(body,GEM,-1.2F,-12.5F,-9,2.4F,2.4F,.7F);
        b(body,BRIGHT,-.5F,-12,-9.2F,1,1,.4F);
        b(body,COPPER,-6.8F,-1.6F,-4.5F,13.6F,1.6F,9);
        b(body,GOLD,-1.9F,-2,-5.1F,3.8F,2.4F,1);
        b(body,GEM,-1.2F,-1.8F,-5.6F,2.4F,2,.7F);
        head=part(body,0,-18,0);
        b(head,SKIN,-7,-13.6F,-6.7F,14,13.6F,13.4F);
        b(head,HAIR,-7.6F,-14.3F,-7.1F,15.2F,2.1F,14.7F);
        b(head,HAIR,-8,-12.7F,-5.5F,2,12.7F,13);
        b(head,HAIR,6,-12.7F,-5.5F,2,12.7F,13);
        b(head,HAIR,-7.3F,-12.8F,4.5F,14.6F,13,3.5F);
        for(int i=0;i<5;i++){float x=-7+i*2.8F;float h=i==0||i==4?4.7F:i==1?3.5F:2.5F;b(head,i%2==0?HAIR:HAIR_LIGHT,x,-13,-7.5F,2.8F,h,1.4F);}
        for(int s:new int[]{-1,1}){
            float x=s<0?-5.7F:1.3F;
            b(head,WHITE,x,-7.7F,-6.79F,4.4F,1.9F,.12F);
            b(head,EYE,x+(s<0?2.3F:.5F),-7.7F,-6.94F,1.7F,1.9F,.18F);
            b(head,DARK,x,-8.2F,-6.85F,4.4F,.6F,.2F);
            b(head,HAIR,x+.3F,-9.5F,-6.8F,3.7F,.6F,.15F);
            b(head,SHADOW,s<0?-5.4F:3.7F,-4.7F,-6.8F,1.7F,.7F,.12F);
            b(head,GOLD,s<0?-8.1F:7.1F,-5.5F,-5.4F,1,1.6F,.9F);
            b(head,GEM,s<0?-8.3F:7.1F,-4,-5.7F,1.2F,2,.9F);
        }
        b(head,LIP,-1.1F,-3,-6.84F,2.2F,.6F,.15F);
        b(head,COPPER,-7.8F,-13.1F,-7.9F,15.6F,1.6F,1);
        b(head,GOLD,-1.8F,-14.5F,-8.1F,3.6F,3,1.2F);
        b(head,GEM,-1,-13.9F,-8.8F,2,2,.9F);
        for(int x:new int[]{-6,-3,3,6})b(head,GOLD,x-.45F,-13.9F,-7.9F,.9F,1,.9F);
        hair=part(head,0,0,0);
        // Broad cascading layered strands, independently staggered at the ends.
        b(hair,HAIR,-7.7F,-10.5F,5.3F,15.4F,17,5.5F);
        for(int i=0;i<7;i++){
            float x=-8.2F+i*2.35F;float len=16+5*(float)Math.sin((i+1)*Math.PI/8);
            b(hair,i%3==0?HAIR_LIGHT:HAIR,x,-3.5F,7.7F+(i%2)*.9F,3.1F,len,4.1F);
            b(hair,i%2==0?HAIR:HAIR_LIGHT,x+.1F,9,8.4F+(i%2)*.6F,2.7F,len*.55F,4.2F);
        }
        for(int s:new int[]{-1,1}){
            float x=s<0?-9.2F:5.7F;
            b(hair,HAIR,x,-7,-5.6F,3.5F,12.5F,4.2F);
            b(hair,HAIR_LIGHT,x+(s<0?-.8F:.8F),2,-6.6F,3.4F,10.5F,4.5F);
            b(hair,HAIR,x+(s<0?-.8F:.8F),11,-7.3F,3.2F,s<0?5.7F:3.2F,4.6F);
        }
        leftArm=arm(body,1);rightArm=arm(body,-1);
        leftLeg=leg(1);rightLeg=leg(-1);
        skirt=part(root,0,-24,0);
        for(int i=0;i<5;i++){
            float w=7+i*.95F,d=4+i*.45F,y=i*4;
            b(skirt,i%2==0?DRESS:FOLD,-w,y,1,2*w,4.1F,d-1);
            b(skirt,DRESS,-w,y,-d,2.3F,4.1F,2*d);
            b(skirt,DRESS,w-2.3F,y,-d,2.3F,4.1F,2*d);
            float panel=w-2.5F;b(skirt,FOLD,-panel,y,-d,2.7F,4.1F,1.1F);
            b(skirt,FOLD,panel-2.7F,y,-d,2.7F,4.1F,1.1F);
            for(int s:new int[]{-1,1})b(skirt,COPPER,s<0?-w+.5F:w-1.3F,y,-d-.1F,.8F,4.1F,.7F);
        }
        b(skirt,DRESS,-10.8F,20,-6.2F,21.6F,2,12.4F);
        b(skirt,COPPER,-10.8F,21,-6.4F,21.6F,1.2F,12.8F);
        b(skirt,GOLD,-10.8F,21.8F,-6.5F,21.6F,.5F,13);
        crown=part(root,0,-37,13);
        final int segments=40;float radius=21;
        for(int i=0;i<segments;i++){
            double a=2*Math.PI*i/segments;ModelPart arc=part(crown,(float)(radius*Math.cos(a)),(float)(radius*Math.sin(a)),0);
            arc.zRot=(float)(a+Math.PI/2);
            b(arc,COPPER,-1.75F,-.95F,-.8F,3.5F,1.9F,1.6F);
        }
        for(int i=0;i<4;i++){double a=i*Math.PI/2;var gem=part(crown,(float)(radius*Math.cos(a)),(float)(radius*Math.sin(a)),0);gem.zRot=(float)Math.PI/4;b(gem,GEM,-1.5F,-1.5F,-1.35F,3,3,2.7F);b(gem,BRIGHT,-.7F,-.7F,-1.6F,1.4F,1.4F,.35F);}
        hammerA=hammer();hammerB=hammer();
        pick=part(root,0,-29,-12);b(pick,COPPER,-.8F,-14,-.8F,1.6F,20,1.6F);
        b(pick,GEM,-8,-14,-1.4F,16,2.8F,2.8F);
        for(int s:new int[]{-1,1}){b(pick,COPPER,s<0?-10:8,-13,-1.4F,2,3.8F,2.8F);b(pick,BRIGHT,s<0?-11:10,-10,-1,1,2,2);}
    }
    private ModelPart arm(ModelPart parent,int side){
        var p=part(parent,side*9.1F,-17,0);
        b(p,DRESS,-2.8F,0,-3,5.6F,12,6);
        b(p,FOLD,-2.9F,0,-3.2F,5.8F,2.5F,6.4F);
        b(p,COPPER,-3.3F,10,-3.5F,6.6F,9,7);
        b(p,GOLD,-3.4F,10,-3.6F,6.8F,1.5F,7.2F);
        b(p,GOLD,-3.4F,17.4F,-3.6F,6.8F,1.6F,7.2F);
        b(p,GEM,-1.8F,12.8F,-4.1F,3.6F,3.6F,1);
        b(p,BRIGHT,-.8F,13.5F,-4.4F,1.6F,2, .4F);
        for(int i=0;i<3;i++)b(p,SHADOW,-2.7F+i*1.9F,18,-3.4F,1.5F,1.5F,1);
        return p;
    }
    private ModelPart leg(int side){var p=part(root,side*3.4F,-23,0);b(p,DARK,-3,0,-3,6,23,6);b(p,COPPER,-3.1F,19,-3.3F,6.2F,1.1F,6.6F);return p;}
    private ModelPart hammer(){
        var p=part(root,0,-32,0);b(p,COPPER,-.7F,-9,-.7F,1.4F,18,1.4F);
        b(p,GEM,-5,-11,-2.5F,10,5,5);
        for(int s:new int[]{-1,1})b(p,COPPER,s<0?-5.4F:3.5F,-11.3F,-2.8F,1.9F,5.6F,5.6F);
        b(p,GOLD,-3,-10,-2.9F,6,3,.4F);b(p,BRIGHT,-1,-9.6F,-3.2F,2,2,.4F);return p;
    }
    @Override public void setupAnim(CopperMistress e,float walk,float amount,float age,float yaw,float pitch){
        Skill s=e.skill();float t=e.age(),f=age*.08F,move=Math.min(amount,1);
        body.xRot=0;head.yRot=Mth.clamp(yaw,-30,30)*Mth.DEG_TO_RAD;head.xRot=Mth.clamp(pitch,-15,15)*Mth.DEG_TO_RAD;
        hair.xRot=.035F*Mth.sin(f);hair.zRot=.024F*Mth.sin(f*.8F);
        leftArm.xRot=Mth.cos(walk*.6662F)*.4F*move;rightArm.xRot=-leftArm.xRot;
        leftArm.zRot=-.08F;rightArm.zRot=.08F;leftArm.yRot=rightArm.yRot=0;
        leftLeg.xRot=-leftArm.xRot*.65F;rightLeg.xRot=-leftLeg.xRot;
        skirt.xRot=.03F*Mth.sin(walk)*move;
        crown.zRot=s==Skill.YIELD?0:age*(e.fighting()?.035F:.012F)+(e.fighting()&&s!=Skill.IDLE?.15F*Mth.sin(t*.14F):0);
        crown.xRot=s==Skill.BARRIER?.12F*Mth.sin(t*.1F):0;
        hammerA.visible=hammerB.visible=s==Skill.HAMMERS;pick.visible=s==Skill.PICK;
        if(s!=Skill.IDLE&&s!=Skill.YIELD){
            float raise=Mth.clamp(t/18F,0,1);
            leftArm.xRot=-1.05F*raise;rightArm.xRot=-1.05F*raise;
            leftArm.zRot=-.45F*raise;rightArm.zRot=.45F*raise;
            switch(s){
                case HAMMERS -> {for(int i=0;i<2;i++)hammerPose(e,i==0?hammerA:hammerB,i,age,t);}
                case PICK -> {float swing=Mth.clamp((t-20)/12F,0,1);rightArm.xRot=-1.55F;rightArm.yRot=-1.2F+2.4F*swing;pick.setPos(15*Mth.cos(swing*Mth.PI),-30,-15);pick.yRot=-1.4F+2.8F*swing;pick.zRot=.8F;}
                case WATER,FIRE -> {leftArm.xRot=-1.4F+.25F*Mth.sin(t*.17F);rightArm.xRot=-1.4F-.25F*Mth.sin(t*.17F);}
                case RISE,FALL,WAVE -> {leftArm.xRot=rightArm.xRot=t<30?-2.25F:-.8F;body.xRot=t>=30?.09F:0;}
                case PULL,LINK -> {rightArm.xRot=-1.6F;leftArm.xRot=-.5F;rightArm.zRot=.12F;}
                case BARRIER -> {leftArm.xRot=rightArm.xRot=-1.3F;leftArm.yRot=.65F;rightArm.yRot=-.65F;}
                default -> {}
            }
        }
        if(s==Skill.YIELD){head.xRot=.12F;leftArm.xRot=rightArm.xRot=0;leftLeg.xRot=rightLeg.xRot=0;}
    }
    private void hammerPose(CopperMistress e,ModelPart hammer,int i,float age,float t){
        float a=age*.09F+i*Mth.PI;
        float ox=Mth.cos(a)*22,oy=-36+5*Mth.sin(t*.16F+i*Mth.PI),oz=Mth.sin(a)*22;
        float delta=t-e.hammerStart(i);
        float weight=delta<0||delta>36?0:delta<7?delta/7:delta<=19?1:1-(delta-19)/17;
        var target=net.minecraft.world.phys.Vec3.atBottomCenterOf(e.hammerTarget(i)).subtract(e.position());
        double yaw=Math.toRadians(e.getYRot());
        float tx=(float)(16*(target.x*Math.cos(yaw)+target.z*Math.sin(yaw)));
        float tz=(float)(16*(target.x*Math.sin(yaw)-target.z*Math.cos(yaw)));
        float descent=Mth.clamp((delta-12)/6,0,1);
        float ty=(float)(-16*target.y)-48+29*descent;
        hammer.setPos(Mth.lerp(weight,ox,tx),Mth.lerp(weight,oy,ty),Mth.lerp(weight,oz,tz));
        hammer.xRot=Mth.lerp(weight,.5F*Mth.cos(t*.17F+i*Mth.PI),Mth.PI);
        hammer.zRot=(1-weight)*.7F*Mth.sin(a);hammer.yRot=0;
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,light,overlay,color);}
}
