package org.slavicmyths.ships.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slavicmyths.ships.FirstShipMovingDeckEvents;

/** Carry free crew after both the local player and the hull have ticked. */
@EventBusSubscriber(modid="slavicmyths", value=Dist.CLIENT)
public final class FirstShipMovingCrewClient {
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void tick(ClientTickEvent.Post event) {
        var client=Minecraft.getInstance();
        if(client.player!=null&&client.level!=null)
            FirstShipMovingDeckEvents.finishClientTick(client.player);
    }
}
