package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.creatures.water.DeadBogWispEntity;

public final class DeadBogWispRenderer extends EntityRenderer<DeadBogWispEntity> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/deadbog_wisp.png");
    private static final int[] COLORS={0xff77efbf,0xffffe69b,0xff85c9ff};
    private final ModelPart flame,core;
    public DeadBogWispRenderer(EntityRendererProvider.Context context){
        super(context);shadowRadius=0;
        var g=new FolkModelGeometry();
        flame=g.part(32,32);core=g.part(32,32);
        g.box(core,0,0,-1.5F,-1.5F,-1.5F,3,3,3);
        g.box(flame,0,0,-2.8F,-2,-1.1F,5.6F,4,2.2F);
        g.box(flame,0,0,-1.7F,-4,-1.3F,3.4F,3,2.6F);
        g.box(flame,0,0,-.6F,-6,-.6F,1.9F,2.5F,1.4F);
        g.box(flame,0,0,-1.1F,1.2F,-.7F,2.2F,2.5F,1.4F);
    }
    @Override public ResourceLocation getTextureLocation(DeadBogWispEntity e){return TEXTURE;}
    @Override public void render(DeadBogWispEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource out,int light){
        if(!e.isInvisible()){
            float age=e.tickCount+partial;
            pose.pushPose();pose.translate(0,.25+Math.sin(age*.12)*.08,0);
            pose.mulPose(Axis.YP.rotationDegrees(age*2.3F));
            float pulse=.9F+.10F*(float)Math.sin(age*.19);
            pose.scale(pulse,pulse,pulse);
            flame.render(pose,out.getBuffer(RenderType.entityTranslucent(TEXTURE)),15728880,OverlayTexture.NO_OVERLAY,
                (COLORS[e.color()]&0x00ffffff)|0x78000000);
            core.render(pose,out.getBuffer(RenderType.eyes(TEXTURE)),15728880,OverlayTexture.NO_OVERLAY,COLORS[e.color()]);
            pose.popPose();
        }
        super.render(e,yaw,partial,pose,out,light);
    }
}
