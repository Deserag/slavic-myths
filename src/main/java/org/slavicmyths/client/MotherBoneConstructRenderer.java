package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.dragonmother.*;

/** Shared original bone atlas and lightweight articulated temporary geometry. */
public final class MotherBoneConstructRenderer extends EntityRenderer<MotherBoneConstruct>{
    private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/end/mother_of_dragons.png");
    private final FolkModelGeometry g=new FolkModelGeometry();
    private final ModelPart spike=g.part(512,512),hands=g.part(512,512),cage=g.part(512,512);
    private final ModelPart[] palms=new ModelPart[2];
    private final ModelPart[][] fingers=new ModelPart[2][4];
    private void b(ModelPart p,int tile,float x,float y,float z,float w,float h,float d){g.box(p,tile%4*128,tile/4*128,x,y,z,w,h,d);}
    private ModelPart part(ModelPart p,float x,float y,float z){var q=g.part(512,512);g.attach(p,q);q.setPos(x,y,z);return q;}
    public MotherBoneConstructRenderer(EntityRendererProvider.Context c){super(c);
        b(spike,4,-8,0,-8,16,14,16);b(spike,5,-6,14,-6,12,13,12);
        b(spike,4,-4,27,-4,8,11,8);b(spike,5,-2,38,-2,4,10,4);
        for(int i=0;i<2;i++){
            int s=i==0?-1:1;
            var palm=palms[i]=part(hands,s*18,0,0);
            b(palm,4,-5,0,-5,10,19,10);b(palm,5,-9,16,-7,18,14,14);
            b(palm,7,-4,18,-7.2F,8,7,1);
            for(int j=0;j<4;j++){
                var finger=fingers[i][j]=part(palm,-7+j*4.5F,28,0);
                b(finger,5,-2,0,-2.5F,4,13-j%2*2,5);
                var joint=part(finger,0,11-j%2*2,0);joint.xRot=.6F;b(joint,4,-1.7F,0,-2,3.4F,9,4);
            }
            var thumb=part(palm,s*-9,21,0);thumb.zRot=s*.7F;b(thumb,5,-2,0,-3,4,12,6);
        }
        for(int i=0;i<10;i++){
            double a=2*Math.PI*i/10;var rib=part(cage,(float)(32*Math.cos(a)),0,(float)(32*Math.sin(a)));
            rib.zRot=.13F;rib.yRot=(float)-a;
            b(rib,4,-4,0,-4,8,22,8);b(rib,5,-3,22,-3,6,20,6);b(rib,4,-2,42,-2,4,11,4);
            var upper=part(rib,0,48,0);upper.zRot=.42F;b(upper,5,-2.2F,0,-2.2F,4.4F,10,4.4F);
        }
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MotherDragonContent.BONE.get(),MotherBoneConstructRenderer::new);}
    @Override public ResourceLocation getTextureLocation(MotherBoneConstruct e){return TEX;}
    @Override public void render(MotherBoneConstruct e,float yaw,float partial,PoseStack pose,MultiBufferSource out,int light){
        float age=e.age()+partial,grow=Mth.clamp(age/6,0,1)*Mth.clamp((e.life()-age)/5,0,1);
        pose.pushPose();pose.scale(1,grow,1);
        if(e.kind()==MotherBoneConstruct.HANDS){
            for(int i=0;i<2;i++){int s=i==0?-1:1;palms[i].zRot=s*(.45F-.85F*grow);for(var finger:fingers[i])finger.xRot=.25F+.85F*grow;}
        }
        var model=e.kind()==MotherBoneConstruct.HANDS?hands:e.kind()==MotherBoneConstruct.CAGE?cage:spike;
        model.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(TEX)),light,OverlayTexture.NO_OVERLAY,0xffffffff);
        pose.popPose();super.render(e,yaw,partial,pose,out,light);
    }
}
