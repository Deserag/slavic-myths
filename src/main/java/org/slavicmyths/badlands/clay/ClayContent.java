package org.slavicmyths.badlands.clay;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class ClayContent {
 public static final DeferredHolder<EntityType<?>,EntityType<ClayIvanushka>> BOSS=ModEntities.ENTITIES.register("clay_ivanushka",()->EntityType.Builder.of(ClayIvanushka::new,MobCategory.MONSTER).sized(2.4F,7.5F).fireImmune().clientTrackingRange(32).updateInterval(1).build("slavicmyths:clay_ivanushka"));
 public static final DeferredHolder<EntityType<?>,EntityType<ClayServant>> SERVANT=ModEntities.ENTITIES.register("clay_servant",()->EntityType.Builder.of(ClayServant::new,MobCategory.MONSTER).sized(.7F,1.65F).fireImmune().clientTrackingRange(10).build("slavicmyths:clay_servant"));
 public static final DeferredHolder<EntityType<?>,EntityType<ClayBoulder>> BOULDER=ModEntities.ENTITIES.register("clay_boulder",()->EntityType.Builder.<ClayBoulder>of(ClayBoulder::new,MobCategory.MISC).sized(.8F,.8F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:clay_boulder"));
 public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register("clay_ivanushka_spawn_egg",()->new DeferredSpawnEggItem(BOSS,0x883923,0xff9c22,new Item.Properties()));
 public static final DeferredHolder<Block,Block> TEMP=ModBlocks.BLOCKS.register("temporary_clay",TemporaryClayBlock::new);
 public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<TemporaryClayTile>> TILE=ModTiles.TILES.register("temporary_clay",()->BlockEntityType.Builder.of(TemporaryClayTile::new,TEMP.get()).build(null));
 public static void init(IEventBus bus){bus.addListener(ClayContent::attributes);bus.addListener(ClayContent::creative);}
 private static void attributes(EntityAttributeCreationEvent e){e.put(BOSS.get(),ClayIvanushka.attributes().build());e.put(SERVANT.get(),ClayServant.attributes().build());}
 private static void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.SPAWN_EGGS)e.accept(EGG.get());}
 private ClayContent(){}
}
