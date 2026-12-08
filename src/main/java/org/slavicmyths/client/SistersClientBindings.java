package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Family-owned renderer and layer bindings. No event subscriptions of its own. */
final class SistersClientBindings {
    private SistersClientBindings() {}

    private static final net.minecraft.client.model.geom.ModelLayerLocation GNETEYA = new net.minecraft.client.model.geom.ModelLayerLocation(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths", "gneteya"), "main");
    private static final net.minecraft.client.model.geom.ModelLayerLocation AGNEYA = new net.minecraft.client.model.geom.ModelLayerLocation(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths", "agneya"), "main");
    private static final net.minecraft.client.model.geom.ModelLayerLocation TRYASEYA = new net.minecraft.client.model.geom.ModelLayerLocation(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths", "tryaseya"), "main");

    static void registerFirst(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.GNETEYA.get(), ctx -> new SistersRenderer(ctx, false, GNETEYA));
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.GLUHEYA.get(), GluheyaRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.LEDEYA.get(), LedeyaRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.FROST_BOLT.get(), SistersVisuals.Bolt::new);

        event.registerEntityRenderer(org.slavicmyths.viy.ViyContent.VIY.get(), ViyRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.viy.ViyContent.VIY_UPYR.get(), ctx -> new ViyServantRenderer(ctx, org.slavicmyths.entity.boss.sisters.ViyServant.Kind.UPYR));
        event.registerEntityRenderer(org.slavicmyths.viy.ViyContent.VIY_NAV.get(), ctx -> new ViyServantRenderer(ctx, org.slavicmyths.entity.boss.sisters.ViyServant.Kind.NAV));
        event.registerEntityRenderer(org.slavicmyths.viy.ViyContent.VIY_KORNELAP.get(), ctx -> new ViyServantRenderer(ctx, org.slavicmyths.entity.boss.sisters.ViyServant.Kind.KORNELAP));
    }

    static void registerRemaining(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.NEVEYA.get(), NeveyaRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.NEVEYA_BOLT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.LOMEYA.get(), LomeyaRenderer::new);
        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.AGNEYA.get(), ctx -> new AgneyaRenderer(ctx, AGNEYA));

        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.TRYASEYA.get(), ctx -> new SistersRenderer(ctx, true, TRYASEYA));

        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.SPIRIT.get(),SistersVisuals.Spirit::new);

        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.BARRIER.get(),SistersVisuals.Wall::new);

        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.BOLT.get(),SistersVisuals.Bolt::new);

        event.registerEntityRenderer(org.slavicmyths.sisters.SistersContent.ZONE.get(),SistersVisuals.Zone::new);
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GNETEYA, () -> SistersModel.create(false));
        event.registerLayerDefinition(LedeyaRenderer.LAYER, LedeyaRenderer::layer);
        event.registerLayerDefinition(AGNEYA, AgneyaModelV7::create);

        event.registerLayerDefinition(TRYASEYA, () -> SistersModel.create(true));
    }
}
