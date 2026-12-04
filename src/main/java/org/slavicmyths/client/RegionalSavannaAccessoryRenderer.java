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
import org.slavicmyths.savanna.RegionalSavannaAccessories;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Slot-specific wearable previews in the same palette as the inventory sprites. */
public final class RegionalSavannaAccessoryRenderer implements ICurioRenderer {
    private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/savanna_accessories.png");
    private final HumanoidModel<LivingEntity> model;private final String slot;
    private static void box(PartDefinition part,String name,int u,int v,float x,float y,float z,float w,float h,float d){
        part.addOrReplaceChild(name,CubeListBuilder.create().texOffs(u,v).addBox(x,y,z,w,h,d),PartPose.ZERO);
    }
    private static void band(PartDefinition part,int u,int v,float x,float y,float z,float h){
        box(part,"front",u,v,-x,y,-z,2*x,h,.5F);box(part,"back",u,v,-x,y,z-.5F,2*x,h,.5F);
        box(part,"left",u,v,-x,y,-z,.5F,h,2*z);box(part,"right",u,v,x-.5F,y,-z,.5F,h,2*z);
    }
    private static void cord(PartDefinition body,int u,int v,float offset){
        for(int i=0;i<9;i++){float x=(i-4)*.85F,y=.1F+2.6F*(1-Math.abs(i-4)/4F)+offset;box(body,"bead"+offset+"_"+i,u,v,x-.4F,y,-2.65F,.8F,.65F,.55F);}
    }
    private static void feather(PartDefinition p,String name,int u,int v,float x,float y,float z,float h){
        box(p,name+"_shaft",u,v,x-.12F,y,z,.24F,h,.45F);
        box(p,name+"_plume",u+8,v+20,x-.4F,y+.25F,z-.15F,.8F,h*.72F,.35F);
    }
    public RegionalSavannaAccessoryRenderer(RegionalSavannaAccessories.Spec spec,int index){
        slot=spec.slot();String id=spec.id();int u=index%4*32,v=index/4*32;
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();
        if(slot.equals("head")){
            var head=root.addOrReplaceChild("head",CubeListBuilder.create(),PartPose.ZERO);
            band(head,u,v,4.35F,-5.5F,4.35F,1.3F);
            box(head,"gem",u+8,v+20,-.8F,-6,-4.8F,1.6F,1.6F,.6F);
            feather(head,"left_feather",u,v,-3,-5,-4.6F,2.8F);
            feather(head,"right_feather",u,v,3,-5,-4.6F,2.8F);
        }else if(slot.equals("belt")){
            var body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
            band(body,u,v,4.4F,9,2.7F,1.8F);
            box(body,"buckle",u+8,v+20,-1.2F,8.8F,-3.3F,2.4F,2.1F,.7F);
            for(int i=0;i<4;i++)feather(body,"tassel"+i,u,v,-3.2F+2.1F*i,10.6F,-2.9F,1.5F+(i%2));
        }else if(slot.equals("necklace")||slot.equals("charm")){
            var body=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);cord(body,u,v,0);
            if(slot.equals("charm")){
                box(body,"cord",u,v,-.15F,3,-2.6F,.3F,1.4F,.3F);
                if(id.equals("steppe_wind_charm")){
                    box(body,"sun_disk",u,v+20,-1.25F,4.1F,-3,2.5F,2.5F,.5F);
                    box(body,"sun_core",u+8,v+20,-.8F,4.55F,-3.55F,1.6F,1.6F,.3F);
                    for(int i=0;i<3;i++){box(body,"ray_l"+i,u,v+20,-1.6F,4.4F+.7F*i,-3,.4F,.4F,.45F);box(body,"ray_r"+i,u,v+20,1.2F,4.4F+.7F*i,-3,.4F,.4F,.45F);}
                }else{
                    box(body,"amber",u+8,v+20,-1.1F,4.1F,-3,2.2F,2.6F,.8F);
                    box(body,"amber_tip",u+8,v+20,-.55F,6.65F,-3,.9F,.6F,.6F);
                    box(body,"wrap",u,v,-1.2F,5.1F,-3.5F,2.4F,.35F,.3F);
                }
            }else if(id.equals("steppe_feather_necklace")){
                for(int i=-2;i<=2;i++)feather(body,"plume"+i,u,v,i*1.25F,2.4F-Math.abs(i)*.35F,-3,2.1F-.2F*Math.abs(i));
            }else{
                if(id.equals("steppe_warlord_necklace"))cord(body,u,v,1.2F);
                for(int i=-2;i<=2;i++){float y=2.8F-Math.abs(i)*.45F+(id.equals("steppe_warlord_necklace")?.8F:0);
                    box(body,"fang"+i,u+8,v+20,i*1.35F-.32F,y,-3,.64F,i==0?1.8F:1.15F,.5F);}
            }
        }else{
            for(String side:new String[]{"right_arm","left_arm"}){
                float x=side.equals("right_arm")?-1.5F:1.5F;var arm=root.addOrReplaceChild(side,CubeListBuilder.create(),PartPose.offset(side.equals("right_arm")?-5:5,2,0));
                box(arm,"ring",u,v,x-.65F,8.3F,-2.2F,1.3F,1.1F,.45F);
                if(id.equals("steppe_twin_shard_ring")){
                    box(arm,"shard_a",u+8,v+20,x-.6F,8.05F,-2.7F,.45F,1.15F,.55F);
                    box(arm,"shard_b",u+8,v+20,x+.02F,7.85F,-2.7F,.5F,1.35F,.55F);
                }else if(id.equals("steppe_claw_ring")){
                    box(arm,"claw",u+8,v+20,x-.35F,7.8F,-2.7F,.7F,1.3F,.5F);
                }else if(id.equals("steppe_skull_ring")){
                    box(arm,"skull",u+8,v+20,x-.55F,8.1F,-2.7F,1.1F,.8F,.55F);
                    box(arm,"jaw",u+8,v+20,x-.28F,8.85F,-2.7F,.56F,.45F,.4F);
                }else box(arm,"gem",u+8,v+20,x-.45F,8.15F,-2.65F,.9F,1.05F,.5F);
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
