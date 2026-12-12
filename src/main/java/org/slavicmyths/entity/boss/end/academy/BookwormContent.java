package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class BookwormContent {
    public static final String ID="academy_bookworm";
    public static final DeferredHolder<EntityType<?>,EntityType<Bookworm>> TYPE=ModEntities.ENTITIES.register(ID,()->EntityType.Builder.of(Bookworm::new,MobCategory.MONSTER).sized(.7F,1F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<ArchiveBook>> BOOK=ModEntities.ENTITIES.register("academy_archive_book",()->EntityType.Builder.of(ArchiveBook::new,MobCategory.MONSTER).sized(.85F,.65F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:academy_archive_book"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x44284e,0xc39e62,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Bookworm.attributes().build());e.put(BOOK.get(),ArchiveBook.attributes().build());}
    private BookwormContent(){}
}
