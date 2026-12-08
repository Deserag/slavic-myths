package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; event order belongs to ClientSetup. */
final class BadlandsClientBindings {
    private BadlandsClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ASPID.get(),AspidRenderer::new);
        event.registerEntityRenderer(ModEntities.COPPER_MISTRESS.get(),CopperMistressRenderer::new);
        event.registerEntityRenderer(ModEntities.COPPER_TRIAL_GOLEM.get(),CopperMistressRenderer.Golem::new);
        event.registerEntityRenderer(ModEntities.COPPER_TRIAL_VISUAL.get(),CopperTrialVisualRenderer::new);
        event.registerEntityRenderer(ModEntities.BASILISK.get(),BasiliskRenderer::new);
        event.registerEntityRenderer(ModEntities.BASILISK_GUARD.get(),BasiliskRenderer.Guard::new);
        event.registerEntityRenderer(ModEntities.GREAT_GRIFFON_VULTURE.get(),GriffonBossRenderer::new);
        event.registerEntityRenderer(ModEntities.GOLD_LIZARD.get(),GoldLizardRenderer::new);
        event.registerEntityRenderer(ModEntities.CLAY_GOLEM.get(),ClayGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.CLAY_GOLEM_MINION.get(),ClayGolemRenderer.Minion::new);
        event.registerEntityRenderer(ModEntities.GRIFFON_VULTURE.get(),GriffonVultureRenderer::new);
    }
}
