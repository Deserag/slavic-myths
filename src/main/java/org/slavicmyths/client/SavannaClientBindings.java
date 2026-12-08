package org.slavicmyths.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.registry.ModEntities;

/** Entity-family presentation registrations; event order belongs to ClientSetup. */
final class SavannaClientBindings {
    private SavannaClientBindings() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.AUROCHS.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.AUROCHS,0.72F));
        event.registerEntityRenderer(ModEntities.SAIGA.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.SAIGA,0.39F));
        event.registerEntityRenderer(ModEntities.DIV.get(),DivRenderer::new);
        event.registerEntityRenderer(ModEntities.SKARAPEYA.get(),SkarapeyaRenderer::new);
        event.registerEntityRenderer(ModEntities.POLKAN.get(),PolkanRenderer::new);
        event.registerEntityRenderer(ModEntities.POLKAN_MISSILE.get(),PolkanMissileRenderer::new);
        event.registerEntityRenderer(ModEntities.POLKAN_TARPAN.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.TARPAN,0.55F));
        event.registerEntityRenderer(ModEntities.TARPAN.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.TARPAN,0.55F));
        event.registerEntityRenderer(ModEntities.JAYRAN.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.JAYRAN,0.36F));
        event.registerEntityRenderer(ModEntities.STEPPE_PACK_JACKAL.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.JACKAL,0.54F));
        event.registerEntityRenderer(ModEntities.JACKAL.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.JACKAL,0.36F));
        event.registerEntityRenderer(ModEntities.BLACK_HYENA.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,1.175F));
        event.registerEntityRenderer(ModEntities.HYENA_BODYGUARD.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,0.94F));
        event.registerEntityRenderer(ModEntities.HYENA_RETINUE.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,0.47F));
        event.registerEntityRenderer(ModEntities.STRIPED_HYENA.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,0.47F));
        event.registerEntityRenderer(ModEntities.PERSIAN_LEOPARD.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.PERSIAN_LEOPARD,0.47F));
        event.registerEntityRenderer(ModEntities.PHEASANT.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.PHEASANT,0.25F));
    }

    static void eagle(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.STEPPE_EAGLE.get(),ctx->new SavannaAnimalRenderer(ctx,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STEPPE_EAGLE,0.41F));
    }
}
