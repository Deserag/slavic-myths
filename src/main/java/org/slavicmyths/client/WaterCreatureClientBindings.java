package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; dispatcher owns event order. */
final class WaterCreatureClientBindings {
    private WaterCreatureClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BOLOTNIK.get(),BolotnikRenderer::new);
        event.registerEntityRenderer(ModEntities.DEADBOG_WISP.get(),DeadBogWispRenderer::new);
        event.registerEntityRenderer(ModEntities.CURSED_TREE.get(),ctx->new DeadBogLivingTreeRenderer(ctx,false));
        event.registerEntityRenderer(ModEntities.AWAKENED_WILLOW.get(),ctx->new DeadBogLivingTreeRenderer(ctx,true));
        event.registerEntityRenderer(ModEntities.DEADBOG_MASTER.get(),DeadBogMasterRenderer::new);

        event.registerEntityRenderer(ModEntities.VODYANOY.get(),m->new WaterSpiritRenderer(m,false));

        event.registerEntityRenderer(ModEntities.RUSALKA.get(),RusalkaRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.marine.forbiddencity.MorCityContent.RUSALKA.get(),ctx->new RusalkaRenderer(ctx,true));

        event.registerEntityRenderer(ModEntities.PIKE.get(),m->new RiverFishRenderer(m,0));

        event.registerEntityRenderer(ModEntities.CARP.get(),m->new RiverFishRenderer(m,1));

        event.registerEntityRenderer(ModEntities.CRAYFISH.get(),m->new RiverFishRenderer(m,2));
    }
}
