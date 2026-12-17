package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.marine.StratimBirdContent;
import org.slavicmyths.marine.StratimBirdHeadBlock;

public final class StratimBirdHeadRenderer implements BlockEntityRenderer<StratimBirdHeadBlock.Tile>{
    private static final ResourceLocation TEXTURE=
        ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    private final StratimBirdModel model=new StratimBirdModel();
    private final TrophyModelFit fit=TrophyModelFit.measure(24,i->{var capture=new TrophyHeadsClient.Capture();var pose=new PoseStack();pose.scale(1,-1,1);model.renderTrophy(pose,capture,15728880,0,i*17F);return capture.bounds();},2,2,2);
    public StratimBirdHeadRenderer(BlockEntityRendererProvider.Context context){}
    @Override public void render(StratimBirdHeadBlock.Tile tile,float partial,PoseStack pose,
        MultiBufferSource out,int light,int overlay){
        if(tile.getLevel()==null)return;
        Direction face=tile.getBlockState().getValue(StratimBirdHeadBlock.FACING);
        float angle=switch(face){
            case NORTH->0;case EAST->90;case SOUTH->180;case WEST->270;default->0;
        };
        pose.pushPose();
        // Center of the resized 2x2x2 volume.
        pose.translate(.5+(face.getClockWise().getStepX()+face.getStepX())*.5,
            0,.5+(face.getClockWise().getStepZ()+face.getStepZ())*.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        fit.apply(pose);pose.scale(1,-1,1);
        model.renderTrophy(pose,out.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
            light,overlay,tile.getLevel().getGameTime()+partial);
        pose.popPose();
    }
    @Override public AABB getRenderBoundingBox(StratimBirdHeadBlock.Tile tile){
        var p=tile.getBlockPos();
        return new AABB(p).inflate(4);
    }
    public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerBlockEntityRenderer(StratimBirdContent.HEAD_TILE.get(),StratimBirdHeadRenderer::new);
    }
}
