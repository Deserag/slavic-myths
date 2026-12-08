package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.deadbog.DeadBogMaster;
import org.slavicmyths.entity.boss.deadbog.DeadBogBossRules;

/** Independent giant rig with eight roots, twelve crown branches and phase-three heart. */
public final class DeadBogMasterRenderer extends MobRenderer<DeadBogMaster,DeadBogMasterRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/deadbog_master.png");
    public DeadBogMasterRenderer(EntityRendererProvider.Context context){
        super(context,new Model(),3.4F);
        addLayer(new RenderLayer<DeadBogMaster,Model>(this){
            @Override public void render(PoseStack pose,MultiBufferSource out,int light,DeadBogMaster e,
                    float walk,float amount,float partial,float age,float yaw,float pitch){
                if(!e.isInvisible()&&e.awake(partial)>.58F)getParentModel().renderEyes(pose,out.getBuffer(RenderType.eyes(TEXTURE)));
            }
        });
    }
    @Override public ResourceLocation getTextureLocation(DeadBogMaster e){return TEXTURE;}
    public static final class Model extends EntityModel<DeadBogMaster>{
        private final FolkModelGeometry g=new FolkModelGeometry();
        private final Random r;
        private final boolean willow=true;
        private final float scale;
        private final ModelPart root,trunk,upper,crown,face,mask,eyes,heart,heartGlow;
        private final ModelPart[] crownTips=new ModelPart[12],heartCover=new ModelPart[2];
        private final ModelPart[] roots,knees,arms=new ModelPart[2],elbows=new ModelPart[2],shutters=new ModelPart[2];
        private final ModelPart[][] claws=new ModelPart[2][3];
        private int count;
        Model(){
            scale=3.85F;r=new Random(719);
            root=joint(null,0,24,0);
            trunk=joint(root,0,-5,0);
            bark(trunk,-11,-24,-9,22,24,18,8,8);
            upper=joint(trunk,willow?-3:1,-23,0);
            bark(upper,-8,-24,-7,16,24,14,6,8);
            crown=joint(upper,willow?4:-1,-24,0);
            bark(crown,-5,-12,-5,10,12,10,4,5);
            int n=8;roots=new ModelPart[n];knees=new ModelPart[n];
            for(int i=0;i<n;i++){
                double angle=(i+.5)*Math.PI*2/n;
                roots[i]=joint(root,(float)Math.sin(angle)*7,-5,(float)Math.cos(angle)*7);
                roots[i].yRot=(float)angle;
                bark(roots[i],-4,-3,0,8,7,12,4,5);
                knees[i]=joint(roots[i],0,1,11);
                bark(knees[i],-3,-3,0,6,6,10,3,4);
                for(int toe=0;toe<3;toe++)box(knees[i],0,48,-3.3F+toe*2.35F,2,8,1.8F,2.4F,4+toe%2);
                moss(roots[i],-3.8F,-3.8F,1,7.6F,10,14);
            }
            for(int i=0;i<2;i++){
                int side=i==0?-1:1;
                arms[i]=joint(upper,side*7,-12,0);
                bark(arms[i],side<0?-17:0,-3,-3,17,6,6,6,3);
                elbows[i]=joint(arms[i],side*16,0,0);
                bark(elbows[i],side<0?-15:0,-2.5F,-2.5F,15,5,5,5,3);
                for(int c=0;c<3;c++){
                    claws[i][c]=joint(elbows[i],side*14,-1+c*1.15F,-2+c*2);
                    box(claws[i][c],0,48,side<0?-5:0,-1,-1,5,2,2);
                    box(claws[i][c],0,48,side<0?-7:4,-.7F,-.8F,3,1.4F,1.6F);
                }
                moss(arms[i],side<0?-16:0,-3.8F,-3,15,6,18);
                if(willow)foliage(elbows[i],side*9,-3,0,8,22,30);
            }
            // Radial crown, asymmetric secondary forks and hanging moss/leaf curtains.
            for(int i=0;i<12;i++){
                float angle=i*Mth.TWO_PI/12+.33F;
                var branch=joint(crown,0,-4-i%3,0);branch.yRot=angle;branch.xRot=-.30F-(i%3)*.10F;
                bark(branch,-2,-3,0,4,5,14,3,4);
                var fork=joint(branch,0,-1,12);crownTips[i]=fork;fork.xRot=-.42F;
                bark(fork,-1.5F,-2,0,3,4,10,2,4);
                for(int k=0;k<3;k++){
                    var twig=joint(fork,(k-1)*1.5F,-1,3+k*2);
                    twig.yRot=(k-1)*.52F;twig.xRot=-.22F;
                    box(twig,0,48,-.9F,-1,0,1.8F,2,5+k%2);
                }
                if(willow)foliage(fork,0,-2,5,9,24,32);
                else moss(fork,-2,-2.8F,0,4,10,13);
            }
            face=joint(upper,0,-6,-7);
            mask=joint(face,0,0,0);
            box(mask,64,64,-5,-8,-.4F,10,9,.7F);
            box(mask,64,64,-2.6F,-.5F,-.8F,5.2F,1.2F,.5F);
            eyes=joint(face,0,0,0);
            for(int i=0;i<2;i++){
                int side=i==0?-1:1;
                box(eyes,96,0,side*2.5F-1.6F,-5,-1.1F,3.2F,1.25F,.35F);
                shutters[i]=joint(face,side*2.5F,-4,-1.3F);
                box(shutters[i],0,48,-2.6F,-4,-.9F,5.2F,9,1.3F);
            }
            heart=joint(trunk,0,-12,-9.6F);
            box(heart,64,64,-5,-5,-.4F,10,10,.5F);
            heartGlow=joint(heart,0,0,0);
            for(int i=0;i<5;i++)box(heartGlow,96,80,-3+(i%2)*2,-3+i*.8F,-1,4,3,.9F);
            for(int i=0;i<2;i++){
                int side=i==0?-1:1;
                heartCover[i]=joint(trunk,side*3,-12,-10.2F);
                box(heartCover[i],0,48,-3.3F,-5,-.7F,6.6F,10,1.5F);
            }
            moss(trunk,-10,-24.8F,-8,20,16,72);
            moss(upper,-7.8F,-24.6F,-6.8F,15,13,35);
            for(int i=0;i<10;i++){
                float x=(i%2==0?-1:1)*(9+r.nextFloat()),y=-4-r.nextFloat()*17,z=-5+r.nextFloat()*10;
                box(trunk,96,32,x-1.5F,y,z-1.4F,3,.6F,2.8F);
                box(trunk,64,32,x-.7F,y+.6F,z-.6F,1.4F,.9F,1.3F);
            }
        }
        private ModelPart joint(ModelPart parent,float x,float y,float z){
            var part=g.part(128,128);part.setPos(x,y,z);
            if(parent!=null)g.attach(parent,part);return part;
        }
        private void box(ModelPart p,int u,int v,float x,float y,float z,float w,float h,float d){
            g.box(p,u,v,x,y,z,w,h,d);count++;
        }
        private void bark(ModelPart p,float x,float y,float z,float w,float h,float d,int cols,int rows){
            // Large cores use the low-UV bark region. Outer plates use small material patches.
            box(p,0,0,x,y,z,w,h,d);
            for(int f=0;f<4;f++){
                boolean front=f<2;float span=front?w:d;
                for(int k=0;k<cols;k++)for(int l=0;l<rows;l++){
                    float a=span*k/cols,b=y+h*l/rows,t=.20F+r.nextFloat()*.50F;
                    int u=r.nextInt(9)==0?64:0,v=u==64?0:48;
                    float sw=span/cols*.93F,sh=h/rows*.94F;
                    if(front)box(p,u,v,x+a,b,f==0?z-t:z+d-.08F,sw,sh,t+.10F);
                    else box(p,u,v,f==2?x-t:x+w-.08F,b,z+a,t+.1F,sh,sw);
                }
            }
        }
        private void moss(ModelPart p,float x,float y,float z,float w,float d,int n){
            for(int i=0;i<n;i++){
                float a=x+r.nextFloat()*w,b=z+r.nextFloat()*d,s=.45F+r.nextFloat()*1.25F;
                box(p,64,0,a,y,b,s,.4F+r.nextFloat()*.5F,s);
                if(i%3==0)box(p,64,0,a,y+.25F,b,.55F,1+r.nextFloat()*3,.55F);
            }
        }
        private void foliage(ModelPart p,float x,float y,float z,float radius,int leaves,int vines){
            for(int i=0;i<leaves;i++){
                float a=x+(r.nextFloat()-.5F)*radius*2,b=z+(r.nextFloat()-.5F)*radius*1.4F,c=y-r.nextFloat()*3;
                float s=1.6F+r.nextFloat()*2.2F;box(p,64,0,a,c,b,s,s*.8F,s);
            }
            for(int i=0;i<vines;i++){
                float a=x+(r.nextFloat()-.5F)*radius*2,b=z+(r.nextFloat()-.5F)*radius*1.4F;
                box(p,64,0,a,y,b,.6F+r.nextFloat()*.45F,5+r.nextFloat()*9,.65F);
            }
        }
        @Override public void setupAnim(DeadBogMaster e,float walk,float amount,float age,float yaw,float pitch){
            float partial=Mth.clamp(age-e.tickCount,0,1),awake=e.awake(partial);
            // Root anchor is vanilla's 24 model units, independent of species scale.
            root.y=24F;root.xScale=root.yScale=root.zScale=scale;trunk.y=-5-4*awake;
            trunk.zRot=(willow?-.11F:.035F)*(1-awake*.4F);
            upper.zRot=(willow?.15F:-.04F)*(1-awake*.5F);
            crown.xRot=Mth.sin(age*.055F)*.025F*awake;
            // Hide the inner face and light in dormancy, not the bark shutters.
            mask.visible=eyes.visible=awake>.58F;
            for(int i=0;i<2;i++){
                int side=i==0?-1:1;shutters[i].x=side*(2.5F+3.1F*awake);
                shutters[i].yRot=side*awake*.55F;
            }
            float swing=0;
            if(e.state()==DeadBogMaster.WINDUP)swing=-.85F*Mth.clamp(e.age(partial)/Math.max(1,e.skill().windup),0,1);
            else if(e.state()==DeadBogMaster.RECOVER)swing=1.15F*(1-Mth.clamp(e.age(partial)/DeadBogBossRules.RECOVERY,0,1));
            for(int i=0;i<crownTips.length;i++)crownTips[i].visible=i>=e.broken();
            heart.visible=e.form()==3&&awake>.58F;
            for(int i=0;i<2;i++){
                int side=i==0?-1:1;
                heartCover[i].x=side*(3+(e.form()==3?5:0));
                heartCover[i].yRot=side*(e.form()==3?.75F:0);
            }
            if(e.isDeadOrDying())trunk.zRot+=.95F*Mth.clamp(e.deathAge(partial)/70F,0,1);
            for(int i=0;i<roots.length;i++){
                float step=Mth.cos(walk*.55F+i*Mth.TWO_PI/roots.length)*amount*awake;
                roots[i].xRot=-.06F-awake*.22F+step*.25F;
                knees[i].xRot=.16F+awake*.34F+Math.max(0,-step)*.45F;
            }
            for(int i=0;i<2;i++){
                int side=i==0?-1:1;
                int kind=switch(e.skill()){case SKY_LASH->2;case ROOT_GRASP->1;default->0;};
                float lift=willow&&kind==2?swing*.85F:0;
                float grasp=kind==1?swing*.38F:0;
                float sweep=kind==0?swing*(i==0?.85F:.42F):swing*.52F;
                arms[i].zRot=side*(-1.0F+awake*(1.22F-lift));
                arms[i].xRot=awake*(-.06F+swing*.32F);
                arms[i].yRot=side*sweep;
                elbows[i].zRot=side*(-.40F+awake*(.68F-lift*.45F));
                elbows[i].yRot=side*(swing*.38F+grasp);
                for(int k=0;k<3;k++)claws[i][k].zRot=side*awake*(.22F+grasp+swing*.28F+k*.08F);
            }
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,light,overlay,color);}
        void renderEyes(PoseStack pose,VertexConsumer out){
            pose.pushPose();root.translateAndRotate(pose);trunk.translateAndRotate(pose);
            if(heart.visible){
                pose.pushPose();heart.translateAndRotate(pose);
                heartGlow.render(pose,out,15728880,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);pose.popPose();
            }
            upper.translateAndRotate(pose);
            face.translateAndRotate(pose);eyes.render(pose,out,15728880,OverlayTexture.NO_OVERLAY,0xFFFFFFFF);pose.popPose();
        }
    }
}
