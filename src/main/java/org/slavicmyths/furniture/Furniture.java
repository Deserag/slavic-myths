package org.slavicmyths.furniture;
import java.util.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class Furniture {
 public static final Map<String,DeferredHolder<Block, Block>> BLOCKS=new LinkedHashMap<>();
 public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RackTile>> RACK;
 public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrateTile>> CRATE;
 public static final DeferredHolder<EntityType<?>, EntityType<SeatEntity>> SEAT;
 public static final DeferredHolder<Item, Item> FEATHER;
 static {
  for(String wood:new String[]{"pine","linden","apple","rowan","willow","darkened","mor_oak","navya","blackwood"})for(String kind:new String[]{"table","chair","stool","bench","shelf","wardrobe","bedside_cabinet","weapon_rack"})add(wood+"_"+kind,kind);
  for (String wood : new String[]{"crimson", "warped", "grove", "deadbog_rotten", "deadbog_vined"}) {
   for (String kind : new String[]{"table", "chair", "stool", "bench", "shelf", "wardrobe", "bedside_cabinet", "weapon_rack"}) add(wood + "_" + kind, kind);
  }
  for (String material : new String[]{"stone_brick", "polished_deepslate", "sandstone"}) {
   for (String kind : new String[]{"chair", "stool", "bench", "table", "shelf"}) addStone(material + "_" + kind, kind);
  }
  for(String kind:new String[]{"cloth_bag","wooden_crate","firewood_bundle","training_dummy","signal_bell"})add(kind,kind);
  add("posad_throne","chair");
  RACK=ModTiles.TILES.register("weapon_rack",()->BlockEntityType.Builder.of(RackTile::new,BLOCKS.entrySet().stream().filter(entry->entry.getKey().endsWith("_weapon_rack")).map(entry->entry.getValue().get()).toArray(Block[]::new)).build(null));
  CRATE=ModTiles.TILES.register("wooden_crate",()->BlockEntityType.Builder.of(CrateTile::new,get("wooden_crate")).build(null));
  SEAT=ModEntities.ENTITIES.register("furniture_seat",()->EntityType.Builder.<SeatEntity>of(SeatEntity::new,MobCategory.MISC).sized(.01F,.01F).clientTrackingRange(8).updateInterval(20).noSave().noSummon().build("slavicmyths:furniture_seat"));
  FEATHER=ModItems.ITEMS.register("mysterious_black_feather",()->new Item(new Item.Properties()));
 }
 private static void add(String id,String kind){DeferredHolder<Block, Block>b=ModBlocks.BLOCKS.register(id,()->kind.equals("training_dummy")?new TrainingDummyBlock():kind.equals("table")?new TableBlock():kind.equals("wardrobe")?new WardrobeBlock():FurnitureBlock.create(kind));BLOCKS.put(id,b);ModItems.ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));}
 private static void addStone(String id,String kind){
  DeferredHolder<Block,Block> b=ModBlocks.BLOCKS.register(id,()->{
   Block source=id.startsWith("sandstone_")?Blocks.SANDSTONE:id.startsWith("polished_deepslate_")?Blocks.POLISHED_DEEPSLATE:Blocks.STONE_BRICKS;
   var p=net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(source).noOcclusion();
   return kind.equals("table")?new TableBlock(p):FurnitureBlock.create(kind,p);
  });
  BLOCKS.put(id,b);ModItems.ITEMS.register(id,()->new BlockItem(b.get(),new Item.Properties()));
 }
 public static Block get(String id){return BLOCKS.get(id).get();}
 public static void init(){}
}
