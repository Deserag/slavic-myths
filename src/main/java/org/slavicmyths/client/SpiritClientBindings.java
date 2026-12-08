package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; dispatcher owns event order. */
final class SpiritClientBindings {
    private SpiritClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.DOMOVOY.get(), DomovoyRenderer::new);

        event.registerEntityRenderer(ModEntities.LESHY.get(), LeshyRenderer::new);

        event.registerEntityRenderer(ModEntities.KIKIMORA.get(), KikimoraRenderer::new);

        event.registerEntityRenderer(ModEntities.POLUDNITSA.get(), PoludnitsaRenderer::new);

        event.registerEntityRenderer(ModEntities.POLEVIK.get(), PolevikRenderer::new);

        event.registerEntityRenderer(ModEntities.BANNIK.get(), BannikRenderer::new);

        event.registerEntityRenderer(ModEntities.IGOSHA.get(), IgoshaRenderer::new);

        event.registerEntityRenderer(ModEntities.OVINNIK.get(), OvinnikRenderer::new);
    }
}
