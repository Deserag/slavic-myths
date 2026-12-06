package org.slavicmyths.viy;

import org.slavicmyths.entity.registry.SistersEntityRegistry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.entity.boss.sisters.ViyBoss;
import org.slavicmyths.entity.boss.sisters.ViyServant;

/** Isolated Viy boss/weak servant registration; no natural spawn or automatic rewards. */
public final class ViyContent {
    public static final DeferredHolder<EntityType<?>,EntityType<ViyBoss>> VIY=
        SistersEntityRegistry.viy(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<ViyServant>> VIY_UPYR=
        SistersEntityRegistry.viy_upyr(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<ViyServant>> VIY_NAV=
        SistersEntityRegistry.viy_nav(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<ViyServant>> VIY_KORNELAP=
        SistersEntityRegistry.viy_kornelap(ModEntities.ENTITIES);
    public static final DeferredHolder<Item,Item> VIY_EYE = ModItems.ITEMS.register("viy_eye", () -> new org.slavicmyths.item.FolkAccessoryItem(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).stacksTo(1), "head"));
    public static final DeferredHolder<Item,Item> VIY_RING = ModItems.ITEMS.register("viy_ring", () -> new org.slavicmyths.item.FolkAccessoryItem(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).stacksTo(1), "ring"));
    public static final DeferredHolder<Item,Item> VIY_SHARD = ModItems.ITEMS.register("viy_shard", () -> new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).stacksTo(64)));
    public static final DeferredHolder<Item,Item> VIY_EGG=
        ModItems.ITEMS.register("viy_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(
            VIY,0x4B3F37,0xA27862,new Item.Properties()));
    public static void init(IEventBus bus){
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->{
            event.put(VIY.get(),ViyBoss.attributes().build());
            event.put(VIY_UPYR.get(),ViyServant.attributes(ViyServant.Kind.UPYR).build());
            event.put(VIY_NAV.get(),ViyServant.attributes(ViyServant.Kind.NAV).build());
            event.put(VIY_KORNELAP.get(),ViyServant.attributes(ViyServant.Kind.KORNELAP).build());
        });
    }
    private ViyContent(){}
}
