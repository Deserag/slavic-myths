package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; dispatcher owns event order. */
final class KurganClientBindings {
    private KurganClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.UPYR.get(),m->new KurganCreatureRenderer(m,org.slavicmyths.kurgan.KurganFighter.Kind.UPYR));

        event.registerEntityRenderer(ModEntities.NAV.get(),m->new KurganCreatureRenderer(m,org.slavicmyths.kurgan.KurganFighter.Kind.NAV));

        event.registerEntityRenderer(ModEntities.DRUZHINNIK.get(),m->new KurganCreatureRenderer(m,org.slavicmyths.kurgan.KurganFighter.Kind.DRUZHINNIK));

        event.registerEntityRenderer(ModEntities.VOEVODA.get(),m->new KurganCreatureRenderer(m,org.slavicmyths.kurgan.KurganFighter.Kind.VOEVODA));

        event.registerEntityRenderer(ModEntities.VOLKHV.get(),m->new KurganCreatureRenderer(m,org.slavicmyths.kurgan.KurganFighter.Kind.VOLKHV));

        event.registerEntityRenderer(ModEntities.PRINCE.get(),m->new KurganCreatureRenderer(m,org.slavicmyths.kurgan.KurganFighter.Kind.PRINCE));

        event.registerEntityRenderer(ModEntities.KURGAN_BOLT.get(),m->new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(m));
    }
}
