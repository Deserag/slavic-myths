package org.slavicmyths.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.world.dimensions.end.LighthouseBlocks;
import org.slavicmyths.world.dimensions.end.LighthouseCoreBlock;

/** Fully client-side light and rotating crown. No block updates, packets, ticks or moving collision. */
public final class GreatLighthouseRenderer implements BlockEntityRenderer<LighthouseCoreBlock.Tile> {
    private static final ResourceLocation PURPUR=ResourceLocation.withDefaultNamespace("textures/block/purpur_block.png");
    private static final ResourceLocation GLOW=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/block/lighthouse_luminous_stone.png");
    private static final int FULL_BRIGHT=15728880;
    private record Ring(ModelPart body,ModelPart glow){}
    private final Ring lower=ring(36F,4F,72);
    private final Ring upper=ring(29.5F,3F,64);

    public GreatLighthouseRenderer(BlockEntityRendererProvider.Context context){}

    private static Ring ring(float radius,float width,int segments){
        var geometry=new FolkModelGeometry();
        ModelPart body=geometry.part(16,16),glow=geometry.part(16,16);
        float span=(float)(2*Math.PI*radius/segments);
        for(int i=0;i<segments;i++){
            // Four deliberate gaps; gaps rotate with the complete ring.
            if(i%(segments/4)<2)continue;
            double a=2*Math.PI*i/segments;
            float x=(float)Math.cos(a)*radius,z=(float)Math.sin(a)*radius;
            ModelPart section=geometry.part(16,16),inlay=geometry.part(16,16);
            FolkModelGeometry.pose(section,x,0,z,0,(float)-a,0);
            FolkModelGeometry.pose(inlay,x,0,z,0,(float)-a,0);
            geometry.box(section,0,0,-width/2,-1F,-span*.52F,width,2F,span*1.04F);
            geometry.box(inlay,0,0,-width/2-.02F,-.21F,-span*.51F,.18F,.42F,span*1.02F);
            geometry.box(inlay,0,0,width/2-.16F,-.21F,-span*.51F,.18F,.42F,span*1.02F);
            geometry.attach(body,section);geometry.attach(glow,inlay);
        }
        return new Ring(body,glow);
    }

    private static void drawRing(Ring ring,PoseStack pose,MultiBufferSource buffers,float y,float angle){
        pose.pushPose();pose.translate(.5,y,.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        // FolkModelGeometry normally works in model pixels; these authored units are whole blocks.
        pose.scale(16F,16F,16F);
        ring.body.render(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(PURPUR)),FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xffffffff);
        ring.glow.render(pose,buffers.getBuffer(RenderType.eyes(GLOW)),FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xffffffff);
        pose.popPose();
    }

    @Override public void render(LighthouseCoreBlock.Tile tile,float partial,PoseStack pose,
                                 MultiBufferSource buffers,int light,int overlay){
        if(tile.getLevel()==null)return;
        long time=tile.getLevel().getGameTime();
        boolean great=tile.monument();
        float angle=((time%1200)+partial)*.3F;
        pose.pushPose();
        pose.translate(.5,.5,.5);
        pose.mulPose(Axis.YP.rotationDegrees(angle));
        pose.mulPose(Axis.ZP.rotationDegrees(-90F));
        pose.translate(-.5,0,-.5);
        if(tile.opticalMode()!=1)BeaconRenderer.renderBeaconBeam(pose,buffers,BeaconRenderer.BEAM_LOCATION,partial,1F,time,0,great?192:64,
            tile.opticalMode()==2?0xffffe8a0:0xffd07bff,great?.65F:.2F,great?1.35F:.35F);
        pose.popPose();
        if(great){
            drawRing(lower,pose,buffers,13F,((time%2400)+partial)*.15F);
            drawRing(upper,pose,buffers,19F,-((time%3600)+partial)*.1F);
        }
    }

    @Override public int getViewDistance(){return 256;}
    @Override public boolean shouldRenderOffScreen(LighthouseCoreBlock.Tile tile){return true;}
    @Override public AABB getRenderBoundingBox(LighthouseCoreBlock.Tile tile){
        return new AABB(tile.getBlockPos()).inflate(tile.monument()?192:64,24,tile.monument()?192:64);
    }
    public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(LighthouseBlocks.CORE_TILE.get(),GreatLighthouseRenderer::new);
    }
}
