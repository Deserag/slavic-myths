package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Native raven encounter presentation bindings. */
final class MorovoyRavenClientBindings {
    private MorovoyRavenClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(org.slavicmyths.morovoy.MorovoyRavenContent.BOSS.get(),MorovoyRavenRenderer::new);

        event.registerEntityRenderer(org.slavicmyths.morovoy.MorovoyRavenContent.MINION.get(),MorovoyRavenRenderer::new);

        event.registerEntityRenderer(org.slavicmyths.morovoy.MorovoyRavenContent.BOLT.get(),RavenBlightRenderer::new);

        event.registerEntityRenderer(org.slavicmyths.morovoy.MorovoyRavenContent.MIASMA.get(),RavenMiasmaRenderer::new);
    }
}
