package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Physical copper ring behind the torso; the body pose supplies player rotation. */
public final class BadlandsCrownRenderer implements ICurioRenderer {
    private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/copper_mistress.png");
    private final HumanoidModel<LivingEntity> model=create();
    private static CubeListBuilder cube(int c,float x,float y,float z,float w,float h,float d){return CubeListBuilder.create().texOffs(c%4*64,c/4*64).addBox(x,y,z,w,h,d);}
    private static HumanoidModel<LivingEntity> create(){
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
        var body=mesh.getRoot().addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
        var ring=body.addOrReplaceChild("crown",CubeListBuilder.create(),PartPose.offset(0,4,5.5F));
        float radius=8.5F;
        for(int i=0;i<40;i++){
            double a=2*Math.PI*i/40;
            ring.addOrReplaceChild("arc"+i,cube(6,-.75F,-.42F,-.42F,1.5F,.84F,.84F),PartPose.offsetAndRotation((float)(radius*Math.cos(a)),(float)(radius*Math.sin(a)),0,0,0,(float)(a+Math.PI/2)));
        }
        for(int i=0;i<4;i++){
            double a=i*Math.PI/2;
            ring.addOrReplaceChild("gem"+i,cube(8,-.85F,-.85F,-.65F,1.7F,1.7F,1.3F),PartPose.offsetAndRotation((float)(radius*Math.cos(a)),(float)(radius*Math.sin(a)),0,0,0,(float)Math.PI/4));
        }
        return new HumanoidModel<>(LayerDefinition.create(mesh,256,256).bakeRoot());
    }
    @Override public <T extends LivingEntity,M extends EntityModel<T>> void render(ItemStack s,SlotContext c,PoseStack pose,RenderLayerParent<T,M> parent,MultiBufferSource buffer,int light,float walk,float amount,float partial,float age,float yaw,float pitch){
        if(c.entity().isInvisible())return;
        ICurioRenderer.followBodyRotations(c.entity(),model);
        model.body.getChild("crown").zRot=age*.035F;
        model.body.render(pose,buffer.getBuffer(RenderType.entityCutoutNoCull(TEX)),light,OverlayTexture.NO_OVERLAY);
    }
}
