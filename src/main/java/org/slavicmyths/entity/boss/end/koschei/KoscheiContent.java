package org.slavicmyths.entity.boss.end.koschei;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class KoscheiContent {
    public static final String ID="koschei";
    public static final DeferredHolder<EntityType<?>,EntityType<Koschei>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(Koschei::new,MobCategory.MONSTER).sized(.95F,2.5F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<KoscheiMinion>> MINION=ModEntities.ENTITIES.register("koschei_skeleton",()->EntityType.Builder.of(KoscheiMinion::new,MobCategory.MONSTER).sized(.6F,2F).clientTrackingRange(10).updateInterval(3).build("slavicmyths:koschei_skeleton"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x292027,0x9d293d,new Item.Properties()));
    // Registration of the quest item is local to this encounter; source of the dragon fragment is an integration dependency.
    public static final DeferredHolder<Item,Item> NEEDLE=ModItems.ITEMS.register("koschei_death_needle",()->new Item(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredHolder<Item,Item> DRAGON_FRAGMENT=ModItems.ITEMS.register("koschei_primordial_dragon_fragment",()->new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Koschei.attributes().build());e.put(MINION.get(),KoscheiMinion.attributes().build());}
    private KoscheiContent(){}
}
