package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; event order belongs to ClientSetup. */
final class NetherEncounterClientBindings {
    private NetherEncounterClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NETHER_RETAINER.get(),NetherRetainerRenderer::new);

        event.registerEntityRenderer(ModEntities.MOROVA_DEVA.get(),ctx->new NetherSummonBossRenderer(ctx,true));

        event.registerEntityRenderer(ModEntities.TRIZNA_PRINCE.get(),ctx->new NetherSummonBossRenderer(ctx,false));

        event.registerEntityRenderer(org.slavicmyths.mor.MorContent.ZONE.get(),MorZoneRenderer::new);

        event.registerEntityRenderer(org.slavicmyths.mor.MorContent.FLASK.get(),m->new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(m));

        event.registerEntityRenderer(org.slavicmyths.mor.MorContent.BOLT.get(),MorBoltRenderer::new);
    }
}
