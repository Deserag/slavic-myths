package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.world.dimensions.end.LighthouseBlocks;
import org.slavicmyths.world.dimensions.end.LighthouseCoreBlock;
import org.slavicmyths.world.dimensions.end.LighthousePlan;

/** One optical beam per monument. The decorative rotating models have been removed. */
public final class GreatLighthouseRenderer implements BlockEntityRenderer<LighthouseCoreBlock.Tile> {
    public GreatLighthouseRenderer(BlockEntityRendererProvider.Context context){}
    @Override public void render(LighthouseCoreBlock.Tile tile,float partial,PoseStack pose,
                                 MultiBufferSource buffers,int light,int overlay){
        if(tile.getLevel()==null||tile.satellite()||tile.opticalMode()==1)return;
        long time=tile.getLevel().getGameTime();
        boolean great=tile.monument();
        int linked=0;
        if(great)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)if(LighthousePlan.satellite(x,z)){
            var state=tile.getLevel().getBlockState(tile.getBlockPos().offset(x,0,z));
            if(state.is(LighthouseBlocks.CORE.get())&&state.getValue(LighthouseCoreBlock.SATELLITE))linked++;
        }
        // Five actual crystals feed one beam; no competing rays, ring meshes or extra ticking tiles.
        float radius=great?1.35F+linked*.55F:.35F;
        float inner=great?.65F+linked*.30F:.2F;
        pose.pushPose();
        pose.translate(.5,.5,.5);
        pose.mulPose(Axis.YP.rotationDegrees(((time%1200)+partial)*.3F));
        pose.mulPose(Axis.ZP.rotationDegrees(-90F));
        pose.translate(-.5,0,-.5);
        BeaconRenderer.renderBeaconBeam(pose,buffers,BeaconRenderer.BEAM_LOCATION,partial,1F,time,0,great?192:64,
            tile.opticalMode()==2?0xffffe8a0:0xffd07bff,inner,radius);
        pose.popPose();
    }
    @Override public int getViewDistance(){return 256;}
    @Override public boolean shouldRenderOffScreen(LighthouseCoreBlock.Tile tile){return !tile.satellite();}
    @Override public AABB getRenderBoundingBox(LighthouseCoreBlock.Tile tile){
        return new AABB(tile.getBlockPos()).inflate(tile.satellite()?1:tile.monument()?192:64,8,tile.satellite()?1:tile.monument()?192:64);
    }
    public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(LighthouseBlocks.CORE_TILE.get(),GreatLighthouseRenderer::new);
    }
}
