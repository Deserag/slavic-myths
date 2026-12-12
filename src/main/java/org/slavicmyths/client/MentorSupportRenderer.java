package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import org.slavicmyths.entity.boss.end.academy.MentorSupport;
public final class MentorSupportRenderer extends EntityRenderer<MentorSupport>{
    public MentorSupportRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.35F;}
    private void block(PoseStack pose,MultiBufferSource buffers,int light,net.minecraft.world.level.block.Block block,float x,float y,float z,float sx,float sy,float sz){pose.pushPose();pose.translate(x,y,z);pose.scale(sx,sy,sz);Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(),pose,buffers,light,OverlayTexture.NO_OVERLAY);pose.popPose();}
    @Override public void render(MentorSupport e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));var dark=Blocks.POLISHED_BLACKSTONE;var bright=Blocks.AMETHYST_BLOCK;
        if(e.core()){pose.translate(0,.4,0);pose.mulPose(Axis.YP.rotationDegrees((e.tickCount+partial)*3));block(pose,buffers,15728880,bright,-.38F,0,-.38F,.76F,.76F,.76F);for(int i=0;i<4;i++){pose.mulPose(Axis.YP.rotationDegrees(90));block(pose,buffers,light,dark,-.5F,-.2F,.32F,.18F,1.1F,.18F);}}
        else if(e.root()){for(int i=0;i<5;i++){pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(i*72));pose.mulPose(Axis.ZP.rotationDegrees(i%2==0?20:-20));block(pose,buffers,light,dark,-.12F,0,.2F,.25F,1.35F,.25F);block(pose,buffers,15728880,bright,-.12F,1.25F,.2F,.25F,.45F,.25F);pose.popPose();}}
        else{block(pose,buffers,light,dark,-.32F,.78F,-.22F,.64F,.9F,.44F);block(pose,buffers,light,Blocks.CHISELED_DEEPSLATE,-.26F,1.7F,-.24F,.52F,.54F,.48F);block(pose,buffers,15728880,bright,-.13F,1.9F,.245F,.26F,.09F,.04F);for(int d:new int[]{-1,1}){block(pose,buffers,light,dark,d*.18F-.14F,0,-.15F,.28F,.8F,.3F);block(pose,buffers,light,Blocks.POLISHED_DEEPSLATE,d*.43F-.14F,.85F,-.15F,.28F,.85F,.3F);}
          block(pose,buffers,15728880,bright,.34F,.7F,.1F,.13F,e.kind()==1?1.7F:1.05F,.15F);if(e.kind()==2)block(pose,buffers,light,dark,.15F,.55F,.02F,.5F,.42F,.4F);if(e.kind()==3)block(pose,buffers,light,Blocks.COPPER_BLOCK,.25F,1.2F,.14F,.48F,.55F,.13F);
        }pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
    }
    @Override public ResourceLocation getTextureLocation(MentorSupport e){return ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png");}
}
