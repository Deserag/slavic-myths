package org.slavicmyths.winterboss;

import org.slavicmyths.entity.boss.winter.captain.ShipCaptain;
import org.slavicmyths.entity.boss.winter.captain.ShipCaptainAxe;

import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
public final class ShipCaptainContent {
    public static final DeferredHolder<EntityType<?>,EntityType<ShipCaptain>> BOSS=ModEntities.ENTITIES.register("ship_captain",org.slavicmyths.entity.registry.WinterBossEntityRegistry::shipCaptain);
    public static final DeferredHolder<EntityType<?>,EntityType<ShipCaptainAxe>> AXE=ModEntities.ENTITIES.register("ship_captain_axe",org.slavicmyths.entity.registry.WinterBossEntityRegistry::shipCaptainAxe);
    public static void init(IEventBus bus){bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e)->e.put(BOSS.get(),ShipCaptain.attributes().build()));}
    private ShipCaptainContent(){}
}
