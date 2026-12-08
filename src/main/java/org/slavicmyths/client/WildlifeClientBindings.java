package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; dispatcher owns event order. */
final class WildlifeClientBindings {
    private WildlifeClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BROWN_BEAR.get(), m -> new WildlifeRenderer(m, org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind.BEAR,"brown_bear",.8F));

        event.registerEntityRenderer(ModEntities.BEAR_CUB.get(), m -> new WildlifeRenderer(m, org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind.CUB,"bear_cub",.4F));
    }

    static void remaining(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FOREST_WOLF.get(), m -> new WildlifeRenderer(m, org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind.WOLF,"forest_wolf",.5F));

        event.registerEntityRenderer(ModEntities.BOAR.get(), m -> new WildlifeRenderer(m, org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind.BOAR,"boar",.6F));

        event.registerEntityRenderer(ModEntities.STAG.get(), m -> new WildlifeRenderer(m, org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind.STAG,"stag",.6F));

        event.registerEntityRenderer(ModEntities.DOE.get(), m -> new WildlifeRenderer(m, org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind.DOE,"doe",.5F));
    }
}
