package org.slavicmyths.client;

import net.neoforged.bus.api.IEventBus;

/** Regional entity-only listener groups; each original listener remains independently registered. */
final class RegionalEntityClientListeners {
    private RegionalEntityClientListeners() {}

    static void marine(IEventBus bus) {
        bus.addListener(PharaohkaRenderer::register);
        bus.addListener(TsarPikeRenderer::register);
        bus.addListener(TsarPikeHeadRenderer::register);
        bus.addListener(DeepSeaSerpentRenderer::register);
        bus.addListener(DeepSeaSerpentTrophyRenderer::register);
        bus.addListener(StratimBirdRenderer::register);
        bus.addListener(OceanZmeyRenderer::register);
        bus.addListener(OceanZmeyHeadRenderer::register);
        bus.addListener(ZhelvaRenderer::register);
    }

    static void desert(IEventBus bus) {
        bus.addListener(SandKingRenderer::register);
        bus.addListener(AntRenderer::register);
        bus.addListener(HalaRenderer::register);
        bus.addListener(IndrikRenderer::register);
        bus.addListener(StormIdolRenderer::register);
        bus.addListener(LamyaRenderer::register);
    }

    static void marineTrophies(IEventBus bus) {
        bus.addListener(ZhelvaTrophyRenderer::register);
        bus.addListener(StratimBirdHeadRenderer::register);
    }

    static void winterCreatures(IEventBus bus) {
        bus.addListener(org.slavicmyths.owl.client.WinterOwlRenderer::register);
        bus.addListener(org.slavicmyths.icequeen.client.QueenRenderer::register);
        bus.addListener(org.slavicmyths.wolverine.client.WolverineRenderer::register);
    }

    static void undergroundCreatures(IEventBus bus) {
        bus.addListener(NochnitsaClient::renderers);

        bus.addListener(DogheadClient::renderers);

        bus.addListener(EarthClient::renderers);
    }
}
