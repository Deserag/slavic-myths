package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.creatures.end.dragon.*;

/** Independently articulated quadruped using the original End dragon texture and glowing eyes. */
public final class EndFamilyDragonRenderer extends MobRenderer<EndFamilyDragon,EndFamilyDragonRenderer.Model> {
    private static final ResourceLocation TEXTURE=ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
    private static final ResourceLocation EYES=ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_eyes.png");
    public EndFamilyDragonRenderer(EntityRendererProvider.Context c){
        super(c,new Model(),.85F);
        addLayer(new EyesLayer<EndFamilyDragon,Model>(this){
            @Override public RenderType renderType(){return RenderType.eyes(EYES);}
        });
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(EndDragonContent.TYPE.get(),EndFamilyDragonRenderer::new);}
    @Override public ResourceLocation getTextureLocation(EndFamilyDragon e){return TEXTURE;}
    @Override protected void scale(EndFamilyDragon e,PoseStack pose,float partial){
        float s=e.profile().scale();pose.scale(s,s,s);shadowRadius=.85F*s;
    }
    @Override public boolean shouldRender(EndFamilyDragon e,Frustum f,double x,double y,double z){
        return e.shouldRender(x,y,z)&&f.isVisible(e.getBoundingBox().inflate(e.profile().length*.65));
    }
    public static final class Model extends EntityModel<EndFamilyDragon>{
        private final ModelPart root,body,head,jaw,neck;
        private final ModelPart[] tail=new ModelPart[4],legs=new ModelPart[4],shins=new ModelPart[4],wings=new ModelPart[2],tips=new ModelPart[2];
        Model(){
            root=bake();body=root.getChild("body");neck=body.getChild("neck");head=neck.getChild("head");jaw=head.getChild("jaw");
            ModelPart next=body;for(int i=0;i<4;i++){tail[i]=next.getChild("tail"+i);next=tail[i];}
            for(int i=0;i<4;i++){legs[i]=body.getChild("leg"+i);shins[i]=legs[i].getChild("shin");}
            for(int i=0;i<2;i++){wings[i]=body.getChild("wing"+i);tips[i]=wings[i].getChild("tip");}
        }
        private static CubeListBuilder cube(int u,int v,float x,float y,float z,float w,float h,float d){
            return CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d);
        }
        private static PartDefinition part(PartDefinition parent,String name,CubeListBuilder b,float x,float y,float z){
            return parent.addOrReplaceChild(name,b,PartPose.offset(x,y,z));
        }
        private static ModelPart bake(){
            var mesh=new MeshDefinition();var base=mesh.getRoot();
            var torso=cube(0,0,-7,-6,-14,14,12,28);
            for(int z=-10;z<=10;z+=7)torso.texOffs(220,53).addBox(-1,-9,z,2,4,4);
            var body=part(base,"body",torso,0,12,0);
            var neck=part(body,"neck",cube(192,104,-4,-4,-6,8,8,8),0,-3,-9);
            // Vanilla head UVs retained, including the emissive eye mask.
            var skull=cube(112,30,-8,-8,-10,16,16,16);
            skull.texOffs(176,44).addBox(-6,-1,-24,12,5,16);
            skull.texOffs(0,0).addBox(-5,-11,-5,2,4,6);
            skull.texOffs(0,0).mirror().addBox(3,-11,-5,2,4,6);
            skull.texOffs(112,0).addBox(-5,-3,-22,2,2,4);
            skull.texOffs(112,0).mirror().addBox(3,-3,-22,2,2,4);
            var head=part(neck,"head",skull,0,-1,-1);
            part(head,"jaw",cube(176,65,-6,0,-16,12,4,16),0,4,-8);
            var parent=body;
            for(int i=0;i<4;i++){
                float width=7-i*1.25F;
                var c=cube(192,104,-width/2,-width/2,0,width,width,8);
                c.texOffs(220,53).addBox(-1,-width/2-2,1,2,3,4);
                parent=part(parent,"tail"+i,c,0,0,i==0?14:8);
            }
            for(int i=0;i<4;i++){
                int sign=i%2==0?-1:1;
                float z=i<2?-8:8;
                var leg=part(body,"leg"+i,cube(0,0,-2,-1,-2,4,7,5),sign*6,2,z);
                var shin=cube(112,0,-1.6F,0,-1.6F,3.2F,5,3.2F);
                shin.texOffs(112,0).addBox(-2,4,-4,4,2,5);
                part(leg,"shin",shin,0,4,0);
            }
            for(int i=0;i<2;i++){
                int sign=i==0?-1:1;
                var wing=cube(112,88,sign<0?-24:0,-1.5F,-1,24,3,4);
                wing.texOffs(-56,88).addBox(sign<0?-24:0,0,2,24,0,24);
                for(int n=0;n<3;n++)wing.texOffs(112,88).addBox(sign<0?-7-7*n:7*n,0,3,2,1,20-n*3);
                var w=part(body,"wing"+i,wing,sign*6,-4,-7);
                var tip=cube(112,136,sign<0?-18:0,-1,-.5F,18,2,3);
                tip.texOffs(-56,144).addBox(sign<0?-18:0,0,1,18,0,17);
                part(w,"tip",tip,sign*24,0,0);
            }
            return LayerDefinition.create(mesh,256,256).bakeRoot();
        }
        @Override public void setupAnim(EndFamilyDragon e,float swing,float amount,float age,float yaw,float pitch){
            root.getAllParts().forEach(ModelPart::resetPose);
            // Proportional adult head rather than the oversized vanilla head pasted onto the body.
            float headScale=switch(e.profile()){case YOUNG->.68F;case JUVENILE->.60F;case ADULT->.54F;};
            head.xScale=headScale;head.yScale=headScale;head.zScale=headScale;
            boolean air=e.flying();int action=e.action(),t=e.attackTick();
            float s=Mth.sin(age*.24F),gait=Mth.cos(swing*.72F)*Math.min(amount,1);
            body.xRot=air?Mth.clamp((float)-e.getDeltaMovement().y*.5F,-.25F,.25F):.025F*Mth.sin(age*.12F);
            neck.xRot=air?-.06F:0;head.yRot=Mth.clamp(yaw*Mth.DEG_TO_RAD,-.45F,.45F);
            head.xRot=Mth.clamp(pitch*Mth.DEG_TO_RAD,-.3F,.3F);
            jaw.xRot=.06F+.025F*s;
            for(int i=0;i<4;i++){
                float sign=i==0||i==3?1:-1;
                legs[i].xRot=air?.36F:gait*sign*.65F;
                shins[i].xRot=air?-.65F:Math.max(0,-gait*sign)*.55F;
                tail[i].yRot=Mth.sin(age*.15F-i*.42F)*(.09F+(air?.04F:0));
                tail[i].xRot=air?.04F:.02F*Mth.cos(age*.2F-i*.3F);
            }
            for(int i=0;i<2;i++){
                float sign=i==0?-1:1;
                wings[i].visible=e.profile().winged();
                wings[i].xScale=e.profile()==EndDragonProfile.ADULT?44.6667F/42F:1F;
                wings[i].zRot=sign*(air?-.18F+.55F*Mth.cos(age*.29F):.68F);
                wings[i].yRot=sign*(air?.1F:.92F);
                tips[i].zRot=sign*(air?.18F+.4F*Mth.cos(age*.29F-.7F):.45F);
                tips[i].yRot=sign*(air?.05F:.75F);
            }
            if(t>0){
                float hit=Mth.sin(Math.min(1,t/16F)*Mth.PI);
                switch(action){
                    case EndFamilyDragon.BITE->{jaw.xRot=.75F*hit;neck.xRot=.25F*hit;head.xRot=-.25F*hit;}
                    case EndFamilyDragon.TAIL->{for(int i=0;i<4;i++)tail[i].yRot=.6F*hit*(i+1)/4F;}
                    case EndFamilyDragon.SWIPE->{legs[0].xRot=-1.05F*hit;head.yRot=.2F*hit;}
                    case EndFamilyDragon.BREATH->{jaw.xRot=.9F*hit;neck.xRot=-.3F*hit;head.xRot=-.15F*hit;}
                    case EndFamilyDragon.DIVE->{body.xRot=.4F*hit;legs[0].xRot=.65F;legs[1].xRot=.65F;}
                    case EndFamilyDragon.WING->{wings[0].zRot=-.9F*hit;wings[1].zRot=.9F*hit;}
                    default->{}
                }
            }
            if(e.deathTime>0){jaw.xRot=.15F;wings[0].zRot=.65F;wings[1].zRot=-.65F;}
        }
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer buffer,int light,int overlay,int color){root.render(pose,buffer,light,overlay,color);}
    }
}
