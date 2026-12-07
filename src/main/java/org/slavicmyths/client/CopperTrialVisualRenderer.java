package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialVisual;

/** Stepped crystal/ore meshes; no world block changes, no per-frame mesh allocation. */
public final class CopperTrialVisualRenderer extends EntityRenderer<CopperTrialVisual> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/copper_mistress.png");
    private final FolkModelGeometry g=new FolkModelGeometry();
    private final ModelPart spike=g.part(256,256);
    private final ModelPart[] ores=new ModelPart[3];
    private void b(ModelPart p,int c,float x,float y,float z,float w,float h,float d){g.box(p,(c%4)*64,(c/4)*64,x,y,z,w,h,d);}
    public CopperTrialVisualRenderer(EntityRendererProvider.Context c){
        super(c);
        b(spike,6,-5,0,-5,10,7,10);
        b(spike,8,-4,7,-4,8,7,8);
        b(spike,6,-3,14,-3,6,6,6);
        b(spike,8,-2,20,-2,4,4,4);
        b(spike,9,-1,24,-1,2,2,2);
        b(spike,7,-4.8F,2,-5.1F,2,5,.5F);
        for(int i=0;i<3;i++){
            ModelPart ore=ores[i]=g.part(256,256);
            b(ore,13,-4,-4,-4,8,8,8);int color=i==0?6:i==1?10:7;
            b(ore,color,-3,-2,-4.15F,3,3,.3F);b(ore,color,1,1,-4.15F,2,2,.3F);
            b(ore,color,4,-3,-2,.3F,4,3);b(ore,color,-2,4,-3,3,.3F,3);
            b(ore,color,-4.3F,0,-1,.3F,2,3);b(ore,color,1,-3,4,2,4,.3F);
        }
    }
    @Override public ResourceLocation getTextureLocation(CopperTrialVisual e){return TEXTURE;}
    @Override public void render(CopperTrialVisual e,float yaw,float partial,PoseStack pose,MultiBufferSource out,int light){
        float age=e.age()+partial;pose.pushPose();ModelPart model=spike;
        if(e.kind()==0){
            float grow=Mth.clamp((age-e.delay()+5)/5,0,1)*Mth.clamp((e.delay()+14-age)/6,0,1);
            if(grow<=0){pose.popPose();return;}
            pose.scale(1,grow,1);
        }else if(e.kind()==1){
            float fall=Mth.clamp((age-e.delay()+12)/12,0,1);
            pose.translate(0,1.625+(e.height()-1.625)*(1-fall*fall),0);
            pose.mulPose(Axis.ZP.rotationDegrees(180));
        }else {
            model=ores[Math.clamp(e.material(),0,2)];
            pose.mulPose(Axis.YP.rotationDegrees(age*18));pose.mulPose(Axis.XP.rotationDegrees(age*11));
        }
        model.render(pose,out.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),light,OverlayTexture.NO_OVERLAY,0xffffffff);
        pose.popPose();super.render(e,yaw,partial,pose,out,light);
    }
}
