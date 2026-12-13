package org.slavicmyths.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.sirin.*;

/** Layered robe, crown and articulated mythic wings for Sirin. */
public final class SirinRenderer extends MobRenderer<Sirin,SirinRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/sirin.png");
    public SirinRenderer(EntityRendererProvider.Context c){super(c,new Model(),1.15F);addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(SirinContent.TYPE.get(),SirinRenderer::new);}
    @Override public ResourceLocation getTextureLocation(Sirin e){return TEXTURE;}
    @Override public boolean shouldRender(Sirin e,Frustum f,double x,double y,double z){return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(10));}
    @Override protected void scale(Sirin e,com.mojang.blaze3d.vertex.PoseStack pose,float partial){pose.scale(3F,3F,3F);}
    public static final class Model extends HumanoidModel<Sirin> {
        private final ModelPart[] wings=new ModelPart[2];
        private final ModelPart hair,skirtL,skirtR,ribbonL,ribbonR,halo;
        private static final int IVORY=64,GOLD=96,PURPLE=128,HAIR=160,SKIN=192,DARK=224;
        Model(){super(bake());wings[0]=body.getChild("wing_l");wings[1]=body.getChild("wing_r");hair=head.getChild("hair");halo=head.getChild("halo");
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
                var base=CubeListBuilder.create();
                feather(base,s,IVORY,2,-1.7F,0,6,5.3F,3.8F);
                feather(base,s,GOLD,3,-2.05F,-.2F,5,1.7F,3.4F);
                var wing=part(body,"wing_"+side,base,s*2.7F,2.4F,2.5F);

                var inner=CubeListBuilder.create();
                feather(inner,s,IVORY,6,-2.2F,.2F,12.6F,4.2F,3.1F);
                feather(inner,s,HAIR,7,-.5F,2.1F,10,5.1F,2.0F);
                feather(inner,s,GOLD,6.1F,-2.5F,-.08F,12.2F,.95F,2.8F);
                for(int i=0;i<5;i++){
                    feather(inner,s,i%2==0?IVORY:HAIR,1.8F+i*2.38F,1.7F-i*.38F,
                        .25F+i*.14F,2.8F,6.2F+i*1.25F,1.8F);
                    feather(inner,s,PURPLE,2F+i*2.38F,6.9F+i*.87F,
                        .43F+i*.14F,2.35F,1.8F,1.48F);
                }
                var main=part(wing,"main",inner,s*4.3F,-.4F,.5F);
                var outer=CubeListBuilder.create();
                feather(outer,s,IVORY,4.8F,-2.6F,.25F,10.8F,3.8F,2.65F);
                feather(outer,s,HAIR,6.6F,-.8F,2F,10.2F,3.5F,1.8F);
                var tip=part(main,"tip",outer,s*11.2F,-1.05F,.65F);
                var quills=CubeListBuilder.create();
                for(int i=0;i<6;i++){
                    float featherX=1.05F+i*2.26F, y=-.85F-i*.48F, z=.22F+i*.12F;
                    float length=9.7F+i*.92F;
                    feather(quills,s,i%2==0?IVORY:HAIR,featherX,y,z,2.65F,length,1.75F);
                    feather(quills,s,PURPLE,featherX+.16F,y+length-1.6F,z+.16F,2.05F,3.2F,1.38F);
                    feather(quills,s,IVORY,featherX-.18F,y+.5F,z-.57F,1.65F,4.6F+i*.28F,.93F);
                }
                part(tip,"quills",quills,0,0,0);
                for(int tier=0;tier<2;tier++){
                    var coverts=CubeListBuilder.create();
                    feather(coverts,s,HAIR,3.8F,-1,0,8.5F,2.25F,2.6F);
                    feather(coverts,s,IVORY,4.2F,-1.34F,-.15F,7.3F,1.3F,1.8F);
                    var lower=part(body,"lower_"+side+"_"+tier,coverts,s*2.7F,5.6F+tier*2.3F,3.7F+tier*1.1F);
                    var fan=CubeListBuilder.create();
                    for(int i=0;i<4;i++){
                        float xFan=1.2F+i*1.9F,yFan=-i*.34F,zFan=i*.17F;
                        float length=4.2F+i*1.25F;
                        feather(fan,s,i%2==0?IVORY:HAIR,xFan,yFan,zFan,2.18F,length,1.55F);
                        feather(fan,s,PURPLE,xFan+.12F,yFan+length-1,zFan+.12F,1.65F,2.1F,1.17F);
                    }
                    part(lower,"fan",fan,s*6.2F,.15F,.35F);
                }

            }
            return LayerDefinition.create(mesh,256,256).bakeRoot();
        }
        private static void feather(CubeListBuilder layer,int side,int color,float x,float y,float z,float width,float height,float depth){
            box(layer,color,64,side*x-width*.5F,y,z,width,height,depth);
        }

        @Override public void setupAnim(Sirin e,float walk,float amount,float age,float yaw,float pitch){
            super.setupAnim(e,walk,amount,age,yaw,pitch);hat.visible=false;
            body.xRot=0;body.yRot=0;head.yRot=yaw*.01745F;head.xRot=pitch*.01745F;
            float time=e.skillTick();
            float cast=e.skill()==SirinSkill.NONE?0:Mth.sin(Mth.clamp((time+age-e.tickCount)/e.skill().duration,0F,1F)*Mth.PI);
            boolean strike=e.skill().kind==SirinSkill.Kind.WING||e.skill().kind==SirinSkill.Kind.WIND;
            float movement=Mth.clamp(amount,0,1);
            float extension=Math.max(movement*.62F,cast*(strike?1F:.36F));
            float wave=Mth.sin(age*(.13F+.09F*movement))*(.045F+.17F*movement);
            float fold=e.deathTime>0?Mth.clamp(e.deathTime/20F,0,1):0;
            for(int j=0;j<wings.length;j++){
                float sign=j==0?1F:-1F;
                var root=wings[j];
                var main=root.getChild("main");
                var tip=main.getChild("tip");
                var quills=tip.getChild("quills");
                root.yRot=sign*(-.84F+extension*.65F-fold*.15F);
                root.zRot=sign*(.39F-extension*.77F+wave+fold*.38F);
                main.yRot=sign*(-.36F+extension*.29F);
                main.zRot=sign*(.24F-extension*.48F+wave*.44F);
                tip.yRot=sign*(-.42F+extension*.37F);
                tip.zRot=sign*(.19F-extension*.42F+wave*.65F);
                quills.zRot=sign*(wave*.35F-extension*.09F);
                String side=j==0?"l":"r";
                for(int tier=0;tier<2;tier++){
                    var lower=body.getChild("lower_"+side+"_"+tier);
                    lower.visible=tier==0||e.phase()==3;
                    lower.yRot=sign*(-.91F+tier*.32F+extension*.48F);
                    lower.zRot=sign*(.43F+tier*.17F-extension*.20F+wave*.55F+fold*.07F);
                    var fan=lower.getChild("fan");
                    fan.yRot=sign*(-.29F+extension*.17F);
                    fan.zRot=sign*(.15F-extension*.15F+wave*.35F);
                }

            }
            hair.xRot=-.16F+(float)Math.sin(age*.12)*.08F;
            halo.zRot=age*.012F;halo.yRot=0;
            leftLeg.xRot=.11F;rightLeg.xRot=.18F;skirtL.xRot=.08F;skirtR.xRot=.12F;
            ribbonL.xRot=-.26F+(float)Math.sin(age*.13)*.17F;ribbonR.xRot=-.26F+(float)Math.sin(age*.13+.8)*.17F;
            rightArm.xRot=-.2F;leftArm.xRot=-.15F;rightArm.zRot=-.18F;leftArm.zRot=.18F;
            if(e.skill()!=SirinSkill.NONE)switch(e.skill().kind){
                case TRIDENT->{rightArm.xRot=-.5F-1.6F*cast;rightArm.zRot=-.22F;}
                case SPEAR->{rightArm.xRot=-.4F-1.4F*cast;leftArm.xRot=-.4F-1.2F*cast;rightArm.zRot=-.45F*cast;leftArm.zRot=.45F*cast;}
                case SONG->{rightArm.zRot=-1.05F*cast;leftArm.zRot=1.05F*cast;head.xRot=-.18F*cast;}
                case VOID,WIND,WING->{rightArm.xRot=-.4F-1.1F*cast;leftArm.xRot=-.4F-1.1F*cast;rightArm.zRot=-.65F*cast;leftArm.zRot=.65F*cast;}
            }
            if(e.skill().dive()&&time>=e.skill().impact-10&&time<=e.skill().impact+3)body.xRot=.5F;
        }
    }
}
