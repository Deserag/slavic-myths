package org.slavicmyths.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.creatures.end.sirin.*;

/** Player-proportioned articulated guard: layered robe, crown, hair and independent two-joint feather wings. */
public final class SirinGuardRenderer extends MobRenderer<SirinGuard,SirinGuardRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/sirin_guard.png");
    public SirinGuardRenderer(EntityRendererProvider.Context c){super(c,new Model(),.4F);addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(SirinGuardContent.TYPE.get(),SirinGuardRenderer::new);}
    @Override public ResourceLocation getTextureLocation(SirinGuard e){return TEXTURE;}
    @Override public boolean shouldRender(SirinGuard e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(2));}
    public static final class Model extends HumanoidModel<SirinGuard> {
        private final ModelPart wingL,wingR,tipL,tipR,hair,skirtL,skirtR,ribbonL,ribbonR;
        private static final int IVORY=64,GOLD=96,PURPLE=128,HAIR=160,SKIN=192,DARK=224;
        Model(){super(bake());wingL=body.getChild("wing_l");wingR=body.getChild("wing_r");tipL=wingL.getChild("tip");tipR=wingR.getChild("tip");hair=head.getChild("hair");
            skirtL=body.getChild("skirt_l");skirtR=body.getChild("skirt_r");ribbonL=body.getChild("ribbon_l");ribbonR=body.getChild("ribbon_r");}
        private static CubeListBuilder cube(int u,int v,float x,float y,float z,float w,float h,float d){return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);}
        private static void box(CubeListBuilder b,int u,int v,float x,float y,float z,float w,float h,float d){b.texOffs(u,v).addBox(x,y,z,w,h,d);}
        private static PartDefinition part(PartDefinition parent,String name,CubeListBuilder b,float x,float y,float z){
            return parent.addOrReplaceChild(name,b,PartPose.offset(x,y,z));
        }
        private static ModelPart bake(){
            var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();
            var head=root.getChild("head");
            var hair=cube(HAIR,0,-4.25F,-8.4F,-4.25F,8.5F,2.1F,8.5F);
            box(hair,HAIR,0,-4.35F,-6.5F,3.2F,8.7F,11.8F,2.1F);
            for(int s:new int[]{-1,1}){
                box(hair,HAIR,0,s<0?-4.5F:2.7F,-7,-3.9F,1.8F,10,6);
                box(hair,HAIR,0,s<0?-3.2F:1.9F,-8,-4.4F,1.3F,4,1);
                for(int i=0;i<4;i++)box(hair,HAIR,32,s<0?-4.15F+i*.9F:.5F+i*.9F,4-i*.5F,3.4F,.85F,3+i*.55F,1.7F);
            }
            part(head,"hair",hair,0,0,0);
            var crown=cube(GOLD,0,-4.5F,-8,-4.5F,9,1,1);
            box(crown,GOLD,0,-4.5F,-8,3.5F,9,1,1);
            for(int s:new int[]{-1,1}){
                box(crown,GOLD,0,s<0?-4.6F:3.6F,-8,-3.5F,1,1,7);
                for(int i=0;i<4;i++)box(crown,GOLD,32,s<0?-4.3F-i*.5F:3.3F+i*.5F,-8.3F-i*.7F,-1.7F,1.2F,1.5F,.8F);
            }
            box(crown,PURPLE,32,-1,-8.7F,-4.9F,2,2.1F,1);box(crown,GOLD,0,-.55F,-9.6F,-4.5F,1.1F,1,1);
            part(head,"crown",crown,0,0,0);
            var torso=cube(IVORY,0,-3.8F,0,-2.05F,7.6F,4.4F,4.1F);
            box(torso,IVORY,32,-3.3F,4.4F,-1.8F,6.6F,3.8F,3.6F);
            box(torso,PURPLE,0,-3.9F,8.2F,-2.2F,7.8F,3.8F,4.4F);
            box(torso,IVORY,0,-3.2F,1.7F,-2.45F,6.4F,2.6F,1.2F);
            box(torso,GOLD,0,-3.55F,7.8F,-2.25F,7.1F,1.2F,4.5F);
            box(torso,PURPLE,32,-.8F,2.4F,-3.05F,1.6F,1.8F,.45F);
            for(int s:new int[]{-1,1})for(int i=0;i<3;i++)box(torso,GOLD,32,s<0?-3.3F+i*.65F:2.55F-i*.65F,i*.7F,-2.6F,.75F,1,.65F);
            var body=root.addOrReplaceChild("body",torso,PartPose.ZERO);
            for(int s:new int[]{-1,1}){
                String side=s<0?"r":"l";float x=s*5F;
                var arm=cube(IVORY,0,s<0?-2.1F:-.9F,-2,-1.65F,3,7,3.3F);
                box(arm,SKIN,0,s<0?-1.9F:-.7F,5,-1.5F,2.7F,5,3);
                box(arm,PURPLE,0,s<0?-2.2F:-1F,5.5F,-1.8F,3.2F,2.4F,3.6F);
                box(arm,GOLD,0,s<0?-2.3F:-1.1F,7.6F,-1.85F,3.4F,.8F,3.7F);
                box(arm,GOLD,32,s<0?-2.5F:-1.1F,-2.3F,-2,3.6F,2.1F,4);
                part(root,s<0?"right_arm":"left_arm",arm,x,2,0);
                var leg=cube(IVORY,0,-1.7F,0,-1.8F,3.4F,12,3.6F);
                box(leg,GOLD,0,-1.9F,8.2F,-2,3.8F,.8F,4);
                box(leg,PURPLE,0,-1.8F,9,-2,3.6F,3,4);
                part(root,s<0?"right_leg":"left_leg",leg,s*1.9F,12,0);
                var skirt=cube(IVORY,32,s<0?-3.6F:0,0,-2.4F,3.6F,9.5F,1.1F);
                box(skirt,PURPLE,0,s<0?-4.4F:3.1F,0,-1.9F,1.3F,11,4.5F);
                box(skirt,GOLD,0,s<0?-4.5F:3.1F,10,-2,1.4F,1,4.6F);
                box(skirt,IVORY,0,s<0?-3.7F:0,0,1.6F,3.7F,11,1.3F);
                part(body,"skirt_"+side,skirt,0,9,0);
                var ribbon=cube(PURPLE,0,-1,0,-.5F,2,13,.75F);
                box(ribbon,GOLD,32,-1,11.5F,-.6F,2,1.5F,1);
                for(int i=0;i<3;i++)box(ribbon,GOLD,32,-.25F,2+i*3,-.67F,.5F,1.4F,.3F);
                part(body,"ribbon_"+side,ribbon,s*1.4F,8.8F,-2.8F);
                var wing=cube(IVORY,64,s<0?-8:0,-1,0,8,2,2.2F);
                box(wing,GOLD,32,s<0?-4:0,-1.4F,-.4F,4,2.8F,2.7F);
                for(int i=0;i<9;i++){
                    float a=1+i*.7F,fx=s<0?-a-1.6F:a;float len=6+i*.55F;
                    box(wing,i%2==0?IVORY:HAIR,64,fx,.6F+i*.18F,.3F,1.55F,len,1.2F);
                    box(wing,PURPLE,64,fx+.16F,.6F+i*.18F+len, .4F,1.2F,2.2F,1);
                    box(wing,IVORY,96,fx,.2F+i*.18F,-.25F,1.7F,3.6F,1.2F);
                }
                var w=part(body,"wing_"+side,wing,s*2.7F,2.5F,2.1F);
                var tip=cube(IVORY,64,s<0?-9:0,-.6F,0,9,1.8F,1.7F);
                for(int i=0;i<8;i++){
                    float a=i*1.15F,fx=s<0?-a-1.5F:a;float len=10-i*.65F;
                    box(tip,i%2==0?IVORY:HAIR,64,fx,.5F+i*.25F,0,1.5F,len,1.1F);
                    box(tip,PURPLE,64,fx+.15F,.5F+i*.25F+len,.1F,1.2F,2,1);
                    box(tip,HAIR,96,fx,.1F+i*.25F,-.35F,1.5F,4.2F,1);
                }
                part(w,"tip",tip,s*7.2F,0,.2F);
            }
            return LayerDefinition.create(mesh,256,256).bakeRoot();
        }
        @Override public void setupAnim(SirinGuard e,float walk,float amount,float age,float yaw,float pitch){
            super.setupAnim(e,walk,amount,age,yaw,pitch);hat.visible=false;
            boolean air=!e.onGround()&&!e.resting();float wave=(float)Math.sin(age*.46);
            wingL.zRot=air?-.42F+wave*.52F:.63F;wingR.zRot=-wingL.zRot;
            wingL.yRot=air?-.12F:-.95F;wingR.yRot=-wingL.yRot;
            tipL.zRot=air?-.18F+(float)Math.sin(age*.46-.8)*.46F:.55F;tipR.zRot=-tipL.zRot;
            tipL.yRot=air?0:-.5F;tipR.yRot=-tipL.yRot;
            hair.xRot=air?-.12F+(float)Math.sin(age*.15)*.055F:0;
            skirtL.xRot=leftLeg.xRot*.6F;skirtR.xRot=rightLeg.xRot*.6F;
            ribbonL.xRot=air?-.22F+(float)Math.sin(age*.2)*.14F:.04F;
            ribbonR.xRot=air?-.22F+(float)Math.sin(age*.2+.8)*.14F:.04F;
            if(air){leftLeg.xRot=.18F;rightLeg.xRot=.25F;body.xRot=(float)Math.clamp(-e.getDeltaMovement().y*.5,-.2,.2);}
            int t=e.attackTick();rightArm.xRot=air?-.22F:-.08F;leftArm.xRot=air?-.25F:-.08F;
            if(t>0)switch(e.profile()){
                case SWORDS->{rightArm.xRot=t<12?-1.7F+.9F*(t/12F):-.5F;leftArm.xRot=t>=12?-1.8F+.95F*((t-12)/18F):-.4F;rightArm.zRot=-.35F;leftArm.zRot=.35F;}
                case SPEAR->{rightArm.xRot=t<8?-1.1F:-1.65F;rightArm.zRot=-.12F;body.xRot=.22F;}
                case TRIDENT->{rightArm.xRot=t<16?-2.5F:-.7F;rightArm.zRot=-.3F;}
            }
            if(e.deathTime>0){wingL.zRot=.8F;wingR.zRot=-.8F;tipL.zRot=.6F;tipR.zRot=-.6F;}
        }
    }
}
