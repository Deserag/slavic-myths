package org.slavicmyths.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.ritual.NetherSummonBoss;

/** Ritual boss renderer; Morova uses the new mesh, Trizna retains the original model. */
public final class NetherSummonBossRenderer extends MobRenderer<NetherSummonBoss,NetherSummonBossModel> {
    private static final ResourceLocation BRIDE=MorovaRig.ATLAS;
    private static final ResourceLocation PRINCE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/trizna_flaming_prince.png");
    public NetherSummonBossRenderer(EntityRendererProvider.Context context,boolean bride){
        super(context,new NetherSummonBossModel(bride),bride?.44F:.7F);if(!bride)addLayer(new NetherBossGlowLayer(this));
    }
    @Override protected void scale(NetherSummonBoss boss,com.mojang.blaze3d.vertex.PoseStack pose,float partial){if(!boss.isMorova())pose.scale(.975F,.975F,.975F);}
    @Override public void render(NetherSummonBoss boss,float yaw,float partial,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light){
        boolean floating=boss.isMorova();
        if(floating){pose.pushPose();pose.translate(0,.35+Math.sin((boss.tickCount+partial)*.06)*.04,0);}
        try{
            model.renderingCopy=false;
            model.opacity=Math.max(0,1-(boss.deathTime>0?boss.deathTime+partial:0)/20F);
            super.render(boss,yaw,partial,pose,buffers,light);
            if(boss.hasCopies()&&boss.deathTime==0&&!boss.isInvisible()){
                model.renderingCopy=true;model.opacity=.28F;
                for(int side:new int[]{-1,1}){
                    pose.pushPose();
                    try{pose.translate(side*2,0,.7);super.render(boss,yaw,partial,pose,buffers,light);}
                    finally{pose.popPose();}
                }
            }
        }finally{
            model.renderingCopy=false;model.opacity=1;
            if(floating)pose.popPose();
        }
    }
    @Override protected float getFlipDegrees(NetherSummonBoss boss){return boss.isMorova()?0F:super.getFlipDegrees(boss);}
    @Override protected boolean shouldShowName(NetherSummonBoss boss){return !model.renderingCopy&&super.shouldShowName(boss);}
    @Override protected net.minecraft.client.renderer.RenderType getRenderType(NetherSummonBoss boss,boolean visible,boolean translucent,boolean glowing){
        if(!visible)return super.getRenderType(boss,visible,translucent,glowing);
        if(model.renderingCopy||model.opacity<1F)return net.minecraft.client.renderer.RenderType.entityTranslucent(getTextureLocation(boss));
        return net.minecraft.client.renderer.RenderType.entityCutoutNoCull(getTextureLocation(boss));
    }
    @Override public ResourceLocation getTextureLocation(NetherSummonBoss boss){return boss.isMorova()?BRIDE:PRINCE;}
}
