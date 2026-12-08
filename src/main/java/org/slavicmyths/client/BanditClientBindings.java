package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; dispatcher owns event order. */
final class BanditClientBindings {
    private BanditClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BANDIT_FIGHTER.get(),m->new BanditRenderer(m,0));

        event.registerEntityRenderer(ModEntities.BANDIT_ARCHER.get(),m->new BanditRenderer(m,1));

        event.registerEntityRenderer(ModEntities.BANDIT_HEAVY.get(),m->new BanditRenderer(m,2));

        event.registerEntityRenderer(ModEntities.BANDIT_SENIOR.get(),m->new BanditRenderer(m,3));

        event.registerEntityRenderer(ModEntities.ATAMAN.get(),m->new BanditRenderer(m,4));
    }
}
