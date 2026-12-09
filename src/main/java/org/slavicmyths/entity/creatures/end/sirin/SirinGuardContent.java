package org.slavicmyths.entity.creatures.end.sirin;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;

public final class SirinGuardContent {
    public static final String ID="sirin_guard";
    public static final DeferredHolder<EntityType<?>,EntityType<SirinGuard>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(SirinGuard::new,MobCategory.MONSTER).sized(.65F,1.98F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",
        ()->new DeferredSpawnEggItem(TYPE,0xe6d9ee,0x8960b9,new Item.Properties()));
    // NPC-only equipment until the owner approves player-facing rewards, attributes and recipes.
    public static final DeferredHolder<Item,Item> SWORD=equipment("sirin_guard_sword"),SPEAR=equipment("sirin_guard_spear"),TRIDENT=equipment("sirin_guard_trident");
    private static DeferredHolder<Item,Item> equipment(String id){return ModItems.ITEMS.register(id,()->new Item(new Item.Properties().stacksTo(1)));}
    public static Item weapon(SirinGuardProfile p){return switch(p){case SWORDS->SWORD.get();case SPEAR->SPEAR.get();case TRIDENT->TRIDENT.get();};}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),SirinGuard.attributes().build());}
    public static void init(){}
    private SirinGuardContent(){}
}
