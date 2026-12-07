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
import org.slavicmyths.content.accessories.EarlyAccessories;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Physical jewelry model, separate from the inventory sprite. */
public final class EarlyAccessoryRenderer implements ICurioRenderer {
    private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/early_accessories.png");
    private final HumanoidModel<LivingEntity> model;private final String slot;
    private static void box(PartDefinition part,String name,int u,int v,float x,float y,float z,float w,float h,float d){
        part.addOrReplaceChild(name,CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d),PartPose.ZERO);
    }
    private static void band(PartDefinition part,int u,int v,float x,float y,float z,float h){
        box(part,"front",u,v,-x,y,-z,2*x,h,.45F);box(part,"back",u,v,-x,y,z-.45F,2*x,h,.45F);
        box(part,"left",u,v,-x,y,-z,.45F,h,2*z);box(part,"right",u,v,x-.45F,y,-z,.45F,h,2*z);
    }
    public EarlyAccessoryRenderer(EarlyAccessories.Spec spec,int index){
        slot=spec.slot();int u=(index%4)*32,v=(index/4)*32;
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();
        if(slot.equals("head")){
            var head=root.addOrReplaceChild("head",CubeListBuilder.create(),PartPose.ZERO);
            band(head,u,v,4.35F,-4.8F,4.35F,1.35F);
            box(head,"ornament",u,v+20,-1,-5.2F,-4.8F,2,2,.6F);
            if(spec.uncommon()){box(head,"gem",u+8,v+20,-.55F,-4.8F,-5.05F,1.1F,1.1F,.35F);for(int x:new int[]{-3,2})box(head,"bead"+x,u,v+20,x,-3.5F,-4.6F,.5F,1.5F,.5F);}
        }else if(slot.equals("belt")){
            var body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
            band(body,u,v,4.4F,9,2.7F,1.8F);
            box(body,"buckle",u,v+20,-1.3F,8.8F,-3.1F,2.6F,2.3F,.7F);
            if(spec.uncommon())for(int x:new int[]{-3,2})box(body,"ribbon"+x,u+8,v+20,x,11,-2.8F,1,3,.4F);
        }else if(slot.equals("necklace")||slot.equals("charm")){
            var body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
            for(int i=0;i<9;i++){float x=(i-4)*.85F,y=.1F+2.6F*(1-Math.abs(i-4)/4F);box(body,"bead"+i,u,v,x-.4F,y,-2.65F,.8F,.8F,.55F);}
            box(body,"pendant",u,v+20,-.9F,slot.equals("charm")?5:3,-3,1.8F,1.8F,.5F);
            if(slot.equals("charm"))box(body,"cord",u,v,-.15F,3,-2.6F,.3F,2,.3F);
        }else{
            for(String side:new String[]{"right_arm","left_arm"}){
                float x=side.equals("right_arm")?-1.5F:1.5F;var arm=root.addOrReplaceChild(side,CubeListBuilder.create(),PartPose.offset(side.equals("right_arm")?-5:5,2,0));
                box(arm,"ring",u,v,x-.65F,8.3F,-2.2F,1.3F,1.1F,.45F);
                if(spec.uncommon())box(arm,"gem",u,v+20,x-.35F,8.45F,-2.65F,.7F,.7F,.5F);
            }
        }
        model=new HumanoidModel<>(LayerDefinition.create(mesh,128,128).bakeRoot());
    }
    @Override public <T extends LivingEntity,M extends EntityModel<T>> void render(ItemStack s,SlotContext c,PoseStack pose,RenderLayerParent<T,M> parent,MultiBufferSource buffer,int light,float walk,float amount,float partial,float age,float yaw,float pitch){
        if(c.entity().isInvisible())return;
        ICurioRenderer.followBodyRotations(c.entity(),model);
        var out=buffer.getBuffer(RenderType.entityCutoutNoCull(TEX));pose.pushPose();
        if(slot.equals("head")){AccessoryBodyFit.applyHead(pose,AccessoryBodyFit.headArmored(c.entity()));model.head.render(pose,out,light,OverlayTexture.NO_OVERLAY);}
        else if(slot.equals("ring")){(c.index()==0?model.rightArm:model.leftArm).render(pose,out,light,OverlayTexture.NO_OVERLAY);}
        else{AccessoryBodyFit.apply(pose,AccessoryBodyFit.armored(c.entity()));model.body.render(pose,out,light,OverlayTexture.NO_OVERLAY);}
        pose.popPose();
    }
}
