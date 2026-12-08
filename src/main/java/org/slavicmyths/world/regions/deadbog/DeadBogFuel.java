package org.slavicmyths.world.regions.deadbog;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class DeadBogFuel {
    private static final int PEAT_TICKS = 400;
    @SubscribeEvent public static void fuel(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().is(DeadBogContent.get("deadbog_peat").asItem()))
            event.setBurnTime(PEAT_TICKS);
    }
    private DeadBogFuel() {}
}
