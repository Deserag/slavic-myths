package org.slavicmyths.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.sirin.*;

/** Layered robe, crown and articulated mythic wings for Sirin. */
public final class SirinRenderer extends MobRenderer<Sirin,SirinRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/sirin.png");
    public SirinRenderer(EntityRendererProvider.Context c){super(c,new Model(),1.15F);addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));addLayer(new Wings(this));}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(SirinContent.TYPE.get(),SirinRenderer::new);}
    @Override public ResourceLocation getTextureLocation(Sirin e){return TEXTURE;}
    @Override public boolean shouldRender(Sirin e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(10));}
    @Override protected void scale(Sirin e,com.mojang.blaze3d.vertex.PoseStack pose,float partial){pose.scale(3F,3F,3F);}
    private static final class Wings extends RenderLayer<Sirin,Model>{
        private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/academy/magister_white.png");
        private final EndBossWingRig wings=new EndBossWingRig("sirin");
        Wings(SirinRenderer renderer){super(renderer);}
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,Sirin e,float limb,float amount,float partial,float age,float yaw,float pitch){
            if(e.isInvisible())return;
            float cast=castEnvelope(e.skill(),e.skillTick()+partial),beat=wingBeat(e.skill(),e.skillTick()+partial);
            float fold=e.deathTime>0?Mth.clamp((e.deathTime+partial)/20F,0,1):0;
            pose.pushPose();getParentModel().body.translateAndRotate(pose);
            pose.translate(0,1.5F,0);pose.scale(1F/48,-1F/48,-1F/48);
            wings.render(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE)),light,age,cast,true,e.phase(),fold,beat);
            pose.popPose();
        }
    }
    private static float smooth(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float castEnvelope(SirinSkill s,float t){if(s==SirinSkill.NONE)return 0;return smooth(t/Math.max(4F,s.impact-4))*smooth((s.duration-t)/8F);}
    private static float wingBeat(SirinSkill s,float t){
        if(s==SirinSkill.NONE)return 0;
        float pulse=0;for(int k=0;k<s.duration;k++)if(s.hits(k))pulse=Math.max(pulse,smooth(1-Math.abs(t-k)/5F));
        return pulse;
    }
    public static final class Model extends HumanoidModel<Sirin> {
        private final ModelPart hair,skirtL,skirtR,ribbonL,ribbonR,halo;
        private static final int IVORY=64,GOLD=96,PURPLE=128,HAIR=160,SKIN=192,DARK=224;
        Model(){super(bake());hair=head.getChild("hair");halo=head.getChild("halo");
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
            for(int i=0;i<3;i++){box(crown,GOLD,32,-.6F,-11.2F-i*.5F, -4.4F,1.2F,1.4F,.9F);}
            part(head,"crown",crown,0,0,0);
            var halo=CubeListBuilder.create();for(int i=0;i<32;i++){double a=i*Math.PI/16;
                box(halo,GOLD,32,(float)(Math.cos(a)*7)-.5F,(float)(Math.sin(a)*7)-.5F,0,1.1F,1.1F,.65F);
                if(i%8==0)box(halo,PURPLE,32,(float)(Math.cos(a)*7)-.8F,(float)(Math.sin(a)*7)-.8F,-.2F,1.6F,1.6F,1.1F);}
            part(head,"halo",halo,0,-6,5.4F);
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
            }
            return LayerDefinition.create(mesh,256,256).bakeRoot();
        }
        @Override public void setupAnim(Sirin e,float walk,float amount,float age,float yaw,float pitch){
            super.setupAnim(e,walk,amount,age,yaw,pitch);hat.visible=false;
            body.xRot=0;body.yRot=0;head.yRot=yaw*.01745F;head.xRot=pitch*.01745F;
            float time=e.skillTick()+age-e.tickCount;
            float cast=castEnvelope(e.skill(),time),strike=wingBeat(e.skill(),time);
            hair.xRot=-.16F+(float)Math.sin(age*.12)*.08F;
            halo.zRot=age*.012F;halo.yRot=0;
            leftLeg.xRot=.11F;rightLeg.xRot=.18F;skirtL.xRot=.08F;skirtR.xRot=.12F;
            ribbonL.xRot=-.26F+(float)Math.sin(age*.13)*.17F;ribbonR.xRot=-.26F+(float)Math.sin(age*.13+.8)*.17F;
            rightArm.xRot=-.2F;leftArm.xRot=-.15F;rightArm.zRot=-.18F;leftArm.zRot=.18F;
            if(e.skill()!=SirinSkill.NONE)switch(e.skill().kind){
                case TRIDENT->{rightArm.xRot=-.2F-1.1F*cast-.75F*strike;rightArm.zRot=-.18F-.28F*cast;body.yRot=-.24F*cast+.43F*strike;}
                case SPEAR->{rightArm.xRot=-.2F-1.15F*cast-.65F*strike;leftArm.xRot=-.15F-.85F*cast-.55F*strike;rightArm.zRot=-.18F-.45F*cast;leftArm.zRot=.18F+.45F*cast;body.xRot=.18F*strike;}
                case SONG->{rightArm.zRot=-.18F-1.05F*cast;leftArm.zRot=.18F+1.05F*cast;head.xRot-=.18F*cast+.12F*strike;body.xRot=-.08F*strike;}
                case VOID,WIND,WING->{rightArm.xRot=-.2F-.65F*cast-.45F*strike;leftArm.xRot=-.15F-.65F*cast-.45F*strike;rightArm.zRot=-.18F-.65F*cast;leftArm.zRot=.18F+.65F*cast;body.xRot=-.14F*cast+.28F*strike;}
            }
            if(e.skill().dive())body.xRot+=.60F*smooth((time-e.skill().impact+12)/8F)*smooth((e.skill().impact+8-time)/6F);
            var torso=EndBossPoseAttachment.torso(body);
            EndBossPoseAttachment.attach(torso,rightArm,-5,2,0);
            EndBossPoseAttachment.attach(torso,leftArm,5,2,0);
            EndBossPoseAttachment.attach(torso,rightLeg,-1.9F,12,0);
            EndBossPoseAttachment.attach(torso,leftLeg,1.9F,12,0);
        }
    }
}
