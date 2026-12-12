package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class MagisterContent {
    public static final String ID="academy_magister";
    public static final DeferredHolder<EntityType<?>,EntityType<Magister>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(Magister::new,MobCategory.MONSTER).sized(1.45F,3.5F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<MagisterProjection>> BOOK=ModEntities.ENTITIES.register("academy_magister_folio",()->EntityType.Builder.of(MagisterProjection::new,MobCategory.MONSTER).sized(.65F,.45F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:academy_magister_folio"));
    public static final DeferredHolder<EntityType<?>,EntityType<MagisterProjection>> ECHO=ModEntities.ENTITIES.register("academy_magister_echo",()->EntityType.Builder.of(MagisterProjection::new,MobCategory.MONSTER).sized(1.45F,3.5F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:academy_magister_echo"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x392750,0xe93160,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Magister.attributes().build());e.put(BOOK.get(),MagisterProjection.attributes().build());e.put(ECHO.get(),MagisterProjection.attributes().build());}
    private MagisterContent(){}
}
