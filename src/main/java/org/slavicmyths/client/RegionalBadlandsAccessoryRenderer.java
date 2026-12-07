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
import org.slavicmyths.content.accessories.badlands.RegionalBadlandsAccessories;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Pixel-scale wearable ornaments, separate from the inventory item models. */
public final class RegionalBadlandsAccessoryRenderer implements ICurioRenderer {
    private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands_accessories.png");
    private final HumanoidModel<LivingEntity> model;private final String slot;
    private static void box(PartDefinition part,String name,int u,int v,float x,float y,float z,float w,float h,float d){
        part.addOrReplaceChild(name,CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d),PartPose.ZERO);
    }
    private static void band(PartDefinition part,int u,int v,float x,float y,float z,float h){
        box(part,"front",u,v,-x,y,-z,2*x,h,.5F);box(part,"back",u,v,-x,y,z-.5F,2*x,h,.5F);
        box(part,"left",u,v,-x,y,-z,.5F,h,2*z);box(part,"right",u,v,x-.5F,y,-z,.5F,h,2*z);
    }
    public RegionalBadlandsAccessoryRenderer(RegionalBadlandsAccessories.Spec spec,int index){
        slot=spec.slot();int u=index%4*32,v=index/4*32;
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();
        if(slot.equals("head")){
            var head=root.addOrReplaceChild("head",CubeListBuilder.create(),PartPose.ZERO);
            band(head,u,v,4.35F,-5.5F,4.35F,1.5F);
            if(spec.id().equals("petrification_crown")){
                for(int i=0;i<4;i++){float x=-3.9F+i*2.0F;box(head,"mask"+i,u+8,v+20,x,-7.3F,-4.95F,1.8F,2.4F,.8F);box(head,"crest"+i,u,v+20,x+.6F,-8.6F,-4.5F,.6F,1.5F,.6F);
                    for(int j=0;j<2;j++)box(head,"eye"+i+j,u+16,v+20,x+.25F+j*.85F,-6.8F,-5.03F,.45F,.45F,.15F);}
            }else if(spec.id().equals("jasper_crusher_headband")){
                for(int i=0;i<5;i++){float h=i==2?3.5F:i%2==1?2.5F:1.75F;box(head,"flame"+i,u,v+20,-3.6F+i*1.6F,-5.4F-h,-4.4F,1,h,.7F);}
                box(head,"central",u+8,v+20,-.8F,-6.5F,-5,1.6F,1.6F,.75F);
            }else{
                box(head,"gem",u+8,v+20,-.9F,-6.2F,-4.85F,1.8F,1.8F,.65F);
                if(spec.id().equals("agate_headband"))box(head,"drop",u,v+20,-.45F,-4.5F,-4.85F,.9F,1.3F,.5F);
                else for(int i:new int[]{-3,2})box(head,"plate"+i,u+8,v+20,i,-6,-4.55F,1,1.2F,.5F);
            }
        }else if(slot.equals("belt")){
            var body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
            band(body,u,v,4.4F,9,2.7F,1.8F);box(body,"buckle",u+8,v+20,-1.3F,8.7F,-3.25F,2.6F,2.3F,.8F);
            if(spec.id().equals("unbreakable_titan_belt"))for(int i=0;i<4;i++)box(body,"root"+i,u,v+20,-3.5F+i*2,10.6F,-2.8F,.6F,1.7F+(i%2),.5F);
            else box(body,"flame",u,v+20,-.45F,10.7F,-3.1F,.9F,1.4F,.6F);
        }else if(slot.equals("necklace")||slot.equals("charm")){
            var body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
            for(int i=0;i<9;i++){float x=(i-4)*.85F,y=.1F+2.6F*(1-Math.abs(i-4)/4F);box(body,"bead"+i,u,v,x-.4F,y,-2.65F,.8F,.8F,.55F);}
            if(slot.equals("charm")){
                box(body,"cord",u,v,-.15F,3,-2.6F,.3F,2,.3F);
                if(spec.id().equals("great_griffon_feather")){box(body,"cap",u+8,v+20,-1.3F,4.8F,-3,2.6F,1,.65F);box(body,"stem",u,v+20,-.45F,5.8F,-3,.9F,1.3F,.5F);}
                else {box(body,"pendant",u,v+20,-1.2F,4.8F,-3,2.4F,2.4F,.65F);box(body,"core",u+8,v+20,-.7F,5.3F,-3.6F,1.4F,1.4F,.25F);}
            }else{
                for(int i=-2;i<=2;i++){float x=i*1.35F,y=2.8F-Math.abs(i)*.45F,h=i==0?2:1.2F;box(body,"pendant"+i,u+8,v+20,x-.35F,y,-3,.7F,h,.5F);}
            }
        }else{
            for(String side:new String[]{"right_arm","left_arm"}){
                float x=side.equals("right_arm")?-1.5F:1.5F;var arm=root.addOrReplaceChild(side,CubeListBuilder.create(),PartPose.offset(side.equals("right_arm")?-5:5,2,0));
                box(arm,"ring",u,v,x-.65F,8.3F,-2.2F,1.3F,1.1F,.45F);box(arm,"gem",u+8,v+20,x-.45F,8.35F,-2.65F,.9F,.9F,.5F);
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
