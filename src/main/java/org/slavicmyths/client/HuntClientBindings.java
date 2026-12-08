package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; dispatcher owns event order. */
final class HuntClientBindings {
    private HuntClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FIRE_SERPENT.get(),m->new ElementRenderer<org.slavicmyths.entity.boss.hunt.ElementHuntMob>(m,true));

        event.registerEntityRenderer(ModEntities.LIKHO_ONE_EYED.get(),m->new WorldBossRenderer(m,true));

        event.registerEntityRenderer(ModEntities.TUGARIN_ZMEY.get(),m->new WorldBossRenderer(m,false));

        event.registerEntityRenderer(ModEntities.TUGARIN_STONE.get(),m->new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(m));

        event.registerEntityRenderer(ModEntities.PODVEY.get(),m->new ElementRenderer<org.slavicmyths.entity.boss.hunt.ElementHuntMob>(m,false));

        event.registerEntityRenderer(ModEntities.SERPENT_PROJECTION.get(),m->new ElementRenderer<org.slavicmyths.entity.boss.hunt.SerpentProjection>(m,true));

        event.registerEntityRenderer(ModEntities.VOLKOLAK.get(), m->new HuntRenderer<org.slavicmyths.entity.boss.hunt.VolkolakEntity>(m,false));

        event.registerEntityRenderer(ModEntities.CURSED_VOLKOLAK.get(),CursedVolkolakRenderer::new);

        event.registerEntityRenderer(ModEntities.EMBER_CLUMP.get(),m->new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(m));

        event.registerEntityRenderer(ModEntities.HOT_STONE.get(), manager -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(manager));
    }
}
