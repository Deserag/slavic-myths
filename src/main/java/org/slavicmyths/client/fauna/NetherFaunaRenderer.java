package org.slavicmyths.client.fauna;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** One normal entity pass; the mesh itself carries stable material light values. */
public final class NetherFaunaRenderer<T extends Mob> extends MobRenderer<T,NetherFaunaModel<T>> {
    public NetherFaunaRenderer(EntityRendererProvider.Context context,NetherFaunaModel.Species species){
        super(context,new NetherFaunaModel<T>(species),species.shadow);
    }
    @Override public ResourceLocation getTextureLocation(T mob){return model.texture();}
    @Override protected float getFlipDegrees(T mob){return 0;}
}
