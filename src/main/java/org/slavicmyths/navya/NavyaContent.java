package org.slavicmyths.navya;

import org.slavicmyths.entity.boss.nether.navya.NavyaMob;
import org.slavicmyths.entity.boss.nether.navya.NavyaRoots;
import org.slavicmyths.entity.boss.nether.navya.NavyaShot;


import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;

public final class NavyaContent {
    public enum Kind { NAVKA,ROOTLING,CRAWLER,WISP,GUARDIAN }
    public static final Map<Kind,DeferredHolder<EntityType<?>,EntityType<NavyaMob>>> MOBS=new EnumMap<>(Kind.class);
    public static final Map<String,DeferredHolder<Item,Item>> ITEMS=new LinkedHashMap<>();
    public static final Map<Kind,String> NAMES=Map.of(Kind.NAVKA,"navka",Kind.ROOTLING,"rootling",Kind.CRAWLER,"bone_crawler",Kind.WISP,"navya_wisp",Kind.GUARDIAN,"grove_guardian");
    static {
        for(Kind kind:Kind.values()) {
            String name=NAMES.get(kind);
            var type=ModEntities.ENTITIES.register(name,()->org.slavicmyths.entity.registry.NetherEntityRegistry.navya(kind,name));
            MOBS.put(kind,type);
            ModItems.ITEMS.register(name+"_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(type,
                    kind==Kind.WISP?0x719c9a:0x29262b,kind==Kind.CRAWLER?0xb9ad92:kind==Kind.WISP?0xd4e5c6:0x892e69,new Item.Properties()));
        }
        for(String name:List.of("navya_ash","living_root","bone_thorn","grove_core","guardian_branch","soul_blight"))
            ITEMS.put(name,ModItems.ITEMS.register(name,()->new Item(new Item.Properties().rarity(name.equals("grove_core")?Rarity.EPIC:Rarity.UNCOMMON))));
    }
    public static final DeferredHolder<EntityType<?>,EntityType<NavyaShot>> SHOT=ModEntities.ENTITIES.register("navya_shot",org.slavicmyths.entity.registry.NetherEntityRegistry::navyaShot);
    public static final DeferredHolder<EntityType<?>,EntityType<NavyaRoots>> ROOTS=ModEntities.ENTITIES.register("navya_attack_roots",org.slavicmyths.entity.registry.NetherEntityRegistry::navyaRoots);
    public static Item item(String name) { return ITEMS.get(name).get(); }
    public static void init(net.neoforged.bus.api.IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event)->{
            for(var entry:MOBS.entrySet()) event.put(entry.getValue().get(),NavyaMob.attributes(entry.getKey()).build());
        });
        NavyaSounds.init();
    }
    private NavyaContent() { }
}
